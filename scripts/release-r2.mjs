import { spawnSync } from 'node:child_process';
import { existsSync } from 'node:fs';
import { mkdtemp, readFile, readdir, rmdir, unlink, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import {
  APK_TYPE, hashApk, httpsUrl, PACKAGE_NAME, readRemoteManifest, validateManifest, verifyRemoteApk,
} from './verify-update.mjs';

const WINDOWS = process.platform === 'win32';
const isNotFound = /\((?:NoSuchKey|NotFound|404)\)/;

function command(executable, args) {
  const result = spawnSync(executable, args, { encoding: 'utf8', windowsHide: true });
  if (result.error) throw result.error;
  if (result.status !== 0) {
    throw new Error(result.stderr.trim() || result.stdout.trim() || `Command failed: ${executable}`);
  }
  return result.stdout;
}

async function findBuildTools() {
  if (process.env.ANDROID_BUILD_TOOLS) return resolve(process.env.ANDROID_BUILD_TOOLS);
  const androidSdk = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT;
  if (!androidSdk) throw new Error('Set ANDROID_BUILD_TOOLS or ANDROID_HOME.');
  const directory = join(androidSdk, 'build-tools');
  const versions = (await readdir(directory, { withFileTypes: true }))
    .filter(entry => entry.isDirectory() && /^\d+\.\d+\.\d+$/.test(entry.name))
    .map(entry => entry.name)
    .sort((first, second) => second.localeCompare(first, 'en', { numeric: true }));
  const version = versions.find(candidate => existsSync(join(directory, candidate, 'lib', 'apksigner.jar')));
  if (!version) throw new Error('No Android build-tools installation with apksigner found.');
  return join(directory, version);
}

async function inspectApk(apk, expectedSigner) {
  const buildTools = await findBuildTools();
  const aapt = join(buildTools, WINDOWS ? 'aapt2.exe' : 'aapt2');
  const java = process.env.JAVA_HOME ? join(process.env.JAVA_HOME, 'bin', WINDOWS ? 'java.exe' : 'java') : 'java';
  const signerOutput = command(java, ['-jar', join(buildTools, 'lib', 'apksigner.jar'), 'verify', '--print-certs', apk]);
  const signers = [...signerOutput.matchAll(/^Signer #\d+ certificate SHA-256 digest: ([a-f0-9]{64})\r?$/gim)];
  if (expectedSigner && (signers.length !== 1 || signers[0][1].toLowerCase() !== expectedSigner)) {
    throw new Error('APK signer does not match MOBILESUB_SIGNER_SHA256.');
  }
  const badging = command(aapt, ['dump', 'badging', apk]);
  const info = /^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'/m.exec(badging);
  const sdk = /^sdkVersion:'(\d+)'/m.exec(badging);
  if (!info || !sdk || info[1] !== PACKAGE_NAME) throw new Error(`Expected a signed APK for ${PACKAGE_NAME}.`);
  return { packageName: info[1], versionCode: Number(info[2]), versionName: info[3], minSdk: Number(sdk[1]) };
}

function r2Options() {
  const account = process.env.R2_ACCOUNT_ID;
  const bucket = process.env.R2_BUCKET;
  if (!/^[a-f0-9]{32}$/i.test(account || '') || !/^[a-z0-9][a-z0-9-]{1,61}[a-z0-9]$/.test(bucket || '')) {
    throw new Error('Set a valid R2_ACCOUNT_ID and R2_BUCKET to publish.');
  }
  return ['--endpoint-url', `https://${account}.r2.cloudflarestorage.com`, '--region', 'auto', '--no-cli-pager', '--bucket', bucket];
}

function r2(action, options, ...args) {
  return command('aws', ['s3api', action, ...options, ...args]);
}

async function readCurrent(options, key, file, manifestUrl) {
  let details;
  try {
    details = JSON.parse(r2('get-object', options, '--key', key, '--output', 'json', file));
  } catch (error) {
    if (isNotFound.test(error.message)) return null;
    throw error;
  }
  if (typeof details.ETag !== 'string') throw new Error('The current manifest has no R2 ETag.');
  return { etag: details.ETag, manifest: validateManifest(await readFile(file, 'utf8'), manifestUrl) };
}

async function publish(apk, manifest, base, prefix, apkKey) {
  const options = r2Options();
  const manifestKey = `${prefix}latest.json`;
  const manifestUrl = new URL('latest.json', base);
  const folder = await mkdtemp(join(tmpdir(), 'mobilesub-r2-'));
  const currentFile = join(folder, 'previous.json');
  const nextFile = join(folder, 'latest.json');
  try {
    const current = await readCurrent(options, manifestKey, currentFile, manifestUrl);
    if (current?.manifest.versionCode === manifest.versionCode &&
        current.manifest.sha256 === manifest.sha256 && current.manifest.apkUrl === manifest.apkUrl) {
      const publicManifest = await readRemoteManifest(manifestUrl);
      if (JSON.stringify(publicManifest) !== JSON.stringify(current.manifest)) {
        throw new Error('The public manifest differs from the current R2 object.');
      }
      await verifyRemoteApk(publicManifest);
      console.log(`This release is already current and verified at ${manifestUrl}.`);
      return;
    }
    if (current && current.manifest.versionCode >= manifest.versionCode) {
      throw new Error('Increase versionCode before publishing a new release.');
    }
    try {
      r2('put-object', options, '--key', apkKey, '--body', apk, '--if-none-match', '*',
        '--content-type', APK_TYPE, '--cache-control', 'public, max-age=31536000, immutable');
    } catch (error) {
      if (!/\((?:PreconditionFailed|412)\)/.test(error.message)) throw error;
      // A previous attempt may have uploaded the same immutable bytes before publishing the manifest.
    }
    await verifyRemoteApk(manifest);
    await writeFile(nextFile, `${JSON.stringify(manifest, null, 2)}\n`, 'utf8');
    const condition = current ? ['--if-match', current.etag] : ['--if-none-match', '*'];
    r2('put-object', options, '--key', manifestKey, '--body', nextFile, ...condition,
      '--content-type', 'application/json', '--cache-control', 'no-store');
    const publicManifest = await readRemoteManifest(manifestUrl);
    if (JSON.stringify(publicManifest) !== JSON.stringify(manifest)) {
      throw new Error('The public manifest differs from the new R2 object. Check public caching and concurrent releases.');
    }
    console.log(`Published and verified ${manifestUrl}`);
  } finally {
    for (const file of [currentFile, nextFile]) {
      await unlink(file).catch(error => { if (error.code !== 'ENOENT') throw error; });
    }
    await rmdir(folder);
  }
}

async function main(args) {
  if (args[0] === '--help') {
    console.log('Usage: node scripts/release-r2.mjs <signed-apk> <https-public-base-url/> [--publish]');
    console.log('The default mode validates the APK and prints its manifest. --publish uses AWS CLI and configured R2 credentials.');
    return;
  }
  const [source, baseUrl, flag] = args;
  if (!source || !baseUrl || args.length > 3 || (flag && flag !== '--publish')) {
    throw new Error('Pass the signed APK path and its public base URL. See --help.');
  }
  const apk = resolve(source);
  const base = httpsUrl(baseUrl);
  if (base.search || !base.pathname.endsWith('/') || !/^(?:\/[A-Za-z0-9._-]+)*\/$/.test(base.pathname)) {
    throw new Error('The base URL must end in / and use plain letters, numbers, dot, underscore, or hyphen in path segments.');
  }
  const expectedSigner = process.env.MOBILESUB_SIGNER_SHA256?.toLowerCase().replaceAll(':', '');
  if (flag && !/^[a-f0-9]{64}$/.test(expectedSigner || '')) {
    throw new Error('Set MOBILESUB_SIGNER_SHA256 to the pinned release certificate fingerprint.');
  }
  const apkInfo = await inspectApk(apk, expectedSigner);
  const digest = await hashApk(apk);
  const prefix = base.pathname.slice(1);
  const file = `releases/${apkInfo.versionCode}/MobileSub-${apkInfo.versionCode}-${digest.sha256}.apk`;
  const manifest = { schemaVersion: 1, ...apkInfo, apkUrl: new URL(file, base).href, ...digest, publishedAt: new Date().toISOString() };
  const json = JSON.stringify(manifest, null, 2);
  validateManifest(json, new URL('latest.json', base));
  if (flag) await publish(apk, manifest, base, prefix, prefix + file);
  else console.log(json);
}

try {
  await main(process.argv.slice(2));
} catch (error) {
  console.error(error.message);
  process.exitCode = 1;
}

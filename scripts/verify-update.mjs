import { createHash } from 'node:crypto';
import { createReadStream } from 'node:fs';
import { readFile } from 'node:fs/promises';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

export const PACKAGE_NAME = 'com.thanadet.mobilesub';
export const APK_TYPE = 'application/vnd.android.package-archive';
export const MAX_MANIFEST_BYTES = 32 * 1024;
const MAX_APK_BYTES = 512 * 1024 * 1024;

export function httpsUrl(value) {
  const url = new URL(value);
  if (url.protocol !== 'https:' || url.username || url.password || url.hash) {
    throw new Error('Expected an HTTPS URL without credentials or a fragment.');
  }
  return url;
}

export function validateManifest(raw, manifestUrl) {
  if (Buffer.byteLength(raw) > MAX_MANIFEST_BYTES) throw new Error('Manifest exceeds 32 KiB.');
  const manifest = JSON.parse(raw);
  if (!manifest || manifest.schemaVersion !== 1 || manifest.packageName !== PACKAGE_NAME ||
      !Number.isInteger(manifest.versionCode) || manifest.versionCode < 1 ||
      manifest.versionCode > 2_100_000_000 ||
      typeof manifest.versionName !== 'string' ||
      !/^[0-9A-Za-z][0-9A-Za-z._+-]{0,63}$/.test(manifest.versionName) ||
      !Number.isInteger(manifest.minSdk) || manifest.minSdk < 29 || manifest.minSdk > 100 ||
      !Number.isInteger(manifest.bytes) || manifest.bytes < 1 || manifest.bytes > MAX_APK_BYTES ||
      typeof manifest.sha256 !== 'string' || !/^[a-f0-9]{64}$/.test(manifest.sha256) ||
      typeof manifest.apkUrl !== 'string' ||
      typeof manifest.publishedAt !== 'string' ||
      !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,9})?Z$/.test(manifest.publishedAt) ||
      !Number.isFinite(Date.parse(manifest.publishedAt))) {
    throw new Error('Manifest fields are missing or invalid.');
  }
  const apkUrl = httpsUrl(manifest.apkUrl);
  if (!apkUrl.pathname.endsWith('.apk') || (manifestUrl && apkUrl.origin !== manifestUrl.origin)) {
    throw new Error('APK must be an HTTPS .apk on the manifest origin.');
  }
  return manifest;
}

async function digestStream(stream, maxBytes) {
  const hash = createHash('sha256');
  let bytes = 0;
  for await (const chunk of stream) {
    bytes += chunk.byteLength;
    if (bytes > maxBytes) throw new Error('APK exceeds the expected size.');
    hash.update(chunk);
  }
  return { bytes, sha256: hash.digest('hex') };
}

export function hashApk(file) {
  return digestStream(createReadStream(file), MAX_APK_BYTES);
}

function assertApkMatches(manifest, actual) {
  if (actual.bytes !== manifest.bytes || actual.sha256 !== manifest.sha256) {
    throw new Error('APK size or SHA-256 does not match the manifest.');
  }
}

export async function readRemoteManifest(url) {
  const response = await fetch(url, {
    redirect: 'error',
    cache: 'no-store',
    headers: { Accept: 'application/json' },
    signal: AbortSignal.timeout(20_000),
  });
  if (response.status !== 200 || !response.body) {
    throw new Error(`Manifest request returned HTTP ${response.status}.`);
  }
  let bytes = 0;
  const chunks = [];
  for await (const chunk of response.body) {
    bytes += chunk.byteLength;
    if (bytes > MAX_MANIFEST_BYTES) throw new Error('Manifest exceeds 32 KiB.');
    chunks.push(chunk);
  }
  return validateManifest(Buffer.concat(chunks).toString('utf8'), url);
}

export async function verifyRemoteApk(manifest) {
  const response = await fetch(httpsUrl(manifest.apkUrl), {
    redirect: 'error',
    headers: { 'Accept-Encoding': 'identity' },
    signal: AbortSignal.timeout(180_000),
  });
  if (response.status !== 200 || !response.body) {
    throw new Error(`APK request returned HTTP ${response.status}.`);
  }
  const contentLength = response.headers.get('content-length');
  if (contentLength !== null && Number(contentLength) !== manifest.bytes) {
    await response.body.cancel();
    throw new Error('APK Content-Length does not match the manifest.');
  }
  assertApkMatches(manifest, await digestStream(response.body, manifest.bytes));
}

async function main(args) {
  if (args[0] === '--help') {
    console.log('Usage: node scripts/verify-update.mjs <https-manifest-url | manifest-file> [local-apk]');
    return;
  }
  const [source, localApk] = args;
  if (!source || args.length > 2) throw new Error('Pass a manifest URL or file. See --help.');
  if (/^https?:\/\//i.test(source)) {
    const manifest = await readRemoteManifest(httpsUrl(source));
    await verifyRemoteApk(manifest);
    if (localApk) assertApkMatches(manifest, await hashApk(localApk));
    console.log(`Verified public APK ${manifest.versionName} (${manifest.versionCode}), ${manifest.bytes} bytes, SHA-256 ${manifest.sha256}`);
  } else {
    const manifest = validateManifest(await readFile(source, 'utf8'));
    if (localApk) {
      assertApkMatches(manifest, await hashApk(localApk));
      console.log(`Manifest and local APK match for version ${manifest.versionName}.`);
    } else {
      console.log(`Manifest schema is valid for version ${manifest.versionName}.`);
    }
  }
}

if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
  try {
    await main(process.argv.slice(2));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}

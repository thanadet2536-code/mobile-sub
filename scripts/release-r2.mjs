#!/usr/bin/env node
// ปล่อย MobileSub APK + latest.json ขึ้น Cloudflare R2
// ใช้: node scripts/release-r2.mjs --apk <path> --version <x.y.z> --code <n> --notes "<ภาษาไทย>"
// ต้องล็อกอิน wrangler ด้วยบัญชีเจ้าของ bucket school-apps-updates ไว้ก่อน
import { createHash } from "node:crypto";
import { readFileSync, writeFileSync, mkdtempSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { spawnSync } from "node:child_process";

const BUCKET = "school-apps-updates";
const PREFIX = "mobile-sub";
const BASE_URL = `https://updates.krusabai.com/${PREFIX}`;

function arg(name) {
  const i = process.argv.indexOf(`--${name}`);
  if (i === -1 || !process.argv[i + 1]) {
    console.error(`ขาด --${name}`);
    process.exit(1);
  }
  return process.argv[i + 1];
}

const apkPath = arg("apk");
const versionName = arg("version");
const versionCode = Number(arg("code"));
const notes = arg("notes");

if (!/^\d+\.\d+\.\d+$/.test(versionName)) {
  console.error(`version ต้องเป็น x.y.z ได้รับ: ${versionName}`);
  process.exit(1);
}
if (!Number.isInteger(versionCode) || versionCode <= 0) {
  console.error(`code ต้องเป็นจำนวนเต็มบวก ได้รับ: ${versionCode}`);
  process.exit(1);
}

const apk = readFileSync(apkPath);
const sha256 = createHash("sha256").update(apk).digest("hex");
const sizeBytes = apk.length;
const apkName = `MobileSub-v${versionName}.apk`;
const apkUrl = `${BASE_URL}/${apkName}`;

console.log(`APK: ${apkPath}`);
console.log(`ขนาด: ${sizeBytes} bytes`);
console.log(`SHA-256: ${sha256}`);
console.log(`ปลายทาง: ${apkUrl}`);

function wranglerPut(localPath, key, contentType) {
  const res = spawnSync(
    "npx",
    ["wrangler", "r2", "object", "put", `${BUCKET}/${key}`,
     "--file", localPath, "--content-type", contentType, "--remote"],
    { stdio: "inherit" },
  );
  if (res.status !== 0) {
    console.error(`อัปโหลด ${key} ไม่สำเร็จ หยุดทันที ไม่แตะ latest.json`);
    process.exit(res.status ?? 1);
  }
}

async function headOk(url, expectedSize) {
  const res = await fetch(url, { method: "HEAD" });
  if (!res.ok) return false;
  const len = Number(res.headers.get("content-length"));
  return !expectedSize || len === expectedSize;
}

// 1) อัป APK ก่อนเสมอ
wranglerPut(apkPath, `${PREFIX}/${apkName}`, "application/vnd.android.package-archive");
if (!(await headOk(apkUrl, sizeBytes))) {
  console.error("ตรวจ APK ปลายทางไม่ผ่าน (เปิดไม่ได้หรือขนาดไม่ตรง) ไม่เขียน latest.json");
  process.exit(1);
}
console.log("APK บน R2 ตรวจแล้ว ขนาดตรง");

// 2) เขียน latest.json เป็นขั้นสุดท้าย
const manifest = {
  versionName,
  versionCode,
  apkUrl,
  sha256,
  sizeBytes,
  releaseNotesTh: notes,
  minSupportedVersionCode: 0,
  forceUpdate: false,
  publishedAt: new Date().toISOString(),
};
const dir = mkdtempSync(join(tmpdir(), "mobilesub-release-"));
const manifestPath = join(dir, "latest.json");
try {
  writeFileSync(manifestPath, JSON.stringify(manifest, null, 2) + "\n");
  wranglerPut(manifestPath, `${PREFIX}/latest.json`, "application/json");
} finally {
  rmSync(dir, { recursive: true, force: true });
}

// 3) ตรวจซ้ำจากโดเมนสาธารณะ
const live = await (await fetch(`${BASE_URL}/latest.json`, { cache: "no-store" })).json();
if (live.versionCode !== versionCode || live.sha256 !== sha256 || live.sizeBytes !== sizeBytes) {
  console.error("manifest บน R2 ไม่ตรงกับที่ปล่อย ตรวจด้วยมือทันที", live);
  process.exit(1);
}
console.log(`ปล่อยสำเร็จ MobileSub v${versionName} (code ${versionCode})`);
console.log(`Manifest: ${BASE_URL}/latest.json`);

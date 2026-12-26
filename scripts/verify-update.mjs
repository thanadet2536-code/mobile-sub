#!/usr/bin/env node
// ตรวจ manifest และ APK บน R2 ว่าตรงกันจริง
// ใช้: node scripts/verify-update.mjs
const MANIFEST_URL = "https://updates.krusabai.com/mobile-sub/latest.json";

const res = await fetch(MANIFEST_URL, { cache: "no-store" });
if (res.status === 404) {
  console.log("ยังไม่มี manifest บน R2 (404) — ปกติก่อนปล่อยรุ่นแรก");
  process.exit(0);
}
if (!res.ok) {
  console.error(`โหลด manifest ไม่ได้ HTTP ${res.status}`);
  process.exit(1);
}
const m = await res.json();
console.log("Manifest:", JSON.stringify(m, null, 2));

const required = ["versionName", "versionCode", "apkUrl", "sha256", "sizeBytes"];
for (const key of required) {
  if (m[key] === undefined || m[key] === "") {
    console.error(`manifest ขาดช่อง ${key}`);
    process.exit(1);
  }
}
if (!/^[0-9a-f]{64}$/.test(m.sha256)) {
  console.error("sha256 รูปแบบไม่ถูกต้อง");
  process.exit(1);
}

const head = await fetch(m.apkUrl, { method: "HEAD" });
if (!head.ok) {
  console.error(`APK เปิดไม่ได้ HTTP ${head.status}: ${m.apkUrl}`);
  process.exit(1);
}
const len = Number(head.headers.get("content-length"));
if (len !== m.sizeBytes) {
  console.error(`ขนาด APK ไม่ตรง manifest: ไฟล์จริง ${len} manifest ${m.sizeBytes}`);
  process.exit(1);
}
console.log(`ผ่าน: v${m.versionName} (code ${m.versionCode}) ขนาด ${len} bytes ตรง manifest`);
console.log("หมายเหตุ: สคริปต์นี้ตรวจขนาด ไม่ได้ดาวน์โหลดทั้งไฟล์มาเทียบ SHA-256");

# อัปเดต MobileSub ผ่าน Cloudflare R2

MobileSub อ่าน `latest.json` จาก URL HTTPS ที่กำหนดตอน build ด้วย `MOBILESUB_UPDATE_MANIFEST_URL` รองรับทั้ง Gradle property และ environment variable ถ้าเว้นว่าง แอปใช้ซับได้ตามปกติโดยปิดการตรวจอัปเดต ขณะนี้ยังไม่มี URL R2 ของโครงการใน repo [การตั้งค่า Gradle](../app/build.gradle.kts)

## ตั้งค่า URL และลายเซ็น

1. เลือกโดเมน HTTPS สาธารณะที่ชี้ไปยัง bucket และเส้นทางคงที่ เช่น `https://updates.example.com/mobilesub/` ตั้งกฎ CDN ให้เคารพ `Cache-Control: no-store` ของ `latest.json` และให้ URL ของ APK ตอบไฟล์ตรง คำขออัปเดตใช้โดเมนเดียวกันกับ manifest [โดเมนสาธารณะของ R2](https://developers.cloudflare.com/r2/buckets/public-buckets/)
2. กำหนด `MOBILESUB_UPDATE_MANIFEST_URL` เป็น URL เต็มของ `latest.json` ก่อน build APK ตัวแรกที่จะอยู่ในช่องทางอัปเดต ใช้ `applicationId` เดิม `com.thanadet.mobilesub` และเพิ่ม `versionCode` ทุกครั้งที่ปล่อยรุ่น
3. เซ็น APK ด้วย keystore ประจำที่เก็บและสำรองนอก repo ใช้ใบรับรองใบเดิมในการทดสอบอัปเดตทับและในการปล่อยจริง APK ที่ใช้ package suffix สำหรับทดสอบติดตั้งแยกจากรุ่นแจก [การเซ็น APK](https://developer.android.com/studio/publish/app-signing)

## สัญญาไฟล์ manifest

| ช่อง | ความหมาย |
| --- | --- |
| `schemaVersion` | เวอร์ชันโครงสร้าง ปัจจุบันคือ `1` |
| `packageName` | ต้องตรงกับ package ของ MobileSub รุ่นแจก |
| `versionCode`, `versionName` | อ่านจาก APK ที่เซ็นแล้ว แอปใช้ `versionCode` ตัดสินว่ามีรุ่นใหม่ |
| `minSdk` | API ขั้นต่ำจาก APK แอปเสนออัปเดตเมื่อ Android ของเครื่องรองรับ |
| `apkUrl` | URL HTTPS บน origin เดียวกับ manifest เส้นทางผูกกับ versionCode และ SHA-256 ของไฟล์ |
| `bytes`, `sha256` | ขนาดจริงเป็นไบต์และ SHA-256 ตัวพิมพ์เล็ก 64 หลักของ APK |
| `publishedAt` | เวลาที่จัดทำ manifest ใน UTC |

[latest.json.example](../update/latest.json.example) ใช้เป็นตัวอย่างโครงสร้าง เมื่อจะเผยแพร่ให้สคริปต์อ่านค่าจาก APK จริง

## ตรวจและปล่อยรุ่น

ใช้ Node.js 22 ขึ้นไป, JDK และ Android SDK Build Tools ซึ่งมี `aapt2` และ `apksigner.jar` กำหนด `ANDROID_HOME` หรือ `ANDROID_BUILD_TOOLS` ให้ชี้ไปยังเครื่องมือที่ติดตั้งแล้ว คำสั่งแรกตรวจลายเซ็น อ่าน package/version/minSdk และพิมพ์ manifest ในเครื่อง

```powershell
node scripts/release-r2.mjs .\app\build\outputs\apk\release\app-release.apk https://updates.example.com/mobilesub/
node scripts/verify-update.mjs update/latest.json.example
```

สำหรับการเผยแพร่จริง ให้ใช้ AWS CLI v2 ที่รองรับ conditional write และข้อมูลยืนยันตัวตน R2 ของ bucket ผ่าน credential chain ของ AWS CLI เช่น `AWS_PROFILE` หรือ secrets ใน CI กำหนด `R2_ACCOUNT_ID`, `R2_BUCKET` และ `MOBILESUB_SIGNER_SHA256` ซึ่งเป็น fingerprint SHA-256 ของใบรับรองที่ใช้เซ็นรุ่นแจก แล้วใช้ URL ฐานจริงแทนโดเมนตัวอย่าง [AWS CLI สำหรับ R2](https://developers.cloudflare.com/r2/examples/aws/aws-cli/), [การเขียนแบบมีเงื่อนไขใน R2](https://developers.cloudflare.com/r2/api/s3/api/#object-level-operations)

```powershell
node scripts/release-r2.mjs .\app\build\outputs\apk\release\app-release.apk https://updates.example.com/mobilesub/ --publish
node scripts/verify-update.mjs https://updates.example.com/mobilesub/latest.json
```

สคริปต์อัปโหลด APK ไปที่เส้นทางถาวรก่อน ตรวจขนาดและ SHA-256 จาก URL สาธารณะ แล้วอัปโหลด `latest.json` เป็นขั้นสุดท้ายด้วยเงื่อนไข ETag เพื่อป้องกันการเขียนทับขณะมีคนปล่อยอีกรุ่นพร้อมกัน ถ้าคำสั่งหยุดหลังอัปโหลด APK แล้ว ใช้คำสั่งเดิมซ้ำได้เมื่อไฟล์ APK ยังเป็นไบต์ชุดเดิม คำสั่งตรวจ URL จะอ่าน manifest และดาวน์โหลด APK เพื่อยืนยันขนาดกับ SHA-256 อีกครั้ง

## การอัปเดตบนโทรศัพท์

เมื่อตั้ง URL แล้ว WorkManager ตรวจรุ่นโดยประมาณวันละครั้งเมื่อเชื่อมเครือข่ายและเก็บข้อมูลรุ่นใหม่ไว้ในเครื่อง ผู้ใช้กดตรวจเองจากหน้าตั้งค่าได้ เมื่อผู้ใช้เลือกติดตั้ง แอปตรวจขนาด, SHA-256, package, เวอร์ชัน, API ขั้นต่ำ และใบรับรองของ APK ก่อนเปิดหน้าติดตั้งของ Android การอนุญาตให้ MobileSub ติดตั้งแอปจากแหล่งนี้และการยืนยันติดตั้งขึ้นกับการตั้งค่าระบบ [สิทธิ์ติดตั้ง APK](https://developer.android.com/reference/android/content/pm/PackageManager#canRequestPackageInstalls())

ก่อนระบุว่าเฟส 4 ผ่าน ให้ลองติดตั้ง APK รุ่นก่อนจากช่องทางจริง โหลดโมเดลและเก็บประวัติหนึ่งเซสชัน จากนั้นปล่อย APK ใหม่ที่เซ็นด้วยใบเดิมและมี versionCode สูงกว่า ทดสอบอัปเดตผ่าน MobileSub บนเครื่องจริงแล้วตรวจว่าโมเดลและประวัติยังเปิดได้ การเผยแพร่ไปยัง R2 และการทดสอบบนโทรศัพท์ยังรอ bucket, URL และเครื่องจริง

## สิ่งที่ต้องมีก่อนปล่อยรุ่นแรก (ตรวจ 27 ธ.ค. 2569)

บนเครื่อง build ของ Kang ยังไม่มีสิ่งเหล่านี้ สคริปต์ทั้งสองรันได้ และ `node scripts/verify-update.mjs update/latest.json.example` ผ่าน แต่ยังไม่เคยมีการเผยแพร่ จึงต้องเตรียมให้ครบก่อนใช้ `--publish`

1. Bucket บน Cloudflare R2 พร้อมโดเมน HTTPS สาธารณะที่ตอบไฟล์ตรง และ URL ฐานที่ลงท้ายด้วย `/` ตามหัวข้อด้านบน
2. keystore ของรุ่นแจกที่เก็บนอก repo และสำรองอย่างน้อยสองที่ ใช้ใบเดียวกันตลอดอายุของ `com.thanadet.mobilesub` เพราะเมื่อเปลี่ยนใบแล้วจะอัปเดตทับไม่ได้อีก ตั้ง `MOBILESUB_KEYSTORE`, `MOBILESUB_STORE_PASSWORD`, `MOBILESUB_KEY_ALIAS` และ `MOBILESUB_KEY_PASSWORD` ในสภาพแวดล้อมของ shell ที่ build
3. `MOBILESUB_UPDATE_MANIFEST_URL` เป็น URL เต็มของ `latest.json` ต้องตั้งก่อนทุกครั้งที่ build APK รุ่นแจก เพราะ URL ถูกฝังใน `BuildConfig`
4. AWS CLI v2 ที่มีข้อมูลลับ R2 ใน credential chain พร้อม `R2_ACCOUNT_ID` และ `R2_BUCKET`
5. `MOBILESUB_SIGNER_SHA256` คือ fingerprint SHA-256 ของใบรับรองใน keystore ดูได้ด้วย `keytool -list -v -keystore <ไฟล์> -alias <ชื่อ>` แล้วอ่านบรรทัด SHA256 ให้ตัดเครื่องหมายทวิภาคออก
6. `versionCode` ใน [app/build.gradle.kts](../app/build.gradle.kts) สูงกว่ารุ่นล่าสุดที่ปล่อย

ลำดับคือ build รุ่นแจกด้วย `.\gradlew.bat :app:assembleRelease` แล้วรัน `node scripts/release-r2.mjs .\app\build\outputs\apk\release\app-release.apk <URL ฐาน>` โดยไม่มี `--publish` เพื่อตรวจว่า manifest ที่พิมพ์ออกมาถูกต้อง จากนั้นจึงเพิ่ม `--publish` และปิดท้ายด้วย `node scripts/verify-update.mjs <URL ฐาน>/latest.json` APK รุ่นทดสอบที่เซ็นด้วยกุญแจทดสอบใช้แพ็กเกจ `com.thanadet.mobilesub.test` และสคริปต์จะปฏิเสธ เพราะตรวจว่าแพ็กเกจต้องเป็นของรุ่นแจก

เมื่อ 27 ธ.ค. 2569 การ build รุ่น 0.1.1 บนเครื่อง Kang สร้าง `app-release-unsigned.apk` ได้ แต่ยังไม่เซ็นเพราะไม่มี keystore และไม่มี URL ของ manifest ในตัว ไฟล์นี้จึงยังใช้ปล่อยไม่ได้ R8 คงชื่อคลาส JNI ของ sherpa-onnx, JNA, Vosk และ registrar ของ ML Kit ไว้ครบ และ `lib/arm64-v8a` อยู่ในไฟล์ครบแปดไฟล์ ต้อง build ใหม่หลังเตรียมข้อ 2 และข้อ 3 ครบ

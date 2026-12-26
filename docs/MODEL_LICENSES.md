# ใบอนุญาตโมเดล MobileSub

บันทึกนี้อ้างอิง LiveSub `v1.6.0` (`a6617901610cb21cc311044aa2c0b30113cf5c1d`) และชุดโมเดลที่ MobileSub ใช้สำหรับอังกฤษ จีนกลาง และญี่ปุ่นเป็นไทย รุ่น MobileSub เปิดให้เลือกโมเดลถอดเสียง SenseVoice ร่วมกันทั้งสามภาษา ตัวเลขและ SHA-256 ด้านล่างมาจากข้อมูลของผู้เผยแพร่และโค้ดโหลดโมเดลของ LiveSub ยังต้องวัดการทำงานจริงบนโทรศัพท์ [รุ่น LiveSub v1.6.0](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/releases/tag/v1.6.0) · [รายการโมเดลในซอร์สต้นทาง](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/app/src/main/java/com/example/asr/ModelManager.kt#L285)

## สิ่งที่ติดมากับ APK และสิ่งที่ดาวน์โหลดภายหลัง

| ส่วนประกอบ | วิธีได้รับใน LiveSub v1.6.0 | ใบอนุญาตหรือข้อกำหนด |
| --- | --- | --- |
| โค้ดแอป LiveSub | คอมไพล์ใน APK | MIT ของ Dilipkumar R |
| Sherpa-ONNX สำหรับ Android | Gradle รวมไลบรารีจาก `com.bihe0832.android:lib-sherpa-onnx:8.6.10` ใน APK | Apache-2.0 ตามข้อมูล Maven ของ AAR และใบอนุญาตของ Sherpa-ONNX ต้นทาง |
| SenseVoiceSmall INT8 และ `tokens.txt` | ดาวน์โหลด archive ปี 2024 จาก GitHub Releases ของ k2-fsa เมื่อเลือกโมเดล | FunASR Model License v1.1 สำหรับน้ำหนักโมเดล ตรวจเงื่อนไขของคำศัพท์ก่อนนำไฟล์ไปแจกเอง |
| Silero VAD v4 | ดาวน์โหลด `silero_vad.onnx` รุ่นแปลง 16 kHz จาก k2-fsa | MIT ของ Silero VAD คงเครดิตของผู้แปลง |
| GTCRN | ดาวน์โหลด `gtcrn_simple.onnx` จาก k2-fsa เมื่อเปิดลดเสียงรบกวน | MIT ของ Rong Xiaobin คงเครดิตของผู้แปลง |
| Google ML Kit | SDK Translate `17.0.3` และ Language ID `17.0.6` เป็น dependency ของ APK ส่วนชุดแปลภาษาดาวน์โหลดโดย SDK จาก Google | ข้อกำหนด ML Kit, Google APIs และการแสดงเครดิต Google Translate |

แหล่งอ้างอิงของรุ่นที่ใช้ทดลอง [ใบอนุญาต LiveSub](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/LICENSE) · [Gradle ของแอป](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/app/build.gradle.kts) · [เวอร์ชัน dependency](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/gradle/libs.versions.toml) · [วิธีดาวน์โหลดใน LiveSub](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/README.md#speech-models)

## SenseVoiceSmall INT8

เจ้าของโมเดลเผยแพร่คำชี้แจงแบบระบุ commit ว่า FunASR Model License v1.1 อนุญาตให้ใช้น้ำหนัก SenseVoiceSmall เชิงพาณิชย์ แปลงเป็น ONNX หรือ INT8 และแจกน้ำหนักเดิมหรือที่แปลงแล้วได้ภายใต้เงื่อนไขของสัญญา คำตอบจาก FunASR เมื่อ 24 ธ.ค. 2569 ระบุถึงไฟล์ INT8 ฉบับแปลงที่ปักหมุดไว้ด้วย [คำชี้แจงของ SenseVoice](https://github.com/QwenAudio/SenseVoice/blob/afc10c303fc1ceaeef62428616e87dc57231b8ee/MODEL_LICENSE.md) · [ฉบับที่มากับโมเดลทางการ](https://huggingface.co/FunAudioLLM/SenseVoiceSmall/blob/37eb610a0f8e8874c0aa105e382b34996df7180d/MODEL_LICENSE.md) · [คำตอบของ FunASR](https://github.com/modelscope/FunASR/issues/3715)

ข้อ 2.2 กำหนดให้ระบุแหล่งที่มา ผู้สร้าง และคงชื่อ `SenseVoiceSmall` ใส่เครดิต FunAudioLLM / FunASR, Alibaba Group และระบุ k2-fsa เป็นผู้แปลงในหน้าเกี่ยวกับ คำชี้แจงแนะนำให้แนบสำเนาสัญญาและที่มาเมื่อแจกน้ำหนัก ข้อ 4.2 และข้อ 6 ยังใช้ตามสัญญา ข้อ 6 ระบุการมีผลของฉบับแก้ไขและถือว่าการใช้งานต่อเป็นการยอมรับ จึงควรตรวจฉบับล่าสุดก่อนเผยแพร่ [สัญญาและตัวอย่างเครดิตจากเจ้าของ](https://github.com/QwenAudio/SenseVoice/blob/afc10c303fc1ceaeef62428616e87dc57231b8ee/MODEL_LICENSE.md#commercial-use-of-sensevoicesmall)

ไฟล์ `tokens.txt` มาจากการเขียนรายการคำและรหัสของ tokenizer ของโมเดลเดิม คำชี้แจงของเจ้าของระบุให้ตรวจเงื่อนไขคำศัพท์และส่วนประกอบอื่นแยกจากน้ำหนัก ยังไม่พบเงื่อนไขเฉพาะที่ยืนยันการนำไฟล์คำศัพท์นี้ไปแจกต่อ เฟส 0 ให้ LiveSub โหลดทั้ง archive จากผู้เผยแพร่ฉบับแปลงตามปกติ การเผยแพร่ทั้ง archive จาก R2 หรือแนบใน APK ต้องตรวจสิทธิ์ของทุกไฟล์ใน archive เพิ่ม [สคริปต์แปลงคำศัพท์](https://huggingface.co/csukuangfj/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-2024-07-17/blob/6a65851692da9706cbddfac66ea9b96ebb1dee21/export-onnx.py#L192) · [ขอบเขตคำชี้แจงของเจ้าของ](https://github.com/QwenAudio/SenseVoice/blob/afc10c303fc1ceaeef62428616e87dc57231b8ee/MODEL_LICENSE.md#commercial-use-of-sensevoicesmall)

- Archive ที่ LiveSub ใช้คือ `sherpa-onnx-sense-voice-zh-en-ja-ko-yue-int8-2024-07-17.tar.bz2` ขนาด `163002883` ไบต์ หรือประมาณ 155 MiB ตามซอร์ส LiveSub ค่า SHA-256 ที่ GitHub Releases แสดงคือ `7d1efa2138a65b0b488df37f8b89e3d91a60676e416f515b952358d83dfd347e` [ไฟล์ของ k2-fsa](https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-int8-2024-07-17.tar.bz2) · [รายการ release assets](https://github.com/k2-fsa/sherpa-onnx/releases/expanded_assets/asr-models)
- ฉบับแปลงบน Hugging Face ระบุ revision `2365baeacb507f821a0c8120fcee3d484dba7a07` น้ำหนัก `model.int8.onnx` ขนาด `239233841` ไบต์ มี SHA-256 `c71f0ce00bec95b07744e116345e33d8cbbe08cef896382cf907bf4b51a2cd51` ส่วน `tokens.txt` มี SHA-256 `f449eb28dc567533d7fa59be34e2abca8784f771850c78a47fb731a31429a1dc` ตามรายการที่ FunASR ยืนยัน [น้ำหนักที่ระบุ revision](https://huggingface.co/csukuangfj/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-2024-07-17/blob/2365baeacb507f821a0c8120fcee3d484dba7a07/model.int8.onnx) · [รายการ hash และคำยืนยัน](https://github.com/modelscope/FunASR/issues/3715)

## Silero VAD และ GTCRN

- **Silero VAD** เฟส 0 ใช้ฉบับที่ k2-fsa แปลงจาก v4 และเก็บเฉพาะ 16 kHz ขนาดประมาณ 629 KiB ค่า SHA-256 ใน release ตรงกับที่ LiveSub ตรวจตอนดาวน์โหลด `9e2449e1087496d8d4caba907f23e0bd3f78d91fa552479bb9c23ac09cbb1fd6` MIT อนุญาตให้ใช้เชิงพาณิชย์และแจกต่อโดยคงข้อความลิขสิทธิ์และใบอนุญาตของ Silero [ใบอนุญาต v4](https://github.com/snakers4/silero-vad/blob/v4.0/LICENSE) · [ข้อมูลรุ่นแปลง](https://k2-fsa.github.io/sherpa/onnx/vad/silero-vad.html) · [รายการ release assets](https://github.com/k2-fsa/sherpa-onnx/releases/expanded_assets/asr-models)
- **GTCRN** ผู้สร้างเผยแพร่ `gtcrn_simple.onnx` ใน repo ที่ใช้ MIT ส่วนไฟล์ที่ LiveSub โหลดเป็นฉบับที่ k2-fsa เพิ่ม metadata ค่า SHA-256 ที่ LiveSub ตรวจคือ `e77603ac0c23dac3227dd2d7135b3a585cbee2679048aecfa886657d3ae1b534` บันทึกว่าใช้โหมดลดเสียงรบกวนระดับใดตอนทดสอบ และคงข้อความลิขสิทธิ์กับใบอนุญาต MIT หากนำไปแจกต่อ [ไฟล์ของผู้สร้าง](https://github.com/Xiaobin-Rong/gtcrn/blob/main/stream/onnx_models/gtcrn_simple.onnx) · [ใบอนุญาต GTCRN](https://github.com/Xiaobin-Rong/gtcrn/blob/main/LICENSE) · [สคริปต์เพิ่ม metadata ของ k2-fsa](https://github.com/k2-fsa/sherpa-onnx/blob/master/scripts/gtcrn/add_meta_data.py) · [ค่า hash ใน LiveSub](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/app/src/main/java/com/example/asr/ModelManager.kt#L479)

## Google ML Kit Translation

Google รองรับอังกฤษ จีน ญี่ปุ่น และไทย ชุดแปลติดตั้งผ่าน SDK แล้วแปลได้บนเครื่องโดยไม่ต้องต่อเน็ต จีนและญี่ปุ่นเป็นไทยใช้ภาษาอังกฤษเป็นภาษากลางตามที่ Google ระบุ ชุดแปลภาษาละประมาณ 30 MB เป็นค่าจากเอกสาร SDK การปักหมุด `17.0.3` ระบุเวอร์ชัน SDK เอกสาร API ให้ดาวน์โหลด ดูรายการ และลบชุดภาษา โดยไม่มี API สาธารณะที่ระบุ revision ของน้ำหนัก SHA-256 หรือการ resume และ progress รายไบต์ให้แอปควบคุม ใช้ระบบของ SDK สำหรับไฟล์ชุดภาษา เงื่อนไข Google ห้ามพยายามสกัดโมเดลตามที่ระบุในสัญญา [API Android](https://developers.google.com/ml-kit/language/translation/android) · [ภาษาที่รองรับ](https://developers.google.com/ml-kit/language/translation/translation-language-support) · [การแปลผ่านอังกฤษ](https://developers.google.com/ml-kit/language/translation) · [ข้อกำหนด ML Kit](https://developers.google.com/ml-kit/terms)

หากใช้ SDK นี้ในรุ่นแจก ให้ทำตามข้อกำหนดเครดิต Google Translate ที่อ้างถึงในแนวทาง ML Kit รวมถึงเครดิตที่เห็นได้ข้างผลแปลบนซับลอยและรายละเอียดในคำอธิบายแอปหรือคู่มือตามที่ข้อกำหนดใช้กับแอป [แนวทาง ML Kit Translation](https://developers.google.com/ml-kit/language/translation/translation-terms) · [แนวทางแสดงเครดิต Google Translate](https://docs.cloud.google.com/translate/attribution)

Google ระบุว่าข้อมูลที่ส่งเข้า API และผลแปลประมวลผลในเครื่อง แต่ SDK อาจติดต่อ Google และส่งข้อมูลวัดการใช้งาน เช่น ภาษาที่ตั้งไว้และข้อมูลวินิจฉัยของแอปหรืออุปกรณ์ ข้อนี้ขัดกับข้อกำหนดในแผนถ้า «ไม่มี analytics» หมายถึงรวม SDK ภายนอกด้วย การทดสอบในโหมดเครื่องบินหลังโหลดชุดภาษาพิสูจน์การทำงานออฟไลน์ เมื่อโทรศัพท์ออนไลน์ยังต้องเปิดเผยพฤติกรรม SDK หากข้อกำหนดเดิมหมายถึงไม่มีการส่งข้อมูลวัดการใช้งานทุกกรณี ต้องเลือกตัวแปลที่เข้ากันได้ก่อนกำหนดรุ่นแจก [ความเป็นส่วนตัว ML Kit](https://developers.google.com/ml-kit/terms#privacy) · [รายการข้อมูลของ SDK Android](https://developers.google.com/ml-kit/android-data-disclosure#translate)

## ไลบรารีถอดเสียงที่มากับ APK

LiveSub ใช้ AAR ที่เผยแพร่โดย Android App Factory โดย Maven Central ระบุ Apache-2.0 โปรเจกต์ Sherpa-ONNX ต้นทางใช้ Apache-2.0 เช่นกัน ก่อนแจก APK จาก fork ให้ตรวจ AAR และไฟล์ native ที่บรรจุจริง ระบุรุ่นของ Sherpa-ONNX และ ONNX Runtime ภายใน พร้อมแนบใบอนุญาตและ NOTICE ที่ใช้กับไฟล์เหล่านั้น ตรวจรายการ dependency ของ APK ทั้งหมด รวม Vosk และ JNA ที่ LiveSub ประกาศไว้ด้วย [AAR ใน Maven Central](https://central.sonatype.com/artifact/com.bihe0832.android/lib-sherpa-onnx) · [ใบอนุญาต Sherpa-ONNX](https://github.com/k2-fsa/sherpa-onnx/blob/master/LICENSE) · [ONNX Runtime Third-Party Notices](https://github.com/microsoft/onnxruntime/blob/main/ThirdPartyNotices.txt) · [dependency ใน Gradle ของ LiveSub](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/app/build.gradle.kts)

## ก่อนเผยแพร่ MobileSub

1. ยืนยันรายการไฟล์ของ APK ที่ build จริง และทดลองหยุดดาวน์โหลด โหลดต่อ และทำให้ไฟล์เสียบนโทรศัพท์ MobileSub ตรวจทั้งขนาดและ SHA-256 ของ archive SenseVoice ก่อนแตกไฟล์ การตรวจ archive ครอบคลุมน้ำหนักและคำศัพท์ภายใน MobileSub คงการตรวจ SHA-256 ตอนดาวน์โหลด Silero และ GTCRN จากต้นทางด้วย [ตัวจัดการโมเดลใน MobileSub](../app/src/main/java/com/example/asr/ModelManager.kt) · [ตัวจัดการโมเดลใน LiveSub](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/app/src/main/java/com/example/asr/ModelManager.kt)
2. แสดงเครดิตและใบอนุญาตที่ตรงกับโมเดลและไลบรารีที่ใช้จริงในหน้าเกี่ยวกับ คง MIT ของ LiveSub หากนำโค้ดไปใช้ และตรวจสิทธิ์ของคำศัพท์หรือไฟล์อื่นเพิ่มเติมก่อนแนบหรือโฮสต์ซ้ำ
3. ตัดสินข้อกำหนดเรื่องข้อมูลวินิจฉัยของ SDK และขอบเขตการตรวจ hash/progress ของชุดแปลก่อนเลือก ML Kit สำหรับรุ่นแจก จากนั้นทดสอบพฤติกรรมออฟไลน์ของระบบที่เลือกบนโทรศัพท์จริง

หากเพิ่มโมเดลถอดเสียงอื่นในอนาคต เช่น Zipformer, Moonshine หรือ Vosk ให้ตรวจเงื่อนไขของไฟล์นั้นก่อนเปิดใช้ [รายการและใบอนุญาตโมเดลที่ LiveSub ระบุ](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator/blob/v1.6.0/README.md#speech-models)

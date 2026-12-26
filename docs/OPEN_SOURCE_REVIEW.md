# สำรวจโอเพนซอร์สแนวเดียวกันบน GitHub

สำรวจ 26 ธ.ค. 2569 ด้วย GitHub search หลายคำค้น (live captions android translation overlay, LiveSub android subtitles, whisper android live subtitles translation, android floating subtitles translate, sherpa-onnx android live caption) ตัวเลขดาวและวันอัปเดตล่าสุดเป็นภาพ ณ วันสำรวจ

## สรุปสั้น

มีคนทำแนวนี้แจกฟรีแล้วหลายตัว และมีตัวที่ตรงกับที่เราต้องการเกือบทั้งหมด ไม่ควรเริ่มจากศูนย์โดยไม่ลองของเดิมก่อน ตัวที่ควรเอาไปพิสูจน์ในเฟส 0 คือ **R-Dilipkumar/LiveSub-Offline-Translator** (MIT, Kotlin) เพราะเป็นสูตรเดียวกันเป๊ะ: จับเสียงในโทรศัพท์หรือไมค์ ถอดเสียงในเครื่องด้วย Sherpa-ONNX แปลในเครื่องด้วย ML Kit ขึ้นซับลอยทับแอปอื่น และรองรับภาษาปลายทางของ ML Kit ซึ่งรวมไทย

## ตารางเปรียบเทียบตัวหลัก

| โปรเจกต์ | ดาว | ใบอนุญาตโค้ด | อัปเดตล่าสุด | จุดที่ตรง/ไม่ตรงกับเรา |
| --- | ---: | --- | --- | --- |
| [R-Dilipkumar/LiveSub-Offline-Translator](https://github.com/R-Dilipkumar/LiveSub-Offline-Translator) | 29 | MIT | 24 ธ.ค. 2569 | ตรงที่สุด: Kotlin/Compose, เสียงในเครื่อง+ไมค์, Sherpa-ONNX, ML Kit 59 ภาษารวมไทย, ซับลอย, ประวัติ, Quick Settings tile, มี release หลายรุ่น โมเดล SenseVoice เด่นญี่ปุ่น/จีน/เกาหลี โหมดทันทีมีโมเดลหลายภาษารวม EN/ZH/JA |
| [MagNorns/LiveSub](https://github.com/MagNorns/LiveSub) | 9 | MIT | 20 ธ.ค. 2569 | Android+macOS, SenseVoice/Whisper, ปลายทางมีไทยใน preset, มีโหมด BYOK คลาวด์ แต่โครงรวมสองแพลตฟอร์มและเส้นทางแปลฟรีในตัวไม่ชัดเท่า ML Kit ต้องตรวจโค้ดก่อนเชื่อ |
| [siam38/LiveSub-Pro](https://github.com/siam38/LiveSub-Pro) | 4 | MIT | 12 พ.ย. 2569 | สูตรเดียวกัน Sherpa-ONNX + ML Kit แต่ใหม่และเล็กกว่า และมีโฟลเดอร์ชื่อ `keystore` ใน repo เป็นสัญญาณให้ระวังเรื่องการจัดการกุญแจ ไม่เลือกเป็นฐาน |
| [DR1N0/loud-caption](https://github.com/DR1N0/loud-caption) | 7 | MIT | 20 ต.ค. 2569 | Flutter, SenseVoice+Silero VAD, แปลในเครื่องด้วยโมเดล Hy-MT2 ขนาดราว 1.08 GB เน้นฟังเสียงรอบตัวตัวอักษรใหญ่ ไม่ใช่ซับลอยทับหนัง โมเดลแปลหนักมากสำหรับมือถือทั่วไป |
| [zmxhot/InstantCaption](https://github.com/zmxhot/InstantCaption) | 49 | Apache-2.0 | 19 ต.ค. 2569 | แปลสดด้วย LLM ในเครื่องและ NPU แนวคิดน่าสนใจแต่หนักและผูกกับฮาร์ดแวร์ ไม่เหมาะเป็นฐานรุ่นแรก |
| [samoylenkodmitry/live-captions](https://github.com/samoylenkodmitry/live-captions) | 8 | ไม่มีใบอนุญาต | 6 มิ.ย. 2569 | ไม่มีไฟล์ LICENSE แปลว่าไม่มีสิทธิ์คัดลอกโค้ดไปใช้ต่อ อ่านเป็นแนวคิดได้เท่านั้น ห้ามยกโค้ดมา |
| [SoCalled-Panda/livelens](https://github.com/SoCalled-Panda/livelens) | 2 | GPL-3.0 | 2 ก.ย. 2569 | ใช้โค้ดแล้วงานต่อยอดต้องเป็น GPL ด้วย ไม่เข้ากับแผน MIT ของเรา ข้าม |
| [b1aNaa/samsung-live-caption-translator](https://github.com/b1aNaa/samsung-live-caption-translator) | 2 | MIT | 1 ธ.ค. 2569 | แปลข้อความจาก Live Caption ของระบบ Samsung อีกชั้น แนวคิดเลี่ยงปัญหา DRM น่าสนใจสำหรับเฟสหลัง แต่ผูกกับเครื่อง Samsung และภาษาจำกัด |

เครื่องมือพื้นฐานที่ทุกตัวใช้ร่วมกันและเราจะใช้ด้วย:

- [k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) — Apache-2.0 เอนจินถอดเสียงในเครื่อง มีตัวอย่าง Android และคลังโมเดล
- [ggml-org/whisper.cpp](https://github.com/ggml-org/whisper.cpp) — MIT ทางเลือกถอดเสียงอีกสาย แต่การสตรีมสดต้องประกอบเองมากกว่า Sherpa-ONNX

## ข้อสรุปและทางที่เลือก

1. **เฟส 0 ลองตัวจริงก่อนเขียนเอง** build และติดตั้ง LiveSub-Offline-Translator บนโทรศัพท์ผู้ใช้ ทดสอบอังกฤษ จีน ญี่ปุ่น → ไทย ด้วยคลิปจริง วัดความหน่วง ความเข้าใจ แบตและความร้อน
2. **ถ้าผ่าน** ต่อยอดแบบ fork ภายใต้ MIT เก็บประกาศลิขสิทธิ์และเครดิตต้นทางไว้ครบ แล้วเปลี่ยนชื่อ แพ็กเกจ UI ภาษาไทย ค่าเริ่มต้นสามภาษา และระบบอัปเดต R2 ของเรา การ fork ต้องทำบนคอมผู้พัฒนาและบันทึกที่มาของโค้ดใน repo ให้ชัด
3. **ถ้าไม่ผ่าน** (ช้า แปลไทยแย่ หรือโครงโค้ดดูแลยาก) เขียนเองแบบ native ตามแผน โดยใช้โปรเจกต์เหล่านี้เป็นแบบอ้างอิงเชิงสถาปัตยกรรม ไม่คัดลอกโค้ดที่ไม่มีสิทธิ์
4. **ใบอนุญาตโมเดลแยกจากใบอนุญาตโค้ด** โค้ด MIT ไม่ได้แปลว่าโมเดลทุกตัวใช้เชิงพาณิชย์ได้ SenseVoice, Moonshine บางภาษา, Kroko และโมเดลอื่นมีเงื่อนไขของตัวเอง ต้องทำตารางใบอนุญาตโมเดลในเฟส 0 ก่อนตัดสินโมเดลค่าเริ่มต้น

## สิ่งที่ยังไม่ได้พิสูจน์จากการสำรวจนี้

- ยังไม่ได้ build หรือติดตั้งโปรเจกต์ใดบนโทรศัพท์จริงของผู้ใช้ คุณภาพซับไทยและความเร็วบนเครื่องนั้นยังเป็นคำถามเปิดของเฟส 0
- ตัวเลขขนาดโมเดลและความสามารถใน README ต้นทางยังไม่ได้วัดซ้ำ
- ยังไม่ได้อ่านโค้ดต้นทางทุกบรรทัด การตัดสิน fork ต้องหลังอ่านโครงโค้ดและลอง build จริง

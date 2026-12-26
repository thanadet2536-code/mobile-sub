package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.i18n.UiLanguage
import com.example.i18n.UiLocale
import com.example.i18n.uiLanguageName
import com.example.i18n.uiText
import com.example.ui.languagePairLabel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * MobileSub opens in Thai, whatever language the phone uses: the texts a Thai user meets on the
 * way to Japanese subtitles are Thai too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29, 34], qualifiers = "en")
class ThaiInterfaceTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun theInterfaceOpensInThai() {
        assertEquals(UiLanguage.THAI, UiLocale.get(context))
        assertEquals("เริ่มซับสด", uiText(R.string.start_subtitles))
        assertEquals("ตั้งค่า", uiText(R.string.tab_settings))
        assertEquals("ซับลอย", uiText(R.string.subtitles))
        assertEquals("ตั้งค่าขั้นสูง", uiText(R.string.developer_settings))
    }

    @Test
    fun theThreeLanguagesAreNamedInThai() {
        assertEquals("อังกฤษ", uiLanguageName("en"))
        assertEquals("จีนกลาง", uiLanguageName("zh"))
        assertEquals("ญี่ปุ่น", uiLanguageName("ja"))
        assertEquals("ไทย", uiLanguageName("th"))
        assertEquals("ญี่ปุ่น → ไทย", languagePairLabel("ja", "th"))
    }

    @Test
    fun listeningAndItsProblemsAreExplainedInThai() {
        assertEquals("กำลังฟังเสียงในโทรศัพท์", uiText(R.string.capture_phone_audio))
        assertEquals("กำลังฟังผ่านไมโครโฟน", uiText(R.string.capture_microphone))
        assertEquals("ยังไม่ได้ดาวน์โหลด SenseVoice เปิดหน้าโมเดลเพื่อดาวน์โหลด", uiText(R.string.error_model_missing, "SenseVoice"))
        assertEquals("การถอดเสียงมีปัญหา (timeout) กดหยุดแล้วกดเริ่มอีกครั้ง", uiText(R.string.error_recognition, "timeout"))
        // The floating subtitles and the language pickers
        assertEquals("กำลังฟัง…", uiText(R.string.overlay_listening))
        assertEquals("หยุดและปิด", uiText(R.string.overlay_close))
        assertEquals("ภาษาที่พูดคือภาษาอะไร", uiText(R.string.picker_spoken_title))
        assertEquals("ไม่มีภาษาที่ชื่อ “Klingon” ที่นี่", uiText(R.string.picker_none, "Klingon"))
    }

    @Test
    fun theQuickSettingsTileIsNamedMobileSub() {
        assertEquals("MobileSub", uiText(R.string.tile_label))
        assertEquals("เปิด", uiText(R.string.tile_on))
        assertEquals("ปิด", uiText(R.string.tile_off))
        assertEquals("MobileSub", context.getString(R.string.app_name))
    }
}

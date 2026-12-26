package com.example

import com.example.i18n.UiLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class UiLanguageTest {
    @Test
    fun recognizesSupportedLanguageTagsWithOrWithoutRegion() {
        assertEquals(UiLanguage.ENGLISH, UiLanguage.fromTag("en"))
        assertEquals(UiLanguage.ENGLISH, UiLanguage.fromTag("en-GB"))
        assertEquals(UiLanguage.RUSSIAN, UiLanguage.fromTag("ru"))
        assertEquals(UiLanguage.RUSSIAN, UiLanguage.fromTag("ru-RU"))
        assertEquals(UiLanguage.THAI, UiLanguage.fromTag("th"))
        assertEquals(UiLanguage.THAI, UiLanguage.fromTag("th-TH"))
        assertEquals("", UiLanguage.SYSTEM.tag)
    }

    @Test
    fun unknownOrAbsentLanguageFallsBackToSystem() {
        for (tag in listOf(null, "", "de", "auto", "und")) {
            assertEquals(UiLanguage.SYSTEM, UiLanguage.fromTag(tag))
        }
    }
}

package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** A text missing in one language shows up in English; a missing "%1$s" crashes or loses a name. */
class TranslatedTextsTest {
    private fun resFolder(folder: String): File =
        listOf("src/main/res", "app/src/main/res").map { File(it, folder) }.first { it.exists() }

    private fun texts(folder: String): Map<String, String> {
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(resFolder(folder), "strings.xml")).getElementsByTagName("string")
        return (0 until nodes.length).associate { nodes.item(it).attributes.getNamedItem("name").nodeValue to nodes.item(it).textContent }
    }

    /** Every string of a folder, over all of its files. */
    private fun allTexts(folder: String): Map<String, String> =
        resFolder(folder).listFiles { file -> file.extension == "xml" }.orEmpty()
            .flatMap { file ->
                val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getElementsByTagName("string")
                (0 until nodes.length).map { nodes.item(it).attributes.getNamedItem("name").nodeValue to nodes.item(it).textContent }
            }
            .toMap()

    private val english = texts("values")
    private val russian = texts("values-ru")

    private val placeholder = Regex("%(\\d)\\$[sd]")

    @Test
    fun everyTextExistsInBothLanguages() {
        assertEquals(english.keys.sorted(), russian.keys.sorted())
        assertTrue(russian.values.none { it.isBlank() })
    }

    @Test
    fun bothLanguagesFillInTheSameValues() {
        for ((name, text) in english) {
            val expected = placeholder.findAll(text).map { it.value }.toSet()
            assertEquals(name, expected, placeholder.findAll(russian.getValue(name)).map { it.value }.toSet())
        }
    }

    // ---- Thai: the language MobileSub opens in ----

    private val englishAll = allTexts("values")
    private val thaiAll = allTexts("values-th")

    @Test
    fun everyTextIsTranslatedIntoThai() {
        // A missing Thai text would show up in English in the middle of a Thai screen
        assertEquals(emptySet<String>(), englishAll.keys - thaiAll.keys)
        assertEquals(emptySet<String>(), thaiAll.keys - englishAll.keys)
        assertTrue(thaiAll.values.none { it.isBlank() })
    }

    @Test
    fun thaiFillsInTheSameValues() {
        for ((name, text) in englishAll) {
            val expected = placeholder.findAll(text).map { it.value }.toSet()
            assertEquals(name, expected, placeholder.findAll(thaiAll.getValue(name)).map { it.value }.toSet())
        }
    }

    @Test
    fun theAppIsNeverCalledLiveSubOutsideTheCredits() {
        val mentionsLiveSub = englishAll.filterValues { it.contains("LiveSub") }.keys
        // The license of the code this app is built on has to stay visible
        assertEquals(setOf("mobile_about_credits"), mentionsLiveSub)
        assertEquals(setOf("mobile_about_credits"), thaiAll.filterValues { it.contains("LiveSub") }.keys)
    }

    @Test
    fun percentSignsMatchHowTheTextIsUsed() {
        for ((name, text) in english.toList() + russian.toList()) {
            val withoutValues = text.replace(Regex("%\\d\\$[sd]"), "")
            if (withoutValues != text) assertTrue(name, !withoutValues.replace("%%", "").contains('%'))
            else assertTrue(name, !text.contains("%%"))
        }
    }
}

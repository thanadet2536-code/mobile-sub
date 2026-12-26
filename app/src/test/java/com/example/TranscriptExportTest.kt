package com.example

import com.example.data.TranscriptEntity
import com.example.data.TranscriptExportFormat
import com.example.data.writeTranscriptExport
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.StringWriter

class TranscriptExportTest {
    private fun caption(time: Long, translation: String) = TranscriptEntity(
        originalText = "Hello", translatedText = translation,
        sourceLanguage = "en", targetLanguage = "th", timestamp = time
    )

    @Test
    fun `SRT cues start relative to capture and never overlap`() {
        val out = StringWriter()
        writeTranscriptExport(out, listOf(caption(1_800, "สวัสดี"), caption(2_100, "เจอกัน")), 1_000, TranscriptExportFormat.SRT)
        assertEquals("1\n00:00:00,800 --> 00:00:01,100\nสวัสดี\n\n2\n00:00:01,100 --> 00:00:04,100\nเจอกัน\n\n", out.toString())
    }

    @Test
    fun `legacy TXT starts at its first cue and includes original speech`() {
        val out = StringWriter()
        writeTranscriptExport(out, listOf(caption(4_200, "สวัสดี"), caption(8_000, "")), null, TranscriptExportFormat.TXT)
        assertEquals("[00:00:00.000]\nสวัสดี\nHello\n\n[00:00:03.800]\nHello\n\n", out.toString())
    }
}

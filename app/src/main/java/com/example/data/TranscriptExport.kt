package com.example.data

import java.io.Writer
import java.util.Locale

enum class TranscriptExportFormat(val mimeType: String, val extension: String) {
    SRT("application/x-subrip", "srt"),
    TXT("text/plain", "txt")
}

fun writeTranscriptExport(
    output: Writer,
    captions: List<TranscriptEntity>,
    sessionStartedAt: Long?,
    format: TranscriptExportFormat
) {
    val entries = captions.mapNotNull { caption ->
        val translated = cleanCaption(caption.translatedText)
        val original = cleanCaption(caption.originalText)
        val text = translated.ifBlank { original }
        if (text.isBlank()) null else ExportCaption(caption.timestamp, text, original)
    }
    val baseTime = sessionStartedAt ?: entries.firstOrNull()?.timestamp ?: return
    var lastStart = -1L
    val starts = entries.map { caption ->
        maxOf(caption.timestamp - baseTime, lastStart + 1).also { lastStart = it }
    }
    entries.forEachIndexed { index, caption ->
        val start = starts[index]
        val end = minOf(start + 3_000, starts.getOrElse(index + 1) { Long.MAX_VALUE })
        when (format) {
            TranscriptExportFormat.SRT -> {
                output.appendLine((index + 1).toString())
                output.appendLine("${formatTimestamp(start)} --> ${formatTimestamp(end)}")
                output.appendLine(caption.text)
            }
            TranscriptExportFormat.TXT -> {
                output.appendLine("[${formatTimestamp(start, separator = '.')}]")
                output.appendLine(caption.text)
                if (caption.original.isNotBlank() && caption.original != caption.text) {
                    output.appendLine(caption.original)
                }
            }
        }
        output.appendLine()
    }
}

private data class ExportCaption(val timestamp: Long, val text: String, val original: String)

private fun cleanCaption(text: String): String = text.lineSequence()
    .map(String::trim)
    .filter(String::isNotBlank)
    .joinToString("\n")

private fun formatTimestamp(milliseconds: Long, separator: Char = ','): String = String.format(
    Locale.ROOT,
    "%02d:%02d:%02d%c%03d",
    milliseconds / 3_600_000,
    milliseconds / 60_000 % 60,
    milliseconds / 1_000 % 60,
    separator,
    milliseconds % 1_000
)

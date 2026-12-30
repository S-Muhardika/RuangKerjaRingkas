package com.ruangkerja.companion.ocr

object OcrTextCleaner {

    private val BLANK_LINE_RUN = Regex("\n{3,}")

    fun clean(raw: String): String {
        val trimmedLines = raw.lines().joinToString("\n") { it.trimEnd() }
        val collapsed = trimmedLines.replace(BLANK_LINE_RUN, "\n\n")
        return collapsed.trim()
    }
}

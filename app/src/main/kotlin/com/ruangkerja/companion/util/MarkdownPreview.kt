package com.ruangkerja.companion.util

private val PREVIEW_HEADING = Regex("^#{1,6}\\s+")
private val PREVIEW_QUOTE = Regex("^>\\s?")
private val PREVIEW_CHECKLIST = Regex("^[-*]\\s\\[[ xX]]\\s")
private val PREVIEW_BULLET = Regex("^[-*]\\s+")
private val PREVIEW_NUMBERED = Regex("^\\d+\\.\\s+")
private val PREVIEW_HR = Regex("^(-{3,}|\\*{3,}|_{3,})$")
private val PREVIEW_IMAGE = Regex("!\\[[^\\]]*]\\([^)]*\\)")
private val PREVIEW_LINK = Regex("\\[([^\\]]*)]\\([^)]*\\)")
private val PREVIEW_BOLD = Regex("\\*\\*([^*]+)\\*\\*")
private val PREVIEW_STRIKE = Regex("~~([^~]+)~~")
private val PREVIEW_UNDERLINE = Regex("<u>([^<]*)</u>")
private val PREVIEW_INLINE_CODE = Regex("`([^`]*)`")
private val PREVIEW_WHITESPACE = Regex("\\s+")

internal fun markdownToPlainPreview(text: String): String {
    val cleanedLines = text.lines().mapNotNull { rawLine ->
        val trimmed = rawLine.trim()
        when {
            trimmed.isEmpty() -> null
            trimmed.startsWith("```") -> null
            PREVIEW_HR.matches(trimmed) -> null
            isTableRow(trimmed) -> null
            else -> trimmed
                .replace(PREVIEW_CHECKLIST, "")
                .replace(PREVIEW_HEADING, "")
                .replace(PREVIEW_QUOTE, "")
                .replace(PREVIEW_BULLET, "")
                .replace(PREVIEW_NUMBERED, "")
        }
    }
    val inlineStripped = cleanedLines.joinToString(" ")
        .replace(PREVIEW_IMAGE, "")
        .replace(PREVIEW_LINK, "$1")
        .replace(PREVIEW_BOLD, "$1")
        .replace(PREVIEW_STRIKE, "$1")
        .replace(PREVIEW_UNDERLINE, "$1")
        .replace(PREVIEW_INLINE_CODE, "$1")
    return inlineStripped.replace(PREVIEW_WHITESPACE, " ").trim()
}

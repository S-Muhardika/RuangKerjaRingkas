package com.ruangkerja.companion.editor.controller

private const val URL_PART = "\\((?:[^()]|\\([^)]*\\))*\\)"
private val IMAGE_MARKDOWN = Regex("!\\[[^\\]]*]$URL_PART")
private val CITATION_MARKDOWN = Regex("\\[\\[(\\d+)]]$URL_PART")
private val LINK_MARKDOWN = Regex("\\[([^\\]]*)]$URL_PART")
private val BLANK_RUN = Regex("\\n[ \\t]*(\\n[ \\t]*){2,}")

internal fun stripLinksForAi(text: String): String {
    if (!text.contains("](")) return text
    return text
        .replace(IMAGE_MARKDOWN, "")
        .replace(CITATION_MARKDOWN, "[$1]")
        .replace(LINK_MARKDOWN, "$1")
        .replace(BLANK_RUN, "\n\n")
        .trim()
}

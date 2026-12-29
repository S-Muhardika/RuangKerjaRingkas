package com.ruangkerja.companion.util

import com.ruangkerja.companion.data.db.Draft

private val FALLBACK_PREFIXES = listOf("Catatan", "Ringkasan", "Seputar", "Catatan Singkat")

fun generateChapterName(draft: Draft): String {
    val title = draft.title.trim()
    if (title.isNotBlank()) return title
    val firstLine = draft.content.trim().lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
    if (firstLine.isBlank()) return "${FALLBACK_PREFIXES.random()} ${DateUtils.formatDisplayDate(System.currentTimeMillis())}"
    val snippet = if (firstLine.length > 40) firstLine.take(40).trimEnd() + "…" else firstLine
    return "${FALLBACK_PREFIXES.random()} $snippet"
}

fun draftDisplayTitle(title: String, content: String, maxLen: Int = 60): String =
    title.ifBlank {
        content.trim().lineSequence().firstOrNull { it.isNotBlank() }?.take(maxLen) ?: "Draft Kosong"
    }

fun draftDisplayTitle(draft: Draft, maxLen: Int = 60): String =
    draftDisplayTitle(draft.title, draft.content, maxLen)

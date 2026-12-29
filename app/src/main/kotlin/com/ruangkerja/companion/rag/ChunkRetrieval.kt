package com.ruangkerja.companion.rag

import com.ruangkerja.companion.data.db.MaterialChunk
import kotlin.math.sqrt

private const val CHUNK_TARGET_SIZE = 900

private const val MIN_SPLIT_RATIO = 0.5

private fun findBreakPoint(text: String, limit: Int): Int? {
    val window = if (text.length <= limit) text else text.substring(0, limit)
    val minPos = (limit * MIN_SPLIT_RATIO).toInt()

    val blankLine = window.lastIndexOf("\n\n")
    if (blankLine >= minPos) return blankLine + 2

    val newline = window.lastIndexOf("\n")
    if (newline >= minPos) return newline + 1

    for (i in window.length - 1 downTo minPos) {
        val c = window[i]
        if ((c == '.' || c == '!' || c == '?') && (i + 1 >= window.length || window[i + 1].isWhitespace())) {
            return i + 1
        }
    }

    for (i in window.length - 1 downTo minPos) {
        if (window[i].isWhitespace()) return i + 1
    }

    return null
}

private fun safeCharCut(text: String, limit: Int): Int {
    val pos = limit.coerceAtMost(text.length)
    return if (pos in 1 until text.length &&
        Character.isHighSurrogate(text[pos - 1]) && Character.isLowSurrogate(text[pos])
    ) pos - 1 else pos
}

private fun splitOversizedParagraph(paragraph: String, maxSize: Int): List<String> {
    if (paragraph.length <= maxSize) return listOf(paragraph)

    val pieces = mutableListOf<String>()
    var remaining = paragraph
    while (remaining.length > maxSize) {
        val breakPos = findBreakPoint(remaining, maxSize) ?: safeCharCut(remaining, maxSize)
        val piece = remaining.substring(0, breakPos).trim()
        if (piece.isNotEmpty()) pieces.add(piece)
        remaining = remaining.substring(breakPos).trimStart()
    }
    if (remaining.isNotEmpty()) pieces.add(remaining)
    return pieces
}

private val BLANK_PARAGRAPH_BREAK = Regex("\n\\s*\n")

internal fun chunkText(text: String): List<String> {
    val paragraphs = text.split(BLANK_PARAGRAPH_BREAK).map { it.trim() }.filter { it.isNotBlank() }
    if (paragraphs.isEmpty()) return emptyList()

    val chunks = mutableListOf<String>()
    val current = StringBuilder()
    for (p in paragraphs) {
        for (piece in splitOversizedParagraph(p, CHUNK_TARGET_SIZE)) {
            if (current.isNotEmpty() && current.length + piece.length > CHUNK_TARGET_SIZE) {
                chunks.add(current.toString())
                current.clear()
            }
            if (current.isNotEmpty()) current.append("\n\n")
            current.append(piece)
        }
    }
    if (current.isNotEmpty()) chunks.add(current.toString())
    return chunks
}

private fun cosineSimilarity(a: List<Float>, b: List<Float>): Float {
    if (a.size != b.size || a.isEmpty()) return 0f
    var dot = 0f; var normA = 0f; var normB = 0f
    for (i in a.indices) {
        dot += a[i] * b[i]
        normA += a[i] * a[i]
        normB += b[i] * b[i]
    }
    val denom = sqrt(normA) * sqrt(normB)
    return if (denom == 0f) 0f else dot / denom
}

internal fun topKSimilar(queryEmbedding: List<Float>, chunks: List<MaterialChunk>, k: Int): List<MaterialChunk> =
    chunks
        .map { it to cosineSimilarity(queryEmbedding, it.embedding) }
        .sortedByDescending { it.second }
        .take(k)
        .map { it.first }

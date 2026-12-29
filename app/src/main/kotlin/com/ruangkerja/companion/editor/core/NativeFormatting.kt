package com.ruangkerja.companion.editor.core

internal data class StyledFormatResult(val text: String, val styles: List<InlineStyleRange>, val selectionStart: Int, val selectionEnd: Int)

internal fun lineBoundsAt(text: String, pos: Int): IntRange {
    val start = if (pos <= 0) 0 else text.lastIndexOf('\n', pos - 1).let { if (it == -1) 0 else it + 1 }
    val end = text.indexOf('\n', pos.coerceIn(0, text.length)).let { if (it == -1) text.length else it }
    return start..end
}

internal fun toggleInlineStyle(text: String, styles: List<InlineStyleRange>, selStart: Int, selEnd: Int, style: InlineStyle): StyledFormatResult {
    val lo = minOf(selStart, selEnd).coerceIn(0, text.length)
    val hi = maxOf(selStart, selEnd).coerceIn(0, text.length)
    if (lo == hi) return StyledFormatResult(text, styles, selStart, selEnd)

    val alreadyFullyCovered = styles.any { it.style == style && it.start <= lo && it.end >= hi }
    val newStyles = if (alreadyFullyCovered) {
        styles.flatMap { r ->
            if (r.style != style || r.end <= lo || r.start >= hi) listOf(r)
            else buildList {
                if (r.start < lo) add(r.copy(end = lo))
                if (r.end > hi) add(r.copy(start = hi))
            }
        }
    } else {
        val kept = styles.filterNot { it.style == style && it.start < hi && it.end > lo }
        kept + InlineStyleRange(lo, hi, style)
    }
    return StyledFormatResult(text, newStyles, lo, hi)
}

internal fun isInlineStyleActiveAt(styles: List<InlineStyleRange>, pos: Int, style: InlineStyle): Boolean =
    styles.any { it.style == style && pos >= it.start && pos < it.end }

internal fun headingLevelActiveAt(headingLines: List<HeadingLineMarker>, pos: Int): Int =
    headingLines.firstOrNull { pos >= it.start && pos <= it.end }?.level ?: 0

private fun shiftStyles(styles: List<InlineStyleRange>, fromPos: Int, delta: Int): List<InlineStyleRange> =
    styles.map { r ->
        val newStart = if (r.start >= fromPos) (r.start + delta).coerceAtLeast(fromPos) else r.start
        val newEnd = if (r.end >= fromPos) (r.end + delta).coerceAtLeast(fromPos) else r.end
        r.copy(start = newStart, end = newEnd)
    }.filter { it.start < it.end }

private val NUMBERED_PREFIX = Regex("^\\d+\\.\\s")

internal fun toggleBulletPrefix(text: String, styles: List<InlineStyleRange>, pos: Int): StyledFormatResult {
    val bounds = lineBoundsAt(text, pos)
    val lineStart = bounds.first; val lineEnd = bounds.last
    val line = text.substring(lineStart, lineEnd)
    val oldPrefixLen = when {
        line.startsWith("- ") -> 2
        else -> NUMBERED_PREFIX.find(line)?.value?.length ?: 0
    }
    val newLine = if (line.startsWith("- ")) line.removePrefix("- ") else "- " + line.drop(oldPrefixLen)
    val new = text.substring(0, lineStart) + newLine + text.substring(lineEnd)
    val delta = newLine.length - line.length
    val newStyles = shiftStyles(styles, lineStart, delta)
    val newPos = (pos + delta).coerceIn(lineStart, lineStart + newLine.length)
    return StyledFormatResult(new, newStyles, newPos, newPos)
}

internal fun toggleNumberedPrefix(text: String, styles: List<InlineStyleRange>, pos: Int): StyledFormatResult {
    val bounds = lineBoundsAt(text, pos)
    val lineStart = bounds.first; val lineEnd = bounds.last
    val line = text.substring(lineStart, lineEnd)
    val numberedMatch = NUMBERED_PREFIX.find(line)
    val newLine = if (numberedMatch != null) line.removePrefix(numberedMatch.value) else "1. " + line.removePrefix("- ")
    val new = text.substring(0, lineStart) + newLine + text.substring(lineEnd)
    val delta = newLine.length - line.length
    val newStyles = shiftStyles(styles, lineStart, delta)
    val newPos = (pos + delta).coerceIn(lineStart, lineStart + newLine.length)
    return StyledFormatResult(new, newStyles, newPos, newPos)
}

internal fun isBulletActiveAt(text: String, pos: Int): Boolean = text.substring(lineBoundsAt(text, pos).first, lineBoundsAt(text, pos).last).startsWith("- ")
internal fun isNumberedActiveAt(text: String, pos: Int): Boolean = NUMBERED_PREFIX.containsMatchIn(text.substring(lineBoundsAt(text, pos).first, lineBoundsAt(text, pos).last))

private fun mapPosAfterRemoval(p: Int, lo: Int, hi: Int, delta: Int): Int = when {
    p <= lo -> p
    p >= hi -> p - delta
    else -> lo
}

internal fun removeTextRangeWithStyles(text: String, styles: List<InlineStyleRange>, start: Int, end: Int): Pair<String, List<InlineStyleRange>> {
    val lo = start.coerceIn(0, text.length); val hi = end.coerceIn(0, text.length)
    if (lo >= hi) return text to styles
    val newText = text.removeRange(lo, hi)
    val delta = hi - lo
    val newStyles = styles.mapNotNull { r ->
        val newStart = mapPosAfterRemoval(r.start, lo, hi, delta)
        val newEnd = mapPosAfterRemoval(r.end, lo, hi, delta)
        if (newStart < newEnd) r.copy(start = newStart, end = newEnd) else null
    }
    return newText to newStyles
}

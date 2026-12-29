package com.ruangkerja.companion.editor.core

import android.graphics.Typeface
import android.text.Editable
import android.text.style.AbsoluteSizeSpan
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.text.style.UnderlineSpan
import android.util.DisplayMetrics
import android.util.TypedValue

private val ALIGN_TAG = Regex("^<(center|right)>(.*)</\\1>$")
private val CHECKLIST_MARKER = Regex("^-\\s\\[[ xX]]\\s")
private val NUMBERED_MARKER = Regex("^\\d+\\.\\s")

internal class LiveStylePalette(
    val accent: Int,
    val dim: Int,
    val muted: Int,
    val success: Int,
    val codeBg: Int
)

private class InlineBoldMarker : StyleSpan(Typeface.BOLD)
private class InlineItalicMarker : StyleSpan(Typeface.ITALIC)
private class InlineUnderlineMarker : UnderlineSpan()
private class InlineStrikethroughMarker : StrikethroughSpan()
private class InlineCodeTypefaceMarker : TypefaceSpan("monospace")
private class InlineCodeBgMarker(color: Int) : BackgroundColorSpan(color)

private class HeadingLineSpan(val level: Int)

internal fun applyLiveSpans(
    editable: Editable,
    inlineStyles: List<InlineStyleRange>,
    headingLines: List<HeadingLineMarker>,
    applied: MutableList<Any>,
    palette: LiveStylePalette,
    metrics: DisplayMetrics
) {
    applied.forEach { editable.removeSpan(it) }
    applied.clear()

    fun px(sp: Float): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, metrics).toInt().coerceAtLeast(1)
    fun add(span: Any, start: Int, end: Int) {
        if (start >= end || start < 0 || end > editable.length) return
        editable.setSpan(span, start, end, Editable.SPAN_EXCLUSIVE_EXCLUSIVE)
        applied.add(span)
    }

    for (r in inlineStyles) {
        when (r.style) {
            InlineStyle.Bold -> add(InlineBoldMarker(), r.start, r.end)
            InlineStyle.Italic -> add(InlineItalicMarker(), r.start, r.end)
            InlineStyle.Underline -> add(InlineUnderlineMarker(), r.start, r.end)
            InlineStyle.Strikethrough -> add(InlineStrikethroughMarker(), r.start, r.end)
            InlineStyle.Code -> {
                add(InlineCodeTypefaceMarker(), r.start, r.end)
                add(InlineCodeBgMarker(palette.codeBg), r.start, r.end)
            }
        }
    }

    for (h in headingLines) {
        if (h.start >= h.end || h.start < 0 || h.end > editable.length) continue
        val marker = HeadingLineSpan(h.level)
        editable.setSpan(marker, h.start, h.end, Editable.SPAN_EXCLUSIVE_INCLUSIVE)
        applied.add(marker)
        val size = when (h.level) { 1 -> 19f; 2 -> 17f; else -> 15f }
        add(StyleSpan(Typeface.BOLD), h.start, h.end); add(AbsoluteSizeSpan(px(size)), h.start, h.end); add(ForegroundColorSpan(palette.accent), h.start, h.end)
    }

    val text = editable.toString()
    val lines = text.split("\n")
    var offset = 0
    for (line in lines) {
        val lineStart = offset
        val lineEnd = offset + line.length
        when {
            CHECKLIST_MARKER.containsMatchIn(line) -> {
                val checked = line.trimStart().startsWith("- [x", ignoreCase = true)
                val markerLen = CHECKLIST_MARKER.find(line)!!.value.length
                add(ForegroundColorSpan(if (checked) palette.success else palette.muted), lineStart, (lineStart + markerLen).coerceAtMost(lineEnd))
                add(StyleSpan(Typeface.BOLD), lineStart, (lineStart + 2).coerceAtMost(lineEnd))
                if (checked) {
                    val contentStart = (lineStart + markerLen).coerceAtMost(lineEnd)
                    add(ForegroundColorSpan(palette.dim), contentStart, lineEnd)
                    add(StrikethroughSpan(), contentStart, lineEnd)
                }
            }
            line.startsWith("- ") || line.startsWith("* ") -> add(ForegroundColorSpan(palette.accent), lineStart, (lineStart + 2).coerceAtMost(lineEnd)).let { add(StyleSpan(Typeface.BOLD), lineStart, (lineStart + 2).coerceAtMost(lineEnd)) }
            NUMBERED_MARKER.containsMatchIn(line) -> {
                val markerLen = NUMBERED_MARKER.find(line)!!.value.length
                add(ForegroundColorSpan(palette.accent), lineStart, (lineStart + markerLen).coerceAtMost(lineEnd))
                add(StyleSpan(Typeface.BOLD), lineStart, (lineStart + markerLen).coerceAtMost(lineEnd))
            }
            line.trimStart().startsWith("```") -> { add(TypefaceSpan("monospace"), lineStart, lineEnd); add(ForegroundColorSpan(palette.muted), lineStart, lineEnd) }
            line.trimStart().startsWith("![") -> add(ForegroundColorSpan(palette.accent), lineStart, lineEnd)
            ALIGN_TAG.find(line) != null -> add(ForegroundColorSpan(palette.muted), lineStart, lineEnd)
            line.trimStart().startsWith("|") -> { add(TypefaceSpan("monospace"), lineStart, lineEnd); add(ForegroundColorSpan(palette.muted), lineStart, lineEnd); add(AbsoluteSizeSpan(px(12f)), lineStart, lineEnd) }
        }
        offset = lineEnd + 1
    }
}

internal fun extractInlineStyles(editable: Editable): List<InlineStyleRange> {
    val result = mutableListOf<InlineStyleRange>()
    editable.getSpans(0, editable.length, InlineBoldMarker::class.java).forEach { result.add(InlineStyleRange(editable.getSpanStart(it), editable.getSpanEnd(it), InlineStyle.Bold)) }
    editable.getSpans(0, editable.length, InlineItalicMarker::class.java).forEach { result.add(InlineStyleRange(editable.getSpanStart(it), editable.getSpanEnd(it), InlineStyle.Italic)) }
    editable.getSpans(0, editable.length, InlineUnderlineMarker::class.java).forEach { result.add(InlineStyleRange(editable.getSpanStart(it), editable.getSpanEnd(it), InlineStyle.Underline)) }
    editable.getSpans(0, editable.length, InlineStrikethroughMarker::class.java).forEach { result.add(InlineStyleRange(editable.getSpanStart(it), editable.getSpanEnd(it), InlineStyle.Strikethrough)) }
    editable.getSpans(0, editable.length, InlineCodeTypefaceMarker::class.java).forEach { result.add(InlineStyleRange(editable.getSpanStart(it), editable.getSpanEnd(it), InlineStyle.Code)) }
    return result.filter { it.start in 0..editable.length && it.end in 0..editable.length && it.start < it.end }
}

internal fun extractHeadingLines(editable: Editable): List<HeadingLineMarker> {
    val text = editable
    val result = mutableListOf<HeadingLineMarker>()
    editable.getSpans(0, editable.length, HeadingLineSpan::class.java).forEach { span ->
        val rawStart = editable.getSpanStart(span).coerceIn(0, editable.length)
        val rawEnd = editable.getSpanEnd(span).coerceIn(0, editable.length)
        if (rawStart >= rawEnd) return@forEach
        var nl = rawStart
        while (nl < editable.length && text[nl] != '\n') nl++
        val clippedEnd = minOf(rawEnd, nl)
        if (rawStart < clippedEnd) result.add(HeadingLineMarker(rawStart, clippedEnd, span.level))
    }
    return result
}

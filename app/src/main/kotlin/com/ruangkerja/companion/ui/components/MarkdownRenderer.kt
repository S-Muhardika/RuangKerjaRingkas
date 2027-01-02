package com.ruangkerja.companion.ui.components

import androidx.compose.animation.*
import com.ruangkerja.companion.util.TABLE_SEPARATOR_CELL
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.editor.core.underscoreCanClose
import com.ruangkerja.companion.editor.core.underscoreCanOpen
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.ui.assets.*

private val DEEP_HEADING = Regex("^#{4,6}\\s+")
private val ALIGN_TAG = Regex("^<(center|right)>(.*)</\\1>$")
private val CHECKLIST_MARKER = Regex("^-\\s\\[[ xX]]\\s")
private val NUMBERED_MARKER = Regex("^(\\d+)\\.\\s")
private val IMAGE_TAG = Regex("!\\[[^\\]]*]\\(([^)]+)\\)")
private val HR_LINE = Regex("^(-{3,}|\\*{3,}|_{3,})$")
private val LINK_TAG = Regex("\\[([^\\]]*)]\\(([^)]*)\\)")

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier, onImageClick: ((String) -> Unit)? = null) {
    val lines = remember(text) { text.split("\n") }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            when {
                line.trimStart().startsWith("```") -> {
                    val codeLines = mutableListOf<String>()
                    i++
                    while (i < lines.size && !lines[i].trimStart().startsWith("```")) { codeLines.add(lines[i]); i++ }
                    if (i < lines.size) i++
                    Box(Modifier.fillMaxWidth().background(AppBgMuted, RoundedCornerShape(Radius.card)).padding(10.dp)) {
                        Text(codeLines.joinToString("\n"), color = AppText, fontSize = 13.sp, fontFamily = FontFamily.Monospace, lineHeight = 18.sp)
                    }
                }
                line.trimStart().startsWith("|") -> {
                    val tableLines = mutableListOf<String>()
                    while (i < lines.size && lines[i].trimStart().startsWith("|")) { tableLines.add(lines[i]); i++ }
                    MarkdownTable(tableLines)
                }
                ALIGN_TAG.find(line) != null -> {
                    val m = ALIGN_TAG.find(line)!!
                    val align = if (m.groupValues[1] == "center") TextAlign.Center else TextAlign.End
                    Text(
                        mdInline(m.groupValues[2]), color = AppText, fontSize = 12.sp, lineHeight = 20.sp,
                        textAlign = align, modifier = Modifier.fillMaxWidth()
                    )
                    i++
                }
                line.startsWith("# ") -> {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)) {
                        Icon(RkrIcon.Bookmark.vector(), null, tint = AppAccent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(mdInline(line.drop(2)), color = AppAccent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    i++
                }
                line.startsWith("## ") -> {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 10.dp, bottom = 5.dp)) {
                        Icon(RkrIcon.Bookmark.vector(), null, tint = AppAccent, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(mdInline(line.drop(3)), color = AppAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    i++
                }
                line.startsWith("### ") -> { Text(mdInline(line.drop(4)), color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)); i++ }
                DEEP_HEADING.containsMatchIn(line) -> { Text(mdInline(line.replaceFirst(DEEP_HEADING, "")), color = AppText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp)); i++ }
                line.startsWith("> ") -> {
                    val quoteLines = mutableListOf(line.drop(2))
                    i++
                    while (i < lines.size && lines[i].startsWith("> ")) {
                        quoteLines.add(lines[i].drop(2))
                        i++
                    }
                    Row(Modifier.padding(vertical = 4.dp).height(IntrinsicSize.Min)) {
                        Box(Modifier.width(3.dp).fillMaxHeight().background(AppAccent.copy(alpha = 0.5f), RoundedCornerShape(2.dp)))
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            quoteLines.forEach { inner ->
                                val displayText = if (inner.startsWith("- ") || inner.startsWith("* ")) "•  " + inner.drop(2) else inner
                                Text(mdInline(displayText), color = AppTextMuted, fontSize = 12.sp, fontStyle = FontStyle.Italic, lineHeight = 20.sp)
                            }
                        }
                    }
                }
                HR_LINE.matches(line.trim()) -> { HorizontalDivider(color = AppBorder, modifier = Modifier.padding(vertical = 6.dp)); i++ }
                CHECKLIST_MARKER.containsMatchIn(line.trimStart()) -> {
                    val trimmed = line.trimStart()
                    val indentDp = ((line.length - trimmed.length) / 2 * 14).dp
                    val checked = trimmed.startsWith("- [x", ignoreCase = true)
                    val content = trimmed.replaceFirst(CHECKLIST_MARKER, "")
                    Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp, horizontal = indentDp)) {
                        Icon(
                            if (checked) RkrIcon.CheckboxChecked.vector() else RkrIcon.Checkbox.vector(), null,
                            tint = if (checked) Success else AppTextDim, modifier = Modifier.size(16.dp).padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            mdInline(content), color = if (checked) AppTextDim else AppText, fontSize = 12.sp, lineHeight = 20.sp,
                            textDecoration = if (checked) TextDecoration.LineThrough else null
                        )
                    }
                    i++
                }
                NUMBERED_MARKER.find(line.trimStart()) != null -> {
                    val trimmed = line.trimStart()
                    val indentDp = ((line.length - trimmed.length) / 2 * 14).dp
                    val m = NUMBERED_MARKER.find(trimmed)!!
                    val num = m.groupValues[1]
                    val content = trimmed.substring(m.value.length)
                    Row(Modifier.padding(vertical = 2.dp, horizontal = indentDp)) {
                        Text("$num.", color = AppAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.width(22.dp))
                        Text(mdInline(content), color = AppText, fontSize = 12.sp, lineHeight = 20.sp)
                    }
                    i++
                }
                line.trimStart().startsWith("- ") || line.trimStart().startsWith("* ") -> {
                    val trimmed = line.trimStart()
                    val indentDp = ((line.length - trimmed.length) / 2 * 14).dp
                    Row(Modifier.padding(vertical = 2.dp, horizontal = indentDp)) {
                        Box(Modifier.width(14.dp).height(20.dp), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(AppAccent))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(mdInline(trimmed.drop(2)), color = AppText, fontSize = 12.sp, lineHeight = 20.sp)
                    }
                    i++
                }
                line.trimStart().startsWith("![") -> {
                    val path = IMAGE_TAG.find(line)?.groupValues?.get(1)
                    if (path != null) NoteImage(path, Modifier.padding(vertical = 4.dp), onImageClick) else Text(line, color = AppTextDim, fontSize = 12.sp)
                    i++
                }
                line.isBlank() -> { Spacer(Modifier.height(4.dp)); i++ }
                else -> { Text(mdInline(line), color = AppText, fontSize = 12.sp, lineHeight = 20.sp); i++ }
            }
        }
    }
}

private fun mdInline(raw: String): AnnotatedString = buildAnnotatedString {
    var idx = 0
    while (idx < raw.length) {
        when {
            raw.startsWith("**", idx) -> {
                val end = raw.indexOf("**", idx + 2)
                if (end == -1) { append(raw.substring(idx)); idx = raw.length }
                else { withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(raw.substring(idx + 2, end)) }; idx = end + 2 }
            }
            raw.startsWith("<u>", idx) -> {
                val end = raw.indexOf("</u>", idx + 3)
                if (end == -1) { append(raw.substring(idx)); idx = raw.length }
                else { withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append(raw.substring(idx + 3, end)) }; idx = end + 4 }
            }
            raw.startsWith("~~", idx) -> {
                val end = raw.indexOf("~~", idx + 2)
                if (end == -1) { append(raw.substring(idx)); idx = raw.length }
                else { withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) { append(raw.substring(idx + 2, end)) }; idx = end + 2 }
            }
            raw.startsWith("`", idx) -> {
                val end = raw.indexOf("`", idx + 1)
                if (end == -1) { append(raw.substring(idx)); idx = raw.length }
                else { withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0x22FFFFFF))) { append(raw.substring(idx + 1, end)) }; idx = end + 1 }
            }
            raw.startsWith("[", idx) -> {
                val m = LINK_TAG.matchAt(raw, idx)
                if (m == null) { append(raw[idx]); idx++ }
                else {
                    val label = m.groupValues[1]
                    val url = m.groupValues[2]
                    val openable = url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)
                    if (openable) {
                        withLink(LinkAnnotation.Url(url)) {
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append(label) }
                        }
                    } else {
                        withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append(label) }
                    }
                    idx = m.range.last + 1
                }
            }
            (raw.startsWith("*", idx) && !raw.startsWith("**", idx)) || raw.startsWith("_", idx) -> {
                val marker = raw[idx]
                val validOpen = idx + 1 < raw.length && !raw[idx + 1].isWhitespace() &&
                    (marker != '_' || underscoreCanOpen(raw, idx))
                if (!validOpen) { append(raw[idx]); idx++; }
                else {
                    val end = raw.indexOf(marker, idx + 1)
                    val validClose = end != -1 && end > idx + 1 && !raw[end - 1].isWhitespace() &&
                        (marker != '_' || underscoreCanClose(raw, end))
                    if (!validClose) { append(raw[idx]); idx++ }
                    else { withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(raw.substring(idx + 1, end)) }; idx = end + 1 }
                }
            }
            else -> { append(raw[idx]); idx++ }
        }
    }
}

@Composable
fun MarkdownInlineText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    Text(
        mdInline(text), modifier = modifier, color = color, fontSize = fontSize, fontWeight = fontWeight,
        fontStyle = fontStyle, textAlign = textAlign, lineHeight = lineHeight, maxLines = maxLines, overflow = overflow
    )
}

private const val MAX_FITTED_COLUMNS = 4
private val WIDE_FIRST_COLUMN = 150.dp
private val WIDE_COLUMN = 96.dp

@Composable
private fun MarkdownTable(rawRows: List<String>) {
    val rows = rawRows.map { r -> r.trim().trim('|').split("|").map { it.trim() } }
    val isSeparator: (List<String>) -> Boolean = { r -> r.isNotEmpty() && r.all { it.isBlank() || TABLE_SEPARATOR_CELL.matches(it) } }
    val hasHeader = rows.firstOrNull()?.any { it.isNotBlank() } == true
    val dataRows = rows.filterIndexed { idx, r -> !(idx == 1 && isSeparator(r)) && (idx != 0 || hasHeader) }
    val wide = (dataRows.maxOfOrNull { it.size } ?: 0) > MAX_FITTED_COLUMNS
    val frame = if (wide) Modifier.horizontalScroll(rememberScrollState()) else Modifier.fillMaxWidth()
    Column(frame.padding(vertical = 4.dp).clip(RoundedCornerShape(Radius.card)).border(1.dp, AppAccent.copy(alpha = 0.4f), RoundedCornerShape(Radius.card))) {
        dataRows.forEachIndexed { rIdx, row ->
            val rowWidth = if (wide) Modifier else Modifier.fillMaxWidth()
            Row(rowWidth.height(IntrinsicSize.Min).then(if (hasHeader && rIdx == 0) Modifier.background(AppBgMuted) else Modifier)) {
                row.forEachIndexed { cIdx, cell ->
                    val size = if (!wide) Modifier.weight(1f) else Modifier.width(if (cIdx == 0) WIDE_FIRST_COLUMN else WIDE_COLUMN)
                    Box(size.fillMaxHeight().border(1.dp, AppAccent.copy(alpha = 0.25f)).padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text(mdInline(cell), color = AppText, fontSize = 12.sp, fontWeight = if (hasHeader && rIdx == 0) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}

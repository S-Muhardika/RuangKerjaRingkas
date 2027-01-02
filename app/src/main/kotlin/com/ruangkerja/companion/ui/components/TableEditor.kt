package com.ruangkerja.companion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.TABLE_SEPARATOR_CELL
import com.ruangkerja.companion.ui.assets.*

internal fun parseTableLines(lines: List<String>): List<List<String>> {
    val cells = lines.map { r -> r.trim().trim('|').split("|").map { it.trim() } }
    val isSeparator: (List<String>) -> Boolean = { r -> r.isNotEmpty() && r.all { it.isBlank() || TABLE_SEPARATOR_CELL.matches(it) } }
    return cells.filterIndexed { idx, r -> !(idx == 1 && isSeparator(r)) }
}

internal fun buildTableMarkdown(rows: List<List<String>>): String {
    if (rows.isEmpty()) return ""
    val colCount = rows.maxOf { it.size }
    val norm = rows.map { r -> r + List((colCount - r.size).coerceAtLeast(0)) { "" } }
    val header = "| " + norm[0].joinToString(" | ") + " |"
    val sep = "|" + List(colCount) { "---" }.joinToString("|") { it } + "|"
    val body = norm.drop(1).joinToString("\n") { "| " + it.joinToString(" | ") + " |" }
    return listOf(header, sep, body).filter { it.isNotBlank() }.joinToString("\n")
}

@Composable
internal fun TableGrid(rows: SnapshotStateList<SnapshotStateList<String>>, onDelete: () -> Unit, onFocus: (() -> Unit)? = null) {
    var activeCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp).graphicsLayer()) {
        Column(
            Modifier
                .horizontalScroll(rememberScrollState())
                .clip(RoundedCornerShape(Radius.card))
                .border(1.dp, AppBorder, RoundedCornerShape(Radius.card))
        ) {
            rows.forEachIndexed { rIdx, row ->
                if (rIdx > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(AppBorder))
                TableGridRow(
                    row = row,
                    header = rIdx == 0,
                    activeColumn = activeCell?.takeIf { it.first == rIdx }?.second ?: -1,
                    onActivate = { column -> activeCell = rIdx to column },
                    onLeave = { column -> if (activeCell == rIdx to column) activeCell = null },
                    onFocus = onFocus
                )
            }
        }
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            TableGridAction("Baris", RkrIcon.Add.vector()) {
                val cols = rows.firstOrNull()?.size ?: 2
                rows.add(mutableStateListOf(*Array(cols) { "" }))
            }
            TableGridAction("Kolom", RkrIcon.Add.vector()) { rows.forEach { r -> r.add("") } }
            Spacer(Modifier.weight(1f))
            TableGridAction("Hapus Tabel", RkrIcon.Delete.vector(), color = Danger, onClick = onDelete)
        }
    }
}

@Composable
private fun TableGridRow(
    row: SnapshotStateList<String>,
    header: Boolean,
    activeColumn: Int,
    onActivate: (Int) -> Unit,
    onLeave: (Int) -> Unit,
    onFocus: (() -> Unit)?
) {
    val style = TextStyle(color = AppText, fontSize = 13.sp, fontWeight = if (header) FontWeight.Bold else FontWeight.Normal)
    Row {
        row.forEachIndexed { cIdx, cell ->
            if (cIdx > 0) Box(Modifier.width(1.dp).background(AppBorder))
            val active = cIdx == activeColumn
            Box(
                Modifier
                    .width(120.dp)
                    .background(if (header) AppBgMuted else Color.Transparent)
                    .then(if (active) Modifier else Modifier.clickable { onActivate(cIdx) })
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                if (active) {
                    TableCellField(
                        value = cell,
                        style = style,
                        onChange = { row[cIdx] = it },
                        onFocus = onFocus,
                        onLeave = { onLeave(cIdx) }
                    )
                } else {
                    Text(cell, style = style, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun TableCellField(value: String, style: TextStyle, onChange: (String) -> Unit, onFocus: (() -> Unit)?, onLeave: () -> Unit) {
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    var hadFocus by remember { mutableStateOf(false) }
    val requester = remember { FocusRequester() }
    BasicTextField(
        value = if (field.text == value) field else TextFieldValue(value, TextRange(value.length)),
        onValueChange = { field = it; onChange(it.text) },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences),
        textStyle = style,
        cursorBrush = SolidColor(AppAccent),
        modifier = Modifier.fillMaxWidth().focusRequester(requester).onFocusChanged { state ->
            if (state.isFocused) {
                hadFocus = true
                onFocus?.invoke()
            } else if (hadFocus) onLeave()
        }
    )
    LaunchedEffect(Unit) { requester.requestFocus() }
}

@Composable
private fun TableGridAction(label: String, icon: ImageVector, color: Color = AppAccent, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(Radius.control)).clickable(onClick = onClick).padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(13.dp))
        Text(label, color = color, fontSize = 12.sp)
    }
}

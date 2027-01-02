package com.ruangkerja.companion.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.markdownToPlainPreview

@Composable
internal fun NotePickerChip(notes: List<Material>, selected: Set<String>, onChange: (Set<String>) -> Unit, modifier: Modifier = Modifier) {
    if (notes.size < 2) return
    var open by remember { mutableStateOf(false) }
    val chosen = notes.map { it.id }.filter { it in selected }.toSet()
    val all = chosen.isEmpty() || chosen.size == notes.size
    AssistChip(
        onClick = { open = true },
        modifier = modifier,
        label = { Text(if (all) "Semua catatan" else "${chosen.size} dari ${notes.size} catatan", fontSize = 12.sp) },
        leadingIcon = { Icon(RkrIcon.ContentMateri.vector(), null, modifier = Modifier.size(14.dp)) }
    )
    if (open) NotePickerDialog(notes, selected, onChange) { open = false }
}

@Composable
internal fun NotePickerDialog(notes: List<Material>, selected: Set<String>, onChange: (Set<String>) -> Unit, onDismiss: () -> Unit) {
    val chosen = notes.map { it.id }.filter { it in selected }.toSet()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih catatan") },
        text = {
            LazyColumn(Modifier.heightIn(max = 360.dp)) {
                item { NoteChoice("Semua catatan", chosen.isEmpty()) { onChange(emptySet()) } }
                items(notes, key = { it.id }) { note ->
                    val label = note.title.ifBlank { markdownToPlainPreview(note.content).take(40).ifBlank { "Tanpa Judul" } }
                    NoteChoice(label, note.id in chosen) { onChange(if (note.id in chosen) chosen - note.id else chosen + note.id) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Selesai") } }
    )
}

@Composable
private fun NoteChoice(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(Modifier.width(12.dp))
        Text(label, color = AppText, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

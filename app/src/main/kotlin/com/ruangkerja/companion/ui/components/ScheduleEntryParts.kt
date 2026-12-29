package com.ruangkerja.companion.ui.components

import androidx.compose.animation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.ruangkerja.companion.data.db.ScheduleEntry
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.ui.assets.*

@Composable
internal fun JadwalEntryRow(entry: ScheduleEntry, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.lg, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(RkrIcon.Clock.vector(), null, tint = AppAccent, modifier = Modifier.size(18.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.title, color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = buildString {
                if (entry.startTime.isNotBlank()) append(entry.startTime)
                if (entry.endTime.isNotBlank()) append(" – ${entry.endTime}")
                if (entry.location.isNotBlank()) { if (isNotEmpty()) append(" · "); append(entry.location) }
            }
            if (sub.isNotBlank()) Text(sub, color = AppTextMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp))
        }
        Icon(RkrIcon.ChevronRight.vector(), null, tint = AppTextDim, modifier = Modifier.size(16.dp))
    }
}

internal fun scheduleEntryMinutes(hhmm: String): Int {
    val parts = hhmm.split(":")
    val h = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 0
    val m = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
    return h.coerceIn(0, 23) * 60 + m.coerceIn(0, 59)
}

@Composable
internal fun ScheduleEntryDialog(
    initial: ScheduleEntry?,
    onDismiss: () -> Unit,
    onSave: (title: String, start: String, end: String, loc: String, days: Set<Int>) -> Unit,
    onDelete: (() -> Unit)?
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var startTime by remember(initial) { mutableStateOf(initial?.startTime ?: "") }
    var endTime by remember(initial) { mutableStateOf(initial?.endTime ?: "") }
    var location by remember(initial) { mutableStateOf(initial?.location ?: "") }
    var days by remember(initial) { mutableStateOf(initial?.daysOfWeek ?: emptySet()) }
    val dayLabels = listOf(1 to "Sen", 2 to "Sel", 3 to "Rab", 4 to "Kam", 5 to "Jum", 6 to "Sab", 7 to "Min")
    val valid = title.isNotBlank() && days.isNotEmpty()

    AppDialog(if (initial == null) "Jadwal Baru" else "Ubah Jadwal", onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column { EyebrowLabel("Nama", modifier = Modifier.padding(bottom = 6.dp)); AppInputFlat(title, { title = it }, "cth: Kerja Kelompok", caps = TextCaps.Words) }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Column(Modifier.weight(1f)) { EyebrowLabel("Jam Mulai", modifier = Modifier.padding(bottom = 6.dp)); AppInputFlat(startTime, { startTime = it }, "08:00", caps = TextCaps.None) }
                Column(Modifier.weight(1f)) { EyebrowLabel("Jam Selesai", modifier = Modifier.padding(bottom = 6.dp)); AppInputFlat(endTime, { endTime = it }, "Opsional", caps = TextCaps.None) }
            }
            Column { EyebrowLabel("Lokasi", modifier = Modifier.padding(bottom = 6.dp)); AppInputFlat(location, { location = it }, "Opsional", caps = TextCaps.Words) }
            Column {
                EyebrowLabel("Hari", modifier = Modifier.padding(bottom = 6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dayLabels.forEach { (num, label) ->
                        val selected = num in days
                        Box(
                            Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(Radius.control))
                                .background(if (selected) AppAccent else AppBgMuted)
                                .clickable { days = if (selected) days - num else days + num }
                                .padding(horizontal = 9.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else AppTextMuted,
                                fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                GhostBtn("Batal", onDismiss, Modifier.weight(1f))
                PrimaryBtn("Simpan", { if (valid) onSave(title, startTime, endTime, location, days) }, Modifier.weight(2f), enabled = valid)
            }
            if (onDelete != null) {
                Text(
                    "Hapus jadwal ini",
                    color = AppDanger, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onDelete).padding(top = 6.dp, bottom = 2.dp)
                )
            }
        }
    }
}

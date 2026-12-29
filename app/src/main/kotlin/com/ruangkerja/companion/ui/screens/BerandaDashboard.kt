package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.data.db.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*

@Composable
internal fun BerandaDashboard(
    greeting: String,
    lastChapterCard: Pair<Chapter, Workspace>?,
    tasks: List<Task>,
    tasksToday: List<Task>,
    todayScheduleEntries: List<ScheduleEntry>,
    materiTerbaru: List<MateriTerbaruRow>,
    onOpenChapter: (String) -> Unit,
    onToggleTask: (Task) -> Unit,
    onOpenDraft: () -> Unit,
    onOpenFavorit: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenTasks: () -> Unit,
    onAddSchedule: () -> Unit,
    onEditSchedule: (ScheduleEntry) -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xxl)) {
        GreetingHeader(greeting)
        TodoHariIniSection(tasksToday, onToggleTask)
        AksesCepatRow(onOpenDraft, onOpenFavorit, onOpenSchedule, onOpenTasks)
        lastChapterCard?.let { (ch, ws) -> LanjutkanCard(ch, ws, tasks) { onOpenChapter(ch.id) } }
        MateriTerbaruSection(materiTerbaru, onOpenChapter)
        JadwalHariIniSection(todayScheduleEntries, onAddSchedule, onEditSchedule)
    }
}

internal data class MateriTerbaruRow(val material: Material, val chapterName: String, val workspaceName: String)

@Composable
private fun GreetingHeader(greeting: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(greeting, color = AppText, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
        Text("Ini ringkasan aktivitasmu hari ini.", color = AppTextMuted, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun TodoHariIniSection(tasksToday: List<Task>, onToggle: (Task) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            EyebrowLabel("Todo Hari Ini")
            if (tasksToday.isNotEmpty()) Text("${tasksToday.count { it.status == 2 }}/${tasksToday.size} selesai", color = AppTextMuted, fontSize = 13.sp)
        }
        if (tasksToday.isEmpty()) {
            EmptyHint(RkrIcon.TodoList.vector(), "Tidak ada todo dengan tenggat hari ini.", modifier = Modifier.padding(top = 2.dp))
        } else {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(AppBgCard).border(1.dp, AppBorder, RoundedCornerShape(Radius.card))) {
                tasksToday.forEachIndexed { idx, t ->
                    if (idx > 0) HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
                    TodoHariIniRow(t, onToggle)
                }
            }
        }
    }
}

@Composable
private fun TodoHariIniRow(task: Task, onToggle: (Task) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onToggle(task) }.padding(horizontal = Spacing.lg, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            if (task.status == 2) RkrIcon.Success.vector() else RkrIcon.Radio.vector(),
            null, tint = if (task.status == 2) Success else if (task.status == 1) Warn else AppTextMuted, modifier = Modifier.size(20.dp)
        )
        Text(
            task.title, color = if (task.status == 2) AppTextDim else AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textDecoration = if (task.status == 2) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AksesCepatRow(onDraft: () -> Unit, onFavorit: () -> Unit, onKalender: () -> Unit, onTodoList: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        EyebrowLabel("Akses Cepat")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AksesCepatItem(RkrIcon.Draft.vector(), "Draft", Modifier.weight(1f), onClick = onDraft)
            AksesCepatItem(RkrIcon.Favorite.vector(), "Favorit", Modifier.weight(1f), onClick = onFavorit)
            AksesCepatItem(RkrIcon.Calendar.vector(), "Kalender", Modifier.weight(1f), onClick = onKalender)
            AksesCepatItem(RkrIcon.TodoList.vector(), "Todo List", Modifier.weight(1f), onClick = onTodoList)
        }
    }
}

@Composable
private fun AksesCepatItem(icon: ImageVector, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(Radius.card))
            .background(AppBgCard)
            .border(1.dp, AppBorder.copy(alpha = if (enabled) 0.5f else 0.25f), RoundedCornerShape(Radius.card))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconBox(icon, tint = if (enabled) AppAccent else AppTextDim, size = 36, shape = CircleShape)
        Spacer(Modifier.height(Spacing.sm))
        Text(label, color = if (enabled) AppText else AppTextDim, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LanjutkanCard(chapter: Chapter, workspace: Workspace, tasks: List<Task>, onClick: () -> Unit) {
    val wsTasks = remember(tasks, workspace.id) { tasks.filter { it.workspaceId == workspace.id } }
    val wsDone = wsTasks.count { it.status == 2 }
    val wsTotal = wsTasks.size
    val ratio = if (wsTotal > 0) wsDone.toFloat() / wsTotal else 0f
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(AppAccentSoft)
            .clickable(onClick = onClick)
            .padding(Spacing.lg)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("LANJUTKAN", color = AppAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Icon(RkrIcon.ChevronRight.vector(), null, tint = AppAccent, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(chapter.displayName, color = AppText, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Text(workspace.name, color = AppTextMuted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 1.dp))
        if (wsTotal > 0) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { if (ratio > 0f) ratio else 0.02f },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                color = AppAccent, trackColor = AppBg
            )
            Text("$wsDone/$wsTotal todo selesai di ruang kerja ini", color = AppTextDim, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
private fun MateriTerbaruSection(items: List<MateriTerbaruRow>, onOpenChapter: (String) -> Unit) {
    if (items.isEmpty()) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        EyebrowLabel("Catatan Terbaru")
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(AppBgCard).border(1.dp, AppBorder, RoundedCornerShape(Radius.card))) {
            items.forEachIndexed { idx, row ->
                if (idx > 0) HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
                MateriTerbaruRowItem(row) { onOpenChapter(row.material.chapterId) }
            }
        }
    }
}

@Composable
private fun MateriTerbaruRowItem(row: MateriTerbaruRow, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.lg, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconBox(RkrIcon.ContentMateri.vector(), size = 36, shape = CircleShape)
        Column(Modifier.weight(1f)) {
            Text(row.material.title.ifBlank { "(Tanpa Judul Catatan)" }, color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text("${row.chapterName} · ${row.workspaceName}", color = AppTextMuted, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp))
        }
        Icon(RkrIcon.ChevronRight.vector(), null, tint = AppTextDim, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun JadwalHariIniSection(
    todayScheduleEntries: List<ScheduleEntry>,
    onAddClick: () -> Unit,
    onEditEntry: (ScheduleEntry) -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            EyebrowLabel("Jadwal Hari Ini")
            IconActionBtn(RkrIcon.Add.vector(), "Tambah Jadwal", 18.dp, onAddClick)
        }
        if (todayScheduleEntries.isEmpty()) {
            EmptyHint(RkrIcon.Calendar.vector(), "Tidak ada jadwal untuk hari ini.", modifier = Modifier.padding(top = 2.dp))
        } else {
            Column(Modifier.fillMaxWidth()) {
                todayScheduleEntries.forEachIndexed { idx, entry ->
                    JadwalTimelineRow(entry, isLast = idx == todayScheduleEntries.lastIndex) { onEditEntry(entry) }
                }
            }
        }
    }
}

@Composable
private fun JadwalTimelineRow(entry: ScheduleEntry, isLast: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clickable(onClick = onClick), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(20.dp).fillMaxHeight().padding(top = 14.dp)) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(AppAccent))
            if (!isLast) Box(Modifier.width(1.5.dp).weight(1f).background(AppBorder))
        }
        Column(Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 4.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(AppBgCard).border(1.dp, AppBorder, RoundedCornerShape(Radius.card)).padding(horizontal = Spacing.md, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(entry.title, color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    val sub = buildString {
                        if (entry.startTime.isNotBlank()) append(entry.startTime)
                        if (entry.endTime.isNotBlank()) append(" – ${entry.endTime}")
                        if (entry.location.isNotBlank()) { if (isNotEmpty()) append(" · "); append(entry.location) }
                    }
                    if (sub.isNotBlank()) Text(sub, color = AppTextMuted, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp))
                }
                Icon(RkrIcon.ChevronRight.vector(), null, tint = AppTextDim, modifier = Modifier.size(16.dp))
            }
        }
    }
}

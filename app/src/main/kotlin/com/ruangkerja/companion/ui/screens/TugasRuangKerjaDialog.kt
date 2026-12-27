package com.ruangkerja.companion.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.auth.AuthUser
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.data.db.Workspace
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.util.tasksForWorkspace
import kotlinx.coroutines.flow.StateFlow

/** Yang dibutuhkan dialog tugas di layar Ruang Kerja. Dibuat dari AppViewModel di AppNavRoutes. */
class TugasRuangKerjaUi(
    val tasks: StateFlow<List<Task>>,
    val workspaces: StateFlow<List<Workspace>>,
    val currentUser: StateFlow<AuthUser?>,
    val taskError: StateFlow<String?>,
    val clearError: () -> Unit,
    val add: (title: String, desc: String, deadline: String, priority: Int, syncCalendar: Boolean, reminderOn: Boolean, reminderMinutes: Int, workspaceId: String?, googleToken: String?, deadlineTime: String) -> Unit,
    val toggleDone: (Task) -> Unit
)

/**
 * [BARU, v2.2.149] Tugas milik satu Ruang Kerja: lihat, ketuk untuk ganti status, dan tambah lewat [AddTaskSheet] yang sama
 * dengan tab Jadwal (Ruang Kerja sudah terpilih). Ubah dan hapus tetap di tab Jadwal.
 */
@Composable
fun TugasRuangKerjaHost(wsId: String, visible: Boolean, ui: TugasRuangKerjaUi, onClose: () -> Unit) {
    val context = LocalContext.current
    val tasks by ui.tasks.collectAsStateWithLifecycle()
    val workspaces by ui.workspaces.collectAsStateWithLifecycle()
    val currentUser by ui.currentUser.collectAsStateWithLifecycle()
    val taskError by ui.taskError.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    LaunchedEffect(taskError) {
        taskError?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show(); ui.clearError() }
    }

    if (showAdd) {
        AddTaskSheet(
            workspaces = workspaces,
            isLoggedIn = currentUser != null,
            onDismiss = { showAdd = false },
            onAdd = ui.add,
            onCalendarUnavailable = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() },
            initialWorkspaceId = wsId
        )
        return
    }

    if (!visible) return

    val list = remember(tasks, wsId) { tasksForWorkspace(tasks, wsId) }
    AppDialog("Todo List Ruang Kerja", onClose) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (list.isEmpty()) {
                Text("Belum ada todo di ruang kerja ini.", color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp)
            } else {
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(list, key = { it.id }) { task -> WorkspaceTaskRow(task) { ui.toggleDone(task) } }
                }
                Text("Ketuk todo untuk mengganti status. Ubah atau hapus lewat tab Jadwal.", color = AppTextDim, fontSize = 12.sp, lineHeight = 17.sp)
            }
            PrimaryBtn("Tambah Todo", { showAdd = true }, Modifier.fillMaxWidth(), icon = RkrIcon.Add.vector())
            GhostBtn("Tutup", onClose, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun WorkspaceTaskRow(task: Task, onToggle: () -> Unit) {
    val done = task.status == 2
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onToggle).heightIn(min = 48.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Icon(
            if (done) RkrIcon.Success.vector() else RkrIcon.Radio.vector(), null,
            tint = if (done) Success else if (task.status == 1) Warn else AppTextDim, modifier = Modifier.size(21.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(
                task.title, color = if (done) AppTextDim else AppText, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
            )
            val deadline = if (task.deadline.isBlank()) "" else " · " + DateUtils.formatTaskDeadline(task.deadline, task.deadlineTime)
            Text(taskStatusLabel(task.status) + deadline, color = AppTextMuted, fontSize = 12.sp)
        }
    }
}

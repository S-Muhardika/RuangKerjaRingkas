package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.data.db.*
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.viewmodel.SearchResult
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
private fun HeaderIconBtn(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    IconActionBtn(icon, contentDescription, 20.dp, onClick)
}

@Composable
private fun HeaderProfileBtn(profil: ProfilRingkas, onClick: () -> Unit) {
    val user by profil.currentUser.collectAsStateWithLifecycle()
    val profile by profil.profile.collectAsStateWithLifecycle()
    val avatar by profil.avatar.collectAsStateWithLifecycle()
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp).semantics { contentDescription = "Akun" }) {
        ProfileAvatar(avatar, profile?.displayName, user?.email, size = 28.dp)
    }
}

class WorkspaceMenuActions(
    val duplicate: (Workspace) -> Unit,
    val buildExportFile: suspend (workspaceId: String) -> java.io.File?,
    val buildReportPdf: suspend (workspaceId: String) -> android.net.Uri?,
    val togglePin: (Workspace) -> Unit,
    val toggleFavorite: (Workspace) -> Unit
)

class DaftarRuangKerjaUi(
    val workspaces: StateFlow<List<Workspace>>,
    val isReady: StateFlow<Boolean>,
    val layoutGrid: StateFlow<Boolean>,
    val manualMoveDraft: StateFlow<Draft?>,
    val toggleLayout: () -> Unit,
    val add: (name: String, description: String) -> Unit,
    val update: (Workspace) -> Unit,
    val delete: (workspaceId: String) -> Unit,
    val search: (query: String) -> List<SearchResult>,
    val cancelManualMove: () -> Unit,
    val pickForManualMove: (Workspace) -> Unit,
    val menu: WorkspaceMenuActions
)

class BerandaDashboardUi(
    val tasks: StateFlow<List<Task>>,
    val scheduleEntries: StateFlow<List<ScheduleEntry>>,
    val lastChapterCard: StateFlow<Pair<Chapter, Workspace>?>,
    val allChapters: StateFlow<List<Chapter>>,
    val allMaterials: StateFlow<List<Material>>,
    val toggleTask: (Task) -> Unit,
    val addScheduleEntry: (title: String, startTime: String, endTime: String, location: String, daysOfWeek: Set<Int>) -> Unit,
    val updateScheduleEntry: (ScheduleEntry) -> Unit,
    val deleteScheduleEntry: (entryId: String) -> Unit
)

class BerandaDraftUi(
    val showCreate: StateFlow<Boolean>,
    val setShowCreate: (Boolean) -> Unit,
    val delete: (draftId: String) -> Unit,
    val upsert: (Draft) -> Unit,
    val saveAndCheckMatch: (Draft, shouldSave: Boolean, onDone: () -> Unit) -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceListScreen(
    ruangKerja: DaftarRuangKerjaUi, dasbor: BerandaDashboardUi, draftUi: BerandaDraftUi, onOpen: (String) -> Unit, onOpenChapter: (String) -> Unit,
    profil: ProfilRingkas, onProfile: () -> Unit, onNotifications: () -> Unit, onOpenDrawer: () -> Unit,
    onOpenTasks: () -> Unit, onOpenSchedule: () -> Unit, onOpenFavorit: () -> Unit
) {
    val workspaces by ruangKerja.workspaces.collectAsStateWithLifecycle()
    val isReady by ruangKerja.isReady.collectAsStateWithLifecycle()
    val layoutGrid by ruangKerja.layoutGrid.collectAsStateWithLifecycle()
    val tasks by dasbor.tasks.collectAsStateWithLifecycle()
    val scheduleEntries by dasbor.scheduleEntries.collectAsStateWithLifecycle()
    val lastChapterCard by dasbor.lastChapterCard.collectAsStateWithLifecycle()
    val allChapters by dasbor.allChapters.collectAsStateWithLifecycle()
    val allMaterials by dasbor.allMaterials.collectAsStateWithLifecycle()
    var materiTerbaru by remember { mutableStateOf<List<MateriTerbaruRow>>(emptyList()) }
    LaunchedEffect(allMaterials, allChapters, workspaces) {
        materiTerbaru = withContext(Dispatchers.Default) {
            val chById = allChapters.associateBy { it.id }
            val wsById = workspaces.associateBy { it.id }
            allMaterials.sortedByDescending { it.updatedAt }.take(5).mapNotNull { m ->
                val ch = chById[m.chapterId] ?: return@mapNotNull null
                val ws = wsById[ch.workspaceId] ?: return@mapNotNull null
                MateriTerbaruRow(m, ch.displayName, ws.name)
            }
        }
    }
    val todayDow = remember { try { DateUtils.currentZoned().dayOfWeek.value } catch (e: Exception) { 0 } }
    val todayStr = remember { try { DateUtils.todayDateString() } catch (e: Exception) { "" } }
    val todayScheduleEntries = remember(scheduleEntries, todayDow) {
        scheduleEntries.filter { todayDow in it.daysOfWeek }.sortedBy { scheduleEntryMinutes(it.startTime) }
    }
    val tasksToday = remember(tasks, todayStr) { tasks.filter { it.deadline == todayStr }.sortedBy { it.status == 2 } }
    var showCreate by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<ScheduleEntry?>(null) }
    val showCreateDraft by draftUi.showCreate.collectAsStateWithLifecycle()
    var fabMenuOpen by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var confirmDel by remember { mutableStateOf<Workspace?>(null) }
    var renameTarget by remember { mutableStateOf<Workspace?>(null) }
    val hour = remember { DateUtils.currentZoned().hour }
    val salam = when { hour in 4..10 -> "Selamat pagi"; hour in 11..14 -> "Selamat siang"; hour in 15..17 -> "Selamat sore"; else -> "Selamat malam" }
    val greetingName by profil.greetingName.collectAsStateWithLifecycle()
    val greeting = greetingName?.let { "$salam, $it" } ?: salam
    Scaffold(
        containerColor = AppBg,
        topBar = {
            Column(Modifier.fillMaxWidth().background(AppBg).padding(top = cappedStatusBarTopPadding() + 8.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(start = Spacing.lg, end = Spacing.sm, top = 6.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(RkrIcon.BookOpen.vector(), null, tint = AppAccent, modifier = Modifier.size(22.dp))
                    Text(
                        "RKR", color = AppText, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 0.2.sp,
                        modifier = Modifier.weight(1f).padding(start = 6.dp)
                    )
                    HeaderIconBtn(RkrIcon.Search.vector(), "Cari") { showSearch = true }
                    HeaderIconBtn(RkrIcon.Bell.vector(), "Notifikasi", onNotifications)
                    HeaderProfileBtn(profil, onProfile)
                }
                HorizontalDivider(color = AppBorder)
            }
        }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            Column(Modifier.fillMaxSize()) {
                if (isReady && workspaces.isNotEmpty()) {
                    val overdueTasks = tasks.count { it.status != 2 && DateUtils.isDeadlineOverdue(it.deadline, it.deadlineTime) }
                    if (overdueTasks > 0) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.lg, vertical = Spacing.sm)
                                .clip(RoundedCornerShape(Radius.card)).background(Danger.copy(alpha = 0.12f)).padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Icon(RkrIcon.Warning.vector(), null, tint = Danger, modifier = Modifier.size(17.dp))
                            Text(
                                if (overdueTasks == 1) "1 todo telah melewati deadline" else "$overdueTasks todo telah melewati deadline",
                                color = AppDanger, fontSize = 13.sp, fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (!isReady) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = AppAccent)
                        }
                    } else if (workspaces.isEmpty()) {
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(Spacing.lg, Spacing.sm, Spacing.lg, 96.dp),
                            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                        ) {
                            item {
                                BerandaDashboard(
                                    greeting = greeting,
                                    lastChapterCard = lastChapterCard, tasks = tasks, tasksToday = tasksToday,
                                    todayScheduleEntries = todayScheduleEntries, materiTerbaru = materiTerbaru,
                                    onOpenChapter = onOpenChapter,
                                    onToggleTask = { dasbor.toggleTask(it) },
                                    onOpenDraft = onOpenDrawer, onOpenFavorit = onOpenFavorit, onOpenSchedule = onOpenSchedule, onOpenTasks = onOpenTasks,
                                    onAddSchedule = { editingSchedule = null; showScheduleDialog = true },
                                    onEditSchedule = { editingSchedule = it; showScheduleDialog = true }
                                )
                            }
                            item { EyebrowLabel("Workspace Kamu") }
                            item {
                                Box(Modifier.fillMaxWidth().padding(top = Spacing.md), contentAlignment = Alignment.Center) {
                                    EmptyView(
                                        RkrIcon.Folder.vector(),
                                        "Belum ada ruang kerja",
                                        "Ruang kerja membantumu mengelompokkan bagian dan catatan per topik atau proyek.",
                                        actionLabel = "Buat Ruang Kerja",
                                        actionIcon = RkrIcon.Add.vector(),
                                        onAction = { showCreate = true },
                                        illustration = RkrIllustration.WelcomeWorkspace
                                    )
                                }
                            }
                        }
                    } else if (layoutGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(Spacing.lg, Spacing.sm, Spacing.lg, 96.dp),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                            verticalArrangement = Arrangement.spacedBy(Spacing.md)
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                BerandaDashboard(
                                    greeting = greeting,
                                    lastChapterCard = lastChapterCard, tasks = tasks, tasksToday = tasksToday,
                                    todayScheduleEntries = todayScheduleEntries, materiTerbaru = materiTerbaru,
                                    onOpenChapter = onOpenChapter,
                                    onToggleTask = { dasbor.toggleTask(it) },
                                    onOpenDraft = onOpenDrawer, onOpenFavorit = onOpenFavorit, onOpenSchedule = onOpenSchedule, onOpenTasks = onOpenTasks,
                                    onAddSchedule = { editingSchedule = null; showScheduleDialog = true },
                                    onEditSchedule = { editingSchedule = it; showScheduleDialog = true }
                                )
                            }
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                WorkspaceKamuHeader(layoutGrid) { ruangKerja.toggleLayout() }
                            }
                            items(workspaces, key = { it.id }) { ws ->
                                WorkspaceCardGrid(ws, ruangKerja.menu, onOpen, onRename = { renameTarget = ws }, onDelete = { confirmDel = ws })
                            }
                        }
                    } else {
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(Spacing.lg, Spacing.sm, Spacing.lg, 96.dp),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            item {
                                BerandaDashboard(
                                    greeting = greeting,
                                    lastChapterCard = lastChapterCard, tasks = tasks, tasksToday = tasksToday,
                                    todayScheduleEntries = todayScheduleEntries, materiTerbaru = materiTerbaru,
                                    onOpenChapter = onOpenChapter,
                                    onToggleTask = { dasbor.toggleTask(it) },
                                    onOpenDraft = onOpenDrawer, onOpenFavorit = onOpenFavorit, onOpenSchedule = onOpenSchedule, onOpenTasks = onOpenTasks,
                                    onAddSchedule = { editingSchedule = null; showScheduleDialog = true },
                                    onEditSchedule = { editingSchedule = it; showScheduleDialog = true }
                                )
                                Spacer(Modifier.height(Spacing.sm))
                                WorkspaceKamuHeader(layoutGrid) { ruangKerja.toggleLayout() }
                                Spacer(Modifier.height(Spacing.sm))
                            }
                            items(workspaces, key = { it.id }) { ws ->
                                WorkspaceCard(ws, ruangKerja.menu, onOpen, onRename = { renameTarget = ws }, onDelete = { confirmDel = ws })
                            }
                        }
                    }
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).padding(bottom = 20.dp, end = 16.dp)) {
                FloatingActionButton(
                    onClick = { fabMenuOpen = true },
                    containerColor = AppAccent,
                    contentColor   = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp)
                ) { Icon(RkrIcon.Add.vector(), "Baru", Modifier.size(22.dp)) }
            }
            if (fabMenuOpen) {
                CreateMenuSheet(
                    onDismiss = { fabMenuOpen = false },
                    onCreateWorkspace = { showCreate = true },
                    onCreateDraft = { draftUi.setShowCreate(true) }
                )
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AppDialog("Ruang Kerja Baru", { showCreate = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column { EyebrowLabel("Nama", modifier = Modifier.padding(bottom = 6.dp)); AppInputFlat(name, { name = it }, "cth: Akuntansi Dasar", caps = TextCaps.Words) }
                Column { EyebrowLabel("Deskripsi (Opsional)", modifier = Modifier.padding(bottom = 6.dp)); AppInputFlat(desc, { desc = it }, "Topik atau tujuan ruang kerja ini...", singleLine = false, minLines = 2) }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                    GhostBtn("Batal", { showCreate = false }, Modifier.weight(1f))
                    PrimaryBtn("Buat", { if (name.isNotBlank()) { ruangKerja.add(name.trim(), desc.trim()); showCreate = false } }, Modifier.weight(2f), enabled = name.isNotBlank())
                }
            }
        }
    }

    if (showScheduleDialog) {
        ScheduleEntryDialog(
            initial = editingSchedule,
            onDismiss = { showScheduleDialog = false },
            onSave = { title, start, end, loc, days ->
                val existing = editingSchedule
                if (existing == null) dasbor.addScheduleEntry(title, start, end, loc, days)
                else dasbor.updateScheduleEntry(existing.copy(title = title.trim(), startTime = start.trim(), endTime = end.trim(), location = loc.trim(), daysOfWeek = days))
                showScheduleDialog = false
            },
            onDelete = editingSchedule?.let { entry -> { dasbor.deleteScheduleEntry(entry.id); showScheduleDialog = false } }
        )
    }

    if (showCreateDraft) {
        DraftEditorOverlay(
            initial = null,
            onDeleteDraft = { id -> draftUi.delete(id) },
            onUpsertDraft = { draft -> draftUi.upsert(draft) },
            onSaveDraftAndCheckMatch = { draft, shouldSave, onDone -> draftUi.saveAndCheckMatch(draft, shouldSave, onDone) },
            onDismiss = { draftUi.setShowCreate(false) }
        )
    }

    val manualMoveDraft by ruangKerja.manualMoveDraft.collectAsStateWithLifecycle()
    manualMoveDraft?.let { draft ->
        AppDialog("Pindahkan ke Ruang Kerja", { ruangKerja.cancelManualMove() }) {
            if (workspaces.isEmpty()) {
                Text("Belum ada Ruang Kerja. Buat Ruang Kerja terlebih dahulu.", color = AppTextMuted, fontSize = 13.sp, lineHeight = 19.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    workspaces.forEach { ws ->
                        GhostBtn(ws.name.ifBlank { "(Tanpa Nama)" }, { ruangKerja.pickForManualMove(ws) }, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    renameTarget?.let { ws ->
        var name by remember(ws.id) { mutableStateOf(ws.name) }
        AppDialog("Ubah Nama", { renameTarget = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppInputFlat(name, { name = it }, "Nama ruang kerja", caps = TextCaps.Words)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                    GhostBtn("Batal", { renameTarget = null }, Modifier.weight(1f))
                    PrimaryBtn("Simpan", {
                        if (name.isNotBlank()) { ruangKerja.update(ws.copy(name = name.trim())); renameTarget = null }
                    }, Modifier.weight(2f), enabled = name.isNotBlank())
                }
            }
        }
    }

    confirmDel?.let { ws ->
        AlertDialog(
            onDismissRequest = { confirmDel = null },
            containerColor   = AppBgCard,
            shape            = RoundedCornerShape(Radius.dialog),
            icon             = { Icon(RkrIcon.Delete.vector(), null, tint = Danger) },
            title            = { Text("Hapus Ruang Kerja?", color = AppText, fontWeight = FontWeight.Bold) },
            text             = { Text("\"${ws.name}\" beserta semua bagian dan catatan di dalamnya akan dihapus permanen.", color = AppTextMuted, lineHeight = 20.sp) },
            confirmButton    = { TextButton(onClick = { ruangKerja.delete(ws.id); confirmDel = null }) { Text("Hapus", color = AppDanger, fontWeight = FontWeight.Bold) } },
            dismissButton    = { TextButton(onClick = { confirmDel = null }) { Text("Batal", color = AppTextMuted) } }
        )
    }

    if (showSearch) {
        SearchOverlay({ q -> ruangKerja.search(q) }, onOpenWorkspace = onOpen, onOpenChapter = onOpenChapter, onDismiss = { showSearch = false })
    }
}

package com.ruangkerja.companion.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.auth.GoogleCalendarAuth
import com.ruangkerja.companion.auth.AuthUser
import com.ruangkerja.companion.data.db.ScheduleEntry
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.data.db.Workspace
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.DateUtils
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.ruangkerja.companion.ui.assets.*

internal object JadwalLaunchRequest { var openTasksTab: Boolean = false }

internal data class UpcomingItem(
    val date: LocalDate,
    val isTask: Boolean,
    val title: String,
    val sub: String,
    val entry: ScheduleEntry? = null
)

internal val ID_LOCALE = Locale("id", "ID")
internal val MONTH_YEAR_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", ID_LOCALE)
private val FULL_DATE_FMT = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID_LOCALE)
internal val SHORT_DATE_FMT = DateTimeFormatter.ofPattern("d MMM", ID_LOCALE)
internal val WEEKDAY_HEADERS = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

class JadwalAgenda(
    val scheduleEntries: StateFlow<List<ScheduleEntry>>,
    val add: (title: String, startTime: String, endTime: String, location: String, daysOfWeek: Set<Int>) -> Unit,
    val update: (ScheduleEntry) -> Unit,
    val delete: (entryId: String) -> Unit
)

class JadwalTugas(
    val tasks: StateFlow<List<Task>>,
    val workspaces: StateFlow<List<Workspace>>,
    val currentUser: StateFlow<AuthUser?>,
    val taskError: StateFlow<String?>,
    val clearError: () -> Unit,
    val add: (title: String, desc: String, deadline: String, priority: Int, syncCalendar: Boolean, reminderOn: Boolean, reminderMinutes: Int, workspaceId: String?, googleToken: String?, deadlineTime: String) -> Unit,
    val delete: (taskId: String, googleToken: String?) -> Unit,
    val toggleCalendarSync: (Task, googleToken: String?) -> Unit,
    val toggleReminder: (Task) -> Unit,
    val toggleDone: (Task) -> Unit,
    val toggleProgress: (Task) -> Unit,
    val toggleFavorite: (Task) -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalScreen(agenda: JadwalAgenda, tugas: JadwalTugas) {
    val scheduleEntries by agenda.scheduleEntries.collectAsStateWithLifecycle()
    val tasks by tugas.tasks.collectAsStateWithLifecycle()
    val workspaces by tugas.workspaces.collectAsStateWithLifecycle()
    val currentUser by tugas.currentUser.collectAsStateWithLifecycle()
    val taskError by tugas.taskError.collectAsStateWithLifecycle()

    val today = remember { try { DateUtils.currentDate() } catch (e: Exception) { LocalDate.now() } }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }
    var filterType by remember { mutableIntStateOf(if (JadwalLaunchRequest.openTasksTab) 1 else -1) }
    var taskStatusFilter by remember { mutableIntStateOf(-1) }
    LaunchedEffect(Unit) { JadwalLaunchRequest.openTasksTab = false }
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ScheduleEntry?>(null) }
    var showCreateMenu by remember { mutableStateOf(false) }
    var showAddTask by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(taskError) {
        taskError?.let { snackbarHost.showSnackbar(it); tugas.clearError() }
    }

    var pendingCalGrant by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingNotifGrant by remember { mutableStateOf<(() -> Unit)?>(null) }
    val calPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) pendingCalGrant?.invoke()
        pendingCalGrant = null
    }
    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) pendingNotifGrant?.invoke()
        pendingNotifGrant = null
    }
    var pendingGoogleCalGrant by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val googleCalLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        when (val outcome = GoogleCalendarAuth.resultFromIntent(context, result.data)) {
            is GoogleCalendarAuth.AuthOutcome.Authorized -> pendingGoogleCalGrant?.invoke(outcome.accessToken)
            is GoogleCalendarAuth.AuthOutcome.Failed -> scope.launch { snackbarHost.showSnackbar(outcome.message) }
            is GoogleCalendarAuth.AuthOutcome.NeedsConsent -> {}
        }
        pendingGoogleCalGrant = null
    }
    fun ensureCalendarPermission(onGranted: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
        if (granted) onGranted()
        else { pendingCalGrant = onGranted; calPermLauncher.launch(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR)) }
    }
    fun ensureNotificationPermission(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) { onGranted(); return }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (granted) onGranted()
        else { pendingNotifGrant = onGranted; notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
    }
    fun ensureGoogleCalendarAccess(onDeviceFallback: () -> Unit, onGoogleToken: (String) -> Unit) {
        if (currentUser == null) { ensureCalendarPermission(onDeviceFallback); return }
        scope.launch {
            when (val outcome = GoogleCalendarAuth.authorize(context)) {
                is GoogleCalendarAuth.AuthOutcome.Authorized -> onGoogleToken(outcome.accessToken)
                is GoogleCalendarAuth.AuthOutcome.NeedsConsent -> {
                    pendingGoogleCalGrant = onGoogleToken
                    googleCalLauncher.launch(outcome.intentSenderRequest)
                }
                is GoogleCalendarAuth.AuthOutcome.Failed -> {
                    snackbarHost.showSnackbar("Google Calendar tidak dapat diakses sekarang — gunakan kalender HP terlebih dahulu.")
                    ensureCalendarPermission(onDeviceFallback)
                }
            }
        }
    }
    fun deleteTaskFull(t: Task) {
        if (t.googleCalendarEventId != null) {
            scope.launch { tugas.delete(t.id, GoogleCalendarAuth.getAccessTokenSilently(context)) }
        } else {
            tugas.delete(t.id, null)
        }
    }
    fun toggleCalendarFull(t: Task) {
        when {
            t.googleCalendarEventId != null ->
                scope.launch { tugas.toggleCalendarSync(t, GoogleCalendarAuth.getAccessTokenSilently(context)) }
            t.calendarEventId != null -> tugas.toggleCalendarSync(t, null)
            else -> ensureGoogleCalendarAccess(
                onDeviceFallback = { tugas.toggleCalendarSync(t, null) },
                onGoogleToken = { token -> tugas.toggleCalendarSync(t, token) }
            )
        }
    }
    fun toggleReminderFull(t: Task) {
        if (t.reminderEnabled) tugas.toggleReminder(t)
        else ensureNotificationPermission { tugas.toggleReminder(t) }
    }
    val visibleAllTasks = remember(tasks, taskStatusFilter) {
        if (taskStatusFilter == -1) tasks else tasks.filter { it.status == taskStatusFilter }
    }

    fun agendaOn(date: LocalDate): List<ScheduleEntry> =
        scheduleEntries.filter { date.dayOfWeek.value in it.daysOfWeek }.sortedBy { scheduleEntryMinutes(it.startTime) }
    fun tasksOn(date: LocalDate): List<Task> =
        tasks.filter { it.deadline == date.toString() }.sortedBy { it.deadlineTime }

    val selectedAgenda = remember(scheduleEntries, selectedDate) { agendaOn(selectedDate) }
    val selectedTasks = remember(tasks, selectedDate) { tasksOn(selectedDate) }

    val upcoming = remember(scheduleEntries, tasks, today) {
        val list = mutableListOf<UpcomingItem>()
        for (offset in 1..14) {
            val d = today.plusDays(offset.toLong())
            agendaOn(d).forEach { e ->
                val timeRange = buildString {
                    if (e.startTime.isNotBlank()) append(e.startTime)
                    if (e.endTime.isNotBlank()) append(" – ${e.endTime}")
                }
                list += UpcomingItem(d, false, e.title, timeRange.ifBlank { "Jadwal" }, e)
            }
            tasksOn(d).filter { it.status != 2 }.forEach { t ->
                list += UpcomingItem(d, true, t.title, if (t.deadlineTime.isBlank()) "Tenggat todo" else "Tenggat ${t.deadlineTime}")
            }
        }
        list.sortedBy { it.date }.take(5)
    }

    Scaffold(
        containerColor = AppBg,
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = { AppHeader(title = "Jadwal", subtitle = "Kelola jadwal dan todo list Anda di sini.") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateMenu = true },
                containerColor = AppAccent, contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) { Icon(RkrIcon.Add.vector(), "Tambah ke Jadwal", Modifier.size(22.dp)) }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Spacing.lg, Spacing.md, Spacing.lg, 96.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            item {
                CalendarMonthCard(
                    visibleMonth = visibleMonth,
                    selectedDate = selectedDate,
                    today = today,
                    hasAgendaOn = { d -> scheduleEntries.any { d.dayOfWeek.value in it.daysOfWeek } },
                    hasTaskOn = { d -> tasks.any { it.deadline == d.toString() } },
                    onPrevMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                    onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
                    onSelectDate = { selectedDate = it }
                )
            }

            item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Row(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (filterType == 1) {
                            Text("Semua Todo", color = AppText, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${tasks.count { it.status != 2 }} aktif", color = AppTextMuted, fontSize = 12.sp)
                        } else {
                            Text(
                                selectedDate.format(FULL_DATE_FMT).replaceFirstChar { it.uppercase() },
                                color = AppText, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                            )
                            val itemCount = if (filterType == 0) selectedAgenda.size else selectedAgenda.size + selectedTasks.size
                            Text("$itemCount item", color = AppTextMuted, fontSize = 12.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(-1 to "Semua", 0 to "Jadwal", 1 to "Todo List").forEach { (v, l) ->
                            FilterChip(
                                selected = filterType == v, onClick = { filterType = v },
                                label = { Text(l, fontSize = 12.sp, fontWeight = if (filterType == v) FontWeight.SemiBold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AppAccent, selectedLabelColor = MaterialTheme.colorScheme.onPrimary, containerColor = AppBgMuted, labelColor = AppTextMuted),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = filterType == v, borderColor = AppBorder, selectedBorderColor = AppAccent)
                            )
                        }
                    }
                }
            }

            if (filterType != 1) {
                item {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        EyebrowLabel("Jadwal")
                        if (selectedAgenda.isEmpty()) {
                            EmptyHint(RkrIcon.Calendar.vector(), "Tidak ada jadwal di tanggal ini.", modifier = Modifier.padding(top = 2.dp))
                        } else {
                            Column(Modifier.fillMaxWidth().background(AppBgCard, RoundedCornerShape(Radius.card)).border(1.dp, AppBorder, RoundedCornerShape(Radius.card))) {
                                selectedAgenda.forEachIndexed { idx, entry ->
                                    if (idx > 0) HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
                                    JadwalEntryRow(entry) { editing = entry; showDialog = true }
                                }
                            }
                        }
                    }
                }
            }

            if (filterType == -1) {
                item {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        EyebrowLabel("Todo List")
                        if (selectedTasks.isEmpty()) {
                            EmptyHint(RkrIcon.TodoList.vector(), "Tidak ada todo dengan tenggat di tanggal ini.", modifier = Modifier.padding(top = 2.dp))
                        } else {
                            Column(Modifier.fillMaxWidth().background(AppBgCard, RoundedCornerShape(Radius.card)).border(1.dp, AppBorder, RoundedCornerShape(Radius.card))) {
                                selectedTasks.forEachIndexed { idx, t ->
                                    if (idx > 0) HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
                                    TaskManageRow(
                                        task = t,
                                        onToggle = { tugas.toggleDone(t) },
                                        onToggleProgress = { tugas.toggleProgress(t) },
                                        onDelete = { deleteTaskFull(t) },
                                        onToggleCalendar = { toggleCalendarFull(t) },
                                        onToggleReminder = { toggleReminderFull(t) },
                                        onToggleFavorite = { tugas.toggleFavorite(t) },
                                        showDivider = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filterType == 1) {
                item {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(-1 to "Semua", 0 to "Belum", 1 to "Dikerjakan", 2 to "Selesai").forEach { (v, l) ->
                            FilterChip(
                                selected = taskStatusFilter == v, onClick = { taskStatusFilter = v },
                                label = { Text(l, fontSize = 12.sp, fontWeight = if (taskStatusFilter == v) FontWeight.SemiBold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AppAccent, selectedLabelColor = MaterialTheme.colorScheme.onPrimary, containerColor = AppBgMuted, labelColor = AppTextMuted),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = taskStatusFilter == v, borderColor = AppBorder, selectedBorderColor = AppAccent)
                            )
                        }
                    }
                }
                if (visibleAllTasks.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = Spacing.xl), contentAlignment = Alignment.Center) {
                            if (taskStatusFilter == -1) {
                                EmptyView(
                                    RkrIcon.TodoList.vector(),
                                    "Belum ada todo",
                                    "Catat todo dan tenggatnya di sini, lengkap dengan pengingat dan sinkron kalender.",
                                    actionLabel = "Tambah Todo",
                                    actionIcon = RkrIcon.Add.vector(),
                                    onAction = { showAddTask = true },
                                    illustration = RkrIllustration.EmptyTasks
                                )
                            } else {
                                EmptyView(
                                    RkrIcon.TodoList.vector(),
                                    "Belum ada todo \"${taskStatusLabel(taskStatusFilter)}\"",
                                    "Todo dengan status ini akan muncul di sini.",
                                    actionLabel = "Tampilkan Semua",
                                    actionIcon = RkrIcon.Close.vector(),
                                    onAction = { taskStatusFilter = -1 },
                                    illustration = RkrIllustration.EmptyTasks
                                )
                            }
                        }
                    }
                } else {
                    items(visibleAllTasks, key = { it.id }) { t ->
                        TaskManageRow(
                            task = t,
                            onToggle = { tugas.toggleDone(t) },
                            onToggleProgress = { tugas.toggleProgress(t) },
                            onDelete = { deleteTaskFull(t) },
                            onToggleCalendar = { toggleCalendarFull(t) },
                            onToggleReminder = { toggleReminderFull(t) },
                            onToggleFavorite = { tugas.toggleFavorite(t) }
                        )
                    }
                }
            }

            if (filterType != 1) item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    EyebrowLabel("Mendatang")
                    if (upcoming.isEmpty()) {
                        EmptyHint(RkrIcon.Calendar.vector(), "Tidak ada jadwal atau todo dalam 14 hari ke depan.", modifier = Modifier.padding(top = 2.dp))
                    } else {
                        Column(Modifier.fillMaxWidth().background(AppBgCard, RoundedCornerShape(Radius.card)).border(1.dp, AppBorder, RoundedCornerShape(Radius.card))) {
                            upcoming.forEachIndexed { idx, u ->
                                if (idx > 0) HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
                                val entry = u.entry
                                UpcomingRow(u) { if (entry != null) { editing = entry; showDialog = true } }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        val currentEditing = editing
        ScheduleEntryDialog(
            initial = currentEditing,
            onDismiss = { showDialog = false },
            onSave = { title, start, end, loc, days ->
                if (currentEditing == null) agenda.add(title, start, end, loc, days)
                else agenda.update(currentEditing.copy(title = title.trim(), startTime = start.trim(), endTime = end.trim(), location = loc.trim(), daysOfWeek = days))
                showDialog = false
            },
            onDelete = currentEditing?.let { entry -> { agenda.delete(entry.id); showDialog = false } }
        )
    }

    if (showCreateMenu) {
        JadwalCreateMenuSheet(
            onDismiss = { showCreateMenu = false },
            onCreateAgenda = { editing = null; showDialog = true },
            onCreateTask = { showAddTask = true }
        )
    }

    if (showAddTask) {
        AddTaskSheet(
            workspaces = workspaces,
            isLoggedIn = currentUser != null,
            onDismiss = { showAddTask = false },
            onAdd = { title, desc, deadline, priority, syncCalendar, reminderOn, reminderMinutes, wsId, token, time ->
                tugas.add(title, desc, deadline, priority, syncCalendar, reminderOn, reminderMinutes, wsId, token, time)
            },
            onCalendarUnavailable = { msg -> scope.launch { snackbarHost.showSnackbar(msg) } }
        )
    }
}

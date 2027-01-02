package com.ruangkerja.companion

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.screens.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.viewmodel.AppViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController

internal fun NavGraphBuilder.homeRoute(vm: AppViewModel, nav: NavHostController, openTasksInJadwal: () -> Unit, openDrawer: () -> Unit) {
        composable("home") {
            SyncRefresh(vm) {
                WorkspaceListScreen(
                    ruangKerja = DaftarRuangKerjaUi(
                        workspaces = vm.workspaces,
                        isReady = vm.isReady,
                        layoutGrid = vm.layoutGrid,
                        manualMoveDraft = vm.manualMoveWorkspacePicker,
                        toggleLayout = { vm.toggleLayoutGrid() },
                        add = { name, desc -> vm.addWorkspace(name, desc) },
                        update = { w -> vm.updateWorkspace(w) },
                        delete = { id -> vm.deleteWorkspace(id) },
                        search = { q -> vm.search(q) },
                        cancelManualMove = { vm.cancelManualMove() },
                        pickForManualMove = { w -> vm.pickWorkspaceForManualMove(w) },
                        menu = WorkspaceMenuActions(
                            duplicate = { w -> vm.duplicateWorkspace(w) },
                            buildExportFile = { id -> vm.buildWorkspaceExportFile(id) },
                            buildReportPdf = { id -> vm.buildWorkspaceReportPdf(id) },
                            togglePin = { w -> vm.toggleWorkspacePin(w) },
                            toggleFavorite = { w -> vm.toggleFavoriteWorkspace(w) }
                        )
                    ),
                    dasbor = BerandaDashboardUi(
                        tasks = vm.tasks,
                        scheduleEntries = vm.scheduleEntries,
                        lastChapterCard = vm.lastChapterCard,
                        allChapters = vm.allChapters,
                        allMaterials = vm.allMaterials,
                        toggleTask = { t -> vm.toggleTask(t) },
                        addScheduleEntry = { title, start, end, loc, days -> vm.addScheduleEntry(title, start, end, loc, days) },
                        updateScheduleEntry = { entry -> vm.updateScheduleEntry(entry) },
                        deleteScheduleEntry = { id -> vm.deleteScheduleEntry(id) }
                    ),
                    draftUi = BerandaDraftUi(
                        showCreate = vm.showCreateDraft,
                        setShowCreate = { show -> vm.setShowCreateDraft(show) },
                        delete = { id -> vm.deleteDraft(id) },
                        upsert = { d -> vm.upsertDraft(d) },
                        saveAndCheckMatch = { d, shouldSave, onDone -> vm.saveDraftAndCheckMatch(d, shouldSave, onDone) }
                    ),
                    onOpen = { id -> vm.selectWorkspace(id); nav.navigate("workspace/$id") },
                    onOpenChapter = { id -> vm.selectChapter(id); nav.navigate("chapter/$id") },
                    profil = profilRingkas(vm),
                    onProfile = { nav.navigate("akun") },
                    onNotifications = { nav.navigate("notifications") },
                    onOpenDrawer = { openDrawer() },
                    onOpenTasks = openTasksInJadwal,
                    onOpenSchedule = {
                        nav.navigate("schedule") {
                            launchSingleTop = true
                            popUpTo("home") { saveState = true }
                            restoreState = true
                        }
                    },
                    onOpenFavorit = { nav.navigate("favorit") }
                )
            }
        }
}

internal fun NavGraphBuilder.workspaceRoute(vm: AppViewModel, nav: NavHostController) {
        composable("workspace/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            val id = it.arguments?.getString("id") ?: return@composable
            LaunchedEffect(id) { vm.selectWorkspace(id) }
            SyncRefresh(vm) {
                WorkspaceDetailScreen(
                    wsId = id,
                    daftar = DaftarBabUi(
                        chapters = vm.chapters,
                        workspaces = vm.workspaces,
                        layoutGrid = vm.layoutGrid,
                        generationLoading = vm.chapterGenLoading,
                        generationState = vm.chapterGenState,
                        toggleLayout = { vm.toggleLayoutGrid() },
                        add = { wsId, name, desc -> vm.addChapter(wsId, name, desc) },
                        addBulk = { wsId, items -> vm.addChaptersBulk(wsId, items) },
                        updateInfo = { c -> vm.updateChapterInfo(c) },
                        move = { c, targetWsId -> vm.moveChapter(c, targetWsId) },
                        delete = { chId -> vm.deleteChapter(chId) },
                        generateFromTopic = { wsId, topic, count, onDone -> vm.generateChaptersFromTopic(wsId, topic, count, onDone) },
                        generateFromText = { wsId, text -> vm.generateChaptersFromText(wsId, text) },
                        menu = BabMenuActions(
                            duplicate = { c -> vm.duplicateChapter(c) },
                            buildExportFile = { chId -> vm.buildChapterExportFile(chId) },
                            toggleFavorite = { c -> vm.toggleFavoriteChapter(c) }
                        )
                    ),
                    materi = TambahMateriUi(
                        addMaterial = { chId, content, title -> vm.addMaterial(chId, content, title) },
                        importFromUrlInto = { url, target -> vm.importFromUrlInto(url, target) },
                        ensureDefaultChapter = { wsId -> vm.ensureDefaultChapter(wsId) },
                        openChapter = { chId -> vm.clearTransientState(); vm.selectChapter(chId); nav.navigate("chapter/$chId") },
                        writeNew = { chId, inSection ->
                            vm.clearTransientState(); vm.selectChapter(chId)
                            if (inSection) nav.navigate("chapter/$chId")
                            vm.openEditor(java.util.UUID.randomUUID().toString(), chId, "", "", System.currentTimeMillis())
                            nav.navigate("editor")
                        }
                    ),
                    catatan = CatatanWorkspaceUi(
                        materials = vm.allMaterials,
                        open = { m ->
                            vm.clearTransientState(); vm.selectChapter(m.chapterId)
                            vm.openEditor(m.id, m.chapterId, m.title, m.content, m.createdAt)
                            nav.navigate("editor")
                        },
                        togglePin = { m -> vm.togglePinMaterial(m) },
                        toggleFavorite = { m -> vm.toggleFavoriteMaterial(m) },
                        delete = { m -> vm.deleteMaterial(m.id) },
                        openTools = { chId -> vm.clearTransientState(); vm.selectChapter(chId); nav.navigate("chapter/$chId") }
                    ),
                    tugas = TugasRuangKerjaUi(
                        tasks = vm.tasks,
                        workspaces = vm.workspaces,
                        currentUser = vm.currentUser,
                        taskError = vm.taskError,
                        clearError = { vm.clearTaskError() },
                        add = { title, desc, deadline, priority, syncCalendar, reminderOn, reminderMinutes, wsId, token, time ->
                            vm.addTask(title, desc, deadline, priority, syncCalendar, reminderOn, reminderMinutes, wsId, token, time)
                        },
                        toggleDone = { t -> vm.toggleTask(t) }
                    ),
                    onOpen = { cId -> vm.clearTransientState(); vm.selectChapter(cId); nav.navigate("chapter/$cId") },
                    onBack = { nav.popBackStack() }
                )
            }
        }
}

internal fun NavGraphBuilder.chapterRoute(vm: AppViewModel, nav: NavHostController) {
        composable("chapter/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            val id = it.arguments?.getString("id") ?: return@composable
            LaunchedEffect(id) { vm.selectChapter(id) }
            val chapterUi = remember(vm) {
                ChapterDetailUi(
                    chapter = vm.chapter,
                    materials = vm.materials,
                    notes = NotesUi(selected = vm.selectedNotes, select = { ids -> vm.selectNotes(ids) }),
                    materi = MateriActions(
                        importFromUrl = { chapterId, url -> vm.importFromUrl(chapterId, url) },
                        addMaterial = { chapterId, content, title -> vm.addMaterial(chapterId, content, title) },
                        openEditor = { matId, chapterId, title, content, createdAt -> vm.openEditor(matId, chapterId, title, content, createdAt) },
                        togglePin = { mat -> vm.togglePinMaterial(mat) },
                        toggleFavorite = { mat -> vm.toggleFavoriteMaterial(mat) },
                        delete = { matId -> vm.deleteMaterial(matId) }
                    ),
                    ringkasan = RingkasanUi(
                        state = vm.sumState,
                        summarize = { c -> vm.summarize(c) },
                        clearError = { vm.clearSumError() }
                    ),
                    mindMap = MindMapUi(
                        mindMap = vm.mindMap, state = vm.mindMapState, loading = vm.mindMapLoading,
                        generate = { c -> vm.generateMindMap(c) },
                        generateFromSummary = { c -> vm.generateMindMapFromSummary(c) },
                        generateFromOutline = { c, outline -> vm.generateMindMapFromOutline(c, outline) },
                        startManual = { c -> vm.startManualMindMap(c) },
                        enrich = { c -> vm.enrichMindMapWithAI(c) },
                        clear = { vm.clearMindMap() },
                        addNode = { parentId, label, category -> vm.addMindMapNode(parentId, label, category) },
                        updateNode = { nodeId, label, category, relation, ordered, note -> vm.updateMindMapNode(nodeId, label, category, relation, ordered, note) },
                        deleteNode = { nodeId -> vm.deleteMindMapNode(nodeId) },
                        moveNode = { nodeId, delta -> vm.moveMindMapNode(nodeId, delta) },
                        addLink = { from, to, relation -> vm.addMindMapLink(from, to, relation) },
                        deleteLink = { from, to -> vm.deleteMindMapLink(from, to) }
                    ),
                    flashcard = FlashcardUi(
                        cards = vm.flashcards, loading = vm.flashcardsLoading, state = vm.flashcardsState,
                        generate = { c -> vm.generateFlashcards(c) },
                        add = { front, back -> vm.addFlashcard(front, back) },
                        clearError = { vm.clearFlashcardsError() },
                        delete = { cardId -> vm.deleteFlashcard(cardId) }
                    ),
                    diskusi = DiskusiUi(
                        messages = vm.chat, loading = vm.chatLoading, threads = vm.chatThreads,
                        activeThreadId = vm.activeThreadId, thinkingLevel = vm.chatThinkingLevel,
                        onNewThread = { vm.newChatThread() },
                        onSelectThread = { threadId -> vm.selectChatThread(threadId) },
                        onDeleteThread = { threadId -> vm.deleteChatThread(threadId) },
                        onSetThinkingLevel = { level -> vm.setChatThinkingLevel(level) },
                        onCancel = { vm.cancelChat() },
                        onSend = { text, chapterId, fallback -> vm.sendChat(text, chapterId, fallback) }
                    )
                )
            }
            ChapterDetailScreen(chId = id, ui = chapterUi, onBack = { nav.popBackStack() }, onOpenEditor = { nav.navigate("editor") })
        }
}

internal fun NavGraphBuilder.editorRoute(vm: AppViewModel, nav: NavHostController) {
        composable("editor") {
            NotebookEditorScreen(
                editor = EditorUi(
                    target = vm.editorTarget,
                    onSave = { id, chapterId, content, createdAt, title -> vm.updateMaterial(id, chapterId, content, createdAt, title) },
                    onClose = { vm.closeEditor() },
                    onTextAction = { action, text -> vm.runTextAction(action, text) }
                ),
                onBack = { nav.popBackStack() }
            )
        }
}

internal fun NavGraphBuilder.activityRoute(vm: AppViewModel, nav: NavHostController, openTasksInJadwal: () -> Unit) {
        composable("activity") {
            SyncRefresh(vm) {
                AktivitasScreen(
                    workspacesFlow = vm.workspaces,
                    chaptersFlow = vm.allChapters,
                    materialsFlow = vm.allMaterials,
                    draftsFlow = vm.drafts,
                    tasksFlow = vm.tasks,
                    onOpenDraft = { d -> vm.setDraftEditTarget(d) },
                    onOpenChapter = { id -> vm.selectChapter(id); nav.navigate("chapter/$id") },
                    onOpenTasks = openTasksInJadwal
                )
            }
        }
}

internal fun NavGraphBuilder.scheduleRoute(vm: AppViewModel) {
        composable("schedule") {
            SyncRefresh(vm) {
                JadwalScreen(
                    agenda = JadwalAgenda(
                        scheduleEntries = vm.scheduleEntries,
                        add = { title, start, end, loc, days -> vm.addScheduleEntry(title, start, end, loc, days) },
                        update = { entry -> vm.updateScheduleEntry(entry) },
                        delete = { id -> vm.deleteScheduleEntry(id) }
                    ),
                    tugas = JadwalTugas(
                        tasks = vm.tasks,
                        workspaces = vm.workspaces,
                        currentUser = vm.currentUser,
                        taskError = vm.taskError,
                        clearError = { vm.clearTaskError() },
                        add = { title, desc, deadline, priority, syncCalendar, reminderOn, reminderMinutes, wsId, token, time ->
                            vm.addTask(title, desc, deadline, priority, syncCalendar, reminderOn, reminderMinutes, wsId, token, time)
                        },
                        delete = { id, token -> vm.deleteTask(id, token) },
                        toggleCalendarSync = { t, token -> vm.toggleCalendarSync(t, token) },
                        toggleReminder = { t -> vm.toggleReminder(t) },
                        toggleDone = { t -> vm.toggleTask(t) },
                        toggleProgress = { t -> vm.toggleTaskProgress(t) },
                        toggleFavorite = { t -> vm.toggleFavoriteTask(t) }
                    )
                )
            }
        }
}

internal fun NavGraphBuilder.favoritRoute(vm: AppViewModel, nav: NavHostController, openTasksInJadwal: () -> Unit) {
        composable("favorit") {
            SyncRefresh(vm) {
                FavoritScreen(
                    workspacesFlow = vm.workspaces,
                    chaptersFlow = vm.allChapters,
                    materialsFlow = vm.allMaterials,
                    tasksFlow = vm.tasks,
                    draftsFlow = vm.drafts,
                    actions = FavoriteActions(
                        toggleWorkspace = { w -> vm.toggleFavoriteWorkspace(w) },
                        toggleChapter = { c -> vm.toggleFavoriteChapter(c) },
                        toggleMaterial = { m -> vm.toggleFavoriteMaterial(m) },
                        toggleTask = { t -> vm.toggleFavoriteTask(t) },
                        toggleDraft = { d -> vm.toggleFavoriteDraft(d) },
                        openDraft = { d -> vm.setDraftEditTarget(d) }
                    ),
                    onBack = { nav.popBackStack() },
                    onOpenWorkspace = { id -> vm.selectWorkspace(id); nav.navigate("workspace/$id") },
                    onOpenChapter = { id -> vm.selectChapter(id); nav.navigate("chapter/$id") },
                    onOpenTasks = openTasksInJadwal
                )
            }
        }
}

internal fun NavGraphBuilder.settingsRoute(vm: AppViewModel, nav: NavHostController) {
        composable("settings") {
            SettingsScreen(
                tampilan = SettingsTampilan(
                    themeMode = vm.themeMode, accent = vm.accent, language = vm.language,
                    onToggleDark = { vm.toggleDarkMode() },
                    onSetAccent = { vm.setAccent(it) },
                    onSetLanguage = { vm.setLanguage(it) }
                ),
                ai = vm.ai,
                notifikasi = SettingsNotifikasi(
                    quietHoursEnabled = vm.quietHoursEnabled,
                    dailyReminderEnabled = vm.dailyReminderEnabled,
                    draftSuggestionNotifEnabled = vm.draftSuggestionNotifEnabled,
                    setQuietHoursEnabled = { vm.setQuietHoursEnabled(it) },
                    setDailyReminderEnabled = { vm.setDailyReminderEnabled(it) },
                    setDraftSuggestionNotifEnabled = { vm.setDraftSuggestionNotifEnabled(it) }
                ),
                dataOps = SettingsData(
                    buildExportFile = { vm.buildExportFile() },
                    restoreFromFile = { vm.restoreFromFile(it) },
                    buildReportPdfFiles = { vm.buildReportPdfFiles() }
                ),
                onBack = { nav.popBackStack() }
            )
        }
}

internal fun NavGraphBuilder.akunRoute(vm: AppViewModel, nav: NavHostController) {
        composable("akun") {
            AkunScreen(
                profil = ProfilUi(
                    profile = vm.profile, avatar = vm.avatar, saving = vm.profileSaving, error = vm.profileError,
                    saveDisplayName = { vm.saveDisplayName(it) },
                    clearError = { vm.clearProfileError() },
                    refresh = { vm.refreshProfile() }
                ),
                akun = AkunUi(
                    currentUser = vm.currentUser, authLoading = vm.authLoading, authError = vm.authError,
                    syncLoading = vm.syncLoading, syncError = vm.syncError, lastSyncedAt = vm.lastSyncedAt,
                    accountMismatchEmail = vm.accountMismatchEmail,
                    signInWithGoogle = { vm.signInWithGoogle(it) },
                    syncNow = { vm.syncNow() },
                    signOut = { vm.signOut() },
                    switchAccount = { vm.switchAccount() },
                    deleteLoading = vm.accountDeleting, deleteError = vm.accountDeleteError,
                    deleteAccount = { vm.deleteAccount() },
                    clearDeleteError = { vm.clearAccountDeleteError() },
                    masuk = akunMasukUi(vm)
                ),
                onBack = { nav.popBackStack() }
            )
        }
}

internal fun profilRingkas(vm: AppViewModel) = ProfilRingkas(
    currentUser = vm.currentUser, profile = vm.profile, avatar = vm.avatar, greetingName = vm.greetingName
)

internal fun akunMasukUi(vm: AppViewModel) = MasukUi(
    loading = vm.loginLoading, error = vm.loginError, notice = vm.loginNotice,
    signInWithEmail = { e, p -> vm.signInWithEmail(e, p) },
    signUpWithEmail = { e, p -> vm.signUpWithEmail(e, p) },
    sendPasswordReset = { vm.sendPasswordReset(it) },
    signInWithSocial = { vm.signInWithSocial(it) },
    clearMessages = { vm.clearLoginMessages() },
    passwordRecovery = vm.passwordRecovery, passwordSaving = vm.passwordSaving, passwordError = vm.passwordError,
    setNewPassword = { vm.setNewPassword(it) },
    dismissPasswordRecovery = { vm.dismissPasswordRecovery() }
)

@Composable
private fun SyncRefresh(vm: AppViewModel, content: @Composable () -> Unit) {
    val user by vm.currentUser.collectAsState()
    SyncRefreshBox(enabled = user != null, onRefresh = { vm.refreshFromCloud() }, content = content)
}

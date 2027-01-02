package com.ruangkerja.companion.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ruangkerja.companion.AppContainer
import com.ruangkerja.companion.RkrApplication
import com.ruangkerja.companion.auth.AuthUser
import com.ruangkerja.companion.data.AppRepository
import com.ruangkerja.companion.data.db.*
import com.ruangkerja.companion.data.profile.UserProfile
import com.ruangkerja.companion.ui.theme.AccentChoice
import com.ruangkerja.companion.ui.theme.ThemeMode
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.util.DraftMatch
import com.ruangkerja.companion.util.MatchConfidence
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AiState(val loading: Boolean = false, val error: String? = null)


data class NewChapterPrompt(
    val draft: Draft, val workspace: Workspace, val confidence: MatchConfidence,
    val orderIndex: Int, val suggestedName: String
)


class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val container: AppContainer = (app as? RkrApplication)?.container ?: AppContainer(app)
    private val repo  = container.repository
    val ai            = container.ai
    private val prefs = container.prefs
    private val draftSuggestions = DraftSuggestionController(repo, repo, repo, repo, repo, viewModelScope)
    private val taskController = TaskController(repo, viewModelScope, app)
    private val scheduleController = ScheduleController(repo, viewModelScope)
    private val preferencesController = PreferencesController(prefs, app)
    private val exportController = ExportController(repo, repo, repo, repo, repo, repo, app)
    private val accountSyncController = AccountSyncController(container.cloudSync, container.authSession, viewModelScope, app)
    private val profileController = ProfileController(
        viewModelScope, accountSyncController.currentUser, container.profileStore, container.profileCache, container.avatarSource
    )
    private val loginController = LoginController(
        scope = viewModelScope, auth = container.authSession, currentUser = accountSyncController.currentUser,
        recoveryEvents = com.ruangkerja.companion.auth.AuthLinkEvents.passwordRecovery,
        afterSignIn = { accountSyncController.awaitUserThenSync() }
    )
    private val accountDeletionController = AccountDeletionController(viewModelScope, container.cloudSync) {
        profileController.forget()
        accountSyncController.clearSyncState()
    }
    private val chapterController = ChapterController(repo, repo, repo, viewModelScope)
    private val searchController = SearchController(repo, repo, repo)
    private val workspaceController = WorkspaceController(repo, repo, viewModelScope, chapterController)
    private val editorController = EditorController()
    private val chapterGenerationController = ChapterGenerationController(ai, viewModelScope, chapterController)
    private val chapterDetail = ChapterDetailController(repo, repo, viewModelScope, ai)
    private val webExtractor = container.webExtractor
    private val materialController = MaterialController(repo, repo, viewModelScope, ai, ai, webExtractor, chapterDetail.chapterId)

    val currentUser: StateFlow<AuthUser?> = accountSyncController.currentUser
    val authLoading: StateFlow<Boolean> = accountSyncController.authLoading
    val authError: StateFlow<String?> = accountSyncController.authError
    val syncLoading: StateFlow<Boolean> = accountSyncController.syncLoading
    val syncError: StateFlow<String?> = accountSyncController.syncError
    val lastSyncedAt: StateFlow<Long?> = accountSyncController.lastSyncedAt
    val accountMismatchEmail: StateFlow<String?> = accountSyncController.accountMismatchEmail

    fun signInWithGoogle(context: android.content.Context) = accountSyncController.signInWithGoogle(context)
    fun signOut() { profileController.forget(); accountSyncController.signOut() }

    val loginLoading: StateFlow<Boolean> = loginController.loading
    val loginError: StateFlow<String?> = loginController.error
    val loginNotice: StateFlow<String?> = loginController.notice
    val passwordRecovery: StateFlow<Boolean> = loginController.passwordRecovery
    val passwordSaving: StateFlow<Boolean> = loginController.passwordSaving
    val passwordError: StateFlow<String?> = loginController.passwordError
    fun signInWithEmail(email: String, password: String) = loginController.signInWithEmail(email, password)
    fun signUpWithEmail(email: String, password: String) = loginController.signUpWithEmail(email, password)
    fun sendPasswordReset(email: String) = loginController.sendPasswordReset(email)
    fun signInWithSocial(provider: com.ruangkerja.companion.auth.SocialProvider) = loginController.signInWithSocial(provider)
    fun clearLoginMessages() = loginController.clearMessages()
    fun setNewPassword(password: String) = loginController.setNewPassword(password)
    fun dismissPasswordRecovery() = loginController.dismissRecovery()
    fun syncNow() { accountSyncController.syncNow(); profileController.refresh() }
    suspend fun refreshFromCloud(): String? {
        accountSyncController.syncNow().join()
        syncLoading.first { !it }
        profileController.refresh()
        return syncError.value ?: accountMismatchEmail.value?.let { "Data di perangkat ini milik akun lain. Buka halaman Akun." }
    }
    fun switchAccount() = accountSyncController.switchAccount().also { job ->
        job.invokeOnCompletion { viewModelScope.launch { resetStateBoundToAccount() } }
    }

    val accountDeleting: StateFlow<Boolean> = accountDeletionController.deleting
    val accountDeleteError: StateFlow<String?> = accountDeletionController.error
    fun deleteAccount() = accountDeletionController.delete()
    fun clearAccountDeleteError() = accountDeletionController.clearError()

    val profile: StateFlow<UserProfile?> = profileController.profile
    val avatar: StateFlow<Bitmap?> = profileController.avatar
    val profileSaving: StateFlow<Boolean> = profileController.saving
    val profileError: StateFlow<String?> = profileController.error
    val greetingName: StateFlow<String?> = profileController.greetingName
    fun saveDisplayName(raw: String) = profileController.saveDisplayName(raw)
    fun clearProfileError() = profileController.clearError()
    fun refreshProfile() = profileController.refresh()

    val themeMode: StateFlow<ThemeMode> = preferencesController.themeMode
    val accent: StateFlow<AccentChoice> = preferencesController.accent
    val language: StateFlow<com.ruangkerja.companion.ui.theme.AppLanguage> = preferencesController.language
    fun setLanguage(lang: com.ruangkerja.companion.ui.theme.AppLanguage) = preferencesController.setLanguage(lang)
    fun toggleDarkMode() = preferencesController.toggleDarkMode()
    fun setThemeMode(mode: ThemeMode) = preferencesController.setThemeMode(mode)
    fun setAccent(choice: AccentChoice) = preferencesController.setAccent(choice)

    val layoutGrid: StateFlow<Boolean> = preferencesController.layoutGrid
    fun toggleLayoutGrid() = preferencesController.toggleLayoutGrid()

    fun search(query: String): List<SearchResult> = searchController.search(query)

    val quietHoursEnabled: StateFlow<Boolean> = preferencesController.quietHoursEnabled
    fun setQuietHoursEnabled(on: Boolean) = preferencesController.setQuietHoursEnabled(on)
    val dailyReminderEnabled: StateFlow<Boolean> = preferencesController.dailyReminderEnabled
    fun setDailyReminderEnabled(on: Boolean) = preferencesController.setDailyReminderEnabled(on)
    val draftSuggestionNotifEnabled: StateFlow<Boolean> = preferencesController.draftSuggestionNotifEnabled
    fun setDraftSuggestionNotifEnabled(on: Boolean) = preferencesController.setDraftSuggestionNotifEnabled(on)

    private fun markStudiedToday() {
        prefs.edit().putString("last_active_date", DateUtils.todayDateString()).apply()
    }

    suspend fun buildExportFile(): java.io.File = exportController.buildExportFile()
    suspend fun restoreFromFile(uri: android.net.Uri): Result<Int> = exportController.restoreFromFile(uri)
    suspend fun buildWorkspaceExportFile(wsId: String): java.io.File? = exportController.buildWorkspaceExportFile(wsId)
    suspend fun buildWorkspaceReportPdf(wsId: String): android.net.Uri? = exportController.buildWorkspaceReportPdf(wsId)
    suspend fun buildReportPdfFiles(): List<java.io.File> = exportController.buildReportPdfFiles()
    suspend fun buildChapterExportFile(chId: String): java.io.File? = exportController.buildChapterExportFile(chId)

    private val _showCreateDraft = MutableStateFlow(false)
    val showCreateDraft: StateFlow<Boolean> = _showCreateDraft
    fun setShowCreateDraft(show: Boolean) { _showCreateDraft.value = show }

    private val _draftEditTarget = MutableStateFlow<Draft?>(null)
    val draftEditTarget: StateFlow<Draft?> = _draftEditTarget
    fun setDraftEditTarget(draft: Draft?) { _draftEditTarget.value = draft }

    val isReady = repo.isReady().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val storageWriteFailures: Flow<WriteFailure> = repo.writeFailures
    val workspaces: StateFlow<List<Workspace>> = workspaceController.workspaces
    val drafts = repo.drafts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val suggestionHistory = repo.suggestions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addWorkspace(name: String, desc: String) = workspaceController.addWorkspace(name, desc)
    fun deleteDraft(id: String) = viewModelScope.launch { repo.deleteDraft(id) }
    fun upsertDraft(d: Draft) = viewModelScope.launch { repo.upsertDraft(d) }

    val draftMatch: StateFlow<Pair<Draft, DraftMatch>?> = draftSuggestions.draftMatch
    val chapterPicker: StateFlow<Triple<Draft, Workspace, List<Chapter>>?> = draftSuggestions.chapterPicker
    val manualMoveWorkspacePicker: StateFlow<Draft?> = draftSuggestions.manualMoveWorkspacePicker
    val newChapterPrompt: StateFlow<NewChapterPrompt?> = draftSuggestions.newChapterPrompt

    fun startManualMove(draft: Draft) = draftSuggestions.startManualMove(draft)
    fun cancelManualMove() = draftSuggestions.cancelManualMove()
    fun pickWorkspaceForManualMove(workspace: Workspace) = draftSuggestions.pickWorkspaceForManualMove(workspace)
    fun confirmNewChapterName(name: String) = draftSuggestions.confirmNewChapterName(name)
    fun cancelNewChapterPrompt() = draftSuggestions.cancelNewChapterPrompt()
    suspend fun checkDraftMatch(draft: Draft) = draftSuggestions.checkDraftMatch(draft)
    fun saveDraftAndCheckMatch(draft: Draft, shouldSave: Boolean, onDone: () -> Unit) = draftSuggestions.saveDraftAndCheckMatch(draft, shouldSave, onDone)
    fun reopenSuggestion(s: DraftSuggestion) = draftSuggestions.reopenSuggestion(s)
    fun clearDraftMatchPopup() = draftSuggestions.clearDraftMatchPopup()
    fun snoozeDraftMatch() = draftSuggestions.snoozeDraftMatch()
    fun dismissDraftMatch() = draftSuggestions.dismissDraftMatch()
    fun moveDraftToWorkspace() = draftSuggestions.moveDraftToWorkspace()
    fun cancelChapterPicker() = draftSuggestions.cancelChapterPicker()
    fun moveDraftToChapter(chapter: Chapter) = draftSuggestions.moveDraftToChapter(chapter)
    fun moveDraftToNewChapter() = draftSuggestions.moveDraftToNewChapter()

    fun deleteWorkspace(id: String) = workspaceController.deleteWorkspace(id)
    fun updateWorkspace(w: Workspace) = workspaceController.updateWorkspace(w)
    fun toggleWorkspacePin(w: Workspace) = workspaceController.toggleWorkspacePin(w)
    fun duplicateWorkspace(ws: Workspace) = workspaceController.duplicateWorkspace(ws)

    fun selectWorkspace(id: String) = chapterController.selectWorkspace(id)
    val chapters: StateFlow<List<Chapter>> = chapterController.chapters

    fun addChapter(wsId: String, name: String, desc: String = "") = chapterController.addChapter(wsId, name, desc)
    fun deleteChapter(id: String) = chapterController.deleteChapter(id)
    fun addChaptersBulk(wsId: String, items: List<Pair<String, String>>) = chapterController.addChaptersBulk(wsId, items)
    suspend fun ensureDefaultChapter(wsId: String): String = chapterController.ensureDefaultChapter(wsId)
    fun updateChapterInfo(c: Chapter) = chapterController.updateChapterInfo(c)
    fun moveChapter(ch: Chapter, targetWsId: String) = chapterController.moveChapter(ch, targetWsId)
    fun duplicateChapter(ch: Chapter) = chapterController.duplicateChapter(ch)

    private val _chId: StateFlow<String?> = chapterDetail.chapterId
    val chapter: StateFlow<Chapter?> = chapterDetail.chapter
    private val mindMapController = MindMapController(repo, repo, viewModelScope, ai, { chapterDetail.selectedNotes.value }) { _chId.value }
    private val flashcardController = FlashcardController(repo, viewModelScope, ai) { _chId.value }
    private val diskusiController = DiskusiController(repo, repo, repo, viewModelScope, ai, ai, _chId, { chapterDetail.selectedNotes.value }) { profileController.greetingName.value }

    fun selectChapter(id: String) {
        chapterDetail.open(id)
        mindMapController.clearState()
        flashcardController.clearFlashcardsError()
        markStudiedToday()
        prefs.edit().putString("last_chapter_id", id).apply()
        viewModelScope.launch {
            val ch = chapterDetail.load(id)
            mindMapController.load(ch?.mindMapJson)
            flashcardController.load(id)
            diskusiController.openLatestThread(id)
            try {
                val ws = ch?.workspaceId?.let { wsId -> repo.allWorkspacesOnce().find { it.id == wsId } }
                _lastChapterCard.value = if (ch != null && ws != null) ch to ws else null
            } catch (e: Exception) {   }
        }
    }

    fun clearTransientState() {
        diskusiController.resetActiveThread()
        mindMapController.reset()
        flashcardController.reset()
        chapterDetail.clearSummaryState()
    }

    val materials = materialController.materials

    suspend fun runTextAction(action: String, text: String): String? = materialController.runTextAction(action, text)

    fun addMaterial(chId: String, content: String, title: String = "") = materialController.addMaterial(chId, content, title)
    suspend fun importFromUrl(chId: String, url: String) = materialController.importFromUrl(chId, url)
    suspend fun importFromUrlInto(url: String, target: suspend () -> String): String = materialController.importFromUrlInto(url, target)
    fun updateMaterial(id: String, chId: String, content: String, createdAt: Long, title: String = "") =
        materialController.updateMaterial(id, chId, content, createdAt, title)
    fun deleteMaterial(id: String) = materialController.deleteMaterial(id)
    fun togglePinMaterial(m: Material) = materialController.togglePinMaterial(m)

    val editorTarget: StateFlow<EditorTarget?> = editorController.editorTarget
    fun openEditor(materialId: String, chapterId: String, title: String, content: String, createdAt: Long) =
        editorController.openEditor(materialId, chapterId, title, content, createdAt)
    fun closeEditor() = editorController.closeEditor()

    fun saveSummary(ch: Chapter, summary: String) = chapterDetail.saveSummary(ch, summary)

    val sumState: StateFlow<AiState> = chapterDetail.sumState
    val selectedNotes: StateFlow<Set<String>> = chapterDetail.selectedNotes
    fun selectNotes(ids: Set<String>) = chapterDetail.selectNotes(ids)

    fun summarize(ch: Chapter, extra: String = "") = chapterDetail.summarize(ch, extra)
    fun clearSumError() = chapterDetail.clearSumError()

    val chatThreads: StateFlow<List<ChatThread>> = diskusiController.chatThreads
    val activeThreadId: StateFlow<String?> = diskusiController.activeThreadId
    val chat: StateFlow<List<ChatMsg>> = diskusiController.chat
    val chatLoading: StateFlow<Boolean> = diskusiController.chatLoading
    val chatThinkingLevel: StateFlow<String?> = diskusiController.chatThinkingLevel

    fun setChatThinkingLevel(level: String?) = diskusiController.setChatThinkingLevel(level)
    fun selectChatThread(threadId: String) = diskusiController.selectChatThread(threadId)
    fun newChatThread() = diskusiController.newChatThread()
    fun deleteChatThread(threadId: String) = diskusiController.deleteChatThread(threadId)
    fun cancelChat() = diskusiController.cancelChat()
    fun sendChat(text: String, chapterId: String, fallbackCtx: String?) = diskusiController.sendChat(text, chapterId, fallbackCtx)

    val mindMap: StateFlow<MindMapData?> = mindMapController.mindMap
    val mindMapLoading: StateFlow<Boolean> = mindMapController.mindMapLoading
    val mindMapState: StateFlow<AiState> = mindMapController.mindMapState

    fun generateMindMap(ch: Chapter) = mindMapController.generateMindMap(ch)
    fun enrichMindMapWithAI(ch: Chapter) = mindMapController.enrichMindMapWithAI(ch)
    fun generateMindMapFromSummary(ch: Chapter) = mindMapController.generateMindMapFromSummary(ch)
    fun generateMindMapFromOutline(ch: Chapter, outline: String) = mindMapController.generateMindMapFromOutline(ch, outline)
    fun startManualMindMap(ch: Chapter) = mindMapController.startManualMindMap(ch)
    fun clearMindMap() = mindMapController.clearMindMap()

    fun addMindMapNode(parentId: String, label: String, category: String = "") = mindMapController.addMindMapNode(parentId, label, category)
    fun updateMindMapNode(id: String, label: String, category: String, relation: String, ordered: Boolean, note: String) =
        mindMapController.updateMindMapNode(id, label, category, relation, ordered, note)
    fun deleteMindMapNode(id: String) = mindMapController.deleteMindMapNode(id)
    fun moveMindMapNode(id: String, delta: Int) = mindMapController.moveMindMapNode(id, delta)
    fun addMindMapLink(from: String, to: String, relation: String) = mindMapController.addMindMapLink(from, to, relation)
    fun deleteMindMapLink(from: String, to: String) = mindMapController.deleteMindMapLink(from, to)

    val flashcards: StateFlow<List<Flashcard>> = flashcardController.flashcards
    val flashcardsLoading: StateFlow<Boolean> = flashcardController.flashcardsLoading
    val flashcardsState: StateFlow<AiState> = flashcardController.flashcardsState

    fun addFlashcard(front: String, back: String) = flashcardController.addFlashcard(front, back)
    fun deleteFlashcard(id: String) = flashcardController.deleteFlashcard(id)
    fun generateFlashcards(ch: Chapter) = flashcardController.generateFlashcards(ch)
    fun clearFlashcardsError() = flashcardController.clearFlashcardsError()

    val chapterGenLoading: StateFlow<Boolean> = chapterGenerationController.chapterGenLoading
    val chapterGenState: StateFlow<AiState> = chapterGenerationController.chapterGenState

    fun generateChaptersFromTopic(wsId: String, topic: String, count: Int?, onDone: () -> Unit = {}) =
        chapterGenerationController.generateChaptersFromTopic(wsId, topic, count, onDone)
    fun generateChaptersFromText(wsId: String, text: String, onDone: () -> Unit = {}) =
        chapterGenerationController.generateChaptersFromText(wsId, text, onDone)

    val tasks: StateFlow<List<Task>> = taskController.tasks
    val taskError: StateFlow<String?> = taskController.taskError
    fun clearTaskError() = taskController.clearTaskError()

    fun addTask(
        title: String, desc: String, deadline: String, priority: Int,
        syncCalendar: Boolean = false, reminderEnabled: Boolean = false, reminderMinutes: Int = 1440,
        wsId: String? = null, googleAccessToken: String? = null, deadlineTime: String = ""
    ) = taskController.addTask(title, desc, deadline, priority, syncCalendar, reminderEnabled, reminderMinutes, wsId, googleAccessToken, deadlineTime)
    fun toggleTask(t: Task) = taskController.toggleTask(t)
    fun toggleTaskProgress(t: Task) = taskController.toggleTaskProgress(t)
    fun deleteTask(id: String, googleAccessToken: String? = null) = taskController.deleteTask(id, googleAccessToken)
    fun toggleCalendarSync(t: Task, googleAccessToken: String? = null) = taskController.toggleCalendarSync(t, googleAccessToken)
    fun toggleReminder(t: Task) = taskController.toggleReminder(t)

    val scheduleEntries: StateFlow<List<ScheduleEntry>> = scheduleController.scheduleEntries

    fun addScheduleEntry(title: String, startTime: String, endTime: String, location: String, daysOfWeek: Set<Int>) =
        scheduleController.addScheduleEntry(title, startTime, endTime, location, daysOfWeek)
    fun updateScheduleEntry(s: ScheduleEntry) = scheduleController.updateScheduleEntry(s)
    fun deleteScheduleEntry(id: String) = scheduleController.deleteScheduleEntry(id)

    private val _lastChapterCard = MutableStateFlow<Pair<Chapter, Workspace>?>(null)
    val lastChapterCard: StateFlow<Pair<Chapter, Workspace>?> = _lastChapterCard

    private fun resolveLastChapterCard(chapterId: String?) {
        if (chapterId.isNullOrBlank()) { _lastChapterCard.value = null; return }
        viewModelScope.launch {
            try {
                val ch = repo.chapter(chapterId)
                val ws = ch?.workspaceId?.let { wsId -> repo.allWorkspacesOnce().find { it.id == wsId } }
                _lastChapterCard.value = if (ch != null && ws != null) ch to ws else null
            } catch (e: Exception) {
                _lastChapterCard.value = null
            }
        }
    }

    private fun resetStateBoundToAccount() {
        draftSuggestions.resetForAccountSwitch()
        clearTransientState()
        _lastChapterCard.value = null
        prefs.edit().remove("last_chapter_id").apply()
    }

    val allChapters = repo.allChaptersFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allMaterials = repo.allMaterialsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleFavoriteWorkspace(w: Workspace) = viewModelScope.launch { repo.insertWorkspace(w.copy(favorited = !w.favorited)) }
    fun toggleFavoriteChapter(c: Chapter) = viewModelScope.launch { repo.updateChapter(c.copy(favorited = !c.favorited)) }
    fun toggleFavoriteMaterial(m: Material) = viewModelScope.launch { repo.updateMaterial(m.copy(favorited = !m.favorited)) }
    fun toggleFavoriteTask(t: Task) = taskController.toggleFavoriteTask(t)
    fun toggleFavoriteDraft(d: Draft) = viewModelScope.launch { repo.updateDraft(d.copy(favorited = !d.favorited)) }

    init {
        viewModelScope.launch {
            var sebelumnya = false
            accountSyncController.syncLoading.collect { sekarang ->
                if (sebelumnya && !sekarang) {
                    try { resolveLastChapterCard(prefs.getString("last_chapter_id", null)) } catch (e: Exception) {   }
                }
                sebelumnya = sekarang
            }
        }
        viewModelScope.launch {
            repo.isReady().first { it }
            try {
                resolveLastChapterCard(prefs.getString("last_chapter_id", null))
            } catch (e: Exception) {   }
            try {
                draftSuggestions.scanLegacyDrafts()
            } catch (e: kotlinx.coroutines.CancellationException) { throw e
            } catch (e: Exception) {   }
            try {
                draftSuggestions.checkDormantMatches()
            } catch (e: kotlinx.coroutines.CancellationException) { throw e
            } catch (e: Exception) {   }
        }
    }
}

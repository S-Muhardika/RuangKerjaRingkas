package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.ChapterStore
import com.ruangkerja.companion.data.DataReadiness
import com.ruangkerja.companion.data.DraftStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.WorkspaceStore
import com.ruangkerja.companion.data.db.*
import com.ruangkerja.companion.util.DRAFT_DORMANT_MS
import com.ruangkerja.companion.util.DraftMatch
import com.ruangkerja.companion.util.MatchConfidence
import com.ruangkerja.companion.util.findMatchingWorkspace
import com.ruangkerja.companion.util.generateChapterName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class DraftSuggestionController(
    private val readiness: DataReadiness,
    private val workspaceStore: WorkspaceStore,
    private val chapterStore: ChapterStore,
    private val materialStore: MaterialStore,
    private val draftStore: DraftStore,
    private val scope: CoroutineScope
) {

    private val _draftMatch = MutableStateFlow<Pair<Draft, DraftMatch>?>(null)
    val draftMatch: StateFlow<Pair<Draft, DraftMatch>?> = _draftMatch

    private val _chapterPicker = MutableStateFlow<Triple<Draft, Workspace, List<Chapter>>?>(null)
    val chapterPicker: StateFlow<Triple<Draft, Workspace, List<Chapter>>?> = _chapterPicker

    private val _manualMoveWorkspacePicker = MutableStateFlow<Draft?>(null)
    val manualMoveWorkspacePicker: StateFlow<Draft?> = _manualMoveWorkspacePicker

    fun startManualMove(draft: Draft) { _manualMoveWorkspacePicker.value = draft }
    fun cancelManualMove() { _manualMoveWorkspacePicker.value = null }

    fun pickWorkspaceForManualMove(workspace: Workspace) {
        val draft = _manualMoveWorkspacePicker.value ?: return
        _manualMoveWorkspacePicker.value = null
        scope.launch {
            val chapters = withRootNotes(workspace.id, chapterStore.allChaptersOnce().filter { it.workspaceId == workspace.id })
            _chapterPicker.value = Triple(draft, workspace, chapters)
        }
    }

    private val _newChapterPrompt = MutableStateFlow<NewChapterPrompt?>(null)
    val newChapterPrompt: StateFlow<NewChapterPrompt?> = _newChapterPrompt

    private fun promptNewChapterName(draft: Draft, workspace: Workspace, confidence: MatchConfidence, orderIndex: Int) {
        _newChapterPrompt.value = NewChapterPrompt(draft, workspace, confidence, orderIndex, generateChapterName(draft))
    }

    fun confirmNewChapterName(name: String) {
        val p = _newChapterPrompt.value ?: return
        _newChapterPrompt.value = null
        scope.launch {
            val chapter = Chapter(workspaceId = p.workspace.id, name = name.trim().ifBlank { p.suggestedName }, orderIndex = p.orderIndex)
            chapterStore.insertChapter(chapter)
            finishMoveDraft(p.draft, p.workspace, p.confidence, chapter)
        }
    }

    fun cancelNewChapterPrompt() { _newChapterPrompt.value = null }

    private fun suggestionId(draftId: String, workspaceId: String) = "${draftId}_$workspaceId"

    private suspend fun upsertSuggestionStatus(
        draft: Draft, workspace: Workspace, confidence: MatchConfidence, status: String,
        resolvedChapterName: String? = null
    ) {
        val id = suggestionId(draft.id, workspace.id)
        val existing = draftStore.suggestions().first().firstOrNull { it.id == id }
        draftStore.upsertSuggestion(
            (existing ?: DraftSuggestion(
                id = id, draftId = draft.id, draftTitleSnapshot = draft.title,
                draftContentSnapshot = draft.content,
                workspaceId = workspace.id, workspaceNameSnapshot = workspace.name,
                confidence = confidence.name, status = status
            )).copy(
                draftTitleSnapshot = draft.title, draftContentSnapshot = draft.content,
                workspaceNameSnapshot = workspace.name,
                confidence = confidence.name, status = status,
                resolvedChapterNameSnapshot = resolvedChapterName ?: existing?.resolvedChapterNameSnapshot
            )
        )
    }

    suspend fun checkDraftMatch(draft: Draft) {
        if (System.currentTimeMillis() < draft.snoozedMatchUntil) return
        val match = findMatchingWorkspace(draft, workspaceStore.allWorkspacesOnce()) ?: return
        upsertSuggestionStatus(draft, match.workspace, match.confidence, "PENDING")
    }

    suspend fun checkDormantMatches() {
        readiness.awaitFullyReady()
        if (_draftMatch.value != null) return
        val now = System.currentTimeMillis()
        val drafts = draftStore.drafts().first()
        val workspaces = workspaceStore.allWorkspacesOnce()
        val pending = draftStore.suggestions().first().filter { it.status == "PENDING" }
        for (s in pending) {
            val draft = drafts.firstOrNull { it.id == s.draftId } ?: continue
            if (now - draft.updatedAt < DRAFT_DORMANT_MS) continue
            if (now < draft.snoozedMatchUntil) continue
            val ws = workspaces.firstOrNull { it.id == s.workspaceId } ?: continue
            val confidence = if (s.confidence == "HIGH") MatchConfidence.HIGH else MatchConfidence.MEDIUM
            _draftMatch.value = draft to DraftMatch(ws, confidence)
            upsertSuggestionStatus(draft, ws, confidence, "SEEN")
            break
        }
    }

    suspend fun scanLegacyDrafts() {
        readiness.awaitFullyReady()
        val drafts = draftStore.drafts().first()
        if (drafts.isEmpty()) return
        val workspaces = workspaceStore.allWorkspacesOnce()
        if (workspaces.isEmpty()) return
        val handled = draftStore.suggestions().first().map { it.draftId }.toSet()
        val now = System.currentTimeMillis()
        val candidates = withContext(Dispatchers.Default) {
            drafts.mapNotNull { d ->
                if (d.id in handled) return@mapNotNull null
                if (d.title.isBlank() && d.content.isBlank()) return@mapNotNull null
                if (now < d.snoozedMatchUntil) return@mapNotNull null
                findMatchingWorkspace(d, workspaces)?.let { m -> d to m }
            }
        }
        for ((d, m) in candidates) {
            upsertSuggestionStatus(d, m.workspace, m.confidence, "PENDING")
        }
    }

    fun saveDraftAndCheckMatch(draft: Draft, shouldSave: Boolean, onDone: () -> Unit) {
        scope.launch {
            if (shouldSave) draftStore.upsertDraft(draft.copy(updatedAt = System.currentTimeMillis()))
            checkDraftMatch(draft)
            onDone()
        }
    }

    fun reopenSuggestion(s: DraftSuggestion) {
        if (s.status != "SEEN" && s.status != "SNOOZED" && s.status != "PENDING") return
        scope.launch {
            val draft = draftStore.drafts().first().firstOrNull { it.id == s.draftId } ?: return@launch
            val ws = workspaceStore.allWorkspacesOnce().firstOrNull { it.id == s.workspaceId } ?: return@launch
            val confidence = if (s.confidence == "HIGH") MatchConfidence.HIGH else MatchConfidence.MEDIUM
            _draftMatch.value = draft to DraftMatch(ws, confidence)
        }
    }

    fun clearDraftMatchPopup() { _draftMatch.value = null }

    fun resetForAccountSwitch() {
        _draftMatch.value = null
        _chapterPicker.value = null
        _manualMoveWorkspacePicker.value = null
        _newChapterPrompt.value = null
    }

    fun snoozeDraftMatch() {
        val (draft, match) = _draftMatch.value ?: return
        _draftMatch.value = null
        val sixHours = 6 * 60 * 60 * 1000L
        scope.launch {
            draftStore.upsertDraft(draft.copy(snoozedMatchUntil = System.currentTimeMillis() + sixHours))
            upsertSuggestionStatus(draft, match.workspace, match.confidence, "SNOOZED")
        }
    }

    fun dismissDraftMatch() {
        val (draft, match) = _draftMatch.value ?: return
        _draftMatch.value = null
        scope.launch {
            draftStore.upsertDraft(draft.copy(dismissedMatchWorkspaceIds = draft.dismissedMatchWorkspaceIds + match.workspace.id))
            upsertSuggestionStatus(draft, match.workspace, match.confidence, "DISMISSED")
        }
    }

    fun moveDraftToWorkspace() {
        val (draft, match) = _draftMatch.value ?: return
        _draftMatch.value = null
        scope.launch {
            val targets = withRootNotes(match.workspace.id, chapterStore.allChaptersOnce().filter { it.workspaceId == match.workspace.id })
            if (targets.size > 1) {
                _chapterPicker.value = Triple(draft, match.workspace, targets)
            } else {
                finishMoveDraft(draft, match.workspace, match.confidence, targets.first())
            }
        }
    }

    private fun withRootNotes(workspaceId: String, chapters: List<Chapter>): List<Chapter> {
        val root = chapters.firstOrNull { it.isRootNotes }
            ?: Chapter(id = rootChapterId(workspaceId), workspaceId = workspaceId, name = "Catatan", orderIndex = chapters.size)
        return listOf(root) + chapters.filterNot { it.id == root.id }
    }

    fun cancelChapterPicker() { _chapterPicker.value = null }

    private suspend fun suggestionConfidence(draftId: String, workspaceId: String): MatchConfidence =
        draftStore.suggestions().first().firstOrNull { it.id == suggestionId(draftId, workspaceId) }
            ?.let { if (it.confidence == "HIGH") MatchConfidence.HIGH else MatchConfidence.MEDIUM } ?: MatchConfidence.MEDIUM

    fun moveDraftToChapter(chapter: Chapter) {
        val (draft, ws, _) = _chapterPicker.value ?: return
        _chapterPicker.value = null
        scope.launch {
            val confidence = suggestionConfidence(draft.id, ws.id)
            finishMoveDraft(draft, ws, confidence, chapter)
        }
    }

    fun moveDraftToNewChapter() {
        val (draft, ws, existing) = _chapterPicker.value ?: return
        _chapterPicker.value = null
        scope.launch {
            val confidence = suggestionConfidence(draft.id, ws.id)
            promptNewChapterName(draft, ws, confidence, existing.size)
        }
    }

    private suspend fun finishMoveDraft(draft: Draft, workspace: Workspace, confidence: MatchConfidence, chapter: Chapter) {
        if (chapter.isRootNotes && chapterStore.allChaptersOnce().none { it.id == chapter.id }) chapterStore.insertChapter(chapter)
        materialStore.insertMaterial(Material(chapterId = chapter.id, title = draft.title, content = draft.content))
        draftStore.deleteDraft(draft.id)
        upsertSuggestionStatus(draft, workspace, confidence, "ACCEPTED", resolvedChapterName = chapter.name)
    }
}

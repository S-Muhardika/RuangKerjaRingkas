package com.ruangkerja.companion.data

import com.ruangkerja.companion.data.db.*
import com.ruangkerja.companion.data.sync.SyncEntity
import com.ruangkerja.companion.data.sync.SyncLocalStore
import com.ruangkerja.companion.data.sync.SyncMetaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import java.io.File
import com.ruangkerja.companion.util.AppJsonPretty

class AppRepository(private val db: LocalDataSource, private val syncMeta: SyncMetaStore) :
    DataReadiness, WorkspaceStore, ChapterStore, MaterialStore, ChunkStore, ChatStore,
    ScheduleStore, TaskStore, DraftStore, FlashcardStore, SyncLocalStore {
    override fun isReady(): Flow<Boolean> = db.isReady

    val writeFailures: Flow<WriteFailure> get() = db.writeFailures

    override suspend fun awaitFullyReady() = db.awaitFullyLoaded()

    override fun allWorkspacesOnce() = db.allWorkspacesOnce()
    override fun allChaptersOnce() = db.allChaptersOnce()
    override fun allMaterialsOnce() = db.allMaterialsOnce()
    override fun allTasksOnce() = db.allTasksOnce()
    override fun allFlashcardSetsOnce() = db.allFlashcardSetsOnce()

    override fun workspaces(): Flow<List<Workspace>> = db.workspacesFlow()

    override suspend fun insertWorkspace(w: Workspace) = db.insertWorkspace(w.copy(updatedAt = System.currentTimeMillis()))

    override suspend fun deleteWorkspace(id: String) {
        val chapterIds = db.chaptersFlow(id).first().map { it.id }
        val materialIds = chapterIds.flatMap { chId -> db.materialsFlow(chId).first().map { it.id } }
        db.suggestionsFlow().first().filter { it.workspaceId == id }.forEach { db.deleteSuggestion(it.id) }
        db.deleteWorkspace(id)
        syncMeta.recordTombstone(SyncEntity.WORKSPACE, id)
        chapterIds.forEach {
            syncMeta.recordTombstone(SyncEntity.CHAPTER, it)
            syncMeta.recordTombstone(SyncEntity.FLASHCARD_SET, it)
        }
        materialIds.forEach { syncMeta.recordTombstone(SyncEntity.MATERIAL, it) }
    }

    override suspend fun applyRemoteUpsertWorkspace(w: Workspace) {
        val local = db.workspacesFlow().first().firstOrNull { it.id == w.id }
        db.insertWorkspace(if (local != null) w.copy(favorited = local.favorited) else w)
    }
    override suspend fun applyRemoteDeleteWorkspace(id: String) = db.deleteWorkspace(id)

    override fun chapters(wsId: String): Flow<List<Chapter>> = db.chaptersFlow(wsId)
    override fun allChaptersFlow(): Flow<List<Chapter>> = db.allChaptersFlow()
    override suspend fun chapter(id: String): Chapter? = db.chapter(id)
    override suspend fun chapterCount(wsId: String): Int = db.chapterCount(wsId)

    override suspend fun insertChapter(c: Chapter) = db.insertChapter(c.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun updateChapter(c: Chapter) = db.updateChapter(c.copy(updatedAt = System.currentTimeMillis()))

    override suspend fun deleteChapter(id: String) {
        val materialIds = db.materialsFlow(id).first().map { it.id }
        db.deleteChapter(id)
        syncMeta.recordTombstone(SyncEntity.CHAPTER, id)
        syncMeta.recordTombstone(SyncEntity.FLASHCARD_SET, id)
        materialIds.forEach { syncMeta.recordTombstone(SyncEntity.MATERIAL, it) }
    }

    override suspend fun applyRemoteUpsertChapter(c: Chapter) {
        val local = db.chapter(c.id)
        db.insertChapter(if (local != null) c.copy(favorited = local.favorited) else c)
    }
    override suspend fun applyRemoteDeleteChapter(id: String) = db.deleteChapter(id)

    override fun materials(chId: String): Flow<List<Material>> = db.materialsFlow(chId)
    override suspend fun materialsOnce(chId: String): List<Material> = db.materialsOnce(chId)
    override fun allMaterialsFlow(): Flow<List<Material>> = db.allMaterialsFlow()

    override suspend fun insertMaterial(m: Material) = db.insertMaterial(m.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun updateMaterial(m: Material) = db.updateMaterial(m.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun deleteMaterial(id: String) {
        db.deleteMaterial(id)
        syncMeta.recordTombstone(SyncEntity.MATERIAL, id)
    }

    override suspend fun applyRemoteUpsertMaterial(m: Material) {
        val local = db.allMaterialsOnce().firstOrNull { it.id == m.id }
        db.updateMaterial(if (local != null) m.copy(favorited = local.favorited) else m)
    }
    override suspend fun applyRemoteDeleteMaterial(id: String) = db.deleteMaterial(id)

    override fun chunksForChapter(chId: String): List<MaterialChunk> = db.chunksForChapter(chId)
    override suspend fun replaceChunksForMaterial(materialId: String, chunks: List<MaterialChunk>) = db.replaceChunksForMaterial(materialId, chunks)

    override fun chatThreads(chId: String): Flow<List<ChatThread>> = db.chatThreadsFlow(chId)
    override suspend fun chatThreadsOnce(chId: String): List<ChatThread> = db.chatThreadsOnce(chId)
    override suspend fun insertChatThread(t: ChatThread) = db.insertChatThread(t)
    override suspend fun touchChatThread(id: String, updatedAt: Long) = db.touchChatThread(id, updatedAt)
    override suspend fun deleteChatThread(id: String) = db.deleteChatThread(id)
    override fun chatMessages(threadId: String): Flow<List<ChatMsg>> = db.chatMessagesFlow(threadId)
    override suspend fun chatMessagesOnce(threadId: String): List<ChatMsg> = db.chatMessagesOnce(threadId)
    override suspend fun insertChatMessage(m: ChatMsg) = db.insertChatMessage(m)
    override suspend fun updateChatMessage(m: ChatMsg, persist: Boolean) = db.updateChatMessage(m, persist)

    override fun scheduleEntries(): Flow<List<ScheduleEntry>> = db.scheduleEntriesFlow()
    override suspend fun insertScheduleEntry(s: ScheduleEntry) = db.insertScheduleEntry(s.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun updateScheduleEntry(s: ScheduleEntry) = db.updateScheduleEntry(s.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun deleteScheduleEntry(id: String) = db.deleteScheduleEntry(id)

    override fun tasks(): Flow<List<Task>> = db.tasksFlow()

    override suspend fun insertTask(t: Task) = db.insertTask(t.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun updateTask(t: Task) = db.updateTask(t.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun deleteTask(id: String) {
        db.deleteTask(id)
        syncMeta.recordTombstone(SyncEntity.TASK, id)
    }

    override suspend fun applyRemoteUpsertTask(remote: Task) {
        val existing = db.tasksFlow().first().find { it.id == remote.id }
        val merged = remote.copy(calendarEventId = existing?.calendarEventId, favorited = existing?.favorited ?: false)
        if (existing != null) db.updateTask(merged) else db.insertTask(merged)
    }
    override suspend fun applyRemoteDeleteTask(id: String) = db.deleteTask(id)

    override suspend fun unlinkDanglingTaskWorkspaceRefs() {
        val validWorkspaceIds = db.allWorkspacesOnce().map { it.id }.toSet()
        val dangling = db.allTasksOnce().filter { it.workspaceId != null && it.workspaceId !in validWorkspaceIds }
        for (t in dangling) db.updateTask(t.copy(workspaceId = null))
    }

    override fun drafts(): Flow<List<Draft>> = db.draftsFlow()

    override suspend fun insertDraft(d: Draft) = db.insertDraft(d.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun updateDraft(d: Draft) = db.updateDraft(d.copy(updatedAt = System.currentTimeMillis()))
    override suspend fun deleteDraft(id: String) {
        db.suggestionsFlow().first().filter { it.draftId == id }.forEach { db.deleteSuggestion(it.id) }
        db.deleteDraft(id)
        syncMeta.recordTombstone(SyncEntity.DRAFT, id)
    }

    override suspend fun applyRemoteUpsertDraft(remote: Draft) {
        val local = db.draftsFlow().first().firstOrNull { it.id == remote.id }
        if (local == null) {
            db.insertDraft(remote)
        } else {
            db.updateDraft(
                remote.copy(
                    title = remote.title.ifBlank { local.title },
                    dismissedMatchWorkspaceId = local.dismissedMatchWorkspaceId,
                    dismissedMatchWorkspaceIds = local.dismissedMatchWorkspaceIds,
                    snoozedMatchUntil = local.snoozedMatchUntil,
                    favorited = local.favorited
                )
            )
        }
    }
    override suspend fun applyRemoteDeleteDraft(id: String) = db.deleteDraft(id)

    override suspend fun upsertDraft(d: Draft) {
        val stamped = d.copy(updatedAt = System.currentTimeMillis())
        val exists = db.draftsFlow().first().any { it.id == d.id }
        if (exists) db.updateDraft(stamped) else db.insertDraft(stamped)
    }

    override fun suggestions(): Flow<List<DraftSuggestion>> = db.suggestionsFlow()
    override suspend fun upsertSuggestion(s: DraftSuggestion) {
        val stamped = s.copy(updatedAt = System.currentTimeMillis())
        val exists = db.suggestionsFlow().first().any { it.id == s.id }
        if (exists) db.updateSuggestion(stamped) else db.insertSuggestion(stamped)
    }
    override suspend fun deleteSuggestion(id: String) = db.deleteSuggestion(id)

    override fun flashcards(chId: String): List<FlashcardData> = db.flashcardsOnce(chId)

    override suspend fun saveFlashcards(chId: String, cards: List<FlashcardData>) {
        db.saveFlashcards(chId, cards)
        syncMeta.touchFlashcardSet(chId)
    }

    override suspend fun applyRemoteUpsertFlashcardSet(chId: String, cards: List<FlashcardData>, remoteUpdatedAt: Long) {
        db.saveFlashcards(chId, cards)
        syncMeta.touchFlashcardSet(chId, remoteUpdatedAt)
    }

    @Serializable
    private data class LocalBackupBundle(
        val backedUpAt: Long = System.currentTimeMillis(),
        val previousAccountEmail: String? = null,
        val workspaces: List<Workspace>,
        val chapters: List<Chapter>,
        val materials: List<Material>,
        val tasks: List<Task>,
        val drafts: List<Draft>,
        val flashcardSets: Map<String, List<FlashcardData>>
    )

    override suspend fun writeLocalBackup(filesDir: File, previousAccountEmail: String?): File = withContext(Dispatchers.IO) {
        val bundle = LocalBackupBundle(
            previousAccountEmail = previousAccountEmail,
            workspaces = db.allWorkspacesOnce(),
            chapters = db.allChaptersOnce(),
            materials = db.allMaterialsOnce(),
            tasks = db.allTasksOnce(),
            drafts = drafts().first(),
            flashcardSets = db.allFlashcardSetsOnce()
        )
        val dir = File(filesDir, "account_switch_backups").apply { mkdirs() }
        val file = File(dir, "backup_sebelum_ganti_akun_${System.currentTimeMillis()}.json")
        file.writeText(AppJsonPretty.encodeToString(bundle))
        file
    }

    override suspend fun wipeAllLocalDataForAccountSwitch() { db.wipeAllLocalData() }
}

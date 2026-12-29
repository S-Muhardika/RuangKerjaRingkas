package com.ruangkerja.companion.data.sync

import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.data.db.FlashcardData
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.data.db.Workspace
import kotlinx.coroutines.flow.Flow
import java.io.File

sealed class SyncResult {
    data class Success(val syncedAt: Long, val imageProblem: String? = null) : SyncResult()
    data class Failure(val message: String) : SyncResult()
    data class AccountMismatch(val previousEmail: String?) : SyncResult()
}

interface CloudSync {
    suspend fun syncNow(): SyncResult
    suspend fun switchAccountAndPullFresh(filesDir: File): SyncResult

    suspend fun deleteAccount(): Result<Unit>
}

interface SyncLocalStore {
    suspend fun awaitFullyReady()

    fun allWorkspacesOnce(): List<Workspace>
    fun allChaptersOnce(): List<Chapter>
    fun allMaterialsOnce(): List<Material>
    fun allTasksOnce(): List<Task>
    fun allFlashcardSetsOnce(): Map<String, List<FlashcardData>>
    fun drafts(): Flow<List<Draft>>

    suspend fun applyRemoteUpsertWorkspace(w: Workspace)
    suspend fun applyRemoteDeleteWorkspace(id: String)
    suspend fun applyRemoteUpsertChapter(c: Chapter)
    suspend fun applyRemoteDeleteChapter(id: String)
    suspend fun applyRemoteUpsertMaterial(m: Material)
    suspend fun applyRemoteDeleteMaterial(id: String)
    suspend fun applyRemoteUpsertTask(remote: Task)
    suspend fun applyRemoteDeleteTask(id: String)
    suspend fun applyRemoteUpsertDraft(remote: Draft)
    suspend fun applyRemoteDeleteDraft(id: String)
    suspend fun applyRemoteUpsertFlashcardSet(chId: String, cards: List<FlashcardData>, remoteUpdatedAt: Long)
    suspend fun unlinkDanglingTaskWorkspaceRefs()

    suspend fun writeLocalBackup(filesDir: File, previousAccountEmail: String?): File
    suspend fun wipeAllLocalDataForAccountSwitch()
}

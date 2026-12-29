package com.ruangkerja.companion.data.sync

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.first
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.data.db.Workspace

internal interface SyncStep {
    val entity: String
    val table: String
    val idColumn: String
    suspend fun push(client: SupabaseClient, userId: String, watermark: Long, meta: SyncMeta)
    suspend fun pull(client: SupabaseClient, watermark: Long)
}

internal inline fun <L : Any, reified R : Any> standardSyncStep(
    entityName: String,
    tableName: String,
    noinline readLocal: suspend () -> List<L>,
    noinline updatedAtOf: (L) -> Long,
    noinline toRemote: (L, String) -> R,
    noinline remoteId: (R) -> String,
    noinline remoteDeletedAt: (R) -> Long?,
    noinline toLocal: (R) -> L,
    noinline applyUpsert: suspend (L) -> Unit,
    noinline applyDelete: suspend (String) -> Unit
): SyncStep = object : SyncStep {
    override val entity: String = entityName
    override val table: String = tableName
    override val idColumn: String = "id"

    override suspend fun push(client: SupabaseClient, userId: String, watermark: Long, meta: SyncMeta) {
        val dirty = readLocal().filter { updatedAtOf(it) > watermark }
        for (chunk in dirty.chunked(PUSH_CHUNK_SIZE)) client.from(tableName).upsert(chunk.map { toRemote(it, userId) })
    }

    override suspend fun pull(client: SupabaseClient, watermark: Long) {
        forEachPage<R>(
            fetchPage = { awal, akhir ->
                client.from(tableName).select {
                    filter { gt("updated_at", watermark) }
                    order("updated_at", Order.ASCENDING)
                    order(idColumn, Order.ASCENDING)
                    range(awal..akhir)
                }.decodeList<R>()
            },
            onPage = { page ->
                for (r in page) {
                    if (remoteDeletedAt(r) != null) applyDelete(remoteId(r)) else applyUpsert(toLocal(r))
                }
            }
        )
    }
}

internal class FlashcardSyncStep(
    private val repo: SyncLocalStore,
    private val syncMeta: SyncMetaStore
) : SyncStep {
    override val entity: String = SyncEntity.FLASHCARD_SET
    override val table: String = "flashcard_sets"
    override val idColumn: String = "chapter_id"

    override suspend fun push(client: SupabaseClient, userId: String, watermark: Long, meta: SyncMeta) {
        val allSets = repo.allFlashcardSetsOnce()
        if (allSets.isEmpty()) return
        val validChapterIds = repo.allChaptersOnce().map { it.id }.toSet()
        val toPush = mutableListOf<RemoteFlashcardSet>()
        for ((chapterId, cards) in allSets) {
            if (chapterId !in validChapterIds) continue
            val known = meta.flashcardSetUpdatedAt[chapterId]
            if (known != null && known <= watermark) continue
            val stamp = known ?: System.currentTimeMillis()
            toPush += RemoteFlashcardSet(chapterId = chapterId, userId = userId, cards = cards, updatedAt = stamp)
            if (known == null) syncMeta.touchFlashcardSet(chapterId, stamp)
        }
        for (chunk in toPush.chunked(PUSH_CHUNK_SIZE)) client.from("flashcard_sets").upsert(chunk)
    }

    override suspend fun pull(client: SupabaseClient, watermark: Long) {
        forEachPage<RemoteFlashcardSet>(
            fetchPage = { awal, akhir ->
                client.from("flashcard_sets").select {
                    filter { gt("updated_at", watermark) }
                    order("updated_at", Order.ASCENDING)
                    order(idColumn, Order.ASCENDING)
                    range(awal..akhir)
                }.decodeList<RemoteFlashcardSet>()
            },
            onPage = { page -> applyFlashcardPage(page) }
        )
    }

    private suspend fun applyFlashcardPage(page: List<RemoteFlashcardSet>) {
        for (r in page) {
            val cards = if (r.deletedAt != null) emptyList() else r.cards
            repo.applyRemoteUpsertFlashcardSet(r.chapterId, cards, r.updatedAt)
        }
    }
}

internal fun syncSteps(repo: SyncLocalStore, syncMeta: SyncMetaStore): List<SyncStep> = listOf(
    standardSyncStep<Workspace, RemoteWorkspace>(
        entityName = SyncEntity.WORKSPACE, tableName = "workspaces",
        readLocal = { repo.allWorkspacesOnce() }, updatedAtOf = { it.updatedAt },
        toRemote = { l, userId -> l.toRemote(userId) }, remoteId = { it.id }, remoteDeletedAt = { it.deletedAt },
        toLocal = { it.toLocal() }, applyUpsert = { repo.applyRemoteUpsertWorkspace(it) },
        applyDelete = { repo.applyRemoteDeleteWorkspace(it) }
    ),
    standardSyncStep<Chapter, RemoteChapter>(
        entityName = SyncEntity.CHAPTER, tableName = "chapters",
        readLocal = { repo.allChaptersOnce() }, updatedAtOf = { it.updatedAt },
        toRemote = { l, userId -> l.toRemote(userId) }, remoteId = { it.id }, remoteDeletedAt = { it.deletedAt },
        toLocal = { it.toLocal() }, applyUpsert = { repo.applyRemoteUpsertChapter(it) },
        applyDelete = { repo.applyRemoteDeleteChapter(it) }
    ),
    standardSyncStep<Material, RemoteMaterial>(
        entityName = SyncEntity.MATERIAL, tableName = "materials",
        readLocal = { repo.allMaterialsOnce() }, updatedAtOf = { it.updatedAt },
        toRemote = { l, userId -> l.toRemote(userId) }, remoteId = { it.id }, remoteDeletedAt = { it.deletedAt },
        toLocal = { it.toLocal() }, applyUpsert = { repo.applyRemoteUpsertMaterial(it) },
        applyDelete = { repo.applyRemoteDeleteMaterial(it) }
    ),
    FlashcardSyncStep(repo, syncMeta),
    standardSyncStep<Task, RemoteTask>(
        entityName = SyncEntity.TASK, tableName = "tasks",
        readLocal = { repo.allTasksOnce() }, updatedAtOf = { it.updatedAt },
        toRemote = { l, userId -> l.toRemote(userId) }, remoteId = { it.id }, remoteDeletedAt = { it.deletedAt },
        toLocal = { it.toLocal() }, applyUpsert = { repo.applyRemoteUpsertTask(it) },
        applyDelete = { repo.applyRemoteDeleteTask(it) }
    ),
    standardSyncStep<Draft, RemoteDraft>(
        entityName = SyncEntity.DRAFT, tableName = "drafts",
        readLocal = { repo.drafts().first() }, updatedAtOf = { it.updatedAt },
        toRemote = { l, userId -> l.toRemote(userId) }, remoteId = { it.id }, remoteDeletedAt = { it.deletedAt },
        toLocal = { it.toLocal() }, applyUpsert = { repo.applyRemoteUpsertDraft(it) },
        applyDelete = { repo.applyRemoteDeleteDraft(it) }
    )
)

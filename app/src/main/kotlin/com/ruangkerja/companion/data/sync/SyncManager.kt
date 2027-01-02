package com.ruangkerja.companion.data.sync

import com.ruangkerja.companion.auth.describeSyncError
import com.ruangkerja.companion.auth.AuthSession
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class SyncManager(
    private val repo: SyncLocalStore,
    private val syncMeta: SyncMetaStore,
    private val auth: AuthSession,
    private val remote: () -> SupabaseClient,
    private val images: NoteImageSync? = null
) : CloudSync {

    private val client get() = remote()

    private val steps = syncSteps(repo, syncMeta)

    override suspend fun syncNow(): SyncResult = withContext(Dispatchers.IO) {
        val user = auth.currentUser.value
            ?: return@withContext SyncResult.Failure("Belum login — sinkronisasi butuh akun Google.")
        val userId = user.id
        try {
            repo.awaitFullyReady()

            val meta = syncMeta.snapshot()
            if (meta.syncedAccountId != null && meta.syncedAccountId != userId) {
                return@withContext SyncResult.AccountMismatch(meta.syncedAccountEmail)
            }

            val watermark = meta.lastSyncedAt
            repo.unlinkDanglingTaskWorkspaceRefs()

            val syncStartedAt = System.currentTimeMillis()

            for (step in steps) step.push(client, userId, watermark, meta)
            pushTombstones(userId, meta.tombstones)

            for (step in steps) step.pull(client, watermark)

            syncMeta.update {
                it.copy(
                    lastSyncedAt = syncStartedAt, tombstones = emptyList(),
                    syncedAccountId = userId, syncedAccountEmail = user.email
                )
            }
            SyncResult.Success(syncStartedAt, syncImages(userId, user.accessToken))
        } catch (e: Exception) {
            runCatching { android.util.Log.w("RKRSync", e) }
            SyncResult.Failure(describeSyncError(e.message))
        }
    }

    private suspend fun syncImages(userId: String, token: String): String? {
        val sync = images ?: return null
        return try {
            val texts = repo.allMaterialsOnce().map { it.content } + repo.drafts().first().map { it.content } +
                repo.allFlashcardSetsOnce().values.flatten().flatMap { listOf(it.front, it.back) }
            val failed = sync.sync(userId, token, texts)
            if (failed == 0) null else "Catatan tersinkron, tetapi $failed foto belum. Ketuk Sinkron lagi."
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching { android.util.Log.w("RKRSync", e) }
            "Catatan tersinkron, tetapi foto belum. Ketuk Sinkron lagi."
        }
    }

    override suspend fun switchAccountAndPullFresh(filesDir: java.io.File): SyncResult = withContext(Dispatchers.IO) {
        val user = auth.currentUser.value
            ?: return@withContext SyncResult.Failure("Belum login.")
        try {
            repo.awaitFullyReady()
            val previousEmail = syncMeta.snapshot().syncedAccountEmail
            repo.writeLocalBackup(filesDir, previousEmail)
            repo.wipeAllLocalDataForAccountSwitch()
            syncMeta.update { SyncMeta() }
            syncNow()
        } catch (e: Exception) {
            runCatching { android.util.Log.w("RKRSync", e) }
            SyncResult.Failure("Gagal pindah akun. Data lokal TIDAK jadi dihapus. Coba lagi.")
        }
    }

    override suspend fun deleteAccount(): Result<Unit> = withContext(Dispatchers.IO) {
        val user = auth.currentUser.value ?: return@withContext Result.failure(IllegalStateException("Belum login."))
        try {
            images?.deleteAll(user.id, user.accessToken)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return@withContext Result.failure(IllegalStateException("Foto di server belum bisa dihapus, jadi akun belum dihapus. Coba lagi.", e))
        }
        try {
            client.postgrest.rpc("delete_my_account")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return@withContext Result.failure(e)
        }
        try { syncMeta.update { SyncMeta() } } catch (e: CancellationException) { throw e } catch (_: Exception) {}
        try { auth.signOut() } catch (e: CancellationException) { throw e } catch (_: Exception) {}
        Result.success(Unit)
    }

    private suspend fun pushTombstones(userId: String, tombstones: List<Tombstone>) {
        for (t in tombstones) {
            val step = steps.firstOrNull { it.entity == t.entity } ?: continue
            val table = step.table
            val idColumn = step.idColumn
            client.from(table).update({
                set("deleted_at", t.deletedAt)
                set("updated_at", t.deletedAt)
            }) {
                filter {
                    eq(idColumn, t.id)
                    eq("user_id", userId)
                }
            }
        }
    }
}

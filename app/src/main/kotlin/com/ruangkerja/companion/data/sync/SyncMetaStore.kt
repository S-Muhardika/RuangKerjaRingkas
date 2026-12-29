package com.ruangkerja.companion.data.sync

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import java.io.File
import com.ruangkerja.companion.util.AppJson

interface SyncMetaStore {
    suspend fun snapshot(): SyncMeta
    suspend fun update(transform: (SyncMeta) -> SyncMeta): SyncMeta
    suspend fun recordTombstone(entity: String, id: String, deletedAt: Long = System.currentTimeMillis())
    suspend fun touchFlashcardSet(chapterId: String, updatedAt: Long = System.currentTimeMillis())
}

class FileSyncMetaStore(private val file: File) : SyncMetaStore {
    constructor(context: Context) : this(File(context.filesDir, "sync_meta.json"))

    private val json = AppJson

    private val mutex = Mutex()

    private suspend fun load(): SyncMeta = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext SyncMeta()
        try {
            val loaded: SyncMeta = json.decodeFromString(file.readText())
            loaded
        } catch (_: Exception) {
            quarantineCorruptFile()
            SyncMeta()
        }
    }

    private fun quarantineCorruptFile() {
        try {
            val dir = file.absoluteFile.parentFile ?: return
            file.renameTo(File(dir, "${file.name}$CORRUPT_INFIX${System.currentTimeMillis()}"))
            val old = dir.listFiles { f -> f.name.startsWith("${file.name}$CORRUPT_INFIX") }
                ?.sortedByDescending { it.name }
                ?.drop(MAX_QUARANTINED)
                .orEmpty()
            old.forEach { it.delete() }
        } catch (_: Exception) {}
    }

    private suspend fun save(meta: SyncMeta) = withContext(Dispatchers.IO) {
        try {
            val text = json.encodeToString(meta)
            val tmp = File(file.absoluteFile.parentFile, "${file.name}.tmp")
            tmp.writeText(text)
            if (!tmp.renameTo(file)) { file.writeText(text); tmp.delete() }
        } catch (_: Exception) {}
    }

    private companion object {
        const val CORRUPT_INFIX = ".corrupt-"
        const val MAX_QUARANTINED = 3
    }

    override suspend fun snapshot(): SyncMeta = load()

    override suspend fun update(transform: (SyncMeta) -> SyncMeta): SyncMeta = mutex.withLock {
        val updated = transform(load())
        save(updated)
        updated
    }

    override suspend fun recordTombstone(entity: String, id: String, deletedAt: Long) {
        update { meta -> meta.copy(tombstones = meta.tombstones + Tombstone(entity, id, deletedAt)) }
    }

    override suspend fun touchFlashcardSet(chapterId: String, updatedAt: Long) {
        update { meta -> meta.copy(flashcardSetUpdatedAt = meta.flashcardSetUpdatedAt + (chapterId to updatedAt)) }
    }
}

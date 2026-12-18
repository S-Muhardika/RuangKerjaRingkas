package com.ruangkerja.companion.data.sync

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import java.io.File
import com.ruangkerja.companion.util.AppJson

/**
 * Penyimpanan kecil khusus bookkeeping sinkronisasi (watermark terakhir sync, daftar
 * tombstone, timestamp per-chapter buat flashcard set) — SATU file (sync_meta.json).
 * Pola baca-ubah-tulis-seluruh-objek sama persis kayak LocalStorage.kt, tapi jauh lebih
 * sederhana karena cuma satu objek kecil, bukan beberapa list yang bisa gede.
 *
 * SENGAJA terpisah dari LocalStorage.kt yang udah ada — biar fitur sync ini seutuhnya
 * "nempel di atas" tanpa nyentuh sama sekali alur baca-tulis lokal yang udah jalan & teruji.
 */
interface SyncMetaStore {
    suspend fun snapshot(): SyncMeta
    suspend fun update(transform: (SyncMeta) -> SyncMeta): SyncMeta
    suspend fun recordTombstone(entity: String, id: String, deletedAt: Long = System.currentTimeMillis())
    suspend fun touchFlashcardSet(chapterId: String, updatedAt: Long = System.currentTimeMillis())
}

class FileSyncMetaStore(private val file: File) : SyncMetaStore {
    constructor(context: Context) : this(File(context.filesDir, "sync_meta.json"))

    private val json = AppJson

    // Lock biar dua pemanggil beruntun cepat (mis. saveFlashcards dipanggil berkali-kali saat
    // regenerate banyak chapter) nggak baca-ubah-tulis bersamaan dan saling nimpa — pelajaran
    // yang sama kayak race condition initJob yang pernah diperbaiki di LocalStorage.kt.
    private val mutex = Mutex()

    // [FIX, 10 Des — audit keamanan D-07] Dulu berkas ditulis langsung (writeText) dan berkas yang gagal dibaca dianggap
    // kosong lalu ditimpa pada penyimpanan berikutnya. Berkas terpotong (proses dimatikan, disk penuh) mengosongkan
    // syncedAccountId sehingga pengaman akun-berbeda mati. Kini: tulis ke berkas sementara lalu rename (atomik, sama
    // seperti JsonFileStore), dan berkas yang gagal dibaca dipindahkan ke "<nama>.corrupt-<waktu>" (maksimal 3 disimpan)
    // alih-alih ditimpa.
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

    /** Dipakai SyncManager di awal syncNow() — baca snapshot saat ini, di luar lock (aman,
     * karena SEMUA perubahan selama satu sync cycle numpuk lewat update() di bawah, bukan lewat
     * pemanggil lain yang nulis bersamaan di tengah-tengah satu sync berlangsung). */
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

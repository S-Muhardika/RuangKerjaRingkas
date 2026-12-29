package com.ruangkerja.companion.data.sync

import com.ruangkerja.companion.util.NoteImages
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

// [BARU, v2.2.165] Sinkron berkas foto catatan. Dibandingkan penuh tiap kali (bukan lewat watermark), jadi foto yang
// gagal terkirim atau terunduh dicoba lagi pada sinkron berikutnya.

/** Tempat foto di server, per akun. */
interface NoteImageRemote {
    suspend fun list(userId: String, token: String): Set<String>
    suspend fun upload(userId: String, token: String, file: File)
    suspend fun download(userId: String, token: String, name: String, target: File)
    suspend fun remove(userId: String, token: String, names: Collection<String>)
}

class NoteImageSync(private val remote: NoteImageRemote, private val imagesDir: () -> File) {

    /** Mengunggah foto yang belum ada di server dan mengunduh yang belum ada di perangkat. Mengembalikan jumlah yang gagal. */
    suspend fun sync(userId: String, token: String, texts: Iterable<String>): Int {
        val wanted = NoteImages.referencedNames(texts)
        if (wanted.isEmpty()) return 0
        val dir = imagesDir()
        val stored = remote.list(userId, token)
        var failed = 0
        for (name in wanted) {
            val file = File(dir, name)
            try {
                if (file.isFile && name !in stored) {
                    remote.upload(userId, token, file)
                } else if (!file.isFile && name in stored) {
                    dir.mkdirs()
                    // Ditulis ke berkas sementara dulu, supaya unduhan yang terputus tidak dianggap foto utuh.
                    val part = File(dir, ".$name.part")
                    try {
                        remote.download(userId, token, name, part)
                        if (!part.renameTo(file)) part.copyTo(file, overwrite = true)
                    } finally {
                        part.delete()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                failed++
            }
        }
        return failed
    }

    /** Menghapus semua foto milik akun di server (dipakai sebelum akun dihapus). Berkas di perangkat tidak disentuh. */
    suspend fun deleteAll(userId: String, token: String) {
        val stored = remote.list(userId, token)
        if (stored.isNotEmpty()) remote.remove(userId, token, stored)
    }
}

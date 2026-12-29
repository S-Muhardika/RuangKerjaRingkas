package com.ruangkerja.companion.data.sync

import com.ruangkerja.companion.util.NoteImages
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

interface NoteImageRemote {
    suspend fun list(userId: String, token: String): Set<String>
    suspend fun upload(userId: String, token: String, file: File)
    suspend fun download(userId: String, token: String, name: String, target: File)
    suspend fun remove(userId: String, token: String, names: Collection<String>)
}

class NoteImageSync(private val remote: NoteImageRemote, private val imagesDir: () -> File) {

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

    suspend fun deleteAll(userId: String, token: String) {
        val stored = remote.list(userId, token)
        if (stored.isNotEmpty()) remote.remove(userId, token, stored)
    }
}

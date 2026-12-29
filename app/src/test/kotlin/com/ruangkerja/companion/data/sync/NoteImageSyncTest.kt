package com.ruangkerja.companion.data.sync

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class NoteImageSyncTest {
    private class FakeRemote(val stored: MutableSet<String>, val broken: Set<String> = emptySet()) : NoteImageRemote {
        override suspend fun list(userId: String, token: String): Set<String> = stored.toSet()
        override suspend fun upload(userId: String, token: String, file: File) { stored.add(file.name) }
        override suspend fun download(userId: String, token: String, name: String, target: File) {
            target.writeText("isi")
            if (name in broken) throw java.io.IOException("putus")
        }
        override suspend fun remove(userId: String, token: String, names: Collection<String>) { stored.removeAll(names.toSet()) }
    }

    private fun note(name: String) = "![](/hp-lain/files/materi_images/$name)"
    private fun tempDir(): File = File.createTempFile("rkr", "").apply { delete(); mkdirs() }

    @Test fun unggahYangBelumAdaDanUnduhYangHilang() = runBlocking {
        val dir = tempDir()
        File(dir, "lokal.webp").writeText("a")
        val remote = FakeRemote(mutableSetOf("server.webp", "takdipakai.webp"))
        val failed = NoteImageSync(remote) { dir }.sync("u", "t", listOf(note("lokal.webp"), note("server.webp")))
        assertEquals(0, failed)
        assertEquals(setOf("server.webp", "takdipakai.webp", "lokal.webp"), remote.stored.toSet())
        assertEquals(setOf("lokal.webp", "server.webp"), dir.list()!!.toSet())
        dir.deleteRecursively()
        Unit
    }

    @Test fun unduhanTerputusTidakMeninggalkanBerkas() = runBlocking {
        val dir = tempDir()
        val remote = FakeRemote(mutableSetOf("a.webp"), broken = setOf("a.webp"))
        assertEquals(1, NoteImageSync(remote) { dir }.sync("u", "t", listOf(note("a.webp"))))
        assertEquals(0, dir.list()!!.size)
        dir.deleteRecursively()
        Unit
    }

    @Test fun hapusSemuaMengosongkanServer() = runBlocking {
        val remote = FakeRemote(mutableSetOf("a.webp", "b.jpg"))
        NoteImageSync(remote) { File("tidak-dipakai") }.deleteAll("u", "t")
        assertEquals(0, remote.stored.size)
    }
}

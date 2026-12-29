package com.ruangkerja.companion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class NoteImagesTest {
    private val line = "![foto](/data/user/0/lama/files/materi_images/a-1.jpg)"

    @Test fun mengenaliFotoDiBarisSendiriDanDiKutipan() {
        val text = "Judul\n$line\n> ![](/x/files/materi_images/b.jpg)\n![web](https://contoh.id/materi_images/c.jpg)"
        assertEquals(setOf("a-1.jpg", "b.jpg"), NoteImages.referencedNames(listOf(text)))
        assertEquals("a-1.jpg", NoteImages.nameIfImageLine("  $line  "))
        assertNull(NoteImages.nameIfImageLine("teks $line"))
    }

    @Test fun alamatDipindahKeFolderPerangkatIni() {
        assertEquals("a\n![foto](/baru/materi_images/a-1.jpg)\nb", NoteImages.relocate("a\n$line\nb", "/baru/materi_images"))
        assertEquals("lihat [foto] ya", NoteImages.hidePaths("lihat $line ya"))
    }

    @Test fun cadanganMembawaFotoDanMemulihkannya() {
        val root = tempDir()
        val source = File(root, "asal").apply { mkdirs() }
        File(source, "a-1.jpg").writeBytes(byteArrayOf(1, 2, 3))
        val out = ByteArrayOutputStream()
        BackupArchive.write(out, "{}", source, listOf("a-1.jpg", "hilang.jpg", "../x"))

        val staging = File(root, "sementara")
        assertEquals("{}", BackupArchive.read(ByteArrayInputStream(out.toByteArray()), staging))
        val target = File(root, "tujuan")
        assertEquals(1, BackupArchive.adoptImages(staging, target, listOf("a-1.jpg", "hilang.jpg")))
        assertEquals(3L, File(target, "a-1.jpg").length())
        root.deleteRecursively()
    }

    @Test fun namaEntriBerbahayaDiabaikan() {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            for (name in listOf("images/../../jahat", "images/sub/jahat", "images/.tersembunyi", "data.json")) {
                zos.putNextEntry(ZipEntry(name))
                zos.write("{}".toByteArray())
                zos.closeEntry()
            }
        }
        val root = tempDir()
        val staging = File(root, "a/b")
        assertEquals("{}", BackupArchive.read(ByteArrayInputStream(out.toByteArray()), staging))
        assertEquals(0, root.walk().count { it.isFile })
        root.deleteRecursively()
    }

    private fun tempDir(): File = File.createTempFile("rkr", "").apply { delete(); mkdirs() }
}

package com.ruangkerja.companion.util

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

// [BARU, v2.2.165] Susunan berkas cadangan: data.json (semua data) dan images/<nama> (foto yang dipakai catatan).
// Cadangan lama yang hanya berisi data.json tetap bisa dipulihkan.
object BackupArchive {
    private const val DATA = "data.json"
    private const val IMAGES = "images/"
    private const val MAX_IMAGE_BYTES = 16L * 1024 * 1024
    private const val MAX_ALL_IMAGE_BYTES = 1024L * 1024 * 1024

    /** Menulis [dataJson] beserta foto di [imagesDir] yang namanya ada di [names]; foto yang berkasnya tidak ada dilewati. */
    fun write(out: OutputStream, dataJson: String, imagesDir: File, names: Collection<String>) {
        ZipOutputStream(out).use { zos ->
            zos.putNextEntry(ZipEntry(DATA))
            zos.write(dataJson.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
            for (name in names) {
                val file = File(imagesDir, name)
                if (!NoteImages.isSafeName(name) || !file.isFile) continue
                zos.putNextEntry(ZipEntry(IMAGES + name))
                file.inputStream().use { it.copyTo(zos) }
                zos.closeEntry()
            }
        }
    }

    /** Membaca cadangan: mengembalikan isi data.json (null bila tidak ada) dan menaruh foto-fotonya di [staging]. */
    fun read(input: InputStream, staging: File): String? {
        var json: String? = null
        var imageBytes = 0L
        ZipInputStream(input).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (entry.name == DATA) {
                    json = BoundedRead.readText(zis, BoundedRead.MAX_IMPORT_BYTES)
                } else if (!entry.isDirectory && entry.name.startsWith(IMAGES)) {
                    // Nama entri berasal dari berkas pilihan pengguna: hanya nama polos yang diterima (tanpa "../").
                    val name = entry.name.removePrefix(IMAGES)
                    if (!NoteImages.isSafeName(name)) continue
                    staging.mkdirs()
                    imageBytes += File(staging, name).outputStream().use { BoundedRead.copy(zis, it, MAX_IMAGE_BYTES) }
                    if (imageBytes > MAX_ALL_IMAGE_BYTES) throw IOException("Foto di dalam cadangan terlalu besar.")
                }
            }
        }
        return json
    }

    /** Memindahkan foto yang memang dirujuk data dari [staging] ke [imagesDir]. Mengembalikan jumlah yang dipindahkan. */
    fun adoptImages(staging: File, imagesDir: File, wanted: Collection<String>): Int {
        var moved = 0
        for (name in wanted) {
            val source = File(staging, name)
            if (!NoteImages.isSafeName(name) || !source.isFile) continue
            imagesDir.mkdirs()
            val target = File(imagesDir, name)
            if (!source.renameTo(target)) source.copyTo(target, overwrite = true)
            moved++
        }
        return moved
    }
}

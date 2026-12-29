package com.ruangkerja.companion.util

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

object BoundedRead {
    const val MAX_IMPORT_BYTES = 64L * 1024 * 1024

    fun readText(input: InputStream, maxBytes: Long): String {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            total += n
            if (total > maxBytes) throw IOException("Isi berkas melebihi batas ${maxBytes / (1024 * 1024)} MB; berkas ini tidak dapat dipulihkan.")
            out.write(buffer, 0, n)
        }
        return out.toString(Charsets.UTF_8.name())
    }

    fun copy(input: InputStream, output: java.io.OutputStream, maxBytes: Long): Long {
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val n = input.read(buffer)
            if (n < 0) return total
            total += n
            if (total > maxBytes) throw IOException("Isi berkas melebihi batas ${maxBytes / (1024 * 1024)} MB; berkas ini tidak dapat dipulihkan.")
            output.write(buffer, 0, n)
        }
    }
}

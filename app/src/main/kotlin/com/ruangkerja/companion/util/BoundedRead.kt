package com.ruangkerja.companion.util

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

/**
 * [BARU, 9 Des — v2.2.121, audit pra-rilis S-4] Membaca teks dari aliran dengan BATAS ukuran. Dipakai impor cadangan: isi
 * `data.json` dalam zip dibaca seluruhnya ke memori, dan berkas zip yang dipilih pengguna bisa saja berisi entri yang sangat
 * besar (misalnya zip yang dimampatkan berlebihan), yang membuat aplikasi kehabisan memori. Dengan batas, impor gagal dengan
 * pesan jelas, bukan menutup aplikasi.
 */
object BoundedRead {
    /** Batas wajar: cadangan nyata berisi teks JSON beberapa MB saja. */
    const val MAX_IMPORT_BYTES = 64L * 1024 * 1024

    /** Membaca [input] sebagai UTF-8. Melempar [IOException] bila isinya melebihi [maxBytes]. */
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

    /** Menyalin [input] ke [output] dan mengembalikan jumlah byte. Melempar [IOException] bila melebihi [maxBytes]. */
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

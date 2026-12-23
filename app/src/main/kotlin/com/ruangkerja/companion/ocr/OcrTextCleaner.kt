package com.ruangkerja.companion.ocr

import com.ruangkerja.companion.util.MarkdownStructureCleaner

/**
 * [BARU, 23 Des — rencana "Rapikan OCR PDF" (bagian A, 22 Des): tidy OCR text tanpa AI]
 * Rapi-rapi hasil scan/OCR PdfTextExtractor SEBELUM ditampilkan/disimpan — MURNI algoritma teks
 * (tanpa AI/jaringan), pola sama seperti MarkdownStructureCleaner (dipakai impor URL).
 *
 * SENGAJA TIDAK memakai MarkdownStructureCleaner.clean() APA ADANYA — pipeline itu penuh heuristik
 * KHUSUS HALAMAN WEB (buang blok padat-link navigasi, potong boilerplate "baca juga"/"kebijakan
 * privasi", aturan per-domain Wikipedia/Brainly) yang tidak relevan sama sekali buat teks hasil
 * scan buku/dokumen cetak (tidak ada link markdown, tidak ada domain sumber) — malah berisiko
 * salah tembak (mis. buku yang kebetulan ada bagian "Lihat Juga" di daftar isi bisa ikut
 * terpotong). Cuma SATU bagiannya yang genuinely generik & aman dipakai ulang di sini:
 * [MarkdownStructureCleaner.fixListNumbering] (fungsi publik, bukan web-specific — merapikan
 * penomoran/sub-penomoran dari indentasi, berguna buat daftar isi/bab bernomor hasil OCR).
 *
 * Ditambah 2 pembersihan generik ala-OCR di sini sendiri: (1) buang spasi tepi tiap baris dan
 * lipat 3+ baris kosong beruntun jadi 2 (ML Kit OCR sering ninggalin spasi liar di ujung baris &
 * jarak antar-baris yang tidak konsisten antar-halaman PDF), (2) tiap halaman HASIL SCAN yang
 * mengandung baris kosong doang kelihatan (gambar/halaman kosong yang gagal OCR) tetap
 * dipertahankan apa adanya — BUKAN dibuang — karena tidak ada cukup informasi buat membedakan
 * "halaman memang kosong" dari "OCR gagal total", dan membuang diam-diam bisa menyembunyikan
 * kegagalan OCR yang sebetulnya perlu diketahui pengguna.
 *
 * TIDAK menyentuh akurasi OCR itu sendiri (ML Kit tetap apa adanya) — ini cuma TIDY hasilnya.
 */
object OcrTextCleaner {

    private val BLANK_LINE_RUN = Regex("\n{3,}")

    /** trimEnd() per baris SENGAJA (bukan trim() dua sisi, pola sama kayak
     * MarkdownStructureCleaner.collapseBlankLines) — spasi di AWAL baris adalah indentasi yang
     * dibaca fixListNumbering() di bawah buat sub-penomoran ("1.1", "2.3"); kalau ikut dibuang,
     * semua daftar bernomor hasil OCR kehilangan info tingkatnya dan jadi rata satu level. */
    fun clean(raw: String): String {
        val trimmedLines = raw.lines().joinToString("\n") { it.trimEnd() }
        val collapsed = trimmedLines.replace(BLANK_LINE_RUN, "\n\n")
        return MarkdownStructureCleaner.fixListNumbering(collapsed).trim()
    }
}

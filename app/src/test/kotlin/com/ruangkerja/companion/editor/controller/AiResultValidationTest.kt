package com.ruangkerja.companion.editor.controller

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** [BARU, 22 Des] Uji pengaman validasi hasil aksi tulis-ulang AI (lihat AiResultValidation.kt). Jalankan: `./gradlew :app:testDebugUnitTest`. */
class AiResultValidationTest {

    private val original = "Pada tahun 1998, perusahaan ini mencatat 250 transaksi dengan nilai total Rp 1.500.000."

    @Test
    fun `hasil sepanjang dan selengkap aslinya lolos`() {
        val result = "Di tahun 1998, firma tersebut membukukan 250 transaksi senilai Rp 1.500.000 secara keseluruhan."
        assertFalse(aiResultFailsValidation("rewrite", original, result))
    }

    @Test
    fun `hasil yang menyusut jauh di bawah ambang ditolak`() {
        val result = "Tahun 1998 ada transaksi."
        assertTrue(aiResultFailsValidation("rewrite", original, result))
    }

    @Test
    fun `hasil yang kehilangan angka ditolak walau panjangnya cukup`() {
        // Panjang dijaga kira-kira sama (bahkan lebih panjang) dari aslinya, tapi semua angka
        // diganti kata — mensimulasikan kasus nyata "0-Dimensional" jadi "-Dimensional" di
        // catatan AiPrompts.kt: penyusutan BUKAN satu-satunya gejala "meringkas diam-diam".
        val result = "Pada suatu tahun, perusahaan ini mencatat beberapa transaksi dengan nilai total tertentu dalam rupiah."
        assertTrue(aiResultFailsValidation("rewrite", original, result))
    }

    @Test
    fun `aksi shorten tidak pernah diperiksa biarpun menyusut drastis dan kehilangan angka`() {
        assertFalse(aiResultFailsValidation("shorten", original, "Ringkas."))
    }

    @Test
    fun `aksi expand tidak relevan diperiksa`() {
        assertFalse(aiResultFailsValidation("expand", original, "Pendek."))
    }

    @Test
    fun `aksi continue tidak diperiksa sama sekali`() {
        assertFalse(aiResultFailsValidation("continue", original, "x"))
    }

    @Test
    fun `aksi tak dikenal juga tidak diperiksa`() {
        assertFalse(aiResultFailsValidation("structureCleanup", original, "x"))
    }

    @Test
    fun `teks asli kosong tidak pernah gagal validasi`() {
        assertFalse(aiResultFailsValidation("rewrite", "", "apa saja"))
        assertFalse(aiResultFailsValidation("improve", "   ", "apa saja"))
    }

    @Test
    fun `angka dengan pemisah ribuan dan desimal tetap dikenali sebagai sama`() {
        val o = "Nilainya 1.500.000 rupiah dan tumbuh 12,5 persen."
        val r = "Nilai tersebut mencapai 1.500.000 rupiah, bertumbuh 12,5 persen dibanding tahun lalu, cukup signifikan secara keseluruhan."
        assertFalse(aiResultFailsValidation("improve", o, r))
    }

    @Test
    fun `hasil persis sama dengan aslinya selalu lolos`() {
        assertFalse(aiResultFailsValidation("tone", original, original))
    }
}

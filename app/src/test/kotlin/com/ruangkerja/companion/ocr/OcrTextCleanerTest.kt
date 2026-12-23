package com.ruangkerja.companion.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** [BARU, 23 Des — rencana "Rapikan OCR PDF" bagian A] Uji OcrTextCleaner. Jalankan: `./gradlew :app:testDebugUnitTest`. */
class OcrTextCleanerTest {

    @Test
    fun `spasi tepi tiap baris dibuang`() {
        val raw = "Baris satu   \n  Baris dua\t\nBaris tiga"
        assertEquals("Baris satu\n  Baris dua\nBaris tiga", OcrTextCleaner.clean(raw))
    }

    @Test
    fun `baris kosong berlebih dilipat jadi maksimal dua`() {
        val raw = "Paragraf satu.\n\n\n\n\nParagraf dua."
        assertEquals("Paragraf satu.\n\nParagraf dua.", OcrTextCleaner.clean(raw))
    }

    @Test
    fun `spasi dan baris kosong di awal akhir ikut terbuang`() {
        val raw = "\n\n   \nIsi beneran.\n\n   \n\n"
        assertEquals("Isi beneran.", OcrTextCleaner.clean(raw))
    }

    @Test
    fun `penomoran daftar isi hasil OCR yang berantakan ikut dirapikan`() {
        // Pola sama seperti fixListNumbering() yang dipakai ulang di sini — buktikan benar-benar terpanggil.
        val raw = "1. Bab Satu\n2. Bab Dua\n2. Bab Tiga"
        val result = OcrTextCleaner.clean(raw)
        assertTrue(result.contains("1. Bab Satu"))
        assertTrue(result.contains("2. Bab Dua"))
        assertTrue(result.contains("3. Bab Tiga")) // dirapikan dari "2." duplikat jadi "3." berurutan
    }

    @Test
    fun `teks yang sudah rapi tidak berubah`() {
        val raw = "Baris pertama.\n\nBaris kedua."
        assertEquals(raw, OcrTextCleaner.clean(raw))
    }

    @Test
    fun `teks kosong menghasilkan string kosong`() {
        assertEquals("", OcrTextCleaner.clean(""))
        assertEquals("", OcrTextCleaner.clean("   \n\n  \n"))
    }
}

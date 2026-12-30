package com.ruangkerja.companion.ocr

import org.junit.Assert.assertEquals
import org.junit.Test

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
    fun `nomor asli dokumen dipertahankan`() {
        val raw = "2. Kegunaan\n3. Pemakai\n15. Modal awal"
        assertEquals(raw, OcrTextCleaner.clean(raw))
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

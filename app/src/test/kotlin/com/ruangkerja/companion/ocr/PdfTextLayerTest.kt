package com.ruangkerja.companion.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfTextLayerTest {
    private val paragraph = "Laporan keuangan disusun setiap akhir periode akuntansi. ".repeat(3)

    @Test
    fun paragraphIsUsable() {
        assertTrue(PdfTextLayer.isUsable(paragraph))
    }

    @Test
    fun emptyOrTinyPageNeedsOcr() {
        assertFalse(PdfTextLayer.isUsable(""))
        assertFalse(PdfTextLayer.isUsable("Halaman 3\nDipindai dengan ponsel"))
    }

    @Test
    fun brokenFontNeedsOcr() {
        assertFalse(PdfTextLayer.isUsable(paragraph + "\uE001\uFFFD".repeat(20)))
    }

    @Test
    fun pageNumberLinesAreDropped() {
        assertEquals("BAB I\n9.000.000", PdfTextLayer.withoutPageNumber("1\nBAB I\n9.000.000\n 46 "))
        assertEquals("", PdfTextLayer.withoutPageNumber("27"))
    }

    @Test
    fun symbolFontBulletsBecomeReadable() {
        assertEquals("• Laporan arus kas\n  • Neraca", PdfTextLayer.withReadableBullets("\uF0B7 Laporan arus kas\n  \uF0D8 Neraca"))
    }

    @Test
    fun richerTextWins() {
        assertEquals("abcdef", PdfTextLayer.better("abc", "abcdef"))
        assertEquals("abcdef", PdfTextLayer.better("abcdef", ""))
    }
}

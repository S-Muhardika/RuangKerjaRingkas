package com.ruangkerja.companion.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PdfTableLayoutTest {
    private fun word(text: String, left: Float, y: Float) = PdfWord(text, left, left + text.length * 5f, y, 10f)

    private fun amount(text: String, right: Float, y: Float) = PdfWord(text, right - text.length * 5f, right, y, 10f)

    @Test
    fun keepsDebitAndCreditInTheirColumns() {
        val words = listOf(
            word("Akun", 50f, 100f), word("Debet", 220f, 100f), word("Kredit", 300f, 100f),
            word("Kas", 50f, 115f), amount("2.000.000", 260f, 115f),
            word("Modal", 50f, 130f), amount("3.000.000", 340f, 130f),
            word("Prive", 50f, 145f), amount("25.000", 260f, 145f)
        )
        assertEquals(
            "| Akun | Debet | Kredit |\n| --- | --- | --- |\n| Kas | 2.000.000 |  |\n" +
                "| Modal |  | 3.000.000 |\n| Prive | 25.000 |  |",
            PdfTableLayout.render(words)
        )
    }

    @Test
    fun keepsProseAroundTheTable() {
        val words = listOf(
            word("Contoh", 50f, 80f),
            word("Kas", 50f, 115f), amount("1.000", 260f, 115f), amount("2.000", 340f, 115f),
            word("Bank", 50f, 130f), amount("3.000", 260f, 130f), amount("4.000", 340f, 130f),
            word("Utang", 50f, 145f), amount("5.000", 260f, 145f), amount("6.000", 340f, 145f),
            word("Selesai", 50f, 250f)
        )
        val result = PdfTableLayout.render(words)!!.lines()
        assertEquals("Contoh", result.first())
        assertEquals("Selesai", result.last())
        assertEquals(1, result.count { it == "| --- | --- | --- |" })
    }

    @Test
    fun leavesPlainTextAlone() {
        val words = listOf(
            word("Akuntansi", 50f, 100f), word("adalah", 100f, 100f),
            word("Harga", 50f, 115f), amount("2.000.000", 130f, 115f)
        )
        assertNull(PdfTableLayout.render(words))
    }

    @Test
    fun joinsJournalDateAndKeepsNotesOutsideTheTable() {
        val words = listOf(
            word("Tanggal", 50f, 100f), word("Debet", 220f, 100f), word("Kredit", 300f, 100f),
            word("JAN", 50f, 115f), word("Kas", 80f, 115f), amount("9.000.000", 260f, 115f),
            word("1", 55f, 122f),
            word("Modal", 80f, 130f), amount("9.000.000", 340f, 130f),
            word("(catatan)", 50f, 145f),
            word("Bank", 80f, 160f), amount("1.000.000", 260f, 160f)
        )
        val result = PdfTableLayout.render(words)!!.lines()
        assertEquals("| JAN 1 Kas | 9.000.000 |  |", result[2])
        assertEquals(1, result.count { it == "(catatan)" })
        assertEquals(1, result.count { it == "|  |  |" })
    }

    @Test
    fun keepsATwoLineJournalEntryAsATable() {
        val words = listOf(
            word("Kas", 50f, 100f), amount("1.000.000", 260f, 100f),
            word("Modal", 80f, 115f), amount("1.000.000", 340f, 115f)
        )
        assertEquals(1, PdfTableLayout.render(words)!!.lines().count { it == "| --- | --- | --- |" })
    }
}

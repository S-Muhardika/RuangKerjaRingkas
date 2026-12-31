package com.ruangkerja.companion.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PdfGridLayoutTest {
    private fun word(text: String, left: Float, y: Float) = PdfWord(text, left, left + text.length * 5f, y, 10f)

    private fun across(y: Float) = PdfRule(40f, y, 340f, y + 0.5f)

    private fun down(x: Float, top: Float = 90f) = PdfRule(x, top, x + 0.5f, 150f)

    private val frame = listOf(across(90f), across(110f), across(130f), across(150f), down(40f), down(340f))

    @Test
    fun usesDrawnLinesAsColumns() {
        val rules = frame + down(180f) + down(260f)
        val words = listOf(
            word("Akun", 50f, 103f), word("Debet", 190f, 103f), word("Kredit", 270f, 103f),
            word("Kas", 50f, 123f), word("2.000", 190f, 123f),
            word("Modal", 50f, 143f), word("3.000", 270f, 143f)
        )
        assertEquals(
            "| Akun | Debet | Kredit |\n| --- | --- | --- |\n| Kas | 2.000 |  |\n| Modal |  | 3.000 |",
            PdfGridLayout.render(words, rules)
        )
    }

    @Test
    fun repeatsAGroupTitleOverItsColumns() {
        val rules = frame + down(180f) + down(260f, top = 110f)
        val words = listOf(
            word("Akun", 50f, 103f), word("Saldo", 245f, 103f),
            word("Debet", 190f, 123f), word("Kredit", 270f, 123f),
            word("Kas", 50f, 143f), word("2.000", 190f, 143f)
        )
        assertEquals(
            "| Akun | Saldo Debet | Saldo Kredit |\n| --- | --- | --- |\n| Kas | 2.000 |  |",
            PdfGridLayout.render(words, rules)
        )
    }

    @Test
    fun ignoresAPlainFrame() {
        val words = listOf(word("Catatan", 50f, 103f), word("penting", 50f, 123f))
        assertNull(PdfGridLayout.render(words, frame))
    }
}

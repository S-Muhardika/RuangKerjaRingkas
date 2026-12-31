package com.ruangkerja.companion.ocr

import org.junit.Assert.assertEquals
import org.junit.Test

class NoteTitleTest {
    @Test
    fun usesTheFileNameWithoutExtension() {
        assertEquals("Pengantar akuntansi - Mhs 26", NoteTitle.fromFileName("Pengantar_akuntansi_-_Mhs_26.PDF"))
        assertEquals("", NoteTitle.fromFileName(null))
    }

    @Test
    fun skipsPageNumbersAndTables() {
        assertEquals("BAB III Siklus Akuntansi", NoteTitle.fromText("12\n\n| Kas | 1.000 |\n## BAB III **Siklus** Akuntansi\nisi"))
    }

    @Test
    fun cutsALongLineAtAWord() {
        val title = NoteTitle.fromText("Akuntansi " .repeat(12))
        assertEquals("Akuntansi Akuntansi Akuntansi Akuntansi Akuntansi Akuntansi", title)
    }
}

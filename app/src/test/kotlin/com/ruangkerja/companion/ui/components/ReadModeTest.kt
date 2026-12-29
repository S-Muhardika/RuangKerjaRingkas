package com.ruangkerja.companion.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadModeTest {

    @Test
    fun `isi yang ada dibuka dalam mode baca`() {
        assertTrue(opensInReadMode("# Judul\n\nIsi materi."))
        assertTrue(opensInReadMode("satu baris saja"))
    }

    @Test
    fun `isi kosong atau hanya spasi dibuka dalam mode edit`() {
        assertFalse(opensInReadMode(""))
        assertFalse(opensInReadMode("   \n\n\t "))
    }
}

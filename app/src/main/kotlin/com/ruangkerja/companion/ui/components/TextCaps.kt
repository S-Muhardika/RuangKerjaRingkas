package com.ruangkerja.companion.ui.components

import androidx.compose.ui.text.input.KeyboardCapitalization

/**
 * [BARU, 14 Des — v2.2.130] Aturan huruf kapital otomatis pada kolom ketik. Dulu tidak ada kolom yang memintanya, jadi
 * papan ketik tidak mengkapitalkan apa pun dan pengguna harus menekan Shift sendiri di awal tiap kalimat.
 *
 * Dipilih per kolom di tempat pemakaian:
 * - [Sentences] (bawaan `AppInput` dan `AppInputFlat`): isi, deskripsi, pesan Diskusi, isi Materi dan Draf.
 * - [Words]: judul dan nama (nama ruang kerja, bab, tugas, Materi, Draf, lokasi, nama tampilan).
 * - [None]: email, kata sandi, URL, kata kunci konfirmasi, jam, hubungan antarnode, dan pencarian.
 *
 * Papan ketik hanya menyarankan, bukan memaksa: pengguna tetap bisa menghapus huruf kapital yang disarankan.
 */
enum class TextCaps {
    Sentences,
    Words,
    None
}

internal fun TextCaps.toKeyboard(): KeyboardCapitalization = when (this) {
    TextCaps.Sentences -> KeyboardCapitalization.Sentences
    TextCaps.Words -> KeyboardCapitalization.Words
    TextCaps.None -> KeyboardCapitalization.None
}

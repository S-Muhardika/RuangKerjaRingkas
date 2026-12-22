package com.ruangkerja.companion.util

/**
 * [BARU, 22 Des — v2.2.147] Pemadat satu teks panjang untuk bahan baku prompt AI, TANPA AI (instan, tanpa kuota).
 *
 * Masalah sebelumnya: Ringkasan mengirim seluruh materi tanpa batas (bab 55 ribu karakter ikut semuanya, server
 * menolak di atas 120 ribu dan model cadangan gratis sering gagal/terpotong), sedangkan Flashcard dan Bab dari teks
 * memotong ekor lewat take(n), jadi hanya bagian awal yang terbaca.
 *
 * Sekarang teks yang melebihi jatah dipadatkan oleh MindMapCondenser (judul, kalimat pertama tiap paragraf, butir
 * daftar, dst., tersebar merata dari awal sampai akhir). Teks yang sudah muat TIDAK diubah sama sekali.
 *
 * Fungsi murni (tanpa Android, tanpa jaringan) supaya mudah diuji.
 */
internal object TextCondenser {
    fun fit(text: String, budget: Int): String {
        if (budget <= 0) return ""
        if (text.length <= budget) return text
        val condensed = MindMapCondenser.condense(listOf("" to text), budget).firstOrNull().orEmpty()
        // Jaring pengaman: bila pemadat tidak menghasilkan apa pun, jatuh ke pemotongan lama.
        return condensed.ifBlank { text.take(budget) }.let { if (it.length > budget) it.take(budget) else it }
    }
}

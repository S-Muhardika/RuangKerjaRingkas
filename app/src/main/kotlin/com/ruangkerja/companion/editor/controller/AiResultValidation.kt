package com.ruangkerja.companion.editor.controller

/**
 * [BARU, 22 Des — guard validasi hasil aksi tulis-ulang AI; temuan audit TINGGI T1 di
 * "audit-menyeluruh-21des2026.md": "AI editor rewrite actions lack a result-validation guard —
 * no check rejects output that shrank too much or lost numbers"]. Kasus nyata yang memicu temuan
 * ini ada di catatan AiPrompts.kt (aksi "rewrite", 21 Des): artikel Wikipedia 18.500 karakter
 * menyusut jadi 4.300 karakter (~23%) dan SEMUA angkanya hilang ("0-Dimensional" jadi
 * "-Dimensional") — model kecil "meringkas" padahal instruksinya menulis ulang dengan panjang
 * yang kira-kira sama. Instruksi (AiPrompts.textAction/FAITHFUL_RULES) sudah melarang ini sejak
 * v2.2.146, tapi tidak ada apa pun di sisi klien yang MEMERIKSA apakah model benar-benar
 * menurutinya — kalau model kecil melanggar instruksi, hasilnya tetap diterapkan begitu saja.
 *
 * PURE — tanpa Block/BlockManager/Compose/jaringan sama sekali (pola sama kayak AiTextPrep.kt di
 * berkas yang sama), supaya gampang diuji & ditelusuri terpisah dari wiring Compose. Dipanggil
 * dari NotebookEditor.applyAIAction() SEBELUM writeAiResultToBlock() diterapkan — kalau gagal
 * validasi, hasil AI DITOLAK (tidak diterapkan ke blok), bukan diam-diam dipotong/diperbaiki.
 */

/**
 * Aksi yang MENURUT INSTRUKSINYA SENDIRI (lihat FAITHFUL_RULES & instruksi tiap aksi di
 * AiPrompts.textAction) wajib mempertahankan panjang & seluruh isi teks asli. "shorten" SENGAJA
 * meringkas, "expand" SENGAJA menambah, "continue" MENAMBAH (bukan mengganti) teks asli, dan
 * "structureCleanup" tidak lewat jalur applyAIAction ini sama sekali (dipakai importFromUrl) —
 * keempatnya tidak relevan diperiksa di sini.
 */
private val LENGTH_FAITHFUL_ACTIONS = setOf("rewrite", "improve", "tone")

/**
 * Rasio penyusutan minimum yang masih lolos (hasil dianggap wajar kalau result.length masih >=
 * originalText.length * rasio ini). 0.65 sengaja longgar dari kasus nyata di atas (~23%) —
 * variasi panjang wajar akibat parafrase (menambah/mengurangi kata sambung, dst) biasanya jauh
 * di atas rasio ini; angka di bawahnya indikasi kuat MERINGKAS, bukan menulis ulang.
 */
private const val MIN_LENGTH_RATIO = 0.65

/** Angka (satu atau lebih digit, boleh disambung titik/koma sebagai pemisah ribuan/desimal/versi) di teks. */
private val NUMBER = Regex("\\d+(?:[.,]\\d+)*")
private fun numbersIn(text: String): Set<String> = NUMBER.findAll(text).map { it.value }.toSet()

/**
 * True kalau [result] GAGAL validasi kesetiaan untuk [action] terhadap [originalText] (teks yang
 * DIKIRIM ke AI — setelah stripLinksForAi, SEBELUM diproses AI): menyusut lebih dari
 * [MIN_LENGTH_RATIO], ATAU kehilangan satu atau lebih angka yang ada di [originalText]. Aksi di
 * luar [LENGTH_FAITHFUL_ACTIONS], atau [originalText] kosong, selalu lolos (false) — tidak ada
 * yang diperiksa sama sekali.
 */
internal fun aiResultFailsValidation(action: String, originalText: String, result: String): Boolean {
    if (action !in LENGTH_FAITHFUL_ACTIONS || originalText.isBlank()) return false
    if (result.length < originalText.length * MIN_LENGTH_RATIO) return true
    return !numbersIn(originalText).all { it in result }
}

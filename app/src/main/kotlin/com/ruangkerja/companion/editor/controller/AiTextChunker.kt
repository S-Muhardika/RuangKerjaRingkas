package com.ruangkerja.companion.editor.controller

/**
 * [BARU, 21 Des — v2.2.144] Pemecah teks untuk aksi AI di editor.
 *
 * Satu permintaan AI hanya menerima [AiPrompts.TEXT_ACTION_MAX_CHARS] karakter. Teks yang lebih panjang dipecah
 * menjadi beberapa bagian, tiap bagian diproses satu per satu, lalu hasilnya disambung lagi dengan pemisah
 * aslinya. Pemecahan dilakukan di batas yang wajar supaya kalimat tidak terpotong: paragraf dulu, lalu baris,
 * lalu akhir kalimat, lalu spasi, dan baru terakhir potong paksa.
 *
 * Fungsi ini murni (tanpa Compose, tanpa jaringan) supaya mudah diuji.
 */

/** Satu bagian teks: [text] tanpa spasi/baris kosong di ujung, dan [trailing] berisi pemisah yang dipangkas dari ujungnya. */
internal class AiPiece(val text: String, val trailing: String)

/**
 * Pecah [source] menjadi bagian-bagian berisi paling banyak [maxChars] karakter (tidak termasuk [AiPiece.trailing]).
 * Teks yang tidak melebihi [maxChars] menghasilkan tepat satu bagian. Bagian kosong tidak dibuat.
 */
internal fun splitForAi(source: String, maxChars: Int): List<AiPiece> {
    require(maxChars >= 2) { "maxChars terlalu kecil" }
    val pieces = ArrayList<AiPiece>()
    var start = 0
    while (start < source.length) {
        val hardEnd = start + maxChars
        val cut = if (hardEnd >= source.length) source.length else findAiCut(source, start, hardEnd)
        val raw = source.substring(start, cut)
        val body = raw.trimEnd()
        if (body.isNotEmpty()) {
            pieces.add(AiPiece(body, raw.substring(body.length)))
        } else if (pieces.isNotEmpty()) {
            // Potongan hanya berisi spasi/baris kosong: tempelkan ke pemisah bagian sebelumnya.
            val last = pieces.removeAt(pieces.lastIndex)
            pieces.add(AiPiece(last.text, last.trailing + raw))
        }
        start = cut
    }
    return pieces
}

/** Cari posisi potong di dalam (start, hardEnd]; posisi potong ada SETELAH pemisahnya. */
private fun findAiCut(s: String, start: Int, hardEnd: Int): Int {
    // Jangan memotong terlalu dekat awal bagian (bagian jadi terlalu kecil): minimal separuh batas.
    val minCut = start + (hardEnd - start) / 2

    val paragraph = s.lastIndexOf("\n\n", hardEnd - 2)
    if (paragraph >= minCut) return skipNewlines(s, paragraph + 2)

    val line = s.lastIndexOf('\n', hardEnd - 1)
    if (line >= minCut) return skipNewlines(s, line + 1)

    val sentence = maxOf(
        s.lastIndexOf(". ", hardEnd - 2),
        s.lastIndexOf("! ", hardEnd - 2),
        s.lastIndexOf("? ", hardEnd - 2)
    )
    if (sentence >= minCut) return sentence + 2

    val space = s.lastIndexOf(' ', hardEnd - 1)
    if (space >= minCut) return space + 1

    // Potong paksa; hindari memisah pasangan surrogate (emoji dan sejenisnya).
    return if (Character.isHighSurrogate(s[hardEnd - 1])) hardEnd - 1 else hardEnd
}

/** Lewati baris kosong berturut-turut setelah titik potong supaya bagian berikutnya tidak diawali baris kosong. */
private fun skipNewlines(s: String, from: Int): Int {
    var i = from
    while (i < s.length && s[i] == '\n') i++
    return i
}

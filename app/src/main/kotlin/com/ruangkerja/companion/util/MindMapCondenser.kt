package com.ruangkerja.companion.util

/**
 * [BARU, 21 Des — v2.2.145] Pemadat materi untuk bahan baku Mind Map, TANPA AI (instan, tanpa kuota).
 *
 * Masalah sebelumnya: materi yang lebih panjang dari jatah dipotong di ekornya, jadi AI hanya membaca bagian awal
 * (dokumen 29 ribu karakter: sepertiga pertama saja) dan bagian akhir tidak pernah muncul di peta.
 *
 * Sekarang SEMUA materi bab diperlakukan sebagai satu kolam dan diisi per tingkat kepentingan, dari yang paling
 * penting ke yang paling rinci, sampai jatah karakter habis:
 *  0. judul dan sub-judul (baris "#", huruf kapital semua, atau bernomor pendek tanpa titik)
 *  1. kalimat pertama tiap paragraf
 *  2. butir daftar, baris judul tabel
 *  3. baris isi tabel dan kalimat kedua paragraf
 *  4. kalimat ketiga paragraf
 *  5. sisanya
 * Bila satu tingkat tidak muat seluruhnya, yang diambil tersebar merata di SEMUA materi dan seluruh panjang dokumen
 * (bukan hanya bagian awal). Hasil disusun kembali sesuai urutan asli. Materi yang sudah muat dalam jatah tidak diubah.
 *
 * Fungsi murni (tanpa Android, tanpa jaringan) supaya mudah diuji.
 */
internal object MindMapCondenser {
    private const val MAX_LEVEL = 5
    private const val MAX_PIECE_CHARS = 500

    private val SENTENCE_BREAK = Regex("(?<=[.!?])\\s+(?=[\\p{Lu}\\d\"(\\[])")
    private val NUMBERED_SHORT = Regex("^\\d+(\\.\\d+)*[.)]\\s+\\S.*")
    private val BULLET = Regex("^([-*•–]|\\d+[.)])\\s+\\S.*")
    private val TABLE_SEPARATOR = Regex("^\\|[\\s:|-]+\\|?$")
    private val NOISE_LINE = Regex("^(<br\\s*/?>|[-*_=]{3,})$", RegexOption.IGNORE_CASE)

    private class Piece(val material: Int, val paragraph: Int, val text: String, val level: Int)

    /**
     * @param materials pasangan (judul, isi) materi bab, urutan dipertahankan.
     * @param budget jatah total karakter untuk SELURUH isi materi (judul materi tidak dihitung di sini).
     * @return isi tiap materi setelah dipadatkan, urutan dan jumlahnya sama dengan [materials].
     */
    fun condense(materials: List<Pair<String, String>>, budget: Int): List<String> {
        val contents = materials.map { it.second.trim() }
        if (contents.sumOf { it.length } <= budget) return contents

        val pieces = ArrayList<Piece>()
        var paragraph = 0
        contents.forEachIndexed { index, content -> paragraph = parse(index, content, pieces, paragraph) }

        val keep = BooleanArray(pieces.size)
        var used = 0
        for (level in 0..MAX_LEVEL) {
            val ofLevel = pieces.indices.filter { pieces[it].level == level }
            if (ofLevel.isEmpty()) continue
            val remaining = budget - used
            if (remaining <= 0) break
            val cost = ofLevel.sumOf { pieces[it].text.length + 1 }
            if (cost <= remaining) {
                ofLevel.forEach { keep[it] = true }
                used += cost
                continue
            }
            // Tingkat ini tidak muat seluruhnya: ambil sebagian dengan jarak merata di sepanjang kolam.
            val ratio = remaining.toDouble() / cost
            var carry = cost.toDouble() / ofLevel.size * 0.5
            for (i in ofLevel) {
                val c = pieces[i].text.length + 1
                carry += ratio * c
                if (carry >= c && used + c <= budget) {
                    keep[i] = true
                    used += c
                    carry -= c
                }
            }
            break
        }

        val builders = List(materials.size) { StringBuilder() }
        var previousMaterial = -1
        var previousParagraph = -1
        for (i in pieces.indices) {
            if (!keep[i]) continue
            val p = pieces[i]
            val sb = builders[p.material]
            if (sb.isNotEmpty()) sb.append(if (p.material == previousMaterial && p.paragraph == previousParagraph) " " else "\n")
            sb.append(p.text)
            previousMaterial = p.material
            previousParagraph = p.paragraph
        }
        return builders.map { it.toString() }
    }

    /** Pecah satu materi menjadi potongan bertingkat; mengembalikan nomor paragraf berikutnya yang masih bebas. */
    private fun parse(material: Int, content: String, out: MutableList<Piece>, startParagraph: Int): Int {
        var paragraph = startParagraph
        var currentParagraph = -1
        var sentenceIndex = 0
        var inTable = false
        for (rawLine in content.lineSequence()) {
            val line = rawLine.trim()
            // Baris kosong dan baris pemisah tanpa isi (<br>, ---, ***) hanya memutus paragraf.
            if (line.isEmpty() || NOISE_LINE.matches(line)) {
                currentParagraph = -1
                inTable = false
                continue
            }
            when {
                line.startsWith("|") -> {
                    // Baris judul tabel dan pemisahnya (tingkat 2) lebih penting dari baris isinya (tingkat 3).
                    val level = if (!inTable || TABLE_SEPARATOR.matches(line)) 2 else 3
                    out.add(Piece(material, paragraph++, cap(line), level))
                    inTable = true
                    currentParagraph = -1
                }
                isHeading(line) -> {
                    out.add(Piece(material, paragraph++, cap(line), 0))
                    currentParagraph = -1
                    inTable = false
                }
                BULLET.matches(line) -> {
                    out.add(Piece(material, paragraph++, cap(line), 2))
                    currentParagraph = -1
                    inTable = false
                }
                else -> {
                    if (currentParagraph < 0) {
                        currentParagraph = paragraph++
                        sentenceIndex = 0
                    }
                    inTable = false
                    for (sentence in line.split(SENTENCE_BREAK)) {
                        val s = sentence.trim()
                        if (s.isEmpty()) continue
                        val level = when (sentenceIndex) {
                            0 -> 1
                            1 -> 3
                            2 -> 4
                            else -> 5
                        }
                        out.add(Piece(material, currentParagraph, cap(s), level))
                        sentenceIndex++
                    }
                }
            }
        }
        return paragraph
    }

    private fun isHeading(line: String): Boolean {
        if (line.startsWith("#")) return true
        if (line.length > 80) return false
        val letters = line.count { it.isLetter() }
        if (letters >= 3 && line.none { it.isLowerCase() }) return true
        return line.length <= 60 && !line.endsWith(".") && !line.endsWith(",") && NUMBERED_SHORT.matches(line)
    }

    private fun cap(s: String): String = if (s.length > MAX_PIECE_CHARS) s.take(MAX_PIECE_CHARS - 1).trimEnd() + "…" else s
}

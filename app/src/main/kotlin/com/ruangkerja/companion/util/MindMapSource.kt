package com.ruangkerja.companion.util

/**
 * Bahan baku mind map untuk AI. [BARU] Dulu AI hanya melihat RINGKASAN bab, sehingga peta tidak mungkin lebih rinci daripada
 * ringkasannya — padahal spek meminta mind map dibangun dari MATERI, bukan dari ringkasan materi. Sekarang AI menerima ringkasan
 * (sebagai kerangka) DAN materi sumber (sebagai rincian), dengan batas total supaya permintaan tidak membengkak di tier gratis
 * (±4 ribu token).
 */
internal object MindMapSource {
    /**
     * @param materials pasangan (judul, isi) materi bab, urutan dipertahankan.
     * [UBAH, 21 Des — v2.2.145] Semua materi dipadatkan SEBAGAI SATU KOLAM oleh [MindMapCondenser] (tanpa AI): judul dan
     * kalimat pertama tiap paragraf dari SELURUH materi didahulukan, rincian menyusul sampai jatah habis. Sebelumnya tiap materi
     * dipotong di ekornya, sehingga materi panjang hanya terbaca bagian awalnya. Jatah total [totalCap] dipakai bersama:
     * ringkasan paling banyak [summaryCap], sisanya untuk materi (minimal [minMaterialsCap]). Materi yang sudah muat tidak diubah.
     */
    fun build(summary: String, materials: List<Pair<String, String>>, summaryCap: Int = 4000, totalCap: Int = 13000, minMaterialsCap: Int = 9000): String {
        val sum = summary.trim().take(summaryCap)
        val mats = materials.filter { it.second.isNotBlank() }
        val sb = StringBuilder()
        if (sum.isNotBlank()) sb.append("RINGKASAN BAB (kerangka):\n").append(sum)
        if (mats.isNotEmpty()) {
            val titleOverhead = mats.sumOf { it.first.trim().length + 6 }
            val materialsCap = (maxOf(minMaterialsCap, totalCap - sum.length) - titleOverhead).coerceAtLeast(1000)
            val bodies = MindMapCondenser.condense(mats, materialsCap)
            if (sb.isNotEmpty()) sb.append("\n\n")
            sb.append("MATERI SUMBER (rincian):")
            mats.forEachIndexed { i, (title, _) ->
                sb.append("\n\n")
                if (title.isNotBlank()) sb.append("[").append(title.trim()).append("]\n")
                sb.append(bodies[i])
            }
        }
        return sb.toString()
    }
}

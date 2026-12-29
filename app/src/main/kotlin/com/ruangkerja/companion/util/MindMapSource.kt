package com.ruangkerja.companion.util

internal object MindMapSource {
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

package com.ruangkerja.companion.editor.controller

/**
 * [BARU, 21 Des — v2.2.146] Menyiapkan teks sebelum dikirim ke AI di editor.
 *
 * Editor belum punya fitur tautan, jadi teks hasil impor web (mis. Wikipedia) berisi sintaks markdown mentah
 * `[label](https://...)` yang membuat teks 2x lebih panjang dan penuh alamat yang tidak berguna bagi AI. Contoh nyata:
 * artikel dengan 8.900 karakter bacaan menjadi 18.500 karakter mentah, sehingga terpecah menjadi 2 bagian dan model
 * kecil kehilangan fokus. Fungsi ini membuang alamat tautan dan gambar tetapi mempertahankan teks labelnya.
 *
 * Hanya dipakai untuk bahan yang DIKIRIM ke AI; teks sumber di editor tidak diubah sampai hasil AI diterapkan.
 */
private const val URL_PART = "\\((?:[^()]|\\([^)]*\\))*\\)"
private val IMAGE_MARKDOWN = Regex("!\\[[^\\]]*]$URL_PART")
private val CITATION_MARKDOWN = Regex("\\[\\[(\\d+)]]$URL_PART")
private val LINK_MARKDOWN = Regex("\\[([^\\]]*)]$URL_PART")
private val BLANK_RUN = Regex("\\n[ \\t]*(\\n[ \\t]*){2,}")

internal fun stripLinksForAi(text: String): String {
    if (!text.contains("](")) return text
    return text
        .replace(IMAGE_MARKDOWN, "")
        .replace(CITATION_MARKDOWN, "[$1]")
        .replace(LINK_MARKDOWN, "$1")
        .replace(BLANK_RUN, "\n\n")
        .trim()
}

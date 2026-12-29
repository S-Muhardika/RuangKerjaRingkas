package com.ruangkerja.companion.util

// [BARU, v2.2.165] Foto catatan disimpan sebagai berkas di filesDir/materi_images, dan isi catatan hanya menyimpan
// alamatnya: ![keterangan](/…/materi_images/nama.jpg). Fungsi murni di sini mengenali alamat itu, supaya cadangan bisa
// membawa berkasnya dan pemulihan bisa mengarahkan alamatnya ke folder di perangkat tujuan.
object NoteImages {
    const val DIR = "materi_images"

    private val REF = Regex("(!\\[[^\\]\\n]*]\\()(/[^)\\n]*/$DIR/)([A-Za-z0-9._-]+)(\\))")

    /** Nama berkas yang aman dipakai sebagai nama di dalam folder foto (tanpa folder, tanpa "." di awal). */
    fun isSafeName(name: String): Boolean =
        name.isNotEmpty() && !name.startsWith(".") && name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '.' || it == '_' || it == '-' }

    /** Nama semua berkas foto yang dirujuk oleh teks-teks ini. */
    fun referencedNames(texts: Iterable<String>): Set<String> =
        texts.flatMapTo(LinkedHashSet()) { text ->
            REF.findAll(text).map { it.groupValues[3] }.filter(::isSafeName).toList()
        }

    /** Mengganti folder pada setiap alamat foto dengan [imagesDir] (folder foto di perangkat ini). Nama berkas tetap. */
    fun relocate(content: String, imagesDir: String): String = REF.replace(content) { m ->
        val (head, _, name, tail) = m.destructured
        if (isSafeName(name)) "$head${imagesDir.trimEnd('/')}/$name$tail" else m.value
    }

    /** Nama berkas bila [line] seluruhnya berupa satu foto catatan, selain itu null. */
    fun nameIfImageLine(line: String): String? =
        REF.matchEntire(line.trim())?.groupValues?.get(3)?.takeIf(::isSafeName)

    /** Teks dengan alamat foto yang terselip di tengah kalimat diganti "[foto]". */
    fun hidePaths(text: String): String = REF.replace(text, "[foto]")
}

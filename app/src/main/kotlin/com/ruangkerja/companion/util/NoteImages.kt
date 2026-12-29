package com.ruangkerja.companion.util

object NoteImages {
    const val DIR = "materi_images"

    private val REF = Regex("(!\\[[^\\]\\n]*]\\()(/[^)\\n]*/$DIR/)([A-Za-z0-9._-]+)(\\))")

    fun isSafeName(name: String): Boolean =
        name.isNotEmpty() && !name.startsWith(".") && name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '.' || it == '_' || it == '-' }

    fun referencedNames(texts: Iterable<String>): Set<String> =
        texts.flatMapTo(LinkedHashSet()) { text ->
            REF.findAll(text).map { it.groupValues[3] }.filter(::isSafeName).toList()
        }

    fun relocate(content: String, imagesDir: String): String = REF.replace(content) { m ->
        val (head, _, name, tail) = m.destructured
        if (isSafeName(name)) "$head${imagesDir.trimEnd('/')}/$name$tail" else m.value
    }

    fun nameIfImageLine(line: String): String? =
        REF.matchEntire(line.trim())?.groupValues?.get(3)?.takeIf(::isSafeName)

    fun hidePaths(text: String): String = REF.replace(text, "[foto]")
}

package com.ruangkerja.companion.editor.controller

internal class AiPiece(val text: String, val trailing: String)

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
            val last = pieces.removeAt(pieces.lastIndex)
            pieces.add(AiPiece(last.text, last.trailing + raw))
        }
        start = cut
    }
    return pieces
}

private fun findAiCut(s: String, start: Int, hardEnd: Int): Int {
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

    return if (Character.isHighSurrogate(s[hardEnd - 1])) hardEnd - 1 else hardEnd
}

private fun skipNewlines(s: String, from: Int): Int {
    var i = from
    while (i < s.length && s[i] == '\n') i++
    return i
}

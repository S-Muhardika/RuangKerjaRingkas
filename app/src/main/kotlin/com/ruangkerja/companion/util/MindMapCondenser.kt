package com.ruangkerja.companion.util

internal object MindMapCondenser {
    private const val MAX_LEVEL = 5
    private const val MAX_PIECE_CHARS = 500

    private val SENTENCE_BREAK = Regex("(?<=[.!?])\\s+(?=[\\p{Lu}\\d\"(\\[])")
    private val NUMBERED_SHORT = Regex("^\\d+(\\.\\d+)*[.)]\\s+\\S.*")
    private val BULLET = Regex("^([-*•–]|\\d+[.)])\\s+\\S.*")
    private val TABLE_SEPARATOR = Regex("^\\|[\\s:|-]+\\|?$")
    private val NOISE_LINE = Regex("^(<br\\s*/?>|[-*_=]{3,})$", RegexOption.IGNORE_CASE)

    private class Piece(val material: Int, val paragraph: Int, val text: String, val level: Int)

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

    private fun parse(material: Int, content: String, out: MutableList<Piece>, startParagraph: Int): Int {
        var paragraph = startParagraph
        var currentParagraph = -1
        var sentenceIndex = 0
        var inTable = false
        for (rawLine in content.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty() || NOISE_LINE.matches(line)) {
                currentParagraph = -1
                inTable = false
                continue
            }
            when {
                line.startsWith("|") -> {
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

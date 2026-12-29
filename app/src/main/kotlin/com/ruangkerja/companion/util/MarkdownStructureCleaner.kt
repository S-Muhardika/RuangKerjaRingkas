package com.ruangkerja.companion.util

object MarkdownStructureCleaner {

    private val NUMBERED_ITEM = Regex("^(\\s*)(\\d+)[.)]\\s+(.*)$")
    private val MD_LINK = Regex("\\[([^\\]]*)\\]\\([^)]*\\)")
    private val WORD = Regex("[a-zA-ZÀ-ÿ]{2,}")

    private val MD_IMAGE = Regex("!\\[[^\\]]*\\]\\([^)]*\\)")
    private val BLANK_PARAGRAPH_BREAK = Regex("\n\\s*\n")
    private val BLANK_LINE_RUN = Regex("\n{3,}")
    private val MD_EMPTY_LINK = Regex("\\[\\s*\\]\\([^)]*\\)")

    fun clean(raw: String, sourceUrl: String? = null): String {
        val withoutNoise = MD_EMPTY_LINK.replace(MD_IMAGE.replace(raw, ""), "")
        val domainAdjusted = applyDomainRules(withoutNoise, sourceUrl)
        val trailingCut = cutTrailingBoilerplate(domainAdjusted)
        val deboilerplated = stripLinkHeavyBlocks(trailingCut)
        val renumbered = fixListNumbering(deboilerplated)
        return collapseBlankLines(renumbered).trim()
    }

    private val TRAILING_BOILERPLATE_MARKERS = listOf(
        "baca juga", "artikel terkait", "artikel terbaru", "artikel lainnya", "produk terkait",
        "alamat kantor pusat", "kebijakan privasi", "syarat dan ketentuan", "penggunaan cookie",
        "ikuti kami", "bagikan artikel ini", "tertarik dengan artikel",
        "produk dan layanan", "fitur lainnya", "hubungi kami", "ekosistem kami"
    )

    private val LEADING_MARKDOWN_DECORATION = Regex("^[#*\\-•\\s]+")

    private fun normalizeMarkerLine(rawLine: String): String =
        rawLine.trim()
            .replace(LEADING_MARKDOWN_DECORATION, "")
            .trim('*', '_')
            .trim()
            .lowercase()

    private fun cutTrailingBoilerplate(text: String): String {
        val lines = text.lines()
        val idx = lines.indexOfFirst { rawLine ->
            val line = normalizeMarkerLine(rawLine)
            TRAILING_BOILERPLATE_MARKERS.any { marker ->
                if (!line.startsWith(marker)) return@any false
                val rest = line.removePrefix(marker)
                rest.isEmpty() || rest.startsWith(":") || rest.startsWith("?") || line.length <= 60
            }
        }
        return if (idx < 0) text else lines.subList(0, idx).joinToString("\n")
    }

    private fun applyDomainRules(text: String, sourceUrl: String?): String {
        val host = sourceUrl?.let { runCatching { java.net.URI(it).host }.getOrNull() }?.lowercase() ?: return text
        return when {
            WIKIMEDIA_HOSTS.any { host.endsWith(it) } -> cutWikipediaReferences(text)
            host.endsWith("brainly.co.id") -> cleanBrainly(text)
            else -> text
        }
    }

    private val WIKIMEDIA_HOSTS = listOf(
        "wikipedia.org", "wiktionary.org", "wikibooks.org",
        "wikisource.org", "wikiquote.org", "wikiversity.org", "wikinews.org"
    )

    private val WIKI_CITE_MARKER = Regex("\\[↑]\\([^)]*cite_(?:ref|note)-")

    private fun cutWikipediaReferences(text: String): String {
        val match = WIKI_CITE_MARKER.find(text) ?: return text
        val lineStart = text.lastIndexOf('\n', match.range.first).let { if (it == -1) 0 else it + 1 }
        return text.substring(0, lineStart)
    }

    private fun cleanBrainly(text: String): String {
        val lines = text.lines()
        val cutIdx = lines.indexOfFirst {
            it.trim().trimStart('#').trim().startsWith("Pertanyaan baru di", ignoreCase = true)
        }
        val trimmed = if (cutIdx >= 0) lines.subList(0, cutIdx) else lines
        return trimmed
            .filterNot { it.trim().equals("Iklan", ignoreCase = true) }
            .filterNot { it.trim().equals("Sebelumnya", ignoreCase = true) || it.trim().equals("Berikutnya", ignoreCase = true) }
            .joinToString("\n")
    }

    private fun stripLinkHeavyBlocks(text: String): String {
        val blocks = text.split(BLANK_PARAGRAPH_BREAK)
        return blocks.filterNot { isLinkHeavy(it) }.joinToString("\n\n")
    }

    private fun isLinkHeavy(block: String, minLinks: Int = 4, minWordRatio: Double = 0.25): Boolean {
        val links = MD_LINK.findAll(block).toList()
        if (links.size < minLinks) return false
        val nonLinkText = MD_LINK.replace(block, "")
        val words = WORD.findAll(nonLinkText).count()
        return words.toDouble() / links.size < minWordRatio
    }

    fun fixListNumbering(text: String): String {
        val lines = text.split("\n")
        val out = StringBuilder()
        val stack = mutableListOf<IntArray>()
        var blankRun = 0
        for (line in lines) {
            val m = NUMBERED_ITEM.matchEntire(line)
            if (m != null) {
                val indent = m.groupValues[1].length
                val content = m.groupValues[3]
                while (stack.isNotEmpty() && indent < stack.last()[0]) stack.removeAt(stack.lastIndex)
                if (stack.isNotEmpty() && stack.last()[0] == indent) {
                    stack.last()[1] += 1
                } else {
                    stack.add(intArrayOf(indent, 1))
                }
                val label = stack.joinToString(".") { it[1].toString() }
                out.append(label).append(". ").append(content).append('\n')
                blankRun = 0
            } else if (line.isBlank()) {
                blankRun++
                out.append(line).append('\n')
                if (blankRun >= 2) stack.clear()
            } else {
                stack.clear()
                out.append(line).append('\n')
            }
        }
        return out.toString()
    }

    private fun collapseBlankLines(text: String): String =
        text.lines().joinToString("\n") { it.trimEnd() }.replace(BLANK_LINE_RUN, "\n\n")
}

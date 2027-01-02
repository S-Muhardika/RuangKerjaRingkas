package com.ruangkerja.companion.rag

import com.ruangkerja.companion.data.db.MaterialChunk
import kotlin.math.ln

private const val BM25_K1 = 1.2
private const val BM25_B = 0.75
private const val RANK_OFFSET = 60.0

private val WORD = Regex("[\\p{L}\\p{N}]+")

private val STOPWORDS = setOf(
    "yang", "dan", "atau", "dari", "untuk", "pada", "dengan", "ini", "itu", "adalah", "ialah", "apa", "apakah",
    "bagaimana", "kenapa", "mengapa", "siapa", "kapan", "mana", "dimana", "saja", "juga", "akan", "bisa", "dapat",
    "dalam", "oleh", "para", "agar", "jika", "kalau", "maka", "tentang", "jelaskan", "sebutkan", "tolong",
    "coba", "dong", "sih", "aku", "saya", "kamu", "lebih", "lagi", "tadi", "tersebut", "the", "and", "what"
)

private val FOLLOW_UP_WORDS = setOf(
    "itu", "tersebut", "tadi", "dia", "mereka", "lagi", "lanjut", "lanjutkan", "lalu", "terus", "detail",
    "contohnya", "maksudnya", "bedanya", "fungsinya", "jenisnya", "caranya", "rumusnya", "kenapa"
)

private fun words(text: String): List<String> = WORD.findAll(text.lowercase()).map { it.value }.toList()

private fun stripParticle(word: String): String {
    for (suffix in listOf("nya", "lah", "kah")) {
        if (word.length >= suffix.length + 3 && word.endsWith(suffix)) return word.dropLast(suffix.length)
    }
    return word
}

internal fun searchTerms(text: String): List<String> =
    words(text)
        .filter { it !in STOPWORDS }
        .map(::stripParticle)
        .filter { (it.length >= 3 || it.any(Char::isDigit)) && it !in STOPWORDS }

internal fun retrievalQuery(current: String, previous: String?): String {
    if (previous.isNullOrBlank()) return current
    val followUp = searchTerms(current).size <= 1 || words(current).any { it in FOLLOW_UP_WORDS }
    return if (followUp) "$previous\n$current" else current
}

internal fun keywordRank(query: String, chunks: List<MaterialChunk>): List<MaterialChunk> {
    val terms = searchTerms(query).toSet()
    if (terms.isEmpty() || chunks.isEmpty()) return emptyList()
    val docs = chunks.map { searchTerms(it.text) }
    val averageLength = docs.sumOf { it.size }.toDouble() / docs.size
    if (averageLength == 0.0) return emptyList()
    val counts = docs.map { doc -> doc.filter { it in terms }.groupingBy { it }.eachCount() }
    val weights = terms.associateWith { term ->
        val found = counts.count { term in it }
        ln(1.0 + (chunks.size - found + 0.5) / (found + 0.5))
    }
    return chunks.indices
        .map { i ->
            val length = BM25_K1 * (1 - BM25_B + BM25_B * docs[i].size / averageLength)
            i to counts[i].entries.sumOf { (term, n) -> weights.getValue(term) * n * (BM25_K1 + 1) / (n + length) }
        }
        .filter { it.second > 0.0 }
        .sortedByDescending { it.second }
        .map { chunks[it.first] }
}

internal fun retrieveChunks(query: String, queryEmbedding: List<Float>?, chunks: List<MaterialChunk>, k: Int): List<MaterialChunk> {
    val semantic = if (queryEmbedding.isNullOrEmpty()) emptyList() else topKSimilar(queryEmbedding, chunks, chunks.size)
    val scores = LinkedHashMap<MaterialChunk, Double>()
    for (ranking in listOf(semantic, keywordRank(query, chunks))) {
        ranking.forEachIndexed { rank, chunk -> scores[chunk] = (scores[chunk] ?: 0.0) + 1.0 / (RANK_OFFSET + rank) }
    }
    return scores.entries.sortedByDescending { it.value }.take(k).map { it.key }
}

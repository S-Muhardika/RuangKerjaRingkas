package com.ruangkerja.companion.util

import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.data.db.Workspace

private val NON_ALNUM = Regex("[^a-z0-9]+")
private val keywordRegexCache = java.util.concurrent.ConcurrentHashMap<String, Regex>()

private val STOPWORDS = setOf(
    "dan", "yang", "di", "ke", "dari", "untuk", "atau", "dengan", "pada", "dalam",
    "ini", "itu", "juga", "saja", "adalah", "akan", "oleh", "para", "sang", "si", "ada"
)

private fun keywordsOf(name: String): List<String> {
    val words = name.lowercase().split(NON_ALNUM).filter { it.isNotBlank() }
    val significant = words.filter { it.length >= 4 && it !in STOPWORDS }
    return significant.ifEmpty { words.filter { it.length >= 2 && it !in STOPWORDS } }.distinct()
}

enum class MatchConfidence { MEDIUM, HIGH }

data class DraftMatch(val workspace: Workspace, val confidence: MatchConfidence)

const val DRAFT_DORMANT_MS = 7L * 24 * 60 * 60 * 1000L

fun findMatchingWorkspace(draft: Draft, workspaces: List<Workspace>): DraftMatch? {
    val haystack = "${draft.title} ${draft.content}".lowercase()
    return workspaces
        .asSequence()
        .filter { it.id !in draft.dismissedMatchWorkspaceIds }
        .map { ws -> ws to keywordsOf(ws.name).count { kw -> keywordRegexCache.getOrPut(kw) { Regex("\\b${Regex.escape(kw)}\\b") }.containsMatchIn(haystack) } }
        .filter { (_, hits) -> hits > 0 }
        .maxByOrNull { (_, hits) -> hits }
        ?.let { (ws, hits) -> DraftMatch(ws, if (hits >= 2) MatchConfidence.HIGH else MatchConfidence.MEDIUM) }
}

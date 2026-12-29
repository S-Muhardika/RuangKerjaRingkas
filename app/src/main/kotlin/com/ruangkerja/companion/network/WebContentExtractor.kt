package com.ruangkerja.companion.network

data class ExtractedPage(val title: String, val content: String)

interface WebContentExtractor {
    suspend fun extract(url: String): ExtractedPage
}

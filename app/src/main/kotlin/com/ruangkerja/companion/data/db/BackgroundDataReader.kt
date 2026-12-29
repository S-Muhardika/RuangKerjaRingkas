package com.ruangkerja.companion.data.db

import com.ruangkerja.companion.util.AppJson
import java.io.File

interface BackgroundDataReader {
    fun tasks(): List<Task>
    fun draftSuggestions(): List<DraftSuggestion>
    fun drafts(): List<Draft>
}

class FileBackgroundDataReader(private val dir: File) : BackgroundDataReader {

    override fun tasks(): List<Task> = readList("tasks.json") { AppJson.decodeFromString<List<Task>>(it) }

    override fun draftSuggestions(): List<DraftSuggestion> =
        readList("suggestions.json") { AppJson.decodeFromString<List<DraftSuggestion>>(it) }

    override fun drafts(): List<Draft> = readList("drafts.json") { AppJson.decodeFromString<List<Draft>>(it) }

    private fun <T> readList(fileName: String, decode: (String) -> List<T>): List<T> {
        val file = File(dir, fileName)
        if (!file.exists()) return emptyList()
        return decode(file.readText())
    }
}

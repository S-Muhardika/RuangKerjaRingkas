package com.ruangkerja.companion.data.db

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Workspace(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val favorited: Boolean = false
)

@Serializable
data class Chapter(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val name: String,
    val description: String = "",
    val summary: String? = null,
    val notes: String = "",
    val orderIndex: Int = 0,
    val mindMapJson: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val favorited: Boolean = false
)

@Serializable
data class Material(
    val id: String = UUID.randomUUID().toString(),
    val chapterId: String,
    val title: String = "",
    val content: String,
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val favorited: Boolean = false
)

@Serializable
data class MaterialChunk(
    val id: String = UUID.randomUUID().toString(),
    val materialId: String,
    val chapterId: String,
    val chunkIndex: Int,
    val text: String,
    val embedding: List<Float>,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class Draft(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val dismissedMatchWorkspaceId: String? = null,
    val dismissedMatchWorkspaceIds: Set<String> = emptySet(),
    val snoozedMatchUntil: Long = 0L,
    val favorited: Boolean = false
)

@Serializable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val deadline: String = "",
    val deadlineTime: String = "",
    val priority: Int = 1,
    val status: Int = 0,
    val workspaceId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val calendarEventId: Long? = null,
    val googleCalendarEventId: String? = null,
    val reminderEnabled: Boolean = false,
    val reminderMinutesBefore: Int = 1440,
    val updatedAt: Long = createdAt,
    val favorited: Boolean = false
)

@Serializable
data class ScheduleEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val startTime: String = "",
    val endTime: String = "",
    val location: String = "",
    val daysOfWeek: Set<Int> = emptySet(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
)

@Serializable
data class ChatThread(
    val id: String = UUID.randomUUID().toString(),
    val chapterId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

@Serializable
data class ChatMsg(
    val id: String = UUID.randomUUID().toString(),
    val threadId: String,
    val role: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "COMPLETED",
)

data class Flashcard(val id: String = UUID.randomUUID().toString(), val front: String, val back: String)

@Serializable
data class FlashcardData(
    val id: String = UUID.randomUUID().toString(),
    val front: String,
    val back: String
)

@Serializable
data class DraftSuggestion(
    val id: String,
    val draftId: String,
    val draftTitleSnapshot: String,
    val draftContentSnapshot: String = "",
    val workspaceId: String,
    val workspaceNameSnapshot: String,
    val confidence: String,
    val status: String,
    val resolvedChapterNameSnapshot: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
)

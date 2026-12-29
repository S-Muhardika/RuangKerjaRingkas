package com.ruangkerja.companion.data.sync

import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.data.db.FlashcardData
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.data.db.Workspace
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteWorkspace(
    val id: String,
    @SerialName("user_id") val userId: String,
    val name: String,
    val description: String,
    val pinned: Boolean,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("deleted_at") val deletedAt: Long? = null
)

fun Workspace.toRemote(userId: String): RemoteWorkspace = RemoteWorkspace(
    id = id, userId = userId, name = name, description = description, pinned = pinned,
    createdAt = createdAt, updatedAt = updatedAt
)

fun RemoteWorkspace.toLocal(): Workspace = Workspace(
    id = id, name = name, description = description, pinned = pinned,
    createdAt = createdAt, updatedAt = updatedAt
)

@Serializable
data class RemoteChapter(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("workspace_id") val workspaceId: String,
    val name: String,
    val description: String,
    val summary: String? = null,
    val notes: String,
    @SerialName("order_index") val orderIndex: Int,
    @SerialName("mind_map_json") val mindMapJson: String? = null,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("deleted_at") val deletedAt: Long? = null
)

fun Chapter.toRemote(userId: String): RemoteChapter = RemoteChapter(
    id = id, userId = userId, workspaceId = workspaceId, name = name, description = description,
    summary = summary, notes = notes, orderIndex = orderIndex, mindMapJson = mindMapJson,
    createdAt = createdAt, updatedAt = updatedAt
)

fun RemoteChapter.toLocal(): Chapter = Chapter(
    id = id, workspaceId = workspaceId, name = name, description = description, summary = summary,
    notes = notes, orderIndex = orderIndex, mindMapJson = mindMapJson,
    createdAt = createdAt, updatedAt = updatedAt
)

@Serializable
data class RemoteMaterial(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("chapter_id") val chapterId: String,
    val title: String,
    val content: String,
    val pinned: Boolean,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("deleted_at") val deletedAt: Long? = null
)

fun Material.toRemote(userId: String): RemoteMaterial = RemoteMaterial(
    id = id, userId = userId, chapterId = chapterId, title = title, content = content,
    pinned = pinned, createdAt = createdAt, updatedAt = updatedAt
)

fun RemoteMaterial.toLocal(): Material = Material(
    id = id, chapterId = chapterId, title = title, content = content, pinned = pinned,
    createdAt = createdAt, updatedAt = updatedAt
)

@Serializable
data class RemoteTask(
    val id: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    val description: String,
    val deadline: String,
    @SerialName("deadline_time") val deadlineTime: String,
    val priority: Int,
    val status: Int,
    @SerialName("workspace_id") val workspaceId: String? = null,
    @SerialName("reminder_enabled") val reminderEnabled: Boolean,
    @SerialName("reminder_minutes_before") val reminderMinutesBefore: Int,
    @SerialName("google_calendar_event_id") val googleCalendarEventId: String? = null,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("deleted_at") val deletedAt: Long? = null
)

fun Task.toRemote(userId: String): RemoteTask = RemoteTask(
    id = id, userId = userId, title = title, description = description, deadline = deadline,
    deadlineTime = deadlineTime, priority = priority, status = status, workspaceId = workspaceId,
    reminderEnabled = reminderEnabled, reminderMinutesBefore = reminderMinutesBefore,
    googleCalendarEventId = googleCalendarEventId,
    createdAt = createdAt, updatedAt = updatedAt
)

fun RemoteTask.toLocal(): Task = Task(
    id = id, title = title, description = description, deadline = deadline, deadlineTime = deadlineTime, priority = priority,
    status = status, workspaceId = workspaceId, createdAt = createdAt,
    calendarEventId = null, googleCalendarEventId = googleCalendarEventId, reminderEnabled = reminderEnabled,
    reminderMinutesBefore = reminderMinutesBefore, updatedAt = updatedAt
)

@Serializable
data class RemoteDraft(
    val id: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    val content: String,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("deleted_at") val deletedAt: Long? = null
)

fun Draft.toRemote(userId: String): RemoteDraft = RemoteDraft(
    id = id, userId = userId, title = title, content = content, createdAt = createdAt, updatedAt = updatedAt
)

fun RemoteDraft.toLocal(): Draft = Draft(id = id, title = title, content = content, createdAt = createdAt, updatedAt = updatedAt)

@Serializable
data class RemoteFlashcardSet(
    @SerialName("chapter_id") val chapterId: String,
    @SerialName("user_id") val userId: String,
    val cards: List<FlashcardData>,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("deleted_at") val deletedAt: Long? = null
)

@Serializable
data class Tombstone(val entity: String, val id: String, val deletedAt: Long)

@Serializable
data class SyncMeta(
    val lastSyncedAt: Long = 0L,
    val tombstones: List<Tombstone> = emptyList(),
    val flashcardSetUpdatedAt: Map<String, Long> = emptyMap(),
    val syncedAccountId: String? = null,
    val syncedAccountEmail: String? = null
)

object SyncEntity {
    const val WORKSPACE = "workspace"
    const val CHAPTER = "chapter"
    const val MATERIAL = "material"
    const val TASK = "task"
    const val DRAFT = "draft"
    const val FLASHCARD_SET = "flashcard_set"
}

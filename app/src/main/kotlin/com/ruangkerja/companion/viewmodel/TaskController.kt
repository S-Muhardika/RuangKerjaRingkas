package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.util.userMessage
import android.app.Application
import com.ruangkerja.companion.data.TaskStore
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.network.DeviceCalendarService
import com.ruangkerja.companion.network.GoogleCalendarService
import com.ruangkerja.companion.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class TaskController(
    private val taskStore: TaskStore,
    private val scope: CoroutineScope,
    private val app: Application
) {

    val tasks = taskStore.tasks().stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _taskError = MutableStateFlow<String?>(null)
    val taskError: StateFlow<String?> = _taskError
    fun clearTaskError() { _taskError.value = null }

    fun addTask(
        title: String, desc: String, deadline: String, priority: Int,
        syncCalendar: Boolean = false, reminderEnabled: Boolean = false, reminderMinutes: Int = 1440,
        wsId: String? = null, googleAccessToken: String? = null, deadlineTime: String = ""
    ) = scope.launch {
        var task = Task(
            title = title, description = desc, deadline = deadline, priority = priority,
            deadlineTime = if (deadline.isBlank()) "" else deadlineTime,
            workspaceId = wsId,
            reminderEnabled = reminderEnabled && deadline.isNotBlank(),
            reminderMinutesBefore = reminderMinutes
        )
        if (syncCalendar && deadline.isNotBlank()) {
            try {
                if (googleAccessToken != null) {
                    val eventId = GoogleCalendarService.addTask(googleAccessToken, title, desc, deadline, deadlineTime)
                    task = task.copy(googleCalendarEventId = eventId)
                } else {
                    val eventId = DeviceCalendarService.addTask(app, title, desc, deadline, deadlineTime)
                    task = task.copy(calendarEventId = eventId)
                }
            } catch (e: Exception) {
                _taskError.value = "Todo disimpan, tapi gagal sinkron ke kalender. ${userMessage(e, "Coba lagi.")}"
            }
        }
        taskStore.insertTask(task)
        if (task.reminderEnabled) NotificationHelper.scheduleReminder(app, task)
    }

    fun toggleTask(t: Task) = setStatus(t, if (t.status == 2) 0 else 2)

    fun toggleTaskProgress(t: Task) = setStatus(t, if (t.status == 1) 0 else 1)

    private fun setStatus(t: Task, newStatus: Int) = scope.launch {
        val updated = t.copy(status = newStatus)
        taskStore.updateTask(updated)
        if (newStatus == 2) NotificationHelper.cancelReminder(app, t.id)
        else if (updated.reminderEnabled) NotificationHelper.scheduleReminder(app, updated)
    }

    fun deleteTask(id: String, googleAccessToken: String? = null) = scope.launch {
        val t = tasks.value.find { it.id == id }
        if (t != null) {
            NotificationHelper.cancelReminder(app, t.id)
            if (t.googleCalendarEventId != null) {
                if (googleAccessToken != null) {
                    try { GoogleCalendarService.deleteTask(googleAccessToken, t.googleCalendarEventId) } catch (_: Exception) {}
                }
            } else if (t.calendarEventId != null) {
                try { DeviceCalendarService.deleteTask(app, t.calendarEventId) } catch (_: Exception) {}
            }
        }
        taskStore.deleteTask(id)
    }

    fun toggleCalendarSync(t: Task, googleAccessToken: String? = null) = scope.launch {
        if (t.calendarEventId != null || t.googleCalendarEventId != null) {
            if (t.googleCalendarEventId != null) {
                if (googleAccessToken != null) {
                    try { GoogleCalendarService.deleteTask(googleAccessToken, t.googleCalendarEventId) } catch (_: Exception) {}
                }
            } else if (t.calendarEventId != null) {
                try { DeviceCalendarService.deleteTask(app, t.calendarEventId) } catch (_: Exception) {}
            }
            taskStore.updateTask(t.copy(calendarEventId = null, googleCalendarEventId = null))
        } else {
            if (t.deadline.isBlank()) { _taskError.value = "Todo ini belum punya deadline."; return@launch }
            try {
                if (googleAccessToken != null) {
                    val eventId = GoogleCalendarService.addTask(googleAccessToken, t.title, t.description, t.deadline, t.deadlineTime)
                    taskStore.updateTask(t.copy(googleCalendarEventId = eventId))
                } else {
                    val eventId = DeviceCalendarService.addTask(app, t.title, t.description, t.deadline, t.deadlineTime)
                    taskStore.updateTask(t.copy(calendarEventId = eventId))
                }
            } catch (e: Exception) { _taskError.value = "Gagal sinkron ke kalender. ${userMessage(e, "Coba lagi.")}" }
        }
    }

    fun toggleReminder(t: Task) = scope.launch {
        if (t.reminderEnabled) {
            NotificationHelper.cancelReminder(app, t.id)
            taskStore.updateTask(t.copy(reminderEnabled = false))
        } else {
            if (t.deadline.isBlank()) { _taskError.value = "Todo ini belum punya deadline."; return@launch }
            val updated = t.copy(reminderEnabled = true)
            taskStore.updateTask(updated)
            NotificationHelper.scheduleReminder(app, updated)
        }
    }

    fun toggleFavoriteTask(t: Task) = scope.launch { taskStore.updateTask(t.copy(favorited = !t.favorited)) }
}

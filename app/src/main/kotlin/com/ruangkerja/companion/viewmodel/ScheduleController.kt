package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.ScheduleStore
import com.ruangkerja.companion.data.db.ScheduleEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class ScheduleController(
    private val scheduleStore: ScheduleStore,
    private val scope: CoroutineScope
) {
    val scheduleEntries: StateFlow<List<ScheduleEntry>> =
        scheduleStore.scheduleEntries().stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addScheduleEntry(title: String, startTime: String, endTime: String, location: String, daysOfWeek: Set<Int>) = scope.launch {
        if (title.isBlank() || daysOfWeek.isEmpty()) return@launch
        scheduleStore.insertScheduleEntry(
            ScheduleEntry(title = title.trim(), startTime = startTime.trim(), endTime = endTime.trim(), location = location.trim(), daysOfWeek = daysOfWeek)
        )
    }
    fun updateScheduleEntry(s: ScheduleEntry) = scope.launch { scheduleStore.updateScheduleEntry(s) }
    fun deleteScheduleEntry(id: String) = scope.launch { scheduleStore.deleteScheduleEntry(id) }
}

package com.ruangkerja.companion.notification

import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.data.db.DraftSuggestion
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.util.DRAFT_DORMANT_MS

internal fun tasksToRearm(tasks: List<Task>): List<Task> =
    tasks.filter { it.reminderEnabled && it.status != 2 }

internal fun unresolvedSuggestions(suggestions: List<DraftSuggestion>): List<DraftSuggestion> =
    suggestions.filter { it.status == "SEEN" || it.status == "SNOOZED" || it.status == "PENDING" }

internal fun countEligibleSuggestions(unresolved: List<DraftSuggestion>, drafts: List<Draft>, now: Long): Int =
    unresolved.count { s ->
        val draft = drafts.firstOrNull { it.id == s.draftId }
        draft != null && now - draft.updatedAt >= DRAFT_DORMANT_MS && now >= draft.snoozedMatchUntil
    }

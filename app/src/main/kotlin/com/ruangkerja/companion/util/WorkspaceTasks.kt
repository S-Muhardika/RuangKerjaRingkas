package com.ruangkerja.companion.util

import com.ruangkerja.companion.data.db.Task

private const val STATUS_DONE = 2

fun tasksForWorkspace(tasks: List<Task>, workspaceId: String): List<Task> =
    tasks.filter { it.workspaceId == workspaceId }
        .sortedWith(
            compareBy<Task>({ it.status == STATUS_DONE }, { it.deadline.isBlank() }, { it.deadline }, { it.deadlineTime }, { it.createdAt })
        )

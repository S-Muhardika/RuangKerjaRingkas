package com.ruangkerja.companion.util

import com.ruangkerja.companion.data.db.Task

private const val STATUS_DONE = 2

/**
 * [BARU, v2.2.149] Tugas milik satu Ruang Kerja untuk ditampilkan di layarnya: yang belum selesai lebih dulu, lalu
 * tenggat terdekat (format `yyyy-MM-dd`, yang tanpa tenggat paling belakang), lalu yang paling lama dibuat.
 */
fun tasksForWorkspace(tasks: List<Task>, workspaceId: String): List<Task> =
    tasks.filter { it.workspaceId == workspaceId }
        .sortedWith(
            compareBy<Task>({ it.status == STATUS_DONE }, { it.deadline.isBlank() }, { it.deadline }, { it.deadlineTime }, { it.createdAt })
        )

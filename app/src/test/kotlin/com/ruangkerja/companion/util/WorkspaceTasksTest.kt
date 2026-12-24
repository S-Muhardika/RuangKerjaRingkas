package com.ruangkerja.companion.util

import com.ruangkerja.companion.data.db.Task
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkspaceTasksTest {
    private fun task(title: String, ws: String? = "a", deadline: String = "", status: Int = 0, createdAt: Long = 0L) =
        Task(title = title, workspaceId = ws, deadline = deadline, status = status, createdAt = createdAt)

    @Test fun hanyaTugasRuangKerjaItu() {
        val hasil = tasksForWorkspace(listOf(task("punya a"), task("punya b", ws = "b"), task("tanpa ruang", ws = null)), "a")
        assertEquals(listOf("punya a"), hasil.map { it.title })
    }

    @Test fun belumSelesaiDuluLaluTenggatTerdekat() {
        val hasil = tasksForWorkspace(
            listOf(
                task("selesai", deadline = "2026-01-01", status = 2),
                task("tanpa tenggat", createdAt = 1),
                task("tenggat jauh", deadline = "2027-03-01"),
                task("tenggat dekat", deadline = "2026-12-30", status = 1)
            ), "a"
        )
        assertEquals(listOf("tenggat dekat", "tenggat jauh", "tanpa tenggat", "selesai"), hasil.map { it.title })
    }
}

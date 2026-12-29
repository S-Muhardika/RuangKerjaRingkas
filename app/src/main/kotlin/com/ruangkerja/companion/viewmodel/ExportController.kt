package com.ruangkerja.companion.viewmodel

import android.app.Application
import com.ruangkerja.companion.data.ChapterStore
import com.ruangkerja.companion.data.DraftStore
import com.ruangkerja.companion.data.FlashcardStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.TaskStore
import com.ruangkerja.companion.data.WorkspaceStore
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.data.db.FlashcardData
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.data.db.Workspace
import com.ruangkerja.companion.report.ChapterReportData
import com.ruangkerja.companion.report.ReportPdfBuilder
import com.ruangkerja.companion.report.WorkspaceReportData
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.coroutines.flow.first
import com.ruangkerja.companion.util.BackupArchive
import com.ruangkerja.companion.util.NoteImages
import com.ruangkerja.companion.util.AppJson

internal class ExportController(
    private val workspaceStore: WorkspaceStore,
    private val chapterStore: ChapterStore,
    private val materialStore: MaterialStore,
    private val taskStore: TaskStore,
    private val flashcardStore: FlashcardStore,
    private val draftStore: DraftStore,
    private val app: Application
) {
    @Serializable
    private data class ExportBundle(
        val exportedAt: Long = System.currentTimeMillis(),
        val workspaces: List<Workspace>,
        val chapters: List<Chapter>,
        val materials: List<Material>,
        val tasks: List<Task>,
        val flashcards: Map<String, List<FlashcardData>> = emptyMap(),
        val drafts: List<Draft> = emptyList()
    )

    private val imagesDir: java.io.File get() = java.io.File(app.filesDir, NoteImages.DIR)

    private fun imageNames(bundle: ExportBundle): Set<String> = NoteImages.referencedNames(
        bundle.materials.map { it.content } + bundle.drafts.map { it.content } +
            bundle.flashcards.values.flatten().flatMap { listOf(it.front, it.back) }
    )

    suspend fun buildExportFile(): java.io.File = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val chapters = chapterStore.allChaptersOnce()
        val bundle = ExportBundle(
            workspaces = workspaceStore.allWorkspacesOnce(),
            chapters = chapters,
            materials = materialStore.allMaterialsOnce(),
            tasks = taskStore.allTasksOnce(),
            flashcards = chapters.associate { it.id to flashcardStore.flashcards(it.id) }.filterValues { it.isNotEmpty() },
            drafts = draftStore.drafts().first()
        )
        val dir = java.io.File(app.cacheDir, "exports").apply { mkdirs() }
        val file = java.io.File(dir, "ruangkerja_export_${System.currentTimeMillis()}.zip")
        BackupArchive.write(file.outputStream(), AppJson.encodeToString(bundle), imagesDir, imageNames(bundle))
        file
    }

    suspend fun restoreFromFile(uri: android.net.Uri): Result<Int> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val staging = java.io.File(app.filesDir, "restore_staging")
        try {
            staging.deleteRecursively()
            val input = app.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(java.io.IOException("File tidak bisa dibaca"))
            val text = input.use { BackupArchive.read(it, staging) }
                ?: return@withContext Result.failure(java.io.IOException("File zip tidak berisi data.json — pastikan ini hasil dari 'Ekspor Data'"))
            val bundle = AppJson.decodeFromString<ExportBundle>(text)
            BackupArchive.adoptImages(staging, imagesDir, imageNames(bundle))
            val dir = imagesDir.absolutePath
            bundle.workspaces.forEach { workspaceStore.insertWorkspace(it) }
            bundle.chapters.forEach { chapterStore.insertChapter(it) }
            bundle.materials.forEach { materialStore.insertMaterial(it.copy(content = NoteImages.relocate(it.content, dir))) }
            bundle.tasks.forEach { taskStore.insertTask(it) }
            bundle.flashcards.forEach { (chId, cards) -> flashcardStore.saveFlashcards(chId, cards) }
            bundle.drafts.forEach { draftStore.upsertDraft(it.copy(content = NoteImages.relocate(it.content, dir))) }
            Result.success(bundle.workspaces.size)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            staging.deleteRecursively()
        }
    }

    @Serializable
    private data class WorkspaceExportBundle(
        val exportedAt: Long = System.currentTimeMillis(),
        val workspace: Workspace,
        val chapters: List<Chapter>,
        val materials: List<Material>,
        val flashcards: Map<String, List<FlashcardData>>,
        val tasks: List<Task>
    )

    suspend fun buildWorkspaceExportFile(wsId: String): java.io.File? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val ws = workspaceStore.allWorkspacesOnce().find { it.id == wsId } ?: return@withContext null
        val chs = chapterStore.allChaptersOnce().filter { it.workspaceId == wsId }
        val chIds = chs.map { it.id }.toSet()
        val mats = materialStore.allMaterialsOnce().filter { it.chapterId in chIds }
        val cards = chIds.associateWith { flashcardStore.flashcards(it) }.filterValues { it.isNotEmpty() }
        val relatedTasks = taskStore.allTasksOnce().filter { it.workspaceId == wsId }
        val bundle = WorkspaceExportBundle(workspace = ws, chapters = chs, materials = mats, flashcards = cards, tasks = relatedTasks)
        val dir = java.io.File(app.cacheDir, "exports").apply { mkdirs() }
        val safe = ws.name.replace(Regex("[^A-Za-z0-9 _-]"), "").take(40).ifBlank { "workspace" }
        val file = java.io.File(dir, "ruangkerja_${safe}_${System.currentTimeMillis()}.json")
        file.writeText(AppJson.encodeToString(bundle))
        file
    }

    suspend fun buildWorkspaceReportPdf(wsId: String): android.net.Uri? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val ws = workspaceStore.allWorkspacesOnce().find { it.id == wsId } ?: return@withContext null
        val chs = chapterStore.allChaptersOnce().filter { it.workspaceId == wsId }.sortedBy { it.orderIndex }
        val mats = materialStore.allMaterialsOnce()
        val chapterData = chs.map { ch ->
            ChapterReportData(
                chapter = ch,
                materials = mats.filter { it.chapterId == ch.id }.sortedBy { it.createdAt },
                flashcardCount = flashcardStore.flashcards(ch.id).size
            )
        }
        val relatedTasks = taskStore.allTasksOnce().filter { it.workspaceId == wsId }
        val data = WorkspaceReportData(workspace = ws, chapters = chapterData, tasks = relatedTasks)
        ReportPdfBuilder.buildToDocuments(app, data)
    }

    suspend fun buildReportPdfFiles(): List<java.io.File> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val chapters = chapterStore.allChaptersOnce()
        val materials = materialStore.allMaterialsOnce()
        val tasks = taskStore.allTasksOnce()
        val used = mutableSetOf<String>()
        workspaceStore.allWorkspacesOnce().map { ws ->
            val chapterData = chapters.filter { it.workspaceId == ws.id }.sortedBy { it.orderIndex }.map { ch ->
                ChapterReportData(
                    chapter = ch,
                    materials = materials.filter { it.chapterId == ch.id }.sortedBy { it.createdAt },
                    flashcardCount = flashcardStore.flashcards(ch.id).size
                )
            }
            val built = ReportPdfBuilder.build(app, WorkspaceReportData(workspace = ws, chapters = chapterData, tasks = tasks.filter { it.workspaceId == ws.id }))
            var name = built.name
            var n = 2
            while (!used.add(name)) name = "${built.nameWithoutExtension} (${n++}).pdf"
            val target = java.io.File(java.io.File(app.cacheDir, "drive-pdf").apply { mkdirs() }, name)
            built.copyTo(target, overwrite = true)
            built.delete()
            target
        }
    }

    @Serializable
    private data class ChapterExportBundle(
        val exportedAt: Long = System.currentTimeMillis(),
        val chapter: Chapter,
        val materials: List<Material>,
        val flashcards: List<FlashcardData>
    )

    suspend fun buildChapterExportFile(chId: String): java.io.File? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val ch = chapterStore.chapter(chId) ?: return@withContext null
        val bundle = ChapterExportBundle(chapter = ch, materials = materialStore.materialsOnce(chId), flashcards = flashcardStore.flashcards(chId))
        val dir = java.io.File(app.cacheDir, "exports").apply { mkdirs() }
        val safe = ch.name.replace(Regex("[^A-Za-z0-9 _-]"), "").take(40).ifBlank { "bagian" }
        val file = java.io.File(dir, "ruangkerja_bab_${safe}_${System.currentTimeMillis()}.json")
        file.writeText(AppJson.encodeToString(bundle))
        file
    }
}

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

// ════════════════════════════════════════════════════════════════════════════════════════════
// [BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-7 setelah DraftSuggestionController,
// TaskController, ScheduleController, MindMapController, FlashcardController, PreferencesController]
// Seluruh logic ekspor, restore, dan laporan data — ekspor SEMUA data jadi .zip + restore dari .zip itu,
// ekspor satu Ruang Kerja (.json), laporan belajar satu Ruang Kerja (PDF), ekspor satu Bab (.json), beserta
// tiga data class bundel-nya — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol
// diubah). Di AppViewModel lama kelima fungsi ini tersebar di empat bagian berbeda (Ekspor Data, Workspaces,
// Laporan Belajar, Chapters); dikumpulkan di sini. Perubahan mekanis saja: `getApplication<Application>()`
// → parameter `app`. `AppJson` tetap di AppViewModel.kt (internal).
//
// Controller TANPA state (hanya `repo` dan `app`), TANPA blok init, `internal`. Fungsinya `suspend` dan
// berpindah ke Dispatchers.IO sendiri seperti sebelumnya, jadi pemanggil (SettingsScreen,
// WorkspaceDetailScreen, WorkspaceListScreen) tidak berubah.
// ════════════════════════════════════════════════════════════════════════════════════════════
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
        // [BARU, v2.2.165] Punya nilai bawaan supaya cadangan lama (tanpa keduanya) tetap terbaca.
        val flashcards: Map<String, List<FlashcardData>> = emptyMap(),
        val drafts: List<Draft> = emptyList()
    )

    private val imagesDir: java.io.File get() = java.io.File(app.filesDir, NoteImages.DIR)

    private fun imageNames(bundle: ExportBundle): Set<String> = NoteImages.referencedNames(
        bundle.materials.map { it.content } + bundle.drafts.map { it.content } +
            bundle.flashcards.values.flatten().flatMap { listOf(it.front, it.back) }
    )

    /** Kumpulin SEMUA data (lintas workspace) jadi satu .zip: data.json ditambah foto yang dipakai catatan. */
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

    /** Kebalikan dari buildExportFile — baca file .zip (lewat SAF, jadi terima Uri bukan path
     *  langsung) hasil "Ekspor Data", lalu tulis ulang tiap item lewat insertXxx yang SAMA dipakai
     *  alur normal (upsert by id — lihat catatan di AppRepository.insertWorkspace). Artinya kalau
     *  ID-nya udah ada di HP ini, datanya KETIMPA sama isi file backup, bukan dobel — konfirmasi soal
     *  ini ditampilkan di UI (SettingsScreen) sebelum fungsi ini dipanggil. Foto disalin ke folder
     *  foto perangkat ini, dan alamatnya di isi catatan disesuaikan. */
    suspend fun restoreFromFile(uri: android.net.Uri): Result<Int> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val staging = java.io.File(app.filesDir, "restore_staging")
        try {
            staging.deleteRecursively()
            val input = app.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(java.io.IOException("File tidak bisa dibaca"))
            val text = input.use { BackupArchive.read(it, staging) }
                ?: return@withContext Result.failure(java.io.IOException("File zip tidak berisi data.json — pastikan ini hasil dari 'Ekspor Data'"))
            val bundle = AppJson.decodeFromString<ExportBundle>(text)
            // Foto dipindahkan lebih dulu, supaya sudah ada saat catatannya muncul.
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

    /** Sama kayak buildExportFile tapi diperkecil ke satu workspace aja, plus ikut nyertain
     *  flashcard (yang nggak ada di ExportBundle global) biar backup satu ruang kerja lengkap. */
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

    // ── Laporan Belajar (PDF) ───────────────────────────────
    /** Kumpulin data satu workspace (bab + MATERI LENGKAP per bab, bukan cuma hitungannya lagi
     *  — permintaan user biar laporan isinya konten belajar beneran, bukan cuplikan ringkasan
     *  AI) lalu render jadi PDF, simpen LANGSUNG ke Documents/Ruang Kerja/ publik lewat
     *  MediaStore. Pola sama kayak buildWorkspaceExportFile di atas, bedanya hasil akhirnya
     *  dokumen rapi bukan JSON mentah. Balikin null di Android <10 (lihat catatan di
     *  ReportPdfBuilder.buildToDocuments). */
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

    /** Laporan PDF tiap Workspace (isi catatan lengkap) di cache, untuk dibaca langsung di Google Drive. */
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
            // Dua Workspace bernama sama menghasilkan nama berkas sama: segera pindahkan tiap hasil ke nama yang unik.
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

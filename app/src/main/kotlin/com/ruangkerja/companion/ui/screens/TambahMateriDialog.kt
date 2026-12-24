package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Aksi yang dibutuhkan dialog "Tambah Materi" di layar Ruang Kerja. Dibuat dari AppViewModel di AppNavRoutes. */
class TambahMateriUi(
    val addMaterial: (chapterId: String, content: String) -> Unit,
    val importFromUrlInto: suspend (url: String, target: suspend () -> String) -> String,
    val ensureDefaultChapter: suspend (workspaceId: String) -> String,
    val openChapter: (chapterId: String) -> Unit,
    val writeNew: (chapterId: String) -> Unit
)

/**
 * [BARU, v2.2.149] Menambah materi langsung dari Ruang Kerja: pilih Bab tujuan lalu sumbernya. Ruang Kerja yang belum
 * punya Bab memakai Bab "Umum", yang baru dibuat setelah isinya benar-benar ada (OCR atau impor berhasil).
 *
 * Host ini selalu ada di komposisi layar, juga saat [visible] bernilai false, supaya pemilih foto, kamera, dan PDF tetap
 * terdaftar untuk menerima hasil.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahMateriHost(
    wsId: String,
    chapters: List<Chapter>,
    visible: Boolean,
    actions: TambahMateriUi,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    // Bab tujuan yang dikunci saat sumber dipilih. String kosong = Ruang Kerja belum punya Bab (pakai "Umum").
    var pendingTarget by rememberSaveable { mutableStateOf("") }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    var showUrl by remember { mutableStateOf(false) }
    var url by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }

    val targetId = chapters.firstOrNull { it.id == selectedId }?.id ?: chapters.firstOrNull()?.id

    val resolveTarget: suspend () -> String = { pendingTarget.ifBlank { actions.ensureDefaultChapter(wsId) } }

    fun reset() { showUrl = false; url = ""; progress = null; error = null; selectedId = null }

    fun close() { job?.cancel(); job = null; reset(); onClose() }

    fun runImport(message: String, block: suspend () -> String) {
        error = null
        progress = message
        job = scope.launch {
            try {
                val chId = block()
                reset(); onClose()
                actions.openChapter(chId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Gagal menambahkan materi."
                progress = null
            }
        }
    }

    fun runOcr(uri: android.net.Uri, isPdf: Boolean) = runImport("Membaca teks...") {
        val text = if (isPdf) {
            com.ruangkerja.companion.ocr.PdfTextExtractor.extractText(context, uri) { p, t ->
                // Pembacaan PDF bisa masih berjalan sesaat setelah dibatalkan; jangan hidupkan lagi status sibuk.
                if (job?.isActive == true) progress = "Membaca halaman $p dari $t..."
            }
        } else {
            com.ruangkerja.companion.ocr.OcrHelper.recognizeFromUri(context, uri)
        }
        if (text.isBlank()) throw Exception("Tidak ada teks terdeteksi.")
        val chId = resolveTarget()
        actions.addMaterial(chId, text)
        chId
    }

    val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) runOcr(uri, false) }
    val pdfPicker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) runOcr(uri, true) }
    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) runOcr(android.net.Uri.parse(uri), false)
    }
    fun launchCamera() {
        val uri = com.ruangkerja.companion.ocr.createCaptureUri(context)
        pendingCameraUri = uri.toString()
        cameraLauncher.launch(uri)
    }
    val camPermLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera() else error = "Izin kamera diperlukan."
    }

    if (!visible) return

    val busy = progress != null
    AppDialog("Tambah Materi", { close() }) {
        Column(
            Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (chapters.isEmpty()) {
                Text("Disimpan di bab \"Umum\" yang dibuat otomatis.", color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp)
            } else {
                EyebrowLabel("Simpan di Bab")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    chapters.forEach { ch ->
                        FilterChip(
                            selected = ch.id == targetId,
                            enabled = !busy,
                            onClick = { selectedId = ch.id },
                            label = { Text(ch.name, fontSize = 12.sp, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AppAccent.copy(alpha = 0.15f), selectedLabelColor = AppAccent, containerColor = AppBgMuted, labelColor = AppTextMuted),
                            border = FilterChipDefaults.filterChipBorder(enabled = !busy, selected = ch.id == targetId, borderColor = AppBorder, selectedBorderColor = AppAccent)
                        )
                    }
                }
            }

            if (busy) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(Modifier.size(13.dp), strokeWidth = 2.dp, color = AppAccent)
                    Text(progress.orEmpty(), color = AppTextMuted, fontSize = 12.sp)
                }
            }
            error?.let { Text(it, color = AppDanger, fontSize = 12.sp) }

            GhostBtn("Tulis Materi", {
                pendingTarget = targetId.orEmpty()
                progress = "Membuka editor..."
                job = scope.launch {
                    val chId = resolveTarget()
                    reset(); onClose()
                    actions.writeNew(chId)
                }
            }, Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.Edit.vector())

            if (showUrl) {
                AppInput(url, { url = it }, "https://contoh.com/artikel/...", caps = TextCaps.None)
                PrimaryBtn("Impor", {
                    pendingTarget = targetId.orEmpty()
                    val address = url.trim()
                    runImport("Mengambil konten...") { actions.importFromUrlInto(address) { resolveTarget() } }
                }, Modifier.fillMaxWidth(), enabled = url.isNotBlank() && !busy, icon = RkrIcon.Link.vector())
            } else {
                GhostBtn("Impor dari URL", { showUrl = true }, Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.Link.vector())
            }
            GhostBtn("Foto dari Galeri", {
                pendingTarget = targetId.orEmpty()
                photoPicker.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
            }, Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.Image.vector())
            GhostBtn("Ambil Foto", {
                pendingTarget = targetId.orEmpty()
                val perm = android.Manifest.permission.CAMERA
                val granted = androidx.core.content.ContextCompat.checkSelfPermission(context, perm) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (granted) launchCamera() else camPermLauncher.launch(perm)
            }, Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.Camera.vector())
            GhostBtn("Impor PDF", {
                pendingTarget = targetId.orEmpty()
                pdfPicker.launch(arrayOf("application/pdf"))
            }, Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.File.vector())
            GhostBtn("Batal", { close() }, Modifier.fillMaxWidth())
        }
    }
}

package com.ruangkerja.companion.ui.screens

import com.ruangkerja.companion.util.userMessage
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.SharedContent
import com.ruangkerja.companion.data.db.Workspace
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val SINGLE_LINK = Regex("^https?://\\S+$")

@Composable
fun BagikanMasukDialog(
    content: SharedContent,
    workspaces: List<Workspace>,
    ensureDefaultChapter: suspend (workspaceId: String) -> String,
    addMaterial: (chapterId: String, content: String, title: String) -> Unit,
    importFromUrlInto: suspend (url: String, target: suspend () -> String) -> String,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var progress by remember(content) { mutableStateOf<String?>(null) }
    var error by remember(content) { mutableStateOf<String?>(null) }
    var job by remember(content) { mutableStateOf<Job?>(null) }
    val busy = progress != null

    fun close() { job?.cancel(); onDone() }

    fun save(ws: Workspace) {
        error = null
        progress = "Menyimpan..."
        job = scope.launch {
            try {
                val target: suspend () -> String = { ensureDefaultChapter(ws.id) }
                if (SINGLE_LINK.matches(content.text)) {
                    progress = "Mengambil konten..."
                    importFromUrlInto(content.text, target)
                } else {
                    val pdf = content.pdf
                    val text = when {
                        pdf != null -> com.ruangkerja.companion.ocr.PdfTextExtractor.extractText(context, pdf) { p, t -> progress = "Membaca halaman $p dari $t..." }
                        content.images.isNotEmpty() -> com.ruangkerja.companion.ocr.OcrHelper.recognizeAll(context, content.images) { i, n -> progress = "Membaca foto $i dari $n..." }
                        else -> content.text
                    }
                    if (text.isBlank()) throw Exception("Tidak ada teks terdeteksi.")
                    val title = content.title.ifBlank {
                        when {
                            pdf != null -> com.ruangkerja.companion.ocr.pdfTitle(context, pdf, text)
                            content.images.isNotEmpty() -> com.ruangkerja.companion.ocr.NoteTitle.fromText(text)
                            else -> ""
                        }
                    }
                    addMaterial(target(), text, title)
                }
                Toast.makeText(context, "Catatan disimpan di ${ws.name}.", Toast.LENGTH_SHORT).show()
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = userMessage(e, "Gagal menyimpan catatan.")
                progress = null
            }
        }
    }

    AppDialog("Simpan sebagai Catatan", { close() }) {
        Column(
            Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                when {
                    content.pdf != null -> "1 berkas PDF"
                    content.images.isNotEmpty() -> "${content.images.size} foto"
                    else -> content.text.take(120)
                },
                color = AppTextMuted, fontSize = 13.sp, maxLines = 3
            )
            if (busy) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(Modifier.size(13.dp), strokeWidth = 2.dp, color = AppAccent)
                    Text(progress.orEmpty(), color = AppTextMuted, fontSize = 12.sp)
                }
            }
            error?.let { Text(it, color = AppDanger, fontSize = 12.sp) }
            if (workspaces.isEmpty()) {
                Text("Belum ada Workspace. Buat satu di Beranda, lalu bagikan lagi.", color = AppText, fontSize = 13.sp)
            } else {
                EyebrowLabel("Pilih Workspace")
                workspaces.forEach { ws ->
                    GhostBtn(ws.name, { save(ws) }, Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.Folder.vector())
                }
            }
            GhostBtn("Batal", { close() }, Modifier.fillMaxWidth())
        }
    }
}

package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.isRootNotes
import com.ruangkerja.companion.data.db.Workspace
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.util.markdownToPlainPreview
import com.ruangkerja.companion.viewmodel.AiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * [BARU, 3 Des — audit SOLID ISP batch 3] Aksi menu kartu Bab (Duplikat, Ekspor Bab, Favorit) yang dipakai
 * [ChapterCardGrid] dan [ChapterRow]; keduanya tidak perlu mengenal aksi daftar Bab yang lain.
 */
class BabMenuActions(
    val duplicate: (Chapter) -> Unit,
    val buildExportFile: suspend (chapterId: String) -> java.io.File?,
    val toggleFavorite: (Chapter) -> Unit
)

/**
 * [BARU, 3 Des — audit SOLID ISP batch 3] Seluruh yang dibutuhkan layar daftar Bab dari luar: lima aliran state,
 * delapan aksi daftar (tambah, tambah banyak, ubah, pindah, hapus, ganti tampilan, buat dari topik, buat dari teks),
 * dan [menu] untuk kartu. Dibuat dari AppViewModel di MainActivity; layar ini tidak mengenal AppViewModel.
 */
class DaftarBabUi(
    val chapters: StateFlow<List<Chapter>>,
    val workspaces: StateFlow<List<Workspace>>,
    val layoutGrid: StateFlow<Boolean>,
    val generationLoading: StateFlow<Boolean>,
    val generationState: StateFlow<AiState>,
    val toggleLayout: () -> Unit,
    val add: (workspaceId: String, name: String, description: String) -> Unit,
    val addBulk: (workspaceId: String, items: List<Pair<String, String>>) -> Unit,
    val updateInfo: (Chapter) -> Unit,
    val move: (Chapter, targetWorkspaceId: String) -> Unit,
    val delete: (chapterId: String) -> Unit,
    val generateFromTopic: (workspaceId: String, topic: String, count: Int?, onDone: () -> Unit) -> Unit,
    val generateFromText: (workspaceId: String, text: String) -> Unit,
    val menu: BabMenuActions
)

/** [BARU, v2.2.157] Catatan yang berada langsung di Workspace (tidak di dalam Bagian). */
class CatatanWorkspaceUi(
    val materials: StateFlow<List<Material>>,
    val open: (Material) -> Unit,
    val togglePin: (Material) -> Unit,
    val toggleFavorite: (Material) -> Unit,
    val delete: (Material) -> Unit,
    /** Membuka Ringkasan, Mind Map, Flashcard, dan Diskusi untuk catatan langsung. */
    val openTools: (chapterId: String) -> Unit
)

@Composable
private fun CatatanHeader(onTools: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        EyebrowLabel("Catatan")
        TextButton(onClick = onTools) {
            Icon(RkrIcon.Sparkles.vector(), null, tint = AppAccent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Ringkasan & Alat AI", color = AppAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CatatanRow(note: Material, ui: CatatanWorkspaceUi, onDelete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val title = remember(note.id, note.title, note.content) { materialDisplayTitle(note) }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(AppBgCard)
            .border(1.dp, AppBorder, RoundedCornerShape(Radius.card))
            .clickable { ui.open(note) }
            .padding(start = Spacing.lg, top = Spacing.md, bottom = Spacing.md, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (note.pinned) Icon(RkrIcon.Pin.vector(), "Disematkan", tint = AppAccent, modifier = Modifier.size(12.dp))
                Text(title, color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val preview = remember(note.content) { markdownToPlainPreview(note.content).take(90) }
            if (preview.isNotBlank()) Text(preview, color = AppTextDim, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp)
            Text(DateUtils.relativeTime(note.updatedAt), color = AppTextMuted, fontSize = 12.sp)
        }
        Box {
            IconButton(onClick = { menu = true }) { Icon(RkrIcon.More.vector(), "Menu catatan", tint = AppTextMuted, modifier = Modifier.size(20.dp)) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(if (note.pinned) "Lepas Sematan" else "Sematkan") }, onClick = { menu = false; ui.togglePin(note) })
                DropdownMenuItem(text = { Text(if (note.favorited) "Hapus dari Favorit" else "Tambah ke Favorit") }, onClick = { menu = false; ui.toggleFavorite(note) })
                DropdownMenuItem(text = { Text("Hapus", color = AppDanger) }, onClick = { menu = false; onDelete() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// [UBAH, 3 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (16 anggota dipakai); kini [DaftarBabUi].
fun WorkspaceDetailScreen(
    wsId: String,
    daftar: DaftarBabUi,
    // [BARU, v2.2.149] Tambah Materi dan Tugas langsung dari Ruang Kerja.
    materi: TambahMateriUi,
    catatan: CatatanWorkspaceUi,
    tugas: TugasRuangKerjaUi,
    onOpen: (String) -> Unit,
    onBack: () -> Unit
) {
    val allSections by daftar.chapters.collectAsStateWithLifecycle()
    // Penampung catatan langsung tidak tampil sebagai Bagian; isinya tampil sebagai daftar Catatan di bawah.
    val chapters = remember(allSections) { allSections.filterNot { it.isRootNotes } }
    val allNotes by catatan.materials.collectAsStateWithLifecycle()
    val roots = remember(allSections, wsId) { allSections.filter { it.workspaceId == wsId && it.isRootNotes } }
    val notes = remember(allNotes, roots) {
        val ids = roots.map { it.id }.toSet()
        allNotes.filter { it.chapterId in ids }.sortedWith(compareByDescending<Material> { it.pinned }.thenByDescending { it.updatedAt })
    }
    // Alat AI dibuka pada penampung yang memang berisi catatan.
    val toolsId = remember(roots, notes) { notes.firstOrNull()?.chapterId }
    var confirmDelNote by remember { mutableStateOf<Material?>(null) }
    val workspaces by daftar.workspaces.collectAsStateWithLifecycle()
    val layoutGrid by daftar.layoutGrid.collectAsStateWithLifecycle()
    val chapterGenLoading by daftar.generationLoading.collectAsStateWithLifecycle()
    val chapterGenState by daftar.generationState.collectAsStateWithLifecycle()
    val ws = remember(workspaces, wsId) { workspaces.find { it.id == wsId } }
    var showCreate by remember { mutableStateOf(false) }
    var showBulkAdd by remember { mutableStateOf(false) }
    var showAiGenerate by remember { mutableStateOf(false) }
    var showScanChooser by remember { mutableStateOf(false) }
    // rememberSaveable: pemilih foto/PDF bisa membuat Activity dibuat ulang; dialognya harus tetap ada untuk menerima hasil.
    var showAddMateri by rememberSaveable { mutableStateOf(false) }
    var showTasks by rememberSaveable { mutableStateOf(false) }
    val allTasks by tugas.tasks.collectAsStateWithLifecycle()
    val openTaskCount = allTasks.count { it.workspaceId == wsId && it.status != 2 }
    var confirmDel by remember { mutableStateOf<Chapter?>(null) }
    var editChapter by remember { mutableStateOf<Chapter?>(null) }
    var moveChapterTarget by remember { mutableStateOf<Chapter?>(null) }

    // ── Scan Daftar Isi: infrastruktur OCR/PDF sama persis kayak yang dipakai TabMateri,
    // bedanya hasil teksnya dikirim ke daftar.generateFromText (bukan addMaterial).
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var ocrLoading by remember { mutableStateOf(false) }
    var ocrProgress by remember { mutableStateOf("") }
    var ocrError by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<android.net.Uri?>(null) }

    fun runScanOcr(uri: android.net.Uri, isPdf: Boolean) {
        ocrLoading = true; ocrError = null
        scope.launch {
            try {
                val text = if (isPdf) {
                    com.ruangkerja.companion.ocr.PdfTextExtractor.extractText(context, uri) { p, t -> ocrProgress = "Membaca halaman $p dari $t..." }
                } else {
                    ocrProgress = "Membaca teks..."
                    com.ruangkerja.companion.ocr.OcrHelper.recognizeFromUri(context, uri)
                }
                ocrLoading = false
                if (text.isBlank()) { ocrError = "Tidak ada teks terdeteksi dari pemindaian ini."; return@launch }
                daftar.generateFromText(wsId, text)
            } catch (e: Exception) { ocrError = e.message; ocrLoading = false }
        }
    }

    val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) runScanOcr(uri, false) }
    val pdfPicker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) runScanOcr(uri, true) }
    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.TakePicture()) { ok -> if (ok) pendingCameraUri?.let { runScanOcr(it, false) } }
    val camPermLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) { val u = com.ruangkerja.companion.ocr.createCaptureUri(context); pendingCameraUri = u; cameraLauncher.launch(u) }
        else ocrError = "Izin kamera diperlukan."
    }

    // FAB dipindah dari slot `floatingActionButton` bawaan Scaffold (posisi default Material3)
    // ke overlay manual dengan padding PERSIS sama kayak SpeedDialFab yang dipakai di halaman
    // Materi (bottom=20dp, end=16dp) — biar tingginya konsisten pas pindah bab↔materi.
    // FAB sendiri sekarang SpeedDialFab (4 opsi) bukan FAB tunggal — lihat catatan di bawah.
    Scaffold(
        containerColor = AppBg,
        topBar = {
            AppHeader(title = ws?.name ?: "Ruang Kerja", subtitle = listOfNotNull("${chapters.size} bagian".takeIf { chapters.isNotEmpty() }, "${notes.size} catatan").joinToString(" · ") + if (openTaskCount > 0) " · $openTaskCount todo" else "", onBack = onBack) {
                IconButton(onClick = { showTasks = true }) {
                    Icon(RkrIcon.TodoList.vector(), "Todo List Ruang Kerja", tint = AppTextMuted, modifier = Modifier.size(22.dp))
                }
                IconButton(onClick = { daftar.toggleLayout() }) {
                    Icon(
                        if (layoutGrid) RkrIcon.ViewList.vector() else RkrIcon.ViewGrid.vector(),
                        if (layoutGrid) "Tampilan Daftar" else "Tampilan Grid",
                        tint = AppTextMuted, modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            if (chapters.isEmpty() && notes.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(Spacing.lg), contentAlignment = Alignment.Center) {
                    EmptyView(
                        RkrIcon.BookOpen.vector(),
                        "Belum ada catatan",
                        "Langsung tambahkan catatan. Bagian bisa dibuat lewat tombol + kalau catatan perlu dikelompokkan.",
                        actionLabel = "Tambah Catatan",
                        actionIcon = RkrIcon.Add.vector(),
                        onAction = { showAddMateri = true },
                        illustration = RkrIllustration.EmptyWorkspace
                    )
                }
            } else if (layoutGrid) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Spacing.lg, Spacing.md, Spacing.lg, 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    items(chapters, key = { it.id }) { ch ->
                        ChapterCardGrid(ch, chapters.indexOf(ch) + 1, daftar.menu, onClick = { onOpen(ch.id) }, onEdit = { editChapter = ch }, onMove = { moveChapterTarget = ch }, onDelete = { confirmDel = ch })
                    }
                    if (notes.isNotEmpty()) {
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) { CatatanHeader { toolsId?.let(catatan.openTools) } }
                        items(notes, key = { "note-" + it.id }, span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) { note ->
                            CatatanRow(note, catatan) { confirmDelNote = note }
                        }
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Spacing.lg, Spacing.md, Spacing.lg, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    itemsIndexed(chapters, key = { _, it -> it.id }) { idx, ch ->
                        EntranceItem(idx) { ChapterRow(ch, idx + 1, daftar.menu, onClick = { onOpen(ch.id) }, onEdit = { editChapter = ch }, onMove = { moveChapterTarget = ch }, onDelete = { confirmDel = ch }) }
                    }
                    if (notes.isNotEmpty()) {
                        item(key = "note-header") { CatatanHeader { toolsId?.let(catatan.openTools) } }
                        items(notes, key = { "note-" + it.id }) { note -> CatatanRow(note, catatan) { confirmDelNote = note } }
                    }
                }
            }

            // Status pembuatan bab otomatis (scan OCR / AI dari topik) — overlay ngambang di atas,
            // lepas dari state kosong/grid/daftar karena bisa kepicu dari kondisi mana pun.
            if (ocrLoading || chapterGenLoading || ocrError != null || chapterGenState.error != null) {
                Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(Spacing.lg)) {
                    Column(
                        Modifier.fillMaxWidth().background(AppBgCard, RoundedCornerShape(Radius.card)).border(1.dp, AppBorder, RoundedCornerShape(Radius.card)).padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        if (ocrLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(Modifier.size(13.dp), strokeWidth = 2.dp, color = AppAccent)
                                Text(ocrProgress.ifBlank { "Memproses scan..." }, color = AppTextMuted, fontSize = 12.sp)
                            }
                        }
                        if (chapterGenLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(Modifier.size(13.dp), strokeWidth = 2.dp, color = AppAccent)
                                Text("AI menyusun bagian...", color = AppTextMuted, fontSize = 12.sp)
                            }
                        }
                        if (ocrError != null) Text(ocrError!!, color = AppDanger, fontSize = 12.sp)
                        if (chapterGenState.error != null) Text(chapterGenState.error!!, color = AppDanger, fontSize = 12.sp)
                    }
                }
            }

            SpeedDialFab(
                items = listOf(
                    SpeedDialItem("Tambah Bagian", RkrIcon.Add.vector()) { showCreate = true },
                    SpeedDialItem("Tambah Banyak Bagian", RkrIcon.ListNumbered.vector()) { showBulkAdd = true },
                    SpeedDialItem("Buat Otomatis (AI)", RkrIcon.Sparkles.vector()) { showAiGenerate = true },
                    SpeedDialItem("Scan Daftar Isi", RkrIcon.Scan.vector()) { showScanChooser = true },
                    SpeedDialItem("Tambah Catatan", RkrIcon.ContentMateri.vector()) { showAddMateri = true }
                )
            )
        }
    }

    confirmDelNote?.let { note ->
        AppDialog("Hapus catatan?", { confirmDelNote = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text("\"${materialDisplayTitle(note)}\" yang dihapus tidak bisa dikembalikan.", color = AppTextDim, fontSize = 13.sp, lineHeight = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    GhostBtn("Batal", { confirmDelNote = null }, Modifier.weight(1f))
                    GhostBtn("Hapus", { catatan.delete(note); confirmDelNote = null }, Modifier.weight(1f), color = AppDanger, icon = RkrIcon.Delete.vector())
                }
            }
        }
    }

    TambahMateriHost(
        wsId = wsId,
        chapters = chapters.filter { it.workspaceId == wsId },
        visible = showAddMateri,
        actions = materi,
        onClose = { showAddMateri = false }
    )

    TugasRuangKerjaHost(
        wsId = wsId,
        visible = showTasks,
        ui = tugas,
        onClose = { showTasks = false }
    )

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AppDialog("Bagian Baru", { showCreate = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column { EyebrowLabel("Nama Bagian", modifier = Modifier.padding(bottom = 6.dp)); AppInput(name, { name = it }, "cth: Rencana Kerja", caps = TextCaps.Words) }
                Column { EyebrowLabel("Deskripsi (Opsional)", modifier = Modifier.padding(bottom = 6.dp)); AppInput(desc, { desc = it }, "Topik atau isi singkat bagian ini...", singleLine = false, minLines = 2) }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                    GhostBtn("Batal", { showCreate = false }, Modifier.weight(1f))
                    PrimaryBtn("Tambah", { if (name.isNotBlank()) { daftar.add(wsId, name.trim(), desc.trim()); showCreate = false } }, Modifier.weight(2f), enabled = name.isNotBlank())
                }
            }
        }
    }

    if (showBulkAdd) {
        var pasteText by remember { mutableStateOf("") }
        var quickN by remember { mutableStateOf<Int?>(null) }
        AppDialog("Tambah Banyak Bagian", { showBulkAdd = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    EyebrowLabel("Tempel Daftar Judul", modifier = Modifier.padding(bottom = 6.dp))
                    AppInput(pasteText, { pasteText = it; if (it.isNotBlank()) quickN = null }, "Satu judul per baris...\nBagian 1\nBagian 2\nBagian 3", singleLine = false, minLines = 4, caps = TextCaps.Words)
                }
                Text("— atau buat otomatis bernomor —", color = AppTextDim, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5, 10, 15, 20).forEach { n ->
                        FilterChip(
                            selected = quickN == n,
                            onClick = { quickN = if (quickN == n) null else n; if (quickN != null) pasteText = "" },
                            label = { Text("$n Bagian", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AppAccent.copy(alpha = 0.15f), selectedLabelColor = AppAccent, containerColor = AppBgMuted, labelColor = AppTextMuted),
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = quickN == n, borderColor = AppBorder, selectedBorderColor = AppAccent)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                    GhostBtn("Batal", { showBulkAdd = false }, Modifier.weight(1f))
                    PrimaryBtn("Tambah", {
                        val fromPaste = pasteText.lines().map { it.trim() }.filter { it.isNotBlank() }
                        val items = if (fromPaste.isNotEmpty()) fromPaste.map { it to "" }
                                    else if (quickN != null) (1..quickN!!).map { "Bagian $it" to "" }
                                    else emptyList()
                        if (items.isNotEmpty()) { daftar.addBulk(wsId, items); showBulkAdd = false }
                    }, Modifier.weight(2f), enabled = pasteText.isNotBlank() || quickN != null)
                }
            }
        }
    }

    if (showAiGenerate) {
        var topic by remember { mutableStateOf("") }
        var quickCount by remember { mutableStateOf<Int?>(null) }
        AppDialog("Buat Otomatis (AI)", { showAiGenerate = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column { EyebrowLabel("Topik", modifier = Modifier.padding(bottom = 6.dp)); AppInput(topic, { topic = it }, "cth: Kalkulus 2, Sejarah Indonesia Kolonial", caps = TextCaps.Words) }
                Column {
                    EyebrowLabel("Jumlah Bagian", modifier = Modifier.padding(bottom = 6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(null to "Otomatis", 5 to "5 Bagian", 10 to "10 Bagian", 15 to "15 Bagian").forEach { (v, l) ->
                            FilterChip(
                                selected = quickCount == v,
                                onClick = { quickCount = v },
                                label = { Text(l, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AppAccent.copy(alpha = 0.15f), selectedLabelColor = AppAccent, containerColor = AppBgMuted, labelColor = AppTextMuted),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = quickCount == v, borderColor = AppBorder, selectedBorderColor = AppAccent)
                            )
                        }
                    }
                }
                if (chapterGenLoading) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(Modifier.size(13.dp), strokeWidth = 2.dp, color = AppAccent)
                        Text("AI menyusun bagian...", color = AppTextMuted, fontSize = 12.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                    GhostBtn("Batal", { showAiGenerate = false }, Modifier.weight(1f))
                    PrimaryBtn("Buat", {
                        if (topic.isNotBlank() && !chapterGenLoading) {
                            daftar.generateFromTopic(wsId, topic.trim(), quickCount) { showAiGenerate = false }
                        }
                    }, Modifier.weight(2f), enabled = topic.isNotBlank() && !chapterGenLoading, icon = RkrIcon.Sparkles.vector(), loading = chapterGenLoading)
                }
            }
        }
    }

    if (showScanChooser) {
        AppDialog("Scan Daftar Isi", { showScanChooser = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ambil teks dari foto atau PDF daftar isi/silabus — AI akan susun jadi bagian otomatis.", color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp)
                GhostBtn("Foto dari Galeri", {
                    showScanChooser = false
                    photoPicker.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
                }, Modifier.fillMaxWidth(), icon = RkrIcon.Image.vector())
                GhostBtn("Ambil Foto", {
                    showScanChooser = false
                    val perm = android.Manifest.permission.CAMERA
                    val granted = androidx.core.content.ContextCompat.checkSelfPermission(context, perm) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    if (granted) { val u = com.ruangkerja.companion.ocr.createCaptureUri(context); pendingCameraUri = u; cameraLauncher.launch(u) } else camPermLauncher.launch(perm)
                }, Modifier.fillMaxWidth(), icon = RkrIcon.Camera.vector())
                GhostBtn("Impor PDF", {
                    showScanChooser = false
                    pdfPicker.launch(arrayOf("application/pdf"))
                }, Modifier.fillMaxWidth(), icon = RkrIcon.File.vector())
            }
        }
    }

    editChapter?.let { ch ->
        var name by remember(ch.id) { mutableStateOf(ch.name) }
        var desc by remember(ch.id) { mutableStateOf(ch.description) }
        AppDialog("Edit Bagian", { editChapter = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column { EyebrowLabel("Nama Bagian", modifier = Modifier.padding(bottom = 6.dp)); AppInput(name, { name = it }, "cth: Rencana Kerja", caps = TextCaps.Words) }
                Column { EyebrowLabel("Deskripsi (Opsional)", modifier = Modifier.padding(bottom = 6.dp)); AppInput(desc, { desc = it }, "Topik atau isi singkat bagian ini...", singleLine = false, minLines = 2) }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                    GhostBtn("Batal", { editChapter = null }, Modifier.weight(1f))
                    PrimaryBtn("Simpan", {
                        if (name.isNotBlank()) { daftar.updateInfo(ch.copy(name = name.trim(), description = desc.trim())); editChapter = null }
                    }, Modifier.weight(2f), enabled = name.isNotBlank())
                }
            }
        }
    }

    moveChapterTarget?.let { ch ->
        val others = workspaces.filter { it.id != wsId }
        AppDialog("Pindahkan ke Ruang Kerja Lain", { moveChapterTarget = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (others.isEmpty()) {
                    Text("Belum ada ruang kerja lain untuk dipindahkan.", color = AppTextMuted, fontSize = 13.sp)
                } else {
                    others.forEach { target ->
                        GhostBtn(target.name, {
                            daftar.move(ch, target.id)
                            moveChapterTarget = null
                        }, Modifier.fillMaxWidth(), icon = RkrIcon.Folder.vector())
                    }
                }
                GhostBtn("Batal", { moveChapterTarget = null }, Modifier.fillMaxWidth().padding(top = 4.dp))
            }
        }
    }

    confirmDel?.let { ch ->
        AlertDialog(
            onDismissRequest = { confirmDel = null },
            containerColor   = AppBgCard,
            shape            = RoundedCornerShape(Radius.dialog),
            icon             = { Icon(RkrIcon.Delete.vector(), null, tint = Danger) },
            title            = { Text("Hapus Bagian?", color = AppText, fontWeight = FontWeight.Bold) },
            text             = { Text("\"${ch.name}\" beserta semua catatan, ringkasan, dan mind map di dalamnya akan dihapus permanen.", color = AppTextMuted, lineHeight = 20.sp) },
            confirmButton    = { TextButton(onClick = { daftar.delete(ch.id); confirmDel = null }) { Text("Hapus", color = AppDanger, fontWeight = FontWeight.Bold) } },
            dismissButton    = { TextButton(onClick = { confirmDel = null }) { Text("Batal", color = AppTextMuted) } }
        )
    }
}

// ── Aksi menu kartu Bab. [DIGABUNG, audit duplikasi 2 Okt] Dulu daftar aksi + fungsi ekspor bab ditulis
// dua kali persis sama di ChapterCardGrid dan ChapterRow (grid vs daftar). Sekarang satu sumber. ──
@Composable
private fun chapterMenuActions(ch: Chapter, menu: BabMenuActions, onEdit: () -> Unit, onMove: () -> Unit, onDelete: () -> Unit): List<CardMenuAction> {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    return listOf(
        CardMenuAction("Edit", RkrIcon.Edit.vector(), onClick = onEdit),
        CardMenuAction("Duplikat", RkrIcon.Copy.vector(), onClick = { menu.duplicate(ch) }),
        CardMenuAction("Pindahkan", RkrIcon.FolderMove.vector(), onClick = onMove),
        CardMenuAction("Ekspor Bagian", RkrIcon.Share.vector(), onClick = {
            launchExportShare(scope, ctx, "application/json", "Ekspor Bagian", "Gagal ekspor bagian.") { menu.buildExportFile(ch.id) }
        }),
        // [BARU, 27 Nov] Lihat catatan di workspaceMenuActions (WorkspaceListScreen.kt).
        CardMenuAction(if (ch.favorited) "Hapus dari Favorit" else "Tambah ke Favorit", RkrIcon.Favorite.vector(), onClick = { menu.toggleFavorite(ch) }),
        CardMenuAction("Hapus", RkrIcon.Delete.vector(), danger = true, onClick = onDelete)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChapterCardGrid(ch: Chapter, idx: Int, menu: BabMenuActions, onClick: () -> Unit, onEdit: () -> Unit, onMove: () -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }


    // Samain gaya sama kartu Ruang Kerja di Beranda: TANPA fill/background, tapi dikasih
    // outline 1dp tipis biar tetep ada batas antar tile bab. Angka bab TETAP tanpa kotak
    // latar (teks polos). Ukuran font disamain persis sama ChapterRow (list) di bawah
    // biar "ukurannya konsisten" walau tampilannya grid vs list.
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .border(1.dp, AppBorder.copy(alpha = 0.5f), RoundedCornerShape(Radius.card))
            .combinedClickable(onClick = onClick, onLongClick = { menuExpanded = true })
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Text("$idx", color = AppTextMuted, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            CardOverflowMenu(
                expanded = menuExpanded,
                onExpandedChange = { menuExpanded = it },
                actions = chapterMenuActions(ch, menu, onEdit, onMove, onDelete)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(ch.name, color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        if (ch.description.isNotBlank()) {
            Text(ch.description, color = AppTextMuted, fontSize = 12.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
        }
        if (ch.summary != null) {
            Row(Modifier.padding(top = 6.dp)) {
                Pill("Ringkasan", AppSuccess, RkrIcon.Success.vector())
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChapterRow(ch: Chapter, idx: Int, menu: BabMenuActions, onClick: () -> Unit, onEdit: () -> Unit, onMove: () -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }


    // TANPA AppCard & TANPA kotak latar di angka, tapi dikasih garis pembatas tipis di
    // bawah tiap baris (sama kayak ChapterRow-nya Ruang Kerja) — polos total ternyata bikin
    // batas antar bab nggak kerasa, apalagi di mode terang. Panah ">" di ujung kanan DIHAPUS
    // — titik tiga (CardOverflowMenu) udah cukup jadi satu-satunya affordance.
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = { menuExpanded = true })
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) {
                Text("$idx", color = AppTextMuted, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Column(Modifier.weight(1f)) {
                Text(ch.name, color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                if (ch.description.isNotBlank()) Text(ch.description, color = AppTextMuted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
                if (ch.summary != null) {
                    Row(Modifier.padding(top = 6.dp)) {
                        Pill("Ringkasan", AppSuccess, RkrIcon.Success.vector())
                    }
                }
            }
            CardOverflowMenu(
                expanded = menuExpanded,
                onExpandedChange = { menuExpanded = it },
                actions = chapterMenuActions(ch, menu, onEdit, onMove, onDelete)
            )
        }
        HorizontalDivider(color = AppBorder.copy(alpha = 0.5f))
    }
}

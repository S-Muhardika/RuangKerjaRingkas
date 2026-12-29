package com.ruangkerja.companion.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.editor.core.Block
import com.ruangkerja.companion.editor.controller.BlockManager
import com.ruangkerja.companion.editor.controller.CommandDispatcher
import com.ruangkerja.companion.editor.controller.HistoryManager
import com.ruangkerja.companion.editor.controller.parseBlocks
import com.ruangkerja.companion.editor.controller.blocksToText
import com.ruangkerja.companion.editor.controller.normalizeBlocks
import com.ruangkerja.companion.editor.core.LOCAL_IMAGE_LINE
import com.ruangkerja.companion.editor.controller.AI_ACTION_MAX_CHARS
import com.ruangkerja.companion.editor.controller.AI_ACTION_TOTAL_MAX_CHARS
import com.ruangkerja.companion.editor.controller.AiPiece
import com.ruangkerja.companion.editor.controller.splitForAi
import com.ruangkerja.companion.editor.controller.stripLinksForAi
import com.ruangkerja.companion.editor.controller.focusedAiSource
import com.ruangkerja.companion.editor.controller.writeAiResultToBlock
import com.ruangkerja.companion.editor.controller.aiResultFailsValidation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.ruangkerja.companion.ui.assets.*

// [PECAH, 4 Des — audit SOLID SRP, langkah 1] Berkas ini dulu 721 baris. Kini hanya merakit layar editor
// (judul, undo/redo, simpan otomatis, aksi AI, pemilih gambar). Daftar blok pindah ke EditorBlockList.kt,
// toolbar dan penurunan status format ke EditorToolbar.kt. Perilaku tidak berubah.

// ── Model blok — dokumen dipecah jadi urutan blok Teks & Tabel. Tabel SELALU
// tampil sebagai grid asli langsung di alur dokumen. Teks sekarang pakai Compose
// Rich Editor (RichTextState) — WYSIWYG beneran (com.mohamedrejeb.richeditor),
// bukan lagi markdown mentah yang syntax-nya disembunyiin doang secara visual.
//
// GANTI ARSITEKTUR BESAR dari versi sebelumnya — beberapa catatan penting:
// 1. DEPENDENCY BARU wajib ditambahin manual ke build.gradle (nggak ada di zip ini):
//      implementation("com.mohamedrejeb.richeditor:richeditor-compose:1.0.0")
// 2. Tabel TETAP hybrid pakai kode custom (TableGrid di TableEditor.kt) — library-nya nggak
//    punya dukungan tabel bawaan, jadi bagian ini nggak disentuh sama sekali.
// 3. Checklist toolbar masih DIBUANG — nggak ketemu API resmi buat itu di dokumentasi
//    library-nya, dari pada nebak nama method yang mungkin nggak ada. Blockquote ("Kotak
//    Contoh") SEBALIKNYA udah ditambahin lagi di v54 — bukan lewat API library (nggak ada),
//    tapi blok terpisah custom yang nyimpen prefix "> " manual, pola sama kayak tabel.
// 4. Aksi AI sekarang kerja di LEVEL SATU BLOK PENUH (toMarkdown/setMarkdown),
//    bukan lagi bisa pilih sebagian teks doang — soalnya posisi seleksi
//    (state.selection) itu di ruang teks-hasil-render, sedangkan markdown mentah
//    beda panjang karena ada syntax char; nggak ada API confirmed buat translate
//    antara dua ruang itu, jadi disederhanain ke seluruh isi blok biar aman.
// 5. Insert tabel sekarang nambah blok BARU setelah blok yang lagi fokus (bukan
//    motong persis di posisi kursor kayak sebelumnya) — alasan sama kayak no.4.
// 6. Insert gambar nempel di AKHIR blok yang fokus, bukan presisi di kursor.
// 7. Undo/redo BALIK LAGI, tapi sekarang HYBRID CUSTOM (persis kayak tabel) — bukan pakai
//    RichTextState bawaan (state.undo()/state.redo() TIDAK ADA, konfirmasi gagal compile
//    "Unresolved reference" di rc13). Nyimpen snapshot markdown seluruh dokumen sendiri
//    (undoStack/redoStack di dalam Composable), restore-nya lewat parseBlocks ulang. Histori-nya
//    jadi SATU gabungan se-dokumen (bukan per-blok) — lihat blok kode di dekat "liveText".
// 8. Toolbar disatuin jadi SATU baris aja (nggak ada lagi mode "lagi nyeleksi"
//    vs "normal" yang gonta-ganti) — lebih simpel & nggak butuh deteksi seleksi.
//
// GANTI KOMPONEN di v62: dari RichTextEditor (material3) ke BasicRichTextEditor —
// dugaan kuat RichTextEditor punya default background terisi ngikutin konvensi TextField
// Material3 (beda sama OutlinedTextField/BasicTextField yang transparan), itu penyebab
// Kotak Contoh kelihatan kayak kotak terpisah walau nggak ada background eksplisit yang
// ditambahin sendiri. BasicRichTextEditor CONFIRMED ada (kelihatan di riwayat rilis
// library-nya — "Expose BasicRichTextEditor"), tapi:
//   - Path package-nya (com.mohamedrejeb.richeditor.ui.BasicRichTextEditor, tanpa
//     .material3) itu inferensi dari konvensi library, bukan liat langsung di source.
//   - Parameter `placeholder` KEMUNGKINAN nggak ada di versi Basic ini (beda sama
//     BasicTextField Compose yang juga nggak punya placeholder bawaan) — makanya
//     placeholder Block.Text diganti Box overlay manual baca liveText, dan placeholder
//     Block.Quote dibuang aja (udah pre-fill "Contoh: " pas disisipkan, jadi jarang beneran
//     butuh state kosong).
//   - `textStyle` kemungkinan besar tetap ada (BasicTextField Compose juga punya ini).
//
// GANTI BESAR di v65: Heading ("Judul"/"Subjudul") sebelumnya diterapin lewat
// toggleSpanStyle(fontSize=X, fontWeight=Bold) doang — ini CUMA ngebesarin & nebelin teks,
// TANPA penanda semantik apa pun. Efeknya: kelihatan kayak heading pas ngedit, tapi pas
// disimpen (toMarkdown) nggak keluar sebagai "#"/"##", cuma jadi teks tebal biasa — hilang
// pas dibuka lagi di penampil. Ketemu akar & solusinya langsung dari dokumentasi RESMI
// (https://mohamedrejeb.github.io/compose-rich-editor/headings/, bukan tebakan lagi):
// library-nya PUNYA API heading khusus (`HeadingStyle` enum: Normal/H1..H6,
// `state.setHeadingStyle(HeadingStyle.H2)`, `state.currentHeadingStyle`) yang CONFIRMED
// round-trip lossless ke "#"/"##" markdown standar — dokumentasinya bahkan eksplisit bilang
// pendekatan SpanStyle lama itu "breaks the moment a user applies partial formatting",
// persis masalah yang kejadian. Sekarang "Judul" → HeadingStyle.H1, "Subjudul" → H2.
// Block & newId() PINDAH ke editor/core/Block.kt (Fase 1 migrasi arsitektur "jalan tengah" —
// compose-rich-editor TETAP dipakai apa adanya sebagai Layer 1, gak di-fork; Block jadi bagian
// Layer 2 "RKR Editor Engine"). Diimport di atas — bentuk & isi persis sama, murni pindah lokasi.

// isTableRow/isTableSeparator/isQuoteLine/stripQuotePrefix/addQuotePrefix/textBlock/quoteBlock/
// parseBlocks/blocksToText PINDAH ke editor/controller/BlockManager.kt (Fase 1 lanjutan —
// pindahan murni, gak ubah logic). Diimport di atas.

// ── [DIHAPUS, tahap 4 dead-code] Slash command ("/"): enum SlashCommand, commitSlashCommand(),
// SlashCommandMenu, CaretPopupPositionProvider, dan konstanta SLASH_TRIGGER_ID (editor/core/Block.kt).
// Terverifikasi tidak ada pemanggilnya, dan tidak ada satu pun registerTrigger("slash") di kode
// aktif — sejak mesin editor pindah ke EditText native, deteksi "/" memang tidak ada (lihat
// catatan di atas BlockManager.kt), jadi menu ini mustahil muncul. Kalau fitur ini mau dibangun
// ulang, mulai dari deteksi "/" di blok Text native; versi lama (berbasis Trigger RichTextState)
// ada di companion-v2.2.3-20260930.zip. ──

/**
 * Editor materi WYSIWYG — pakai Compose Rich Editor (com.mohamedrejeb.richeditor), lihat
 * catatan lengkap di komentar atas file soal dependency baru & batasan hasil migrasi.
 *
 * Auto-save didebounce 800ms, selalu jalan tanpa toggle, plus ikon Simpan manual di header.
 *
 * @param onClose dipanggil saat user tap panah kembali di header (satu-satunya jalur keluar —
 *        selalu save dulu sebelum nutup).
 * @param onPickImage suspend function yang nyalin gambar terpilih ke storage lokal app dan
 *        balikin path absolut buat disisipkan ke Markdown.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotebookEditor(
    initialTitle: String,
    initialContent: String,
    onSave: (title: String, content: String) -> Unit,
    onClose: () -> Unit,
    onPickImage: suspend (Uri) -> String?,
    onAIAction: (suspend (action: String, text: String) -> String?)? = null,
    // [BARU, 15 Des] true = materi dibuka dalam mode baca (tampilan rapi, tanpa papan ketik); ikon pensil di header pindah ke mode edit.
    startInReadMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(initialTitle) }
    var readMode by remember { mutableStateOf(startInReadMode) }
    // Selalu ada tempat mengetik di sekitar tabel/kotak contoh/gambar, dan di akhir dokumen (lihat normalizeBlocks).
    val blocks = remember { parseBlocks(initialContent).toMutableStateList().also { normalizeBlocks(it) } }
    var liveText by remember { mutableStateOf(blocksToText(blocks)) }
    // [BARU, 15 Des] Isi yang TERAKHIR tersimpan. Dulu autosave menyimpan tanpa membandingkan, sehingga cukup membuka
    // materi (tanpa mengetik apa pun) sudah menaikkan updatedAt, memicu sinkron, dan mengirim ulang teks untuk indeks
    // pencarian. Kini simpan hanya jika judul atau isi benar-benar berbeda dari yang tersimpan.
    var lastSavedText by remember { mutableStateOf(liveText) }
    var lastSavedTitle by remember { mutableStateOf(initialTitle) }
    val focusedBlockIndexState = remember { mutableIntStateOf((blocks.size - 1).coerceAtLeast(0)) }
    var focusedBlockIndex by focusedBlockIndexState
    val blockManager = remember { BlockManager(blocks, focusedBlockIndexState) }
    val dispatcher = remember { CommandDispatcher(blockManager) }
    // [FIX5] Token kepisah dari focusedBlockIndex — masalahnya: onFocusBlock (lihat di bawah)
    // dulu cuma `focusedBlockIndex = idx`. Kalau idx-nya SAMA kayak yang lagi kesimpen (kasus
    // paling umum: dokumen isi 1 blok, atau tap-area-kosong nunjuk balik ke blok yang emang
    // udah "focused" secara logika walau IME-nya lagi ketutup manual), Compose nganggep NILAI
    // GAK BERUBAH — apapun yang harusnya bereaksi ke situ (LaunchedEffect(isFocused) di Quote,
    // atau NativeTextField yang baca shouldHaveFocus) gak pernah keulang, keyboard gak pernah
    // nongol lagi. focusRequestSeq SELALU naik tiap ada PERMINTAAN fokus baru (baik dari tap
    // area kosong maupun dari blok lain yang di-tap langsung), dialirin ke EditorBlockList buat
    // dipakai sebagai token pembeda "ini permintaan BARU" di NativeTextField/Quote's effect.
    val focusRequestSeq = remember { mutableIntStateOf(0) }

    var savedTick by remember { mutableStateOf(false) }
    var aiLoading by remember { mutableStateOf(false) }
    var aiProgress by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    // Baris gambar (alamat berkas) tidak ikut dihitung sebagai tulisan.
    val writtenText = remember(liveText) { liveText.lineSequence().filterNot { LOCAL_IMAGE_LINE.matches(it.trim()) }.joinToString("\n") }
    val wordCount = remember(writtenText) { writtenText.trim().let { t -> if (t.isBlank()) 0 else t.split(Regex("\\s+")).size } }
    val charCount = writtenText.length

    // ── Undo/redo HYBRID custom — dibangun sendiri di luar library (persis kayak tabel),
    // biar nggak gantung ke API RichTextState yang nggak ketemu buktinya. Nyimpen snapshot
    // markdown SELURUH DOKUMEN (gabungan semua blok, bukan per-blok). Restore-nya parseBlocks
    // ulang dari snapshot itu. Stack bookkeeping-nya di HistoryManager (Fase 3). ──
    val historyManager = remember { HistoryManager() }
    var suppressHistoryPush by remember { mutableStateOf(false) }
    fun restoreSnapshot(snapshot: String) {
        suppressHistoryPush = true
        val fresh = parseBlocks(snapshot)
        // Sebelumnya selalu lompat ke blok TERAKHIR abis undo/redo (makanya kerasa "geser-geser"
        // — posisi baca/scroll ketarik ke bawah tiap kali). Sekarang dipertahanin di INDEX yang
        // sama (di-clamp biar tetep valid), jadi nggak lompat kalau lagi ngedit di tengah dokumen.
        val keepIndex = focusedBlockIndex
        blocks.clear()
        blocks.addAll(fresh)
        normalizeBlocks(blocks)
        focusedBlockIndex = keepIndex.coerceIn(0, blocks.size - 1)
        liveText = snapshot
    }
    fun performUndo() {
        val snap = historyManager.undo() ?: return
        restoreSnapshot(snap)
    }
    fun performRedo() {
        val snap = historyManager.redo() ?: return
        restoreSnapshot(snap)
    }

    /** @return true jika ada yang disimpan (judul atau isi berbeda dari yang tersimpan terakhir). */
    fun doSave(): Boolean {
        val now = blocksToText(blocks)
        if (now == lastSavedText && title == lastSavedTitle) return false
        liveText = now
        onSave(title, now)
        lastSavedText = now
        lastSavedTitle = title
        return true
    }

    val view = LocalView.current
    fun enterReadMode() {
        liveText = blocksToText(blocks)
        (ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(view.windowToken, 0)
        readMode = true
    }

    // ── PENTING: sebelumnya pakai derivedStateOf { blocksToText(blocks) } buat ngedeteksi
    // perubahan, TERNYATA nggak ke-trigger pas ngetik di RichTextEditor (undo/redo & auto-save
    // jadi mandek — dilaporkan langsung dari device). Kemungkinan besar RichTextState (state
    // punya library luar) nggak nge-propagate lewat derivedStateOf kalau cuma dibaca via
    // .toMarkdown() dari luar. Diganti total ke POLLING manual tiap 300ms yang baca
    // blocksToText(blocks) langsung — nggak gantung asumsi reactivity Compose ke state
    // punya library lain. wordCount/charCount/auto-save/histori-undo semua dari SATU sumber
    // (liveText, `mutableStateOf<String>` biasa yang dijamin reaktif) di loop ini. ──
    LaunchedEffect(Unit) {
        historyManager.seed(liveText)
        var lastSeen = liveText
        var lastSeenTitle = title
        var stableTicks = 0
        while (true) {
            delay(300)
            val now = blocksToText(blocks)
            liveText = now
            val nowTitle = title
            if (now == lastSeen && nowTitle == lastSeenTitle) {
                stableTicks++
            } else {
                stableTicks = 0
                lastSeen = now
                lastSeenTitle = nowTitle
            }
            if (stableTicks == 2) {
                if (!suppressHistoryPush) historyManager.pushIfChanged(now)
                suppressHistoryPush = false
                if (doSave()) {
                    savedTick = true
                    delay(1000)
                    savedTick = false
                }
            }
        }
    }

    // richState/focusedTextBlock/defaultTableRows/insertTableAtCursor/insertQuoteAtCursor/
    // removeTableBlock/removeQuoteBlock PINDAH ke BlockManager (Fase 1) — diakses lewat
    // blockManager.xxx() di bawah, pindahan murni gak ubah logic sama sekali.

    // ── Aksi AI di SELURUH ISI blok yang fokus — dua jalur (Text=NativeTextState/
    // Quote=RichTextState), API baca/tulis teksnya beda nama (.text vs .toMarkdown()).
    // [PECAH, 23 Nov — Kelompok B audit SOLID, item #2] Logic baca-teks-fokus/tulis-balik
    // pindah ke focusedBlockSourceText()/writeAiResultToBlock() (editor/controller/
    // EditorAiImageActions.kt, baru) — di sini TINGGAL wiring Compose (aiLoading/Toast/
    // scope.launch), nol ubahan perilaku. ──
    fun applyAIAction(action: String) {
        if (onAIAction == null || aiLoading) return
        val source = focusedAiSource(blockManager, action) ?: return
        // [UBAH, 21 Des — v2.2.144] Teks lebih panjang dari satu permintaan (AI_ACTION_MAX_CHARS) dipecah per bagian dan
        // diproses berurutan; hanya teks di atas AI_ACTION_TOTAL_MAX_CHARS yang ditolak (bukan dipotong diam-diam).
        // "Lanjutkan" selalu satu permintaan (konteks sudah dibatasi di focusedAiSource).
        // [UBAH, 21 Des — v2.2.146] Alamat tautan/gambar markdown dibuang dari bahan yang dikirim (label tetap): teks impor web
        // bisa 2x lebih panjang karena alamat saja. Teks di editor tidak diubah sampai hasil AI diterapkan.
        val prepared = stripLinksForAi(source.text)
        if (prepared.isBlank()) return
        if (action != "continue" && prepared.length > AI_ACTION_TOTAL_MAX_CHARS) {
            Toast.makeText(ctx, "Teks terlalu panjang untuk AI (${prepared.length} karakter). Tandai bagian teks maksimal $AI_ACTION_TOTAL_MAX_CHARS karakter, lalu pilih aksi AI.", Toast.LENGTH_LONG).show()
            return
        }
        val pieces = if (action == "continue") listOf(AiPiece(prepared, "")) else splitForAi(prepared, AI_ACTION_MAX_CHARS)
        if (pieces.isEmpty()) return
        if (pieces.size > 1) {
            Toast.makeText(ctx, "Teks panjang, diproses dalam ${pieces.size} bagian. Harap tunggu.", Toast.LENGTH_SHORT).show()
        }
        aiLoading = true
        aiProgress = ""
        scope.launch {
            // [FIX] Dulu kegagalan AI = hasil null = tidak ada umpan balik sama sekali. Sekarang
            // pesan kegagalannya (koneksi / server / API) tampil lewat Toast.
            var failure: String? = null
            var result: String? = null
            try {
                val parts = ArrayList<String>(pieces.size)
                for ((index, piece) in pieces.withIndex()) {
                    if (pieces.size > 1) aiProgress = "(${index + 1}/${pieces.size})"
                    val part = onAIAction(action, piece.text)
                    if (part.isNullOrBlank()) {
                        failure = if (pieces.size > 1) "AI tidak mengembalikan teks untuk bagian ${index + 1} dari ${pieces.size}. Tidak ada yang diubah." else null
                        parts.clear()
                        break
                    }
                    parts.add(part)
                }
                if (parts.size == pieces.size) {
                    // Satu bagian: hasil dipakai apa adanya (perilaku lama). Beberapa bagian: tiap hasil dirapikan
                    // ujungnya lalu disambung dengan pemisah asli (paragraf/baris) dari teks sumber.
                    result = if (pieces.size == 1) parts[0] else buildString {
                        for ((index, part) in parts.withIndex()) append(part.trim()).append(pieces[index].trailing)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                aiLoading = false
                aiProgress = ""
                throw e
            } catch (e: Exception) {
                failure = if (pieces.size > 1) "${e.message ?: "AI tidak dapat memproses teks ini."} Tidak ada yang diubah." else (e.message ?: "AI tidak dapat memproses teks ini. Coba lagi.")
                result = null
            }
            aiLoading = false
            aiProgress = ""
            if (result.isNullOrBlank()) {
                Toast.makeText(ctx, failure ?: "AI tidak mengembalikan teks. Coba lagi.", Toast.LENGTH_LONG).show()
            } else if (aiResultFailsValidation(action, prepared, result)) {
                // [BARU, 22 Des — guard validasi hasil, temuan audit TINGGI T1] "rewrite"/"improve"/"tone"
                // WAJIB mempertahankan panjang & angka teks asli (lihat AiResultValidation.kt) — kalau model
                // melanggar ini (menyusut drastis dan/atau kehilangan angka), hasil DITOLAK di sini, bukan
                // diam-diam diterapkan seperti sebelumnya.
                Toast.makeText(ctx, "Hasil AI tampak kehilangan banyak isi atau angka dari teks asli, tidak diterapkan. Coba lagi.", Toast.LENGTH_LONG).show()
            } else {
                // Blok asal bisa sudah diganti (sisip tabel/gambar atau urungkan selama AI bekerja).
                if (blocks.none { it === source.block } || !writeAiResultToBlock(source, action, result)) {
                    Toast.makeText(ctx, "Teks berubah selama AI bekerja, hasil tidak diterapkan. Coba lagi.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // [UBAH, v2.2.164] Foto dari galeri atau kamera disisipkan sebagai blok gambar di posisi kursor.
    fun addImage(uri: Uri) {
        scope.launch {
            val path = onPickImage(uri)
            if (path != null) blockManager.insertImageAtCursor(path)
            else Toast.makeText(ctx, "Gambar tidak dapat dibaca.", Toast.LENGTH_SHORT).show()
        }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) addImage(uri)
    }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (ok && uri != null) addImage(Uri.parse(uri))
    }
    fun launchCamera() {
        try {
            val uri = com.ruangkerja.companion.ocr.createCaptureUri(ctx)
            pendingCameraUri = uri.toString()
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(ctx, "Kamera tidak dapat dibuka.", Toast.LENGTH_SHORT).show()
        }
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera() else Toast.makeText(ctx, "Izin kamera diperlukan.", Toast.LENGTH_SHORT).show()
    }
    fun takePhoto() {
        doSave()
        val permission = android.Manifest.permission.CAMERA
        val granted = androidx.core.content.ContextCompat.checkSelfPermission(ctx, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else cameraPermission.launch(permission)
    }

    // ── PENTING (v84, fix cursor/seleksi berat): dua callback ini di-`remember` EKSPLISIT
    // (bukan lambda inline biasa) supaya referensinya STABIL lintas recomposition — biar
    // EditorBlockList(...) di bawah bisa di-SKIP Compose pas cuma status toolbar yang berubah
    // (currentSpanStyle/currentHeadingStyle/dst, baca di bawah). Kalau lambda-nya dibiarin
    // dibikin ulang tiap recomposition, EditorBlockList bakal keanggep "parameternya beda"
    // tiap kali walau isinya sama persis — parameter lain (blocks/blockManager) SUDAH stabil
    // dengan sendirinya (SnapshotStateList & class biasa yang di-remember sekali), cuma dua
    // lambda closure ini yang butuh dijamin manual. ──
    val onFocusBlock = remember { { idx: Int -> focusedBlockIndex = idx; focusRequestSeq.intValue += 1 } }

    Column(modifier.fillMaxSize().background(AppBg).windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom).union(WindowInsets.ime))) {
        // ── Header: AppHeader yang sama kayak semua layar lain. Judulnya SEKARANG ikut judul
        // materi yang lagi diketik (live), bukan label generik "Editor Materi" lagi — jadi
        // header nunjukin materi APA yang lagi dibuka, bukan sekadar nama layarnya. Fallback
        // "Tanpa Judul" pas masih kosong (dokumen baru), niru pola umum app catatan lain.
        // Undo/Redo balik lagi di sini, sekarang manggil performUndo/performRedo custom
        // (lihat catatan di atas file) — bukan lagi state.undo()/redo() yang nggak ada. ──
        // ── Header: AppHeader yang sama kayak semua layar lain. Judul SEKARANG diketik
        // LANGSUNG di sini (titleContent) — field besar terpisah yang dulu ada di badan
        // halaman (di bawah toolbar) UDAH DIBUANG, ini satu-satunya tempat edit judul.
        // Style disamain kayak Text() default AppHeader (18sp SemiBold) biar konsisten sama
        // header layar lain, bukan sebesar 21sp/Bold yang dulu (itu ukuran buat konteks
        // badan halaman, kegedean buat baris header yang sempit). ──
        AppHeader(
            title = title.ifBlank { "Tanpa Judul" },
            onBack = { doSave(); onClose() },
            titleContent = if (readMode) null else ({
                BasicTextField(
                    value = title, onValueChange = { v -> title = v },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Words),
                    cursorBrush = SolidColor(AppAccent), singleLine = true,
                    decorationBox = { inner ->
                        if (title.isEmpty()) Text("Tanpa Judul", color = AppTextDim, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        inner()
                    }
                )
            })
        ) {
            if (readMode) {
                IconButton(onClick = { readMode = false }, modifier = Modifier.size(48.dp)) {
                    Icon(RkrIcon.Edit.vector(), "Edit", tint = AppAccent, modifier = Modifier.size(19.dp))
                }
            } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = { enterReadMode() }, modifier = Modifier.size(40.dp)) {
                    Icon(RkrIcon.Eye.vector(), "Mode baca", tint = AppTextMuted, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = { performUndo() }, enabled = historyManager.canUndo, modifier = Modifier.size(40.dp)) {
                    Icon(RkrIcon.Undo.vector(), "Urungkan", tint = if (historyManager.canUndo) AppTextMuted else AppTextDim, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = { performRedo() }, enabled = historyManager.canRedo, modifier = Modifier.size(40.dp)) {
                    Icon(RkrIcon.Redo.vector(), "Ulangi", tint = if (historyManager.canRedo) AppTextMuted else AppTextDim, modifier = Modifier.size(16.dp))
                }
                Box(Modifier.width(1.dp).height(18.dp).background(AppBorder))
                IconButton(onClick = { doSave(); Toast.makeText(ctx, "Tersimpan", Toast.LENGTH_SHORT).show() }, modifier = Modifier.size(40.dp)) {
                    Icon(RkrIcon.Save.vector(), "Simpan", tint = AppAccent, modifier = Modifier.size(17.dp))
                }
            }
        }

        // ── Toolbar format. Status format diturunkan di sini (dibaca LANGSUNG tiap recomposition,
        // lihat toolbarFormatStateOf di EditorToolbar.kt) dan digambar oleh EditorToolbar. [PECAH, 4 Des — SRP] ──
        val runAiMenuAction: (String) -> Unit = { action -> applyAIAction(action) }
        if (!readMode) {
            EditorToolbar(
                format = toolbarFormatStateOf(blockManager.focusedBlock()),
                onCommand = { command -> dispatcher.dispatch(command) },
                onPickImage = { doSave(); imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onTakePhoto = { takePhoto() },
                onAiAction = if (onAIAction != null) runAiMenuAction else null
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(AppBorder))
        }

        // ── Konten — nggak pakai card lagi, langsung nempel di background halaman ──
        Column(Modifier.weight(1f).fillMaxWidth()) {
            // ── v84: loop blok DIPINDAH ke composable terpisah EditorBlockList (berkas EditorBlockList.kt, bukan di
            // sini) — lihat komentar panjang di deket onFocusBlock/onCommitSlash di
            // atas buat alasannya. Parameter di bawah ini SENGAJA cuma yang beneran dibutuhin
            // isinya (bukan seluruh state NotebookEditor), biar Compose bisa nge-skip manggil
            // ulang seluruh isi EditorBlockList pas activeState.currentSpanStyle/dst di toolbar
            // (bawah dikit dari sini, atas file) berubah tiap drag seleksi. ──
            if (readMode) {
                // [BARU, 15 Des] Mode baca: isi dirender rapi oleh MarkdownText (judul, daftar, tabel, kutipan, gambar),
                // tanpa kolom ketik sehingga papan ketik tidak muncul. Blok editor tetap hidup di memori, jadi kembali ke
                // mode edit tidak kehilangan apa pun.
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    if (liveText.isBlank()) {
                        Text("Catatan ini masih kosong. Ketuk ikon pensil untuk mulai menulis.", color = AppTextDim, fontSize = 13.sp, lineHeight = 20.sp)
                    } else {
                        // Tekan lama untuk memilih dan menyalin teks.
                        SelectionContainer { MarkdownText(liveText) }
                    }
                    Spacer(Modifier.height(48.dp))
                }
            } else EditorBlockList(
                blocks = blocks,
                focusedBlockIndex = focusedBlockIndex,
                onFocusBlock = onFocusBlock,
                focusRequestSeq = focusRequestSeq.intValue,
                blockManager = blockManager,
                liveText = liveText,
                aiLoading = aiLoading,
                savedTick = savedTick,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                aiProgress = aiProgress
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(AppBorder))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$wordCount kata", color = AppTextMuted, fontSize = 12.sp)
                Text("$charCount karakter", color = AppTextMuted, fontSize = 12.sp)
            }
        }
    }
}

package com.ruangkerja.companion.ui.components

import com.ruangkerja.companion.util.userMessage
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotebookEditor(
    initialTitle: String,
    initialContent: String,
    onSave: (title: String, content: String) -> Unit,
    onClose: () -> Unit,
    onPickImage: suspend (Uri) -> String?,
    onAIAction: (suspend (action: String, text: String) -> String?)? = null,
    startInReadMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(initialTitle) }
    var readMode by remember { mutableStateOf(startInReadMode) }
    val blocks = remember { parseBlocks(initialContent).toMutableStateList().also { normalizeBlocks(it) } }
    var liveText by remember { mutableStateOf(blocksToText(blocks)) }
    var lastSavedText by remember { mutableStateOf(liveText) }
    var lastSavedTitle by remember { mutableStateOf(initialTitle) }
    val focusedBlockIndexState = remember { mutableIntStateOf((blocks.size - 1).coerceAtLeast(0)) }
    var focusedBlockIndex by focusedBlockIndexState
    val blockManager = remember { BlockManager(blocks, focusedBlockIndexState) }
    val dispatcher = remember { CommandDispatcher(blockManager) }
    val focusRequestSeq = remember { mutableIntStateOf(0) }

    var savedTick by remember { mutableStateOf(false) }
    var aiLoading by remember { mutableStateOf(false) }
    var aiProgress by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val writtenText = remember(liveText) { liveText.lineSequence().filterNot { LOCAL_IMAGE_LINE.matches(it.trim()) }.joinToString("\n") }
    val wordCount = remember(writtenText) { writtenText.trim().let { t -> if (t.isBlank()) 0 else t.split(Regex("\\s+")).size } }
    val charCount = writtenText.length

    val historyManager = remember { HistoryManager() }
    var suppressHistoryPush by remember { mutableStateOf(false) }
    fun restoreSnapshot(snapshot: String) {
        suppressHistoryPush = true
        val fresh = parseBlocks(snapshot)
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

    fun applyAIAction(action: String) {
        if (onAIAction == null || aiLoading) return
        val source = focusedAiSource(blockManager, action) ?: return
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
                    result = if (pieces.size == 1) parts[0] else buildString {
                        for ((index, part) in parts.withIndex()) append(part.trim()).append(pieces[index].trailing)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                aiLoading = false
                aiProgress = ""
                throw e
            } catch (e: Exception) {
                val reason = userMessage(e, "AI tidak dapat memproses teks ini. Coba lagi.")
                failure = if (pieces.size > 1) "$reason Tidak ada yang diubah." else reason
                result = null
            }
            aiLoading = false
            aiProgress = ""
            if (result.isNullOrBlank()) {
                Toast.makeText(ctx, failure ?: "AI tidak mengembalikan teks. Coba lagi.", Toast.LENGTH_LONG).show()
            } else if (aiResultFailsValidation(action, prepared, result)) {
                Toast.makeText(ctx, "Hasil AI tampak kehilangan banyak isi atau angka dari teks asli, tidak diterapkan. Coba lagi.", Toast.LENGTH_LONG).show()
            } else {
                if (blocks.none { it === source.block } || !writeAiResultToBlock(source, action, result)) {
                    Toast.makeText(ctx, "Teks berubah selama AI bekerja, hasil tidak diterapkan. Coba lagi.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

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

    val onFocusBlock = remember { { idx: Int -> focusedBlockIndex = idx; focusRequestSeq.intValue += 1 } }

    Column(modifier.fillMaxSize().background(AppBg).windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom).union(WindowInsets.ime))) {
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

        Column(Modifier.weight(1f).fillMaxWidth()) {
            if (readMode) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    if (liveText.isBlank()) {
                        Text("Catatan ini masih kosong. Ketuk ikon pensil untuk mulai menulis.", color = AppTextDim, fontSize = 13.sp, lineHeight = 20.sp)
                    } else {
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
                emptyNote = liveText.isBlank(),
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

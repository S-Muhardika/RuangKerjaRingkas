package com.ruangkerja.companion.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.data.db.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.plainCopyText
import kotlinx.coroutines.flow.StateFlow
import com.ruangkerja.companion.ui.assets.*

private fun thinkingLevelLabel(level: String?): String = when (level) {
    "low" -> "Thinking: Rendah"
    "medium" -> "Thinking: Sedang"
    "high" -> "Thinking: Tinggi"
    else -> "Thinking: Default"
}

@Composable
private fun rememberRevealedText(fullText: String, isStreaming: Boolean): String {
    if (!isStreaming) return fullText
    val revealed = remember { Animatable(0f) }
    LaunchedEffect(fullText) {
        val target = fullText.length.toFloat()
        if (target <= revealed.value) {
            revealed.snapTo(target)
        } else {
            val durasiMs = ((target - revealed.value) * 12).toInt().coerceIn(80, 1200)
            revealed.animateTo(target, tween(durationMillis = durasiMs, easing = LinearEasing))
        }
    }
    val count = revealed.value.toInt().coerceIn(0, fullText.length)
    return fullText.take(count)
}

internal class DiskusiUi(
    val messages: StateFlow<List<ChatMsg>>,
    val loading: StateFlow<Boolean>,
    val threads: StateFlow<List<ChatThread>>,
    val activeThreadId: StateFlow<String?>,
    val thinkingLevel: StateFlow<String?>,
    val onNewThread: () -> Unit,
    val onSelectThread: (String) -> Unit,
    val onDeleteThread: (String) -> Unit,
    val onSetThinkingLevel: (String?) -> Unit,
    val onCancel: () -> Unit,
    val onSend: (String, String, String?) -> Unit
)

@Composable
internal fun TabDiskusi(
    ch: Chapter,
    diskusi: DiskusiUi,
    notes: List<Material>,
    selectedNotes: Set<String>,
    onSelectNotes: (Set<String>) -> Unit,
    onShowTabs: (() -> Unit)?
) {
    val msgs by diskusi.messages.collectAsStateWithLifecycle()
    val loading by diskusi.loading.collectAsStateWithLifecycle()
    val threads by diskusi.threads.collectAsStateWithLifecycle()
    val activeThreadId by diskusi.activeThreadId.collectAsStateWithLifecycle()
    val thinkingLevel by diskusi.thinkingLevel.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(msgs.size) { if (msgs.isNotEmpty()) listState.animateScrollToItem(msgs.size - 1) }
    val streamingMsg = msgs.lastOrNull { it.status == "STREAMING" }
    val isNearBottom by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible >= info.totalItemsCount - 2
        }
    }
    LaunchedEffect(streamingMsg?.text?.length) {
        if (streamingMsg != null && isNearBottom) listState.animateScrollToItem(msgs.size - 1)
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        if (msgs.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp).emptyEntrance()) {
                    RkrIllustrationImage(RkrIllustration.EmptyChat, Modifier.size(150.dp, 120.dp))
                    Spacer(Modifier.height(14.dp))
                    Text("Tanyakan sesuatu tentang ${ch.name}", color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(4.dp))
                    if (ch.summary != null) Text("Ringkasan bagian digunakan sebagai konteks jawaban.", color = AppTextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                    else Text("Buat ringkasan terlebih dahulu untuk jawaban yang lebih kontekstual.", color = AppTextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            SelectionContainer(Modifier.weight(1f)) {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(Spacing.md), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(msgs, key = { it.id }) { msg ->
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val bubbleMaxWidth = maxWidth * 0.85f
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.role == "user") Arrangement.End else Arrangement.Start) {
                                Column(
                                    Modifier.widthIn(max = bubbleMaxWidth)
                                        .animateContentSize()
                                        .clip(if (msg.role == "user") RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp) else RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp))
                                        .background(if (msg.role == "user") AppAccent else AppBgMuted)
                                        .padding(Spacing.md)
                                ) {
                                    if (msg.role == "assistant") {
                                        val shown = rememberRevealedText(msg.text, msg.status == "STREAMING")
                                        MarkdownText(shown)
                                    } else {
                                        Text(msg.text, color = MaterialTheme.colorScheme.onPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                                    }
                                    if (msg.status == "STREAMING") {
                                        Spacer(Modifier.height(4.dp))
                                        CircularProgressIndicator(Modifier.size(10.dp), strokeWidth = 2.dp, color = AppAccent)
                                    } else if (msg.role == "assistant" && msg.text.isNotBlank()) {
                                        DisableSelection { CopyAnswerButton(msg.text) }
                                    }
                                }
                            }
                        }
                    }
                    if (loading && msgs.none { it.status == "STREAMING" }) {
                        item {
                            Row { Box(Modifier.clip(RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)).background(AppBgMuted).padding(Spacing.md)) { CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = AppAccent) } }
                        }
                    }
                }
            }
        }
        Composer(
            input = input,
            onInput = { input = it },
            loading = loading,
            onSend = { diskusi.onSend(input.trim(), ch.id, ch.summary); input = "" },
            onCancel = { diskusi.onCancel() },
            threads = threads,
            activeThreadId = activeThreadId,
            onNewThread = { diskusi.onNewThread() },
            onSelectThread = diskusi.onSelectThread,
            onDeleteThread = diskusi.onDeleteThread,
            thinkingLevel = thinkingLevel,
            onSetThinkingLevel = diskusi.onSetThinkingLevel,
            notes = notes,
            selectedNotes = selectedNotes,
            onSelectNotes = onSelectNotes,
            onShowTabs = onShowTabs
        )
    }
}

@Composable
private fun Composer(
    input: String,
    onInput: (String) -> Unit,
    loading: Boolean,
    onSend: () -> Unit,
    onCancel: () -> Unit,
    threads: List<ChatThread>,
    activeThreadId: String?,
    onNewThread: () -> Unit,
    onSelectThread: (String) -> Unit,
    onDeleteThread: (String) -> Unit,
    thinkingLevel: String?,
    onSetThinkingLevel: (String?) -> Unit,
    notes: List<Material>,
    selectedNotes: Set<String>,
    onSelectNotes: (Set<String>) -> Unit,
    onShowTabs: (() -> Unit)?
) {
    var showPlusMenu by remember { mutableStateOf(false) }
    var showThinkingMenu by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showNotePicker by remember { mutableStateOf(false) }
    val picked = notes.count { it.id in selectedNotes }
    val partial = picked in 1 until notes.size
    val shape = RoundedCornerShape(24.dp)

    if (showNotePicker) NotePickerDialog(notes, selectedNotes, onSelectNotes) { showNotePicker = false }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = 8.dp)
            .clip(shape).background(AppBgCard).border(1.dp, AppBorder, shape)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        BasicTextField(
            value = input,
            onValueChange = onInput,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            textStyle = TextStyle(color = AppText, fontSize = 15.sp, lineHeight = 21.sp),
            cursorBrush = SolidColor(AppAccent),
            maxLines = 5,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            decorationBox = { field ->
                if (input.isEmpty()) Text("Tulis pertanyaan…", color = AppTextDim, fontSize = 15.sp, lineHeight = 21.sp)
                field()
            }
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(onClick = { showPlusMenu = true }, modifier = Modifier.size(36.dp)) {
                    Icon(RkrIcon.Add.vector(), "Pilihan lain", tint = AppTextMuted, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(expanded = showPlusMenu, onDismissRequest = { showPlusMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (notes.size < 2) "Pilih catatan (perlu 2 catatan)" else "Pilih catatan") },
                        enabled = notes.size >= 2,
                        leadingIcon = { Icon(RkrIcon.ContentMateri.vector(), null, modifier = Modifier.size(16.dp)) },
                        onClick = { showPlusMenu = false; showNotePicker = true }
                    )
                    DropdownMenuItem(
                        text = { Text("Percakapan baru") },
                        leadingIcon = { Icon(RkrIcon.ContentDiskusi.vector(), null, modifier = Modifier.size(16.dp)) },
                        onClick = { showPlusMenu = false; onNewThread() }
                    )
                }
            }
            Box {
                IconButton(onClick = { showHistory = true }, modifier = Modifier.size(36.dp)) {
                    Icon(RkrIcon.Activity.vector(), "Riwayat percakapan", tint = AppTextMuted, modifier = Modifier.size(19.dp))
                }
                DropdownMenu(expanded = showHistory, onDismissRequest = { showHistory = false }, modifier = Modifier.widthIn(max = 280.dp).heightIn(max = 360.dp)) {
                    DropdownMenuItem(
                        text = { Text("+ Percakapan baru") },
                        onClick = { onNewThread(); showHistory = false }
                    )
                    if (threads.isNotEmpty()) HorizontalDivider()
                    threads.forEach { t ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    t.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (t.id == activeThreadId) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (t.id == activeThreadId) AppAccent else AppText
                                )
                            },
                            onClick = { onSelectThread(t.id); showHistory = false },
                            trailingIcon = {
                                IconButton(onClick = { onDeleteThread(t.id) }, modifier = Modifier.size(40.dp)) {
                                    Icon(RkrIcon.Delete.vector(), "Hapus percakapan", modifier = Modifier.size(15.dp), tint = AppTextDim)
                                }
                            }
                        )
                    }
                }
            }
            if (onShowTabs != null) {
                IconButton(onClick = onShowTabs, modifier = Modifier.size(36.dp)) {
                    Icon(RkrIcon.ChevronUp.vector(), "Tampilkan tab", tint = AppTextMuted, modifier = Modifier.size(19.dp))
                }
            }
            if (partial) {
                AssistChip(
                    onClick = { showNotePicker = true },
                    label = { Text("$picked", fontSize = 12.sp, maxLines = 1) },
                    leadingIcon = { Icon(RkrIcon.ContentMateri.vector(), null, modifier = Modifier.size(14.dp)) }
                )
            }
            Spacer(Modifier.weight(1f))
            Box {
                TextButton(onClick = { showThinkingMenu = true }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Icon(RkrIcon.Sparkles.vector(), null, tint = AppTextMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(thinkingLevelLabel(thinkingLevel).removePrefix("Thinking: "), color = AppTextMuted, fontSize = 13.sp)
                    Icon(RkrIcon.ChevronDown.vector(), null, tint = AppTextDim, modifier = Modifier.size(16.dp))
                }
                DropdownMenu(expanded = showThinkingMenu, onDismissRequest = { showThinkingMenu = false }) {
                    listOf(null, "low", "medium", "high").forEach { lvl ->
                        DropdownMenuItem(
                            text = { Text(thinkingLevelLabel(lvl)) },
                            onClick = { onSetThinkingLevel(lvl); showThinkingMenu = false },
                            trailingIcon = if (lvl == thinkingLevel) {
                                { Icon(RkrIcon.Check.vector(), null, modifier = Modifier.size(15.dp), tint = AppAccent) }
                            } else null
                        )
                    }
                    HorizontalDivider()
                    Text(
                        "Berlaku utk Gemini. Mode bawaan (tanpa API key sendiri): menyusul, menunggu update server.",
                        color = AppTextDim, fontSize = 12.sp, lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp).widthIn(max = 220.dp)
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            if (loading) {
                IconButton(onClick = onCancel, modifier = Modifier.size(40.dp).clip(CircleShape).background(AppBgMuted)) {
                    Icon(RkrIcon.Stop.vector(), "Hentikan", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                }
            } else {
                val ready = input.isNotBlank()
                IconButton(
                    onClick = { if (ready) onSend() },
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(if (ready) AppAccent else AppBgMuted)
                ) {
                    Icon(RkrIcon.Send.vector(), "Kirim", tint = if (ready) MaterialTheme.colorScheme.onPrimary else AppTextDim, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CopyAnswerButton(markdown: String) {
    val context = LocalContext.current
    TextButton(
        onClick = {
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("Jawaban", plainCopyText(markdown)))
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(context, "Disalin", Toast.LENGTH_SHORT).show()
        },
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Icon(RkrIcon.Copy.vector(), null, tint = AppTextMuted, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text("Salin", color = AppTextMuted, fontSize = 13.sp)
    }
}

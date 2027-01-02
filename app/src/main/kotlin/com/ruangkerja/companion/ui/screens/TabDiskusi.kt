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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
internal fun TabDiskusi(ch: Chapter, diskusi: DiskusiUi) {
    val msgs by diskusi.messages.collectAsStateWithLifecycle()
    val loading by diskusi.loading.collectAsStateWithLifecycle()
    val threads by diskusi.threads.collectAsStateWithLifecycle()
    val activeThreadId by diskusi.activeThreadId.collectAsStateWithLifecycle()
    val thinkingLevel by diskusi.thinkingLevel.collectAsStateWithLifecycle()
    var showHistory by remember { mutableStateOf(false) }
    var showThinkingMenu by remember { mutableStateOf(false) }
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
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                TextButton(onClick = { showHistory = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                    Icon(RkrIcon.Activity.vector(), null, modifier = Modifier.size(15.dp), tint = AppTextMuted)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        threads.find { it.id == activeThreadId }?.title ?: "Percakapan baru",
                        color = AppTextMuted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 130.dp)
                    )
                    Icon(RkrIcon.ChevronDown.vector(), null, modifier = Modifier.size(16.dp), tint = AppTextDim)
                }
                DropdownMenu(expanded = showHistory, onDismissRequest = { showHistory = false }) {
                    DropdownMenuItem(
                        text = { Text("+ Percakapan baru") },
                        onClick = { diskusi.onNewThread(); showHistory = false }
                    )
                    if (threads.isNotEmpty()) HorizontalDivider()
                    threads.forEach { t ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    t.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (t.id == activeThreadId) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            onClick = { diskusi.onSelectThread(t.id); showHistory = false },
                            trailingIcon = {
                                IconButton(onClick = { diskusi.onDeleteThread(t.id) }, modifier = Modifier.size(40.dp)) {
                                    Icon(RkrIcon.Delete.vector(), "Hapus percakapan", modifier = Modifier.size(15.dp), tint = AppTextDim)
                                }
                            }
                        )
                    }
                }
            }
            Box {
                AssistChip(
                    onClick = { showThinkingMenu = true },
                    label = { Text(thinkingLevelLabel(thinkingLevel), fontSize = 12.sp) },
                    leadingIcon = { Icon(RkrIcon.Sparkles.vector(), null, modifier = Modifier.size(14.dp)) }
                )
                DropdownMenu(expanded = showThinkingMenu, onDismissRequest = { showThinkingMenu = false }) {
                    listOf(null, "low", "medium", "high").forEach { lvl ->
                        DropdownMenuItem(
                            text = { Text(thinkingLevelLabel(lvl)) },
                            onClick = { diskusi.onSetThinkingLevel(lvl); showThinkingMenu = false },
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
        }
        HorizontalDivider(color = AppBorder)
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
            LazyColumn(state = listState, modifier = Modifier.weight(1f), contentPadding = PaddingValues(Spacing.md), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    SelectionContainer { MarkdownText(shown) }
                                } else {
                                    SelectionContainer { Text(msg.text, color = MaterialTheme.colorScheme.onPrimary, fontSize = 14.sp, lineHeight = 20.sp) }
                                }
                                if (msg.status == "STREAMING") {
                                    Spacer(Modifier.height(4.dp))
                                    CircularProgressIndicator(Modifier.size(10.dp), strokeWidth = 2.dp, color = AppAccent)
                                } else if (msg.role == "assistant" && msg.text.isNotBlank()) {
                                    CopyAnswerButton(msg.text)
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
        HorizontalDivider(color = AppBorder)
        Row(Modifier.fillMaxWidth().background(AppBg).padding(horizontal = Spacing.md, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AppInput(input, { input = it }, "Tulis pertanyaan…", modifier = Modifier.weight(1f), singleLine = false, maxLines = 5)
            if (loading) {
                IconButton(
                    onClick = { diskusi.onCancel() },
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(Radius.control)).background(AppBgMuted)
                ) {
                    Icon(RkrIcon.Stop.vector(), "Hentikan", tint = MaterialTheme.colorScheme.onSurface)
                }
            } else {
                IconButton(
                    onClick = { if (input.isNotBlank()) { diskusi.onSend(input.trim(), ch.id, ch.summary); input = "" } },
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(Radius.control)).background(if (input.isNotBlank()) AppAccent else AppBgMuted)
                ) {
                    Icon(RkrIcon.Send.vector(), "Kirim", tint = if (input.isNotBlank()) MaterialTheme.colorScheme.onPrimary else AppTextDim)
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

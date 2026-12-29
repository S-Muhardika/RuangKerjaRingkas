package com.ruangkerja.companion.ui.components

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import com.ruangkerja.companion.editor.controller.BlockManager
import com.ruangkerja.companion.editor.core.Block
import com.ruangkerja.companion.editor.core.BlockId
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.delay
import com.ruangkerja.companion.ui.assets.*

@Composable
internal fun EditorBlockList(
    blocks: SnapshotStateList<Block>,
    focusedBlockIndex: Int,
    onFocusBlock: (Int) -> Unit,
    focusRequestSeq: Int,
    blockManager: BlockManager,
    liveText: String,
    aiLoading: Boolean,
    savedTick: Boolean,
    modifier: Modifier = Modifier,
    aiProgress: String = ""
) {
    BoxWithConstraints(modifier) {
        val availableHeight = maxHeight
        val contentScroll = rememberScrollState()
        val keyboardController = LocalSoftwareKeyboardController.current
        val view = LocalView.current
        Box(
            Modifier.fillMaxSize().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                val idx = blockManager.lastTextBlockIndex() ?: return@clickable
                when (val b = blocks.getOrNull(idx)) {
                    is Block.Text -> { val end = b.nativeState.text.length; b.nativeState.applyStyled(b.nativeState.text, b.nativeState.inlineStyles, end, end) }
                    is Block.Quote -> b.state.selection = TextRange(b.state.annotatedString.text.length)
                    else -> {}
                }
                onFocusBlock(idx)
            }
        )
        Column(Modifier.fillMaxSize().verticalScroll(contentScroll).padding(horizontal = 8.dp)) {
            val seenBlockIds = HashSet<BlockId>()
            blocks.forEachIndexed { idx, block ->
                val keyValue: Any = if (seenBlockIds.add(block.id)) block.id else "${block.id.value}#dup$idx"
                key(keyValue) {
                    when (block) {
                        is Block.Text -> {
                            val bringIntoView = remember(block.id) { BringIntoViewRequester() }
                            val isFocused = focusedBlockIndex == idx
                            LaunchedEffect(isFocused) {
                                if (isFocused) {
                                    delay(50)
                                    bringIntoView.bringIntoView()
                                }
                            }
                            Box(Modifier.fillMaxWidth()) {
                                if (liveText.isBlank() && blocks.size == 1) {
                                    Text("Mulai tulis di sini…", color = AppTextDim, fontSize = 12.sp)
                                }
                                NativeTextField(
                                    state = block.nativeState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (idx == blocks.lastIndex) Modifier.heightIn(min = availableHeight) else Modifier)
                                        .bringIntoViewRequester(bringIntoView),
                                    textColor = AppText,
                                    fontSizeSp = 12f,
                                    shouldHaveFocus = isFocused,
                                    focusRequestToken = focusRequestSeq,
                                    onFocusChanged = { hasFocus -> if (hasFocus) onFocusBlock(idx) }
                                )
                            }
                        }
                        is Block.Quote -> {
                            val bringIntoView = remember(block.id) { BringIntoViewRequester() }
                            val focusRequester = remember(block.id) { FocusRequester() }
                            val isFocused = focusedBlockIndex == idx
                            LaunchedEffect(isFocused, focusRequestSeq) {
                                if (isFocused) {
                                    delay(50)
                                    bringIntoView.bringIntoView()
                                    focusRequester.requestFocus()
                                    keyboardController?.show()
                                    val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                    imm?.showSoftInput(view, InputMethodManager.SHOW_FORCED)
                                }
                            }
                            val onBlockFocusChanged = remember(block.id, idx) {
                                { fs: FocusState -> if (fs.isFocused) onFocusBlock(idx) }
                            }
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(IntrinsicSize.Min)) {
                                Box(Modifier.width(3.dp).fillMaxHeight().background(AppAccent, RoundedCornerShape(2.dp)))
                                Spacer(Modifier.width(12.dp))
                                BasicRichTextEditor(
                                    state = block.state,
                                    modifier = Modifier
                                        .weight(1f)
                                        .bringIntoViewRequester(bringIntoView)
                                        .focusRequester(focusRequester)
                                        .onFocusChanged(onBlockFocusChanged),
                                    textStyle = TextStyle(color = AppTextMuted, fontSize = 12.sp)
                                )
                                IconButton(onClick = { blockManager.removeQuoteBlock(idx) }, modifier = Modifier.size(26.dp)) {
                                    Icon(RkrIcon.Close.vector(), "Hapus kotak contoh", tint = AppTextDim, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                        is Block.Table -> RevealWhen(blockManager.revealId == block.id, ready = true, onDone = { blockManager.revealId = null }) {
                            TableGrid(rows = block.rows, onDelete = { blockManager.removeTableBlock(idx) }, onFocus = { onFocusBlock(idx) })
                        }
                        is Block.Image -> {
                            var loaded by remember { mutableStateOf(false) }
                            RevealWhen(blockManager.revealId == block.id, ready = loaded, onDone = { blockManager.revealId = null }) {
                                EditorImageBlock(
                                    path = block.path,
                                    onMoveUp = { blockManager.moveImage(block, up = true) },
                                    onMoveDown = { blockManager.moveImage(block, up = false) },
                                    onDelete = { blockManager.removeImageBlock(block) },
                                    onLoaded = { loaded = true }
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = aiLoading || savedTick,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
            enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInVertically { h -> -h / 2 },
            exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutVertically { h -> -h / 2 }
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(AppBgCard)
                    .border(1.dp, AppBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (aiLoading) {
                    androidx.compose.material3.CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 2.dp, color = AppAccent)
                    Text(if (aiProgress.isEmpty()) "AI sedang menulis…" else "AI sedang menulis… $aiProgress", color = AppAccent, fontSize = 12.sp)
                } else if (savedTick) {
                    Icon(RkrIcon.Success.vector(), null, tint = Success, modifier = Modifier.size(12.dp))
                    Text("Disimpan otomatis", color = AppTextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

package com.ruangkerja.companion.ui.screens

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import java.util.*
import kotlinx.coroutines.delay
import com.ruangkerja.companion.ui.assets.*

@Composable
fun DraftEditorOverlay(
    initial: Draft?,
    onDeleteDraft: (String) -> Unit,
    onUpsertDraft: (Draft) -> Unit,
    onSaveDraftAndCheckMatch: (Draft, Boolean, () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val draftId = remember(initial?.id) { initial?.id ?: UUID.randomUUID().toString() }
    val createdAt = remember(initial?.id) { initial?.createdAt ?: System.currentTimeMillis() }
    val originalTitle = remember(initial?.id) { initial?.title ?: "" }
    val originalContent = remember(initial?.id) { initial?.content ?: "" }
    var title by remember(initial?.id) { mutableStateOf(originalTitle) }
    val blocks = remember(initial?.id) { mutableStateListOf<DraftBlock>().apply { addAll(parseDraftBlocks(originalContent)) } }
    val firstTxtBlockId = remember(initial?.id) { (blocks.firstOrNull() as? DraftBlock.Txt)?.id }
    var focusedBlockId by remember(initial?.id) { mutableStateOf(firstTxtBlockId) }
    var focusRequestSeq by remember { mutableStateOf(0) }
    fun requestFocusOnBlock(id: Int?) {
        focusedBlockId = id
        focusRequestSeq++
    }
    var lastSavedTitle by remember(initial?.id) { mutableStateOf(originalTitle) }
    var lastSavedContent by remember(initial?.id) { mutableStateOf(originalContent) }
    var exists by remember(initial?.id) { mutableStateOf(initial != null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var readMode by remember(initial?.id) { mutableStateOf(initial != null && opensInReadMode(originalContent)) }
    val transformation = rememberDraftRichTextTransformation()
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    val flatContent = serializeDraftBlocks(blocks)

    fun applyToFocusedText(transform: (TextFieldValue) -> TextFieldValue) {
        val target = blocks.firstOrNull { it.id == focusedBlockId } as? DraftBlock.Txt ?: return
        target.tfv = transform(target.tfv)
    }

    fun focusEndOrCreateTrailingBlock() {
        val last = blocks.lastOrNull()
        if (last is DraftBlock.Txt) {
            last.tfv = last.tfv.copy(selection = TextRange(last.tfv.text.length))
            requestFocusOnBlock(last.id)
        } else {
            val trailing = DraftBlock.Txt(nextDraftBlockId(), TextFieldValue(""))
            blocks.add(trailing)
            requestFocusOnBlock(trailing.id)
        }
    }

    fun insertTableBlock() {
        val idx = blocks.indexOfFirst { it.id == focusedBlockId }
        val target = blocks.getOrNull(idx) as? DraftBlock.Txt ?: return
        val cursor = target.tfv.selection.start.coerceIn(0, target.tfv.text.length)
        val before = target.tfv.text.substring(0, cursor)
        val after = target.tfv.text.substring(cursor)
        val afterBlock = DraftBlock.Txt(nextDraftBlockId(), TextFieldValue(after))
        blocks[idx] = DraftBlock.Txt(nextDraftBlockId(), TextFieldValue(before, TextRange(before.length)))
        blocks.add(idx + 1, DraftBlock.Tbl(nextDraftBlockId(), listOf(listOf("Kolom 1", "Kolom 2"), listOf("", ""))))
        blocks.add(idx + 2, afterBlock)
        requestFocusOnBlock(afterBlock.id)
    }

    fun enterReadMode() {
        keyboardController?.hide()
        (view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(view.windowToken, 0)
        readMode = true
    }

    fun commitAndClose() {
        val trimmedTitle = title.trim()
        val trimmedContent = flatContent.trim()
        if (trimmedTitle.isBlank() && trimmedContent.isBlank()) {
            if (exists) onDeleteDraft(draftId)
            onDismiss()
        } else {
            val current = Draft(
                id = draftId, title = trimmedTitle, content = trimmedContent, createdAt = createdAt,
                dismissedMatchWorkspaceId = initial?.dismissedMatchWorkspaceId,
                dismissedMatchWorkspaceIds = initial?.dismissedMatchWorkspaceIds ?: emptySet(),
                snoozedMatchUntil = initial?.snoozedMatchUntil ?: 0L,
                favorited = initial?.favorited ?: false
            )
            val shouldSave = trimmedTitle != lastSavedTitle || trimmedContent != lastSavedContent
            onSaveDraftAndCheckMatch(current, shouldSave) { onDismiss() }
        }
    }

    LaunchedEffect(title, flatContent) {
        val trimmedTitle = title.trim()
        val trimmedContent = flatContent.trim()
        if ((trimmedTitle.isBlank() && trimmedContent.isBlank()) ||
            (trimmedTitle == lastSavedTitle && trimmedContent == lastSavedContent)) return@LaunchedEffect
        delay(700)
        onUpsertDraft(Draft(
            id = draftId, title = trimmedTitle, content = trimmedContent, createdAt = createdAt,
            dismissedMatchWorkspaceId = initial?.dismissedMatchWorkspaceId,
            dismissedMatchWorkspaceIds = initial?.dismissedMatchWorkspaceIds ?: emptySet(),
            snoozedMatchUntil = initial?.snoozedMatchUntil ?: 0L,
            favorited = initial?.favorited ?: false
        ))
        lastSavedTitle = trimmedTitle
        lastSavedContent = trimmedContent
        exists = true
    }

    LaunchedEffect(focusRequestSeq) {
        if (readMode) return@LaunchedEffect
        val target = blocks.firstOrNull { it.id == focusedBlockId } as? DraftBlock.Txt ?: return@LaunchedEffect
        delay(120)
        target.focusRequester.requestFocus()
        keyboardController?.show()
        val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showSoftInput(view, InputMethodManager.SHOW_FORCED)
    }

    Dialog(onDismissRequest = { commitAndClose() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = AppBg) {
        Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
            Row(
                Modifier.fillMaxWidth().padding(top = cappedStatusBarTopPadding() + 8.dp, start = Spacing.sm, end = Spacing.lg, bottom = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { commitAndClose() }) {
                    Icon(RkrIcon.Back.vector(), contentDescription = "Kembali", tint = AppText)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (initial != null) {
                        CardOverflowMenu(
                            expanded = menuExpanded,
                            onExpandedChange = { menuExpanded = it },
                            actions = listOf(
                                CardMenuAction("Hapus", RkrIcon.Delete.vector(), danger = true, onClick = { onDeleteDraft(draftId); onDismiss() })
                            )
                        )
                    }
                    if (readMode) {
                        TextButton(onClick = { readMode = false; focusEndOrCreateTrailingBlock() }) {
                            Text("Edit", color = AppAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    } else {
                        if (flatContent.isNotBlank()) {
                            IconButton(onClick = { enterReadMode() }) {
                                Icon(RkrIcon.Eye.vector(), contentDescription = "Mode baca", tint = AppTextMuted)
                            }
                        }
                        TextButton(onClick = { commitAndClose() }) {
                            Text("Selesai", color = AppAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }

            if (readMode) {
                Text(
                    title.ifBlank { "Tanpa Judul" }, color = if (title.isBlank()) AppTextDim else AppText,
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xl)
                )
                Spacer(Modifier.height(Spacing.md))
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.xl)) {
                    if (flatContent.isBlank()) {
                        Text("Draf ini masih kosong. Ketuk Edit untuk mulai menulis.", color = AppTextDim, fontSize = 13.sp, lineHeight = 20.sp)
                    } else {
                        SelectionContainer { MarkdownText(flatContent) }
                    }
                    Spacer(Modifier.height(48.dp))
                }
            } else {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xl),
                textStyle = TextStyle(color = AppText, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Words),
                cursorBrush = SolidColor(AppAccent),
                singleLine = true,
                decorationBox = { inner ->
                    Box {
                        if (title.isEmpty()) Text("Judul", color = AppTextDim, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        inner()
                    }
                }
            )
            Spacer(Modifier.height(Spacing.sm))

            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        focusEndOrCreateTrailingBlock()
                    }
            ) {
                val availableHeight = maxHeight
                val isEmpty = blocks.size == 1 && (blocks[0] as? DraftBlock.Txt)?.tfv?.text?.isEmpty() == true
                if (isEmpty) {
                    Text("Tulis apa aja…", color = AppTextDim, fontSize = 16.sp, lineHeight = 26.sp)
                }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    blocks.forEachIndexed { i, block ->
                        when (block) {
                            is DraftBlock.Txt -> BasicTextField(
                                value = block.tfv,
                                onValueChange = { block.tfv = it },
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (i == blocks.lastIndex) Modifier.heightIn(min = availableHeight) else Modifier)
                                    .focusRequester(block.focusRequester)
                                    .onFocusChanged { fs -> if (fs.isFocused) focusedBlockId = block.id },
                                textStyle = TextStyle(color = AppText, fontSize = 16.sp, lineHeight = 26.sp),
                                cursorBrush = SolidColor(AppAccent),
                                visualTransformation = transformation
                            )
                            is DraftBlock.Tbl -> TableGrid(rows = block.rows, onDelete = { blocks.remove(block) })
                        }
                    }
                }
            }

            }

            val wordCount = flatContent.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            Text(
                buildString {
                    if (wordCount > 0) append("$wordCount kata")
                    if (initial != null) { if (wordCount > 0) append("  •  "); append("Diubah ${DateUtils.relativeTime(initial.updatedAt)}") }
                },
                color = AppTextDim, fontSize = 12.sp,
                modifier = Modifier.align(Alignment.End).padding(horizontal = Spacing.xl, vertical = Spacing.sm)
            )

            if (!readMode) Row(
                Modifier
                    .fillMaxWidth()
                    .background(AppBgCard)
                    .border(width = 1.dp, color = AppBorder.copy(alpha = 0.5f))
                    .padding(horizontal = Spacing.sm, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                DraftToolbarBtn(RkrIcon.CheckboxChecked.vector(), "Checklist") {
                    applyToFocusedText { toggleChecklistLine(it) }
                }
                DraftToolbarBtn(RkrIcon.Bold.vector(), "Tebal") {
                    applyToFocusedText { wrapSelectionBold(it) }
                }
                DraftToolbarBtn(RkrIcon.Heading.vector(), "Judul bagian") {
                    applyToFocusedText { toggleLinePrefix(it, "# ") }
                }
                DraftToolbarBtn(RkrIcon.Table.vector(), "Tabel") {
                    insertTableBlock()
                }
                DraftToolbarBtn(RkrIcon.Divider.vector(), "Garis pembatas") {
                    applyToFocusedText { insertAtCursor(it, "\n$DRAFT_DIVIDER_LINE\n") }
                }
            }
        }
        }
    }
}

package com.ruangkerja.companion

import com.ruangkerja.companion.data.db.isRootNotes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.screens.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.MatchConfidence
import com.ruangkerja.companion.util.draftDisplayTitle
import com.ruangkerja.companion.viewmodel.AppViewModel
import com.ruangkerja.companion.ui.assets.*

@Composable
internal fun AppRootDialogs(vm: AppViewModel) {
    val draftEditTarget by vm.draftEditTarget.collectAsStateWithLifecycle()
    draftEditTarget?.let { d ->
        DraftEditorOverlay(
            initial = d,
            onDeleteDraft = { id -> vm.deleteDraft(id) },
            onUpsertDraft = { draft -> vm.upsertDraft(draft) },
            onSaveDraftAndCheckMatch = { draft, shouldSave, onDone -> vm.saveDraftAndCheckMatch(draft, shouldSave, onDone) },
            onDismiss = { vm.setDraftEditTarget(null) }
        )
    }

    val draftMatch by vm.draftMatch.collectAsStateWithLifecycle()
    draftMatch?.let { (draft, match) ->
        val penjelasan = if (match.confidence == MatchConfidence.HIGH)
            "cocok dengan" else "ada kaitan dengan"
        AppDialog("Saran Ruang Kerja", { vm.clearDraftMatchPopup() }, icon = RkrIcon.Folder.vector()) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text(
                    "Draft \"${draftDisplayTitle(draft)}\" $penjelasan Ruang Kerja \"${match.workspace.name}\", berdasarkan kata kunci yang terdapat pada judul atau isinya.",
                    color = AppTextMuted, fontSize = 13.sp, lineHeight = 19.sp
                )
                GhostBtn("Ingatkan nanti", { vm.snoozeDraftMatch() }, Modifier.fillMaxWidth(), icon = RkrIcon.Bell.vector())
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    GhostBtn("Lihat", { vm.clearDraftMatchPopup(); vm.setDraftEditTarget(draft) }, Modifier.weight(1f))
                    PrimaryBtn("Pindahkan", { vm.moveDraftToWorkspace() }, Modifier.weight(1f), icon = RkrIcon.ArrowRight.vector(), trailingIcon = true)
                }
                HorizontalDivider(color = AppBorder)
                Row(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { vm.dismissDraftMatch() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Abaikan", color = AppTextMuted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { vm.clearDraftMatchPopup() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Batal", color = AppTextMuted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }

    val chapterPicker by vm.chapterPicker.collectAsStateWithLifecycle()
    chapterPicker?.let { (draft, ws, chapters) ->
        AppDialog("Pilih Bagian Tujuan", { vm.cancelChapterPicker() }) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                chapters.forEach { ch ->
                    GhostBtn(if (ch.isRootNotes) "Langsung di Workspace" else ch.name.ifBlank { "(Tanpa Judul Bagian)" }, { vm.moveDraftToChapter(ch) }, Modifier.fillMaxWidth())
                }
                GhostBtn("+ Buat Bagian Baru", { vm.moveDraftToNewChapter() }, Modifier.fillMaxWidth())
            }
        }
    }

    val newChapterPrompt by vm.newChapterPrompt.collectAsStateWithLifecycle()
    newChapterPrompt?.let { prompt ->
        var name by remember(prompt) { mutableStateOf(prompt.suggestedName) }
        AppDialog("Nama Bagian Baru", { vm.cancelNewChapterPrompt() }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Draft \"${draftDisplayTitle(prompt.draft)}\" akan dipindahkan ke Bagian baru di Ruang Kerja \"${prompt.workspace.name}\".",
                    color = AppTextMuted, fontSize = 13.sp, lineHeight = 19.sp
                )
                AppInputFlat(name, { name = it }, "Nama Bagian")
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(top = 4.dp)) {
                    GhostBtn("Batal", { vm.cancelNewChapterPrompt() }, Modifier.weight(1f))
                    PrimaryBtn("Buat & Pindahkan", { vm.confirmNewChapterName(name) }, Modifier.weight(2f), enabled = name.isNotBlank())
                }
            }
        }
    }
}

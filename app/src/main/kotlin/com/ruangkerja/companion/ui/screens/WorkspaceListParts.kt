package com.ruangkerja.companion.ui.screens

import com.ruangkerja.companion.util.userMessage
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.data.db.*
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.launch
import com.ruangkerja.companion.ui.assets.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CreateMenuSheet(onDismiss: () -> Unit, onCreateWorkspace: () -> Unit, onCreateDraft: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    fun closeSheet() { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppBgCard,
        contentColor = AppText,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppBorder) }
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.lg).padding(bottom = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Icon(RkrIcon.Edit.vector(), null, tint = AppText, modifier = Modifier.size(22.dp))
                Column {
                    Text("Mulai sesuatu", color = AppText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Pilih apa yang ingin Anda buat.", color = AppTextMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 1.dp))
                }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(AppBgMuted)) {
                CreateMenuRow(RkrIcon.Folder.vector(), "Workspace", "Buat ruang kerja baru untuk catatan dan bagian Anda.") {
                    onCreateWorkspace(); closeSheet()
                }
                HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
                CreateMenuRow(RkrIcon.Draft.vector(), "Draft", "Catatan cepat, kapan saja.") {
                    onCreateDraft(); closeSheet()
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.card))
                    .clickable { closeSheet() }
                    .padding(horizontal = Spacing.sm, vertical = Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Box(
                    Modifier.size(22.dp).clip(CircleShape).border(1.dp, AppTextMuted, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(RkrIcon.Close.vector(), null, tint = AppTextMuted, modifier = Modifier.size(13.dp))
                }
                Text("Batal", color = AppText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
internal fun CreateMenuRow(icon: ImageVector, title: String, desc: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.lg, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Icon(icon, null, tint = AppAccent, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(desc, color = AppTextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp))
        }
        Icon(RkrIcon.ChevronRight.vector(), null, tint = AppTextDim, modifier = Modifier.size(18.dp))
    }
}

@Composable
internal fun workspaceMenuActions(ws: Workspace, menu: WorkspaceMenuActions, onRename: () -> Unit, onDelete: () -> Unit): List<CardMenuAction> {
    val date = remember(ws.createdAt) { DateUtils.formatDisplayDate(ws.createdAt) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    return listOf(
        CardMenuAction("Dibuat $date", RkrIcon.Calendar.vector(), enabled = false, onClick = {}),
        CardMenuAction("Ubah nama", RkrIcon.Edit.vector(), onClick = onRename),
        CardMenuAction("Duplikat", RkrIcon.Copy.vector(), onClick = { menu.duplicate(ws) }),
        CardMenuAction("Ekspor", RkrIcon.Share.vector(), onClick = {
            launchExportShare(scope, ctx, "application/json", "Ekspor Ruang Kerja", "Gagal ekspor ruang kerja.") { menu.buildExportFile(ws.id) }
        }),
        CardMenuAction("Buat Laporan (PDF)", RkrIcon.File.vector(), onClick = {
            scope.launch {
                try {
                    val uri = menu.buildReportPdf(ws.id)
                    if (uri == null) { Toast.makeText(ctx, "Gagal membuat laporan (perlu Android 10 ke atas).", Toast.LENGTH_LONG).show(); return@launch }
                    Toast.makeText(ctx, "Laporan tersimpan di Documents/Ruang Kerja", Toast.LENGTH_LONG).show()
                } catch (e: Exception) { Toast.makeText(ctx, userMessage(e, "Gagal membuat laporan. Coba lagi."), Toast.LENGTH_SHORT).show() }
            }
        }),
        CardMenuAction(if (ws.pinned) "Lepas Pin" else "Pin ke atas", RkrIcon.Pin.vector(), onClick = { menu.togglePin(ws) }),
        CardMenuAction(if (ws.favorited) "Hapus dari Favorit" else "Tambah ke Favorit", RkrIcon.Favorite.vector(), onClick = { menu.toggleFavorite(ws) }),
        CardMenuAction("Hapus", RkrIcon.Delete.vector(), danger = true, onClick = onDelete)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun WorkspaceCardGrid(ws: Workspace, menu: WorkspaceMenuActions, onOpen: (String) -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }


    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .border(1.dp, AppBorder.copy(alpha = 0.5f), RoundedCornerShape(Radius.card))
            .combinedClickable(onClick = { onOpen(ws.id) }, onLongClick = { menuExpanded = true })
            .padding(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Icon(RkrIcon.Folder.vector(), null, tint = AppTextMuted, modifier = Modifier.size(24.dp))
            CardOverflowMenu(
                expanded = menuExpanded,
                onExpandedChange = { menuExpanded = it },
                actions = workspaceMenuActions(ws, menu, onRename, onDelete)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (ws.pinned) Icon(RkrIcon.Pin.vector(), null, tint = AppAccent, modifier = Modifier.size(10.dp))
            Text(ws.name, color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        if (ws.description.isNotBlank()) {
            Text(ws.description, color = AppTextMuted, fontSize = 12.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun WorkspaceCard(ws: Workspace, menu: WorkspaceMenuActions, onOpen: (String) -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }


    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = { onOpen(ws.id) }, onLongClick = { menuExpanded = true })
                .padding(vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(RkrIcon.Folder.vector(), null, tint = AppTextMuted, modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (ws.pinned) Icon(RkrIcon.Pin.vector(), null, tint = AppAccent, modifier = Modifier.size(11.dp))
                    Text(ws.name, color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                }
                if (ws.description.isNotBlank()) Text(ws.description, color = AppTextMuted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 1.dp))
            }
            CardOverflowMenu(
                expanded = menuExpanded,
                onExpandedChange = { menuExpanded = it },
                actions = workspaceMenuActions(ws, menu, onRename, onDelete)
            )
        }
        HorizontalDivider(color = AppBorder.copy(alpha = 0.5f))
    }
}

@Composable
internal fun WorkspaceKamuHeader(layoutGrid: Boolean, onToggleLayout: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        EyebrowLabel("Workspace Kamu")
        IconActionBtn(if (layoutGrid) RkrIcon.ViewList.vector() else RkrIcon.ViewGrid.vector(), if (layoutGrid) "Tampilan Daftar" else "Tampilan Grid", 18.dp, onToggleLayout)
    }
}

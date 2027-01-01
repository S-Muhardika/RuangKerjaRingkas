package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.ruangkerja.companion.data.db.displayName
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import com.ruangkerja.companion.util.DateUtils
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.draftDisplayTitle
import com.ruangkerja.companion.data.db.Workspace
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.Task
import kotlinx.coroutines.flow.StateFlow

class FavoriteActions(
    val toggleWorkspace: (Workspace) -> Unit,
    val toggleChapter: (Chapter) -> Unit,
    val toggleMaterial: (Material) -> Unit,
    val toggleTask: (Task) -> Unit,
    val toggleDraft: (Draft) -> Unit,
    val openDraft: (Draft) -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritScreen(
    workspacesFlow: StateFlow<List<Workspace>>,
    chaptersFlow: StateFlow<List<Chapter>>,
    materialsFlow: StateFlow<List<Material>>,
    tasksFlow: StateFlow<List<Task>>,
    draftsFlow: StateFlow<List<Draft>>,
    actions: FavoriteActions,
    onBack: () -> Unit,
    onOpenWorkspace: (String) -> Unit,
    onOpenChapter: (String) -> Unit,
    onOpenTasks: () -> Unit
) {
    val workspaces by workspacesFlow.collectAsStateWithLifecycle()
    val allChapters by chaptersFlow.collectAsStateWithLifecycle()
    val allMaterials by materialsFlow.collectAsStateWithLifecycle()
    val tasks by tasksFlow.collectAsStateWithLifecycle()
    val drafts by draftsFlow.collectAsStateWithLifecycle()

    val wsById = remember(workspaces) { workspaces.associateBy { it.id } }
    val chById = remember(allChapters) { allChapters.associateBy { it.id } }

    val favWorkspaces = remember(workspaces) { workspaces.filter { it.favorited } }
    val favChapters = remember(allChapters) { allChapters.filter { it.favorited } }
    val favMaterials = remember(allMaterials) { allMaterials.filter { it.favorited } }
    val favTasks = remember(tasks) { tasks.filter { it.favorited } }
    val favDrafts = remember(drafts) { drafts.filter { it.favorited } }

    val totalFav = favWorkspaces.size + favChapters.size + favMaterials.size + favTasks.size + favDrafts.size

    Scaffold(
        containerColor = AppBg,
        topBar = {
            AppHeader(
                title = "Favorit",
                subtitle = if (totalFav == 0) "Belum ada yang ditandai favorit" else "$totalFav item ditandai favorit",
                onBack = onBack
            )
        }
    ) { padding ->
        if (totalFav == 0) {
            Box(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RkrIllustrationImage(RkrIllustration.EmptyFavorite)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Belum ada favorit. Ketuk ikon hati di Ruang Kerja, Bagian, Catatan, Todo, atau Draft untuk menandainya di sini.",
                        color = AppTextDim, fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(Spacing.lg, Spacing.md, Spacing.lg, 96.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                if (favWorkspaces.isNotEmpty()) {
                    item(key = "hdr-ws") { EyebrowLabel("Ruang Kerja") }
                    item(key = "card-ws") {
                        FavoriteGroupCard(favWorkspaces) { ws ->
                            FavoriteRow(
                                icon = RkrIcon.Folder.vector(),
                                title = ws.name,
                                subtitle = ws.description.ifBlank { null },
                                favorited = true,
                                onToggleFavorite = { actions.toggleWorkspace(ws) },
                                onClick = { onOpenWorkspace(ws.id) }
                            )
                        }
                    }
                }
                if (favChapters.isNotEmpty()) {
                    item(key = "hdr-ch") { EyebrowLabel("Bagian") }
                    item(key = "card-ch") {
                        FavoriteGroupCard(favChapters) { ch ->
                            FavoriteRow(
                                icon = RkrIcon.BookOpen.vector(),
                                title = ch.displayName.ifBlank { "(Tanpa Judul Bagian)" },
                                subtitle = wsById[ch.workspaceId]?.name,
                                favorited = true,
                                onToggleFavorite = { actions.toggleChapter(ch) },
                                onClick = { onOpenChapter(ch.id) }
                            )
                        }
                    }
                }
                if (favMaterials.isNotEmpty()) {
                    item(key = "hdr-mat") { EyebrowLabel("Catatan") }
                    item(key = "card-mat") {
                        FavoriteGroupCard(favMaterials) { m ->
                            val chapter = chById[m.chapterId]
                            val wsName = chapter?.let { wsById[it.workspaceId]?.name }
                            FavoriteRow(
                                icon = RkrIcon.ContentMateri.vector(),
                                title = m.title.ifBlank { "(Tanpa Judul Catatan)" },
                                subtitle = listOfNotNull(chapter?.displayName, wsName).joinToString(" · ").ifBlank { null },
                                favorited = true,
                                onToggleFavorite = { actions.toggleMaterial(m) },
                                onClick = { onOpenChapter(m.chapterId) }
                            )
                        }
                    }
                }
                if (favTasks.isNotEmpty()) {
                    item(key = "hdr-task") { EyebrowLabel("Todo List") }
                    item(key = "card-task") {
                        FavoriteGroupCard(favTasks) { t ->
                            FavoriteRow(
                                icon = RkrIcon.TodoList.vector(),
                                title = t.title,
                                subtitle = if (t.deadline.isNotBlank()) "Tenggat: ${DateUtils.formatTaskDeadline(t.deadline, t.deadlineTime)}" else null,
                                favorited = true,
                                onToggleFavorite = { actions.toggleTask(t) },
                                onClick = onOpenTasks
                            )
                        }
                    }
                }
                if (favDrafts.isNotEmpty()) {
                    item(key = "hdr-draft") { EyebrowLabel("Draft") }
                    item(key = "card-draft") {
                        FavoriteGroupCard(favDrafts) { d ->
                            FavoriteRow(
                                icon = RkrIcon.Draft.vector(),
                                title = draftDisplayTitle(d),
                                subtitle = null,
                                favorited = true,
                                onToggleFavorite = { actions.toggleDraft(d) },
                                onClick = { actions.openDraft(d) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> FavoriteGroupCard(items: List<T>, row: @Composable (T) -> Unit) {
    Column(Modifier.fillMaxWidth().background(AppBgCard, RoundedCornerShape(Radius.card)).border(1.dp, AppBorder, RoundedCornerShape(Radius.card))) {
        items.forEachIndexed { idx, item ->
            if (idx > 0) HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
            row(item)
        }
    }
}

@Composable
private fun FavoriteRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    favorited: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.lg, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = AppTextMuted, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = AppText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, color = AppTextMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp))
        }
        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(40.dp)) {
            Icon(
                RkrIcon.Favorite.vector(),
                if (favorited) "Hapus dari Favorit" else "Tandai Favorit",
                tint = if (favorited) Danger else AppTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

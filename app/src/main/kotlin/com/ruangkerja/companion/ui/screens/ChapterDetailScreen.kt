package com.ruangkerja.companion.ui.screens

import android.content.Context
import com.ruangkerja.companion.data.db.displayName
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Flashcard
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.viewmodel.AiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private val TABS = listOf(
    "Catatan"    to RkrIcon.ContentMateri,
    "Ringkasan" to RkrIcon.ContentRingkasan,
    "Mind Map"  to RkrIcon.ContentMindMap,
    "Flashcard" to RkrIcon.ContentFlashcard,
    "Diskusi"   to RkrIcon.ContentDiskusi
)

private const val MINDMAP_PAGE = 2

private val FloatingTabBarSpace = 56.dp
private const val DISKUSI_PAGE = 4
private const val TAB_BAR_HIDDEN = "tab_bagian_disembunyikan"

internal class RingkasanUi(
    val state: StateFlow<AiState>,
    val summarize: (Chapter) -> Unit,
    val clearError: () -> Unit
)

internal class FlashcardUi(
    val cards: StateFlow<List<Flashcard>>,
    val loading: StateFlow<Boolean>,
    val state: StateFlow<AiState>,
    val generate: (Chapter) -> Unit,
    val add: (front: String, back: String) -> Unit,
    val clearError: () -> Unit,
    val delete: (cardId: String) -> Unit
)

internal class NotesUi(
    val selected: StateFlow<Set<String>>,
    val select: (Set<String>) -> Unit
)

internal class ChapterDetailUi(
    val chapter: StateFlow<Chapter?>,
    val materials: StateFlow<List<Material>>,
    val notes: NotesUi,
    val materi: MateriActions,
    val ringkasan: RingkasanUi,
    val mindMap: MindMapUi,
    val flashcard: FlashcardUi,
    val diskusi: DiskusiUi
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
internal fun ChapterDetailScreen(chId: String, ui: ChapterDetailUi, onBack: () -> Unit, onOpenEditor: () -> Unit) {
    val ch by ui.chapter.collectAsStateWithLifecycle()
    val mats by ui.materials.collectAsStateWithLifecycle()
    val selected by ui.notes.selected.collectAsStateWithLifecycle()
    val partial = mats.count { it.id in selected }.let { it in 1 until mats.size }
    val notePicker: @Composable (Modifier) -> Unit = { modifier -> NotePickerChip(mats, selected, ui.notes.select, modifier) }
    val pagerState = rememberPagerState(pageCount = { TABS.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = AppBg,
        topBar = { AppHeader(title = ch?.displayName ?: "Bagian", subtitle = ch?.description?.takeIf { it.isNotBlank() }, onBack = onBack) }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).background(AppBg)) {
            val chapter = ch
            if (chapter == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = AppAccent)
                }
            } else {
                val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                val context = LocalContext.current
                val uiPrefs = remember { context.getSharedPreferences("tampilan", Context.MODE_PRIVATE) }
                var tabBarHidden by rememberSaveable { mutableStateOf(uiPrefs.getBoolean(TAB_BAR_HIDDEN, false)) }
                val setTabBarHidden: (Boolean) -> Unit = { hidden ->
                    tabBarHidden = hidden
                    uiPrefs.edit().putBoolean(TAB_BAR_HIDDEN, hidden).apply()
                }
                val space = if (tabBarHidden) 0.dp else FloatingTabBarSpace
                val reserve by animateDpAsState(if (imeVisible) 0.dp else space, label = "tabBarReserve")
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize().padding(bottom = reserve),
                    userScrollEnabled = pagerState.currentPage != MINDMAP_PAGE
                ) { page ->
                    when (page) {
                        0 -> TabMateri(chapter, mats, ui.materi, onOpenEditor)
                        1 -> TabRingkasan(chapter, mats, ui.ringkasan.state, { ui.ringkasan.summarize(chapter) }, { ui.ringkasan.clearError() }, notePicker)
                        2 -> TabMindMap(chapter, ui.mindMap, partial, notePicker)
                        3 -> TabFlashcard(
                            chapter, ui.flashcard.cards, ui.flashcard.loading, ui.flashcard.state,
                            { ui.flashcard.generate(chapter) }, { front, back -> ui.flashcard.add(front, back) },
                            { ui.flashcard.clearError() }, { cardId -> ui.flashcard.delete(cardId) }
                        )
                        DISKUSI_PAGE -> TabDiskusi(
                            chapter, ui.diskusi, mats, selected, ui.notes.select,
                            onShowTabs = if (tabBarHidden && !imeVisible) ({ setTabBarHidden(false) }) else null
                        )
                    }
                }
                AnimatedVisibility(
                    visible = !imeVisible,
                    modifier = Modifier
                        .align(if (tabBarHidden) Alignment.BottomEnd else Alignment.BottomCenter)
                        .padding(
                            end = if (tabBarHidden) 12.dp else 0.dp,
                            bottom = if (!tabBarHidden) 6.dp else if (pagerState.currentPage == MINDMAP_PAGE) 128.dp else 12.dp
                        ),
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 }
                ) {
                    if (tabBarHidden) {
                        if (pagerState.currentPage != DISKUSI_PAGE) ShowTabBarButton { setTabBarHidden(false) }
                    } else {
                        FloatingTabBar(
                            selected = pagerState.currentPage,
                            onSelect = { i -> scope.launch { pagerState.animateScrollToPage(i) } },
                            onHide = { setTabBarHidden(true) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingTabBar(selected: Int, onSelect: (Int) -> Unit, onHide: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = AppBgCard,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, AppBorder)
    ) {
        Row(
            Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TABS.forEachIndexed { i, (label, icon) ->
                val isSelected = i == selected
                val bg by animateColorAsState(if (isSelected) AppAccentSoft else Color.Transparent, label = "tabBarItemBg")
                Row(
                    Modifier
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(i) })
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        icon.vector(),
                        contentDescription = if (isSelected) null else label,
                        modifier = Modifier.size(18.dp),
                        tint = if (isSelected) AppAccent else AppTextDim
                    )
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = fadeIn() + expandHorizontally(),
                        exit = fadeOut() + shrinkHorizontally()
                    ) {
                        Text(
                            label,
                            modifier = Modifier.padding(start = 6.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppAccent,
                            maxLines = 1
                        )
                    }
                }
            }
            Box(
                Modifier.size(width = 36.dp, height = 40.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onHide),
                contentAlignment = Alignment.Center
            ) {
                Icon(RkrIcon.ChevronDown.vector(), "Sembunyikan tab", modifier = Modifier.size(18.dp), tint = AppTextDim)
            }
        }
    }
}

@Composable
private fun ShowTabBarButton(onShow: () -> Unit) {
    Surface(
        modifier = Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onShow),
        shape = CircleShape,
        color = AppBgCard,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, AppBorder)
    ) {
        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
            Icon(RkrIcon.ChevronUp.vector(), "Tampilkan tab", modifier = Modifier.size(18.dp), tint = AppTextMuted)
        }
    }
}

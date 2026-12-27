package com.ruangkerja.companion.ui.screens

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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

/**
 * Host/scaffold layar detail bab — cuma ngatur header + pil navigasi mengambang + pindah
 * antar tab. Isi tiap tab ada di file terpisah biar nggak numpuk jadi satu
 * file raksasa:
 *   - TabMateri.kt     → tab Materi (+ editor notebook, import OCR/URL/PDF)
 *   - TabRingkasan.kt  → tab Ringkasan
 *   - TabMindMap.kt    → tab Mind Map (+ dialog edit, outline, kategori)
 *   - TabFlashcard.kt  → tab Flashcard
 *   - TabDiskusi.kt    → tab Diskusi/chat
 * Semua tetap satu package (ui.screens) jadi saling kelihatan tanpa import
 * tambahan — fungsi tiap tab ditandai `internal` (bukan `private`) supaya
 * bisa dipanggil dari file ini.
 */
private val TABS = listOf(
    "Catatan"    to RkrIcon.ContentMateri,
    "Ringkasan" to RkrIcon.ContentRingkasan,
    "Mind Map"  to RkrIcon.ContentMindMap,
    "Flashcard" to RkrIcon.ContentFlashcard,
    "Diskusi"   to RkrIcon.ContentDiskusi
)

// Tab Mind Map pakai gesture pan/zoom sendiri (detectTransformGestures) buat geser kanvas —
// kalau swipe pager tetep nyala pas lagi di tab ini, geser buat mindahin kanvas malah
// ke-tangkep pager jadi ganti tab. Tab lain aman: scroll horizontal tabel di NotebookEditor
// ngikutin nested-scroll standar Compose, jadi nggak konflik kayak gesture custom kanvas.
private const val MINDMAP_PAGE = 2

// Ruang di bawah halaman tab yang disisakan untuk pil navigasi mengambang: tinggi pil 56 dp (item 48 dp + padding 4 dp
// di dua sisi), jarak ke tepi 12 dp, dan napas 12 dp. Berlaku untuk SEMUA tab agar tidak ada yang tertutup pil
// (tombol mengambang di tab Materi, kontrol kanvas Mind Map, dan kolom ketik Diskusi ada di bagian bawah).
private val FloatingTabBarSpace = 80.dp

/**
 * [BARU, 3 Des — audit SOLID ISP batch 3, langkah 7] Yang dibutuhkan tab Ringkasan dari luar: satu aliran state dan dua aksi.
 */
internal class RingkasanUi(
    val state: StateFlow<AiState>,
    val summarize: (Chapter) -> Unit,
    val clearError: () -> Unit
)

/**
 * [BARU, 3 Des — audit SOLID ISP batch 3, langkah 7] Yang dibutuhkan tab Flashcard dari luar: tiga aliran state dan empat aksi.
 */
internal class FlashcardUi(
    val cards: StateFlow<List<Flashcard>>,
    val loading: StateFlow<Boolean>,
    val state: StateFlow<AiState>,
    val generate: (Chapter) -> Unit,
    val add: (front: String, back: String) -> Unit,
    val clearError: () -> Unit,
    val delete: (cardId: String) -> Unit
)

/**
 * [BARU, 3 Des — audit SOLID ISP batch 3, langkah 7] Seluruh yang dibutuhkan layar detail Bab dari luar: Bab aktif, daftar
 * Materi, dan satu paket per tab ([MateriActions], [RingkasanUi], [MindMapUi], [FlashcardUi], [DiskusiUi]).
 * Dibuat dari AppViewModel di MainActivity; layar ini dan kelima tabnya tidak mengenal AppViewModel.
 * [UBAH, 12 Des — v2.2.127] Tab Catatan dihapus (keputusan pemilik proyek, K-50); aksi simpan Catatan ikut dibuang.
 */
internal class ChapterDetailUi(
    val chapter: StateFlow<Chapter?>,
    val materials: StateFlow<List<Material>>,
    val materi: MateriActions,
    val ringkasan: RingkasanUi,
    val mindMap: MindMapUi,
    val flashcard: FlashcardUi,
    val diskusi: DiskusiUi
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
// [UBAH, 3 Des — audit SOLID ISP batch 3, langkah 7] Dulu `fun` publik menerima AppViewModel utuh; kini `internal` (paket tab
// bertipe `internal`) dan menerima [ChapterDetailUi]. Satu-satunya pemanggil, MainActivity, ada di modul yang sama.
internal fun ChapterDetailScreen(chId: String, ui: ChapterDetailUi, onBack: () -> Unit, onOpenEditor: () -> Unit) {
    val ch by ui.chapter.collectAsStateWithLifecycle()
    val mats by ui.materials.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { TABS.size })
    val scope = rememberCoroutineScope()

    // Dulu Column polos tanpa Scaffold — beda dari TaskScreen/WorkspaceDetailScreen yang
    // sama-sama pakai AppHeader lewat slot `topBar`. Konsekuensinya: layar ini nggak dapet
    // padding bawah otomatis buat navigation bar (kerasa kepotong/mepet di HP yang pakai
    // 3 tombol navigasi, bukan gesture). Disamain strukturnya di sini.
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
                // [UBAH, 12 Des — v2.2.128] Pil navigasi mengambang menggantikan baris tab di atas. Papan ketik terbuka
                // → pil disembunyikan dan ruang cadangannya dilepas, supaya kolom ketik Diskusi menempel di papan ketik.
                val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                val reserve by animateDpAsState(if (imeVisible) 0.dp else FloatingTabBarSpace, label = "tabBarReserve")
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize().padding(bottom = reserve),
                    userScrollEnabled = pagerState.currentPage != MINDMAP_PAGE
                ) { page ->
                    when (page) {
                        0 -> TabMateri(chapter, mats, ui.materi, onOpenEditor)
                        1 -> TabRingkasan(chapter, mats, ui.ringkasan.state, { ui.ringkasan.summarize(chapter) }, { ui.ringkasan.clearError() })
                        2 -> TabMindMap(chapter, ui.mindMap)
                        3 -> TabFlashcard(
                            chapter, ui.flashcard.cards, ui.flashcard.loading, ui.flashcard.state,
                            { ui.flashcard.generate(chapter) }, { front, back -> ui.flashcard.add(front, back) },
                            { ui.flashcard.clearError() }, { cardId -> ui.flashcard.delete(cardId) }
                        )
                        4 -> TabDiskusi(chapter, ui.diskusi)
                    }
                }
                AnimatedVisibility(
                    visible = !imeVisible,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 }
                ) {
                    FloatingTabBar(
                        selected = pagerState.currentPage,
                        onSelect = { i -> scope.launch { pagerState.animateScrollToPage(i) } }
                    )
                }
            }
        }
    }
}

/**
 * [BARU, 12 Des — v2.2.128] Pil navigasi mengambang di bawah layar detail Bab, menggantikan `ScrollableTabRow` di atas.
 * Tab terpilih menampilkan ikon + label, tab lain hanya ikon (label tetap dibaca pembaca layar lewat deskripsi ikon).
 * Tiap item setinggi 48 dp supaya sasaran sentuhnya memadai; lebar total sekitar 320 dp, muat di layar 360 dp.
 */
@Composable
private fun FloatingTabBar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = AppBgCard,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, AppBorder)
    ) {
        Row(
            Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TABS.forEachIndexed { i, (label, icon) ->
                val isSelected = i == selected
                val bg by animateColorAsState(if (isSelected) AppAccentSoft else Color.Transparent, label = "tabBarItemBg")
                Row(
                    Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(i) })
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        icon.vector(),
                        contentDescription = if (isSelected) null else label,
                        modifier = Modifier.size(20.dp),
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
        }
    }
}

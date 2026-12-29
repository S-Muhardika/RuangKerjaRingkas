package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruangkerja.companion.data.db.DraftSuggestion
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.util.draftDisplayTitle
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.ruangkerja.companion.ui.assets.*

private val STATUS_TABS = listOf(
    "PENDING" to "Belum Direspon",
    "SNOOZED" to "Nanti",
    "SEEN" to "Dilihat",
    "DISMISSED" to "Diabaikan",
    "ACCEPTED" to "Dipindahkan"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NotificationCenterScreen(
    suggestionHistory: StateFlow<List<DraftSuggestion>>,
    onReopenSuggestion: (DraftSuggestion) -> Unit,
    onBack: () -> Unit
) {
    val history by suggestionHistory.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { STATUS_TABS.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = AppBg,
        topBar = { AppHeader(title = "Notifikasi", onBack = onBack) }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            if (history.isNotEmpty()) {
                ScrollableTabRow(selectedTabIndex = pagerState.currentPage, containerColor = AppBg, edgePadding = Spacing.lg) {
                    STATUS_TABS.forEachIndexed { i, (status, label) ->
                        val count = history.count { it.status == status }
                        Tab(
                            selected = pagerState.currentPage == i,
                            onClick = { scope.launch { pagerState.animateScrollToPage(i) } },
                            text = { Text(if (count > 0) "$label ($count)" else label, fontSize = 13.sp) }
                        )
                    }
                }
            }
            if (history.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RkrIllustrationImage(RkrIllustration.EmptyNotification, Modifier.size(160.dp, 128.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Belum ada saran pemindahan draft. Saran akan muncul di sini apabila terdapat draft yang kata kuncinya sesuai dengan salah satu Ruang Kerja Anda.",
                            color = AppTextDim, fontSize = 13.sp, textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                    val status = STATUS_TABS[page].first
                    val filtered = remember(history, status) { history.filter { it.status == status } }
                    val grouped = remember(filtered) { groupSuggestionsByDay(filtered) }
                    if (filtered.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "Tidak ada saran berstatus \"${STATUS_TABS[page].second}\" saat ini.",
                                color = AppTextDim, fontSize = 13.sp, textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm)) {
                            grouped.forEach { (label, items) ->
                                item(key = "header_$label") {
                                    Text(
                                        label, color = AppTextDim, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = Spacing.md, bottom = Spacing.sm)
                                    )
                                }
                                items(items, key = { it.id }) { s ->
                                    SuggestionRow(s, onClick = { onReopenSuggestion(s) })
                                }
                            }
                            item { Spacer(Modifier.height(Spacing.lg)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(s: DraftSuggestion, onClick: () -> Unit) {
    val actionable = s.status == "SEEN" || s.status == "SNOOZED" || s.status == "PENDING"
    val (icon, desc) = when (s.status) {
        "ACCEPTED" -> "✓" to "Telah dipindahkan ke ${s.workspaceNameSnapshot}${s.resolvedChapterNameSnapshot?.let { " / $it" } ?: ""}"
        "DISMISSED" -> "✕" to "Diabaikan — sebelumnya ${if (s.confidence == "HIGH") "cocok dengan" else "ada kaitan dengan"} ${s.workspaceNameSnapshot}"
        "SNOOZED" -> "⏱" to "Ditunda — ${if (s.confidence == "HIGH") "cocok dengan" else "ada kaitan dengan"} ${s.workspaceNameSnapshot}"
        else -> "💡" to "${if (s.confidence == "HIGH") "Cocok dengan" else "Ada kaitan dengan"} ${s.workspaceNameSnapshot}"
    }
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (actionable) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = Spacing.sm)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Text(icon, fontSize = 15.sp)
            Column(Modifier.weight(1f)) {
                Text(desc, color = if (actionable) AppText else AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp)
                Text(
                    "\"${draftDisplayTitle(s.draftTitleSnapshot, s.draftContentSnapshot)}\"",
                    color = AppTextDim, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
    HorizontalDivider(color = AppBorder)
}

private fun groupSuggestionsByDay(list: List<DraftSuggestion>): List<Pair<String, List<DraftSuggestion>>> {
    val todayStr = DateUtils.formatDisplayDate(System.currentTimeMillis())
    val yesterdayStr = DateUtils.formatDisplayDate(System.currentTimeMillis() - 86_400_000L)
    return list
        .sortedByDescending { it.updatedAt }
        .groupBy { DateUtils.formatDisplayDate(it.updatedAt) }
        .toList()
        .sortedByDescending { (_, items) -> items.maxOf { it.updatedAt } }
        .map { (dateStr, items) ->
            val label = when (dateStr) { todayStr -> "Hari ini"; yesterdayStr -> "Kemarin"; else -> dateStr }
            label to items
        }
}

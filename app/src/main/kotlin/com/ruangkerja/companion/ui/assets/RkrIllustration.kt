package com.ruangkerja.companion.ui.assets

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.vectorResource
import com.ruangkerja.companion.R
import com.ruangkerja.companion.ui.theme.AppAccent
import com.ruangkerja.companion.ui.theme.AppBgCard
import com.ruangkerja.companion.ui.theme.AppBgMuted
import com.ruangkerja.companion.ui.theme.AppText
import com.ruangkerja.companion.ui.theme.AppTextMuted
import com.ruangkerja.companion.ui.theme.LocalIsDark

enum class RkrIllustration(@DrawableRes val res: Int) {
    WelcomeWorkspace(R.drawable.es_01_welcome_workspace),
    EmptyWorkspace(R.drawable.es_02_empty_workspace),
    EmptyBab(R.drawable.es_03_empty_bab),
    EmptySearch(R.drawable.es_04_empty_search),
    EmptyFavorite(R.drawable.es_05_empty_favorite),
    EmptyDraft(R.drawable.es_06_empty_draft),
    EmptyActivity(R.drawable.es_07_empty_activity),
    EmptyTasks(R.drawable.es_08_empty_tasks),
    EmptyFlashcard(R.drawable.es_09_empty_flashcard),
    EmptySummary(R.drawable.es_10_empty_summary),
    EmptyMindMap(R.drawable.es_11_empty_mindmap),
    EmptyChat(R.drawable.es_12_empty_chat),
    EmptyNotification(R.drawable.es_13_empty_notification);
}

@Composable
fun rememberRkrIllustrationPalette(): RkrIllustrationPalette {
    val surface = if (LocalIsDark.current) AppBgMuted else AppBgCard
    val text = AppText
    val textMuted = AppTextMuted
    val accent = AppAccent
    return remember(surface, text, textMuted, accent) {
        RkrIllustrationPalette.from(surface, text, textMuted, accent)
    }
}

@Composable
fun RkrIllustrationImage(
    illustration: RkrIllustration,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val base = ImageVector.vectorResource(illustration.res)
    val palette = rememberRkrIllustrationPalette()
    val themed = remember(base, palette) { base.recolored(palette::map) }
    Image(rememberVectorPainter(themed), contentDescription, modifier)
}

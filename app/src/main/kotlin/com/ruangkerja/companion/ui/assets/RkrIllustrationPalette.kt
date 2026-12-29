package com.ruangkerja.companion.ui.assets

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

@Immutable
data class RkrIllustrationPalette(
    val surface: Color,
    val accentFill: Color,
    val accent: Color,
    val accentSoftLine: Color,
    val neutralLine: Color,
    val mutedDot: Color
) {
    fun map(source: Color): Color = when (source) {
        SRC_SURFACE -> surface
        SRC_ACCENT_FILL -> accentFill
        SRC_ACCENT -> accent
        SRC_ACCENT_SOFT_LINE -> accentSoftLine
        SRC_NEUTRAL_LINE -> neutralLine
        SRC_MUTED_DOT -> mutedDot
        else -> source
    }

    companion object {
        val SRC_SURFACE = Color(0xFF232825)
        val SRC_ACCENT_FILL = Color(0xFF173A2E)
        val SRC_ACCENT = Color(0xFF3FD6A0)
        val SRC_ACCENT_SOFT_LINE = Color(0xFF9BC4AE)
        val SRC_NEUTRAL_LINE = Color(0xFF46504A)
        val SRC_MUTED_DOT = Color(0xFF5E8A74)

        fun from(surface: Color, text: Color, textMuted: Color, accent: Color): RkrIllustrationPalette =
            RkrIllustrationPalette(
                surface = surface,
                accentFill = lerp(surface, accent, 0.18f),
                accent = accent,
                accentSoftLine = lerp(accent, text, 0.35f),
                neutralLine = lerp(surface, textMuted, 0.40f),
                mutedDot = lerp(accent, surface, 0.45f)
            )
    }
}

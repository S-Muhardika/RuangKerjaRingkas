package com.ruangkerja.companion.ui.theme
import androidx.compose.ui.graphics.Color

enum class AccentChoice(val label: String, val dark: Color, val light: Color) {
    INDIGO     ("Indigo",     Color(0xFF818CF8), Color(0xFF4F46E5)),
    TEAL       ("Teal",       Color(0xFF2DD4BF), Color(0xFF0F766E)),
    BLUE       ("Blue",       Color(0xFF60A5FA), Color(0xFF2563EB)),
    VIOLET     ("Violet",     Color(0xFFA78BFA), Color(0xFF7C3AED)),
    EMERALD    ("Emerald",    Color(0xFF34D399), Color(0xFF047857)),
    TERRACOTTA ("Terracotta", Color(0xFFDE7550), Color(0xFF953C1C)),
}

val DarkBg        = Color(0xFF121212)
val DarkBgCard    = Color(0xFF191919)
val DarkBgAccent  = Color(0xFF262626)
val DarkText      = Color(0xFFFAFAF9)
val DarkTextMuted = Color(0xFFA8A29E)
val DarkBorder    = Color(0xFF404040)

val LightBg        = Color(0xFFFAFAF9)
val LightBgCard    = Color(0xFFFFFFFF)
val LightBgMuted   = Color(0xFFF5F5F4)
val LightText      = Color(0xFF1C1917)
val LightTextMuted = Color(0xFF57534E)
val LightBorder    = Color(0xFFE7E5E4)

val Danger       = Color(0xFFF43F5E)
val DangerDark   = Color(0xFFFB7185)
val Success      = Color(0xFF10B981)
val Warn         = Color(0xFFF59E0B)

val DangerLight       = Color(0xFFE11D48)
val DangerTextLight   = Color(0xFFBE123C)
val SuccessTextLight  = Color(0xFF047857)
val WarnTextLight     = Color(0xFFB45309)

val IdentitySpectrum = listOf(
    Color(0xFF6366F1),
    Color(0xFF0D9488),
    Color(0xFF2563EB),
    Color(0xFF7C3AED),
    Color(0xFF059669),
    Color(0xFFF59E0B)
)
fun identityColorFor(key: String): Color {
    val idx = key.fold(0) { acc, c -> acc + c.code }
    return IdentitySpectrum[idx % IdentitySpectrum.size]
}

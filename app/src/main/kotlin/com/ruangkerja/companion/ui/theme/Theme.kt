package com.ruangkerja.companion.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalIsDark    = compositionLocalOf { true }
val LocalAppAccent = compositionLocalOf { AccentChoice.EMERALD }

enum class ThemeMode { LIGHT, DARK, AUTO }

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accent: AccentChoice = AccentChoice.EMERALD,
    language: AppLanguage = AppLanguage.ID,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK  -> true
        ThemeMode.AUTO  -> systemDark
    }
    val accentColor     = if (isDark) accent.dark else accent.light
    val accentSoftColor = accentColor.copy(alpha = 0.15f)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary            = accentColor,
            // [UBAH, 21 Okt] Dulu 0xFF1C1917 (stone-900, warm) — disamain ke neutralisasi
            // DarkBgCard di Color.kt (lihat catatan di sana), dipakai di sini juga biar teks/ikon
            // di atas tombol primary & state error gak ninggalin rona hangat sendirian.
            onPrimary          = Color(0xFF191919),
            primaryContainer   = accentSoftColor,
            background         = DarkBg,
            onBackground       = DarkText,
            surface            = DarkBgCard,
            onSurface          = DarkText,
            surfaceVariant     = DarkBgAccent,
            onSurfaceVariant   = DarkTextMuted,
            outline            = DarkBorder,
            outlineVariant     = DarkBorder.copy(alpha = 0.5f),
            error              = DangerDark,
            onError            = Color(0xFF191919),
            scrim              = Color(0xFF000000).copy(alpha = 0.5f),
            // [BARU, 17 Des — audit UI U-5] Peran wadah Material yang dulu tidak diisi (bawaan
            // Material 3 bernuansa ungu-kebiruan) dipetakan ke palet netral: DropdownMenu memakai
            // surfaceContainer, Switch (trek mati) memakai surfaceContainerHighest.
            surfaceContainerLowest  = DarkBg,
            surfaceContainerLow     = DarkBgCard,
            surfaceContainer        = DarkBgAccent,
            surfaceContainerHigh    = DarkBgAccent,
            surfaceContainerHighest = DarkBorder,
        )
    } else {
        lightColorScheme(
            primary            = accentColor,
            onPrimary          = Color.White,
            primaryContainer   = accentSoftColor,
            background         = LightBg,
            onBackground       = LightText,
            surface            = LightBgCard,
            onSurface          = LightText,
            surfaceVariant     = LightBgMuted,
            onSurfaceVariant   = LightTextMuted,
            outline            = LightBorder,
            outlineVariant     = LightBorder.copy(alpha = 0.6f),
            // [UBAH, 17 Des — U-2] Danger (F43F5E) -> DangerLight (E11D48): putih di atas `error`
            // dulu 3,67:1, sekarang 4,70:1.
            error              = DangerLight,
            onError            = Color.White,
            scrim              = Color(0xFF000000).copy(alpha = 0.4f),
            surfaceContainerLowest  = LightBgCard,
            surfaceContainerLow     = LightBgCard,
            surfaceContainer        = LightBgMuted,
            surfaceContainerHigh    = LightBgMuted,
            surfaceContainerHighest = LightBorder,
        )
    }

    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        window.statusBarColor       = colorScheme.background.toArgb()
        window.navigationBarColor   = colorScheme.surface.toArgb()
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars     = !isDark
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
    }

    CompositionLocalProvider(
        LocalIsDark       provides isDark,
        LocalAppAccent    provides accent,
        LocalAppLanguage  provides language
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = AppTypography, shapes = AppShapes, content = content)
    }
}

// [BARU, 17 Des — audit UI U-3] Bentuk komponen Material (menu, snackbar, chip, pemilih tanggal)
// dulu memakai bawaan Material 3 (4 sampai 28dp) dan tidak mengikuti token Radius. Sekarang satu
// skala: kontrol/kartu 8dp, lapisan modal 16dp. Dialog dan lembar bawah sudah memberi `shape`
// sendiri (Radius.dialog), jadi tidak berubah; FloatingActionButton (large) tetap 16dp.
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.control),
    small      = RoundedCornerShape(Radius.control),
    medium     = RoundedCornerShape(Radius.card),
    large      = RoundedCornerShape(Radius.dialog),
    extraLarge = RoundedCornerShape(Radius.dialog),
)

// ── Shorthand aliases — otomatis switch light/dark ────────
val AppBg          @Composable get() = MaterialTheme.colorScheme.background
val AppBgCard      @Composable get() = MaterialTheme.colorScheme.surface
val AppBgMuted     @Composable get() = MaterialTheme.colorScheme.surfaceVariant
val AppText        @Composable get() = MaterialTheme.colorScheme.onBackground
val AppTextMuted   @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
// [UBAH, 17 Des — U-2] alpha 0,45 -> 0,50 (gelap) / 0,62 (terang): kontras terendah di latar, kartu,
// dan BgMuted dulu 4,10 (gelap) dan 2,85 (terang), sekarang >= 4,74 di keduanya. Tetap lebih redup
// dari AppTextMuted, jadi hierarki teks utama > muted > dim terjaga.
const val TEXT_DIM_ALPHA_DARK  = 0.50f
const val TEXT_DIM_ALPHA_LIGHT = 0.62f
val AppTextDim     @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = if (LocalIsDark.current) TEXT_DIM_ALPHA_DARK else TEXT_DIM_ALPHA_LIGHT)
val AppBorder      @Composable get() = MaterialTheme.colorScheme.outline
val AppAccent      @Composable get() = MaterialTheme.colorScheme.primary
val AppAccentSoft  @Composable get() = MaterialTheme.colorScheme.primaryContainer

// [BARU, 17 Des — U-2] Warna semantik untuk TEKS (>= 4,5:1 di kedua tema). Untuk ikon/titik/latar
// tint tetap pakai Danger / Success / Warn (Color.kt).
val AppDanger      @Composable get() = if (LocalIsDark.current) DangerDark else DangerTextLight
val AppSuccess     @Composable get() = if (LocalIsDark.current) Success else SuccessTextLight
val AppWarn        @Composable get() = if (LocalIsDark.current) Warn else WarnTextLight

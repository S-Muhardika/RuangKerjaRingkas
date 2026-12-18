package com.ruangkerja.companion.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [BARU, 17 Des — v2.2.133, audit UI U-2] Mengunci kontras WCAG 2.1 AA (4,5:1 untuk teks, tombol,
 * dan ikon bermakna) pada pasangan warna tema, supaya perubahan palet di kemudian hari tidak
 * diam-diam menurunkannya lagi. Murni JVM. Belum dijalankan di sandbox (tanpa compiler);
 * jalankan `:app:testDebugUnitTest`.
 */
class ThemeContrastTest {

    private fun channel(x: Float): Double {
        val d = x.toDouble()
        return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
    }

    private fun luminance(c: Color): Double =
        0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    /** fg dengan alpha di atas bg (campuran per kanal, seperti Compose). */
    private fun over(fg: Color, bg: Color, alpha: Float): Color = Color(
        red = fg.red * alpha + bg.red * (1f - alpha),
        green = fg.green * alpha + bg.green * (1f - alpha),
        blue = fg.blue * alpha + bg.blue * (1f - alpha)
    )

    private val lightBackgrounds = listOf(LightBg, LightBgCard, LightBgMuted)
    private val darkBackgrounds = listOf(DarkBg, DarkBgCard, DarkBgAccent)
    private val onPrimaryDark = Color(0xFF191919)  // sama dengan onPrimary skema gelap di Theme.kt
    private val minimum = 4.5

    private fun assertAa(name: String, fg: Color, bg: Color) {
        val ratio = contrast(fg, bg)
        assertTrue("$name: kontras ${"%.2f".format(ratio)} < $minimum", ratio >= minimum)
    }

    @Test
    fun `tombol aksen terang - putih di atas aksen lolos AA`() {
        AccentChoice.values().forEach { assertAa("putih di atas ${it.label} terang", Color.White, it.light) }
    }

    @Test
    fun `tombol aksen gelap - onPrimary di atas aksen lolos AA`() {
        AccentChoice.values().forEach { assertAa("onPrimary di atas ${it.label} gelap", onPrimaryDark, it.dark) }
    }

    @Test
    fun `aksen sebagai teks lolos AA di semua latar kedua tema`() {
        AccentChoice.values().forEach { a ->
            lightBackgrounds.forEach { assertAa("${a.label} terang sebagai teks", a.light, it) }
            darkBackgrounds.forEach { assertAa("${a.label} gelap sebagai teks", a.dark, it) }
        }
    }

    @Test
    fun `teks muted lolos AA di semua latar`() {
        lightBackgrounds.forEach { assertAa("LightTextMuted", LightTextMuted, it) }
        darkBackgrounds.forEach { assertAa("DarkTextMuted", DarkTextMuted, it) }
    }

    @Test
    fun `teks redup (AppTextDim) lolos AA di semua latar`() {
        lightBackgrounds.forEach { assertAa("AppTextDim terang", over(LightText, it, TEXT_DIM_ALPHA_LIGHT), it) }
        darkBackgrounds.forEach { assertAa("AppTextDim gelap", over(DarkText, it, TEXT_DIM_ALPHA_DARK), it) }
    }

    @Test
    fun `teks redup tetap lebih redup dari teks muted`() {
        lightBackgrounds.forEach {
            assertTrue(contrast(over(LightText, it, TEXT_DIM_ALPHA_LIGHT), it) < contrast(LightTextMuted, it))
        }
        darkBackgrounds.forEach {
            assertTrue(contrast(over(DarkText, it, TEXT_DIM_ALPHA_DARK), it) < contrast(DarkTextMuted, it))
        }
    }

    @Test
    fun `warna semantik sebagai teks lolos AA`() {
        lightBackgrounds.forEach {
            assertAa("DangerTextLight", DangerTextLight, it)
            assertAa("SuccessTextLight", SuccessTextLight, it)
            assertAa("WarnTextLight", WarnTextLight, it)
        }
        darkBackgrounds.forEach {
            assertAa("DangerDark", DangerDark, it)
            assertAa("Success gelap", Success, it)
            assertAa("Warn gelap", Warn, it)
        }
    }

    @Test
    fun `tombol bahaya - teks di atas warna error lolos AA`() {
        assertAa("putih di atas DangerLight (error terang)", Color.White, DangerLight)
        assertAa("onError di atas DangerDark (error gelap)", onPrimaryDark, DangerDark)
    }
}

package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*

// ════════════════════════════════════════════════════════════════════════════════════════════
// [BARU, 8 Des — v2.2.119, logo penyedia login] Tombol masuk dengan logo penyedia.
//
// Logo resmi Google, Discord, dan Facebook TIDAK ikut di kode ini: itu merek dagang masing-masing dan tiap penyedia punya
// aturan pemakaian sendiri (tombol "Masuk dengan Google", logo Discord, logo "f" Facebook). Berkas logo resmi diunduh pemilik
// proyek dari halaman merek penyedia dan diletakkan di `app/src/main/res/drawable/` dengan nama persis di [LoginBrand.fileName].
// Logo dicari saat aplikasi berjalan (bukan lewat `R.drawable.x`), jadi aplikasi TETAP terbangun dan berjalan walau berkas
// belum ada: tombolnya memakai ikon umum sebagai pengganti. Berkas logo sengaja BUKAN berawalan `ic_` (itu ikon garis putih
// milik RkrAssetResourcesTest) melainkan `brand_`.
// ════════════════════════════════════════════════════════════════════════════════════════════

/** Penyedia masuk yang punya logo. `fileName` = nama berkas drawable (tanpa ekstensi) yang disediakan pemilik proyek. */
internal enum class LoginBrand(val fileName: String?) {
    Google("brand_google"),
    Discord("brand_discord"),
    Facebook("brand_facebook"),
    /** Email tidak punya merek; memakai ikon surat RKR (`ic_mail`) yang selalu ada. */
    Email(null)
}

/** Logo penyedia bila berkasnya ada; bila tidak, ikon umum "masuk" yang ikut diwarnai tema. */
@Composable
internal fun LoginBrandIcon(brand: LoginBrand, modifier: Modifier = Modifier.size(18.dp)) {
    val context = LocalContext.current
    val resId = remember(brand) {
        brand.fileName?.let { context.resources.getIdentifier(it, "drawable", context.packageName) } ?: 0
    }
    when {
        brand == LoginBrand.Email -> Icon(RkrIcon.Mail.vector(), null, modifier, tint = AppText)
        resId != 0 -> Image(painterResource(resId), contentDescription = null, modifier = modifier)
        else -> Icon(RkrIcon.Login.vector(), null, modifier, tint = AppText)
    }
}

/**
 * Tombol seragam untuk semua cara masuk: bentuk pil, logo di kiri teks, isi di tengah.
 * [UBAH, 12 Des — v2.2.125, tampilan baru halaman Akun] Dulu persegi bergaris tinggi 44dp. `light` = isi putih dengan teks
 * gelap (dipakai tombol Google, mengikuti tampilan tombol masuk Google); lainnya berisi warna kartu dengan garis tipis.
 */
@Composable
internal fun LoginBrandButton(
    text: String, brand: LoginBrand, onClick: () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true, loading: Boolean = false, light: Boolean = false
) {
    val container = if (light) Color.White else AppBgCard
    val content = if (light) Color(0xFF1F1F1F) else AppText
    OutlinedButton(
        onClick = onClick, modifier = modifier.fillMaxWidth().height(52.dp), enabled = enabled && !loading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = container, contentColor = content,
            disabledContainerColor = container, disabledContentColor = content.copy(alpha = 0.55f)
        ),
        border = if (light) null else BorderStroke(1.dp, AppBorder)
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = AppAccent)
        else LoginBrandIcon(brand, Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, fontWeight = FontWeight.Medium, fontSize = 16.sp)
    }
}

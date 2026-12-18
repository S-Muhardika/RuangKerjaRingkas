package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.auth.SocialProvider
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*

// ═════════════════════════════════════════════════════════════════
// [BARU, 12 Des — v2.2.125, tampilan baru halaman Akun] Tampilan halaman Akun saat BELUM masuk: ikon besar, judul, daftar
// manfaat, tombol Google (putih), pembatas "atau gunakan metode lain", lalu Discord, Facebook, dan Email. Dulu tampilan ini
// berupa satu kartu pengaturan berisi baris "Belum Masuk" dan empat tombol persegi di dalam AkunGroup.
//
// Hanya tampilan: seluruh aksi (masuk Google, masuk sosial, buka form email) dan seluruh status (memuat, galat, pemberitahuan)
// tetap berasal dari [AkunUi]/[MasukUi] seperti sebelumnya, sehingga tidak ada aturan masuk yang tertulis dua kali.
// ═════════════════════════════════════════════════════════════════

@Composable
internal fun AkunMasukHero(akun: AkunUi, onEmail: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val loading by akun.authLoading.collectAsState()
    val error by akun.authError.collectAsState()
    val masukLoading by akun.masuk.loading.collectAsState()
    val masukError by akun.masuk.error.collectAsState()
    val masukNotice by akun.masuk.notice.collectAsState()
    val busy = loading || masukLoading

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        // Ikon awan putus dalam lencana bersudut membulat.
        Box(
            Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(AppAccentSoft)
                .border(1.dp, AppAccent.copy(alpha = 0.25f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(RkrIcon.CloudOff.vector(), null, tint = AppAccent, modifier = Modifier.size(30.dp)) }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Belum Masuk", color = AppText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("Akun & Sinkronisasi • Opsional", color = AppTextMuted, fontSize = 14.sp)
        }
        Text("Semua fitur tetap berjalan penuh tanpa login.", color = AppTextMuted, fontSize = 14.sp, lineHeight = 20.sp)

        // Manfaat masuk. Kalimatnya sengaja mengikuti perilaku nyata: sinkron berjalan sekali sesudah masuk dan lewat tombol
        // "Sinkron" (tidak otomatis tiap aplikasi dibuka), jadi tidak ditulis "otomatis".
        Column(
            Modifier.fillMaxWidth().background(AppBgCard, RoundedCornerShape(Radius.dialog)).border(1.dp, AppBorder, RoundedCornerShape(Radius.dialog)).padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            ManfaatBaris(check = true, teks = "Sinkronkan data & progres ke cloud")
            ManfaatBaris(check = false, teks = "Gunakan fitur AI bawaan untuk meringkas dan berdiskusi")
            ManfaatBaris(check = true, teks = "Akses data yang sama di perangkat mana saja")
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            LoginBrandButton(
                text = if (loading) "Menghubungkan…" else "Masuk dengan Google",
                brand = LoginBrand.Google,
                onClick = { akun.masuk.clearMessages(); akun.signInWithGoogle(context) },
                enabled = !busy, loading = loading, light = true
            )
            Row(Modifier.fillMaxWidth().padding(vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(Modifier.weight(1f), color = AppBorder)
                Text("atau gunakan metode lain", color = AppTextMuted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = Spacing.md))
                HorizontalDivider(Modifier.weight(1f), color = AppBorder)
            }
            // Tombol sosial membuka peramban lalu kembali lewat AuthCallbackActivity.
            SocialProvider.values().forEach { provider ->
                LoginBrandButton(
                    text = "Masuk dengan ${provider.label}",
                    brand = when (provider) {
                        SocialProvider.Discord -> LoginBrand.Discord
                        SocialProvider.Facebook -> LoginBrand.Facebook
                    },
                    onClick = { akun.masuk.signInWithSocial(provider) },
                    enabled = !busy
                )
            }
            LoginBrandButton(text = "Masuk dengan Email", brand = LoginBrand.Email, onClick = onEmail, enabled = !busy)
        }

        if (masukLoading) {
            Text("Menunggu proses masuk… Selesaikan di peramban, lalu kembali ke aplikasi.", color = AppTextMuted, fontSize = 12.sp, lineHeight = 17.sp)
        }
        masukNotice?.let { Text(it, color = AppTextMuted, fontSize = 12.sp, lineHeight = 17.sp) }
        (masukError ?: error)?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, lineHeight = 17.sp) }

        // Catatan kaki. Hanya Kebijakan Privasi yang disebut karena hanya itu yang punya halaman (Ketentuan Layanan belum ada).
        // "Tidak dihapus saat masuk" benar: data lokal baru dihapus lewat "Pindah ke Akun Ini", setelah konfirmasi dan cadangan.
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text("Data di perangkat ini tidak dihapus saat Anda masuk.", color = AppTextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Dengan masuk, Anda menyetujui ", color = AppTextMuted, fontSize = 12.sp)
                Text(
                    "Kebijakan Privasi", color = AppAccent, fontSize = 12.sp, textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { runCatching { uriHandler.openUri(LegalLinks.PRIVACY_POLICY) } }
                )
            }
        }
    }
}

/** Satu baris manfaat: lingkaran bercentang (atau ikon kilau untuk fitur AI) lalu teks. */
@Composable
private fun ManfaatBaris(check: Boolean, teks: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        if (check) {
            Box(Modifier.size(22.dp).background(AppAccent, CircleShape), contentAlignment = Alignment.Center) {
                Icon(RkrIcon.Check.vector(), null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
            }
        } else {
            Icon(RkrIcon.Sparkles.vector(), null, tint = AppAccent, modifier = Modifier.size(22.dp))
        }
        Text(teks, color = AppText, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
    }
}

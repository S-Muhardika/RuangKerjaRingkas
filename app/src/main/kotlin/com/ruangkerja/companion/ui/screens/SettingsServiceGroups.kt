package com.ruangkerja.companion.ui.screens

// [BARU, v2.2.159] Halaman Penggunaan AI dan Koneksi.
// [UBAH, v2.2.160] Kuota akun dan perangkat digabung jadi satu angka.

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.auth.GoogleCalendarAuth
import com.ruangkerja.companion.network.AiException
import com.ruangkerja.companion.network.AiQuota
import com.ruangkerja.companion.network.AiSettings
import com.ruangkerja.companion.network.AiUsage
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Jam setempat saat kuota diatur ulang: server menghitung per hari UTC. */
private fun resetTimeLabel(): String {
    val day = 86_400_000L
    val next = (System.currentTimeMillis() / day + 1) * day
    return SimpleDateFormat("HH.mm", Locale.getDefault()).format(Date(next))
}

// ── Halaman Penggunaan AI ─────────────────────────────────
@Composable
internal fun PenggunaanGroup(ai: AiSettings) {
    var usage by remember { mutableStateOf<AiUsage?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(attempt) {
        usage = null
        error = null
        try {
            usage = ai.usage()
        } catch (e: CancellationException) {
            throw e
        } catch (e: AiException) {
            error = e.message
        } catch (e: Exception) {
            error = "Data pemakaian tidak dapat dimuat."
        }
    }

    SettingsCard {
        val data = usage
        val failure = error
        when {
            data != null -> {
                // Server membatasi per akun dan per perangkat dengan cara hitung berbeda; yang ditampilkan hanya batas
                // yang paling cepat habis, supaya pengguna melihat satu angka saja.
                val quota = if (data.account.left <= data.device.left) data.account else data.device
                Text("Sisa permintaan hari ini", color = AppTextMuted, fontSize = 12.sp)
                Text("${quota.left}", color = AppText, fontWeight = FontWeight.Bold, fontSize = 32.sp)
                Spacer(Modifier.height(Spacing.sm))
                QuotaBar(quota)
                Spacer(Modifier.height(Spacing.md))
                Text(
                    "Diatur ulang setiap hari pukul ${resetTimeLabel()}. API key milik sendiri tidak mengurangi kuota ini.",
                    color = AppTextMuted, fontSize = 12.sp, lineHeight = 16.sp
                )
                Spacer(Modifier.height(Spacing.md))
                GhostBtn("Muat Ulang", { attempt++ }, modifier = Modifier.fillMaxWidth(), icon = RkrIcon.Sync.vector())
            }
            failure != null -> {
                Text(failure, color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(Spacing.md))
                GhostBtn("Coba Lagi", { attempt++ }, modifier = Modifier.fillMaxWidth())
            }
            else -> Text("Memuat…", color = AppTextMuted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun QuotaBar(quota: AiQuota) {
    Text("${minOf(quota.count, quota.cap)} dari ${quota.cap} terpakai", color = AppTextMuted, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    LinearProgressIndicator(
        progress = { if (quota.cap > 0) (quota.count.toFloat() / quota.cap).coerceIn(0f, 1f) else 0f },
        modifier = Modifier.fillMaxWidth(), color = AppAccent, trackColor = AppBgMuted
    )
}

// ── Halaman Koneksi ───────────────────────────────────────
@Composable
internal fun KoneksiGroup() {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var connected by remember { mutableStateOf<Boolean?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { connected = GoogleCalendarAuth.getAccessTokenSilently(context) != null }

    fun handle(outcome: GoogleCalendarAuth.AuthOutcome) {
        when (outcome) {
            is GoogleCalendarAuth.AuthOutcome.Authorized -> { connected = true; message = null }
            is GoogleCalendarAuth.AuthOutcome.Failed -> message = outcome.message
            is GoogleCalendarAuth.AuthOutcome.NeedsConsent -> {}
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        handle(GoogleCalendarAuth.resultFromIntent(context, result.data))
    }

    SettingsCard {
        SettingsRow(
            icon = RkrIcon.Calendar.vector(),
            title = "Google Kalender",
            desc = when (connected) {
                null -> "Memeriksa…"
                true -> "Tersambung"
                false -> "Belum tersambung"
            }
        ) {
            if (connected == false) GhostBtn("Sambungkan", {
                scope.launch {
                    val outcome = GoogleCalendarAuth.authorize(context)
                    if (outcome is GoogleCalendarAuth.AuthOutcome.NeedsConsent) launcher.launch(outcome.intentSenderRequest)
                    else handle(outcome)
                }
            })
        }
        message?.let { Text(it, color = AppWarn, fontSize = 12.sp, lineHeight = 16.sp) }
        if (connected == true) {
            SettingsDivider()
            Text(
                "Untuk memutuskan sambungan, cabut akses aplikasi ini dari akun Google Anda.",
                color = AppTextMuted, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(vertical = Spacing.md)
            )
            GhostBtn("Kelola di Akun Google", { uriHandler.openUri("https://myaccount.google.com/connections") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

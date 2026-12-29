package com.ruangkerja.companion.ui.screens

// [BARU, v2.2.159] Halaman Penggunaan AI dan Koneksi.
// [UBAH, v2.2.161] Halaman Koneksi mendapat Google Drive (cadangkan dan pulihkan).
// [UBAH, v2.2.160] Kuota akun dan perangkat digabung jadi satu angka.

import android.net.Uri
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
import com.ruangkerja.companion.auth.GoogleDriveAuth
import com.ruangkerja.companion.network.DriveBackup
import com.ruangkerja.companion.network.GoogleDriveService
import com.ruangkerja.companion.network.AiException
import com.ruangkerja.companion.network.AiQuota
import com.ruangkerja.companion.network.AiSettings
import com.ruangkerja.companion.network.AiUsage
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File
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
internal fun KoneksiGroup(dataOps: SettingsData) {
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

    DriveCard(dataOps)
}

// ── Google Drive ──────────────────────────────────────────
@Composable
private fun DriveCard(dataOps: SettingsData) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<DriveBackup?>(null) }

    fun handle(outcome: GoogleDriveAuth.AuthOutcome) {
        when (outcome) {
            is GoogleDriveAuth.AuthOutcome.Authorized -> { token = outcome.accessToken; status = null }
            is GoogleDriveAuth.AuthOutcome.Failed -> status = outcome.message
            is GoogleDriveAuth.AuthOutcome.NeedsConsent -> {}
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        handle(GoogleDriveAuth.resultFromIntent(context, result.data))
    }
    // Saat halaman dibuka hanya memeriksa: layar izin baru muncul setelah tombol Sambungkan ditekan.
    LaunchedEffect(Unit) {
        val outcome = GoogleDriveAuth.authorize(context)
        if (outcome is GoogleDriveAuth.AuthOutcome.Authorized) token = outcome.accessToken
        checking = false
    }

    /** Ambil token baru (token lama bisa kedaluwarsa), lalu jalankan [block]. */
    fun withDrive(progress: String, block: suspend (String) -> Unit) {
        busy = true
        status = progress
        scope.launch {
            try {
                val outcome = GoogleDriveAuth.authorize(context)
                if (outcome is GoogleDriveAuth.AuthOutcome.Authorized) block(outcome.accessToken)
                else { token = null; status = "Sambungkan Google Drive lagi." }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = e.message ?: "Gagal menghubungi Google Drive."
            } finally {
                busy = false
            }
        }
    }

    SettingsCard {
        SettingsRow(
            icon = RkrIcon.CloudDone.vector(),
            title = "Google Drive",
            desc = when {
                checking -> "Memeriksa…"
                token != null -> "Tersambung"
                else -> "Belum tersambung"
            }
        ) {
            if (!checking && token == null) GhostBtn("Sambungkan", {
                scope.launch {
                    val outcome = GoogleDriveAuth.authorize(context)
                    if (outcome is GoogleDriveAuth.AuthOutcome.NeedsConsent) launcher.launch(outcome.intentSenderRequest)
                    else handle(outcome)
                }
            })
        }
        if (token != null) {
            SettingsDivider()
            Text(
                "Tiap Workspace disimpan sebagai PDF yang bisa dibaca di Drive, beserta satu berkas .zip (termasuk foto catatan) untuk memulihkan data. Aplikasi hanya dapat melihat berkas yang dibuatnya sendiri.",
                color = AppTextMuted, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(vertical = Spacing.md)
            )
            GhostBtn("Cadangkan Sekarang", {
                withDrive("Mengunggah cadangan…") { access ->
                    val folderId = GoogleDriveService.folder(access)
                    val file = dataOps.buildExportFile()
                    try {
                        GoogleDriveService.upload(access, folderId, file)
                    } finally {
                        file.delete()
                    }
                    status = "Menyiapkan PDF…"
                    val pdfs = dataOps.buildReportPdfFiles()
                    try {
                        pdfs.forEachIndexed { index, pdf ->
                            status = "Mengunggah PDF ${index + 1} dari ${pdfs.size}…"
                            GoogleDriveService.putPdf(access, folderId, pdf)
                        }
                    } finally {
                        pdfs.forEach { it.delete() }
                    }
                    status = "Tersimpan di folder Ruang Kerja Ringkas pada Google Drive."
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.Upload.vector())
            Spacer(Modifier.height(Spacing.sm))
            GhostBtn("Pulihkan Cadangan Terbaru", {
                withDrive("Mencari cadangan…") { access ->
                    pending = GoogleDriveService.latest(access)
                    status = if (pending == null) "Belum ada cadangan di Google Drive." else null
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !busy, icon = RkrIcon.Download.vector())
        }
        status?.let { Text(it, color = AppTextMuted, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = Spacing.sm)) }
    }

    pending?.let { backup ->
        AlertDialog(
            onDismissRequest = { pending = null },
            containerColor = AppBgCard,
            title = { Text("Pulihkan cadangan?", color = AppText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "${backup.name}\n\nData dengan ID yang sama di perangkat ini akan ditimpa isi cadangan. Data lain tidak dihapus.",
                    color = AppTextMuted, lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pending = null
                    withDrive("Memulihkan…") { access ->
                        val file = File(context.cacheDir, "drive-restore.zip")
                        try {
                            GoogleDriveService.download(access, backup.id, file)
                            val count = dataOps.restoreFromFile(Uri.fromFile(file)).getOrThrow()
                            status = "Cadangan dipulihkan ($count Workspace)."
                        } finally {
                            file.delete()
                        }
                    }
                }) { Text("Pulihkan", color = AppWarn, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Batal", color = AppTextMuted) } }
        )
    }
}

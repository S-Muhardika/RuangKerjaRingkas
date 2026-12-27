package com.ruangkerja.companion.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.BuildConfig
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.util.CrashReport
import com.ruangkerja.companion.util.DiagnosticsPrefs
import com.ruangkerja.companion.util.StartupDiagnostics
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.launch
import com.ruangkerja.companion.ui.assets.*

// [PINDAH, 6 Des — v2.2.111, halaman Akun] Dipindah dari SettingsAccountGroups.kt, yang namanya sudah tidak sesuai
// isinya setelah Akun dipisah dari Pengaturan. Isi dan komentar TIDAK diubah.

// ── Grup: Data & Privasi ──────────────────────────────────
@Composable
internal fun DataGroup(dataOps: SettingsData) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val strings = Str
    var exporting by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var showImportConfirm by remember { mutableStateOf(false) }
    var diagnosticsOn by remember { mutableStateOf(DiagnosticsPrefs.isEnabled(context)) }
    var showReportSample by remember { mutableStateOf(false) }

    // Impor lewat Storage Access Framework (GetContent) — user milih file JSON hasil "Ekspor
    // Data" sebelumnya, hasilnya Uri (bukan path langsung), makanya restoreFromFile terima Uri.
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        importing = true
        scope.launch {
            val result = dataOps.restoreFromFile(uri)
            importing = false
            result.onSuccess { n -> Toast.makeText(context, strings.importSuccess(n), Toast.LENGTH_LONG).show() }
                .onFailure { e -> Toast.makeText(context, strings.importError(e.message ?: "?"), Toast.LENGTH_LONG).show() }
        }
    }

    SettingsGroup(title = "Cadangan", subtitle = Str.groupDataSubtitle) {
        SettingsRow(icon = RkrIcon.Download.vector(), title = Str.exportTitle, desc = Str.exportDesc) {
            GhostBtn(if (exporting) "Menyiapkan…" else "Ekspor", {
                if (!exporting) {
                    exporting = true
                    scope.launch {
                        try {
                            val file = dataOps.buildExportFile()
                            shareExportFile(context, file, "application/zip", "Ekspor Data Ruang Kerja Ringkas")
                        } catch (e: Exception) {
                            Toast.makeText(context, "Gagal mengekspor data: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            exporting = false
                        }
                    }
                }
            }, icon = RkrIcon.Download.vector(), enabled = !exporting)
        }
        SettingsDivider()
        SettingsRow(icon = RkrIcon.Upload.vector(), title = Str.importTitle, desc = Str.importDesc) {
            GhostBtn(if (importing) Str.importingButton else Str.importButton, {
                if (!importing) showImportConfirm = true
            }, icon = RkrIcon.Upload.vector(), enabled = !importing)
        }
    }

    SettingsGroup(title = "Privasi", subtitle = "Apa yang dikirim dari perangkat Anda") {
        // [BARU, 13 Des — v2.2.129] Laporan galat otomatis: BAWAAN MENYALA (keputusan William), dimatikan di sini.
        SettingsRow(
            icon = RkrIcon.Warning.vector(), title = "Laporan Galat Otomatis",
            desc = "Kirim laporan teknis ke pengembang saat aplikasi crash atau macet ketika dibuka. Tanpa catatan, todo, percakapan, atau data akun."
        ) {
            Switch(
                checked = diagnosticsOn,
                onCheckedChange = { diagnosticsOn = it; StartupDiagnostics.setReportingEnabled(context, it) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppAccent, uncheckedThumbColor = Color.White, uncheckedTrackColor = AppBorder)
            )
        }
        SettingsDivider()
        SettingsRow(icon = RkrIcon.File.vector(), title = "Contoh Laporan", desc = "Lihat apa saja yang dikirim, ke mana, dan berapa lama disimpan") {
            GhostBtn("Lihat", { showReportSample = true })
        }
        SettingsDivider()
        // [BARU, 7 Des — v2.2.117] Kebijakan privasi dan petunjuk hapus akun (halaman web; dibuka di peramban).
        SettingsRow(icon = RkrIcon.Link.vector(), title = "Kebijakan Privasi", desc = "Data apa yang diproses dan ke mana dikirim") {
            GhostBtn("Buka", { runCatching { uriHandler.openUri(LegalLinks.PRIVACY_POLICY) } })
        }
        SettingsDivider()
        SettingsRow(icon = RkrIcon.Link.vector(), title = "Hapus Akun dan Data", desc = "Cara menghapus akun, di aplikasi maupun lewat web") {
            GhostBtn("Buka", { runCatching { uriHandler.openUri(LegalLinks.ACCOUNT_DELETION) } })
        }
        SettingsDivider()
        Text(
            "Semua data Anda (catatan, todo, draf, dan lainnya) tersimpan lokal di perangkat Anda secara default. Apabila Anda masuk, sebagian data disinkronkan ke akun cloud milik Anda sendiri. Selain itu, data hanya terkirim ke server saat Anda menggunakan fitur AI, dan laporan galat teknis bila saklar di atas menyala.",
            color = AppTextDim, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = Spacing.sm)
        )
    }

    if (showReportSample) CrashReportSampleDialog(onDismiss = { showReportSample = false })

    // Konfirmasi SEBELUM buka file picker — impor bisa nimpa data yang ID-nya sama, jadi user
    // harus ngerti risikonya dulu (pola sama kayak dialog switch-akun & hapus workspace).
    if (showImportConfirm) {
        AlertDialog(
            onDismissRequest = { showImportConfirm = false },
            containerColor = AppBgCard,
            shape = RoundedCornerShape(Radius.dialog),
            icon = { Icon(RkrIcon.Warning.vector(), null, tint = Warn) },
            title = { Text(Str.importConfirmTitle, color = AppText, fontWeight = FontWeight.Bold) },
            text = { Text(Str.importConfirmText, color = AppTextMuted, lineHeight = 20.sp) },
            confirmButton = {
                TextButton(onClick = { showImportConfirm = false; importLauncher.launch("application/zip") }) {
                    Text(Str.importConfirmButton, color = AppWarn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showImportConfirm = false }) { Text(Str.cancelButton, color = AppTextMuted) } }
        )
    }
}

// ── Halaman Tentang ───────────────────────────────────────
@Composable
internal fun TentangGroup() {
    var showLicenses by remember { mutableStateOf(false) }
    SettingsCard {
        SettingsRow(icon = RkrIcon.Info.vector(), title = "Versi Aplikasi", desc = "Ruang Kerja Ringkas v${BuildConfig.VERSION_NAME}") {}
        SettingsDivider()
        // [BARU, 6 Des — kesiapan rilis] Atribusi lisensi aplikasi dan pustaka pihak ketiga.
        SettingsRow(icon = RkrIcon.File.vector(), title = "Lisensi Sumber Terbuka", desc = "Lisensi aplikasi dan pustaka pihak ketiga") {
            GhostBtn("Lihat", { showLicenses = true })
        }
    }
    if (showLicenses) LicensesDialog(onDismiss = { showLicenses = false })
}

// [BARU, 13 Des — v2.2.129] Menjelaskan secara terbuka apa yang dikirim laporan galat, ke mana, dan berapa lama disimpan,
// lalu menampilkan contoh laporan (data perangkat milik pengguna sendiri, jejak karangan).
@Composable
private fun CrashReportSampleDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val sample = remember { CrashReport.preview(StartupDiagnostics.sampleReport(context)) }
    AppDialog(title = "Contoh Laporan Galat", onDismiss = onDismiss, icon = RkrIcon.Warning.vector()) {
        Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
            Text(
                "Laporan hanya dibuat bila aplikasi crash, atau belum selesai tampil dalam 6 detik saat dibuka. Laporan dikirim saat aplikasi dibuka berikutnya, selama saklar menyala.",
                color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp
            )
            Text("Dikirim ke", color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = Spacing.md))
            Text(
                "Basis data Supabase milik pengembang aplikasi, bukan layanan pihak ketiga. Disimpan 90 hari, lalu dihapus otomatis.",
                color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp
            )
            Text("Isi laporan", color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = Spacing.md))
            Text(
                "Jenis kejadian, versi aplikasi, versi Android, produsen dan model perangkat, waktu kejadian, ID acak khusus laporan galat, serta daftar nama kelas dan fungsi yang sedang berjalan. Pesan galat tidak ikut dikirim.",
                color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp
            )
            Text("Tidak dikirim", color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = Spacing.md))
            Text(
                "Catatan, todo, draf, percakapan, email, nama, dan ID akun. Laporan tidak ditautkan ke akun Anda. Seperti setiap permintaan internet, alamat IP terlihat oleh penyedia infrastruktur.",
                color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp
            )
            Text("Contoh (jejak hanya karangan)", color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = Spacing.md))
            Text(
                sample,
                color = AppTextDim, fontSize = 12.sp, lineHeight = 16.sp, fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(top = Spacing.xs)
            )
        }
        Spacer(Modifier.height(Spacing.md))
        // Tombol uji hanya ada di build debug (yang Anda pasang dari AndroidIDE); tidak muncul di build rilis.
        if (BuildConfig.DEBUG) {
            GhostBtn("Kirim laporan uji (build debug)", {
                StartupDiagnostics.sendTestReport(context)
                Toast.makeText(context, "Laporan uji diantrekan dan dikirim di latar.", Toast.LENGTH_LONG).show()
            })
            Spacer(Modifier.height(Spacing.sm))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { GhostBtn("Tutup", onDismiss) }
    }
}

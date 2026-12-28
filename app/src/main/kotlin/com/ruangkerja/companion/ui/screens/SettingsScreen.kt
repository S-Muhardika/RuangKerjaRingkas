package com.ruangkerja.companion.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.core.content.ContextCompat
import com.ruangkerja.companion.BuildConfig
import com.ruangkerja.companion.auth.AuthUser
import com.ruangkerja.companion.network.AiSettings
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import com.ruangkerja.companion.ui.assets.*

// ── Settings full-screen, mobile-first, list-grouped (pola shadcn Dialog/Settings) ──

// [UBAH, 2 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (±37 anggota dipakai). Kini tiap grup
// menerima paket kecil yang berisi HANYA state dan aksi miliknya; AppViewModel dirakit ke paket-paket ini di
// MainActivity. Grup "Lanjutan" memakai antarmuka peran AI [AiSettings], bukan AiEngine konkret.

/** Grup Tampilan: tema, warna aksen, bahasa. */
class SettingsTampilan(
    val themeMode: StateFlow<ThemeMode>,
    val accent: StateFlow<AccentChoice>,
    val language: StateFlow<AppLanguage>,
    val onToggleDark: () -> Unit,
    val onSetAccent: (AccentChoice) -> Unit,
    val onSetLanguage: (AppLanguage) -> Unit
)

/** Grup Notifikasi: jam tenang, pengingat harian, saran draft. */
class SettingsNotifikasi(
    val quietHoursEnabled: StateFlow<Boolean>,
    val dailyReminderEnabled: StateFlow<Boolean>,
    val draftSuggestionNotifEnabled: StateFlow<Boolean>,
    val setQuietHoursEnabled: (Boolean) -> Unit,
    val setDailyReminderEnabled: (Boolean) -> Unit,
    val setDraftSuggestionNotifEnabled: (Boolean) -> Unit
)

// [PINDAH, 6 Des — v2.2.111] Grup Akun (login Google dan sinkronisasi) tidak lagi di Pengaturan; kelasnya kini `AkunUi`
// di AkunScreen.kt dan tampil di halaman Akun.

/** Grup Data: ekspor dan pemulihan dari berkas. */
class SettingsData(
    val buildExportFile: suspend () -> File,
    val restoreFromFile: suspend (Uri) -> Result<Int>,
    val buildReportPdfFiles: suspend () -> List<File>
)

/** Halaman di dalam Pengaturan. `null` berarti daftar kategori. */
private enum class SettingsPage { TAMPILAN, NOTIFIKASI, LANJUTAN, PENGGUNAAN, KONEKSI, DATA, TENTANG }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// [UBAH, v2.2.158] Satu halaman panjang diganti daftar kategori; tiap kategori punya halaman sendiri. Perpindahan halaman
// disimpan di sini (bukan rute navigasi), supaya paket parameter dan perakitan di AppNavRoutes tidak berubah.
fun SettingsScreen(
    tampilan: SettingsTampilan,
    ai: AiSettings,
    notifikasi: SettingsNotifikasi,
    dataOps: SettingsData,
    onBack: () -> Unit
) {
    // rememberSaveable: pemilih berkas impor bisa membuat Activity dibuat ulang; halaman Data harus tetap terbuka.
    var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    BackHandler(enabled = page != null) { page = null }

    val title = when (page) {
        null -> Str.settingsTitle
        SettingsPage.TAMPILAN -> Str.groupTampilanTitle
        SettingsPage.NOTIFIKASI -> Str.groupNotifTitle
        SettingsPage.LANJUTAN -> Str.groupLanjutanTitle
        SettingsPage.PENGGUNAAN -> "Penggunaan AI"
        SettingsPage.KONEKSI -> "Koneksi"
        SettingsPage.DATA -> Str.groupDataTitle
        SettingsPage.TENTANG -> "Tentang"
    }

    Scaffold(
        containerColor = AppBg,
        topBar = { AppHeader(title = title, onBack = { if (page != null) page = null else onBack() }) }
    ) { pad ->
        // key: tiap halaman punya posisi gulir sendiri.
        key(page) {
            Column(
                Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.xl)
            ) {
                Spacer(Modifier.height(Spacing.xs))
                when (page) {
                    null -> KategoriList(tampilan, ai, notifikasi) { page = it }
                    SettingsPage.TAMPILAN -> TampilanGroup(tampilan)
                    SettingsPage.NOTIFIKASI -> NotifikasiGroup(notifikasi)
                    SettingsPage.LANJUTAN -> LanjutanGroup(ai)
                    SettingsPage.PENGGUNAAN -> PenggunaanGroup(ai)
                    SettingsPage.KONEKSI -> KoneksiGroup(dataOps)
                    SettingsPage.DATA -> DataGroup(dataOps)
                    SettingsPage.TENTANG -> TentangGroup()
                }
                Spacer(Modifier.height(Spacing.lg))
            }
        }
    }
}

// ── Daftar kategori ───────────────────────────────────────
@Composable
private fun KategoriList(
    tampilan: SettingsTampilan,
    ai: AiSettings,
    notifikasi: SettingsNotifikasi,
    onOpen: (SettingsPage) -> Unit
) {
    val themeMode by tampilan.themeMode.collectAsState()
    val language by tampilan.language.collectAsState()
    val quietHours by notifikasi.quietHoursEnabled.collectAsState()
    val dailyReminder by notifikasi.dailyReminderEnabled.collectAsState()
    val draftNotif by notifikasi.draftSuggestionNotifEnabled.collectAsState()
    val activeCount = listOf(quietHours, dailyReminder, draftNotif).count { it }

    SettingsCard {
        KategoriRow(
            RkrIcon.Sun.vector(), Str.groupTampilanTitle,
            "${if (themeMode == ThemeMode.DARK) "Mode Gelap" else "Mode Terang"} · ${language.label}"
        ) { onOpen(SettingsPage.TAMPILAN) }
        SettingsDivider()
        KategoriRow(
            RkrIcon.Bell.vector(), Str.groupNotifTitle,
            if (activeCount == 0) "Semua pilihan nonaktif" else "$activeCount pilihan aktif"
        ) { onOpen(SettingsPage.NOTIFIKASI) }
        SettingsDivider()
        KategoriRow(
            RkrIcon.Sliders.vector(), Str.groupLanjutanTitle,
            if (ai.advancedEnabled) "Aktif" else "Nonaktif"
        ) { onOpen(SettingsPage.LANJUTAN) }
    }
    SettingsCard {
        KategoriRow(RkrIcon.Activity.vector(), "Penggunaan AI", "Sisa kuota AI hari ini") { onOpen(SettingsPage.PENGGUNAAN) }
        SettingsDivider()
        KategoriRow(RkrIcon.Sync.vector(), "Koneksi", "Google Kalender dan Google Drive") { onOpen(SettingsPage.KONEKSI) }
    }
    SettingsCard {
        KategoriRow(RkrIcon.Download.vector(), Str.groupDataTitle, "Cadangan, laporan galat, dan privasi") { onOpen(SettingsPage.DATA) }
        SettingsDivider()
        KategoriRow(RkrIcon.Info.vector(), "Tentang", "Ruang Kerja Ringkas v${BuildConfig.VERSION_NAME}") { onOpen(SettingsPage.TENTANG) }
    }
}

@Composable
private fun KategoriRow(icon: ImageVector, title: String, desc: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.control)).clickable(onClick = onClick)) {
        SettingsRow(icon = icon, title = title, desc = desc) {
            Icon(RkrIcon.ChevronRight.vector(), null, tint = AppTextDim, modifier = Modifier.size(18.dp))
        }
    }
}

// ── Grup: Tampilan ────────────────────────────────────────
@Composable
private fun TampilanGroup(tampilan: SettingsTampilan) {
    val themeMode by tampilan.themeMode.collectAsState()
    val accent by tampilan.accent.collectAsState()
    val darkActive = themeMode == ThemeMode.DARK

    SettingsGroup(title = "", subtitle = Str.groupTampilanSubtitle) {
        SettingsRow(
            icon = if (darkActive) RkrIcon.Moon.vector() else RkrIcon.Sun.vector(),
            title = if (darkActive) "Mode Gelap" else "Mode Terang",
            desc  = "Kurangi ketegangan mata di malam hari"
        ) {
            Switch(
                checked = darkActive,
                onCheckedChange = { tampilan.onToggleDark() },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppAccent, uncheckedThumbColor = Color.White, uncheckedTrackColor = AppBorder)
            )
        }
        SettingsDivider()
        var accentOpen by remember { mutableStateOf(false) }
        Column(Modifier.fillMaxWidth().padding(vertical = Spacing.md)) {
            Row(
                Modifier.fillMaxWidth().clickable { accentOpen = !accentOpen },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Warna Aksen", color = AppText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text("Pilih warna utama antarmuka", color = AppTextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp))
                }
                Box(Modifier.size(24.dp).clip(CircleShape).background(if (darkActive) accent.dark else accent.light))
                Icon(if (accentOpen) RkrIcon.ChevronUp.vector() else RkrIcon.ChevronDown.vector(), null, tint = AppTextDim, modifier = Modifier.size(18.dp))
            }
            if (accentOpen) {
                Spacer(Modifier.height(Spacing.md))
                AccentChoice.entries.chunked(3).forEachIndexed { rowIndex, rowChoices ->
                    if (rowIndex > 0) Spacer(Modifier.height(Spacing.md))
                    Row(Modifier.fillMaxWidth()) {
                        rowChoices.forEach { choice ->
                            val isSelected = accent == choice
                            val circleColor = if (darkActive) choice.dark else choice.light
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f).clickable { tampilan.onSetAccent(choice) }
                            ) {
                                Box(
                                    Modifier.size(36.dp).clip(CircleShape).background(circleColor)
                                        .border(width = if (isSelected) 2.5.dp else 0.dp, color = if (isSelected) AppText.copy(alpha = 0.5f) else Color.Transparent, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { if (isSelected) Icon(RkrIcon.Check.vector(), null, tint = Color.White, modifier = Modifier.size(15.dp)) }
                                Text(choice.label, color = AppTextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        SettingsDivider()
        Column(Modifier.fillMaxWidth().padding(vertical = Spacing.md)) {
            Text(Str.languageRowTitle, color = AppText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(Str.languageRowDesc, color = AppTextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp, bottom = Spacing.md))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                val currentLang by tampilan.language.collectAsState()
                AppLanguage.entries.forEach { lang ->
                    val isSelected = currentLang == lang
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(Radius.control))
                            .background(if (isSelected) AppAccentSoft else AppBgMuted)
                            .border(1.dp, if (isSelected) AppAccent else AppBorder, RoundedCornerShape(Radius.control))
                            .clickable { tampilan.onSetLanguage(lang) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isSelected) Icon(RkrIcon.Check.vector(), null, tint = AppAccent, modifier = Modifier.size(14.dp))
                        Text(lang.label, color = if (isSelected) AppAccent else AppTextMuted, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}

// ── Grup: Notifikasi ──────────────────────────────────────
@Composable
private fun NotifikasiGroup(notifikasi: SettingsNotifikasi) {
    val quietHours by notifikasi.quietHoursEnabled.collectAsState()
    val dailyReminder by notifikasi.dailyReminderEnabled.collectAsState()
    val draftSuggestionNotif by notifikasi.draftSuggestionNotifEnabled.collectAsState()
    val context = LocalContext.current
    var permWarning by remember { mutableStateOf(false) }

    fun hasNotifPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permWarning = !granted
    }

    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }

    // Cek ulang tiap kali salah satu toggle notifikasi nyala, biar hint izin selalu akurat
    // (misal user cabut izin dari Setelan HP di luar app, terus balik lagi ke sini).
    LaunchedEffect(dailyReminder, draftSuggestionNotif) {
        permWarning = (dailyReminder || draftSuggestionNotif) && !hasNotifPermission()
    }

    SettingsGroup(title = "", subtitle = Str.groupNotifSubtitle) {
        SettingsRow(icon = RkrIcon.Moon.vector(), title = "Jam Tenang", desc = "Tunda pengingat todo yang jatuh pukul 22:00–06:00 ke jam 06:00") {
            Switch(checked = quietHours, onCheckedChange = { notifikasi.setQuietHoursEnabled(it) }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppAccent, uncheckedThumbColor = Color.White, uncheckedTrackColor = AppBorder))
        }
        SettingsDivider()
        SettingsRow(icon = RkrIcon.Clock.vector(), title = "Pengingat Harian", desc = "Notif jam 8 malam kalau belum buka bagian apapun hari ini") {
            Switch(
                checked = dailyReminder,
                onCheckedChange = { checked ->
                    // Switch-nya SELALU langsung merespons — izin notifikasi dicek terpisah
                    // di bawah, nggak nge-block toggle-nya sendiri kalau izin belum ada/ditolak.
                    notifikasi.setDailyReminderEnabled(checked)
                    if (checked && !hasNotifPermission() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppAccent, uncheckedThumbColor = Color.White, uncheckedTrackColor = AppBorder)
            )
        }
        SettingsDivider()
        SettingsRow(icon = RkrIcon.Bell.vector(), title = "Saran Draft", desc = "Notif sore hari kalau ada draft yang mungkin berkaitan dengan salah satu Ruang Kerja") {
            Switch(
                checked = draftSuggestionNotif,
                onCheckedChange = { checked ->
                    notifikasi.setDraftSuggestionNotifEnabled(checked)
                    if (checked && !hasNotifPermission() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppAccent, uncheckedThumbColor = Color.White, uncheckedTrackColor = AppBorder)
            )
        }
        if (dailyReminder && permWarning) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.control)).clickable { openAppSettings() }.padding(top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(RkrIcon.Warning.vector(), null, tint = Warn, modifier = Modifier.size(14.dp))
                Column {
                    Text(
                        "Izin notifikasi belum aktif — pengingat sudah dijadwalkan, tetapi tidak akan muncul sampai izin diberikan.",
                        color = AppWarn, fontSize = 12.sp, lineHeight = 16.sp
                    )
                    Text("Ketuk untuk membuka Pengaturan Izin →", color = AppWarn, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
        SettingsDivider()
        SettingsRow(icon = RkrIcon.Calendar.vector(), title = "Todo List & Deadline", desc = "Notifikasi lokal otomatis aktif saat menambahkan todo dengan tanggal") {}
    }
}

// ── Reusable: Card group dengan title di luar (pola shadcn) ──
@Composable
internal fun SettingsGroup(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (title.isNotBlank()) Text(title, color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        if (subtitle.isNotBlank()) Text(subtitle, color = AppTextMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = Spacing.sm))
        SettingsCard(content)
    }
}

@Composable
internal fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(AppBgCard, RoundedCornerShape(Radius.card)).border(1.dp, AppBorder, RoundedCornerShape(Radius.card)).padding(Spacing.lg),
        content = content
    )
}

@Composable
internal fun SettingsRow(icon: ImageVector, title: String, desc: String, action: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Box(Modifier.size(32.dp).clip(RoundedCornerShape(Radius.control)).background(AppAccentSoft), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = AppAccent, modifier = Modifier.size(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = AppText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            if (desc.isNotBlank()) Text(desc, color = AppTextMuted, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 1.dp))
        }
        action()
    }
}

@Composable
internal fun SettingsDivider() {
    HorizontalDivider(color = AppBorder.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 2.dp))
}

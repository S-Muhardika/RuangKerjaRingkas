package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.ui.assets.*

internal const val DELETE_KEYWORD = "HAPUS"

@Composable
internal fun AkunGroup(akun: AkunUi) {
    val user by akun.currentUser.collectAsState()
    val syncLoading by akun.syncLoading.collectAsState()
    val syncError by akun.syncError.collectAsState()
    val lastSyncedAt by akun.lastSyncedAt.collectAsState()
    val accountMismatchEmail by akun.accountMismatchEmail.collectAsState()
    var showSwitchConfirm by remember { mutableStateOf(false) }
    var showEmailDialog by remember { mutableStateOf(false) }
    val deleteLoading by akun.deleteLoading.collectAsState()
    val deleteError by akun.deleteError.collectAsState()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleteKeyword by remember { mutableStateOf("") }
    LaunchedEffect(user) { if (user == null) { showDeleteConfirm = false; deleteKeyword = "" } else { showEmailDialog = false } }

    if (user == null) {
        AkunMasukHero(akun = akun, onEmail = { akun.masuk.clearMessages(); showEmailDialog = true })
    } else {
        SettingsGroup(title = Str.groupAkunTitle, subtitle = Str.groupAkunSubtitle) {
            SettingsRow(icon = RkrIcon.CloudDone.vector(), title = user?.email ?: "Tersambung", desc = "Akun cloud RKR") {}
            SettingsDivider()
            if (accountMismatchEmail != null) {
                SettingsRow(
                    icon = RkrIcon.Warning.vector(),
                    title = "Akun Berbeda Terdeteksi",
                    desc = "Perangkat ini terakhir sinkron menggunakan $accountMismatchEmail. Sinkronisasi dijeda — fitur lain tetap berjalan normal secara offline."
                ) {}
                GhostBtn(
                    if (syncLoading) "Memproses…" else "Pindah ke Akun Ini",
                    { showSwitchConfirm = true },
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                    icon = if (!syncLoading) RkrIcon.Sync.vector() else null,
                    enabled = !syncLoading,
                    color = AppDanger
                )
            } else {
                SettingsRow(
                    icon = RkrIcon.Sync.vector(),
                    title = "Sinkronisasi Data",
                    desc = if (syncLoading) "Menyinkronkan…" else formatLastSynced(lastSyncedAt)
                ) {
                    GhostBtn(
                        if (syncLoading) "Menyinkron…" else "Sinkron",
                        { akun.syncNow() },
                        icon = if (!syncLoading) RkrIcon.Sync.vector() else null,
                        enabled = !syncLoading
                    )
                }
            }
            syncError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = Spacing.sm))
            }
            SettingsDivider()
            GhostBtn("Keluar", { akun.signOut() }, modifier = Modifier.fillMaxWidth(), icon = RkrIcon.Logout.vector())
            SettingsDivider()
            SettingsRow(
                icon = RkrIcon.Delete.vector(),
                title = "Hapus Akun",
                desc = "Menghapus akun cloud dan semua datanya secara permanen. Data di perangkat ini tetap ada."
            ) {}
            GhostBtn(
                "Hapus Akun…",
                { akun.clearDeleteError(); deleteKeyword = ""; showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                icon = RkrIcon.Delete.vector(),
                color = AppDanger
            )
        }
    }

    if (showEmailDialog && user == null) {
        EmailAuthSheet(masuk = akun.masuk, onClose = { showEmailDialog = false })
    }

    if (showSwitchConfirm) {
        AlertDialog(
            onDismissRequest = { showSwitchConfirm = false },
            containerColor = AppBgCard,
            shape = RoundedCornerShape(Radius.dialog),
            icon = { Icon(RkrIcon.Warning.vector(), null, tint = Danger) },
            title = { Text("Pindah ke Akun Ini?", color = AppText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Semua data lokal perangkat ini (dari akun sebelumnya) akan DI-BACKUP OTOMATIS terlebih dahulu ke penyimpanan aplikasi, " +
                        "kemudian DIHAPUS dari perangkat, lalu data akun ${user?.email ?: "ini"} akan ditarik ulang dari cloud. Membutuhkan koneksi internet.",
                    color = AppTextMuted, lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { akun.switchAccount(); showSwitchConfirm = false }) {
                    Text("Backup, Lalu Pindah", color = AppDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showSwitchConfirm = false }) { Text("Batal", color = AppTextMuted) } }
        )
    }

    if (showDeleteConfirm) {
        val keywordOk = deleteKeyword.trim().equals(DELETE_KEYWORD, ignoreCase = true)
        AlertDialog(
            onDismissRequest = { if (!deleteLoading) { showDeleteConfirm = false; akun.clearDeleteError() } },
            containerColor = AppBgCard,
            shape = RoundedCornerShape(Radius.dialog),
            icon = { Icon(RkrIcon.Warning.vector(), null, tint = Danger) },
            title = { Text("Hapus Akun Secara Permanen?", color = AppText, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Akun ${user?.email ?: "ini"} dan SEMUA datanya di cloud (ruang kerja, bagian, catatan, todo, flashcard, " +
                            "draf, profil) akan dihapus selamanya dan TIDAK bisa dikembalikan. Perangkat lain tidak akan bisa lagi mengakses data tersebut.\n\n" +
                            "Data yang sudah ada di perangkat ini tetap tersimpan. Event yang pernah dibuat di Google Calendar tidak ikut dihapus.",
                        color = AppTextMuted, lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(Spacing.md))
                    Text("Ketik $DELETE_KEYWORD untuk melanjutkan:", color = AppText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(Spacing.sm))
                    AppInput(value = deleteKeyword, onChange = { if (!deleteLoading) deleteKeyword = it }, placeholder = DELETE_KEYWORD, caps = TextCaps.None)
                    deleteError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = Spacing.sm))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { akun.deleteAccount() }, enabled = keywordOk && !deleteLoading) {
                    Text(if (deleteLoading) "Menghapus…" else "Hapus Akun Saya", color = if (keywordOk && !deleteLoading) AppDanger else AppTextDim, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false; akun.clearDeleteError() }, enabled = !deleteLoading) {
                    Text("Batal", color = AppTextMuted)
                }
            }
        )
    }
}

internal fun formatLastSynced(ts: Long?): String {
    if (ts == null) return "Belum pernah disinkronkan — ketuk Sinkron untuk menarik data dari akun cloud Anda"
    val diffMin = (System.currentTimeMillis() - ts) / 60000
    return when {
        diffMin < 1 -> "Baru saja disinkronkan"
        diffMin < 60 -> "Disinkron $diffMin menit lalu"
        diffMin < 1440 -> "Disinkron ${diffMin / 60} jam lalu"
        else -> "Disinkron ${diffMin / 1440} hari lalu"
    }
}

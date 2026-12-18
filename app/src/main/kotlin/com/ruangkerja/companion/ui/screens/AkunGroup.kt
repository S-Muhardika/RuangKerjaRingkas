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

// [PINDAH, 6 Des — v2.2.111, halaman Akun] Dipindah dari SettingsAccountGroups.kt (kini hanya berisi catatan) ke berkas
// ini, karena grup ini sekarang bagian halaman Akun (AkunScreen), bukan lagi Pengaturan. Isi dan komentar TIDAK diubah,
// selain tipe parameter `SettingsAkun` yang berganti nama menjadi [AkunUi].

/** Kata yang harus diketik pengguna untuk membuka tombol hapus akun (dibandingkan tanpa peduli huruf besar-kecil). */
internal const val DELETE_KEYWORD = "HAPUS"

// ── Grup: Akun & Sinkronisasi (opsional, V2.0.1) ───────────
@Composable
internal fun AkunGroup(akun: AkunUi) {
    val user by akun.currentUser.collectAsState()
    val syncLoading by akun.syncLoading.collectAsState()
    val syncError by akun.syncError.collectAsState()
    val lastSyncedAt by akun.lastSyncedAt.collectAsState()
    val accountMismatchEmail by akun.accountMismatchEmail.collectAsState()
    var showSwitchConfirm by remember { mutableStateOf(false) }
    // [UBAH, 12 Des — v2.2.125] Tampilan "belum masuk" pindah ke AkunMasukHero.kt (status memuat/galat/pemberitahuan ikut ke sana);
    // di sini tinggal status lembar form email.
    var showEmailDialog by remember { mutableStateOf(false) }
    // [BARU, 7 Des — v2.2.116, hapus akun]
    val deleteLoading by akun.deleteLoading.collectAsState()
    val deleteError by akun.deleteError.collectAsState()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleteKeyword by remember { mutableStateOf("") }
    // Berhasil dihapus -> pengguna otomatis keluar (user jadi null): tutup dialog dan kosongkan isian.
    LaunchedEffect(user) { if (user == null) { showDeleteConfirm = false; deleteKeyword = "" } else { showEmailDialog = false } }

    // [UBAH, 12 Des — v2.2.125] Belum masuk = tampilan penuh AkunMasukHero (bukan lagi kartu pengaturan); sudah masuk = kartu
    // Akun & Sinkronisasi seperti sebelumnya.
    if (user == null) {
        AkunMasukHero(akun = akun, onEmail = { akun.masuk.clearMessages(); showEmailDialog = true })
    } else {
        SettingsGroup(title = Str.groupAkunTitle, subtitle = Str.groupAkunSubtitle) {
            SettingsRow(icon = RkrIcon.CloudDone.vector(), title = user?.email ?: "Tersambung", desc = "Akun cloud RKR") {}
            SettingsDivider()
            // [BARU] Akun beda dari yang terakhir disinkron di HP ini -> JANGAN nampilin tombol
            // sinkron biasa (bakal ditolak SyncManager kalau dipencet, lihat checkAccount).
            // Ganti sama peringatan + jalur resolusi eksplisit.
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
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.5.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = Spacing.sm))
            }
            SettingsDivider()
            GhostBtn("Keluar", { akun.signOut() }, modifier = Modifier.fillMaxWidth(), icon = RkrIcon.Logout.vector())
            // [BARU, 7 Des — v2.2.116] Hapus akun: sengaja dipisah jauh dari "Keluar" dan diberi warna bahaya.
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

    // Konfirmasi eksplisit SEBELUM data lokal kehapus — pola sama kayak dialog hapus workspace
    // di WorkspaceListScreen.kt, biar konsisten gayanya di seluruh app.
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

    // [BARU, 7 Des — v2.2.116, hapus akun] Konfirmasi dua langkah: baca peringatan, lalu ketik kata kunci. Tombol
    // konfirmasi mati sampai kata kunci cocok, dan seluruh dialog terkunci selama permintaan ke server berjalan.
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
                        "Akun ${user?.email ?: "ini"} dan SEMUA datanya di cloud (ruang kerja, bab, materi, tugas, flashcard, " +
                            "draf, profil) akan dihapus selamanya dan TIDAK bisa dikembalikan. Perangkat lain tidak akan bisa lagi mengakses data tersebut.\n\n" +
                            "Data yang sudah ada di perangkat ini tetap tersimpan. Event yang pernah dibuat di Google Calendar tidak ikut dihapus.",
                        color = AppTextMuted, lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(Spacing.md))
                    Text("Ketik $DELETE_KEYWORD untuk melanjutkan:", color = AppText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(Spacing.sm))
                    AppInput(value = deleteKeyword, onChange = { if (!deleteLoading) deleteKeyword = it }, placeholder = DELETE_KEYWORD, caps = TextCaps.None)
                    deleteError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.5.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = Spacing.sm))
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

// Format ringkas "kapan terakhir sinkron" — belum ada helper waktu-relatif lain di project ini,
// jadi ditulis sendiri di sini, sengaja SEDERHANA (cuma buat satu baris status kecil), bukan
// utility umum buat dipakai di tempat lain.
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

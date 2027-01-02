# Catatan kode

Semua komentar yang dulu ada di berkas Kotlin, dipindahkan ke sini pada 29 Desember 2026. Dikelompokkan per berkas; judul tebal adalah baris kode yang diberi komentar. Isinya apa adanya, termasuk riwayat lama yang bisa sudah tidak berlaku.

> Untuk asisten AI: jangan baca seluruh berkas ini. Cari (grep) nama berkas yang sedang dikerjakan saja.

## app/src/main/kotlin/com/ruangkerja/companion/AppContainer.kt

**`class AppContainer(private val app: Application) {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 8] Composition root: satu-satunya tempat yang tahu kelas konkret mana yang
dipakai dan cara merakitnya (penyimpanan lokal, repository, sesi login, AI, pengambil isi web, sinkronisasi cloud).
`AppViewModel` mengambil semuanya dari sini, bukan membuatnya sendiri.
(Bagian ini dicatat selesai di v2.2.92, tetapi berkasnya ternyata tidak pernah ada di proyek; dibuat di sini.)
Semua `lazy`: receiver alarm (boot, pengingat) yang menghidupkan proses tidak membuat penyimpanan data, sesi login,
atau klien AI; semuanya baru dibuat saat `AppViewModel` pertama kali dibuat, sama seperti sebelumnya. Satu instans per
proses (dimiliki [RkrApplication]), jadi `LocalStorage` tidak lagi dibuat ulang tiap `AppViewModel` baru.
```

**`val authSession: AuthSession by lazy { SupabaseAuthSession { prefs } }`**

```text
Membuatnya tidak menyentuh `SupabaseAuthManager` (lihat `SupabaseAuthSession`; perbaikan startup v2.2.94).
```

**`val webExtractor: WebContentExtractor by lazy {`**

```text
Kunci Jina dibaca TIAP permintaan dan hanya dipakai bila Fitur Lanjutan aktif (sama seperti kunci AI pribadi).
```

**`val cloudSync: CloudSync by lazy {`**

```text
Klien Supabase diminta lewat fungsi supaya baru dibuat saat sinkron pertama dijalankan (lihat `SyncManager`).
```

**`val profileStore: ProfileStore by lazy { SupabaseProfileStore { SupabaseAuthManager.client`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Profil pengguna (nama tampilan dan foto): server, salinan di perangkat, dan
pengunduh foto. Klien Supabase juga diminta lewat fungsi (dibuat saat dipakai pertama kali).
```

## app/src/main/kotlin/com/ruangkerja/companion/AppNavRoutes.kt

**`internal fun NavGraphBuilder.homeRoute(vm: AppViewModel, nav: NavHostController, openTasks`**

```text
[PECAH, 5 Des — audit SOLID SRP] Definisi rute NavHost dipindah dari MainActivity.kt (RuangKerjaApp dulu ±500 baris
karena semua rute ditulis di sana). Satu fungsi per rute; isi tiap rute DISALIN APA ADANYA (hanya ditulis ulang
menjadi ekstensi NavGraphBuilder). Rute "progress" dan "notifications" satu baris dan tetap di MainActivity.kt.
Yang dibutuhkan dari RuangKerjaApp dikirim sebagai parameter: vm, nav, aksi buka Jadwal tab Tugas, dan aksi buka drawer.
```

**`WorkspaceListScreen(`**

```text
[UBAH, 3 Des — audit SOLID ISP batch 3, langkah 6a dan 6b] Layar menerima tiga paket kecil, bukan AppViewModel.
```

**`onOpenTasks = openTasksInJadwal,`**

```text
[BARU, 18-19 Nov — Akses Cepat baru] "Todo List" → rute "tasks" yang sudah
ada (lepas dari bottom-nav, tapi rute & TaskScreen.kt tetap hidup, lihat
catatan TABS di atas). "Kalender" → rute "schedule" BARU (JadwalScreen.kt).
"Favorit" → rute "favorit" BARU (FavoritScreen.kt).
```

**`onOpenSchedule = {`**

```text
[FIX, 25 Nov — laporan William: abis buka Jadwal dari kartu "Kalender" di
Akses Cepat, nge-tap "Beranda"/tab lain di bottom nav nggak ngefek] AKAR
MASALAH: "schedule" itu salah satu dari 3 rute TAB (lihat TABS di atas) —
satu-satunya cara aman pindah ANTAR rute tab di Navigation Compose adalah
SELALU pakai kombinasi launchSingleTop+popUpTo(start){saveState}+
restoreState (ini dipakai NavigationBarItem di bawah, PERSIS rekomendasi
resmi Android: developer.android.com/guide/navigation/navigation-ui —
"Navigating to each destination" buat BottomNavigationView/NavigationBar).
Kartu "Kalender" ini SATU-SATUNYA jalur lain yang juga nuju rute tab, tapi
panggilannya cuma `nav.navigate("schedule")` POLOS — push instance "schedule"
BARU ke back stack TANPA lewat skema popUpTo/singleTop yang sama, bikin back
stack berisi 2 "jalur" ke tab yang nggak konsisten satu sama lain. Disamain
di sini biar PERSIS kayak nge-tap tab "Jadwal" sendiri — back stack jadi
konsisten lagi kayak cuma ada SATU cara masuk ke tiap rute tab.
```

**`WorkspaceDetailScreen(`**

```text
[UBAH, 3 Des — audit SOLID ISP batch 3] Layar menerima paket kecil, bukan AppViewModel.
```

**`writeNew = { chId, inSection ->`**

```text
Bab dibuka lebih dulu supaya tombol kembali dari editor mendarat di Bab tempat materi disimpan.
```

**`val chapterUi = remember(vm) {`**

```text
[UBAH, 3 Des — audit SOLID ISP batch 3, langkah 7] Layar menerima satu paket, bukan AppViewModel; perakitan
paket tiap tab diangkat dari ChapterDetailScreen ke sini (dibuat sekali per ViewModel, bukan per komposisi).
```

**`NotebookEditorScreen(`**

```text
[UBAH, 2 Des — audit SOLID ISP batch 3] Layar menerima paket kecil, bukan AppViewModel.
```

**`composable("activity") {`**

```text
[BARU, 18 Nov — restrukturisasi nav bawah jadi 3 tab] Rute buat 2 tab BARU, lihat
catatan panjang di definisi TABS di atas soal kenapa "tasks"/"progress" di atas
tetap hidup apa adanya.
```

**`AktivitasScreen(`**

```text
[UBAH, 26 Nov] Aktivitas bukan placeholder lagi — linimasa 7 hari terakhir (AktivitasScreen.kt).
Buka bab → rute chapter/{id} yang sama dipakai Beranda/Favorit; buka tugas → tab Jadwal chip "Tugas".
```

**`JadwalScreen(`**

```text
[UBAH, 2 Des — audit SOLID ISP batch 3] JadwalScreen menerima dua paket kecil, bukan AppViewModel.
```

**`composable("favorit") {`**

```text
[BARU, 18-19 Nov — Task #49 "Bangun sistem Favorit"] Rute "favorit" — dibuka dari
item Akses Cepat "Favorit" di Beranda (lihat composable("home") di atas). Bukan tab
bottom-nav (cuma 3: Beranda/Aktivitas/Jadwal) — ini layar "push" biasa kayak
workspace/{id} atau chapter/{id}, makanya punya onBack, bukan masuk TABS/TAB_ROUTES.
```

**`SettingsScreen(`**

```text
[UBAH, 2 Des — audit SOLID ISP batch 3] SettingsScreen menerima paket kecil per grup, bukan AppViewModel.
```

**`internal fun NavGraphBuilder.akunRoute(vm: AppViewModel, nav: NavHostController) {`**

```text
[BARU, 6 Des — v2.2.111] Halaman Akun, terpisah dari Pengaturan: kartu profil (nama, foto) dan grup Akun & Sinkronisasi.
```

**`internal fun profilRingkas(vm: AppViewModel) = ProfilRingkas(`**

```text
Paket profil ringkas untuk header Beranda, drawer, dan sapaan (satu bentuk di semua tempat).
```

**`internal fun akunMasukUi(vm: AppViewModel) = MasukUi(`**

```text
[BARU, 8 Des — v2.2.118] Paket cara masuk baru; dipakai halaman Akun dan dialog kata sandi baru di tingkat aplikasi.
```

## app/src/main/kotlin/com/ruangkerja/companion/AppNavigation.kt

**`internal data class NavTab(val route: String, val label: String, val icon: RkrIcon)`**

```text
[PECAH, 5 Des — audit SOLID SRP] Tab navigasi bawah (NavTab, TABS, TAB_ROUTES, navLabel) dan AppBottomBar dipindah dari
MainActivity.kt. Isi dan komentar tidak diubah; `private` menjadi `internal` karena kini beda berkas.
```

**`internal val TABS = listOf(`**

```text
[UBAH, 18 Nov — redesain nav bawah, permintaan William: "Nav bar kan? Bikin 3 aja, beranda,
aktivitas, kalender atau jadwal."] Dulu home/tasks/progress, sekarang home/activity/schedule.
Rute "tasks"/"progress" SENGAJA TIDAK dihapus dari NavHost di bawah (composable("tasks")/
("progress") tetap ada apa adanya) — cuma lepas dari TABS/bottom-nav:
- "tasks": masih dipakai sebagai tujuan item "Todo List" di Akses Cepat Beranda (lihat
WorkspaceListScreen.kt/AksesCepatRow).
- "progress": per instruksi William ("progres... bar progres udah di beranda") sekarang
TIDAK ADA lagi tombol/kartu yang nuju ke sana secara eksplisit — rute & TaskScreen.kt/
ProgressScreen.kt sendiri TIDAK disentuh sama sekali, cuma jadi "tidak lagi ada pintu
masuk dari UI" buat sementara. Lihat CHANGELOG soal ini.
"activity"/"schedule" BARU: Aktivitas = linimasa 7 hari terakhir (AktivitasScreen.kt; dulu
placeholder kosong sampai 26 Nov), Jadwal adalah layar Kalender/
Jadwal PENUH (JadwalScreen.kt) — bukan cuma "Jadwal Hari Ini" yang di Beranda.
```

**`@Composable`**

```text
Bottom navigation bar tiga tab (Beranda, Aktivitas, Jadwal). Dipindah dari Scaffold di RuangKerjaApp (SRP).
```

**`NavigationBar(containerColor = AppBgCard, tonalElevation = 0.dp) {`**

```text
[UBAH, 18 Nov — permintaan William: "buat jadi sedikit lebih kecil"] Tinggi
default Material3 NavigationBar (80dp) dipangkas ke 64dp, ikon 24dp (bawaan)
ke 20dp, label 12sp (bawaan Typography.labelMedium) ke 11sp.
[FIX, 19 Nov — laporan William: "Layar utama nutupin bottom menu beranda"] Akar
masalahnya persis di Modifier.height(64.dp) yang tadi ditempel di baris ini.
NavigationBar bawaan Material3 nge-reserve ruang buat system navigation/gesture
bar lewat windowInsetsPadding() DI DALAM Row-nya sendiri (sebelum ikon+label),
jadi tinggi TOTAL yang dia butuhin sebenarnya = tinggi konten (ikon+label,
minimal 80dp hardcoded di Material3, gak ada parameter publik buat override)
DITAMBAH tinggi inset system bar (beda-beda per device/mode navigasi — bisa
lebih dari 64dp sendirian di navigasi 3-tombol). Modifier.height(64.dp) di
Surface terluar numpuk konten+inset itu jadi dipaksa muat di SATU angka tetap
64dp — di device yang insetnya aja sudah >64dp, ruang yang kesisa buat ikon+
label abis kesedot inset, sementara Scaffold (induk, lihat RuangKerjaApp) sudah
kadung ngukur "tinggi NavigationBar" = 64dp itu buat nentuin padding bawah
NavHost — makanya kebaca sebagai konten Beranda "nutupin" bottom bar. Diperbaiki
dengan BUANG Modifier.height(64.dp)-nya, balik ke tinggi otomatis Material3
(history proyek ini NOL laporan serupa sebelum perubahan 18 Nov nambahin baris
itu) — ikon 20dp & label 11sp di bawah TETAP DIBIARIN, dua itu bukan sumber
masalahnya (murni ukuran konten, gak ganggu perhitungan inset). Konsekuensinya
bar balik SEDIKIT lebih tinggi dari target 64dp semula (~80dp+inset, Material3
gak punya cara resmi buat nge-kecilin di bawah itu tanpa bikin bottom-bar custom
dari nol) — tapi aman, gak ketimpa lagi. Kalau William masih mau lebih kecil
dari ini, perlu ronde terpisah bikin bottom bar sendiri (bukan NavigationBar
bawaan Material3 lagi).
```

## app/src/main/kotlin/com/ruangkerja/companion/AppRootDialogs.kt

**`@Composable`**

```text
[PECAH, 5 Des — audit SOLID SRP] Dipindah apa adanya dari MainActivity.kt (isi dan komentar tidak diubah; modifier
`private` pada deklarasi tingkat atas menjadi `internal` karena kini beda berkas).
```

**`val draftEditTarget by vm.draftEditTarget.collectAsStateWithLifecycle()`**

```text
[DIPINDAH, 19 Okt — masukan William: "untuk munculin pop up nya nggak usah di tutup
halaman notifikasi biar aja tetep di dalam sana, ribet kalau harus buka tutup lagi"]
Alur "ekosistem draft" (draftEditTarget, draftMatch, chapterPicker, newChapterPrompt) —
dulu SEMUA dirender di dalam WorkspaceListScreen.kt (Beranda doang), jadi kalau trigger-nya
(SuggestionRow di NotificationCenterScreen) dipencet dari layar LAIN, popup-nya gak akan
pernah kebaca — NavHost di atas cuma nge-compose SATU rute aktif per waktu, dan
WorkspaceListScreen gak termasuk rute aktif itu kalau user lagi di halaman Notifikasi.
Sekarang keempatnya dirender di SINI — level RuangKerjaApp, sejajar ModalNavigationDrawer
di atas — jadi SELALU ter-compose berapa pun & di mana pun rute aktifnya. Isi & aksi tiap
dialognya PERSIS SAMA kayak sebelumnya, cuma lokasinya yang pindah (plus draft.title.
ifBlank{"Tanpa Judul"} di 2 tempat diganti draftDisplayTitle(draft) — lihat masukan
William soal draft tanpa judul, util/DraftNaming.kt).
```

**`val draftMatch by vm.draftMatch.collectAsStateWithLifecycle()`**

```text
[BARU, Fase 1] Ekosistem draft — muncul abis draft ditutup, kalau kata kunci nama salah
satu workspace nyantol di draft itu (lihat AppViewModel.checkDraftMatch/util/DraftMatcher.kt).
```

**`val penjelasan = if (match.confidence == MatchConfidence.HIGH)`**

```text
[FIX, 18 Okt — masukan William: "jangan 'kemungkinan cocok', kayak plin-plan"] Ganti
frasa hedging ("kemungkinan besar"/"mungkin") jadi pernyataan langsung — kata kunci
yang nyantol itu FAKTA (hasil regex, bukan tebakan AI), yang "gak pasti" cuma soal
relevan-nggaknya buat user, bukan soal ketemunya sendiri. HIGH/MEDIUM tetap dibedain
lewat kadar kata-katanya, bukan lewat hedge "mungkin"/"kemungkinan". Sama persis
dengan SuggestionRow di NotificationCenterScreen.kt, biar konsisten di 2 tempat.
```

**`AppDialog("Saran Ruang Kerja", { vm.clearDraftMatchPopup() }, icon = RkrIcon.Folder.vector`**

```text
[UBAH, 19 Okt — ronde 4/4, redesign dari referensi gambar William] Badge ikon (IconBox
bawaan AppDialog, lihat CommonComponents.kt) di atas judul; "Lihat"/"Pindahkan" tetap 2
tombol sejajar, "Pindahkan" nambah panah di kanan (trailingIcon di PrimaryBtn).
[UBAH, 21 Okt — masukan William atas hasil ronde 4/4 di atas] 3 perbaikan kecil, AKSI
(snoozeDraftMatch/dismissDraftMatch/moveDraftToWorkspace/clearDraftMatchPopup) SAMA
PERSIS kayak sebelumnya, murni ubah tampilan + 1 ubah pemetaan tombol-aksi:
- "Ingatkan nanti": ikon kotak centang (CheckBoxOutlineBlank) dihapus, baris kustom
border+clickable manual diganti GhostBtn biasa (ikon lonceng tetap, kiri teks) —
biar jelas kebaca sebagai TOMBOL, bukan item checklist yang bisa "dicentang".
- "Batal": dulu SALAH manggil dismissDraftMatch() (nandain status Diabaikan permanen)
— sekarang cuma nutup pop-up TANPA ubah status (clearDraftMatchPopup, sama persis
kayak tombol X/tap-di-luar dialog), sesuai konfirmasi William bagian ini salah.
- "Abaikan" dikembaliin jadi tombol sendiri yang KELIHATAN (sempat ke-gabung diam-
diam ke tombol Batal pas redesign ronde 4/4 — itu yang bikin William nanya "tombol
abaikan nya kemana?"). Manggil dismissDraftMatch() kayak dulu, biar kategori
"Diabaikan" di Notification Center tetap keisi.
```

**`GhostBtn("Lihat", { vm.clearDraftMatchPopup(); vm.setDraftEditTarget(draft) }, Modifier.we`**

```text
"Lihat" nutup pop-up TANPA dismiss/snooze, terus buka draft-nya —
biar user baca dulu sebelum mutusin (lihat clearDraftMatchPopup()).
```

**`Row(Modifier.fillMaxWidth()) {`**

```text
[UBAH, 21 Okt] "Batal" (cancel murni) & "Abaikan" (dismissDraftMatch, status
permanen) sekarang 2 tombol teks terpisah sejajar — dulu sempat ke-gabung jadi
1 tombol "Batal" doang yang diam-diam manggil dismissDraftMatch().
```

**`val chapterPicker by vm.chapterPicker.collectAsStateWithLifecycle()`**

```text
[BARU, Fase 1] Muncul kalau workspace tujuan (dari dialog di atas, tombol "Pindahkan")
punya lebih dari 1 bab — biar draft nyasar ke bab yang relevan, bukan asal dump.
```

**`val newChapterPrompt by vm.newChapterPrompt.collectAsStateWithLifecycle()`**

```text
[BARU, 18 Okt — masukan William: "nanti di tanya mau di masukkan ke suatu materi yang
udah ada atau bikin baru dengan nama buatan sendiri atau dari sistem, dan nama dari
sistem jangan template"] Muncul abis user mutusin draft perlu Bab BARU (baik dari alur
otomatis maupun pemindahan manual) — field nama udah keisi SARAN dari
generateChapterName() (lihat util/DraftNaming.kt), tapi user bebas ganti total sebelum
Bab-nya beneran dibikin di AppViewModel.confirmNewChapterName().
```

## app/src/main/kotlin/com/ruangkerja/companion/MainActivity.kt

**`override fun onNewIntent(intent: android.content.Intent) {`**

```text
[BARU, v2.2.163] launchMode singleTask: aplikasi yang sedang terbuka menerima "Bagikan" dan ketukan notifikasi di sini.
```

**`com.ruangkerja.companion.util.StartupDiagnostics.install(this)`**

```text
[BARU, 26 Nov — app v2.2.60 nyangkut di splash lalu ditendang keluar, logcat tidak ada]
Pencatat diagnostik startup (util/StartupDiagnostics.kt): kalau crash/macet, laporan teknis disimpan di folder
privat aplikasi dan dikirim pada peluncuran berikutnya (mengikuti saklar "Laporan Galat Otomatis" di Pengaturan).
[DIUBAH, 13 Des — v2.2.129] Tidak ada lagi berkas di folder Unduh.
```

**`super.onCreate(savedInstanceState)`**

```text
[DIKEMBALIKAN, 27 Nov] Dugaan "state tersimpan" (v2.2.62) SALAH — penyebab asli crash startup
ketemu lewat rkr-diagnostik-*.txt (init-order AppViewModel), jadi pemulihan state normal dikembalikan.
```

**`if (savedInstanceState == null) intent?.let { handleIntent(it) }`**

```text
[BARU, Fase 3 ekosistem draft] Notifikasi saran draft (NotificationHelper.
buildSuggestionNotification) nyisipin extra ini biar app kebuka LANGSUNG ke
halaman Notifikasi, bukan Beranda seperti biasa.
Hanya pada pembukaan baru: saat Activity dibuat ulang (mis. layar diputar), intent lama tidak diproses lagi.
```

**`val context = androidx.compose.ui.platform.LocalContext.current`**

```text
[BARU, 5 Des — audit fondasi data] Dulu kegagalan menulis data ke HP (disk penuh, galat I/O) diam-diam
diabaikan. Kini pengguna diberi tahu, dengan jeda 15 detik supaya simpan otomatis yang gagal
berulang tidak membanjiri layar.
```

**`val recovery by vm.passwordRecovery.collectAsStateWithLifecycle()`**

```text
[BARU, 8 Des — v2.2.118, login baru] Dialog kata sandi baru setelah tautan "atur ulang kata sandi" dibuka dari email.
Hanya tampil bila sesi pemulihan benar-benar aktif (pengguna sudah masuk), dan di tingkat aplikasi karena tautan
bisa membuka aplikasi dari layar mana pun.
```

**`val currentRoute = currentEntry?.destination?.route ?: "home"`**

```text
[FIX, 15 Okt — laporan William: bottom nav bar + FAB "+" di Beranda "loncat" pas app baru
dibuka, tombolnya sempet gak kena pas diklik] currentBackStackEntryAsState() masih null di
FRAME PERTAMA — NavHost di bawah baru nempelin graph & pindah ke startDestination belakangan
di composition pass yang sama, sedangkan State dari currentBackStackEntryAsState() baru
kebaruin di recomposition BERIKUTNYA. Akibatnya currentRoute null sesaat → isHome/isBeranda
ikut false → NavigationBar() di slot bottomBar Scaffold bawah SAMA SEKALI gak dirender di
frame itu. WorkspaceListScreen nempatin FAB "+"-nya lewat Box(Modifier.align(BottomEnd)) yang
ngisi tinggi NavHost (dikurangin padding dari Scaffold ini) — pas NavigationBar belum ada,
tinggi yang kesedia buat NavHost SEMENTARA lebih tinggi dari harusnya, jadi FAB-nya kerender
lebih ke bawah. Begitu frame berikutnya currentRoute kebaca "home" & NavigationBar nongol,
Scaffold ngitung ulang padding-nya (NavHost ngecil nyisain tempat buat bar), FAB-nya "loncat"
naik — pas-pasan sama momen user ngeklik, jadi tombolnya kerasa gak kena/gak responsif.
Fallback "home" di bawah ini BUKAN tebakan sembarangan: itu persis startDestination NavHost
("startDestination = "home"", lihat di bawah) — satu-satunya rute yang MUNGKIN aktif sebelum
graph-nya nempel. Abis frame pertama, currentEntry gak pernah null lagi selama app hidup
(termasuk pas dibuka dari notifikasi — LaunchedEffect(openNotifications) baru jalan belakangan,
frame pertamanya tetap "home" juga), jadi fallback ini gak pernah kepake di luar momen startup.
```

**`val isHome = currentRoute in TABS.map { it.route }`**

```text
= rute yang punya bottom bar (Beranda/Tugas/Progres), BUKAN cuma Beranda
[FIX, 1 Okt — laporan William: drawer bisa dibuka dari mana saja, harusnya cuma di Beranda]
ModalNavigationDrawer punya gesturesEnabled = true secara bawaan, jadi geser dari tepi kiri
membuka drawer di SEMUA rute (Tugas, Progres, Pengaturan, Detail Ruang Kerja/Bab, Editor,
Notifikasi). Padahal isinya (draf, saran, pintasan) hanya masuk akal di Beranda: tombol "Draf
baru" di drawer cuma mengubah state yang overlay-nya dirender WorkspaceListScreen, jadi dari
rute lain overlay-nya baru muncul tiba-tiba saat kembali ke Beranda. Sekarang gestur hanya
aktif di rute "home" (bukan Tugas/Progres, makanya `isHome` di atas tidak dipakai di sini).
Tombol Menu (onOpenDrawer) memang sudah cuma dipasang di WorkspaceListScreen.
```

**`val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)`**

```text
[FIX, 22 Sep — laporan William: side drawer bikin konten "digeser ke bawah" & animasi
berantakan pas dibuka] Drawer Beranda DIPINDAH ke sini dari WorkspaceListScreen, ngebungkus
Scaffold PALING LUAR di bawah ini (termasuk bottomBar-nya) — bukan cuma konten NavHost
kayak sebelumnya. Akar masalahnya: dulu bottomBar disembunyiin manual pas drawer kebuka
(lewat isDrawerOpen di ViewModel) soalnya dia "slot" terpisah dari konten NavHost yang
dibungkus drawer, jadi kalau gak disembunyiin dia nempel di atas & gak ikut ketutup. Tapi
nyembunyiin/nampilin bottomBar itu sendiri bikin Scaffold paling luar ngitung ulang tinggi
& padding kontennya SAAT ITU JUGA — persis pas drawer lagi animasi slide masuk — makanya
kerasa "ketimpa jadi geser" & dua animasi itu saling nabrak/nggak singkron. Sekarang
bottomBar SELALU ada di komposisi apa adanya (gak pernah ditoggle lagi), drawer cuma
numpuk scrim+sheet DI ATAS segalanya (termasuk bottomBar) — layout di baliknya gak pernah
resize, jadi keliatan bener-bener ketimpa kayak drawer chat AI pada umumnya.
```

**`LaunchedEffect(openNotifications) {`**

```text
[BARU, Fase 3 ekosistem draft] Sekali doang pas pertama kali dibuka dari notifikasi
saran draft — navigate ke halaman Notifikasi abis NavHost-nya siap (startDestination
"home" udah sempat ke-compose dulu sebelum ini jalan).
```

**`LaunchedEffect(isBeranda) { if (!isBeranda && drawerState.isOpen) drawerState.close() }`**

```text
Pindah dari Beranda saat drawer masih terbuka (mis. buka Notifikasi lewat notifikasi sistem):
tutup dulu. Gestur sudah mati di rute lain, jadi drawer tidak boleh dibiarkan menggantung terbuka.
```

**`contentWindowInsets = WindowInsets(0, 0, 0, 0),`**

```text
Tiap layar (AppHeader, header "Selamat pagi" di Beranda, dst) udah nangani
padding status bar-nya SENDIRI. Scaffold paling luar ini HARUS dimatiin auto-inset-nya,
soalnya kalau nggak, dia bakal nambahin padding status bar SEKALI LAGI di atas punya
tiap layar (dobel), dan Scaffold cuma otomatis skip itu kalau ada parameter `topBar`
yang diisi (di sini nggak ada, tiap layar bikin headernya sendiri-sendiri).
```

**`if (isHome) {`**

```text
Sekarang ModalNavigationDrawer ngebungkus Scaffold INI (lihat RuangKerjaApp di
atas), jadi bottomBar ini otomatis ikut ke-scrim & ketutup drawer sheet pas
dibuka — gak perlu lagi ditoggle manual berdasarkan status drawer.
```

**`val openTasksInJadwal: () -> Unit = {`**

```text
[FIX, 26 Nov — laporan William (3x, sejak 23 Nov): "ruang hitam" di antara konten
Beranda/Jadwal dan bottom nav, "nggak pas sama menu bottom"] AKAR MASALAH (dikonfirmasi
dokumentasi resmi Android, developer.android.com/develop/ui/compose/system/material-insets:
"Scaffold does not apply the insets to content" + contoh `Modifier.consumeWindowInsets(
innerPadding)` "as scaffold doesn't do it by default"): tiap layar tab (Beranda =
WorkspaceListScreen, Aktivitas, Jadwal) punya Scaffold SENDIRI TANPA bottomBar dan tanpa
contentWindowInsets khusus → default-nya systemBars, jadi padding bawah kontennya =
tinggi inset navigation bar sistem. Padahal Scaffold LUAR (ini) SUDAH nyisihin tempat
buat NavigationBar (+ inset-nya sendiri) lewat `padding` di bawah, dan padding itu TIDAK
ditandai "sudah dikonsumsi" ke anak-anaknya. Hasilnya inset bar-sistem kehitung DUA KALI
di rute tab: satu di NavigationBar, satu lagi di Scaffold dalam → muncul strip kosong
setinggi inset itu tepat di atas bottom nav (warna AppBg, kelihatan "hitam" di samping
bar yang lebih terang), dan FAB ikut terangkat sebesar itu juga. Ini SEBABNYA dua
percobaan sebelumnya (padding bawah 96→76dp di v2.2.56, FAB inline di v2.2.58) NOL
efek — itu ngubah isi konten, sementara strip-nya bukan dari isi konten. Fix:
consumeWindowInsets(padding) — padding yang sudah dipakai NavigationBar ditandai
"terkonsumsi", jadi Scaffold di dalam gak nambah inset yang sama lagi. Di rute NON-tab
(tanpa NavigationBar) padding bawah = 0 → nol dikonsumsi → perilaku persis seperti
sebelumnya. Overlay Dialog (DraftEditorOverlay, SearchOverlay, AppDialog) jendelanya
terpisah dengan inset sendiri, jadi gak kena perubahan ini.
[BARU, 26 Nov] Tujuan baru "Todo List" (Akses Cepat Beranda + item Favorit): buka tab
Jadwal langsung di chip "Tugas". Pakai skema navigasi-tab yang sama persis kayak
NavigationBarItem (launchSingleTop + popUpTo(home){saveState} + restoreState), lihat
catatan FIX 25 Nov di bawah. JadwalLaunchRequest dibaca & di-reset oleh JadwalScreen.
```

**`enterTransition = {`**

```text
Pindah antar tab bawah (Beranda/Tugas/Progres) dibikin fade tipis & cepat —
nggak butuh animasi geser penuh kayak buka halaman detail, dan lebih ringan
buat dirender di HP yang speknya pas-pasan. Navigasi "masuk lebih dalam" (buka
workspace/bab/pengaturan) tetap pakai slide, biar kerasa arah navigasinya —
durasinya udah dipangkas dua kali (260→190→130) soalnya masih kerasa "delay".
```

**`composable("progress") { ProgressScreen(vm.workspaces, vm.tasks) }`**

```text
[DIHAPUS, 26 Nov — permintaan William: semua logic halaman Tugas pindah ke Jadwal]
composable("tasks") { TaskScreen(vm) } — TaskScreen.kt dikosongkan, lihat catatan
di JadwalScreen.kt & CHANGELOG. Pintu masuk lamanya (Akses Cepat "Todo List", item
Favorit) sekarang lewat `openTasksInJadwal` di atas.
[UBAH, 23 Nov — Kelompok B #8 audit SOLID, ISP pilot] ProgressScreen sekarang nerima
2 StateFlow spesifik (vm.workspaces, vm.tasks), bukan `vm` utuh — lihat catatan
panjang di definisi fungsinya (ProgressScreen.kt). Rute & TaskScreen di atasnya TIDAK
ikut berubah (belum giliran, masih nerima `vm` utuh seperti biasa).
```

**`}`**

```text
tutup ModalNavigationDrawer
```

**`AppRootDialogs(vm)`**

```text
[PECAH, 21 Nov — Kelompok A audit SOLID] Alur "ekosistem draft" (draftEditTarget/
draftMatch/chapterPicker/newChapterPrompt) dipindah ke composable terpisah AppRootDialogs
di bawah file ini — RuangKerjaApp sekarang murni ngatur drawer+NavHost+bottom-nav (SRP),
render dialog level-root didelegasikan ke sana. Isi/aksi tiap dialog DISALIN APA ADANYA,
nol ubahan perilaku — sama posisinya di tree composition (sejajar ModalNavigationDrawer,
di luar NavHost), jadi tetap SELALU ter-compose berapa pun/di mana pun rute aktifnya,
persis seperti sebelumnya. [TIDAK DIUJI DI COMPILER] sama kayak seluruh ronde Kelompok A
— lihat CHANGELOG.
```

## app/src/main/kotlin/com/ruangkerja/companion/RkrApplication.kt

**`class RkrApplication : Application() {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 8] Pemilik [AppContainer] untuk seluruh umur proses. Sengaja tidak melakukan
apa pun di `onCreate`: container (dan semua isinya) dibuat malas saat pertama dipakai, sehingga proses yang
dihidupkan receiver alarm tetap ringan. Didaftarkan lewat `android:name` di AndroidManifest.xml.
```

## app/src/main/kotlin/com/ruangkerja/companion/SharedInbox.kt

**`import android.content.Intent`**

```text
[BARU, v2.2.163] Isi yang dikirim aplikasi lain lewat menu "Bagikan", ditahan sampai pengguna memilih Workspace.
```

**`fun accept(intent: Intent): Boolean {`**

```text
Simpan isi [intent] bila berasal dari menu "Bagikan". Mengembalikan false bila jenisnya tidak didukung.
```

**`if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return true`**

```text
Dibuka ulang dari daftar aplikasi terbaru: intent lama dikirim lagi, jangan simpan dua kali.
```

**`val uris = streams.filter { it.scheme == "content" }`**

```text
Hanya content:// — alamat file:// dari aplikasi lain bisa menunjuk ke berkas privat aplikasi ini.
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/AuthCallbackActivity.kt

**`class AuthCallbackActivity : ComponentActivity() {`**

```text
[BARU, 8 Des — v2.2.118, login baru] Pintu masuk deep link `com.ruangkerja.companion://login-callback` (lihat [AuthLinks]).
Peramban (login Discord/Facebook) dan aplikasi email (konfirmasi email, atur ulang kata sandi) membuka activity ini.
Tanpa tampilan: menyerahkan tautan ke SDK Supabase di thread latar, lalu membawa [MainActivity] ke depan dan selesai.
Sengaja activity terpisah, bukan `MainActivity` diberi filter intent: mengubah `launchMode` MainActivity akan memengaruhi
pembukaan dari notifikasi (extra dibaca hanya di onCreate), dan tanpa itu deep link membuat salinan kedua MainActivity.
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/AuthInput.kt

**`/** Panjang kata sandi minimal di sisi aplikasi. Atur nilai yang sama di Supabase (Authent`**

```text
[BARU, 8 Des — v2.2.118, login baru] Aturan murni (tanpa Android dan tanpa SDK Supabase) untuk masukan login, pesan galat,
dan alamat deep link. Dipisah supaya seluruhnya bisa diuji di JVM (AuthInputTest).
```

**`const val PASSWORD_MIN_LENGTH = 8`**

```text
Panjang kata sandi minimal di sisi aplikasi. Atur nilai yang sama di Supabase (Authentication > Sign In / Providers > Email > Minimum password length).
```

**`const val PASSWORD_MAX_LENGTH = 72`**

```text
Batas atas kata sandi; bcrypt di server hanya memakai 72 byte pertama, jadi lebih panjang dari ini sia-sia.
```

**`fun normalizeEmail(raw: String): String? {`**

```text
Email dirapikan (spasi ujung dibuang). Null bila bentuknya jelas tidak valid; server tetap yang memutuskan akhirnya.
```

**`fun passwordProblem(password: String): String? = when {`**

```text
Alasan kata sandi ditolak (dalam bahasa Indonesia), atau null bila memenuhi syarat.
```

**`fun describeAuthError(raw: String?): String {`**

```text
Mengubah pesan galat mentah dari server menjadi kalimat Indonesia yang bisa ditindaklanjuti. Pencocokan memakai
potongan teks (bukan kelas galat SDK) agar tidak bergantung pada nama kelas yang bisa berubah antarversi SDK.
Pesan yang tidak dikenali dikembalikan apa adanya di dalam kalimat umum, supaya pengguna dan pengembang tetap melihat sebabnya.
```

**`object AuthLinks {`**

```text
Alamat deep link login: peramban atau aplikasi email membuka aplikasi lewat alamat ini.
```

**`const val SCHEME = "com.ruangkerja.companion"`**

```text
Harus sama dengan `scheme` dan `host` pada filter intent `AuthCallbackActivity` di manifest.
```

**`const val REDIRECT_URL = "$SCHEME://$HOST"`**

```text
Daftarkan alamat ini PERSIS di Supabase: Authentication > URL Configuration > Redirect URLs.
```

**`fun isRecovery(uri: String?): Boolean {`**

```text
True bila tautan berasal dari email atur ulang kata sandi (`type=recovery` di fragmen atau query).
```

**`fun isAuthLink(uri: String?): Boolean =`**

```text
True bila tautan ditujukan ke aplikasi ini (skema dan host cocok).
```

**`object AuthLinkEvents {`**

```text
Peristiwa dari deep link yang perlu diketahui lapisan lain. Object tunggal (bukan terikat Activity) karena
`AuthCallbackActivity` dan `AppViewModel` hidup terpisah. Hanya berisi penanda; sesi login itu sendiri diurus SDK Supabase.
```

**`val passwordRecovery = MutableStateFlow(false)`**

```text
True sejak tautan atur ulang kata sandi dibuka sampai pengguna selesai mengisi kata sandi baru (atau keluar).
```

**`object RecoveryRequest {`**

```text
[BARU, 8 Des — v2.2.120, audit pra-rilis] Jendela "permintaan atur ulang kata sandi sedang menunggu tautan email".
Alasan: dengan alur PKCE (lihat K-44) tautan atur ulang kata sandi hanya membawa `?code=...`, TANPA `type=recovery`, jadi
[AuthLinks.isRecovery] saja tidak lagi cukup untuk memunculkan dialog kata sandi baru. Aplikasi sendiri tahu kapan pengguna
baru meminta atur ulang (di perangkat ini; PKCE memang mensyaratkan perangkat yang sama), jadi waktu kedaluwarsa jendela
dicatat di SharedPreferences (selamat dari proses yang dimatikan saat pengguna membuka email) dan dibaca saat tautan kembali.
Logika waktu dibuat murni ([isOpen]) supaya bisa diuji tanpa Android.
```

**`const val TTL_MILLIS = 55 * 60_000L`**

```text
Sedikit di bawah masa berlaku tautan atur ulang Supabase (bawaan 1 jam).
```

**`fun isOpen(expiresAt: Long, nowMillis: Long): Boolean =`**

```text
True bila [expiresAt] masih di depan [nowMillis] dan tidak lebih jauh dari [TTL_MILLIS] (nilai rusak atau dari masa depan ditolak).
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/AuthSession.kt

**`data class AuthUser(val id: String, val email: String?, val accessToken: String) {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 5] Data sesi minimal yang dibutuhkan aplikasi tentang pengguna yang sedang
masuk. Sengaja BUKAN tipe dari SDK Supabase, supaya perubahan SDK tidak merambat ke layar dan controller.
(Dulu bersarang di `SupabaseAuthManager.AuthUser`; dipindah ke sini supaya pemakainya tidak perlu mengenal
implementasi Supabase.)
`accessToken` adalah JWT sesi Supabase Auth (bukan token Google); dipakai `AiProxyClient` untuk header
"Authorization: Bearer" ke ai-proxy. Nilainya ikut diperbarui otomatis tiap sesi di-refresh.
```

**`override fun toString(): String = "AuthUser(id=$id, email=$email, accessToken=***)"`**

```text
[BARU, 10 Des — audit keamanan A-4] Data class mencetak semua field di toString(); JWT sesi tidak boleh ikut
bila objek ini suatu saat masuk log atau pesan galat.
```

**`interface AuthSession {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 5] Yang dibutuhkan aplikasi dari sistem akun: siapa yang sedang masuk, masuk
dengan Google, dan keluar. `SyncManager`, `AccountSyncController`, `AiProxyClient`, dan `AiEngine` bergantung pada
antarmuka ini, bukan pada object `SupabaseAuthManager`; implementasi Supabase-nya adalah [SupabaseAuthSession].
```

**`val currentUser: StateFlow<AuthUser?>`**

```text
Pengguna yang sedang masuk, atau null bila belum masuk (termasuk selama sesi tersimpan masih dibaca).
```

**`suspend fun signInWithGoogle(context: Context): Result<Unit>`**

```text
`context` harus activity context karena Credential Manager menampilkan bottom sheet.
```

**`/** Masuk dengan email dan kata sandi. Gagal (kata sandi salah, email belum dikonfirmasi, `**

```text
───────── [BARU, 8 Des — v2.2.118, login baru] Email + kata sandi, dan login sosial lewat peramban ─────────
```

**`suspend fun signInWithEmail(email: String, password: String): Result<Unit>`**

```text
Masuk dengan email dan kata sandi. Gagal (kata sandi salah, email belum dikonfirmasi, dst.) = `Result.failure` dengan pesan mentah dari server.
```

**`suspend fun signUpWithEmail(email: String, password: String): Result<SignUpOutcome>`**

```text
Daftar dengan email dan kata sandi. Bila "Confirm email" di Supabase aktif, sesi BELUM terbentuk dan hasilnya
[SignUpOutcome.ConfirmationRequired] (pengguna harus membuka tautan di email); bila tidak aktif, langsung [SignUpOutcome.SignedIn].
```

**`suspend fun sendPasswordReset(email: String): Result<Unit>`**

```text
Kirim email atur ulang kata sandi. Tautan di email membuka aplikasi lewat deep link (lihat [AuthLinks]).
```

**`suspend fun updatePassword(newPassword: String): Result<Unit>`**

```text
Ganti kata sandi akun yang sedang masuk (dipakai setelah tautan atur ulang dibuka).
```

**`suspend fun signInWithSocial(provider: SocialProvider): Result<Unit>`**

```text
Mulai login sosial: membuka peramban sistem. Fungsi ini kembali begitu peramban terbuka; sesi baru terbentuk
belakangan, saat deep link kembali ke aplikasi (lihat `AuthCallbackActivity`) dan `currentUser` berubah.
```

**`enum class SocialProvider(val label: String) { Discord("Discord"), Facebook("Facebook") }`**

```text
Penyedia login sosial yang tersedia selain Google. Menambah satu penyedia = satu entri di sini + satu cabang di implementasi.
```

**`enum class SignUpOutcome { SignedIn, ConfirmationRequired }`**

```text
Hasil pendaftaran email.
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/GoogleCalendarAuth.kt

**`import android.content.Context`**

```text
⚠️ CATATAN JUJUR, sama semangatnya kayak header SupabaseAuthManager.kt: file ini BARU, belum
pernah dites di device beneran (gak ada compiler di sandbox ini). Bentuk API di bawah
(AuthorizationRequest.builder(), .setRequestedScopes(), AuthorizationResult.hasResolution()/
.pendingIntent/.accessToken, getAuthorizationResultFromIntent()) based on dokumentasi resmi
"Authorization | Google Identity for Android" — SATU hal yang paling mungkin meleset:
`AuthorizationRequest.builder()` (huruf kecil, gaya statis khas paket
com.google.android.gms.auth.api.identity.*) VS `AuthorizationRequest.Builder()` (huruf besar,
gaya constructor kayak GetCredentialRequest.Builder() di SupabaseAuthManager.kt). Kalau
compile error "unresolved reference: builder", ganti ke .Builder() (baris ini juga).
KENAPA FILE TERPISAH dari SupabaseAuthManager.kt: itu login (Credential Manager, dapet ID
token doang buat identitas) — SAMA SEKALI GAK OTOMATIS dapet akses API Google apa pun,
termasuk Calendar. Ini scope AUTHORIZATION terpisah (dapet access token buat manggil Calendar
API v3), pakai library beda (play-services-auth, BUKAN androidx.credentials/googleid) —
butuh serverClientId YANG SAMA (BuildConfig.GOOGLE_WEB_CLIENT_ID) di Google Cloud Console,
tapi dua flow ini independen satu sama lain.
DEPENDENSI BARU yang harus ditambahin manual ke app/build.gradle (file ini gak ke-upload,
jadi gak bisa diedit langsung dari sini):
implementation("com.google.android.gms:play-services-auth:21.2.0")
Dan di Google Cloud Console (project yang sama tempat GOOGLE_WEB_CLIENT_ID dibuat): aktifkan
"Google Calendar API" di API Library, lalu pastikan OAuth consent screen-nya nyantumin scope
https://www.googleapis.com/auth/calendar.events.
```

**`object GoogleCalendarAuth {`**

```text
Otorisasi scope Google Calendar (terpisah dari login, lihat catatan header). Dipakai lewat
fungsi "ensure..." di layar (TaskScreen.kt) — sama posisinya kayak ensureCalendarPermission/
ensureNotificationPermission yang udah ada, cuma yang diminta di sini bukan izin Android tapi
izin scope Google. GoogleCalendarService.kt (network) yang benar-benar manggil Calendar API
pakai access token hasil dari sini.
```

**`private val CALENDAR_SCOPE = Scope("https://www.googleapis.com/auth/calendar.events")`**

```text
calendar.events: cukup buat bikin/hapus event, TIDAK bisa baca/ubah pengaturan kalender
atau kalender lain milik user — sengaja scope paling sempit yang RKR butuh (bukan scope
"calendar" penuh), prinsip least-privilege sekalian bikin proses verifikasi Google (kalau
suatu saat app-nya dipublikasi ke Play Store) jauh lebih ringan dibanding scope penuh.
```

**`suspend fun authorize(context: Context): AuthOutcome = suspendCancellableCoroutine { cont `**

```text
Minta akses scope Calendar. Kalau user udah pernah kasih izin ini sebelumnya, Google Play
Services BIASANYA langsung ngasih access token TANPA nampilin dialog apa pun (Authorized
langsung). Kalau belum pernah/dicabut, hasilnya NeedsConsent — UI (TaskScreen.kt) HARUS
launch intentSenderRequest-nya lewat launcher dari
rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()),
lalu panggil resultFromIntent() di callback launcher itu buat ambil token final.
```

**`fun resultFromIntent(context: Context, data: Intent?): AuthOutcome {`**

```text
Dipanggil dari callback launcher (StartIntentSenderForResult), abis user selesai di layar
consent Google — `data` adalah ActivityResult.data apa adanya, boleh null kalau user
membatalkan (back/tutup dialog).
```

**`suspend fun getAccessTokenSilently(context: Context): String? = suspendCancellableCoroutin`**

```text
Best-effort TANPA UI sama sekali — dipakai pas hapus tugas (delete gak boleh keblokir
nunggu dialog consent). Kalau ternyata butuh consent (belum pernah diizinkan/udah dicabut),
langsung balikin null, TIDAK nyoba nampilin dialog apa pun.
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/GoogleDriveAuth.kt

**`import android.content.Context`**

```text
[BARU, v2.2.161] Izin Google Drive, pola sama dengan GoogleCalendarAuth.kt. Cakupan drive.file: aplikasi hanya
bisa melihat dan mengubah berkas yang dibuatnya sendiri, bukan isi Drive lain milik pengguna.
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/GoogleNonce.kt

**`object GoogleNonce {`**

```text
[BARU, 10 Des — audit keamanan A-1] Nonce untuk masuk dengan Google lewat Credential Manager.
Aturan Supabase Auth untuk `signInWith(IDToken)`: ke Google dikirim nonce yang sudah di-hash (SHA-256, heksadesimal
huruf kecil), ke Supabase dikirim nonce MENTAH. Supabase meng-hash nonce mentah itu sendiri lalu mencocokkannya
dengan klaim `nonce` di token ID Google. Dulu nonce mentah dikirim ke keduanya, sehingga pencocokan gagal ("Nonces
mismatch") dan jalan keluarnya adalah menyalakan "Skip Nonce Check" di dashboard, yang membuat token ID yang
pernah terekam bisa dipakai ulang.
```

**`fun newRaw(random: SecureRandom = SecureRandom()): String {`**

```text
Nonce mentah acak: 32 byte dari [SecureRandom] dalam bentuk 64 karakter heksadesimal.
```

**`fun hashed(raw: String): String =`**

```text
Nilai yang dikirim ke Google (`setNonce`): SHA-256 dari [raw], heksadesimal huruf kecil.
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/SupabaseAuthManager.kt

**`import android.content.Context`**

```text
⚠️ CATATAN JUJUR SEBELUM PAKAI FILE INI ⚠️
Riwayat perbaikan file ini (biar jelas bagian mana yang udah teruji beneran vs baru):
1. Alur Credential Manager (androidx.credentials/googleid) — dari dokumentasi resmi Android,
SUDAH JALAN dikonfirmasi via testing beneran.
2. `provider = Google` (bukan string) — SUDAH JALAN, dikonfirmasi lewat compile+testing.
3. TYPE_NO_CREDENTIAL → ganti GetGoogleIdOption jadi GetSignInWithGoogleOption — SUDAH JALAN,
dikonfirmasi testing beneran (abis SHA-1 debug didaftarin ke Google Cloud Console).
4. "Account reauth failed" → daftarin SHA-1 debug sebagai OAuth client tipe Android di Google
Cloud Console (terpisah dari yang tipe Web) — SUDAH JALAN, dikonfirmasi testing beneran.
5. "Nonces mismatch" → dulu diatasi dengan menyalakan "Skip nonce checks" di Supabase Dashboard.
[10 Des — audit keamanan A-1] Penyebab sebenarnya: nonce mentah dikirim ke Google. Kini ke Google dikirim
hash SHA-256-nya dan ke Supabase nonce mentah (lihat GoogleNonce.kt). Setelah masuk dengan Google teruji
di HP, "Skip nonce checks" HARUS dimatikan kembali (langkah di docs/PANDUAN_PASANG_DAN_TES.md).
6. Bug auto-logout tiap app ditutup → currentUser sekarang diturunkan dari
client.auth.sessionStatus (collect terus), bukan dicek sekali via currentUserOrNull() —
ini BARU, belum sempat dites ulang di device beneran. Kalau masih ke-logout juga abis ini,
kemungkinan penyebabnya soal PERSISTENCE session-nya sendiri (auth-kt butuh storage
implementation yang jalan bener di Android — default-nya seharusnya udah otomatis pakai
SharedPreferences, tapi ini belum diverifikasi eksplisit dari source code).
Nama-nama field/class di bawah (SessionStatus.Authenticated.session.user, dst) dikonfirmasi
LANGSUNG dari source code resmi supabase-kt, bukan tebakan lagi.
```

**`object SupabaseAuthManager {`**

```text
Login Google (opsional) + sesi Supabase. Dipakai lewat AppViewModel, JANGAN dipanggil
langsung dari UI — biar Supabase-kt tetap jadi detail implementasi yang terisolasi di sini,
konsisten sama pola AiEngine yang nyembunyiin OkHttp/Gemini/Groq dari ViewModel & UI.
Login ini opsional untuk HAMPIR SEMUA fitur — RuangKerja Ringkas tetap 100% jalan tanpa login
untuk materi/tugas/kalender (local-first). Jangan gate fitur-fitur itu di belakang status
login ini.
[UBAH, 27 Okt — keputusan eksplisit William, lihat CHANGELOG] SATU PENGECUALIAN: fitur AI
bawaan (jalur gratis lewat ai-proxy Supabase — BUKAN BYOK, lihat AiProxyClient.kt) SEKARANG
WAJIB login. Alasannya BUKAN soal fitur belajar inti vs tidak — ini soal siapa yang nanggung
biayanya: AI bawaan dibiayai key pribadi William yang dibagi ke SEMUA pengguna lewat satu
endpoint publik, sedangkan materi/tugas/kalender murni data milik user sendiri (nggak ada biaya
bersama yang bisa disalahgunakan). Tanpa identitas akun asli, siapa pun yang berhasil
nge-decompile APK dan nemu URL+anon key bisa nghabisin jatah AI SEMUA orang tanpa ketauan siapa
pelakunya (device_id lama gampang direset install-ulang). Login Supabase Auth ngasih identitas
yang DIVERIFIKASI SERVER (bukan tebakan), dipakai ai-proxy buat jaga kuota per akun — lihat
planning lengkapnya di percakapan 26-27 Okt. BYOK (API key sendiri di Pengaturan > Lanjutan)
TETAP tidak perlu login — itu kuota Google/provider milik user sendiri, bukan milik William.
```

**`val client by lazy {`**

```text
[UBAH, 4 Des — audit SOLID DIP, langkah 5] `AuthUser` (dulu bersarang di sini) pindah ke AuthSession.kt sebagai tipe
tingkat atas, beserta penjelasan `accessToken` (JWT sesi Supabase, otomatis ikut ter-refresh karena `currentUser`
diturunkan ulang tiap sessionStatus berubah). Pemakai di luar paket auth bergantung pada `AuthSession`, bukan object ini.
```

**`install(Auth) {`**

```text
[UBAH, 8 Des — v2.2.118, login baru] `scheme` dan `host` = alamat deep link tempat peramban/aplikasi email
mengembalikan pengguna ke aplikasi (OAuth Discord/Facebook, konfirmasi email, atur ulang kata sandi). Harus sama
dengan [AuthLinks], filter intent `AuthCallbackActivity`, dan Redirect URLs di dashboard Supabase.
```

**`flowType = FlowType.PKCE`**

```text
[BARU, 8 Des — v2.2.120, audit pra-rilis] PKCE, bukan alur implicit bawaan. Pada alur implicit, tautan
`com.ruangkerja.companion://login-callback#access_token=...&refresh_token=...` dari aplikasi atau halaman web
MANA PUN diterima begitu saja, sehingga penyerang bisa memasukkan aplikasi ke AKUN PENYERANG (data yang
lalu dibuat korban tersinkron ke akun penyerang). Pada PKCE, tautan hanya membawa `code` yang hanya bisa
ditukar dengan `code_verifier` rahasia yang dibuat perangkat ini saat memulai login, jadi tautan palsu gagal.
Konsekuensi: tautan email (konfirmasi, atur ulang) harus dibuka di HP yang sama dengan yang memintanya.
```

**`private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)`**

```text
Scope umur-panjang milik object ini sendiri (bukan viewModelScope) — auth-kt perlu terus
"didengerin" statusnya SELAMA app hidup, independen dari ViewModel mana pun yang kebetulan
lagi collect dia.
```

**`val currentUser: StateFlow<AuthUser?> = client.auth.sessionStatus`**

```text
[FIX bug auto-logout] SEBELUMNYA ini MutableStateFlow yang aku update MANUAL (abis
sign-in sukses, abis sign-out, abis restoreSession() sekali di awal via
currentUserOrNull()). Ternyata auth-kt punya state SessionStatus.Initializing pas app
baru buka (dia lagi baca sesi tersimpan dari disk) — currentUserOrNull() yang dipanggil
SEKALI di awal itu race, kepanggil SEBELUM proses baca itu kelar, jadi keburu null dan
ke-anggep "belum login" padahal sesinya sebenernya ada tersimpan.
Sekarang currentUser DITURUNKAN LANGSUNG dari client.auth.sessionStatus (di-collect
terus-terusan, bukan dicek sekali) — otomatis nunggu Initializing kelar dulu sebelum
nentuin status beneran, nggak ada lagi kemungkinan race semacam itu. Ini juga berarti
signInWithGoogle()/signOut() di bawah nggak perlu lagi update state ini secara manual —
begitu auth-kt sendiri pindah status, flow ini otomatis ikut kebarui.
```

**`suspend fun signInWithGoogle(context: Context): Result<Unit> {`**

```text
Alur: Credential Manager minta ID token Google (native, nggak buka browser) -> token itu
dikirim ke Supabase Auth buat mulai sesi. `context` HARUS activity context (bukan
application context) karena Credential Manager perlu nampilin bottom sheet UI.
CATATAN NONCE [10 Des — audit keamanan A-1]: ke Google dikirim hash SHA-256 dari nonce
(`setNonce(GoogleNonce.hashed(rawNonce))`), ke Supabase nonce MENTAH (`nonce = rawNonce`).
Supabase meng-hash sendiri nonce mentah itu lalu mencocokkannya dengan klaim `nonce` di token.
Dengan begitu "Skip Nonce Check" di Supabase Dashboard (Authentication > Providers > Google)
TIDAK diperlukan dan harus dimatikan.
```

**`val googleIdOption = GetSignInWithGoogleOption.Builder(serverClientId = BuildConfig.GOOGLE`**

```text
[PERCOBAAN] Ganti dari GetGoogleIdOption (bottom sheet otomatis, auto-filter akun)
ke GetSignInWithGoogleOption (tombol eksplisit, TANPA auto-filter) — beda jalur
pencarian kredensial di Google Play Services. Error TYPE_NO_CREDENTIAL yang kita
alamin kejadian persis di tahap filtering itu, jadi ini kandidat kuat buat behave
beda. Kalau ini JUGA gagal dengan error yang sama, baru itu bukti kuat masalahnya
di level Play Services/akun, bukan di pilihan API kita.
```

**`val chain = generateSequence(e as Throwable) { it.cause }`**

```text
[FIX] e.message doang sering cuma nunjukin ringkasan tipe error ("No credentials
available"), sementara detail SPESIFIK (kode status asli dari Google Play
Services, misal "16: [28433] Cannot find a matching credential") biasanya
ketimbun di e.cause (atau cause-nya-cause, bisa berlapis). Susurin seluruh rantai
cause-nya biar nggak ada detail yang kelewat.
```

**`}`**

```text
Best-effort — auth-kt tetap transisi sessionStatus ke NotAuthenticated di sisi
lokal walau request signOut ke server gagal (mis. lagi offline).
```

**`AuthLinkEvents.passwordRecovery.value = false`**

```text
[BARU, 8 Des — v2.2.118] Keluar membatalkan permintaan atur ulang kata sandi yang belum selesai.
```

**`private inline fun <T> authCall(block: () -> T): Result<T> = try {`**

```text
═══════════ [BARU, 8 Des — v2.2.118, login baru] Email + kata sandi dan login sosial ═══════════
Semua fungsi mengembalikan Result; pesan galatnya DIRAPIKAN di lapisan atas lewat describeAuthError (pesan mentah
dari server dibawa apa adanya di Throwable.message). `CancellationException` selalu dilempar ulang.
```

**`suspend fun signUpWithEmail(email: String, password: String): Result<SignUpOutcome> = auth`**

```text
Sesi terbentuk langsung hanya bila "Confirm email" di dashboard MATI; bila aktif, pengguna harus membuka tautan di email.
```

**`suspend fun sendPasswordReset(email: String): Result<Unit> = authCall {`**

```text
Tautan di email memakai alamat deep link bawaan (scheme://host dari konfigurasi Auth di atas).
```

**`suspend fun signInWithSocial(provider: SocialProvider): Result<Unit> = authCall {`**

```text
Membuka peramban sistem ke halaman login penyedia. Fungsi ini kembali begitu peramban terbuka; sesi baru masuk
saat deep link kembali ([handleDeepLink]) dan `currentUser` berubah.
```

**`fun handleDeepLink(intent: android.content.Intent, prefs: android.content.SharedPreference`**

```text
Dipanggil `AuthCallbackActivity` saat deep link kembali ke aplikasi (OAuth, konfirmasi email, atur ulang kata sandi).
SDK membaca token dari tautan dan membentuk sesi; `currentUser` lalu berubah sendiri. Tautan atur ulang kata sandi
ditandai lewat [AuthLinkEvents.passwordRecovery] supaya layar meminta kata sandi baru. WAJIB dipanggil dari thread
latar (object ini membuat klien Supabase saat pertama disentuh; lihat catatan perbaikan startup v2.2.94).
```

**`val isRecovery = AuthLinks.isRecovery(link) || RecoveryRequest.isOpen(prefs)`**

```text
PKCE: tautan atur ulang kata sandi tidak membawa `type=recovery`; dikenali dari jendela waktu yang dibuka saat
pengguna meminta atur ulang di perangkat ini ([RecoveryRequest]). `isRecovery(link)` tetap dipakai sebagai tanda tambahan.
```

**`client.handleDeeplinks(`**

```text
Penanda atur ulang kata sandi dinyalakan HANYA setelah SDK berhasil membentuk sesi dari tautan itu. Tautan yang
kedaluwarsa atau sudah dipakai tidak boleh meninggalkan penanda menggantung (nanti memunculkan dialog salah
sasaran pada login biasa).
```

## app/src/main/kotlin/com/ruangkerja/companion/auth/SupabaseAuthSession.kt

**`class SupabaseAuthSession(private val prefs: () -> SharedPreferences) : AuthSession {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 5] Implementasi [AuthSession] di atas [SupabaseAuthManager]. Hanya meneruskan
panggilan, dan SENGAJA tidak menyentuh `SupabaseAuthManager` saat dibuat: object itu membuat klien Supabase (Ktor dan
kotlin-reflect) dan harus tetap diinisialisasi di thread latar, bukan di main thread saat `AppViewModel` dibuat
(lihat perbaikan startup v2.2.94). Object baru tersentuh ketika `currentUser`, `signInWithGoogle`, atau `signOut`
pertama kali dipanggil.
```

**`if (result.isSuccess) RecoveryRequest.open(prefs())`**

```text
Buka jendela pengenal tautan atur ulang (lihat RecoveryRequest) hanya bila permintaan benar-benar terkirim.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/AppRepository.kt

**`// [UBAH, 4 Des — audit SOLID DIP, langkah 6] 'db' bertipe antarmuka LocalDataSource, buka`**

```text
[BARU, V2.0.1] Sinkronisasi cloud nambah SATU prinsip penting di file ini:
insertX/updateX/deleteX (dipanggil UI/ViewModel, "USER yang ubah sesuatu"):
- insert/update SELALU nyetempel updatedAt yang FRESH (System.currentTimeMillis()).
- delete SELALU nyatet tombstone ke SyncMetaStore, biar SyncManager tau nanti
ada yang perlu diberitahu ke server pas sync berikutnya.
applyRemoteXxx (dipanggil SyncManager doang, "SERVER yang ubah sesuatu lewat pull"):
- TIDAK nyetempel updatedAt baru — data dari server udah bawa updatedAt-nya
sendiri, kalau ditimpa stempel fresh di sini mekanisme Last-Write-Wins bisa
korup (baris yang BARU DI-PULL keliatan "baru diubah barusan" padahal
cuma dipindahin apa adanya).
- TIDAK nyatet tombstone — kalau ikut nyatet, tombstone itu bakal ke-push BALIK
ke server tiap sync berikutnya buat sesuatu yang SERVER SENDIRI yang bilang
duluan. Nggak fatal (trigger LWW di server tetap nolak/no-op), tapi boros.
Beberapa applyRemoteXxx juga sengaja manggil method LOKAL yang BEDA dari
pasangan insertX/updateX-nya (mis. applyRemoteUpsertMaterial manggil
db.updateMaterial, BUKAN db.insertMaterial) — soalnya insertX/updateX di
LocalStorage.kt TERNYATA nggak seragam semantiknya (sebagian upsert-by-id,
sebagian append polos, sebagian no-op kalau id belum ada). Tiap keputusan
dijelasin di komentar masing-masing fungsi di bawah.
```

**`class AppRepository(private val db: LocalDataSource, private val syncMeta: SyncMetaStore) `**

```text
[UBAH, 4 Des — audit SOLID DIP, langkah 6] `db` bertipe antarmuka LocalDataSource, bukan kelas LocalStorage.
```

**`val writeFailures: Flow<WriteFailure> get() = db.writeFailures`**

```text
Kegagalan menulis ke penyimpanan perangkat (disk penuh dan sejenisnya); diteruskan dari penyimpanan lokal.
```

**`override suspend fun awaitFullyReady() = db.awaitFullyLoaded()`**

```text
[BARU, optimasi startup] Beda dari isReady() di atas (yang cuma nunggu data "inti" biar
Beranda cepet muncul) — ini nunggu SEMUA data lokal kebaca, termasuk flashcard & chunks.
Dipakai SyncManager SEBELUM push, karena sync perlu liat data lengkap, bukan cuma yang
"inti" (lihat LocalStorage.readyHeavy()/awaitFullyLoaded()).
```

**`override fun allWorkspacesOnce() = db.allWorkspacesOnce()`**

```text
Ekspor — snapshot semua data lintas workspace
```

**`override fun workspaces(): Flow<List<Workspace>> = db.workspacesFlow()`**

```text
── Workspace ───────────────────────────────────────────────────────
```

**`val chapterIds = db.chaptersFlow(id).first().map { it.id }`**

```text
Kumpulin dulu SEMUA yang bakal ke-cascade lokal (chapter, material, flashcard set-nya)
SEBELUM db.deleteWorkspace beneran mecahnya — biar semuanya kebagian tombstone
masing-masing, bukan cuma workspace-nya doang. ON DELETE CASCADE di schema.sql TIDAK
nolong di sini: itu cuma jalan buat hard DELETE beneran, sedangkan kita SELALU
soft-delete lewat UPDATE deleted_at (lihat schema.sql poin 2).
```

**`db.suggestionsFlow().first().filter { it.workspaceId == id }.forEach { db.deleteSuggestion`**

```text
[FIX, 29 Okt — audit SEDANG #1, pola sama kayak deleteDraft() di bawah/16 Okt]
DraftSuggestion (entri histori Notification Center) yang workspaceId-nya nunjuk ke
workspace ini SEBELUMNYA gak ikut dibersihin pas workspace-nya dihapus — entrinya
nyangkut nunjuk ke workspace yang udah gak ada selamanya (status PENDING/SEEN/SNOOZED
gak pernah ke-resolve dari UI, badge Notification Center nyala terus). DraftSuggestion
LOCAL-ONLY (gak disync ke server — lihat deleteSuggestion() di bawah, gak ada
recordTombstone di situ), jadi cukup bersihin lokal aja di sini, gak perlu tombstone.
```

**`syncMeta.recordTombstone(SyncEntity.FLASHCARD_SET, it)`**

```text
chapter_id JUGA PK flashcard_sets
```

**`override suspend fun applyRemoteUpsertWorkspace(w: Workspace) {`**

```text
[FIX, 27 Nov] `favorited` LOKAL-SAJA (gak ada di server) — dulu ke-reset ke false tiap pull.
insertWorkspace lokal udah upsert-by-id.
```

**`override fun chapters(wsId: String): Flow<List<Chapter>> = db.chaptersFlow(wsId)`**

```text
── Chapter ─────────────────────────────────────────────────────────
```

**`override fun allChaptersFlow(): Flow<List<Chapter>> = db.allChaptersFlow()`**

```text
[BARU, 18 Nov — fitur "Favorit"]
```

**`override suspend fun applyRemoteUpsertChapter(c: Chapter) {`**

```text
insertChapter lokal upsert-by-id (filter-out-lalu-tambah), aman dipakai buat kasus INSERT
maupun UPDATE hasil pull — beda sama updateChapter lokal yang cuma .map{} (no-op diam-diam
kalau id-nya belum ada sama sekali di list, yang justru kasus paling umum pas nge-pull
chapter BARU dari device lain).
[FIX, 27 Nov] `favorited` lokal-saja dipertahankan (lihat applyRemoteUpsertWorkspace).
```

**`override fun materials(chId: String): Flow<List<Material>> = db.materialsFlow(chId)`**

```text
── Material ────────────────────────────────────────────────────────
```

**`override fun allMaterialsFlow(): Flow<List<Material>> = db.allMaterialsFlow()`**

```text
[BARU, 18 Nov — "Materi Terbaru" di Beranda]
```

**`override suspend fun applyRemoteUpsertMaterial(m: Material) {`**

```text
PENTING: pakai db.updateMaterial (BUKAN db.insertMaterial!) — insertMaterial lokal cuma
append POLOS tanpa cek id (lihat LocalStorage.kt), bakal bikin baris DOBEL kalau materialnya
udah ada lokal dan ke-pull ulang lagi. updateMaterial lokal yang justru upsert-by-id benar.
[FIX, 27 Nov] `favorited` lokal-saja dipertahankan (lihat applyRemoteUpsertWorkspace).
```

**`override fun chunksForChapter(chId: String): List<MaterialChunk> = db.chunksForChapter(chI`**

```text
[BARU] Chunk materi buat RAG (Diskusi grounded) — TIDAK disinkronkan, lihat schema.sql
poin 6 (data turunan, bisa di-generate ulang dari Material kapan aja).
```

**`override fun chatThreads(chId: String): Flow<List<ChatThread>> = db.chatThreadsFlow(chId)`**

```text
── Diskusi — histori multi-thread (BARU, 13 Nov) ─────────────────────
Sama seperti Chunk di atas: TIDAK disinkronkan (tidak ada syncMeta.touchXxx di sini sama
sekali) — murni lokal per device, lihat catatan lengkap di Entities.kt ChatThread/ChatMsg.
```

**`override suspend fun updateChatMessage(m: ChatMsg, persist: Boolean) = db.updateChatMessag`**

```text
[BARU, 14-15 Nov — streaming native Diskusi] lihat catatan lengkap di LocalStorage.updateChatMessage.
```

**`override fun scheduleEntries(): Flow<List<ScheduleEntry>> = db.scheduleEntriesFlow()`**

```text
── ScheduleEntry — "Jadwal Hari Ini" (BARU, 16 Nov — redesain Beranda) ───────────────
Sama seperti ChatThread di atas: TIDAK disinkronkan (tidak ada syncMeta.recordTombstone
di sini sama sekali) — murni lokal per device, lihat catatan lengkap di Entities.kt.
```

**`override fun tasks(): Flow<List<Task>> = db.tasksFlow()`**

```text
── Task ────────────────────────────────────────────────────────────
```

**`override suspend fun applyRemoteUpsertTask(remote: Task) {`**

```text
insertTask MAUPUN updateTask lokal, SENDIRI-SENDIRI, bukan upsert-by-id yang aman (insert
= append polos bisa dobel; update = no-op diam-diam kalau id belum ada) — jadi keberadaannya
dicek manual di sini dulu. Di sinilah JUGA calendarEventId LOKAL device ini dipertahankan
(RemoteTask di SyncModels.kt memang sengaja nggak pernah bawa field ini).
```

**`val merged = remote.copy(calendarEventId = existing?.calendarEventId, favorited = existing`**

```text
[FIX, 27 Nov] `favorited` lokal-saja juga dipertahankan (bareng calendarEventId).
```

**`override suspend fun unlinkDanglingTaskWorkspaceRefs() {`**

```text
[FIX] Perbaikan data lokal buat task yang workspaceId-nya nunjuk ke workspace yang UDAH
GAK ADA (dihapus lokal SEBELUM deleteWorkspace() punya fix unlink-nya, ATAU dari sebelum
fitur sync ini ada sama sekali) — akar masalah sama persis kayak flashcard yatim, cuma di
sini task-nya sendiri TETAP valid, jadi diperbaiki (link basinya di-null-in), BUKAN dibuang.
SENGAJA pakai db.updateTask() LANGSUNG (bukan repo.updateTask()) — ini perbaikan data yang
udah salah dari awal, BUKAN "user baru saja mengedit sesuatu", jadi updatedAt ASLI-nya
dipertahankan apa adanya (gak di-stempel ulang), biar gak keliru menang di perbandingan LWW
padahal isinya cuma dibenerin link-nya doang.
```

**`override fun drafts(): Flow<List<Draft>> = db.draftsFlow()`**

```text
── Draft ───────────────────────────────────────────────────────────
```

**`override suspend fun deleteDraft(id: String) {`**

```text
[FIX, 16 Okt — temuan audit notifikasi #2] Dulu DraftSuggestion (entri histori Notification
Center + pemicu notifikasi harian ~19:00, lihat notification/DraftSuggestionCheckReceiver.kt)
gak ikut kehapus pas draft sumbernya kehapus — baik lewat hapus manual (deleteDraft ini) MAUPUN
abis "Pindahkan" (AppViewModel.finishMoveDraft, yang manggil db.deleteDraft lewat sini juga).
deleteSuggestion() FUNGSINYA UDAH ADA dari awal tapi gak pernah kepanggil dari manapun — kebuat,
lupa disambungin. Akibatnya entri basi nyangkut status SEEN/PENDING/SNOOZED SELAMANYA (badge
Notification Center & notifikasi harian cuma ngecek status, gak ngecek draft/workspace-nya
masih ada atau nggak), dan gak ada cara ngilanginnya dari UI (reopenSuggestion() diam-diam
no-op kalau draftId-nya udah gak ketemu). Satu draft bisa punya LEBIH dari satu entri suggestion
(kalau pernah cocok ke beberapa workspace beda di waktu beda — lihat suggestionId di
AppViewModel, kuncinya draftId+workspaceId) makanya di-filter semua yang draftId-nya cocok,
bukan cuma hapus satu id.
```

**`override suspend fun applyRemoteUpsertDraft(remote: Draft) {`**

```text
Sama kasusnya kayak Task barusan — insertDraft/updateDraft lokal sendiri-sendiri bukan
upsert yang aman, jadi cek keberadaannya dulu.
[FIX, 27 Nov — judul draft hilang tiap sinkron] Dulu `db.updateDraft(remote)` MENGGANTI
seluruh Draft lokal dengan versi remote — padahal remote cuma bawa id/content/timestamp
(judul pun gak ada di server), jadi tiap draft yang baru di-push (dan otomatis ikut ke-pull
balik, karena pull baca `updated_at > watermark`) kehilangan judul, snooze, daftar abaikan,
dan flag favorit-nya. Sekarang di-MERGE: title/content/createdAt/updatedAt dari remote
(updatedAt remote dipertahankan, TIDAK distempel baru), field LOKAL-SAJA dipertahankan dari
draft yang ada. Satu pengecualian: kalau title remote KOSONG tapi lokal terisi, pakai yang
lokal — melindungi baris lama di server (dibikin sebelum kolom title ada, atau di-push app
versi lama) dari menghapus judul yang masih ada di HP. Konsekuensi yang diterima: judul yang
sengaja dikosongkan di perangkat lain gak ikut merambat ke sini.
```

**`override suspend fun upsertDraft(d: Draft) {`**

```text
[BARU] Upsert draft yang aman dipakai UI autosave (lihat DraftEditorOverlay di
WorkspaceListScreen.kt) — beda dari insertDraft/updateDraft biasa di atas (yang
masing-masing SENDIRIAN bukan upsert-by-id yang aman, sama kasusnya kayak
applyRemoteUpsertDraft di atas), fungsi ini cek keberadaannya dulu: insert kalau baru,
update kalau udah ada — SATU pintu buat autosave yang gak perlu tau bedanya "draft ini
baru pertama kali disimpan atau enggak". TETAP stempel updatedAt fresh (beda dari
applyRemoteUpsertDraft yang buat SYNC, preserve timestamp remote apa adanya) karena ini
genuinely user yang lagi nulis/ngedit.
```

**`override fun suggestions(): Flow<List<DraftSuggestion>> = db.suggestionsFlow()`**

```text
[BARU, Fase 2 ekosistem draft] Notification Center — upsertSuggestion niru pola
upsertDraft di atas: exists-check by id (stabil, draftId+"_"+workspaceId) biar entri
LAMA di-update (bukan bikin baris baru tiap kali status suggestion yang sama berubah).
```

**`override fun flashcards(chId: String): List<FlashcardData> = db.flashcardsOnce(chId)`**

```text
── Flashcard ───────────────────────────────────────────────────────
```

**`override suspend fun saveFlashcards(chId: String, cards: List<FlashcardData>) {`**

```text
Dipanggil pas flashcard di-generate/diregenerasi user — stempel timestamp FRESH ke
bookkeeping sync (FlashcardData/LocalStorage nggak punya field updatedAt sendiri sama
sekali — lihat penjelasan lengkap soal ini di SyncModels.kt).
```

**`override suspend fun applyRemoteUpsertFlashcardSet(chId: String, cards: List<FlashcardData`**

```text
Dipakai SyncManager pas nerapin hasil pull — preserve timestamp DARI SERVER apa adanya
(remoteUpdatedAt), BUKAN stempel fresh baru (lihat catatan header file ini).
```

**`@Serializable`**

```text
── Ganti akun Google di HP yang sama (lihat SyncModels.kt & SyncManager.kt) ──────────
Data ekspor manual ("Ekspor Data" di Pengaturan) sengaja TERPISAH dari ini — itu buat
dibagikan/disimpan user sendiri, formatnya lebih ringkas (gak nyertain draft/flashcard).
Backup di sini otomatis, internal, buat SATU tujuan doang: jaring pengaman sebelum
wipeAllLocalDataForAccountSwitch() — makanya nyertain SEMUA entity yang bakal kehapus.
```

**`override suspend fun writeLocalBackup(filesDir: File, previousAccountEmail: String?): File`**

```text
Tulis SEMUA data lokal saat ini ke satu file JSON di penyimpanan internal aplikasi
(BUKAN cache — cache bisa dibersihin sistem kapan aja, ini harus tahan lama). Dipanggil
SEBELUM wipeAllLocalDataForAccountSwitch(); kalau ini gagal (lempar exception), pemanggil
(SyncManager.switchAccountAndPullFresh) WAJIB berhenti di situ, JANGAN lanjut wipe.
```

**`override suspend fun wipeAllLocalDataForAccountSwitch() { db.wipeAllLocalData() }`**

```text
Bersihin SEMUA data lokal — SENGAJA cuma dipanggil dari alur ganti-akun (lihat
SyncManager.switchAccountAndPullFresh), yang SELALU manggil writeLocalBackup() dulu
sebelum ini. TIDAK menyentuh syncMeta sama sekali — itu direset terpisah oleh pemanggil,
biar tanggung jawab "hapus data" vs "reset bookkeeping sync" tetap kelihatan sebagai dua
langkah yang jelas, bukan nyampur di satu fungsi.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/RepositoryRoles.kt

**`/** Kesiapan data lokal (pemuatan awal dan pemuatan penuh). */`**

```text
[BARU, 1 Des — audit SOLID, DIP langkah 2] Antarmuka peran (role interface) untuk lapisan data.
Controller di `viewmodel/` tadinya bergantung pada kelas konkret `AppRepository` (±75 anggota),
padahal tiap controller hanya memakai sebagian kecil. Sekarang tiap controller menerima hanya
antarmuka peran yang dipakainya, sehingga (1) bergantung pada abstraksi, bukan implementasi, dan
(2) dapat diuji dengan implementasi palsu (fake) tanpa `LocalStorage`/berkas JSON.
`AppRepository` mengimplementasikan semuanya; perilakunya TIDAK berubah. Anggota khusus sinkron
(`applyRemote*`, `all*Once` untuk push, `writeLocalBackup`, `wipeAllLocalDataForAccountSwitch`,
`unlinkDanglingTaskWorkspaceRefs`) sengaja belum diberi antarmuka: `SyncManager` masih memakai
`AppRepository` langsung (langkah berikutnya).
```

**`interface DataReadiness {`**

```text
Kesiapan data lokal (pemuatan awal dan pemuatan penuh).
```

**`interface ChunkStore {`**

```text
Potongan teks materi untuk RAG (lokal saja).
```

**`interface ChatStore {`**

```text
Thread dan pesan Diskusi (lokal saja).
```

**`interface DraftStore {`**

```text
Draft beserta saran pemindahannya.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/BackgroundDataReader.kt

**`interface BackgroundDataReader {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 7] Pembaca BACA-SAJA untuk data yang dibutuhkan proses latar belakang tanpa
menyalakan seluruh graf data aplikasi (receiver alarm: `BootReceiver`, `DraftSuggestionCheckReceiver`). Dulu tiap
receiver mengetahui nama berkas JSON dan cara membacanya sendiri (cek `exists()`, `readText()`, dekode). Kini
pengetahuan itu satu tempat, di sini, dan receiver hanya meminta daftar data.
Aturan yang sama dengan sebelumnya: berkas belum ada berarti daftar kosong; berkas ada tetapi rusak MELEMPAR
pengecualian (tiap pemanggil memutuskan sendiri akibatnya, seperti sebelumnya).
Nama berkas harus sama dengan yang ditulis [LocalStorage]; `BackgroundDataReaderTest` menjaganya dengan menulis lewat
`LocalStorage` lalu membaca lewat pembaca ini.
```

**`class FileBackgroundDataReader(private val dir: File) : BackgroundDataReader {`**

```text
Implementasi berbasis berkas; `dir` adalah `context.filesDir`, direktori yang sama dengan [LocalStorage].
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/CrudStore.kt

**`internal class CrudStore<T : Any>(`**

```text
[BARU, 5 Des — audit SOLID OCP] Operasi CRUD generik atas satu daftar entitas yang disimpan di satu berkas JSON.
Dulu tiap entitas di [LocalStorage] menulis ulang pola yang sama (baca daftar, hitung daftar baru, tulis berkas,
isi `MutableStateFlow`) sehingga menambah entitas berarti menyalin ±15 baris. Kini entitas baru cukup membuat satu
`CrudStore` dan memanggil operasi yang diperlukan.
Aturan yang dipertahankan dari kode lama (tidak ada perubahan perilaku):
- Urutan: berkas ditulis lebih dulu, lalu memori diperbarui. Satu-satunya pengecualian adalah [clear], yang dulu
mengosongkan memori lebih dulu (dipakai ganti akun).
- Kegagalan menulis tidak membatalkan pembaruan memori (K-30). Kegagalan dilaporkan oleh `write` itu sendiri
(lihat `JsonFileStore.failures`); hasil Boolean-nya sengaja diabaikan di sini.
- Kelas ini TIDAK memegang kunci dan TIDAK menunggu pemuatan awal. Pemanggil membungkus tiap panggilan dengan
`mutate { ready(); ... }` di [LocalStorage], persis seperti sebelumnya.
@param state    daftar di memori yang diamati UI.
@param idOf     pengambil id entitas.
@param write    menulis daftar ke berkas; mengembalikan false bila gagal.
```

**`fun insertReplacing(item: T) {`**

```text
Tambah; entitas lama dengan id sama dibuang lebih dulu (Ruang Kerja, Bab, utas Diskusi).
```

**`fun append(item: T) {`**

```text
Tambah di akhir tanpa memeriksa id (Materi, Tugas, Jadwal, Draf, Saran, pesan Diskusi).
```

**`fun replace(item: T) {`**

```text
Ganti entitas ber-id sama; bila tidak ada, daftar tidak berubah (tetap ditulis, seperti dulu).
```

**`fun update(id: String, transform: (T) -> T) {`**

```text
Ubah entitas ber-id [id] lewat [transform]; bila tidak ada, daftar tidak berubah.
```

**`fun upsert(item: T, persist: Boolean = true) {`**

```text
Ganti entitas ber-id sama, atau tambahkan di akhir bila belum ada (Materi, pesan Diskusi yang sedang streaming).
Bila [persist] false, hanya memori yang diperbarui dan berkas tidak ditulis.
```

**`fun remove(id: String) {`**

```text
Buang entitas ber-id [id].
```

**`fun replaceAll(list: List<T>) {`**

```text
Ganti seluruh isi dengan [list] (berkas lebih dulu, lalu memori).
```

**`fun clear() {`**

```text
Kosongkan: memori dulu, lalu berkas (urutan lama `wipeAllLocalData`).
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/Entities.kt

**`val updatedAt: Long = createdAt,`**

```text
[BARU] Buat sinkronisasi cloud (Last-Write-Wins) — lihat data/sync/SyncManager.kt.
Default = createdAt (bukan System.currentTimeMillis() terpisah), konsisten sama pola
Draft di bawah: baris yang baru dibuat & belum pernah diedit ulang, "terakhir diubah"-nya
ya pas dia dibuat, titik waktu yang SAMA persis, bukan dua pembacaan clock yang beda.
```

**`val favorited: Boolean = false`**

```text
[BARU, 18 Nov — fitur "Favorit" (redesain Beranda tahap 2)] SENGAJA field BARU & TERPISAH
dari `pinned` di atas — `pinned` udah punya makna/pemakaian sendiri (urutan tampil di
daftar Workspace), beda konsep dari "ditandai favorit buat muncul di layar Favorit
tersendiri". Nyentuh ini TIDAK mengubah perilaku `pinned` sama sekali. Default false,
data lama yang belum punya field ini otomatis kebaca false (kotlinx.serialization).
```

**`val updatedAt: Long = createdAt,`**

```text
[BARU] Buat sinkronisasi cloud (Last-Write-Wins) — lihat data/sync/SyncManager.kt.
```

**`val favorited: Boolean = false`**

```text
[BARU, 18 Nov — fitur "Favorit"] Lihat catatan lengkap di Workspace.favorited di atas —
pola & alasan persis sama.
```

**`val updatedAt: Long = createdAt,`**

```text
[BARU] Buat sinkronisasi cloud (Last-Write-Wins) — lihat data/sync/SyncManager.kt.
```

**`val favorited: Boolean = false`**

```text
[BARU, 18 Nov — fitur "Favorit"] Lihat catatan lengkap di Workspace.favorited di atas —
pola & alasan persis sama (terpisah dari `pinned`).
```

**`@Serializable`**

```text
── [BARU] Chunk materi buat RAG (Diskusi grounded) — potongan konten Material + vektor
embedding-nya. Disimpen LOKAL (chunks.json, pola sama kayak entity lain di file ini) —
keputusan "hybrid": lokal itu PRIMARY, Supabase (kalau dikonfigurasi nanti) OPSIONAL buat
sync/backup doang, app tetep jalan penuh tanpa itu. chapterId didup dari Material buat query
cepat "semua chunk di bab ini" tanpa join manual tiap pencarian.
```

**`@Serializable`**

```text
── Catatan cepat — TANPA Workspace/Chapter, buat kebutuhan mendadak. Sengaja minimal
(cuma content, gak ada title terpisah) — filosofinya "secepat mungkin nulis", bukan
terstruktur kayak Material. Ekosistem lanjutan (saran pindah ke Materi/Workspace abis
~seminggu) BELUM digarap — masih rencana. ──
```

**`val dismissedMatchWorkspaceId: String? = null,`**

```text
[DEPRECATED, 16 Okt — temuan audit notifikasi #2] Cuma nampung SATU id, jadi draft yang
di-"Abaikan" ke workspace A lalu belakangan ke workspace B bikin dismissal A KETIMPA &
kelupaan. Diganti dismissedMatchWorkspaceIds (Set) di bawah. Field ini DIBIARIN ADA di
class-nya BUKAN sebagai tambalan permanen — dia MASIH DIPAKAI, tapi cuma sesaat, sebagai
"jembatan baca" migrasi satu-arah: LocalStorage.coreJob (tempat drafts.json dibaca dari
disk) langsung gabungin isi field ini ke dismissedMatchWorkspaceIds begitu ke-load TERUS
ngosongin field ini lagi (null) di memori — lihat komentar lengkap di sana. Jadi data lama
gak pernah ILANG (digabung, bukan dibuang) dan gak ada lagi skenario "bisa nongol lagi
sekali abis update" — DraftMatcher/UI selalu baca state yang udah termigrasi sejak app
kebuka. Satu-satunya sisa dari field ini: `drafts.json` di disk masih nyimpen key lama
itu buat draft yang kebetulan gak pernah disave ulang abis migrasi (gak masalah, gak
kebaca/kepake lagi dari sini) — bukan karena logic-nya sengaja dibiarin baca dua sumber.
```

**`val dismissedMatchWorkspaceIds: Set<String> = emptySet(),`**

```text
[FIX, 16 Okt — temuan audit notifikasi #2] Ganti field di atas — nampung SEMUA id workspace
yang pernah di-"Abaikan" buat draft ini (bukan cuma yang terakhir). PENTING: field ini HARUS
dibawa manual tiap bikin Draft(...) baru dari draft lama (lihat DraftEditor.kt
commitAndClose & autosave) — bukan cuma lewat .copy(), soalnya dua tempat itu konstruksi
Draft dari nol tiap kali, sama kayak snoozedMatchUntil/dismissedMatchWorkspaceId yang udah
lebih dulu butuh perlakuan sama.
```

**`val snoozedMatchUntil: Long = 0L,`**

```text
[BARU, Fase 1 ekosistem draft] "Nanti" (snooze) BEDA dari "Abaikan" (field di atas) —
"Abaikan" = jangan saranin PASANGAN draft+workspace ini lagi; "Nanti" = jangan saranin
APAPUN buat draft ini dulu sampai waktu ini lewat (draft-nya lagi gak mau dipikirin,
bukan berarti saran-nya salah). epoch millis; 0 = gak lagi di-snooze.
```

**`val favorited: Boolean = false`**

```text
[BARU, 18 Nov — fitur "Favorit"] Lihat catatan lengkap di Workspace.favorited di atas.
```

**`val deadlineTime: String = "",`**

```text
"HH:mm"; kosong = tanpa jam (dianggap 09:00)
```

**`val calendarEventId: Long? = null,`**

```text
ID event kalender ON-DEVICE (CalendarContract) kalau tugas ini disinkron lewat jalur lama
[BARU] ID event di Google Calendar API (akun Google user sendiri, BUKAN kalender
default HP) — string bawaan Google, BEDA sifat dari calendarEventId di atas: yang ini
valid lintas-device (bukan device-local), jadi SENGAJA diikutkan ke sync cloud di
SyncModels.kt (calendarEventId tetap tidak).
```

**`val reminderEnabled: Boolean = false,`**

```text
pengingat notifikasi lokal aktif/tidak
```

**`val reminderMinutesBefore: Int = 1440,`**

```text
berapa menit sebelum deadline (default 1 hari)
[BARU] Buat sinkronisasi cloud (Last-Write-Wins) — lihat data/sync/SyncManager.kt.
CATATAN: calendarEventId di atas SENGAJA TIDAK ikut ke server (ID Calendar Provider
Android itu device-local, lihat supabase/schema.sql poin 6).
```

**`val favorited: Boolean = false`**

```text
[BARU, 18 Nov — fitur "Favorit"] Lihat catatan lengkap di Workspace.favorited di atas.
```

**`@Serializable`**

```text
[BARU, 16 Nov — redesain Beranda, permintaan William: "Jadwal Hari Ini" sebagai fitur BARU
(terpisah dari Task, tapi "terhubung" — lihat AppViewModel.jadwalHariIni) ] Satu ScheduleEntry
= satu slot jadwal berulang MINGGUAN (bukan tanggal spesifik) — cth "Kerja Kelompok, Senin &
Rabu, 13:00-15:00". daysOfWeek pakai konvensi java.time.DayOfWeek.value (1=Senin...7=Minggu)
biar gampang dicocokkan ke DateUtils.currentZoned().dayOfWeek.value tanpa konversi manual.
startTime/endTime format "HH:mm" (teks bebas divalidasi ringan di UI, BUKAN time-picker native
— keputusan sadar buat ngejaga risiko perubahan tetap kecil di ronde ini, lihat CHANGELOG).
Lokal-only, SENGAJA TIDAK ikut SyncManager — pola sama persis seperti ChatThread/MaterialChunk
di atas: AppRepository.scheduleEntries TIDAK memanggil syncMeta apa pun. Jadwal tidak disinkron
ke Supabase/device lain; murni per-device via LocalStorage (schedule_entries.json). Kalau nanti
mau disinkron, itu perubahan terpisah (skema Supabase + SyncManager) yang SENGAJA tidak disentuh
di ronde ini tanpa diskusi eksplisit dulu.
```

**`val startTime: String = "",`**

```text
"HH:mm", cth "13:00"
```

**`val endTime: String = "",`**

```text
"HH:mm", opsional
```

**`val daysOfWeek: Set<Int> = emptySet(),`**

```text
1=Senin .. 7=Minggu (java.time.DayOfWeek.value)
```

**`@Serializable`**

```text
[BARU, 13 Nov — permintaan William: Diskusi dengan histori multi-thread + pilih level
thinking, "kayak ai chat pada umumnya"] Satu ChatThread = satu percakapan Diskusi yang bisa
di-switch/dihapus terpisah dari percakapan lain di bab yang sama. title diisi OTOMATIS dari
pesan pertama (lihat AppViewModel.sendChat, pakai util/MarkdownPreview.markdownToPlainPreview
yang sama dengan preview kartu Materi) — TIDAK ada UI rename manual di versi ini, scope
sengaja dibatasi ke histori multi-thread + pilih level thinking saja, bukan manajemen thread
penuh (lihat working-agreement soal audit-before-fix/scope eksplisit).
Lokal-only, SENGAJA TIDAK ikut SyncManager — pola sama persis seperti MaterialChunk (RAG) di
atas: AppRepository.chatThreads/chatMessages TIDAK memanggil syncMeta.touchXxx apa pun. Histori
chat tidak disinkron ke Supabase/device lain; murni per-device via LocalStorage (chat_threads.json
/ chat_messages.json).
```

**`@Serializable`**

```text
[UBAH, 13 Nov] Dulu cuma role+text — murni in-memory di AppViewModel._chat, direset tiap
ganti bab (clearTransientState), TIDAK PERNAH benar-benar tersimpan ke disk. Sekarang
persisten lewat LocalStorage (chat_messages.json), jadi butuh id (key stabil buat LazyColumn
+ target hapus), threadId (FK ke ChatThread di atas), dan createdAt (urutan tampil per
thread). AMAN diubah bebas tanpa migrasi data lama — bentuk LAMA tidak pernah benar-benar ada
di disk sama sekali.
[BARU, 14-15 Nov — streaming native Diskusi, lihat project doc
audit-rencana-streaming-checkpoint-14nov2026.md] `status` BARU: "STREAMING" (masih diterima,
teks bisa masih berubah) | "COMPLETED" (jawaban final, boleh dikirim sbg histori ke AI) |
"FAILED" (gagal, teks berisi pesan error atau checkpoint terakhir sebelum gagal total) |
"CANCELLED" (dibatalkan user, teks = checkpoint terakhir kalau ada). Default "COMPLETED"
SENGAJA dipilih (bukan nullable atau enum tanpa default) supaya chat_messages.json LAMA
(sebelum field ini ada) tetap kebaca persis seperti sebelumnya TANPA migrasi apa pun —
kotlinx.serialization otomatis pakai default ini kalau field belum ada di JSON lama, dan
"COMPLETED" memang makna yang BENAR buat semua pesan lama (satu-satunya status yang ada
sebelum fitur ini, implisit). PENTING: AppViewModel.sendChat() WAJIB memfilter histori yang
dikirim ke AI ke role=="user" || status=="COMPLETED" — lihat catatan panjang di sana soal bug
lama (pesan "Error: ..." ikut kebaca AI sbg jawabannya sendiri) yang kebetulan ikut diperbaiki
field ini.
```

**`data class Flashcard(val id: String = UUID.randomUUID().toString(), val front: String, val`**

```text
Model Mind Map (MindMapNode/MindMapLink/MindMapData) pindah ke MindMap.kt — pohon bebas kedalaman; InfoType 5-tipe lama dihapus.
```

**`@Serializable`**

```text
[BARU, Fase 2 ekosistem draft] Riwayat saran pemindahan draft->workspace, buat layar
Notification Center. id STABIL (draftId+"_"+workspaceId, lihat util/DraftMatcher.kt) biar
draft yang diedit dikit gak bikin entri baru — entri LAMA di-update aja (lihat spek "duplicate
prevention"). confidence/status disimpen sebagai String (bukan enum langsung) biar data lama
tetap kebaca normal walau daftar status/tingkat kepercayaan di kode berubah di masa depan.
Snapshot judul (draft bisa kehapus/keganti pas udah ACCEPTED) & nama workspace/bab disimpen
literal di sini, BUKAN look-up live ke tabel Draft/Workspace/Chapter — biar histori tetap
bisa dibaca walau data aslinya udah berubah/ilang.
```

**`val draftContentSnapshot: String = "",`**

```text
[BARU, 19 Okt — masukan William: "untuk draft yang tanpa judul sedikit susah untuk di
kenali, bisa spoiler dikit gitu isinya"] Snapshot ISI draft (bukan cuma judul), dipakai
NotificationCenterScreen buat nampilin cuplikan isi pas draft-nya tanpa judul — field
baru dengan default "" biar data lama (sebelum field ini ada) tetap kebaca normal,
konsisten sama pola resolvedChapterNameSnapshot di bawah.
```

**`val confidence: String,`**

```text
"MEDIUM" | "HIGH"
```

**`val status: String,`**

```text
"PENDING" | "SEEN" | "ACCEPTED" | "DISMISSED" | "SNOOZED" | "RESOLVED"
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/JsonFileStore.kt

**`class WriteFailure(val filename: String, val cause: Throwable)`**

```text
[PECAH, 21 Nov — Kelompok A audit SOLID] Helper baca/tulis file JSON mentah — TADINYA fungsi
`private` di dalam LocalStorage sendiri (writeAtomic/quarantineCorruptFile/load/save/loadMap),
dipisah ke kelas sendiri ini murni biar LocalStorage fokus ke ATURAN BISNIS per-entity (cascade
delete, migrasi field lama, dst), bukan lagi juga megang detail I/O file (SRP). Isi/urutan
try-catch/nama file DISALIN APA ADANYA dari LocalStorage.kt, nol ubahan logic/perilaku — hanya
visibility yang berubah (dulu `private fun` di LocalStorage, sekarang method `internal` kelas
ini, dipanggil lewat `fileStore.xxx(...)` dari LocalStorage).
[FIX, 22 Nov — gagal compile pertama, laporan William] Percobaan pertama ronde ini pakai
`private val dir`/`private val json` + `inline fun` TANPA modifier (= public secara default) —
GAGAL compile beneran di AndroidIDE William: "Public-API inline function cannot access
non-public-API property" (8 error, di load/save/loadMap — ketiganya `inline fun <reified T>`
biar `json.decodeFromString<T>()`/`encodeToString<T>()` bisa infer T). Kotlin MEMANG melarang
fungsi inline yang levelnya public/internal mengakses properti yang levelnya LEBIH TERTUTUP
(di sini: `private`) — soalnya badan fungsi inline di-copy-paste ke titik pemanggilnya saat
compile, jadi kalau propertinya private, titik panggil di luar kelas ini (LocalStorage.kt)
nggak akan bisa "lihat" `dir`/`json` itu. SEBELUMNYA di LocalStorage.kt fungsi-fungsi ini
`private` juga (private SELURUHNYA, fungsi+properti sama-sama private, jadi aman) — begitu
dipisah jadi kelas sendiri yang harus dipanggil dari LUAR (LocalStorage.kt), levelnya WAJIB
naik, dan properti yang disentuh ikut naik levelnya juga. Diperbaiki: `dir`/`json` jadi
`internal val`, `load`/`save`/`loadMap` jadi `internal inline fun` (bukan sekadar polos tanpa
modifier) — `internal` cukup (dipanggil cuma dari dalam modul/app ini sendiri, LocalStorage.kt),
dan `internal inline fun` boleh akses `internal val` tanpa perlu anotasi `@PublishedApi` (beda
kasus dari "public inline fun akses private val" yang DILARANG di atas). writeAtomic/
quarantineCorruptFile ikut dijadikan `internal` juga biar konsisten (keduanya bukan inline,
jadi sebenarnya nggak kena aturan ini, tapi visibility-nya disamakan biar jelas: seluruh isi
kelas ini memang HANYA dipakai LocalStorage.kt dalam modul yang sama, bukan API publik app).
Satu kegagalan menulis [filename] ke penyimpanan perangkat (disk penuh, izin, galat I/O).
```

**`private val _failures = MutableSharedFlow<WriteFailure>(extraBufferCapacity = 16, onBuffer`**

```text
[BARU, 5 Des — audit fondasi data] Dulu save() menelan SEMUA galat tulis tanpa jejak: disk penuh atau galat I/O
membuat memori sudah berubah tetapi berkas tidak, dan pengguna baru tahu setelah data hilang saat aplikasi
dibuka lagi. Kini setiap kegagalan dilaporkan lewat [failures] (tanpa replay; yang tidak sedang mendengarkan
tidak menerima apa-apa) dan fungsi tulis mengembalikan true/false. Perilaku lain tidak berubah: tidak melempar.
```

**`internal fun writeAtomic(file: File, text: String) {`**

```text
[FIX, 29 Okt — audit TINGGI #1] writeAtomic() + quarantineCorruptFile() ditambahin buat
nutup risiko kehilangan data kalau proses app mati PERSIS di tengah nulis file (force-stop,
low-memory kill OS, dst). Detail lengkap ada di laporan audit project ini (temuan B1).
writeAtomic: tulis dulu ke "<nama>.tmp" di direktori yang SAMA, baru rename() nimpa file
aslinya. rename() dalam satu direktori/filesystem (SELALU kasus di sini — satu-satunya
direktori yang dipakai LocalStorage adalah context.filesDir) atomik di level OS: proses
yang mati di tengah jalan nyisain file ASLI tetap utuh (belum kesentuh) ATAU file BARU yang
utuh — gak pernah ada kondisi "setengah ketulis" yang bikin JSON kepotong/korup. Kalau
rename() gagal (jarang — biasanya cuma masalah permission/storage), fallback tulis langsung
biar gak diam-diam gagal tanpa jejak sama sekali.
```

**`internal fun quarantineCorruptFile(file: File) {`**

```text
File yang gagal di-parse (korup/terpotong) DIPINDAHIN dulu (bukan ditimpa/dihapus) sebelum
dianggap kosong oleh pemanggil load()/loadMap() — insert/save berikutnya sekarang nimpa
slot yang udah kosong secara SAH, BUKAN nimpa file korup yang masih mungkin bisa dipulihin
manual. Ini belum nyertain notifikasi ke user (itu perubahan UI terpisah) — minimal datanya
gak lenyap tanpa bekas sama sekali.
```

**`internal inline fun <reified T> saveChecked(filename: String, list: List<T>): Boolean = tr`**

```text
Menulis daftar ke [filename]; true bila berhasil, false (dan dilaporkan ke [failures]) bila gagal. Tidak melempar.
```

**`internal inline fun <reified T> saveValueChecked(filename: String, value: T): Boolean = tr`**

```text
Seperti [saveChecked] untuk satu nilai apa pun (mis. peta flashcard) yang disimpan utuh sebagai satu berkas.
```

**`internal inline fun <reified T> save(filename: String, list: List<T>) { saveChecked(filena`**

```text
Versi lama yang hasilnya tidak dipakai pemanggil; kegagalan tetap dilaporkan.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/LocalDataSource.kt

**`interface LocalDataSource {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 6] Yang dibutuhkan `AppRepository` dari penyimpanan lokal: seluruh operasi baca,
tulis, dan hapus data per entity. `AppRepository` bergantung pada antarmuka ini, bukan pada kelas [LocalStorage]
(penyimpanan berkas JSON), sehingga aturan di repository (cap `updatedAt`, tombstone sinkron, `applyRemote*`) dapat
diuji dengan penyimpanan palsu di memori dan penyimpanan berkas bisa diganti tanpa menyentuh repository.
Satu antarmuka, bukan satu per entity: `AppRepository` satu-satunya pemakai dan memang memakai semua anggotanya
(54 anggota, sudah dicocokkan satu per satu dengan `LocalStorage`). Peran per pemakai sudah ada di `data/RepositoryRoles.kt`. Perilaku tiap
anggota (urutan, gerbang `ready()`, penghapusan bertingkat) didokumentasikan di [LocalStorage].
```

**`val isReady: Flow<Boolean>`**

```text
`true` setelah data "inti" (Ruang Kerja, Bab, Materi, Tugas, Draf, Jadwal) selesai dimuat.
```

**`val writeFailures: Flow<WriteFailure>`**

```text
Kegagalan menulis ke penyimpanan perangkat (disk penuh dan sejenisnya); lihat JsonFileStore.failures.
```

**`suspend fun awaitFullyLoaded()`**

```text
Menunggu SEMUA data selesai dimuat, termasuk flashcard, chunk, saran draf, dan Diskusi.
```

**`fun allWorkspacesOnce(): List<Workspace>`**

```text
Snapshot seluruh data lintas Ruang Kerja (Ekspor dan Sinkronisasi)
```

**`fun workspacesFlow(): Flow<List<Workspace>>`**

```text
Workspace
```

**`fun allChaptersFlow(): Flow<List<Chapter>>`**

```text
Chapter
```

**`fun allMaterialsFlow(): Flow<List<Material>>`**

```text
Material
```

**`fun chunksForChapter(chId: String): List<MaterialChunk>`**

```text
Chunk
```

**`fun chatThreadsFlow(chId: String): Flow<List<ChatThread>>`**

```text
Diskusi
```

**`fun tasksFlow(): Flow<List<Task>>`**

```text
Task
```

**`fun scheduleEntriesFlow(): Flow<List<ScheduleEntry>>`**

```text
ScheduleEntry
```

**`fun draftsFlow(): Flow<List<Draft>>`**

```text
Draft
```

**`fun suggestionsFlow(): Flow<List<DraftSuggestion>>`**

```text
DraftSuggestion
```

**`fun flashcardsOnce(chId: String): List<FlashcardData>`**

```text
Flashcard
```

**`suspend fun wipeAllLocalData()`**

```text
Membersihkan SEMUA data lokal (hanya untuk pindah akun); tidak mencatat tombstone.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/LocalStorage.kt

**`class LocalStorage(context: Context) : LocalDataSource {`**

```text
[UBAH, 4 Des — audit SOLID DIP, langkah 6] Mengimplementasikan [LocalDataSource], satu-satunya yang dikenal
AppRepository. Isi tiap fungsi tidak berubah; hanya `override` ditambahkan. Nilai bawaan `persist = true` pada
updateChatMessage pindah ke antarmuka (Kotlin melarang nilai bawaan pada override).
```

**`private val fileStore = JsonFileStore(dir, json)`**

```text
[PECAH, 21 Nov — Kelompok A audit SOLID] Helper I/O file JSON mentah (writeAtomic/
quarantineCorruptFile/load/save/loadMap) SUDAH PINDAH ke kelas terpisah JsonFileStore
(file baru data/db/JsonFileStore.kt) — SRP: file ini sekarang fokus ke ATURAN BISNIS
per-entity (cascade delete workspace/chapter, migrasi field Draft lama, dst), bukan lagi
juga ngurusin detail baca/tulis file JSON mentah. Isi tiap fungsi DISALIN APA ADANYA (nol
ubahan logic/urutan try-catch/nama file) — panggilannya di bawah berubah dari `save(...)`
dkk (dulu method privat sendiri) jadi `fileStore.save(...)` dkk (dulu delegasi ke member
baru ini). Trio CRUD per entity (insert/update/delete tiap Workspace/Chapter/dkk) TIDAK
DISENTUH SAMA SEKALI — itu scope Kelompok C (CrudStore<T> generik), BUKAN ronde ini.
[SELESAI, 5 Des — audit SOLID OCP] Kelompok C kini dikerjakan: trio CRUD memakai CrudStore (CrudStore.kt).
[TIDAK DIUJI DI COMPILER] sama kayak seluruh ronde Kelompok A — lihat CHANGELOG.
[PENTING] Dideklarasikan DI SINI (sebelum ioScope/coreJob/heavyJob di bawah), BUKAN di
dekat pemakaian pertamanya — properti Kotlin diinisialisasi berurutan sesuai urutan teks
di body class. coreJob/heavyJob di bawah ini langsung `ioScope.async { ... }` (mulai
dijadwalkan ke thread pool IO SAAT properti itu diinisialisasi, bukan ditunda), dan
lambda-nya memanggil fileStore.load(...)/loadMap(...) — kalau fileStore dideklarasikan
SETELAH coreJob/heavyJob (sempat begitu di percobaan pertama ronde ini), ada risiko race
construction: coroutine coreJob bisa saja mulai jalan di thread IO sebelum constructor
LocalStorage beres nyampe ke baris fileStore, jadi fileStore kebaca belum terinisialisasi.
Taruh di awal (sebelum ioScope) ngejamin fileStore SELALU siap duluan sebelum ada coroutine
apa pun yang mungkin memakainya.
```

**`private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)`**

```text
Scope milik LocalStorage sendiri (bukan GlobalScope) — supaya nggak "menggantung"
tanpa pemilik yang jelas dan konsisten dengan siklus hidup singleton ini.
```

**`private val writeLock = Mutex()`**

```text
[BARU, 29 Nov — audit lapis data, risiko data terbesar] SATU kunci tulis untuk SEMUA fungsi yang mengubah data
(insert/update/delete/replace/save/wipe di bawah). Sebelumnya tiap fungsi itu membaca `_xxx.value`, menghitung
daftar baru, menulis file, lalu mengisi `_xxx.value` TANPA kunci apa pun, sementara dipanggil dari banyak
coroutine di Dispatchers.IO yang berjalan paralel (autosave editor, Diskusi streaming yang menyimpan pesan,
sinkronisasi, aksi pengguna). Dua panggilan yang tumpang tindih bisa sama-sama membaca daftar lama, lalu yang
terakhir menimpa yang pertama: perubahan HILANG diam-diam (lost update), dan keduanya menulis ke "<nama>.tmp"
yang sama sehingga isi file bisa tercampur. Pola ini sama dengan SyncMetaStore (yang sudah memakai Mutex).
Kunci TIDAK reentrant: fungsi yang memakai [mutate] tidak boleh memanggil fungsi [mutate] lain di dalamnya
(sudah dicek: nol pemanggilan bersarang di 28 fungsi). Pembacaan (flow/`...Once`) tidak memakai kunci.
```

**`private inline fun <reified T> commit(filename: String, list: List<T>, onSaved: (List<T>) `**

```text
[BARU, 5 Des — audit fondasi data] Langkah penghapusan bertingkat: tulis berkas dulu, baru ubah memori, dan
beri tahu pemanggil bila penulisan gagal supaya rangkaian bisa berhenti (`&&`). Memori hanya berubah untuk
langkah yang benar-benar sudah tertulis, jadi memori dan disk tidak pernah berselisih di tengah rangkaian.
```

**`private val _scheduleEntries = MutableStateFlow<List<ScheduleEntry>>(emptyList())`**

```text
[BARU, 16 Nov — redesain Beranda] "Jadwal Hari Ini" ditampilkan di Beranda begitu app
kebuka, jadi ScheduleEntry ikut coreJob (bukan heavyJob) — pola sama persis kayak
_tasks/_drafts di atas, BUKAN kayak _chatThreads/_chunks (yang nunggu layar lain dibuka
dulu baru kepake). Lihat Entities.kt buat alasan lengkap kenapa entity ini lokal-only.
```

**`private val _chunks = MutableStateFlow<List<MaterialChunk>>(emptyList())`**

```text
[BARU] Chunk materi + embedding buat RAG (Diskusi grounded) — pola sama persis kayak
state lain di file ini (MutableStateFlow + JSON lokal), "lokal jadi primary" (keputusan
hybrid: Supabase kalau nanti dikonfigurasi cuma sync/backup opsional, app tetep jalan
penuh tanpa itu).
```

**`private val _suggestions = MutableStateFlow<List<DraftSuggestion>>(emptyList())`**

```text
[BARU, Fase 2 ekosistem draft] Riwayat saran draft->workspace buat Notification Center.
Bukan data inti (app tetep jalan normal walau ini kosong/belum kemuat), jadi ikut
heavyJob kayak flashcard/chunks, bukan coreJob.
```

**`private val _chatThreads = MutableStateFlow<List<ChatThread>>(emptyList())`**

```text
[BARU, 13 Nov — Diskusi: histori multi-thread] Sama alasan dengan _chunks/_suggestions di
atas: bukan data "inti" buat Beranda, jadi ikut heavyJob bukan coreJob. Lokal-only,
SENGAJA tidak ikut SyncManager (lihat catatan lengkap di Entities.kt ChatThread/ChatMsg).
```

**`private inline fun <reified T : Any> store(filename: String, state: MutableStateFlow<List<`**

```text
[BARU, 5 Des — audit SOLID OCP] Operasi CRUD generik per daftar (lihat CrudStore.kt). Entitas baru = satu baris
`store(...)` di sini + `_xxx` di atas + pemuatan awal; tidak ada lagi pola baca-hitung-tulis yang disalin.
```

**`private val _isReady = MutableStateFlow(false)`**

```text
Dipakai UI (lewat AppRepository/AppViewModel) buat nampilin loading state
yang jujur, alih-alih "Belum ada Ruang Kerja" yang sekilas nongol duluan
padahal datanya masih dibaca dari disk.
```

**`override val writeFailures: Flow<WriteFailure> = fileStore.failures`**

```text
[BARU, 5 Des — audit fondasi data] Kegagalan menulis berkas dilaporkan ke atas (lihat JsonFileStore.failures).
```

**`private val coreJob = ioScope.async {`**

```text
[OPTIMASI STARTUP] Sebelumnya SATU initJob nunggu SEMUA 7 file, termasuk chunks.json
(chunk + embedding RAG buat "Diskusi") yang bisa membengkak jauh lebih besar dari file
lain seiring pemakaian — bikin Beranda nunggu lama padahal dia cuma butuh 5 data "inti"
di bawah. Sekarang dipecah jadi 2 job PARALEL: coreJob (workspace/chapter/material/task/
draft — nge-gate isReady, dipakai Beranda) dan heavyJob (flashcard/chunks — jalan sendiri
di belakang layar, gak nge-block isReady sama sekali). Begitu tab Flashcard/Diskusi
beneran dibuka, heavyJob biasanya udah lama kelar duluan (biasanya cuma telat sepersekian
detik dari coreJob, jauh sebelum user sempet navigasi ke situ).
```

**`val scheduleDef = async { fileStore.load<ScheduleEntry>("schedule_entries.json") }`**

```text
[BARU, 16 Nov] Jadwal Hari Ini — lihat catatan _scheduleEntries di atas kenapa ini
ikut coreJob, bukan heavyJob.
```

**`_scheduleEntries.value = try { scheduleDef.await() } catch (e: Exception) { emptyList() }`**

```text
[HOTFIX, 17 Nov] Dibungkus try/catch — `load()` sendiri sudah robust (balikin
emptyList() kalau file belum ada/korup, lihat definisinya di bawah), tapi ini jaga-jaga
EKSTRA: kalau SESUATU yang gak kebaca dari sini tetap bikin scheduleDef.await() nge-throw,
JANGAN sampai itu gagalin `_isReady.value = true` di baris paling bawah fungsi ini —
kalau itu kelewat, Beranda nyangkut nunggu isReady SELAMANYA (persis gejala "nyangkut
di splash" yang dilaporkan William), padahal cuma 1 dari 6 data inti yang kena masalah.
```

**`_drafts.value = draftDef.await().map { d ->`**

```text
[FIX, 16 Okt — masukan William: migrasi otomatis, bukan dibiarin ilang] Draft.
dismissedMatchWorkspaceId (field tunggal lama) DIGABUNGIN ke dismissedMatchWorkspaceIds
(Set baru) di SINI, satu-satunya titik drafts.json dibaca dari disk — bukan cuma
dibiarin ada buat jaga-jaga. Field lama sekalian dikosongin (null) abis nilainya
kepindah, jadi gak nyisain data dobel di memori. Ini jalan tiap app dibuka, jadi
draft yang gak pernah disentuh lagi pun tetap ke-migrasi tiap kali ke-load — bukan
migrasi SEKALI doang terus berharap keburu kesave. Hasil migrasi baru beneran nempel
ke drafts.json pas draft itu sendiri disave lagi (autosave/dihapus/dipindah) — draft
yang didiemin aja di disk tetep nyimpen field lama di sana, tapi itu gak masalah:
in-memory (yang beneran dipakai DraftMatcher/UI) selalu benar sejak app baru kebuka,
field lama di disk cuma sisa gak kepake yang gak pernah lagi dibaca dari sini.
```

**`val threadDef = async { fileStore.load<ChatThread>("chat_threads.json") }`**

```text
[BARU, 13 Nov] Diskusi: histori multi-thread.
```

**`private suspend fun ready() = coreJob.await()`**

```text
Gerbang wajib di awal fungsi baca-ubah-tulis yang CUMA nyentuh data "inti" (workspace/
chapter/material/task/draft). Kalau load awal udah kelar (kasus normal — biasanya
berdurasi milidetik), `await()` langsung lolos tanpa delay berarti.
```

**`private suspend fun readyHeavy() { coreJob.await(); heavyJob.await() }`**

```text
Gerbang buat fungsi yang nyentuh _flashcardMap ATAU _chunks — WAJIB nunggu heavyJob juga,
bukan cuma coreJob, atau race condition yang sama kayak sebelum ada `ready()` bisa kejadian
lagi (baca-ubah-tulis nyempil sebelum load awal-nya sendiri kelar, hasil tulisnya ketiban
balik pas heavyJob akhirnya assign _xxx.value). Dipanggil juga oleh
AppRepository.awaitFullyReady() (dipakai SyncManager sebelum push — sync butuh SEMUA data
kebaca, bukan cuma yang "inti").
```

**`override fun allWorkspacesOnce(): List<Workspace> = _workspaces.value`**

```text
Ekspor — snapshot SEMUA data lintas workspace, dipakai fitur Ekspor Data di Pengaturan
```

**`override fun allFlashcardSetsOnce(): Map<String, List<FlashcardData>> = _flashcardMap.valu`**

```text
[BARU] Dipakai SyncManager buat push — perlu tau SEMUA chapter yang punya flashcard
(termasuk yang disimpan SEBELUM fitur sync ini ada), bukan cuma satu chapterId spesifik
kayak flashcardsOnce(chId).
```

**`override fun workspacesFlow(): Flow<List<Workspace>> = _workspaces.map { it.sortedWith(com`**

```text
Workspace
```

**`readyHeavy()`**

```text
nyentuh _chunks & _flashcardMap juga, bukan cuma data "inti"
```

**`val flashcards = _flashcardMap.value - chIds`**

```text
[FIX] Sama kayak deleteChapter — sebelumnya _flashcardMap TIDAK ikut dibersihin buat
SEMUA chapter yang ke-cascade-hapus bareng workspace ini, jadi flashcard-flashcard itu
jadi yatim (lihat catatan lengkap di deleteChapter di atas).
```

**`val tasksFixed = _tasks.value.map { if (it.workspaceId == id) it.copy(workspaceId = null) `**

```text
[FIX] Task yang nempel ke workspace ini SEBELUMNYA dibiarkan nunjuk ke workspaceId yang
udah gak ada (dangling) — task-nya sendiri TETAP valid tanpa workspace (beda kasus sama
chapter/material/flashcard yang emang percuma tanpa induknya), jadi link-nya di-null-in
aja, BUKAN task-nya ikut kehapus. Ini nyamain perilaku lokal sama ON DELETE SET NULL
yang udah didefinisikan di tasks.workspace_id, supabase/schema.sql.
```

**`val threadIdsGone = _chatThreads.value.filter { it.chapterId in chIds }.map { it.id }.toSe`**

```text
[BARU, 13 Nov] Sama alasan dengan flashcards/chunks di atas — thread+pesan Diskusi
SEMUA bab yang ikut ke-cascade-hapus bareng workspace ini harus ikut dibersihin juga,
atau jadi yatim nunjuk ke chapterId yang udah gak ada di mana pun.
```

**`commit("chunks.json", chunks) { _chunks.value = it } &&`**

```text
[UBAH, 5 Des — audit fondasi data] Urutan tulis: data anak dulu, induk TERAKHIR (chapters.json lalu
workspaces.json), dan berhenti di kegagalan pertama. Sebelumnya workspaces.json ditulis di urutan ketiga
dan tiap kegagalan diabaikan, sehingga kegagalan di tengah bisa meninggalkan chunk, flashcard, atau
percakapan yatim (flashcard yatim pernah membuat sinkron menabrak foreign key). Kini kegagalan di tengah
meninggalkan Ruang Kerja beserta sisa isinya; menghapus ulang menyelesaikannya.
```

**`override fun allChaptersFlow(): Flow<List<Chapter>> = _chapters`**

```text
Chapter
[BARU, 18 Nov — fitur "Favorit"] Versi GLOBAL dari chaptersFlow(wsId) di bawah, pola
persis allMaterialsFlow() di atas.
```

**`readyHeavy()`**

```text
nyentuh _chunks & _flashcardMap juga, bukan cuma data "inti"
```

**`val flashcards = _flashcardMap.value - id`**

```text
[FIX] Sebelumnya _flashcardMap TIDAK ikut dibersihin di sini — flashcard punya chapter
yang dihapus jadi "yatim", nunjuk ke chapter_id yang udah nggak eksis di mana pun.
Ketauan pas SyncManager.pushFlashcardSets() nabrak foreign key gara-gara ini.
```

**`val threadIdsGone = _chatThreads.value.filter { it.chapterId == id }.map { it.id }.toSet()`**

```text
[BARU, 13 Nov] Thread+pesan Diskusi bab ini ikut dihapus — sama alasan persis kayak
_flashcardMap/_chunks di atas (lihat catatan panjang deleteWorkspace soal ini juga).
```

**`commit("chunks.json", chunks) { _chunks.value = it } &&`**

```text
[UBAH, 5 Des — audit fondasi data] Anak dulu, induk (chapters.json) terakhir, berhenti di kegagalan pertama;
alasannya sama dengan deleteWorkspace.
```

**`override fun allMaterialsFlow(): Flow<List<Material>> = _materials`**

```text
Material
[BARU, 18 Nov — "Materi Terbaru" di Beranda] Versi GLOBAL (lintas semua Bab/Workspace) dari
materialsFlow(chId) di bawah — cuma expose _materials apa adanya, urutan/filter diserahkan
ke pemanggil (AppViewModel). Nol logic loading baru, _materials udah ke-load dari coreJob.
```

**`override suspend fun insertMaterial(m: Material) = mutate {`**

```text
[FIX, 10 Des — audit keamanan D-03] Dulu append() tanpa memeriksa id, sehingga memulihkan cadangan di HP yang
sudah memuat materi yang sama membuat materi dobel berid sama (dan batch sinkron berisi id kembar). Kini pola
yang sama dengan insertWorkspace/insertChapter: id yang sudah ada diganti, bukan ditambah.
```

**`readyHeavy()`**

```text
nyentuh _chunks juga
```

**`override fun chunksForChapter(chId: String): List<MaterialChunk> = _chunks.value.filter { `**

```text
Chunk — pola beda dikit dari entity lain: "replace" (bukan insert/update terpisah)
karena tiap kali materi di-embed ulang, SEMUA chunk lama punya materi itu diganti utuh
(bukan di-merge satu-satu) — lebih sederhana & gak ada chunk basi ketinggalan kalau
materinya diedit sampe potongan-potongannya berubah semua.
```

**`override fun chatThreadsFlow(chId: String): Flow<List<ChatThread>> =`**

```text
Diskusi — thread + pesan percakapan. Lokal-only (lihat catatan Entities.kt), readyHeavy()
karena dimuat di heavyJob — pola sama persis seperti Chunk di atas (Flow + Once + insert).
```

**`override suspend fun touchChatThread(id: String, updatedAt: Long) = mutate {`**

```text
Dipanggil tiap kali ada pesan baru masuk thread ini — supaya daftar riwayat (diurutkan
updatedAt desc di atas) nunjukin percakapan yang baru DIPAKAI, bukan cuma yang baru DIBUAT.
```

**`override suspend fun updateChatMessage(m: ChatMsg, persist: Boolean) = mutate {`**

```text
[BARU, 14-15 Nov — streaming native Diskusi] insertChatMessage() di atas PURE APPEND (tidak
pernah cek id sebelumnya) — sengaja TIDAK dipakai ulang buat update progres pesan yang
sedang STREAMING, karena motret ulang `m` yang sama (id sama, text makin panjang) lewat
insertChatMessage() bakal bikin BEBERAPA entri dengan id yang SAMA di chat_messages.json
(LazyColumn items(key=it.id) di TabDiskusi bakal crash "key sudah dipakai", dan histori
yang dikirim ke AI jadi dobel). Pola method ini PERSIS sama seperti updateMaterial() di
atas: replace-by-id kalau sudah ada, insert kalau somehow belum (harusnya tidak pernah
kejadian lewat jalur normal, tapi aman dibiarkan sbg fallback daripada diam-diam hilang).
[BARU, 30 Nov — audit efisiensi] [persist] = false: perbarui HANYA state di memori (layar tetap terbarui),
TANPA menulis ulang seluruh chat_messages.json. Dipakai streaming Diskusi untuk potongan token di antara dua
checkpoint; DiskusiController memanggil lagi dengan persist = true (default) tiap ≥ ~700 ms dan pasti di status
akhir. Tulisan berikutnya dari fungsi lain mana pun membawa isi memori terbaru, jadi tidak ada yang tertinggal.
```

**`override fun tasksFlow(): Flow<List<Task>> = _tasks`**

```text
Task
```

**`override suspend fun insertTask(t: Task) = mutate {`**

```text
[FIX, 10 Des — audit keamanan D-03] Sama seperti insertMaterial: id yang sudah ada diganti, bukan digandakan.
```

**`override fun scheduleEntriesFlow(): Flow<List<ScheduleEntry>> = _scheduleEntries`**

```text
[BARU, 16 Nov] ScheduleEntry — "Jadwal Hari Ini", pola CRUD sama persis kayak Task di atas.
```

**`override fun draftsFlow(): Flow<List<Draft>> = _drafts.map { it.sortedByDescending { d -> `**

```text
Draft — catatan cepat, gak terikat Workspace
```

**`override fun suggestionsFlow(): Flow<List<DraftSuggestion>> = _suggestions.map { it.sorted`**

```text
[BARU, Fase 2 ekosistem draft] Notification Center — pola sama persis kayak Draft di
atas, cuma readyHeavy() (bukan ready()) karena ini dimuat di heavyJob.
```

**`override fun flashcardsOnce(chId: String): List<FlashcardData> = _flashcardMap.value[chId]`**

```text
Flashcard
```

**`override suspend fun wipeAllLocalData() = mutate {`**

```text
[BARU] Bersihin SEMUA data lokal sekaligus — SATU-SATUNYA pemanggil yang dimaksud adalah
AppRepository.wipeAllLocalDataForAccountSwitch(), dipakai pas user ganti akun Google di HP
yang sama (lihat catatan panjang soal ini di SyncModels.kt & SyncManager.kt). SENGAJA
TIDAK lewat deleteWorkspace/deleteChapter/dkk satu-satu — itu masing-masing nyatet
tombstone yang di sini justru gak relevan (kita LAGI meninggalkan sesi akun lama
sepenuhnya, bukan mau bilang ke akun lama "ini dihapus").
```

**`scheduleEntriesStore.clear()`**

```text
[BARU, 16 Nov] Jadwal ikut dibersihkan juga pas ganti akun — sama alasannya kayak
data "inti" lain di atas (tasks/drafts/dkk), biar gak kebawa ke akun baru di HP yang sama.
```

**`chatThreadsStore.clear()`**

```text
[BARU, 13 Nov] Thread+pesan Diskusi juga HARUS ikut bersih pas ganti akun — kalau
kelewat, user yang baru login bisa lihat riwayat chat akun SEBELUMNYA di HP yang sama
(persis kelas bug yang jadi alasan fungsi wipeAllLocalData() ini ada sama sekali).
```

**`suggestionsStore.clear()`**

```text
[FIX, 10 Des — audit keamanan D-01] Saran draf menyimpan judul dan cuplikan isi draf akun lama; dulu satu-satunya
store yang terlewat, sehingga tampil di Notification Center akun yang baru masuk di HP yang sama.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/MindMap.kt

**`data class MindMapNode(`**

```text
Satu node mind map. Pohon BEBAS kedalaman (spek Mind Map: "tidak ada jumlah tingkat maksimum yang
wajib" — kedalaman mengikuti materi): setiap node boleh punya anak, sedalam apa pun yang memang perlu.
- [category]: kategori jenis informasi, TEKS BEBAS dari kosakata (util/MindMapCategories) — bukan enum
tetap, tidak wajib dipakai semua. Kosong = belum dikategorikan.
- [ordered]: true → anak-anaknya adalah langkah/tahapan BERURUTAN (proses/prosedur), ditampilkan bernomor.
- [relation]: label hubungan node ini ke induknya, HANYA bila bukan sekadar "bagian dari"
(mis. "menyebabkan", "digunakan untuk"). Kosong = hubungan biasa.
- [note]: rincian pendukung (1–2 kalimat), dibuka lewat detail node. Label node sendiri harus tetap
singkat — bukan kalimat penjelasan.
```

**`data class MindMapLink(val from: String, val to: String, val relation: String = "")`**

```text
Cross-link antara dua node (id) dari cabang berbeda, dengan label hubungannya.
```

**`data class MindMapData(val root: MindMapNode, val links: List<MindMapLink> = emptyList())`**

```text
[links] = cross-link; hubungan induk→anak sudah diwakili struktur pohon dan tidak dicatat di sini.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/db/RootNotes.kt

**`fun rootChapterId(workspaceId: String): String =`**

```text
[BARU, v2.2.157] Catatan yang ditaruh langsung di Workspace disimpan di satu Bab tersembunyi per Workspace (tanpa
mengubah skema data atau tabel server). ID-nya tetap, supaya dua perangkat tidak membuat dua penampung.
```

**`val Chapter.isRootNotes: Boolean`**

```text
Termasuk Bab "Umum" tanpa deskripsi yang dibuat otomatis oleh v2.2.149 sampai v2.2.156.
```

**`val Chapter.displayName: String`**

```text
Nama yang ditampilkan ke pengguna.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/profile/AvatarLoader.kt

**`interface AvatarSource {`**

```text
Sumber gambar foto profil. Controller hanya mengenal antarmuka ini (tes memakai pengganti tanpa jaringan).
```

**`suspend fun load(url: String): Bitmap?`**

```text
Bitmap foto dari [url], atau null bila tidak aman, gagal diunduh, atau bukan gambar. Tidak melempar exception.
```

**`internal const val AVATAR_TARGET_PX = 256`**

```text
Sisi terpanjang foto setelah dikecilkan; foto tampil paling besar 72 dp, jadi 256 px sudah cukup tajam.
```

**`internal const val AVATAR_MAX_BYTES = 2 * 1024 * 1024`**

```text
Batas ukuran unduhan foto.
```

**`internal fun sampleSizeFor(width: Int, height: Int, target: Int = AVATAR_TARGET_PX): Int {`**

```text
Faktor pengecilan (pangkat dua) untuk `BitmapFactory.Options.inSampleSize` agar sisi terpanjang gambar tidak jauh di
atas [target]. Fungsi murni supaya bisa diuji.
```

**`internal class AvatarLoader(private val client: OkHttpClient, private val dir: File) : Ava`**

```text
[BARU, 6 Des — v2.2.111] Mengunduh foto profil (URL dari Google, disimpan server di `profiles.avatar_url`). Tanpa
pustaka gambar tambahan: OkHttp + BitmapFactory sudah cukup untuk satu foto kecil.
Aturan keamanan dan hemat data:
- hanya https ([isSafeAvatarUrl]); klien [HttpClients.image] juga tidak mengikuti pengalihan https → http;
- unduhan dibatasi [AVATAR_MAX_BYTES], dibaca bertahap sehingga tidak pernah memuat berkas besar ke memori;
- hasil disimpan di cache memori (8 foto) dan di cache disk (`cacheDir/avatars`, nama berkas = hash URL), jadi foto
tidak diunduh ulang tiap aplikasi dibuka. Folder cacheDir boleh dibersihkan sistem kapan saja.
```

**`private fun readLimited(stream: java.io.InputStream): ByteArray? {`**

```text
Membaca stream paling banyak [AVATAR_MAX_BYTES]; null bila isinya lebih besar dari itu.
```

**`}`**

```text
Cache disk hanya penghemat; gagal menulis tidak boleh menggagalkan tampilan foto.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/profile/ProfileCache.kt

**`interface ProfileCache {`**

```text
[BARU, 6 Des — v2.2.111] Salinan profil di perangkat supaya nama dan foto langsung tampil saat aplikasi dibuka, tanpa
menunggu jaringan. Salinan ditandai dengan id pemiliknya: profil akun lain tidak pernah dikembalikan.
```

**`fun load(userId: String): UserProfile?`**

```text
Profil tersimpan milik [userId], atau null bila tidak ada atau milik akun lain.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/profile/ProfileModels.kt

**`/** Profil pengguna yang sedang masuk. Keduanya boleh kosong. */`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Model dan aturan murni untuk profil pengguna (nama tampilan dan foto).
Sumber kebenaran adalah tabel `profiles` di Supabase (display_name ≤ 80 karakter, avatar_url https ≤ 2048 karakter).
Berkas ini tidak menyentuh Android maupun jaringan, jadi seluruh aturannya diuji di JVM (ProfileModelsTest).
```

**`data class UserProfile(val displayName: String?, val avatarUrl: String?)`**

```text
Profil pengguna yang sedang masuk. Keduanya boleh kosong.
```

**`const val DISPLAY_NAME_MAX = 80`**

```text
Batas panjang nama; sama dengan CHECK constraint `profiles.display_name` di server.
```

**`const val AVATAR_URL_MAX = 2048`**

```text
Batas panjang URL foto; sama dengan CHECK constraint `profiles.avatar_url` di server.
```

**`fun normalizeDisplayName(raw: String): String? {`**

```text
Merapikan nama yang diketik: spasi berulang, tab, dan baris baru menjadi satu spasi, karakter kontrol dibuang, ujung
dipangkas. Mengembalikan null bila hasilnya kosong atau lebih dari [DISPLAY_NAME_MAX] karakter (server akan menolaknya).
```

**`fun firstName(displayName: String?): String? =`**

```text
Kata pertama dari nama untuk sapaan ("William Hartono" → "William"); null bila nama kosong.
```

**`fun initialOf(displayName: String?, email: String?): String? {`**

```text
Huruf untuk avatar pengganti saat foto belum ada: huruf atau angka pertama dari nama, kalau tidak ada dari email.
Null bila keduanya tidak punya karakter yang cocok (tampilan memakai ikon).
```

**`fun isSafeAvatarUrl(url: String?): Boolean =`**

```text
Foto profil hanya diambil dari https dengan panjang wajar (lihat [AVATAR_URL_MAX]); tidak pernah http atau skema lain.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/profile/ProfileStore.kt

**`interface ProfileStore {`**

```text
[BARU, 6 Des — v2.2.111] Pintu ke profil di server. Antarmuka ini yang dilihat controller, sehingga tes memakai
pengganti tanpa jaringan (pola sama seperti `CloudSync`).
```

**`suspend fun fetch(userId: String): UserProfile?`**

```text
Profil milik [userId], atau null bila barisnya tidak ada. Melempar exception bila jaringan/server gagal.
```

**`suspend fun updateDisplayName(userId: String, name: String)`**

```text
Menyimpan nama tampilan. Pemanggil sudah merapikan nama lewat [normalizeDisplayName].
```

**`@Serializable`**

```text
Baris `profiles` apa adanya. Semua kolom dimodelkan (termasuk `created_at` dan `updated_at`) supaya decode tidak
bergantung pada pengaturan "abaikan kolom tak dikenal". Kolom nama dan foto boleh null di database, jadi boleh
punya nilai bawaan (aturan K-24 hanya melarang bawaan untuk kolom NOT NULL).
```

**`internal class SupabaseProfileStore(private val remote: () -> SupabaseClient) : ProfileSto`**

```text
Implementasi Supabase. RLS membatasi baca ke baris sendiri (`profiles_select_own`) dan ubah ke baris sendiri
(`profiles_update_own`); hak UPDATE kolom hanya `display_name` dan `avatar_url`. Filter `id` tetap dipasang sebagai
lapisan tambahan, seperti pada tombstone di `SyncManager`. Klien diminta lewat fungsi supaya baru dibuat saat dipakai
(lihat perbaikan startup v2.2.94).
```

## app/src/main/kotlin/com/ruangkerja/companion/data/sync/CloudSync.kt

**`/** Hasil satu siklus sinkron. (Dulu bersarang di 'SyncManager'.) */`**

```text
[BARU, 2 Des — audit SOLID, DIP langkah 3] Kontrak sinkronisasi cloud.
- `CloudSync`      : apa yang dibutuhkan pemakai sinkron (AccountSyncController): sinkron dan pindah akun.
- `SyncLocalStore` : apa yang dibutuhkan SyncManager dari data lokal (dibaca untuk push, ditulis saat pull).
`SyncManager` mengimplementasikan `CloudSync` dan bergantung pada `SyncLocalStore` + `SyncMetaStore`;
`AppRepository` mengimplementasikan `SyncLocalStore`. Perilaku tidak berubah. Yang BELUM diabstraksi:
sisi jarak jauh (`SupabaseAuthManager` dan klien Postgrest dipakai langsung oleh SyncManager).
```

**`sealed class SyncResult {`**

```text
Hasil satu siklus sinkron. (Dulu bersarang di `SyncManager`.)
```

**`data class Success(val syncedAt: Long, val imageProblem: String? = null) : SyncResult()`**

```text
`imageProblem` terisi bila teks sudah tersinkron tetapi ada foto yang belum.
```

**`data class AccountMismatch(val previousEmail: String?) : SyncResult()`**

```text
Akun yang sedang login BEDA dari akun yang terakhir disinkron di HP ini — push/pull TIDAK dijalankan.
`previousEmail` hanya untuk ditampilkan ke pengguna.
```

**`suspend fun deleteAccount(): Result<Unit>`**

```text
[BARU, 7 Des — v2.2.116, hapus akun] Menghapus AKUN di server beserta seluruh datanya (fungsi server
`delete_my_account`), lalu mereset catatan sinkron di perangkat dan keluar. Data lokal di HP TIDAK disentuh.
Gagal di server = tidak ada yang berubah (akun tetap masuk, catatan sinkron tetap).
```

**`fun allWorkspacesOnce(): List<Workspace>`**

```text
Dibaca untuk push.
```

**`suspend fun applyRemoteUpsertWorkspace(w: Workspace)`**

```text
Ditulis saat pull (tanpa stempel updatedAt baru dan tanpa tombstone).
```

**`suspend fun writeLocalBackup(filesDir: File, previousAccountEmail: String?): File`**

```text
Pindah akun.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/sync/NoteImageSync.kt

**`/** Tempat foto di server, per akun. */`**

```text
[BARU, v2.2.165] Sinkron berkas foto catatan. Dibandingkan penuh tiap kali (bukan lewat watermark), jadi foto yang
gagal terkirim atau terunduh dicoba lagi pada sinkron berikutnya.
```

**`interface NoteImageRemote {`**

```text
Tempat foto di server, per akun.
```

**`suspend fun sync(userId: String, token: String, texts: Iterable<String>): Int {`**

```text
Mengunggah foto yang belum ada di server dan mengunduh yang belum ada di perangkat. Mengembalikan jumlah yang gagal.
```

**`val part = File(dir, ".$name.part")`**

```text
Ditulis ke berkas sementara dulu, supaya unduhan yang terputus tidak dianggap foto utuh.
```

**`suspend fun deleteAll(userId: String, token: String) {`**

```text
Menghapus semua foto milik akun di server (dipakai sebelum akun dihapus). Berkas di perangkat tidak disentuh.
```

## app/src/main/kotlin/com/ruangkerja/companion/data/sync/SyncManager.kt

**`class SyncManager(`**

```text
Orkestrasi sinkronisasi cloud: push perubahan lokal -> Supabase, lalu pull perubahan dari
Supabase -> lokal. Dipanggil dari AppViewModel.syncNow(), BUKAN langsung dari UI — pola sama
persis kayak SupabaseAuthManager (isolasi detail SDK di satu tempat).
⚠️ CATATAN JUJUR: kode di file ini dirancang & ditelusuri hati-hati (termasuk verifikasi
sintaks Postgrest-kt v3.x lewat dokumentasi resmi), TAPI belum pernah dites lawan project
Supabase beneran — nggak ada akses jaringan/Android SDK buat itu di lingkungan pembuatan kode
ini. Kemungkinan titik gesekan paling besar kalau ada error compile: import
`io.github.jan.supabase.postgrest.*` yang exact path-nya bisa beda dikit tergantung versi
supabase-kt yang ke-pin di build.gradle (nggak ketauan dari zip project, gak ada file gradle-
nya). Kalau AndroidIDE nunjukin "unresolved reference" di salah satu baris impor, itu tandanya
cuma perlu disesuaikan sama saran auto-complete-nya, BUKAN berarti logikanya salah.
URUTAN push MENGIKUTI dependensi foreign key di supabase/schema.sql: workspace duluan, baru
chapter (butuh workspace-nya udah ada di server), baru material & flashcard_set (butuh
chapter-nya udah ada). Task & draft nggak gantung ke keduanya, aman ditaruh kapan aja. Urutan
pull ikut pola yang sama biar konsisten, walau LocalStorage sendiri nggak menegakkan foreign
key (jadi urutan pull sebenarnya nggak wajib, cuma buat rapi).
```

**`private val auth: AuthSession,`**

```text
[UBAH, 4 Des — audit SOLID DIP, langkah 5] Sesi login disuntik lewat antarmuka, bukan membaca object SupabaseAuthManager.
```

**`private val remote: () -> SupabaseClient,`**

```text
Klien Supabase (Postgrest) diminta lewat fungsi supaya baru dibuat saat sinkron pertama dijalankan, bukan saat
SyncManager dibuat (pembuatannya berat; lihat perbaikan startup v2.2.94). Perakit mengirim `{ SupabaseAuthManager.client }`.
```

**`private val images: NoteImageSync? = null`**

```text
[BARU, v2.2.165] Sinkron berkas foto catatan; null = tanpa foto.
```

**`private val steps = syncSteps(repo, syncMeta)`**

```text
[BARU, 5 Des — audit SOLID OCP] Entitas yang disinkronkan, satu langkah per entitas (lihat SyncSteps.kt).
```

**`repo.awaitFullyReady()`**

```text
[FIX startup-optimasi] repo.isReady() sekarang cuma nunggu data "inti" (biar
Beranda cepet muncul, lihat LocalStorage.kt) — sync butuh LEBIH dari itu (perlu
allFlashcardSetsOnce() dkk juga udah kebaca), makanya awaitFullyReady() di sini,
bukan isReady() biasa.
```

**`if (meta.syncedAccountId != null && meta.syncedAccountId != userId) {`**

```text
[BARU] Perbandingan MURNI LOKAL, TANPA jaringan — kalau akun yang login sekarang
beda dari yang terakhir disinkron di HP ini, BERHENTI DI SINI, jangan push/pull
apa pun. Lihat SyncModels.kt (SyncMeta.syncedAccountId) & switchAccountAndPullFresh
di bawah buat alur resolusinya.
```

**`repo.unlinkDanglingTaskWorkspaceRefs()`**

```text
[FIX] Jalan tiap sync, sebelum push mulai — murah (cuma filter in-memory kalau
gak ada yang perlu dibenerin) dan aman diulang. Nangkep task lama yang
workspaceId-nya udah dangling dari SEBELUM deleteWorkspace() punya fix unlink-nya
(lihat AppRepository.unlinkDanglingTaskWorkspaceRefs) — kalau dibiarkan, push
task ini bakal nabrak foreign key tasks_workspace_id_fkey persis kayak kasus
flashcard yatim kemarin.
```

**`val syncStartedAt = System.currentTimeMillis()`**

```text
Dicatat SEBELUM push/pull mulai (bukan sesudah) — standar buat watermark
sinkronisasi inkremental: kalau ada perubahan lokal LAIN yang somehow nyempil PAS
sync ini lagi jalan, dia bakal punya updatedAt >= syncStartedAt, jadi tetep kena
included di sync BERIKUTNYA (watermark berikutnya = syncStartedAt ini), bukan
ketinggalan.
```

**`for (step in steps) step.push(client, userId, watermark, meta)`**

```text
Urutan daftar `steps` = urutan lama (Ruang Kerja, Bab, Materi, flashcard, Tugas, Draf); lihat SyncSteps.kt.
```

**`syncMeta.update {`**

```text
Watermark & tombstone CUMA di-advance/dikosongkan kalau SEMUA langkah di atas
sukses (nggak ada exception) — kalau ada yang gagal di tengah jalan, syncNow()
berikutnya otomatis mengulang dari watermark LAMA yang sama, aman di-retry karena
upsert & tombstone-push sama-sama idempotent (push ulang data yang identik = no-op
efektif, ditolak trigger LWW server kalau timestamp-nya sama).
```

**`SyncResult.Success(syncStartedAt, syncImages(userId, user.accessToken))`**

```text
Foto menyusul sesudah teks tersimpan, jadi kegagalan foto tidak membatalkan sinkron catatan.
```

**`override suspend fun switchAccountAndPullFresh(filesDir: java.io.File): SyncResult = withC`**

```text
[BARU] Resolusi buat kasus AccountMismatch — dipanggil user secara EKSPLISIT lewat tombol
"Pindah ke Akun Ini" di Settings (SETELAH konfirmasi dialog, TIDAK pernah otomatis).
Urutan SENGAJA begini (jangan diubah urutannya):
1. Backup dulu SEMUA data lokal ke file JSON internal (writeLocalBackup) — kalau langkah
ini gagal (exception), berhenti DI SINI, jangan lanjut ke langkah manapun berikutnya.
Data lokal lama masih 100% utuh kalau sampai sini gagal.
2. BARU bersihin semua data lokal (wipeAllLocalDataForAccountSwitch) + reset TOTAL
bookkeeping sync ke SyncMeta() kosong (termasuk syncedAccountId balik ke null).
3. Jalanin syncNow() BIASA — sekarang aman: syncedAccountId null berarti checkAccount di
atas otomatis lolos (dianggap "belum pernah sync, akun manapun boleh"), watermark 0
+ lokal kosong berarti PUSH nggak ngirim apa-apa (nggak ada yang "dirty") dan PULL
narik SELURUH histori akun baru dari awal.
RISIKO YANG SADAR DIAMBIL: kalau jaringan putus PAS ANTARA langkah 2 dan 3 selesai, lokal
bakal keliatan kosong sementara sampai user coba lagi (tinggal tap "Sinkron" ulang — aman
di-retry, lihat poin 3). Backup dari langkah 1 tetap ada di penyimpanan internal aplikasi
sebagai jaring pengaman kalau ternyata ada yang kelihatan janggal.
```

**`repo.awaitFullyReady()`**

```text
sama alasannya kayak di syncNow() - lihat catatan di sana
```

**`repo.writeLocalBackup(filesDir, previousEmail)`**

```text
gagal di sini -> exception -> lompat ke catch, TIDAK wipe apa pun
```

**`syncMeta.update { SyncMeta() }`**

```text
reset total: watermark 0, tombstone kosong, syncedAccountId null
```

**`override suspend fun deleteAccount(): Result<Unit> = withContext(Dispatchers.IO) {`**

```text
[BARU, 7 Des — v2.2.116, hapus akun] Urutan SENGAJA begini:
1. Panggil fungsi server `delete_my_account` (SECURITY DEFINER; hanya menghapus akun milik pemanggil, lihat
migrasi `delete_my_account_rpc`). Semua data pengguna ikut terhapus oleh ON DELETE CASCADE. Gagal (offline,
token kedaluwarsa, server menolak) -> berhenti DI SINI: akun masih ada, sesi dan catatan sinkron utuh.
2. BARU reset catatan sinkron lokal (`SyncMeta()` kosong). Tanpa ini, masuk lagi dengan akun Google yang sama
membuat akun BARU (id berbeda) dan terbaca "akun berbeda" oleh `checkAccount`, padahal akun lama sudah tidak ada.
3. Keluar. `signOut` sudah best-effort: sesi lokal dibersihkan walau permintaan logout ke server ditolak
(pengguna sudah terhapus, jadi penolakan itu wajar).
Data lokal (materi, tugas, dst.) TIDAK dihapus; itu milik perangkat. Event Google Calendar yang sudah dibuat juga
tidak dihapus (milik akun Google pengguna, bukan data RKR).
```

**`try {`**

```text
[v2.2.165] Foto dihapus lebih dulu: sesudah akun hilang, tidak ada lagi yang berhak menghapusnya dari aplikasi.
```

**`try { syncMeta.update { SyncMeta() } } catch (e: CancellationException) { throw e } catch `**

```text
Akun sudah terhapus di server; kegagalan langkah lokal tidak boleh dilaporkan sebagai gagal hapus.
```

**`// UPDATE (bukan upsert) manual per tombstone — baris yang mau di-soft-delete ini kemungki`**

```text
═══════════════════════════════ TOMBSTONE ═══════════════════════════════
Push dan pull tiap entitas ada di SyncSteps.kt (satu SyncStep per entitas).
```

**`private suspend fun pushTombstones(userId: String, tombstones: List<Tombstone>) {`**

```text
UPDATE (bukan upsert) manual per tombstone — baris yang mau di-soft-delete ini kemungkinan
BESAR udah ada di server (kecuali dibuat lalu langsung dihapus SEBELUM sempat sync sama
sekali, dalam hal ini UPDATE yang gak nemu baris manapun cuma no-op standar REST/SQL,
BUKAN error). updated_at DIIKUT-sertakan sama nilai deletedAt-nya (bukan cuma deleted_at
doang) — trigger LWW server banding-in updated_at, jadi soft-delete ini WAJIB kebawa
updated_at yang fresh juga, atau bisa ke-tolak triggernya kalau baris itu kebetulan udah
pernah di-update sebelumnya dengan updated_at yang lebih baru dari deletedAt ini.
[FIX, 29 Okt — audit SEDANG #2] Nambahin filter eq("user_id", userId) di sini SEBAGAI
LAPISAN TAMBAHAN (defense-in-depth), BUKAN karena RLS dianggap salah — proteksi utama
lintas-akun TETAP RLS sisi server (lihat catatan PULL di SyncSteps.kt, dan CATATAN JUJUR di
header file ini soal belum pernah dites lawan project Supabase beneran). Ini jaga-jaga
murni: kalau suatu saat RLS policy-nya ada yang kurang pas, baris yang kena UPDATE dari
sini tetap gak bisa nyasar ke akun lain. Gak ngubah perilaku buat pemakaian normal (baris
yang di-update kan emang udah pasti milik userId yang lagi login).
```

## app/src/main/kotlin/com/ruangkerja/companion/data/sync/SyncMetaStore.kt

**`interface SyncMetaStore {`**

```text
Penyimpanan kecil khusus bookkeeping sinkronisasi (watermark terakhir sync, daftar
tombstone, timestamp per-chapter buat flashcard set) — SATU file (sync_meta.json).
Pola baca-ubah-tulis-seluruh-objek sama persis kayak LocalStorage.kt, tapi jauh lebih
sederhana karena cuma satu objek kecil, bukan beberapa list yang bisa gede.
SENGAJA terpisah dari LocalStorage.kt yang udah ada — biar fitur sync ini seutuhnya
"nempel di atas" tanpa nyentuh sama sekali alur baca-tulis lokal yang udah jalan & teruji.
```

**`private val mutex = Mutex()`**

```text
Lock biar dua pemanggil beruntun cepat (mis. saveFlashcards dipanggil berkali-kali saat
regenerate banyak chapter) nggak baca-ubah-tulis bersamaan dan saling nimpa — pelajaran
yang sama kayak race condition initJob yang pernah diperbaiki di LocalStorage.kt.
```

**`private suspend fun load(): SyncMeta = withContext(Dispatchers.IO) {`**

```text
[FIX, 10 Des — audit keamanan D-07] Dulu berkas ditulis langsung (writeText) dan berkas yang gagal dibaca dianggap
kosong lalu ditimpa pada penyimpanan berikutnya. Berkas terpotong (proses dimatikan, disk penuh) mengosongkan
syncedAccountId sehingga pengaman akun-berbeda mati. Kini: tulis ke berkas sementara lalu rename (atomik, sama
seperti JsonFileStore), dan berkas yang gagal dibaca dipindahkan ke "<nama>.corrupt-<waktu>" (maksimal 3 disimpan)
alih-alih ditimpa.
```

**`override suspend fun snapshot(): SyncMeta = load()`**

```text
Dipakai SyncManager di awal syncNow() — baca snapshot saat ini, di luar lock (aman,
karena SEMUA perubahan selama satu sync cycle numpuk lewat update() di bawah, bukan lewat
pemanggil lain yang nulis bersamaan di tengah-tengah satu sync berlangsung).
```

## app/src/main/kotlin/com/ruangkerja/companion/data/sync/SyncModels.kt

**`@Serializable`**

```text
DTO KHUSUS buat komunikasi lewat Postgrest — SENGAJA terpisah dari
Entities.kt (Workspace/Chapter/dkk), bukan numpang @SerialName langsung di
kelas yang sama. Alasannya:
1. Kolom Postgres pakai snake_case (konvensi SQL standar di schema.sql),
sementara Entities.kt pakai camelCase (konvensi Kotlin) — DTO ini yang
jembatanin lewat @SerialName, tanpa numpuk anotasi remote-only di kelas
yang JUGA dipakai buat format file JSON lokal (workspaces.json, dst).
2. Ada field yang CUMA relevan pas sinkron (userId, deletedAt) yang
SENGAJA nggak nyampur ke Entities.kt/LocalStorage.kt — biar format
file lokal & alur baca-tulis lokal yang udah jalan sama sekali nggak
kesenggol nambahin fitur ini.
3. Ada field LOKAL yang SENGAJA nggak ikut ke server (Task.calendarEventId
— ID Calendar Provider Android yang cuma valid di device asalnya).
Lihat catatan lengkap di supabase/schema.sql poin 6.
⚠️ [FIX] Field yang map ke kolom NOT NULL di schema.sql (description, notes, pinned, title,
deadline, priority, status, orderIndex, reminderEnabled, reminderMinutesBefore, cards) SENGAJA
TIDAK dikasih default value Kotlin (kayak `= ""` / `= false` / `= 0`), walau field yang sama di
Entities.kt PUNYA default. Ini bukan lupa — ini FIX buat bug nyata: kotlinx.serialization by
default (encodeDefaults = false) MENGHILANGKAN dari JSON field mana pun yang nilainya kebetulan
SAMA PERSIS sama default Kotlin-nya. Kalau dalam SATU batch upsert ada baris yang nilainya beda
dari default (field-nya KEBAWA di JSON) dan baris LAIN yang nilainya pas sama default (field-nya
HILANG dari JSON), PostgREST insert NULL literal buat baris yang "hilang" itu — BUKAN pakai
DEFAULT kolom di database (itu cuma kejadian kalau ada header Prefer: missing=default, yang
TIDAK dikirim postgrest-kt secara default) — nabrak NOT NULL constraint. Field yang beneran
nullable di database (summary, mind_map_json, workspace_id-nya Task, deleted_at) TETAP dikasih
default Kotlin karena omisi di situ memang aman (kolomnya sendiri nullable).
```

**`@SerialName("google_calendar_event_id") val googleCalendarEventId: String? = null,`**

```text
[BARU] Beda dari calendarEventId (device-local, sengaja gak ikut) — ini ID Google
Calendar API, valid lintas-device, jadi SENGAJA diikutkan ke sync.
```

**`)`**

```text
calendarEventId SENGAJA TIDAK ADA — lihat catatan header file ini & schema.sql.
```

**`fun RemoteTask.toLocal(): Task = Task(`**

```text
calendarEventId TIDAK diisi dari sini (selalu null) — field ini device-local, remote nggak
pernah membawanya. Nilai LOKAL yang sudah ada (kalau task-nya udah ada sebelumnya di device
ini) di-merge belakangan di AppRepository.applyRemoteUpsertTask(), bukan di sini, biar mapper
di file ini tetap "polos" (murni konversi bentuk data, tanpa perlu tau soal apa yang udah ada
di local storage). googleCalendarEventId BEDA — itu valid lintas-device, jadi diisi LANGSUNG
dari remote di sini kayak field lain, tanpa perlu di-merge lagi di AppRepository.
```

**`val title: String,`**

```text
[FIX, 27 Nov — judul draft hilang tiap sinkron] Dulu field ini TIDAK ADA (dan kolom `title`
juga gak ada di tabel `drafts`), jadi judul gak pernah dikirim & toLocal() selalu bikin
Draft berjudul kosong — lalu pullDrafts menimpa draft lokal dengan versi itu. Kolom server
`title text not null default ''` dibikin lewat supabase/migrations/20261127_drafts_title.sql
(WAJIB dijalankan SEBELUM app v2.2.65 dipakai). Kolom NOT NULL => SENGAJA tanpa default Kotlin
(lihat catatan ⚠️ di atas file ini).
```

**`fun RemoteDraft.toLocal(): Draft = Draft(id = id, title = title, content = content, create`**

```text
Field lokal-saja (dismissedMatchWorkspaceId(s), snoozedMatchUntil, favorited) SENGAJA tidak ada
di sini — di-merge dari draft lokal di AppRepository.applyRemoteUpsertDraft(), bukan dibikin
default di mapper ini (mapper tetap "polos", pola sama kayak RemoteTask.toLocal).
```

**`@Serializable`**

```text
Bukan turunan Workspace/Chapter/dkk — ini mewakili SATU BARIS flashcard_sets utuh
(chapter_id + seluruh isi kartunya), bukan satu FlashcardData tunggal. Lihat catatan
panjang soal ini di supabase/schema.sql.
```

**`@Serializable`**

```text
Bookkeeping sinkronisasi — disimpen di SATU file kecil terpisah
(sync_meta.json, lihat SyncMetaStore.kt), TIDAK numpang ke file JSON
LocalStorage.kt yang udah ada. Isinya:
- lastSyncedAt: watermark global, dasar buat query "updated_at > ini" pas
push/pull SEMUA entity (kecuali flashcard, lihat di bawah).
- tombstones: daftar ID yang baru dihapus LOKAL sejak sync terakhir, biar
push berikutnya tau device lain juga perlu diberitahu buat soft-delete
baris yang sama di server (dikosongkan lagi begitu berhasil di-push).
- flashcardSetUpdatedAt: PENGGANTI updatedAt buat flashcard_sets, karena
FlashcardData/LocalStorage nggak nyimpen timestamp per-chapter sama
sekali (cuma Map<chapterId, List<FlashcardData>> polos). Di-update tiap
kali AppRepository.saveFlashcards() dipanggil. Chapter yang BELUM PERNAH
tercatat di sini (data lama dari SEBELUM fitur sync ini ada) tetap ikut
ke-push di sinkronisasi pertama — lihat SyncManager.pushFlashcardSets().
```

**`@Serializable`**

```text
syncedAccountId/syncedAccountEmail — [BARU] jawaban buat kasus "device yang sama, akun Google
yang beda" (logout akun 1, login akun 2 di HP yang SAMA). LocalStorage.kt TIDAK memisahkan
data per akun (satu set file JSON aja, siapa pun yang login) — kalau dibiarkan, sync polos
bakal nge-push data akun 1 ke cloud-nya akun 2, atau nyampur pull akun 2 ke data lokal akun 1.
syncedAccountId dicatat begitu SUKSES sync pertama kali sama suatu akun. Tiap syncNow()
berikutnya BANDINGIN akun yang lagi login sekarang sama nilai ini DULU (murni perbandingan
lokal, TANPA butuh jaringan) — kalau beda, syncNow() nolak jalan sama sekali (lihat
SyncManager.checkAccount) sampai user EKSPLISIT milih "pindah akun" lewat
SyncManager.switchAccountAndPullFresh(), yang backup dulu baru bersihin lokal baru pull fresh.
syncedAccountEmail CUMA buat ditampilin ke user ("akun terakhir: budi@gmail.com") — bukan
dasar perbandingan (yang dipakai banding tetap syncedAccountId, id Supabase yang stabil).
```

**`object SyncEntity {`**

```text
Nama entity dipakai sebagai penanda tombstone (bukan nama tabel Postgres langsung,
biar SyncManager yang nentuin mapping ke tabel — satu tempat kalau nama tabel berubah).
```

## app/src/main/kotlin/com/ruangkerja/companion/data/sync/SyncPaging.kt

**`internal const val PULL_PAGE_SIZE = 500`**

```text
Ukuran satu halaman saat menarik data dari server. Harus lebih kecil dari batas "Max rows" Data API Supabase
(bawaan 1000); bila pengaturan itu diturunkan di bawah angka ini, penarikan berhenti terlalu dini.
```

**`internal const val PUSH_CHUNK_SIZE = 200`**

```text
Jumlah baris maksimum dalam satu permintaan upsert, supaya sinkron pertama dengan data besar tidak menjadi satu permintaan raksasa.
```

**`internal suspend fun <T> forEachPage(`**

```text
Menarik data halaman demi halaman sampai habis, lalu menyerahkan tiap halaman ke [onPage] sebelum halaman berikutnya diminta.
Dibutuhkan karena Data API membatasi jumlah baris per permintaan. Tanpa paginasi, pengguna yang punya lebih banyak
baris daripada batas itu hanya menerima sebagian di perangkat baru, sedangkan penanda sinkron tetap maju sehingga
sisanya tidak pernah ditarik lagi (audit kesiapan skala 11 Des 2026, temuan S-1).
Pemanggil WAJIB mengurutkan hasil secara tetap (di SyncSteps: `updated_at` naik, lalu kolom kunci). Dengan urutan itu,
baris yang berubah di perangkat lain selama penarikan berjalan jatuh di bagian akhir, bukan menggeser halaman
yang sudah dilewati. Satu baris yang sama bisa terambil dua kali bila baris lain disisipkan di depan; itu aman karena
penerapannya idempoten (upsert dan trigger LWW).
Pengecualian dari [fetchPage] atau [onPage] diteruskan; penanda sinkron hanya maju bila seluruh langkah selesai,
jadi sinkron berikutnya mengulang dari penanda lama.
@param fetchPage mengambil baris urutan [awal]..[akhir] (kedua ujung termasuk, dihitung dari 0).
```

## app/src/main/kotlin/com/ruangkerja/companion/data/sync/SyncSteps.kt

**`/** Satu entitas yang disinkronkan: tabel Postgres-nya, kolom id untuk tombstone, serta pu`**

```text
[BARU, 5 Des — audit SOLID OCP] Daftar langkah sinkron per entitas.
Dulu SyncManager punya satu fungsi push dan satu fungsi pull per entitas (11 fungsi hampir identik) ditambah
`tableAndIdColumnFor`, dan `syncNow()` memanggil semuanya satu per satu. Menambah entitas berarti mengubah empat
tempat di SyncManager. Kini tiap entitas adalah satu [SyncStep] di [syncSteps]; `SyncManager` hanya mengulang
daftar itu, jadi entitas baru cukup menambah satu elemen daftar (dan satu `applyRemote...` di SyncLocalStore).
Isi push/pull disalin apa adanya dari SyncManager lama, termasuk catatan di tiap bagian. URUTAN daftar sama dengan
urutan lama dan MENGIKUTI foreign key di supabase/schema.sql: Ruang Kerja, Bab, Materi, flashcard (butuh Bab-nya
sudah ada di server), Tugas, Draf.
```

**`internal interface SyncStep {`**

```text
Satu entitas yang disinkronkan: tabel Postgres-nya, kolom id untuk tombstone, serta push dan pull-nya.
```

**`val entity: String`**

```text
Penanda tombstone ([SyncEntity]).
```

**`val idColumn: String`**

```text
Kolom kunci tabel; dipakai saat menulis tombstone.
```

**`internal inline fun <L : Any, reified R : Any> standardSyncStep(`**

```text
Bentuk standar (semua entitas selain flashcard).
PUSH: ambil semua baris lokal, saring yang updatedAt > watermark (berarti "berubah sejak sync terakhir"), upsert ke
Supabase. Kalau kosong, skip request sama sekali (hemat 1 round-trip).
PULL: ambil baris remote dengan updated_at > watermark (RLS server otomatis membatasi ke baris milik user yang
login, TANPA perlu filter user_id manual di sini). Baris ber-deleted_at -> hapus BENERAN di lokal ([applyDelete]).
Baris normal -> terapkan ke lokal ([applyUpsert]). SEMUA lewat applyRemoteXxx, BUKAN insertX/updateX/deleteX biasa
— lihat catatan panjang soal ini di AppRepository.kt.
```

**`for (chunk in dirty.chunked(PUSH_CHUNK_SIZE)) client.from(tableName).upsert(chunk.map { to`**

```text
Dipecah per PUSH_CHUNK_SIZE baris supaya sinkron pertama dengan data besar tidak menjadi satu permintaan raksasa.
```

**`forEachPage<R>(`**

```text
Per halaman (lihat SyncPaging.kt): Data API membatasi baris per permintaan. Urutan updated_at naik lalu kolom kunci
membuat halaman stabil, dan baris yang berubah selama penarikan jatuh di akhir.
```

**`internal class FlashcardSyncStep(`**

```text
Flashcard — beda pola dari yang lain: FlashcardData/LocalStorage nggak punya field updatedAt sama sekali, jadi
"kapan terakhir berubah" dilacak MANUAL lewat SyncMeta.flashcardSetUpdatedAt (lihat AppRepository.saveFlashcards).
Chapter yang punya flashcard tapi BELUM PERNAH tercatat di situ (data lama dari SEBELUM fitur sync ini ada) tetap
ikut di-push pas sinkronisasi PERTAMA — treated sebagai "pasti perlu di-push", bukan di-skip diam-diam.
```

**`override val idColumn: String = "chapter_id"`**

```text
PK-nya chapter_id, bukan id
```

**`val validChapterIds = repo.allChaptersOnce().map { it.id }.toSet()`**

```text
[FIX] chapterId yang udah gak ada lagi di repo.allChaptersOnce() = flashcard "yatim" —
LocalStorage.deleteChapter()/deleteWorkspace() (versi SEBELUM diperbaiki) gak nyentuh
_flashcardMap sama sekali pas chapter-nya dihapus, jadi entrinya nyangkut nunjuk ke
chapter_id yang udah nggak eksis di mana pun. Kalau ini ikut dipush, foreign key
flashcard_sets_chapter_id_fkey NOLAK (chapter_id-nya emang beneran nggak ada, di lokal
maupun di server) — makanya di-skip di sini, bukan cuma dicek watermark-nya doang.
```

**`if (chapterId !in validChapterIds) continue`**

```text
yatim, chapter-nya udah nggak ada -> percuma dipush
```

**`if (known != null && known <= watermark) continue`**

```text
udah disinkron, gak ada perubahan baru
```

**`if (known == null) syncMeta.touchFlashcardSet(chapterId, stamp)`**

```text
mulai tracking dari sekarang
```

**`val cards = if (r.deletedAt != null) emptyList() else r.cards`**

```text
Nggak ada "hapus satu flashcard set" tersendiri di LocalStorage — chapter yang jadi
induknya juga bakal ke-pull sebagai deleted lewat pull Bab (device asal
yang hapus SUDAH nyatet tombstone buat KEDUANYA, lihat AppRepository.deleteChapter).
Di sini cukup kosongkan isinya biar konsisten, bukan ninggalin data basi.
```

**`internal fun syncSteps(repo: SyncLocalStore, syncMeta: SyncMetaStore): List<SyncStep> = li`**

```text
Daftar langkah sinkron, dalam urutan push dan pull. Menambah entitas = menambah satu elemen di sini.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/commands/EditorCommand.kt

**`internal sealed class EditorCommand {`**

```text
── Layer 2 (RKR Editor Engine) — Fase 2 migrasi arsitektur "jalan tengah" (LAMA, udah kelar
duluan — lanjutan Block.kt + BlockManager.kt). Command = niat pengguna (dari toolbar ATAU
slash command), TANPA tau caranya dieksekusi — itu tugas CommandDispatcher (editor/
controller/). UI (NotebookEditor.kt) manggil `dispatcher.dispatch(EditorCommand.ToggleBold)`,
gak manggil RichTextState/BlockManager method langsung lagi.
Dikumpulin 1 file (bukan 1 file per command kayak sketsa folder awal usulan) karena tiap
command di sini cuma penanda niat, kebanyakan gak punya data sama sekali — 10 file
terpisah isinya 1 baris masing-masing nambah lompatan file di editor mobile tanpa nambah
kejelasan. Kalau nanti ada command yang badannya membesar (butuh state/logic sendiri),
baru dipecah ke file sendiri.
```

**`data class InsertBlock(val type: BlockType, val atIndex: Int? = null) : EditorCommand()`**

```text
── [Migrasi Cascade Fase 1, BARU — penomoran beda dari migrasi "jalan tengah" di atas]
5 command struktural baru, niru vocabulary EditorAction Cascade (InsertBlock/
DeleteBlock/UpdateBlockContent/ConvertBlockType/MoveBlocks — dicek dari source asli
io.github.linreal.cascade.editor.action.EditorAction, bukan tebakan). BELUM ada trigger
UI buat kelimanya (belum ada tombol "sisip blok"/drag-reorder/dst di toolbar) — ini
"fondasi aman" doang: definisi vocabulary + jalur eksekusi lewat CommandDispatcher,
BUKAN fitur baru yang langsung kepake user sesi ini.
Beda dari shape Cascade asli di 2 tempat, SENGAJA (source Companion jadi ground truth
buat nyesuain, bukan niru buta):
- InsertBlock ambil `type: BlockType` (bukan `block: Block` kayak Cascade) — Block
Companion butuh RichTextState/rows yang di-construct FRESH tiap insert (bukan pure
immutable data macam Cascade), jadi BlockManager yang construct instance-nya; command
cuma bilang MAU tipe apa.
- UpdateBlockContent ambil `text: String` (bukan `content: BlockContent`) — Companion
belum punya abstraksi BlockContent terpisah (lihat komentar di Block.kt kenapa belum
dibikin buat BlockType-nya juga), "isi" blok Text/Quote di Companion ya teks markdown
yang masuk ke RichTextState.setMarkdown(), String cukup & jujur ke bentuk asli. ──
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/controller/AiResultValidation.kt

**`/**`**

```text
[BARU, 22 Des — guard validasi hasil aksi tulis-ulang AI; temuan audit TINGGI T1 di
"audit-menyeluruh-21des2026.md": "AI editor rewrite actions lack a result-validation guard —
no check rejects output that shrank too much or lost numbers"]. Kasus nyata yang memicu temuan
ini ada di catatan AiPrompts.kt (aksi "rewrite", 21 Des): artikel Wikipedia 18.500 karakter
menyusut jadi 4.300 karakter (~23%) dan SEMUA angkanya hilang ("0-Dimensional" jadi
"-Dimensional") — model kecil "meringkas" padahal instruksinya menulis ulang dengan panjang
yang kira-kira sama. Instruksi (AiPrompts.textAction/FAITHFUL_RULES) sudah melarang ini sejak
v2.2.146, tapi tidak ada apa pun di sisi klien yang MEMERIKSA apakah model benar-benar
menurutinya — kalau model kecil melanggar instruksi, hasilnya tetap diterapkan begitu saja.
PURE — tanpa Block/BlockManager/Compose/jaringan sama sekali (pola sama kayak AiTextPrep.kt di
berkas yang sama), supaya gampang diuji & ditelusuri terpisah dari wiring Compose. Dipanggil
dari NotebookEditor.applyAIAction() SEBELUM writeAiResultToBlock() diterapkan — kalau gagal
validasi, hasil AI DITOLAK (tidak diterapkan ke blok), bukan diam-diam dipotong/diperbaiki.
```

**`private val LENGTH_FAITHFUL_ACTIONS = setOf("rewrite", "improve", "tone")`**

```text
Aksi yang MENURUT INSTRUKSINYA SENDIRI (lihat FAITHFUL_RULES & instruksi tiap aksi di
AiPrompts.textAction) wajib mempertahankan panjang & seluruh isi teks asli. "shorten" SENGAJA
meringkas, "expand" SENGAJA menambah, "continue" MENAMBAH (bukan mengganti) teks asli, dan
"structureCleanup" tidak lewat jalur applyAIAction ini sama sekali (dipakai importFromUrl) —
keempatnya tidak relevan diperiksa di sini.
```

**`private const val MIN_LENGTH_RATIO = 0.65`**

```text
Rasio penyusutan minimum yang masih lolos (hasil dianggap wajar kalau result.length masih >=
originalText.length * rasio ini). 0.65 sengaja longgar dari kasus nyata di atas (~23%) —
variasi panjang wajar akibat parafrase (menambah/mengurangi kata sambung, dst) biasanya jauh
di atas rasio ini; angka di bawahnya indikasi kuat MERINGKAS, bukan menulis ulang.
```

**`private val NUMBER = Regex("\\d+(?:[.,]\\d+)*")`**

```text
Angka (satu atau lebih digit, boleh disambung titik/koma sebagai pemisah ribuan/desimal/versi) di teks.
```

**`internal fun aiResultFailsValidation(action: String, originalText: String, result: String)`**

```text
True kalau [result] GAGAL validasi kesetiaan untuk [action] terhadap [originalText] (teks yang
DIKIRIM ke AI — setelah stripLinksForAi, SEBELUM diproses AI): menyusut lebih dari
[MIN_LENGTH_RATIO], ATAU kehilangan satu atau lebih angka yang ada di [originalText]. Aksi di
luar [LENGTH_FAITHFUL_ACTIONS], atau [originalText] kosong, selalu lolos (false) — tidak ada
yang diperiksa sama sekali.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/controller/AiTextChunker.kt

**`/** Satu bagian teks: [text] tanpa spasi/baris kosong di ujung, dan [trailing] berisi pemi`**

```text
[BARU, 21 Des — v2.2.144] Pemecah teks untuk aksi AI di editor.
Satu permintaan AI hanya menerima [AiPrompts.TEXT_ACTION_MAX_CHARS] karakter. Teks yang lebih panjang dipecah
menjadi beberapa bagian, tiap bagian diproses satu per satu, lalu hasilnya disambung lagi dengan pemisah
aslinya. Pemecahan dilakukan di batas yang wajar supaya kalimat tidak terpotong: paragraf dulu, lalu baris,
lalu akhir kalimat, lalu spasi, dan baru terakhir potong paksa.
Fungsi ini murni (tanpa Compose, tanpa jaringan) supaya mudah diuji.
```

**`internal class AiPiece(val text: String, val trailing: String)`**

```text
Satu bagian teks: [text] tanpa spasi/baris kosong di ujung, dan [trailing] berisi pemisah yang dipangkas dari ujungnya.
```

**`internal fun splitForAi(source: String, maxChars: Int): List<AiPiece> {`**

```text
Pecah [source] menjadi bagian-bagian berisi paling banyak [maxChars] karakter (tidak termasuk [AiPiece.trailing]).
Teks yang tidak melebihi [maxChars] menghasilkan tepat satu bagian. Bagian kosong tidak dibuat.
```

**`val last = pieces.removeAt(pieces.lastIndex)`**

```text
Potongan hanya berisi spasi/baris kosong: tempelkan ke pemisah bagian sebelumnya.
```

**`private fun findAiCut(s: String, start: Int, hardEnd: Int): Int {`**

```text
Cari posisi potong di dalam (start, hardEnd]; posisi potong ada SETELAH pemisahnya.
```

**`val minCut = start + (hardEnd - start) / 2`**

```text
Jangan memotong terlalu dekat awal bagian (bagian jadi terlalu kecil): minimal separuh batas.
```

**`return if (Character.isHighSurrogate(s[hardEnd - 1])) hardEnd - 1 else hardEnd`**

```text
Potong paksa; hindari memisah pasangan surrogate (emoji dan sejenisnya).
```

**`private fun skipNewlines(s: String, from: Int): Int {`**

```text
Lewati baris kosong berturut-turut setelah titik potong supaya bagian berikutnya tidak diawali baris kosong.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/controller/AiTextPrep.kt

**`private const val URL_PART = "\\((?:[^()]|\\([^)]*\\))*\\)"`**

```text
[BARU, 21 Des — v2.2.146] Menyiapkan teks sebelum dikirim ke AI di editor.
Editor belum punya fitur tautan, jadi teks hasil impor web (mis. Wikipedia) berisi sintaks markdown mentah
`[label](https://...)` yang membuat teks 2x lebih panjang dan penuh alamat yang tidak berguna bagi AI. Contoh nyata:
artikel dengan 8.900 karakter bacaan menjadi 18.500 karakter mentah, sehingga terpecah menjadi 2 bagian dan model
kecil kehilangan fokus. Fungsi ini membuang alamat tautan dan gambar tetapi mempertahankan teks labelnya.
Hanya dipakai untuk bahan yang DIKIRIM ke AI; teks sumber di editor tidak diubah sampai hasil AI diterapkan.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/controller/BlockManager.kt

**`internal class BlockManager(`**

```text
── Layer 2 (RKR Editor Engine) — Fase 1 migrasi arsitektur "jalan tengah" (LAMA, udah kelar).
── [PEROMBAKAN BESAR — mesin native] Block.Text pindah dari RichTextState ke NativeTextState
(lihat editor/core/NativeTextState.kt untuk alasan lengkap: drag-seleksi EditText native
jauh lebih mulus dibanding VisualTransformation RichTextState yang di-rebuild tiap
perubahan). Block.Quote TETAP RichTextState sesi ini (scope sengaja dibatasin). Konsekuensi
paling gede: `focusedTextBlock()` yang DULU balikin `Pair<Int, RichTextState>` (asumsi
SEMUA blok teks punya RichTextState) UDAH GAK BISA dipertahankan bentuknya — sekarang
dipecah jadi `focusedTextBlockIndex(): Int?` (posisi doang) + `focusedBlock(): Block?`
(blok-nya, biar pemanggil pattern-match sendiri Text/Quote-nya). Semua method yang dulu
nyentuh RichTextState buat Text (insertQuoteAtCursor, updateBlockContent, convertBlockType,
removeAndMergeAdjacentText) ditulis ulang buat cabang dua jalur.
KEHILANGAN SEMENTARA yang SADAR & SENGAJA: slash-command ("/" popup) itu fitur BAWAAN
RichTextState (Trigger/TriggerQuery) — EditText native GAK PUNYA ekuivalennya, dan
nge-bangun ulang deteksi "/" dari nol itu scope TERPISAH yang belum digarap sesi ini.
Toolbar TETAP jalan penuh (itu jalur utama insert Tabel/Kotak Contoh/format) — cuma
shortcut "/" di tengah ngetik yang sementara nonaktif buat Block.Text. ──
```

**`fun focusedTextBlockIndex(): Int? {`**

```text
Index blok "teks" (Text ATAU Quote) terdekat dari posisi fokus sekarang — cari di index
fokus dulu, kalau bukan mundur cari ke atas, fallback blok teks TERAKHIR di dokumen.
Dipisah dari state-nya sendiri (beda dari sebelum ini) karena Text & Quote sekarang
punya TIPE STATE BEDA (NativeTextState vs RichTextState) — pemanggil yang pattern-match.
```

**`fun lastTextBlockIndex(): Int? {`**

```text
Blok teks TERAKHIR di dokumen — dipake buat "tap area kosong di bawah konten = fokus
ke akhir dokumen", niru konsep klik di bawah baris terakhir ala Word.
```

**`fun defaultTableRows(): SnapshotStateList<SnapshotStateList<String>> = mutableStateListOf(`**

```text
[FIX13] applyHeadingShortcut() (pemecah blok buat shortcut ngetik "# "+spasi) DIHAPUS —
fitur shortcut-ketik-otomatis ditunda dulu (lihat diskusi sesi ini), heading SEKARANG
cukup lewat toggleHeadingAtLine() di NativeTextState langsung (dipanggil dari
CommandDispatcher, gak butuh BlockManager buat kasus ini — satu baris = satu marker,
gak perlu mecah blok apa pun).
```

**`var revealId: BlockId? by mutableStateOf(null)`**

```text
Blok yang baru disisipkan atau dipindah, supaya layar menggulir ke sana.
```

**`private fun insertBlockAtCursor(block: Block) {`**

```text
[UBAH, v2.2.164] Sisipkan [block] di posisi kursor: blok teks yang fokus dibelah pada batas baris, sehingga
tabel/gambar/kotak contoh bisa berada DI ANTARA dua paragraf. Bila yang fokus bukan blok teks, disisipkan
sesudahnya. Fokus pindah ke blok teks setelah [block].
```

**`val tail = textBlock(pieces.after)`**

```text
Blok baru (bukan mengubah yang lama) supaya EditText dibuat ulang dengan gaya yang benar.
```

**`fun insertQuoteAtCursor() {`**

```text
Sisip kotak "Contoh" (blockquote) di posisi kursor. Kalau ada teks TERPILIH di blok sumber (Text ATAU Quote),
teks itu DIPINDAH ke Kotak Contoh — dua jalur terpisah karena tipe state sumbernya beda.
```

**`insertBlockAtCursor(Block.Quote(newId(), qState))`**

```text
Fokus jatuh ke blok SETELAH Kotak Contoh (lihat insertBlockAtCursor) — perbaikan lama, fokus ke blok
yang baru dibuat memicu LaunchedEffect sebelum tata letak stabil.
```

**`fun moveImage(image: Block.Image, up: Boolean) {`**

```text
Naikkan/turunkan gambar satu paragraf; bila di sebelahnya kosong, lompati tabel/kotak/gambar di seberangnya.
```

**`fun insertBlock(type: BlockType, atIndex: Int? = null) {`**

```text
── [Migrasi Cascade Fase 1] 5 method — niru vocabulary operasi struktural EditorAction
Cascade. BELUM ada trigger UI buat kelimanya. ──
```

**`BlockType.Image -> return`**

```text
Gambar butuh berkas; disisipkan lewat insertImageAtCursor().
```

**`fun updateBlockContent(id: BlockId, text: String) {`**

```text
Ganti isi teks blok Text/Quote by id — dua jalur, tipe state beda.
```

**`fun convertBlockType(id: BlockId, newType: BlockType) {`**

```text
Ganti tipe satu blok. CATATAN: beda dari sebelum perombakan native — dulu instance
RichTextState yang SAMA dipindah ke Block baru (cursor/histori ikut persis). Sekarang
Text↔Quote pindah MESIN (NativeTextState↔RichTextState), jadi cuma TEKS-nya yang
dipindah, cursor/seleksi reset ke akhir teks. Belum ada trigger UI buat ini, jadi belum
kerasa dampaknya ke pemakaian nyata.
```

**`internal fun normalizeBlocks(blocks: MutableList<Block>) = normalizeSlots(`**

```text
Lihat [normalizeSlots]. Dipanggil saat catatan dibuka, sesudah urungkan/ulangi, dan sesudah tiap ubahan blok.
```

**`private const val PARAGRAPH_SPLIT_THRESHOLD = 60_000`**

```text
[PEROMBAKAN BESAR — mesin native] Alasan awal angka ini kecil (500) itu ngirit ukuran
RichTextState per instance (VisualTransformation-nya mahal buat teks gede — akar masalah
"berat pas drag" & magnifier garbled). Block.Text SEKARANG NativeTextState (EditText asli),
gak punya biaya sejenis itu — jadi gak ada alasan kuat motong-motong paragraf pendek lagi.
Dinaikin jauh (4000) — TETAP ada, bukan dihapus mekanismenya, buat jaga-jaga kasus ekstrem
(satu paragraf sepanjang berhalaman-halaman ke-paste sekaligus), tapi buat pemakaian normal
efeknya: paragraf-paragraf nyambung jadi SATU blok kayak sebelum v86, seleksi lintas-paragraf
balik alami — plus BONUS nutup celah "cuma bisa select satu baris" yang sempet muncul waktu
blok kepotong kekecilan.
[v95, FIX REGRESI] Heading (#/##/###) DULU (v87) SELALU jadi batas blok tersendiri —
alasannya SAMA kayak paragraf pendek di atas (ngirit ukuran RichTextState), tapi gak pernah
dicabut pas mesinnya pindah ke native. Efeknya: tiap heading jadi EditText SENDIRI, dan
seleksi gak bisa nyebrang dari satu heading ke heading lain / ke paragraf sekitarnya —
PERSIS masalah "cuma bisa select satu baris" yang sama, cuma manifest di heading. SEKARANG
heading numpuk kayak baris biasa, kena threshold yang SAMA kayak paragraf — rendering
visualnya (bold/besar/warna) TIDAK kepengaruh, itu dihitung ulang dari isi teks tiap kali
(lihat NativeLiveStyle.kt), gak peduli di blok mana dia berakhir. Tabel & Kotak Contoh TETAP
jadi batas blok tersendiri (alasan beda: itu emang UI/struktur yang beda total, bukan soal
ukuran/performa).
```

**`/** Pecah teks markdown mentah jadi urutan blok Teks/Quote/Tabel/Gambar. Round-trip aman k`**

```text
[UBAH, 20 Des — v2.2.141, laporan William: seleksi teks berhenti di "batas tak terlihat".] Angka 4000 di atas
membuat teks 29 ribu karakter terpecah jadi 8 EditText terpisah saat dibuka; seleksi (long-press/drag) tidak bisa
menyeberang antar EditText, jadi tertahan tiap ±4000 karakter (batas blok persis di awal "TINGKAT 67" pada
tangkapan layarnya). Dinaikkan ke 60.000 supaya dokumen panjang normal tetap SATU blok. Mekanisme pemecahan tetap
ada sebagai pengaman: applyLiveSpans() memindai seluruh isi blok tiap ketukan, jadi biayanya naik sebanding panjang
blok. Belum diukur di perangkat; bila mengetik di dokumen panjang terasa berat, turunkan angka ini.
```

**`internal fun parseBlocks(text: String): List<Block> {`**

```text
Pecah teks markdown mentah jadi urutan blok Teks/Quote/Tabel/Gambar. Round-trip aman ke [blocksToText].
```

**`val quoteMarkdown = quoteLines.joinToString("\n")`**

```text
[FIX, 20 Nov — laporan William: satu Materi tertentu force-close PAS DIBUKA.]
Nggak kebawa reproduce dari sisi toolbar manual (insertQuoteAtCursor() SELALU
mulai dari placeholder pendek "Contoh: " — lihat catatan Block.kt "Kotak Contoh
jauh lebih jarang & pendek"), tapi Materi yang crash itu hasil IMPOR URL, isinya
ADA baris blockquote ("> ...") panjang & bebas (kutipan langsung dari artikel
sumber). quoteBlock() di bawah manggil RichTextState.setMarkdown() —
DEPENDENSI PIHAK LUAR (com.mohamedrejeb.richeditor) yang source-nya gak ada di
project ini buat diaudit baris-per-baris. Semua parsing teks LAIN di alur buka-
materi (MarkdownStyleCodec.kt/NativeTextState.kt, punya kita sendiri) udah
disimulasikan terpisah terhadap isi Materi yang dilaporin crash — AMAN, nggak
ada exception. Blockquote panjang hasil impor bebas lewat API luar ini SATU-
SATUNYA titik di seluruh alur yang belum pernah "teruji" (selama ini cuma
kebagian isi pendek/terkontrol dari toolbar). BELUM ada akses Logcat crash
asli dari device buat konfirmasi baris persisnya — jadi INI MITIGASI DEFENSIF,
BUKAN perbaikan root-cause-confirmed. Bungkus try-catch: kalau parsing-nya
throw APAPUN, blockquote itu jatuh jadi Block.Text biasa (prefix "> " ikut
kebawa apa adanya per baris — DATA TETAP UTUH, cuma kehilangan styling kotak-
nya) daripada bikin seluruh app force-close pas Materi-nya dibuka.
```

**`internal fun blocksToText(blocks: List<Block>): String =`**

```text
Gabung ulang semua blok jadi satu string markdown — dipakai buat simpan/word-count.
[FIX12] Block.Text sebelumnya pakai nativeState.text MENTAH — sejak migrasi ke
NativeTextState, .text itu SENGAJA polos tanpa "**"/"*"/dst (ada di .inlineStyles
terpisah, lihat MarkdownStyleCodec.kt/NativeTextState.kt), jadi Bold/Italic/Underline/
Strikethrough/Code yang dipasang lewat toolbar KETINGGALAN diam-diam tiap kali materi
disimpan — cuma teks polosnya doang yang nyangkut. Block.Quote di baris bawahnya udah
BENER manggil .toMarkdown() dari awal; Block.Text sekarang disamain.
```

**`is Block.Text -> block.nativeState.toMarkdown().takeIf { it.isNotBlank() }`**

```text
Blok teks kosong hanya tempat mengetik; tidak ikut disimpan supaya tidak menumpuk baris kosong.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/controller/CommandDispatcher.kt

**`internal class CommandDispatcher(private val blockManager: BlockManager) {`**

```text
── Layer 2 (RKR Editor Engine) — Fase 2. Satu-satunya tempat yang tau CARA eksekusi
EditorCommand.
── [PEROMBAKAN BESAR — mesin native] Command level-span/paragraf (Toggle*/SetHeading)
SEKARANG NYABANG jadi 2 jalur tergantung tipe blok yang lagi fokus — Block.Text pakai
fungsi span-based (bukan lagi manipulasi teks mentah, lihat editor/core/NativeFormatting.kt),
Block.Quote TETAP pakai API RichTextState kayak sebelumnya (state.toggleSpanStyle dkk).
Kalau gak ada blok teks yang fokus, no-op — SAMA PERSIS perilaku dari awal. ──
```

**`is EditorCommand.SetHeading -> {`**

```text
[FIX13→FIX15] [FIX13] sempat coba toggle satu Int headingLevel per BLOK PENUH —
SALAH, karena satu blok rutin berisi banyak paragraf sekaligus (lihat catatan
panjang di MarkdownStyleCodec.kt), jadi toggle Subjudul di satu baris bikin
SELURUH blok ikut kegedein. SEKARANG toggle di baris tempat kursor doang
(lineBoundsAt, sama caranya kayak bullet/nomor di bawah) — baris lain di blok
yang sama sama sekali gak kesentuh.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/controller/EditorAiImageActions.kt

**`/** Teks yang dikirim ke AI beserta tempatnya di blok. [start]..[end] adalah rentang di te`**

```text
[PECAH, 23 Nov — Kelompok B audit SOLID, item #2] Logic "ambil teks blok yang lagi fokus" +
"tulis balik hasil AI ke blok itu" — TADINYA inline di dalam closure
applyAIAction()/imagePicker di NotebookEditor.kt (ui/components), dipisah ke sini murni biar
NotebookEditor fokus ke WIRING Compose (state `aiLoading`/Toast/`scope.launch`), bukan lagi
juga megang detail "baca/tulis isi blok yang dualitas Block.Text(NativeTextState)/
Block.Quote(RichTextState)" tiap kali dibutuhkan (SRP — salah satu dari 5 hal yang nyampur di
NotebookEditor.kt menurut audit SOLID 21 Nov, "derivasi status toolbar aktif" yang MIRIP-MIRIP
tapi BEDA kasus SENGAJA TIDAK ikut dipindah ronde ini — itu baca status FORMAT per-karakter yang
harus reaktif tiap frame drag seleksi, beda sifat dari baca/tulis ISI blok di sini yang cuma
sekali jalan per aksi, dan NotebookEditor.kt sendiri sudah punya catatan panjang soal betapa
sensitifnya bagian toolbar itu ke masalah performa — tidak disentuh ronde ini).
Isi/urutan logic DISALIN APA ADANYA dari NotebookEditor.kt, nol ubahan perilaku — termasuk pola
penting "ambil blok fokus SEKALI SAJA sebelum suspend (lihat applyAIAction lama), pakai
referensi [Block] yang SAMA buat nulis balik setelah suspend selesai", supaya hasil AI tetap
nempel ke blok yang BENAR biarpun user sempat pindah fokus ke blok lain selama nunggu AI
membalas — bukan dicari ulang lewat blockManager.focusedBlock() yang kedua kalinya (yang bisa
saja sudah menunjuk ke blok yang berbeda).
BUKAN kelas (nol state yang perlu disimpan di sini) — cukup top-level fun biasa, non-Compose,
nerima [BlockManager]/[Block] + parameter polos, persis seperti arah audit ("fungsi/class biasa
yang nerima BlockManager+callback").
[FIX, 23 Nov — gagal compile kedua, laporan William] Percobaan pertama ketiga fungsi di bawah
ini `fun` polos (= public secara default) — GAGAL compile beneran di AndroidIDE William: "public
function exposes its internal return type/parameter type 'Block'/'BlockManager'". `Block`
(editor/core/Block.kt) dan `BlockManager` (file ini juga) itu `internal sealed class`/
`internal class` — Kotlin MEMANG melarang deklarasi `public` (fungsi/properti) menyebutkan tipe
yang visibility-nya LEBIH TERTUTUP (`internal`) di signature-nya (parameter ATAU return type),
karena kalau dibolehkan, modul LAIN yang suatu saat depend ke modul ini bisa "lihat" nama fungsi
publik ini tapi nggak pernah bisa benar-benar pakai (tipe parameternya nggak keliatan dari luar
modul) — Kotlin compiler menolak duluan daripada ngebiarin API yang nggak konsisten kayak gitu.
Ini KELAS KESALAHAN YANG SAMA (visibility level ketinggalan pas pindah ke file/permukaan baru)
kayak fix JsonFileStore.kt 22 Nov kemarin, tapi ATURAN KOTLIN YANG BEDA (itu soal fungsi
`inline` akses properti `private`; ini soal deklarasi `public` menyebut tipe `internal`).
Diperbaiki: ketiga fungsi di bawah jadi `internal fun` (bukan `fun` polos) — `internal` cukup
(dipanggil cuma dari NotebookEditor.kt dalam modul/app yang sama), dan `internal` sejalan
sempurna dengan visibility `Block`/`BlockManager` yang disentuhnya, jadi nggak ada lagi
ketimpangan level. `internal` DI KOTLIN BERLAKU SE-MODUL (bukan se-package) — jadi
NotebookEditor.kt di package `ui.components` (beda dari `editor.controller` di sini) tetap bisa
memanggilnya tanpa masalah, satu modul `app` yang sama.
```

**`internal class AiSource(val block: Block, val text: String, val start: Int, val end: Int, `**

```text
Teks yang dikirim ke AI beserta tempatnya di blok. [start]..[end] adalah rentang di teks polos blok.
```

**`internal const val AI_ACTION_MAX_CHARS = AiPrompts.TEXT_ACTION_MAX_CHARS`**

```text
Batas karakter satu PERMINTAAN AI (sama dengan yang dipakai AiPrompts). Teks yang lebih panjang dipecah per bagian.
```

**`internal const val AI_ACTION_TOTAL_MAX_CHARS = 30_000`**

```text
[BARU, 21 Des — v2.2.144] Batas total teks untuk satu aksi AI (selain Lanjutkan). Teks dipecah menjadi bagian
sepanjang [AI_ACTION_MAX_CHARS], jadi 30000 karakter = paling banyak 3 permintaan. Tiap permintaan memakai satu jatah
harian akun (batas 60 per hari), maka angka ini sengaja tidak lebih besar.
```

**`internal const val AI_CONTINUE_CONTEXT_CHARS = 6000`**

```text
[BARU, 21 Des — v2.2.144] Konteks yang dikirim untuk Lanjutkan: karakter TERAKHIR sebelum akhir sumber.
```

**`internal fun focusedAiSource(blockManager: BlockManager, action: String): AiSource? {`**

```text
[UBAH, 20 Des — v2.2.142] Ambil sumber untuk aksi AI dari blok yang fokus: TEKS YANG DITANDAI bila ada; bila tidak
ada tanda, seluruh blok. Khusus "continue" memakai paling banyak [AI_CONTINUE_CONTEXT_CHARS] karakter TERAKHIR sebagai
konteks (lanjutan bergantung pada ujung tulisan). null bila tidak ada blok teks yang fokus atau isinya kosong.
Blok Tabel tidak didukung.
```

**`internal fun writeAiResultToBlock(source: AiSource, action: String, result: String): Boole`**

```text
Tulis hasil AI balik ke blok asalnya (referensi [AiSource.block] diambil SEBELUM suspend, jadi hasil tetap
menempel ke blok yang benar walau fokus berpindah). Aksi "continue" MENAMBAH hasil setelah teks sumber
(teks asli tetap utuh); aksi lain mengganti HANYA bagian sumber (teks yang ditandai, atau seluruh blok bila tidak
ada tanda). Mengembalikan false bila teks sumber sudah berubah selama AI bekerja dan tempatnya tidak ditemukan
lagi: hasil tidak diterapkan supaya tidak menimpa teks yang salah.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/controller/HistoryManager.kt

**`internal class HistoryManager {`**

```text
── Layer 2 (RKR Editor Engine) — Fase 3 migrasi arsitektur "jalan tengah" (lanjutan
BlockManager.kt + CommandDispatcher.kt). Bookkeeping stack undo/redo MURNI (push/pop/
clear) — nyimpen snapshot markdown SELURUH DOKUMEN sebagai String, gak tau apa isi
dokumennya atau cara nerapin balik snapshot ke blocks (itu tetap tanggung jawab
NotebookEditor.kt lewat restoreSnapshot(), soalnya nerapin balik butuh BlockManager +
liveText yang bukan domain HistoryManager). Batas 100 entri — SAMA kayak sebelumnya.
SENGAJA gak include logic debounce "stabil 2 tick @ 300ms" — itu TETAP di
NotebookEditor.kt (LaunchedEffect polling) karena nyatu sama auto-save & liveText
tracking yang notabene BUKAN concern history (lihat komentar di LaunchedEffect
NotebookEditor.kt soal kenapa 1 loop polling ngerjain beberapa hal sekaligus —
workaround reactivity bug RichTextState). `suppressHistoryPush` juga TETAP di
NotebookEditor.kt dengan alasan sama — itu koordinasi antara restoreSnapshot() &
loop polling, bukan state internal history itu sendiri.
```

**`fun seed(initial: String) {`**

```text
Isi snapshot AWAL — dipanggil sekali di awal LaunchedEffect(Unit), sama kayak
`undoStack.add(liveText)` yang dulu jadi baris pertama di situ.
```

**`fun pushIfChanged(snapshot: String) {`**

```text
Dipanggil dari loop polling pas teks udah stabil 2 tick — no-op kalau isinya SAMA
kayak snapshot terakhir (persis logic `now != undoStack.lastOrNull()` yang lama).
```

**`fun undo(): String? {`**

```text
Balikin snapshot yang harus di-restore, atau null kalau gak ada histori lagi buat di-undo.
```

**`fun redo(): String? {`**

```text
Balikin snapshot yang harus di-restore, atau null kalau gak ada histori buat di-redo.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/core/Block.kt

**`internal sealed class Block(val id: BlockId) {`**

```text
Dua editor di app ini (Notebook & Draft) SENGAJA terpisah — lihat editor/ARSITEKTUR_EDITOR.md.
── Layer 2 (RKR Editor Engine) — model blok dokumen. compose-rich-editor (Layer 1) TETAP
dipakai apa adanya, gak di-fork; RichTextState di bawah ini cuma DIPAKAI, bukan diubah.
Fase 1 dari migrasi arsitektur "jalan tengah" (LAMA, udah kelar): ekstraksi MURNI dari
NotebookEditor.kt (dulu `private sealed class Block` + `newId()` di sana) — bentuk & isi
PERSIS SAMA, cuma pindah lokasi & jadi `internal` biar bisa dipake lintas file.
── MIGRASI CASCADE FASE 1 (BARU, beda penomoran dari migrasi "jalan tengah" di atas — itu
udah kelar duluan, ini proyek terpisah nyusul). 2 perubahan di file ini:
1. `id` sekarang `BlockId` (value class), bukan String mentah — niru pola PERSIS
io.github.linreal.cascade.editor.core.BlockId (dicek langsung dari source asli Cascade,
bukan tebakan). Zero-cost wrapper (@JvmInline), gak ada overhead runtime tambahan.
UUID generation TETAP pakai java.util.UUID (sama kayak sebelumnya & sama kayak dipakai
di tempat lain seantero project — Entities.kt, TabMateri.kt) — SENGAJA gak ikut Cascade
pindah ke kotlin.uuid.Uuid (butuh @OptIn ExperimentalUuidApi), gak ada alasan kuat ganti
mekanisme UUID cuma buat niru persis, Companion Android-only gak butuh multiplatform Uuid.
2. Nambah `BlockType` — enum SEDERHANA (Text/Quote/Table doang, beda dari BlockType Cascade
yang punya Paragraph/Heading(level)/Todo/BulletList/dst) + `val Block.type` computed
property. SENGAJA gak nambah field `type` LITERAL ke tiap subclass (beda dari Cascade):
di Cascade banyak tipe BEDA pakai SATU content shape yang sama (BlockContent.Text
dipake bareng-bareng sama Paragraph/Heading/Todo/List, jadi butuh field type eksternal
biar bisa dibedain). Companion cuma 3 subclass, masing-masing UDAH beda shape lewat
sealed class Kotlin-nya sendiri (Text/Quote pegang RichTextState, Table pegang rows) —
nambah field type terpisah di sini cuma jadi redundant state yang bisa DESYNC dari
subclass aslinya, tanpa manfaat nyata. Computed property = 0 risiko desync, tetep kasih
nama yang seragam buat dipake command baru (ConvertBlockType/InsertBlock di
EditorCommand.kt).
RichTextState TETAP di tempatnya PERSIS — TIDAK dihapus/diganti (aturan eksplisit migrasi
Cascade Fase 1: "Jangan menghapus RichTextState sebelum ada pengganti yang sudah terbukti"). ──
── [BARU] Block.Text sekarang pegang NativeTextState (mesin EditText native), BUKAN
RichTextState lagi — lihat NativeTextState.kt/NativeLiveStyle.kt/NativeTextField.kt buat
alasan & mekanismenya. Block.Quote TETAP RichTextState buat sesi ini (scope sengaja
dibatasin ke Teks dulu — itu yang paling sering dipakai & paling berat, Kotak Contoh jauh
lebih jarang & pendek). Block.Table gak kepengaruh sama sekali (emang gak pernah pakai
RichTextState). ──
```

**`class Image(id: BlockId, val alt: String, val path: String) : Block(id)`**

```text
[BARU, v2.2.164] Foto di catatan. Disimpan sebagai baris `![alt](path)`, format yang sama dengan sebelumnya.
```

**`@JvmInline`**

```text
Identitas blok — value class (zero-cost wrapper), niru persis pola BlockId Cascade.
```

**`internal enum class BlockType { Text, Quote, Table, Image }`**

```text
Tipe blok versi enum sederhana — vocabulary buat command baru (InsertBlock/
ConvertBlockType di EditorCommand.kt), BUKAN pengganti sealed class di atas. Computed dari
subclass asli tiap dipanggil, jadi gak mungkin desync dari kenyataan.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/core/BlockText.kt

**`/** Baris yang isinya HANYA gambar catatan yang tersimpan di ponsel. Gambar dari web (http`**

```text
Logika murni (tanpa Android/Compose) untuk menata blok editor: mengenali baris gambar, membelah teks di posisi
kursor, memindahkan gambar antar paragraf, dan menjaga selalu ada tempat mengetik di sekitar tabel/gambar.
Semua fungsi di sini bekerja pada markdown per baris; satu baris teks polos = satu baris markdown.
```

**`internal val LOCAL_IMAGE_LINE = Regex("^!\\[([^\\]]*)]\\((/[^)]*/materi_images/[^)]+)\\)$"`**

```text
Baris yang isinya HANYA gambar catatan yang tersimpan di ponsel. Gambar dari web (http) tetap berupa teks.
```

**`private fun insideFence(lines: List<String>, at: Int): Boolean = lines.subList(0, at).coun`**

```text
true bila titik potong [at] berada di dalam blok kode ''' yang belum ditutup.
```

**`internal fun splitMarkdownAtCursor(plain: String, cursor: Int, markdown: String): Markdown`**

```text
Belah [markdown] di posisi kursor, selalu pada batas baris supaya kalimat tidak terpotong:
kursor di awal baris atau di baris kosong = potong SEBELUM baris itu; selain itu = SESUDAH baris itu.
[plain] adalah teks polos blok yang sama (tempat [cursor] dihitung). Blok kode tidak dibelah.
```

**`LIST_LINE.containsMatchIn(first.substringAfterLast('\n')) && LIST_LINE.containsMatchIn(sec`**

```text
Dua butir daftar tetap rapat; paragraf biasa diberi satu baris kosong.
```

**`internal fun moveLastParagraphBelow(above: String, below: String): MarkdownPieces? {`**

```text
Gambar naik satu paragraf: paragraf terakhir di atasnya pindah ke bawahnya. null = tidak ada paragraf di atas.
```

**`if (isFence(lines[from]) && insideFence(lines, from)) {`**

```text
Penutup blok kode: bawa seluruh bloknya.
```

**`internal fun moveFirstParagraphAbove(above: String, below: String): MarkdownPieces? {`**

```text
Gambar turun satu paragraf: paragraf pertama di bawahnya pindah ke atasnya. null = tidak ada paragraf di bawah.
```

**`internal fun <T> normalizeSlots(items: MutableList<T>, isText: (T) -> Boolean, isBlankText`**

```text
Jaga bentuk daftar blok: tiap blok bukan-teks (tabel, kotak contoh, gambar) diapit tempat mengetik, dokumen
diakhiri blok teks, dan blok teks kosong yang menempel pada blok teks lain dibuang.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/core/MarkdownStyleCodec.kt

**`internal enum class InlineStyle { Bold, Italic, Underline, Strikethrough, Code }`**

```text
── [PEROMBAKAN — markdown jadi format serialisasi, bukan buffer edit, UNTUK INLINE STYLE]
Sebelumnya (v90/v91) buffer yang diedit itu MARKDOWN MENTAH, syntax-nya cuma disamarkan
(font 1px+transparan) — makanya sesaat sebelum pasangan `**...**` lengkap, syntax-nya
kelihatan apa adanya ("berasa nulis kode"). SEKARANG (v92) buffer yang diedit itu TEKS
POLOS + daftar rentang gaya terpisah (InlineStyleRange) — TIDAK ADA karakter `**`/`*`/`~~`/
`` ` ``/`<u>` SAMA SEKALI di buffer, kapan pun. Markdown cuma di-generate PAS DIBUTUHIN
(simpen/AI action/laporan) lewat [styledTextToMarkdown], bukan lagi query tiap keystroke.
SCOPE AWALNYA DIBATASIN ke gaya INLINE doang (Bold/Italic/Underline/Strikethrough/Code) —
BUKAN heading/bullet/nomor. Alasan waktu itu: heading DIASUMSIKAN otomatis jadi blok
tersendiri (fix v87), jadi gak pernah campur sama paragraf lain — dan prefix "- "/"1. " buat
bullet/nomor itu jarang diketik manual karakter-per-karakter (biasanya lewat toolbar,
langsung lengkap), beda kasus sama "**" yang keliatan RUSAK di tengah proses ngetik.
[FIX13] (DIBATALKAN) Nyoba heading jadi struktur per-BLOK (satu Int headingLevel per
NativeTextState). SALAH — parseBlocks() (BlockManager.kt) SENGAJA TIDAK mengisolasi heading
jadi blok sendiri sejak v95 (demi benerin regresi seleksi lintas-heading/paragraf), jadi
SATU blok rutin berisi BEBERAPA paragraf+heading sekaligus. Akibatnya: toggle Subjudul di
SATU baris bikin SELURUH blok (semua paragraf di dalamnya) ikut kegedein, dan heading yang
gak di awal blok gak kedeteksi sama sekali.
[FIX15] Heading SEKARANG per-BARIS — [HeadingLineMarker] daftar (start,end,level), niru
PERSIS pola InlineStyleRange tapi cakupannya satu baris penuh (bukan rentang karakter
bebas). Ini yang bener: satu blok bisa punya banyak baris heading + paragraf biasa
campur-campur, masing-masing independen. Parsing & serialisasi jalan DALAM SATU PASS yang
SAMA (lihat markdownToStyledText) — heading prefix di-strip DULU per-baris, offset baris
hasil-strip itu DILACAK BARENGAN scan inline-style yang sudah ada (bukan dua pass terpisah),
karena "**" dkk yang dibuang JUGA menggeser posisi kalau dilakukan belakangan. ──
```

**`internal fun underscoreCanOpen(text: String, i: Int): Boolean = i == 0 || !text[i - 1].isL`**

```text
[FIX, 15 Des — crash IndexOutOfBounds saat membuka materi hasil impor halaman web; laporan galat v2.2.131]
Aturan CommonMark untuk garis bawah: `_` hanya boleh MEMBUKA cetak miring bila karakter sebelumnya BUKAN huruf/angka,
dan hanya boleh MENUTUP bila karakter sesudahnya BUKAN huruf/angka. Tanpa aturan ini `snake_case_name`, nama berkas,
dan URL dengan garis bawah dianggap cetak miring: garis bawahnya DIBUANG dari teks dan, saat disimpan, ditulis ulang
sebagai `*...*` (URL rusak diam-diam). Tanda `*` tidak dibatasi (CommonMark mengizinkan `*` di dalam kata).
```

**`internal data class HeadingLineMarker(val start: Int, val end: Int, val level: Int)`**

```text
[FIX15] Satu baris penuh (dari [start] sampai [end], EKSKLUSIF newline pembatasnya) yang
berstatus heading level [level] (1=H1/Judul, 2=H2/Subjudul, 3=H3). Gak ada hierarki yang
dipaksain antar level — H2 boleh dipakai tanpa H1 duluan, sama kayak Word/Google Docs;
bedanya cuma bobot visual.
```

**`internal data class StyledText(`**

```text
[text] = teks POLOS tanpa karakter markdown INLINE ATAU prefix heading "#"/"##"/"### "
SAMA SEKALI (boleh masih ada prefix baris lain kayak "- " apa adanya buat bullet, itu di
luar tanggung jawab codec ini). [inlineStyles] = rentang gaya relatif ke [text]. [headingLines]
= daftar baris (relatif ke [text] juga) yang berstatus heading — lihat [HeadingLineMarker].
```

**`private fun codeFenceLines(lines: List<String>): Set<Int> {`**

```text
Indeks baris yang termasuk blok kode ''': pagar pembuka, isi, dan penutupnya. Pagar tanpa penutup: baris itu saja.
```

**`internal fun markdownToStyledText(markdownWithHeading: String): StyledText {`**

```text
Parser markdown → StyledText. [FIX15]: heading prefix di-strip PER BARIS dulu (bukan cuma
cek awal string), BARU inline-style di-scan di teks hasil-strip itu — dan scan inline-style
ini SEKALIAN nge-track offset awal tiap baris di OUTPUT (posisi HASIL AKHIR, setelah "**" dkk
ikut dibuang), biar HeadingLineMarker presisi walau baris itu JUGA punya bold/italic/dst.
```

**`val literalLines = codeFenceLines(rawLines)`**

```text
[FIX, v2.2.164] Baris pagar blok kode (''') dan isinya disalin apa adanya. Sebelumnya "'''" terbaca sebagai gaya
kode kosong, sehingga sesudah disimpan pagarnya tinggal satu "`" dan blok kodenya rusak.
```

**`val lineStartOffsets = mutableListOf(0)`**

```text
lineStartOffsets[k] = offset awal baris ke-k di [out]
[FIX, 15 Des] Penutup gaya inline HARUS berada di baris yang sama dengan pembukanya. Sebelumnya pasangan yang
tertutup di baris LEBIH BAWAH menelan karakter '\n' tanpa mencatat awal baris di [lineStartOffsets], sehingga
daftar itu lebih pendek dari jumlah baris mentah dan `lineStartOffsets[lineIdx]` untuk baris heading di bawahnya
melempar IndexOutOfBoundsException (force close saat materi dibuka). Tanpa penutup di baris yang sama, penanda
dianggap teks biasa dan tetap tersimpan utuh.
```

**`val validOpen = i + 1 < markdown.length && !markdown[i + 1].isWhitespace() &&`**

```text
Syarat markdown standar: gak ada spasi nempel di dalam pembuka/penutup —
ini yang bedain "*emphasis*" dari "2 * 3" (tanda kali rumus fisika/matematika).
```

**`val start = lineStartOffsets.getOrNull(lineIdx) ?: return@mapNotNull null`**

```text
Lapis pengaman kedua: indeks di luar daftar (seharusnya mustahil sesudah closeOnLine) dilewati, bukan crash.
```

**`internal fun styledTextToMarkdown(styled: StyledText): String {`**

```text
Serializer StyledText → markdown. Gabung dua lapis per baris: prefix heading dulu (kalau
baris itu match [HeadingLineMarker]), BARU wrapping inline-style di isinya — rentang gaya
yang TUMPANG TINDIH SEBAGIAN (bukan bersarang rapi) itu kasus yang gak dijamin sempurna
hasilnya, batasan markdown sendiri, bukan cuma implementasi ini.
```

**`if (span.start < cursor) { styleIdx++; continue }`**

```text
tumpang tindih ganjil, skip
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/core/NativeFormatting.kt

**`internal data class StyledFormatResult(val text: String, val styles: List<InlineStyleRange`**

```text
── [v92 — dirombak total] Toggle Bold/Italic/Underline/Strikethrough/Code SEKARANG cuma
tambah/hapus InlineStyleRange — TEKS-NYA SENDIRI GAK PERNAH BERUBAH (beda total dari v90/91
yang nyisip/nyabut "**" di teks mentah). Toggle heading/bullet/nomor TETAP manipulasi teks
(prefix baris, "# "/"- "/"1. " — itu di luar cakupan gaya inline, lihat catatan di
NativeLiveStyle.kt kenapa), TAPI sekarang WAJIB ikut geser [InlineStyleRange] yang posisinya
setelah titik sisip/hapus prefix — kalau enggak, gaya bold/italic yang udah ada bakal
nempel ke karakter yang SALAH begitu prefix baris berubah panjang. ──
```

**`internal fun lineBoundsAt(text: String, pos: Int): IntRange {`**

```text
Batas baris yang memuat [pos]. Dibaca lewat first/last (bukan sebagai IntRange sungguhan): first = awal
baris, last = akhir baris EKSKLUSIF (indeks '\n' atau panjang teks), jadi langsung cocok buat
`substring(first, last)`. Dipakai bersama DraftEditor (dulu punya salinan sendiri).
[FIX tahap 5] Dulu `(pos - 1).coerceAtLeast(0)` menyamakan pos 0 dengan pos 1: kursor di posisi 0 pada
teks yang diawali baris kosong ("\nabc") menghasilkan start=1 > end=0, dan substring(first, last) di
toggleBulletPrefix/isBulletActiveAt melempar StringIndexOutOfBoundsException. Disimulasikan brute-force
(27.884 kasus): hasil baru SAMA dengan salinan Draft di semua kasus; yang berubah hanya pos 0.
```

**`internal fun toggleInlineStyle(text: String, styles: List<InlineStyleRange>, selStart: Int`**

```text
Toggle satu gaya inline di rentang [selStart, selEnd]. Seleksi KOSONG (cuma kursor) = no-op
SENGAJA — gak ada lagi "mode ngetik lagi aktif" buat dilacak (beda dari toggle markdown
lama yang nyisip pasangan kosong); alur normalnya seleksi teks dulu baru toggle, sama kayak
pola pakai toolbar format kebanyakan app.
```

**`styles.flatMap { r ->`**

```text
Lepas: potong/hapus semua rentang gaya SEJENIS yang overlap [lo, hi].
```

**`val kept = styles.filterNot { it.style == style && it.start < hi && it.end > lo }`**

```text
Pasang: buang rentang SEJENIS yang overlap (biar gak dobel), gabung jadi satu span baru.
```

**`internal fun headingLevelActiveAt(headingLines: List<HeadingLineMarker>, pos: Int): Int =`**

```text
[FIX15] Buat toolbar (tab Normal/Judul/Subjudul aktif yang mana) — end INCLUSIVE (beda dari
isInlineStyleActiveAt yang exclusive) soalnya kursor WAJAR nangkring PERSIS di ujung baris
abis selesai ngetik heading-nya, itu tetep harus keitung "lagi di baris heading ini".
```

**`private val NUMBERED_PREFIX = Regex("^\\d+\\.\\s")`**

```text
[BARU, 30 Nov — audit efisiensi] Regex awalan daftar bernomor dibuat SEKALI di sini; dulu dibuat ulang di tiap
panggilan, termasuk isNumberedActiveAt yang jalan saat mengetik.
```

**`private fun mapPosAfterRemoval(p: Int, lo: Int, hi: Int, delta: Int): Int = when {`**

```text
Posisi [p] setelah [lo,hi) dihapus dari teks: sebelum [lo] gak berubah, setelah/persis di
[hi] geser mundur sepanjang rentang yang dihapus, DI DALAM rentang yang dihapus collapse
ke [lo] (gak ada lagi "posisi yang sama", paling masuk akal jatuh ke titik awal hapusan).
```

**`internal fun removeTextRangeWithStyles(text: String, styles: List<InlineStyleRange>, start`**

```text
Hapus rentang [start,end) dari teks SAMBIL jaga posisi [styles] tetap bener — dipake pas
mindahin teks terpilih ke Kotak Contoh (BlockManager.insertQuoteAtCursor), teks itu HARUS
ilang dari sumbernya, style di sekitarnya (kalau ada) harus tetep nempel ke konten yang
BENERAN masih ada, bukan ketinggalan di posisi lama.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/core/NativeLiveStyle.kt

**`private val ALIGN_TAG = Regex("^<(center|right)>(.*)</\\1>$")`**

```text
── [v92, direvisi v94] Sebelumnya file ini scan MARKDOWN MENTAH (termasuk "**"/"*"/dst
yang masih ada di buffer) dan nyamarin syntax-nya (font 1px+transparan). SEKARANG gaya
INLINE (bold/italic/underline/strikethrough/code) UDAH GAK ADA SYNTAX-NYA SAMA SEKALI di
buffer — itu direpresentasiin sebagai [InlineStyleRange] terpisah (lihat
MarkdownStyleCodec.kt), dipasang di sini sebagai Span ASLI (StyleSpan/UnderlineSpan/dst),
BUKAN teks yang disamarkan.
[FIX13→FIX15] Heading (#/##/###) SEMPAT dicoba disamarkan lewat teks (font 1px+transparan,
v90/91 style) lalu jadi properti per-BLOK ([FIX13], DIBATALKAN — salah asumsi, lihat catatan
panjang di MarkdownStyleCodec.kt). SEKARANG heading niru PERSIS pola inline style di atas:
[HeadingLineMarker] per-BARIS (bukan karakter "#" yang disamarkan, bukan juga satu Int per-
blok) — dipasang sebagai span PENANDA (HeadingLineSpan) yang beneran ngelacak posisi baris
itu (termasuk molor kalau user lanjut ngetik di ujungnya — lihat flag SPAN_EXCLUSIVE_INCLUSIVE
di bawah), dibaca balik lewat extractHeadingLines() sama persis kayak extractInlineStyles().
Bullet/nomor/checklist/code-fence/image TETAP KELIHATAN APA ADANYA (gak disamarkan,
gak jadi struktur terpisah) — itu jarang diketik manual karakter-per-karakter (beda dari
"**"/heading yang jadi masalah kalau disamarkan lewat teks doang). ──
```

**`private class InlineBoldMarker : StyleSpan(Typeface.BOLD)`**

```text
── Subclass PENANDA — StyleSpan/UnderlineSpan/dst dipakai DUA KONTEKS beda di file ini:
gaya INLINE (dari data, harus bisa dibaca balik) DAN styling visual prefix baris (bullet/
nomor/dst, murni tampilan, gak perlu dibaca balik — didapat ulang dari scan teks tiap kali).
Kalau dua-duanya pakai kelas Android POLOS yang SAMA, gak ada cara bedain pas nge-scan
balik span di Editable buat ekstrak [InlineStyleRange] (lihat extractInlineStyles di bawah)
— StyleSpan(BOLD) bisa aja itu inline bold ATAU heading, ambigu. Subclass PENANDA ini gak
nambah efek visual apa pun (Android tetep render sesuai span PARENT-nya), cuma nambah
identitas TIPE yang bisa dicek lewat `is InlineBoldMarker` dkk. ──
```

**`private class HeadingLineSpan(val level: Int)`**

```text
[FIX15] PENANDA doang (BUKAN turunan span Android apa pun) — visual heading (bold/size/
warna) dipasang TERPISAH lewat span asli biasa (lihat applyLiveSpans), ini cuma buat
ngelacak POSISI baris heading-nya lewat getSpans(). [level] disimpen biar extractHeadingLines
tau ini H1/H2/H3 tanpa perlu baca ulang teksnya.
```

**`internal fun applyLiveSpans(`**

```text
Pasang span dari [inlineStyles]/[headingLines] (BENERAN bold/italic/heading/dst, bukan
disamarkan) PLUS styling visual ringan buat prefix baris (bullet/nomor/checklist/code-fence)
yang dibiarin KELIHATAN apa adanya. Dipanggil dari TextWatcher tiap teks berubah, dan sekali
manual pas blok pertama dirender (lihat NativeTextField.kt).
```

**`for (r in inlineStyles) {`**

```text
── Gaya INLINE — span PENANDA (bukan kelas Android polos), langsung dari data, gak
perlu scan ulang teks. Penanda ini yang nanti dibaca balik lewat extractInlineStyles(). ──
```

**`for (h in headingLines) {`**

```text
[FIX15] Heading — span PENANDA HeadingLineSpan dipasang SPAN_EXCLUSIVE_INCLUSIVE
(BEDA dari yang lain yang EXCLUSIVE_EXCLUSIVE): ujung akhirnya INCLUSIVE biar kalau user
lanjut ngetik PERSIS di ujung baris heading (kasus paling umum — nulis judul terus
lanjut ngetik isinya), teks baru itu ikut "ketarik" masuk cakupan heading, bukan
nongol sebagai teks polos ukuran normal di ujung. Efek sampingnya: kalau user pencet
Enter di ujung baris ini, span BISA kebablasan "nutup" sampai ke baris baru buat
sesaat — makanya extractHeadingLines() (di bawah) SELALU motong balik persis di
newline pertama pas dibaca ulang, apapun raw end mentah span-nya. Visual (bold/
ukuran/warna) dipasang TERPISAH lewat add() biasa (EXCLUSIVE_EXCLUSIVE gak masalah
buat ini, cuma soal tampilan, bukan pelacakan).
```

**`val text = editable.toString()`**

```text
── Prefix baris lain (bullet/nomor/checklist/code-fence/image/align) — styling ringan,
TETAP KELIHATAN (gak disamarkan, gak jadi struktur terpisah). ──
```

**`internal fun extractInlineStyles(editable: Editable): List<InlineStyleRange> {`**

```text
Kebalikan dari applyLiveSpans buat bagian inline — baca span PENANDA yang ADA di
[editable] SEKARANG (posisinya udah otomatis digeser bener sama Android sendiri kalau ada
teks disisip/dihapus di sekitarnya — itu perilaku bawaan Spannable, gak perlu dihitung
manual) dan susun ulang jadi [InlineStyleRange]. Dipanggil dari TextWatcher tiap teks
berubah, SEBELUM applyLiveSpans motong-masang ulang semuanya.
```

**`editable.getSpans(0, editable.length, InlineCodeTypefaceMarker::class.java).forEach { resu`**

```text
Code ada 2 marker (typeface+background) tapi harusnya selalu berpasangan rentang sama
persis (dipasang bareng di applyLiveSpans) — cukup baca salah satu biar gak dobel.
```

**`internal fun extractHeadingLines(editable: Editable): List<HeadingLineMarker> {`**

```text
[FIX15] Kebalikan dari bagian heading applyLiveSpans — baca balik posisi HeadingLineSpan
yang SEKARANG (udah otomatis digeser/dimolorin Android seiring user ngetik/ngedit). Ujung
mentahnya (getSpanEnd) BISA kebablasan lewat newline (lihat catatan SPAN_EXCLUSIVE_INCLUSIVE
di applyLiveSpans) — makanya SELALU dipotong ulang persis di karakter '\n' PERTAMA yang
ketemu mulai dari start, apa pun raw end-nya. Ini yang mastiin Enter di ujung baris heading
BENERAN motong heading-nya di situ, gak nular ke baris baru di bawahnya.
```

## app/src/main/kotlin/com/ruangkerja/companion/editor/core/NativeTextState.kt

**`@Stable`**

```text
Pengganti RichTextState buat Block.Text. [text] = teks POLOS (gak ada karakter markdown
inline ATAU heading sama sekali — lihat MarkdownStyleCodec.kt), [inlineStyles] = daftar
rentang gaya terpisah, [headingLines] = daftar baris yang berstatus heading (lihat
[HeadingLineMarker]). Markdown Cuma di-generate PAS DIBUTUHIN lewat [toMarkdown] (simpen/AI
action/laporan), bukan disimpen sebagai bentuk utama.
[FIX15] headingLines per-BARIS (bukan satu Int headingLevel per-blok kayak [FIX13] yang
dibatalkan) — satu blok emang bisa berisi banyak paragraf+heading campur (lihat catatan v95
di BlockManager.kt), jadi heading HARUS independen per-baris, niru pola inlineStyles.
```

**`fun syncFromEditable(newText: String, newStyles: List<InlineStyleRange>, newHeadingLines: `**

```text
Dipanggil dari TextWatcher/listener seleksi EditText — teks/gaya/heading/seleksi
BERUBAH KARENA USER NGETIK/NGEDRAG/TOGGLE LEWAT SPAN LANGSUNG; EditText udah reflect ini
duluan, kita cuma nyalin ke Compose state biar toolbar & bagian lain ikut update.
[FIX15] headingLines SEKARANG ikut disinkron di sini juga (diekstrak dari span
HeadingLineSpan lewat extractHeadingLines() — lihat NativeLiveStyle.kt) — soalnya span
heading SEKARANG beneran nge-track posisi baris (termasuk molor kalau user lanjut
ngetik di ujungnya), gak lagi sekadar properti statis per-blok.
```

**`fun applyStyled(newText: String, newStyles: List<InlineStyleRange>, selStart: Int, selEnd:`**

```text
Dipanggil dari toolbar/command (BUKAN dari EditText) — kebalikan dari syncFromEditable,
ini yang bikin EditText perlu di-update PAKSA (lihat NativeTextField.kt bagian update{}).
```

**`fun moveCursor(position: Int) {`**

```text
Pindahkan kursor tanpa mengubah isi.
```

**`fun toggleHeadingAtLine(lineStart: Int, lineEnd: Int, level: Int) {`**

```text
[FIX15] Toggle heading di SATU BARIS SPESIFIK doang ([lineStart]..[lineEnd], biasanya
dari lineBoundsAt() di posisi kursor) — BUKAN seluruh blok lagi. Baris lain (paragraf
atau heading lain) di blok yang sama SAMA SEKALI gak kesentuh. Toggle: kalau baris itu
UDAH persis level ini, buang markernya (balik jadi paragraf biasa); kalau enggak, ganti/
tambah marker level baru buat baris itu (marker heading LAMA di baris yang SAMA, kalau
ada level lain sebelumnya, otomatis kegusur — satu baris cuma boleh satu level heading).
```

**`fun replaceRange(start: Int, end: Int, markdown: String) {`**

```text
[BARU, 20 Des — v2.2.142] Ganti rentang [start,end) (end == start berarti sisip) dengan [markdown], dan jaga
gaya inline/heading di luar rentang tetap menempel ke teks yang sama. Dipakai aksi AI pada teks yang ditandai
(EditorAiImageActions.kt); bagian lain blok tidak ikut diparsing ulang seperti [setMarkdown]. Gaya/heading
yang menyentuh rentang itu dibuang dari bagian yang tertimpa saja (potongan di luarnya dipertahankan).
```

## app/src/main/kotlin/com/ruangkerja/companion/network/AiEngine.kt

**`import kotlinx.coroutines.flow.Flow`**

```text
[BARU, 14-15 Nov — streaming native Diskusi] dipakai chatStream() di bawah.
```

**`interface AiBackend {`**

```text
Antarmuka tipis biar AiEngine bisa gonta-ganti backend (Gemini/Groq/Cerebras/custom)
lewat satu jalur kode yang sama buat semua jenis panggilan AI di app ini.
```

**`suspend fun chat(history: List<Pair<String, String>>, ctx: String?, thinkingLevel: String?`**

```text
[UBAH, 13 Nov — permintaan William: pilih level thinking Gemini di Diskusi] thinkingLevel
null = "Default" (biarkan model pakai defaultnya sendiri). HANYA benar-benar dipakai oleh
GeminiDirectBackend (lihat thinkingConfigFor di sana) — OpenAiCompatibleService (Groq/Cerebras/
Custom BYOK) mengabaikannya sepenuhnya, SESUAI keputusan eksplisit William (reasoning
effort 1 model, BUKAN pemilihan model lain).
[UBAH, 6 Des — v2.2.111] `userName` opsional (nama depan pengguna), diteruskan ke AiPrompts.chatSystem.
```

**`abstract class PromptedAiBackend : AiBackend {`**

```text
Delapan fitur AI yang SAMA untuk semua backend. [DIGABUNG, audit duplikasi 2 Okt] Dulu fungsi-fungsi ini
(summarize … chaptersFromText) ditulis dua kali persis sama di GeminiService (kini AiProxyClient/GeminiDirectBackend) dan OpenAiCompatibleService:
prompt, system prompt, DAN batas token (4000/2000/2500) harus diubah di dua tempat, dan kalau lupa satu,
jalur bawaan dan jalur API key sendiri diam-diam berbeda perilaku. Sekarang semuanya di sini; subclass
cukup menyediakan [complete] = cara memanggil modelnya.
```

**`protected abstract suspend fun complete(messages: List<Pair<String, String>>, sys: String,`**

```text
[UBAH, 25 Okt] Tambah parameter `feature` — nama fitur yang manggil, dikirim APA ADANYA
sampai ke edge function `ai-proxy` (lihat AiProxyClient.callEdgeProxy/EdgeChatReq).
Alasannya: ai-proxy sekarang perlu tau fitur mana yang manggil (mind map vs lainnya)
buat milih urutan provider yang beda (lihat catatan di index.ts), dan nebak dari
maxTokens SENGAJA dihindari (gampang ketuker kalau budget token fitur lain ikut
berubah nanti) — nama fitur eksplisit lebih jelas sumbernya. WAJIB diisi di semua
pemanggilan complete() di bawah, tidak dikasih nilai default di sini biar gak ada yang
kelewat (sama kayak pola `action` di EdgeChatReq).
[UBAH, 13 Nov] Tambah parameter trailing `thinkingLevel` (default null) — HANYA dipakai
lewat jalur chat() di bawah; 7 override lain (summarize, mindMap, dst.) sama sekali TIDAK
berubah pemanggilannya, otomatis lewat null lewat default parameter. Kenapa ditaruh di
complete() yang dipakai bersama (bukan bikin fungsi completeChat() terpisah): supaya
tiap backend cukup override SATU fungsi complete() seperti sebelumnya, bukan dua.
```

**`override suspend fun enrichMindMap(structure: String, maxLinks: Int): String =`**

```text
Dipakai tombol "Lengkapi dengan AI" — struktur mind map SUDAH final (dari algoritma/AI/edit pengguna), AI hanya
diminta melengkapi metadata: kategori, urutan, hubungan, dan cross-link (lihat AiPrompts.enrichMindMap).
Label & hierarki di sisi Kotlin tetap sumber kebenaran; hasil digabung per id di MindMapOps.enrich.
```

**`override suspend fun textAction(action: String, text: String): String {`**

```text
Aksi AI di teks terpilih (dipakai NotebookEditor) — rewrite/expand/shorten/
improve/tone butuh teks yang diseleksi, continue melanjutkan dari teks
sebelum kursor. Balasan diminta polos (tanpa markdown/tanda kutip) karena
hasilnya langsung menggantikan/menyisip ke posisi teks di editor.
```

**`const val DEFAULT_MAX_TOKENS = 1500`**

```text
sama dengan bawaan call() di kedua backend
Mind map adaptif bisa jauh lebih dalam dari 3 tingkat lama — dan kalau tetap terpotong,
MindMapCodec.repairTruncated menyelamatkan bagian yang sudah lengkap. [UBAH, 4 Nov]
6000→8000 — batas MAX_ALLOWED_TOKENS server di ai-proxy/index.ts, gak bisa lebih
tinggi lagi dari ini. Keputusan William: mind map paling sering kepotong di tengah
dibanding fitur lain karena strukturnya paling kompleks/dalam.
```

**`class AiEngine(private val context: Context, private val auth: AuthSession) :`**

```text
Orkestrator AI. Default (bukan BYOK): SEMUA panggilan lewat edge function `ai-proxy` di
Supabase — key provider bawaan disimpan sebagai secrets di server (dulu di
BuildConfig/local.properties, ke-bundle plain-text di APK & bisa diekstrak lewat decompile;
lihat diskusi keamanan 18 Sep). Edge function-nya sendiri yang memilih provider, mengurutkan
fallback, dan merotasi key di server (daftar & urutannya ada di ai-proxy/index.ts, BUKAN di
Kotlin); dari sisi Kotlin, jalur default cukup 1 panggilan ke defaultBackend() (lihat
AiProxyClient.callEdgeProxy/embed) — nggak ada chain provider di sini.
[UPDATE, 27 Nov — audit penamaan] Sebelumnya KDoc ini menyebut "Gemini→Groq→Cerebras"; itu
sudah usang sejak ai-proxy diperluas ke banyak provider (lihat claude/keputusan-implementasi-ai-proxy-04nov2026.md).
Kalau user mengaktifkan Fitur Lanjutan lalu mengisi provider + key sendiri di Settings >
Fitur Lanjutan > Konfigurasi API, SEMUA panggilan AI tetap
LANGSUNG ke provider aslinya (BYOK = kendali penuh di tangan user, termasuk provider
"Lainnya (custom)" buat endpoint OpenAI-compatible apa pun yang nggak ada di daftar bawaan)
— nggak lewat edge function sama sekali, karena toh udah key milik user sendiri.
```

**`private val settingsStore = AiSettingsStore(context)`**

```text
[PECAH, 21 Nov — Kelompok A audit SOLID] Preferensi AI (saklar Fitur Lanjutan, konfigurasi
BYOK, level thinking Diskusi) SUDAH PINDAH ke kelas terpisah AiSettingsStore (file baru
network/AiSettingsStore.kt) — SRP: kelas ini (AiEngine) sekarang fokus ke ORKESTRASI
pemanggilan AI (pilih backend, fallback, streaming), bukan lagi juga megang detail baca/
tulis SharedPreferences. Properti/fungsi publik di bawah (`advancedEnabled`,
`savedCustomConfig()`, `saveCustomConfig(...)`, `clearCustomConfig()`,
`chatThinkingLevel`) TETAP ADA dengan nama & signature PERSIS SAMA — cuma didelegasikan ke
`settingsStore` di bawah — jadi SettingsScreen.kt/AppViewModel.kt (pemanggil lewat
`vm.ai.xxx`) TIDAK PERLU diubah SAMA SEKALI. Isi logic yang dipindah DISALIN APA ADANYA ke
AiSettingsStore, nol ubahan perilaku. [TIDAK DIUJI DI COMPILER] sama kayak seluruh ronde
Kelompok A — lihat CHANGELOG.
```

**`private val GROQ_MODELS = listOf("openai/gpt-oss-120b", "openai/gpt-oss-20b")`**

```text
--- Model default per provider bawaan. Kalau provider ganti/hentikan model,
cukup ubah daftar ini — nggak perlu ubah logic di tempat lain. ---
llama-3.3-70b-versatile & llama-3.1-8b-instant di-deprecate Groq per 17 Juni 2026
(khusus tier gratis/developer) — diganti ke rekomendasi resmi mereka.
```

**`override var advancedEnabled: Boolean`**

```text
--- Fitur Lanjutan (saklar induk) — delegasi ke AiSettingsStore, lihat catatan di atas. ---
```

**`fun customConfig(): AiCustomConfig? = if (settingsStore.advancedEnabled) settingsStore.sav`**

```text
Konfigurasi API yang SEDANG berlaku: ada hanya kalau Fitur Lanjutan aktif DAN ada konfigurasi tersimpan.
```

**`override fun savedCustomConfig(): AiCustomConfig? = settingsStore.savedCustomConfig()`**

```text
--- Konfigurasi lanjutan (BYOK) — delegasi ke AiSettingsStore, lihat catatan di atas. ---
Konfigurasi tersimpan APA ADANYA, terlepas dari saklar Fitur Lanjutan (dipakai buat mengisi form di Settings).
```

**`override var chatThinkingLevel: String?`**

```text
--- Level thinking Diskusi — delegasi ke AiSettingsStore, lihat catatan di atas. ---
```

**`override var jinaApiKey: String`**

```text
--- API key Jina Reader (Impor dari URL) — delegasi ke AiSettingsStore. ---
```

**`private val proxyClient by lazy { AiProxyClient(context, auth) }`**

```text
[PECAH, 27 Nov — langkah 2 audit penamaan; UBAH 29 Nov — v2.2.71] Jalur default SELALU
ai-proxy (AiProxyClient). Dulu ada jalur kedua `legacyGemini` (langsung ke Gemini kalau pref
lama `gemini_api_key` terisi) — itu yang bikin saklar Fitur Lanjutan mati tapi app tetap
memakai key pribadi. Sekarang key pribadi HANYA dipakai lewat customConfig() (saklar aktif).
Lazy & dipertahankan (bukan dibuat ulang per panggilan).
```

**`private suspend fun <T> run(block: suspend (AiBackend) -> T): T {`**

```text
[UBAH] Dulu di sini ada chain 3 provider (coba Gemini, gagal lanjut Groq, gagal lanjut
Cerebras — lihat riwayat file ini kalau perlu bandingin). Rantai itu SEKARANG PINDAH ke
DALAM edge function `ai-proxy` (server yang nyoba 3-3-nya sebelum nyerah), jadi di sini
cukup 1 panggilan ke defaultBackend() — ai-proxy kalau nggak ada BYOK key aktif (lihat
AiProxyClient). Exception dari backend default
(termasuk CancellationException kalau user pindah layar di tengah request) tinggal
nembus ke atas apa adanya — nggak ada lagi "provider lain" buat dicoba di sini.
```

**`override suspend fun chat(history: List<Pair<String, String>>, ctx: String?, userName: Str`**

```text
[UBAH, 13 Nov] Signature publik SENGAJA TETAP 2 parameter (tidak minta pemanggil nambah
argumen) — chatThinkingLevel disuntik dari sini (AiEngine sendiri yang nyimpennya),
bukan dioper eksplisit tiap kali oleh AppViewModel. Nggak ada pemanggil chat() lain yang
perlu diubah.
```

**`override fun chatStream(history: List<Pair<String, String>>, ctx: String?, userName: Strin`**

```text
[BARU, 14-15 Nov — streaming native Diskusi, lihat project doc
audit-rencana-streaming-checkpoint-14nov2026.md] Jalur BARU, TERPISAH dari chat() di atas
(tidak menggantikan/menghapusnya) — hanya dipakai AppViewModel.sendChat() versi streaming.
SCOPE (dikonfirmasi William 14 Nov, lihat project doc §6.1): HANYA jalur default
(shared-key/ai-proxy, lewat proxyClient). BYOK (Gemini/Groq/Cerebras/
Custom) TIDAK dapat streaming/checkpoint pada versi ini — cabang customConfig() di bawah
membungkus chat() LAMA (satu balasan utuh, TIDAK diubah sama sekali) jadi Flow berisi
Delta+Done satu-kali-pancar, PERSIS kelakuan sebelum fitur ini ada, cuma lewat tipe Flow
yang sama — supaya AppViewModel TIDAK PERLU tahu/cek apakah jawaban yang sedang diproses
itu streaming asli atau BYOK yang "dipalsukan" jadi streaming sekali-pancar. thinkingLevel
tetap disuntik dari chatThinkingLevel (BUKAN null) supaya perilaku BYOK 100% identik
dengan memanggil chat() lama — tidak ada regresi apa pun buat pengguna BYOK dari fitur ini.
```

**`val system = AiPrompts.chatSystem(ctx, userName)`**

```text
1500 = PromptedAiBackend.DEFAULT_MAX_TOKENS di bawah (private di companion object-nya,
tidak bisa direferensi langsung dari sini) — HARUS disamakan manual kalau nilai itu
pernah diubah di sana.
```

**`override suspend fun embed(texts: List<String>, taskType: String): List<List<Float>> {`**

```text
[BARU] Embedding buat RAG (Diskusi grounded) — SENGAJA gak lewat run{}/rantai fallback
provider kayak method lain di atas: cuma Gemini yang punya kemampuan embedding di app
ini (Groq/Cerebras/Custom BYOK gak dijamin punya endpoint embedding yang kompatibel).
[UBAH, 29 Nov — v2.2.71] Aturannya sekarang satu: Fitur Lanjutan AKTIF + provider Gemini →
langsung ke Gemini pakai key user; selain itu (saklar mati, atau provider lain) → ai-proxy.
Dulu penentunya pref lama `gemini_api_key`, bukan saklar. Kalau gagal, exception dilempar
apa adanya — pemanggil (ViewModel) menangkap & DIAMKAN (RAG cuma tidak aktif, fitur lain
tetap jalan).
[UBAH, 14 Des — v2.2.130, audit keamanan N-1] Dulu SEMUA penyedia kunci sendiri selain Gemini jatuh ke ai-proxy (dan
Gemini bawaan), sehingga pengguna Groq/Cerebras/Custom yang sudah masuk tetap mengirim isi Materinya ke server tanpa
sadar. Kini penentunya `embeddingRoute` (EmbeddingRoute.kt): kunci sendiri non-Gemini → daftar KOSONG, tanpa panggilan
jaringan apa pun. Pemanggil sudah menangani daftar kosong: reindexMaterial berhenti diam-diam (indeks lama tidak
disentuh) dan buildRagContext kembali ke ringkasan bab.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/AiErrors.kt

**`enum class AiFailure {`**

```text
Lapisan mana yang gagal saat memanggil AI. Dulu hampir semua kegagalan berujung pesan generik
("AI tidak merespons") atau exception mentah dari parser JSON, sehingga mustahil membedakan
"koneksi internet bermasalah" dari "server/API-nya yang menolak". Sekarang setiap kegagalan
membawa penyebabnya (lihat [AiException.failure]) dan pesannya langsung menyebut lapisan yang gagal.
```

**`NETWORK,`**

```text
belum ada respons HTTP sama sekali (DNS gagal, timeout, TLS, offline) atau jaringan mengalihkan permintaan
```

**`CONFIG,`**

```text
aplikasi sendiri belum punya alamat/kunci yang dibutuhkan
```

**`AUTH,`**

```text
kunci/kredensial ditolak (HTTP 401/403)
[BARU, 27 Okt] Dulu "belum login" ikut numpang AUTH di atas (sama-sama 401). Sekarang
dipisah: ini KHUSUS kasus jalur ai-proxy (bukan BYOK) dicoba padahal belum ada sesi
Supabase Auth aktif sama sekali — dicek di KLIEN (AiProxyClient.buildRequest) SEBELUM request
dikirim, jadi gagalnya cepat & pesannya bisa langsung nyebut solusinya (login / pakai BYOK),
beda dari AUTH yang baru ketahuan SETELAH server menolak (kredensial ada tapi ditolak).
```

**`MODEL,`**

```text
model tidak ditemukan / sudah dihentikan (HTTP 404)
```

**`QUOTA,`**

```text
rate limit / kuota habis (HTTP 429) — termasuk kuota harian akun/device/provider yang RKR tetapkan sendiri
```

**`SERVER,`**

```text
penyedia AI atau function proxy membalas error (4xx lain / 5xx / pesan error dari function)
```

**`RESPONSE`**

```text
server membalas sukses, tapi isinya tidak bisa dipakai
```

**`class AiException(val failure: AiFailure, message: String) : Exception(message)`**

```text
Exception AI yang membawa [failure]. Turunan Exception biasa, jadi `catch (e: Exception)` di
ViewModel tetap jalan dan `e.message` tetap berupa pesan siap-tampil.
```

**`fun network(e: IOException, target: String): AiException = AiException(`**

```text
Kegagalan level jaringan (belum ada respons HTTP). [target] = nama yang dilihat pengguna, mis. "Groq" atau "AI".
```

**`fun http(code: Int, target: String, detail: String? = null): AiException {`**

```text
Status HTTP non-sukses dari [target] yang tidak punya penanganan khusus.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/AiPrompts.kt

**`object AiPrompts {`**

```text
Prompt & instruksi sistem yang dipakai bersama oleh SEMUA backend AI (Gemini, Groq,
Cerebras, custom). Disatukan di sini supaya hasilnya — terutama bentuk JSON mind map
dan flashcard yang di-parse balik di AppViewModel — tetap konsisten nggak peduli
provider mana yang lagi aktif. Isi persis sama dengan prompt asli di GeminiService lama (kini AiProxyClient/GeminiDirectBackend).
```

**`const val TEXT_ACTION_MAX_CHARS = 10000`**

```text
Panjang maksimal teks dalam SATU permintaan aksi AI editor (Lanjutkan, Tulis Ulang, dst). Editor memecah teks yang
lebih panjang menjadi beberapa permintaan sepanjang angka ini (lihat AiTextChunker), jadi tidak ada bagian yang
diam-diam terpotong lalu tertimpa. [UBAH, 21 Des — v2.2.144] 3000 → 10000.
```

**`private const val FAITHFUL_RULES = "Pertahankan SEMUA informasi, angka, tanggal, nama, ist`**

```text
Aturan kesetiaan untuk aksi yang menulis ulang teks. Dipakai bersama oleh rewrite/improve/tone.
```

**`const val TEXT_ACTION_LONG_CHARS = 3000`**

```text
[BARU, 21 Des — v2.2.146] Teks aksi editor yang lebih panjang dari ini dikirim sebagai fitur "textActionLong"
(server memilih model yang lebih kuat); yang pendek tetap "textAction" (cepat, hemat kuota).
```

**`fun textActionFeature(action: String, text: String): String =`**

```text
Nama fitur ai-proxy untuk satu aksi teks editor. "continue" selalu pendek (jawabannya satu-dua paragraf).
```

**`private val MARKDOWN_RULES = """`**

```text
── Aturan format markdown SPESIFIK app ini — dipisah jadi konstanta sendiri biar bisa
dipakai bareng di SYSTEM (summarize/chat) MAUPUN textAction (tombol Lanjutkan/Perluas/
dkk di toolbar), yang sebelumnya masing-masing punya system prompt SENDIRI-SENDIRI dan
textAction gak nyebut aturan markdown SAMA SEKALI — makanya hasilnya suka pakai "###"
(H3, gak didukung toolbar) atau sintaks lain yang gak match kemampuan editor beneran.
Isi di bawah ini DISESUAIN PERSIS ke apa yang parser editor Companion dukung (bukan
markdown umum) — kalau editor-nya berubah kemampuan, ini yang perlu diupdate bareng. ──
```

**`fun summarize(text: String) = "Rangkum materi berikut dengan format Markdown terstruktur:\`**

```text
[UBAH, 22 Des — v2.2.147] Materi yang lebih panjang dari SUMMARY_INPUT_CHARS dipadatkan merata (TextCondenser) alih-alih
dikirim utuh; sebelumnya bab 55 ribu karakter ikut semuanya dan sering gagal/terpotong di model cadangan.
```

**`const val SUMMARY_INPUT_CHARS = 20_000`**

```text
Jatah karakter materi untuk Ringkasan. Bisa disetel ulang bila ada bukti nyata dari log.
```

**`const val CHAT_CONTEXT_MAX_CHARS = 6000`**

```text
[UBAH, 22 Des — temuan audit SEDANG T3 "audit-menyeluruh-21des2026.md": konteks Diskusi
ditelusuri ulang ke DiskusiController.buildRagContext()/sendChat() — RAG mengambil sampai
5 kutipan @ CHUNK_TARGET_SIZE=900 karakter (rag/ChunkRetrieval.kt) = sampai ~4500 karakter,
lalu DIGABUNG dengan fallbackCtx (ringkasan bab) kalau ada. ctx.take(600) SEBELUMNYA
memotong gabungan itu jadi 600 karakter PERTAMA SAJA — dalam praktiknya cuma kebagian
potongan awal kutipan RAG yang PERTAMA, 4 dari 5 hasil pencarian RAG (dan fallback-nya)
TERBUANG diam-diam sebelum sempat sampai ke AI. Bukan bug RAG/retrieval-nya (sudah benar
sejak perbaikan 11 Nov), tapi jatah pemotongan di sini yang ketinggalan — kemungkinan besar
dari sebelum RAG ada, saat ctx cuma ringkasan bab pendek. Dinaikkan ke
CHAT_CONTEXT_MAX_CHARS supaya cukup menampung seluruh hasil RAG. BELUM DIUJI dengan
percakapan nyata di perangkat — angka 6000 pilihan konservatif (disamakan AI_CONTINUE_CONTEXT_CHARS/
flashcards di berkas ini), bukan hasil pengukuran kualitas jawaban nyata.
```

**`fun chatSystem(ctx: String?, userName: String? = null): String {`**

```text
[UBAH, 6 Des — v2.2.111] `userName` (nama depan pengguna yang sudah masuk, opsional) ditambahkan sebagai catatan
pribadi: AI boleh memakainya bila wajar, tidak wajib. Nama dirapikan lagi di sini (satu baris, paling banyak 40
karakter) karena nilainya berasal dari server dan masuk ke prompt.
```

**`private val VOCAB_TEXT: String get() = MindMapCategories.VOCABULARY.joinToString(", ")`**

```text
Kosakata kategori & hubungan diambil dari MindMapCategories — satu sumber untuk prompt, pemilih kategori, dan warna.
```

**`fun mindMap(text: String) = """`**

```text
[DITULIS ULANG sesuai dokumen spek "Mind Map Generation — Adaptive Knowledge Structure"] Dulu prompt ini memaksa 3 tingkat
(root → branch → children) dan 5 kategori tetap. Sekarang AI diminta membangun STRUKTUR PENGETAHUAN materi: kedalaman &
jumlah cabang adaptif (tanpa angka tetap), kriteria kapan sebuah node diperdalam/dihentikan, tanpa kedalaman palsu/terlalu
datar/terlalu dalam, pengelompokan menurut makna, kategori dari kosakata (bukan template), urutan untuk proses, rumus,
studi kasus, linking phrase spesifik, pemeriksaan kedua khusus cross-link, KESETIAAN KE SUMBER (tidak mengarang), dan
pemeriksaan akhir. Setiap node membawa id pendek ("n0", "n1", …) hanya supaya cross-link bisa menunjuknya; id itu diganti
UUID saat dibaca (MindMapCodec.decodeAi). Aturan yang bisa ditegakkan tanpa AI (node berulang digabung, label hubungan
generik dikosongkan) dijaga lagi di MindMapOps.sanitize / MindMapCategories.cleanRelation.
```

**`fun enrichMindMap(structure: String, maxLinks: Int) = """`**

```text
Tombol "Lengkapi dengan AI": struktur (label & hierarki) sudah FINAL di sisi Kotlin — dari algoritma, AI, atau hasil edit
pengguna — dan AI hanya melengkapi METADATA: kategori, urutan, hubungan, dan cross-link, tanpa mengarang. Hasil digabung
lewat id (bukan indeks) di MindMapOps.enrich, jadi tidak ada risiko salah pasang kalau urutan balasan berbeda.
```

**`fun textAction(action: String, text: String): Triple<String, String, Int> {`**

```text
Return: prompt ke user + instruksi sistem + budget maxTokens (dipisah karena tiap backend
beda cara nyisipin system prompt & parameter call-nya). maxTokens SENGAJA disatuin di sini
(bukan di-hardcode masing-masing di AiProxyClient/GeminiDirectBackend/OpenAiCompatibleService) — pelajaran
yang sama kayak kenapa MARKDOWN_RULES disatuin: dulu tiap backend punya aturan/parameter
sendiri-sendiri yang gampang saling gak sinkron.
```

**`"rewrite" -> "Tulis ulang teks berikut supaya lebih jelas dan enak dibaca. Panjang hasil H`**

```text
[UBAH, 21 Des — v2.2.146] Uji nyata (artikel Wikipedia 18.500 karakter mentah, 2 bagian): hasil "Tulis Ulang"
menyusut ke 4.300 karakter, SEMUA angka hilang ("0-Dimensional" jadi "-Dimensional"), daftar pustaka hilang, dan
muncul judul serta "Kesimpulan" karangan model. Penyebabnya gabungan: instruksi lama terlalu longgar, aturan heading
di MARKDOWN_RULES (dibuat untuk ringkasan) ikut mendorong judul baru, dan model kecil tergoda meringkas.
```

**`"structureCleanup" -> "Rapikan STRUKTUR teks hasil ekstraksi halaman web berikut, TANPA me`**

```text
[BARU] Dipakai AppViewModel.importFromUrl() — rapiin STRUKTUR hasil ekstraksi Jina
Reader doang, BUKAN ringkasan/parafrase. Instruksinya SENGAJA dibatasi ke DUA hal
konkret (nomor/sub-nomor, tabel) dan eksplisit melarang perubahan isi, biar hasil
impor URL tetap presisi ke sumber aslinya — bukan versi "ditulis ulang AI".
```

**`val limit = if (action == "structureCleanup") 12000 else TEXT_ACTION_MAX_CHARS`**

```text
structureCleanup beroperasi di HASIL IMPOR UTUH (bisa satu artikel penuh) — beda dari
action lain di atas yang beroperasi di potongan teks yang diseleksi user lewat toolbar
editor (editor memecah per bagian sepanjang TEXT_ACTION_MAX_CHARS). Kalau dipaksa pakai limit yang
sama, artikel panjang bakal keptotong SEBELUM sempat dirapikan — bertentangan langsung
sama permintaan "jangan banyak ubah detail" (detail ilang duluan kalau separuh dokumen
gak pernah kelihat AI). 12000 dipilih lebih longgar dari baseline 6000 (mindMap/
flashcards) karena tugas ini FULL-FIDELITY (bukan meringkas), jadi makin banyak yang
"dilihat" AI makin presisi hasilnya — tapi tetap dibatasi (bukan tanpa batas) buat jaga
durasi request & kuota API key tetap wajar.
```

**`val headingNote = if (action == "structureCleanup") "" else`**

```text
[UBAH, 21 Des — v2.2.146] Aksi editor bukan ringkasan: aturan heading di MARKDOWN_RULES (heading berjenjang) tidak boleh
menyuruh model menambah judul ke teks yang tidak punya judul. structureCleanup sengaja tetap memakai aturan lengkap.
```

**`val maxTokens = if (action == "structureCleanup") 8000 else 6000`**

```text
[FIX NYATA] SEBELUMNYA maxTokens buat SEMUA action di-hardcode 2000 di kedua backend
(AiProxyClient/GeminiDirectBackend & OpenAiCompatibleService), gak berubah pas structureCleanup ditambah.
Padahal structureCleanup HARUS ngebalikin isi HAMPIR SEPANJANG input (instruksinya
eksplisit "jangan hapus isi", beda dari continue/shorten/dkk yang emang boleh lebih
pendek dari input) — buat dokumen hasil impor yang lumayan panjang, 2000 token gak
cukup, balasan AI-nya kepotong DI TENGAH KALIMAT sebelum sempat nyelesein. Ini PERSIS
gejala yang dilaporin: hasil impor kepotong "...dik" di tengah kata. 8000 dipilih biar
ada headroom yang cukup lebar di atas limit input 12000 char (~3-4 karakter per token
buat teks Indonesia, jadi 12000 char kira-kira butuh ~3000-4000 token buat direproduksi
utuh + tambahan karakter dari sintaks nomor/tabel yang ditambahkan).
[UBAH, 21 Des — v2.2.144] Aksi editor non-structureCleanup 2000 → 6000: teks sampai 10000 karakter
(~3000 token) yang ditulis ulang atau diperluas butuh ruang jawaban lebih besar dari 2000 token,
kalau tidak hasilnya terpotong di tengah kalimat. Ini hanya batas atas; jawaban pendek (Lanjutkan) tetap pendek.
```

**`fun flashcards(text: String) = "Buat 5 flashcard yang menyebar mencakup keseluruhan materi`**

```text
Truncation SEBELUMNYA 800 char — jauh lebih kecil dari mindMap() (6000) padahal butuh
"melihat" materi yang sama, dan gak ada alasan token/budget di baliknya (maxOutputTokens/
max_tokens ngatur panjang JAWABAN, bukan input). Akibatnya materi >800 karakter (hampir
selalu, buat materi belajar beneran) bikin flashcard cuma nyerap bagian AWAL doang, 5
pertanyaan numpuk di situ-situ aja. Disamain ke 6000 kayak mindMap(), yang sama-sama butuh
nyakup SELURUH materi biar 5 flashcard-nya nyebar, bukan cuma dari paragraf pembuka.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/AiProxyClient.kt

**`// ── [BARU] DTO buat manggil edge function 'ai-proxy' (proxy Supabase yang megang key`**

```text
[PECAH, 27 Nov — langkah 2 audit penamaan] File ini HASIL pemecahan network/GeminiService.kt:
semua yang berhubungan dengan edge function `ai-proxy` (DTO, HTTP, SSE streaming, embed,
statistik pemakaian, deviceId) pindah ke sini TANPA ubahan perilaku. Jalur langsung-ke-Gemini
(BYOK) pindah ke GeminiDirectBackend.kt. Nama DTO dan nama field-nya TIDAK diubah — itu kontrak
JSON dengan server (dicocokkan ulang ke source ai-proxy v56 yang live, 27 Nov).
```

**`@Serializable data class EdgeChatMsg(val role: String, val content: String)`**

```text
── [BARU] DTO buat manggil edge function `ai-proxy` (proxy Supabase yang megang key
Gemini/Groq/Cerebras bawaan di server) — dipakai HANYA kalau nggak ada key BYOK aktif
(tidak ada key BYOK aktif). Bentuknya SENGAJA polos (role+content, bukan role+parts kayak GContent)
karena ini kontrak sendiri dgn ai-proxy, bukan format asli Gemini.
[FIX] `action` TIDAK BOLEH punya nilai default di sini: Json{} di file ini memakai encodeDefaults=false,
jadi field yang nilainya sama dengan default Kotlin-nya (mis. "chat"/"embed") DIAM-DIAM tidak ikut
terkirim — persis pola bug NOT NULL di SyncModels (lihat technical-principles). Sekarang wajib
diisi eksplisit di tempat pemanggilan. ──
```

**`@Serializable data class EdgeChatReq(val action: String, val system: String, val messages:`**

```text
[UBAH, 25 Okt] `feature` BARU — nama fitur pemanggil (lihat komentar lengkap di
PromptedAiBackend.complete di AiEngine.kt), dipakai ai-proxy buat milih urutan provider
per fitur (mind map vs lainnya). TIDAK dikasih default, sama kayak `action` di atas —
alasan sama: encodeDefaults=false bikin field bernilai-default diam-diam gak ikut terkirim.
[UBAH, 26 Okt] `deviceId` BARU — ID acak per-instalasi (lihat deviceId() di bawah), dipakai
ai-proxy buat (1) nyatet statistik pemakaian per provider, (2) batas harian per device biar
endpoint nggak bisa dihabisin dari luar app kalau URL+anon key ketauan orang lain (lihat
komentar lengkap soal ini di ai-proxy/index.ts — bukan tembok sempurna, cuma nutup kasus
paling umum). TIDAK dikasih default juga, sama alasan di atas — meski praktiknya UUID random
nggak pernah kebetulan sama dengan default manapun, konsisten aja biar nggak ambigu.
[BARU, 13 Nov — permintaan William: pilih level thinking Gemini di Diskusi] `thinkingLevel`
BARU, NULLABLE dengan default null — BEDA dari `action`/`feature`/`deviceId` di atas (yang
SENGAJA tidak dikasih default karena encodeDefaults=false bikin nilai-sama-dengan-default
diam-diam gak ikut terkirim): di sini defaultnya MEMANG null, dan null MEMANG seharusnya
tidak ikut terkirim (fitur selain chat, atau chat tanpa level dipilih user, tetap kirim
body yang sama persis seperti sebelum field ini ada) — jadi TIDAK kena bug yang sama.
PENTING: field ini SAAT INI diteruskan apa adanya ke ai-proxy tapi BELUM dibaca/diteruskan
oleh index.ts ke Gemini sama sekali (dicek langsung ke source server, 13 Nov) — jadi utk
jalur bawaan (non-BYOK), mengisi field ini belum ada efeknya ke respons AI sampai server
diupdate. Lihat claude/keputusan-implementasi-ai-proxy-04nov2026.md §16 buat spek patch
server yang persis dibutuhkan.
[BARU, 14-15 Nov — streaming native Diskusi, lihat project doc
audit-rencana-streaming-checkpoint-14nov2026.md] `stream` BARU, default false — SAMA POLA
dengan `thinkingLevel` di atas (BUKAN seperti `action`/`feature`/`deviceId`): defaultnya
MEMANG false, dan false MEMANG seharusnya tidak ikut terkirim (encodeDefaults=false), supaya
permintaan non-chat ATAU chat yang (nanti) sengaja tidak streaming kirim body BYTE-PER-BYTE
SAMA seperti sebelum field ini ada. Field ini HANYA pernah di-set true lewat
AiProxyClient.chatStream (dipanggil chatStream, HANYA dari jalur chat non-BYOK —
lihat AiEngine.chatStream). 7 fitur AI lain tetap lewat callEdgeProxy() lama, stream selalu
default false/tidak terkirim.
```

**`@Serializable data class AiQuota(val count: Int = 0, val cap: Int = 0) {`**

```text
Balasan action "stats" ai-proxy; hanya bagian yang dipakai halaman Penggunaan AI.
```

**`class AiProxyClient(`**

```text
Klien edge function `ai-proxy` (Supabase) — jalur DEFAULT aplikasi (tanpa API key milik user).
Server yang memilih provider (10 provider, urutan per fitur) dan memegang semua key; klien cuma
mengirim 1 request. Wajib login (token sesi user di header Authorization).
TIDAK tahu apa-apa soal API key BYOK atau Gemini langsung — keputusan "pakai proxy atau
langsung" ada di AiEngine (defaultBackend), bukan di sini (dulu tersebar di dalam GeminiService:
call()/embed()/chatStream() mengecek currentKey() sendiri).
```

**`private val auth: AuthSession,`**

```text
[UBAH, 4 Des — audit SOLID DIP, langkah 5] Sesi login disuntik lewat antarmuka, bukan membaca object SupabaseAuthManager.
```

**`private val client: OkHttpClient = HttpClients.ai`**

```text
[UBAH, 30 Nov — audit SOLID DIP] Klien HTTP disuntik lewat konstruktor (default: HttpClients.ai).
```

**`private fun deviceId(): String {`**

```text
[BARU, 26 Okt] ID acak dibikin SEKALI pas pertama app ini manggil ai-proxy, disimpan lokal,
dipakai terus selanjutnya — cuma penanda "ini instalasi yang sama" buat ai-proxy ngitung
pemakaian per device. Reset otomatis kalau app di-uninstall/install ulang (SharedPreferences
ikut kehapus) — itu cukup buat tujuannya, nggak perlu lebih permanen dari itu.
[UBAH, 27 Okt] SEJAK ai-proxy wajib login, device_id ini TURUN jadi sinyal TAMBAHAN doang
— identitas SEBENARNYA sekarang dari user_id hasil verifikasi token di server (lihat
buildRequest() & ai-proxy/index.ts), bukan dari ID lokal kayak gini yang gampang ke-reset.
[27 Nov] Nama pref ("app_prefs") dan kuncinya ("ai_device_id") SENGAJA tidak diubah supaya ID
instalasi yang sudah terkirim ke server tetap sama.
```

**`suspend fun usage(): AiUsage {`**

```text
Pemakaian AI bawaan hari ini. Tidak memakai kuota. Melempar [AiException] bila belum masuk atau gagal.
```

**`private fun supabaseBaseUrl(raw: String = BuildConfig.SUPABASE_URL): String = supabaseBase`**

```text
── Jalur default (bukan BYOK): edge function `ai-proxy` di Supabase ──────────────────────────
Key provider bawaan cuma ada di secrets server (nggak pernah nyampe ke APK), dan rantai
provider dijalankan server — dari sisi Kotlin cukup 1 kali panggil.
[FIX 29 Sep] Versi sebelumnya bikin kegagalan mustahil dibaca:
1. Status HTTP tidak pernah dicek. Balasan gateway Supabase ({"code":401,"message":"Invalid JWT"}
dst.) di-decode ke EdgeChatResp; semua field-nya null (ignoreUnknownKeys) dan yang tampil
cuma "AI tidak merespons" — apa pun penyebabnya.
2. Balasan non-JSON (halaman HTML dari WiFi publik/ISP) melempar SerializationException mentah.
3. `action` di request punya nilai default + encodeDefaults=false → "chat"/"embed" tidak pernah
ikut terkirim (lihat komentar DTO di atas). Sekarang selalu eksplisit.
4. Kunci Supabase jenis baru (sb_publishable_...) BUKAN JWT. [SUDAH TIDAK BERLAKU, 27 Okt]
Sejak ai-proxy wajib login, Authorization SELALU token sesi user, dan verify_jwt platform
dinyalakan sebagai lapisan tambahan. Poin ini dibiarkan sebagai riwayat.
[FIX 30 Sep] Alamat Supabase dirapikan sebelum dipakai. Penyebab nyata yang ketemu lewat tes
koneksi sementara (fiturnya sudah dihapus lagi): SUPABASE_URL di build tertulis "https://https://xxxx.supabase.co"
(skema dobel). Login/sinkron tetap jalan karena supabase-kt mengambil bagian setelah skema
TERAKHIR dan menambah "https://" sendiri, sedangkan jalur AI memakai OkHttp yang menolak
alamat seperti itu — jadi hanya AI yang gagal, tanpa tanda apa pun di bagian lain aplikasi.
Sekarang jalur AI memakai aturan yang sama: ambil bagian setelah skema terakhir, lalu pasang
satu skema (http:// hanya kalau itu satu-satunya skema yang tertulis, mis. Supabase lokal).
Alamat tanpa skema, spasi, tanda kutip, garis miring terbalik (sisa salah-ketik di
local.properties), dan "/" di ujung juga dirapikan.
```

**`private suspend fun edgePost(payload: String): Pair<Int, String> = withContext(Dispatchers`**

```text
Kirim [payload] ke ai-proxy; kembalikan (status HTTP, isi respons) APA ADANYA — penafsirannya di pemanggil.
[UBAH, 27 Okt — keputusan William "wajib login semua" buat jalur ai-proxy, lihat planning
lengkap di percakapan 26-27 Okt & CHANGELOG] Dulu header Authorization isinya anon/publishable
key SENDIRI (dan cuma kekirim kalau kebetulan bentuknya JWT, yang buat proyek ini TIDAK
PERNAH kejadian — publishable key baru BUKAN JWT). Sekarang Authorization WAJIB berisi token
SESI USER yang login (dari SupabaseAuthManager, bukan key aplikasi) — itu satu-satunya cara
ai-proxy bisa tau SIAPA yang manggil buat nerapin kuota per akun, bukan cuma per device yang
gampang direset. Dicek di SINI (klien) dulu SEBELUM request dikirim — murni biar gagalnya
cepat & pesannya jelas (hemat 1 round-trip jaringan buat kasus yang udah pasti bakal ditolak
server); BUKAN satu-satunya pertahanan — ai-proxy sendiri tetap wajib verifikasi ulang token
ini di server (klien yang sudah di-decompile/dimodif bisa aja lewatin cek ini), lihat
komentar di ai-proxy/index.ts. Kunci apikey (anon/publishable, identitas PROYEK Supabase)
tetap selalu dikirim seperti biasa — itu beda hal dari identitas USER di Authorization.
Jalur BYOK TIDAK PERNAH lewat sini sama sekali (AiEngine yang memilih, lihat defaultBackend()) — jadi orang yang pakai API key sendiri TETAP tidak perlu login, cuma yang makan
jatah AI gratis bawaan William yang sekarang wajib.
```

**`private fun buildRequest(payload: String): Request {`**

```text
[BARU, 27 Nov] Satu-satunya tempat yang membangun Request ke ai-proxy: cek konfigurasi, cek
login, lalu pasang header. Dulu logika + teks pesan ini ditulis DUA kali (edgePost() dan
callEdgeProxyStream(), yang sengaja disalin) — sekarang keduanya memanggil fungsi ini, jadi
pesan error tidak bisa lagi berbeda diam-diam. Melempar [AiException]; pemanggil yang
berbasis callbackFlow menangkapnya lalu close(e), pemanggil biasa membiarkannya naik.
```

**`private fun edgeMessage(body: String): String? {`**

```text
Ambil pesan error dari semua bentuk balasan: {"error":"..."} (ai-proxy), {"error":{"message":"..."}}, {"message":"..."} / {"msg":"..."} (gateway Supabase).
```

**`private fun edgeFailure(code: Int, body: String): AiException {`**

```text
Ubah balasan yang BUKAN hasil sukses jadi AiException yang menyebut lapisan penyebabnya.
```

**`!isJson && code in 500..599 -> AiException(AiFailure.SERVER, "Server AI sedang mengalami g`**

```text
Bukan JSON + status 5xx = gateway/server yang sedang bermasalah (halaman error HTML). Bukan JSON
+ status lain (mis. 200/403 berisi HTML) = jaringan yang mengalihkan/memblokir permintaan
(WiFi publik dengan halaman login, pemblokiran ISP).
```

**`code == 401 || code == 403 -> AiException(AiFailure.AUTH, msg?.take(200) ?: "Akses ke serv`**

```text
[UBAH, 27 Okt] 401 sekarang paling sering berarti sesi login habis/tidak valid
(ai-proxy wajib login buat jalur ai-proxy, lihat edgePost() di atas) — pesan dari
server (msg) sudah ditulis supaya siap tampil apa adanya, jadi dipakai langsung
kalau ada (bukan dibungkus "akses ditolak" generik yang kurang jelas buat user).
```

**`code == 429 -> AiException(AiFailure.QUOTA, msg?.take(160) ?: "Layanan AI sedang dibatasi `**

```text
[UBAH, 26 Okt] Dulu selalu pesan generik "coba lagi dalam beberapa menit" buat SEMUA
429 — sekarang pakai pesan dari body kalau ada (mis. batas harian per device di
ai-proxy balikin pesan "coba lagi besok", beda konteks dari provider yang rate-limit
sesaat). Fallback ke pesan generik lama kalau body-nya nggak ada pesan terbaca.
```

**`override suspend fun complete(messages: List<Pair<String, String>>, sys: String, maxTokens`**

```text
Titik masuk 8 fitur AI dari [PromptedAiBackend] ke ai-proxy.
```

**`fun chatStream(`**

```text
── [BARU, 14-15 Nov — streaming native Diskusi, lihat project doc
audit-rencana-streaming-checkpoint-14nov2026.md] Jalur streaming utk fitur chat (Diskusi)
SAJA — dipanggil HANYA dari AiEngine.chatStream, HANYA kalau tidak ada BYOK aktif.
7 fitur AI lain (summarize, mindMap, dst) tetap lewat complete()/callEdgeProxy().
[UBAH, 27 Nov] Dulu ada pembungkus chatStream() yang mengecek currentKey() lalu jatuh ke
call() Gemini kalau ada key BYOK — pengecekan itu dipindah ke AiEngine (yang memutuskan
proxy vs Gemini langsung), jadi kelas ini tidak perlu tahu soal key sama sekali. ──
[BARU, 14-15 Nov] Versi streaming dari callEdgeProxy() di atas — BUKAN memanggil edgePost()
yang ada (itu baca body LENGKAP sekali jalan lewat .string(), berlawanan total dengan
tujuan streaming), tapi memakai buildRequest() yang sama lalu membaca body-nya BERTAHAP per
baris lewat BufferedSource — mengikuti kontrak event yang sama persis dengan yang dikirim
ai-proxy/streaming/handler.ts (status/delta/reset/done/error/ping, dikonfirmasi langsung
ke source live 14 Nov, lihat project doc §2/§3).
Dibangun lewat callbackFlow (bukan flow{} polos) karena OkHttp Call tidak punya bentuk
suspend bawaan utk dibatalkan SAAT SEDANG membaca body bertahap. awaitClose{call.cancel()}
di bawah adalah SATU-SATUNYA tempat Call.cancel() dipanggil di seluruh file ini, dan ini
PERSIS yang menghubungkan pembatalan Job Kotlin (AppViewModel.cancelChat) ke pembatalan
jaringan OkHttp yang SEBENARNYA — lihat project doc §7.4 soal kenapa ini penting (execute()
polos yang dipakai call()/embed() di atas TIDAK PUNYA titik henti seperti ini sama sekali,
dan dikonfirmasi lewat audit 14 Nov bahwa itu memang belum pernah ada di app ini).
Pembacaan baris blocking (readUtf8Line) sengaja dijalankan di coroutine ANAK terpisah
(launch(Dispatchers.IO)), BUKAN langsung di body callbackFlow ini — kalau langsung di sini,
awaitClose{} di baris paling akhir baru akan dieksekusi SETELAH seluruh pembacaan selesai
(withContext akan menunda, bukan berjalan bersamaan), sehingga pembatalan di tengah jalan
tidak akan pernah terdaftar tepat waktu.
```

**`}`**

```text
Baris lain (komentar SSE ":..." dst, kalau ada) sengaja diabaikan.
```

**`dispatchPendingBlock()`**

```text
jaga-jaga kalau blok terakhir tidak diakhiri baris kosong
```

**`private fun parseSseEvent(eventName: String, rawData: String): ChatStreamEvent? {`**

```text
Ubah satu blok event SSE mentah (nama event + isi data gabungan) jadi ChatStreamEvent.
null = event tidak dikenal (server lebih baru dari client) ATAU data bukan JSON object
yang valid — diabaikan dengan aman di kedua kasus, BUKAN dianggap gagal total (biar
client lama tidak pernah crash hanya karena server menambah event baru di masa depan).
```

**`"reset" -> ChatStreamEvent.Reset(`**

```text
keepText null (field ini memang belum ada di backend saat ini, dikonfirmasi audit
14 Nov) ATAU strategy apa pun selain "continue_from_checkpoint" — PEMANGGIL
(AppViewModel) yang wajib menafsirkan keepText==null sebagai restart total, BUKAN
fungsi ini — di sini cuma melaporkan apa adanya dari server.
```

**`suspend fun embed(texts: List<String>, taskType: String): List<List<Float>> {`**

```text
Embedding lewat ai-proxy (action="embed", model dipilih server). Daftar kosong = hasil kosong tanpa request.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/AiRoles.kt

**`interface AiSummarizer {`**

```text
[BARU, 2 Des — audit SOLID, DIP langkah 3] Antarmuka peran untuk `AiEngine`.
Controller di `viewmodel/` tadinya bergantung pada kelas konkret `AiEngine` (membutuhkan `Context`,
SharedPreferences, dan jaringan), sehingga tidak dapat diuji tanpa perangkat. Sekarang tiap controller
menerima hanya peran AI yang dipakainya. `AiEngine` mengimplementasikan semuanya; perilakunya TIDAK
berubah. Antarmuka `AiBackend` (satu penyedia) tidak berubah dan tetap berada di `AiEngine.kt`.
```

**`interface AiChatService {`**

```text
Diskusi: satu balasan utuh (`chat`) atau mengalir (`chatStream`), dan tingkat berpikir pilihan pengguna.
```

**`suspend fun chat(history: List<Pair<String, String>>, ctx: String?, userName: String? = nu`**

```text
[UBAH, 6 Des — v2.2.111] `userName`: nama depan pengguna yang sudah masuk (opsional), dipakai AI hanya bila wajar.
```

**`suspend fun embed(texts: List<String>, taskType: String): List<List<Float>>`**

```text
Daftar KOSONG berarti embedding tidak tersedia pada konfigurasi sekarang (kunci sendiri non-Gemini); pemanggil melewatinya.
```

**`interface AiSettings {`**

```text
Pengaturan AI milik pengguna: saklar Fitur Lanjutan, konfigurasi BYOK, dan kunci Jina.
```

**`suspend fun usage(): AiUsage`**

```text
Pemakaian kuota AI bawaan hari ini (akun dan perangkat).
```

## app/src/main/kotlin/com/ruangkerja/companion/network/AiSettingsStore.kt

**`class AiSettingsStore(context: Context) {`**

```text
[PECAH, 21 Nov — Kelompok A audit SOLID] Penyimpanan preferensi AI (saklar Fitur Lanjutan,
konfigurasi BYOK provider/key/baseUrl/model, pilihan level thinking Diskusi) — TADINYA bagian
dari AiEngine sendiri (properti `advancedEnabled`/`chatThinkingLevel` + fungsi
`savedCustomConfig`/`saveCustomConfig`/`clearCustomConfig`/`hasSavedApiConfig`), dipisah ke
kelas sendiri ini murni biar AiEngine fokus ke ORKESTRASI pemanggilan AI (pilih backend mana,
fallback, streaming, dst — lihat AiEngine.run()/chatStream()), bukan lagi juga megang detail
baca/tulis SharedPreferences (SRP). Isi/urutan logic/nama key SharedPreferences DISALIN APA
ADANYA, nol ubahan perilaku.
AiEngine TETAP mengekspos properti/fungsi publik dengan nama & signature PERSIS SAMA kayak
sebelumnya (`advancedEnabled`, `savedCustomConfig()`, `saveCustomConfig(...)`,
`clearCustomConfig()`, `chatThinkingLevel` — lihat AiEngine.kt), tinggal delegasi ke instance
kelas ini — jadi SettingsScreen.kt/AppViewModel.kt (pemanggil dari luar, lewat `vm.ai.xxx`)
TIDAK PERLU diubah SAMA SEKALI. [TIDAK DIUJI DI COMPILER] sama kayak seluruh ronde Kelompok A
— lihat CHANGELOG.
```

**`var advancedEnabled: Boolean`**

```text
--- Fitur Lanjutan (saklar induk) ---
Belum pernah diatur → aktif HANYA kalau sudah ada konfigurasi API tersimpan, supaya pengguna
yang dulu sudah mengisi key sendiri tidak tiba-tiba kembali ke AI bawaan setelah update.
Dimatikan = konfigurasi API tetap TERSIMPAN tapi tidak dipakai (bukan dihapus).
```

**`fun savedCustomConfig(): AiCustomConfig? {`**

```text
--- Konfigurasi lanjutan (BYOK), disimpan manual oleh user lewat Settings ---
Konfigurasi tersimpan APA ADANYA, terlepas dari saklar Fitur Lanjutan (dipakai buat mengisi form di Settings).
```

**`val legacy = prefs.getString("gemini_api_key", "") ?: ""`**

```text
Migrasi otomatis dari key Gemini manual yang sempat disimpan lewat alur
Settings versi sebelumnya, biar key yang udah dimasukkan nggak hilang.
```

**`var chatThinkingLevel: String?`**

```text
[BARU, 13 Nov — permintaan William: pilih level thinking Gemini di Diskusi] null =
"Default" (thinkingConfig TIDAK dikirim sama sekali, model pakai bawaannya sendiri).
Disimpan di SharedPreferences yang sama dengan konfigurasi lain di file ini, biar pilihan
user kepilih balik tiap buka app, bukan ke-reset tiap kali masuk Diskusi. Nilai yang
valid: null, "low", "medium", "high" — divalidasi/di-uppercase di GeminiDirectBackend pas
beneran dipakai, BUKAN di sini (di sini cuma penyimpanan mentah).
```

**`var jinaApiKey: String`**

```text
[BARU, 29 Nov — perbaikan Jina] API key Jina Reader (opsional) buat Impor dari URL. Terpisah dari
konfigurasi AI di atas: tidak ikut terhapus oleh clearCustomConfig(). Kosong = permintaan anonim.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/ChatStreamEvent.kt

**`sealed class ChatStreamEvent {`**

```text
[BARU, 14-15 Nov — permintaan William: streaming native Diskusi + checkpoint/fallback
antar-provider, lihat project doc audit-rencana-streaming-checkpoint-14nov2026.md] Model
Kotlin INTERNAL (bukan DTO mentah) buat event SSE yang dikirim ai-proxy — sengaja dipisah
dari bentuk JSON mentahnya (lihat parseSseEvent di AiProxyClient.kt) biar pemanggil (AiEngine,
AppViewModel) tidak perlu tahu bentuk wire SSE sama sekali, cuma tahu 6 kemungkinan ini.
SCOPE (dikonfirmasi William 14 Nov): HANYA jalur default/shared-key (non-BYOK). Kalau BYOK
aktif, AiEngine.chatStream membungkus hasil chat() LAMA (satu balasan utuh) jadi Delta+Done
tunggal lewat tipe yang sama ini — jadi AppViewModel TIDAK PERNAH perlu tahu/cek apakah
jawaban yang sedang diproses itu streaming asli atau BYOK yang dipalsukan jadi "streaming
sekali pancar". Lihat AiEngine.kt.
```

**`data class Status(val phase: String, val message: String?, val provider: String? = null) :`**

```text
Event "status" — info progres non-teks (mis. "AI sedang menulis..."). Boleh diabaikan
UI kalau belum mau ditampilkan; tidak memengaruhi isi/":status" pesan ChatMsg.
```

**`data class Delta(val text: String, val provider: String, val model: String) : ChatStreamEv`**

```text
Event "delta" — potongan teks baru yang HARUS ditambahkan (append), bukan menggantikan,
isi pesan yang sedang STREAMING.
```

**`data class Reset(`**

```text
Event "reset" — provider yang sedang dicoba gagal di tengah jalan. `keepText == null`
WAJIB diperlakukan sebagai "restart_from_beginning" APA PUN isi `strategy`, supaya aman
kalau backend lama (belum punya checkpoint, lihat CHANGELOG.ts v46) kebetulan masih aktif
— field `keepText` memang belum ada sama sekali di backend per audit 14 Nov. Saat backend
checkpoint (TAHAP 3) sudah aktif, `keepText != null` berarti teks itu yang harus jadi isi
BARU pesan yang sedang STREAMING (menggantikan akumulasi lama, BUKAN activity ditambah).
```

**`data class Done(val provider: String, val model: String, val finishReason: String, val out`**

```text
Event "done" — provider ini berhasil menyelesaikan jawaban SAMPAI TUNTAS. Hanya event ini
yang boleh membuat ChatMsg berubah status jadi COMPLETED.
```

**`data class ServerError(val code: String, val message: String) : ChatStreamEvent()`**

```text
Event "error" — SEMUA provider di rantai fallback sudah gagal (atau kegagalan yang
bukan soal provider, mis. kuota akun/device). Beda dari exception transport biasa
(jaringan putus dst, yang keluar sbg Throwable lewat Flow, bukan lewat tipe ini).
```

**`data object Heartbeat : ChatStreamEvent()`**

```text
Event "ping" (heartbeat ~10 detik). Tidak membawa informasi apa pun selain "koneksi
masih hidup" — disediakan di sini kalau-kalau berguna buat UI/log, TIDAK WAJIB dipakai.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/CrashReportUploader.kt

**`internal enum class CrashUploadOutcome { DONE, RETRY }`**

```text
Hasil satu percobaan kirim: [DONE] = berkas boleh dihapus; [RETRY] = simpan, coba lagi di peluncuran berikutnya.
```

**`internal fun classifyCrashUploadResponse(code: Int): CrashUploadOutcome = when {`**

```text
Pemetaan kode HTTP → hasil. 2xx sukses. 4xx (kecuali 429) berarti server menolak bentuk laporannya dan mengirim ulang
tidak akan menolong, jadi dibuang. 429, 5xx, dan lainnya dicoba lagi nanti.
```

**`internal class CrashReportUploader(`**

```text
[BARU, 13 Des — v2.2.129] Mengirim satu laporan galat ke fungsi RPC `submit_crash_report` di Supabase milik pengembang
(`POST {SUPABASE_URL}/rest/v1/rpc/submit_crash_report`). Dipanggil dari thread latar, tidak pernah dari main thread.
Kunci: header `apikey` selalu dikirim. Header `Authorization: Bearer` hanya ditambahkan bila kuncinya berformat JWT
(diawali `eyJ`, kunci anon lama); kunci format baru (`sb_publishable_…`) bukan JWT dan tidak boleh ditaruh di sana.
Kunci TIDAK pernah dicatat ke log.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/DeviceCalendarService.kt

**`import android.content.ContentValues`**

```text
Reminder bawaan Calendar Provider (lihat addReminder di bawah) itu BEST-EFFORT — app
Kalender/OS yang beneran nampilin notifnya, bukan kode di sini. File ini buat VISIBILITAS di
app Kalender HP, bukan jaminan pengingat. Reminder yang RKR beneran bisa jamin ada di
NotificationHelper (independen total dari file ini). Hubungan lengkap DeviceCalendarService vs
GoogleCalendarService vs NotificationHelper: lihat komentar di atas AppViewModel.addTask().
[RENAME, 27 Nov — audit penamaan] Dulu bernama DeviceCalendarService; diganti DeviceCalendarService karena
file ini HANYA mengurus kalender DI PERANGKAT (CalendarContract), beda dari GoogleCalendarService (REST).
JANGAN dihapus — ini fallback offline (login gagal/gak ada/gak reachable turun ke sini).
```

**`"${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC"`**

```text
[FIX] Dulu cuma "_ID ASC" — asal ambil kalender ber-ID terkecil yang visible &
syncable, BUKAN kalender utama user. Di HP multi-akun/ada kalender langganan
(hari libur, dll), tugas bisa nyasar ke kalender yang salah atau bahkan read-only.
IS_PRIMARY DESC diprioritaskan dulu; kalau gak ada satupun yang primary (jarang),
otomatis jatuh ke _ID ASC seperti sebelumnya — jadi tetap ada fallback yang sama.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/EmbeddingRoute.kt

**`internal enum class EmbeddingRoute { PROXY, GEMINI_DIRECT, NONE }`**

```text
[BARU, 14 Des — v2.2.130, audit keamanan N-1] Ke mana permintaan embedding (indeks pencarian Materi untuk Diskusi)
dikirim, ditentukan HANYA oleh penyedia kunci sendiri (BYOK) yang sedang berlaku:
- [PROXY]: tidak memakai kunci sendiri → `ai-proxy` (AI bawaan, butuh masuk).
- [GEMINI_DIRECT]: kunci sendiri Gemini → langsung ke Gemini dengan kunci milik pengguna.
- [NONE]: kunci sendiri Groq, Cerebras, atau penyedia lain → TIDAK ADA embedding. Penyedia itu tidak dijamin punya
endpoint embedding yang kompatibel, dan dulu permintaannya tetap diam-diam dikirim ke `ai-proxy` dan Gemini bawaan,
melanggar janji bahwa jalur kunci sendiri berdiri sendiri. Kini tidak ada yang dikirim; Diskusi memakai ringkasan bab.
```

**`internal fun embeddingRoute(provider: AiProvider?): EmbeddingRoute = when (provider) {`**

```text
[provider] = penyedia kunci sendiri yang berlaku (null bila Fitur Lanjutan mati atau tidak ada konfigurasi).
```

## app/src/main/kotlin/com/ruangkerja/companion/network/GeminiDirectBackend.kt

**`@Serializable data class GeminiReq(val contents: List<GContent>, val systemInstruction: GS`**

```text
[PECAH, 27 Nov — langkah 2 audit penamaan] File ini HASIL pemecahan network/GeminiService.kt:
hanya jalur LANGSUNG ke API Gemini memakai key milik user (BYOK) — DTO format asli Google,
rotasi key/model, thinkingConfig, mapping error Gemini. Jalur ai-proxy pindah ke
AiProxyClient.kt. Perilaku tidak diubah, KECUALI satu hal yang disengaja: kalau tidak ada key,
call()/embed() sekarang melempar AiException(CONFIG) alih-alih diam-diam lari ke ai-proxy
(keputusan proxy-vs-langsung sekarang di AiEngine.defaultBackend(); jalur ini tidak pernah
bisa terpanggil tanpa key lewat AiEngine).
```

**`@Serializable data class GConfig(val temperature: Float = 0.7f, val maxOutputTokens: Int =`**

```text
[UBAH, 13 Nov — permintaan William: pilih level thinking Gemini di Diskusi] thinkingConfig
BARU, opsional. Dibangun lewat thinkingConfigFor() di bawah — TIDAK langsung diisi di sini,
karena validitasnya tergantung MODEL yang lagi dicoba (lihat catatan lengkap di
thinkingConfigFor soal kenapa generasi model penting di sini).
```

**`@Serializable data class GThinkingConfig(val thinkingLevel: String)`**

```text
[BARU, 13 Nov] Field dicek LANGSUNG ke dokumentasi resmi generateContent (ai.google.dev/api/
generate-content, GenerationConfig.ThinkingConfig) — BUKAN tebakan: "thinkingLevel" (enum
LOW/MEDIUM/HIGH, juga ada MINIMAL) eksplisit "Recommended for Gemini 3 or later models. Use
with earlier models results in an error." Makanya thinkingConfigFor() di bawah SENGAJA cuma
mengisi field ini kalau model yang dicoba "gemini-3*" — model 2.5 (masih ada di MODELS/
GEMINI_MODELS sebagai salah satu kandidat fallback) TIDAK PERNAH dikasih field ini.
```

**`@Serializable data class GeminiResp(val candidates: List<GCandidate>? = null, val error: G`**

```text
[FIX] DTO RESPONS dibedakan dari DTO request (GContent/GPart). Dulu respons ikut memakai GContent
(role & parts wajib) dan GPart (text wajib) — padahal Gemini bisa membalas kandidat TANPA `parts`
(finishReason MAX_TOKENS saat token habis dipakai "thinking" di model 2.5, atau SAFETY), dan
itu meledak jadi SerializationException mentah di layar. Sekarang semua field respons opsional.
```

**`@Serializable data class GEmbedRequest(val requests: List<GEmbedContentRequest>)`**

```text
── [BARU] DTO khusus buat batchEmbedContents — BEDA bentuk dari generateContent di atas,
dicek langsung dari dokumentasi resmi (ai.google.dev/api/embeddings), bukan tebakan.
"content" versi embedding gak punya field "role" (beda dari GContent buat chat), makanya
dibikin tipe terpisah (GEmbedContent) daripada maksa reuse GContent. ──
```

**`class GeminiDirectBackend(`**

```text
Backend yang memanggil API Gemini LANGSUNG dengan API key milik user (BYOK) — dipakai kalau
Fitur Lanjutan aktif dengan provider Gemini ([apiKey], boleh beberapa key dipisah koma).
Tidak ada lagi jalur "key dari pref lama" (v2.2.71): saklar mati = app tidak pernah sampai ke sini.
Rotasi key dan model ada di [GeminiKeyModelRotation] (dipecah 22 Nov). Kelas ini sekarang
hanya transport Gemini + aturan kecilnya (gating thinkingLevel, mapping error); error mapping
ai-proxy (`edgeFailure`) di AiProxyClient — dua mapper itu ternyata TIDAK dipakai silang
(dicek 27 Nov), makanya pemecahan yang ditunda 22 Nov bisa dikerjakan bersih.
```

**`private val client: OkHttpClient = HttpClients.ai`**

```text
[UBAH, 30 Nov — audit SOLID DIP] Klien HTTP disuntik lewat konstruktor (default: HttpClients.ai).
```

**`fun chatStream(`**

```text
Versi "streaming" untuk key BYOK: tidak ada streaming asli ke Gemini langsung, jadi satu
balasan utuh dibungkus jadi Delta + Done. Dulu ini cabang defensif di dalam
GeminiService.chatStream(); dipindah ke sini supaya AiProxyClient tidak perlu tahu soal key.
```

**`throw AiErrors.network(e, "Gemini")`**

```text
[FIX] execute() wajib dibungkus — tanpa itu exception mentah OkHttp (mis. "Unable to
resolve host ...") yang nyampe ke UI. Sekarang dibedakan: DNS / timeout / TLS / lainnya.
```

**`val maxAttempts = MODELS.size * allKeys.size`**

```text
[FIX] `retry` dulu dibandingkan ke `allKeys.size` doang, padahal dia juga naik
pas rotasi MODEL (bukan cuma rotasi key) — akibatnya kalau ada >1 model per key,
budget retry abis duluan SEBELUM semua key kebagian dicoba (nyerah prematur padahal
masih ada key valid yang belum sempet dites). Budget yang benar itu MODELS×keys
(jumlah kombinasi key×model unik), bukan cuma jumlah key.
```

**`if ((code == 404 || code == 503) && modelIdx < MODELS.size - 1) {`**

```text
[FIX] 404 (model tidak ada / tidak dilayani untuk key ini) dan 503 (model kelebihan beban)
dulu langsung nyerah — beda dari 429 yang sudah rotasi. Sekarang coba model berikutnya dulu.
```

**`suspend fun embed(texts: List<String>, taskType: String, retry: Int = 0): List<List<Float>`**

```text
[BARU] Embedding buat RAG (Diskusi grounded) — model gemini-embedding-001 (confirmed
dari dokumentasi resmi, bukan tebakan), endpoint batchEmbedContents biar 1 panggilan
buat banyak chunk sekaligus (bukan 1 chunk = 1 call, ngirit kuota). Numpang PERSIS
infrastruktur rotasi key yang udah ada (currentKey/rotateKey) — otomatis kepakein
semua akun yang udah dikonfigurasi user, gak ada mekanisme rotasi baru yang perlu dibikin.
[taskType] WAJIB beda antara nyimpen materi ("RETRIEVAL_DOCUMENT") vs nyari lewat
pertanyaan user ("RETRIEVAL_QUERY") — dua konstanta itu confirmed dari dokumentasi resmi
(TaskType enum), model-nya emang didesain beda cara embed teks "dokumen yang disimpen"
vs "query buat nyari", ngasih taskType yang salah bikin hasil pencarian kurang akurat.
outputDimensionality dipangkas ke 768 (dari default 3072-dimensi model ini) — app nyimpen
embedding-nya LOKAL sebagai JSON biasa, vektor 3072 kegedean buat itu (~30-45KB PER
CHUNK kalau gak dipangkas). Model ini pakai Matryoshka Representation Learning (MRL,
confirmed dari dokumentasi resmi) — didesain justru buat dipotong gini tanpa ngerusak
kualitas semantik secara signifikan, beda dari sekadar motong vektor sembarang model.
```

**`override suspend fun complete(messages: List<Pair<String, String>>, sys: String, maxTokens`**

```text
Titik masuk 8 fitur AI dari [PromptedAiBackend] ke Gemini langsung (rotasi key/model ada di call()).
```

**`private fun thinkingConfigFor(model: String, level: String?): GThinkingConfig? {`**

```text
[BARU, 13 Nov] `thinkingLevel` ("low"/"medium"/"high", dari AiEngine.chatThinkingLevel)
HANYA valid dikirim ke model Gemini 3+ — dikonfirmasi LANGSUNG dari dokumentasi resmi
generateContent (ai.google.dev/api/generate-content, GenerationConfig.ThinkingConfig):
field "thinkingLevel" "Recommended for Gemini 3 or later models. Use with earlier models
results in an error." MODELS di atas MENCAMPUR generasi (gemini-2.5-flash,
gemini-2.5-flash-lite DULUAN, gemini-3.5-flash-lite di urutan TERAKHIR sebagai cadangan —
lihat rotateModel()), dan model yang dicoba bisa beda-beda antar percobaan (429/404/503).
Kalau field ini dipaksa ikut utk SEMUA model, percobaan ke model 2.5 pasti error duluan
(bukan cuma diabaikan) — jadi SENGAJA dikosongkan sama sekali kalau model yang lagi
dicoba bukan generasi 3. Efeknya: pilihan level thinking user "kelewat" pas kebetulan
giliran jatuh ke model 2.5 (yang justru paling sering dicoba DULUAN di app ini — lihat
urutan MODELS), BUKAN bikin Diskusi gagal total — trade-off yang jauh lebih aman daripada
memaksakan & menjamin error.
```

**`private fun geminiError(code: Int, err: GError): AiException {`**

```text
[FIX] Menggantikan cleanError() lama yang mencocokkan potongan kata pada pesan mentah. Bug-nya:
`raw.contains("rate")` juga cocok dengan "gene-RATE-Content", jadi error 404 model Gemini
("...is not supported for generateContent") tampil sebagai "Kuota API habis sementara. Sedang
mencoba model cadangan..." — salah diagnosis, dan sebenarnya tidak ada model cadangan yang dicoba.
Sekarang diputuskan dari status HTTP + `status` bawaan Google (RESOURCE_EXHAUSTED, NOT_FOUND, dst.).
```

## app/src/main/kotlin/com/ruangkerja/companion/network/GeminiKeyModelRotation.kt

**`internal class GeminiKeyModelRotation(rawKeys: String) {`**

```text
[PECAH, 22 Nov — Kelompok B audit SOLID] Rotasi key BYOK (allKeys/keyIdx/currentKey/rotateKey)
+ rotasi model Gemini (MODELS/modelIdx/currentModel/rotateModel/resetModel). Tadinya properti
`private` di dalam GeminiService; dipisah supaya state rotasi punya kelas sendiri (SRP).
`modelIdx` adalah `val` dengan setter privat: state rotasi model hanya boleh diubah lewat
`rotateModel()`/`resetModel()`, tidak di-assign bebas dari luar.
[27 Nov — langkah 2 audit penamaan] GeminiService sendiri sudah dipecah: pemakai kelas ini
sekarang GeminiDirectBackend (jalur langsung ke Gemini), sedangkan jalur ai-proxy pindah ke
AiProxyClient dan tidak memakai rotasi sama sekali. Isi kelas ini tidak berubah.
[29 Nov — v2.2.71] Tidak lagi membaca SharedPreferences sama sekali: key diberikan lewat
konstruktor ([rawKeys]).
```

**`val allKeys: List<String> = rawKeys.split(",").map { it.trim() }.filter { it.isNotBlank() `**

```text
[UBAH, 29 Nov — v2.2.71] Key HANYA datang dari konfigurasi BYOK (Settings > Lanjutan, saklar
aktif) lewat konstruktor. Dulu kelas ini juga membaca pref lama `gemini_api_key` sendiri, itu
yang bikin app tetap langsung ke Gemini walau saklar mati. Pref lama kini hanya dimigrasi
oleh AiSettingsStore.savedCustomConfig(). Boleh beberapa key dipisah koma (format pref lama).
```

**`val MODELS = listOf("gemini-2.5-flash", "gemini-2.5-flash-lite", "gemini-3.5-flash-lite")`**

```text
gemini-2.0-flash & gemini-2.0-flash-lite dihentikan Google per 1 Juni 2026 — fallback sekarang
ke gemini-2.5-flash-lite. Halaman deprecations Google (per Sep 2026) juga menyebut akses model
2.5 dibatasi untuk pengguna yang sudah pernah memakainya, dan menyarankan 3.5 Flash-Lite buat
proyek baru — makanya gemini-3.5-flash-lite ditaruh PALING AKHIR sebagai cadangan (dicoba
otomatis kalau model di depannya 404/429/503; urutan utama tidak berubah).
```

## app/src/main/kotlin/com/ruangkerja/companion/network/GoogleCalendarService.kt

**`import kotlinx.coroutines.CancellationException`**

```text
Reminder Google Calendar (lihat reminders.overrides di GCalEventReq) relatif LEBIH bisa
diandalkan daripada DeviceCalendarService (infra Google, bukan tergantung app Kalender/kebijakan
baterai OEM) — tapi tetap bukan jaminan dari RKR sendiri. Hubungan lengkap DeviceCalendarService vs
GoogleCalendarService vs NotificationHelper: lihat komentar di atas AppViewModel.addTask().
```

**`object GoogleCalendarService {`**

```text
Kalender GOOGLE user sendiri (via REST Calendar API v3) — beda dari DeviceCalendarService.kt yang
nulis ke Calendar Provider ON-DEVICE (bisa kalender siapa aja yang kebetulan "primary" di HP).
Butuh access token dengan scope https://www.googleapis.com/auth/calendar.events, didapat dari
GoogleCalendarAuth (auth/GoogleCalendarAuth.kt) — file ini SENGAJA gak tau apa-apa soal
gimana token itu didapat, cuma modal token siap pakai, biar konsisten sama pola AiEngine/
AiProxyClient/GeminiDirectBackend yang misahin "cara dapet kredensial" dari "cara manggil API"-nya.
⚠️ Belum pernah diuji di device beneran (gak ada compiler di sandbox ini) — bentuk request/
response di bawah based on dokumentasi resmi Calendar API v3, tapi kalau ada field yang
ternyata beda pas dites, paling gampang dicek dari body error yang dikembaliin (masuk ke
pesan Exception di bawah, bukan ketelen diam-diam).
```

**`private val client get() = HttpClients.calendar`**

```text
[UBAH, 30 Nov — audit SOLID DIP] Klien bersama dari HttpClients (connect 30 s, read 30 s, sama seperti dulu).
```

**`suspend fun addTask(accessToken: String, title: String, description: String = "", deadline`**

```text
deadlineDate format "yyyy-MM-dd" — sama persis kontrak yang dipakai DeviceCalendarService.kt.
Event dibikin jam 09.00–10.00 WIB, pengingat 1 hari & 1 jam sebelumnya — niru persis
konvensi DeviceCalendarService.addTask() biar perilakunya konsisten dari sisi user, terlepas
dari jalur mana yang kepake (device atau akun Google).
```

**`suspend fun deleteTask(accessToken: String, eventId: String) = withContext(Dispatchers.IO)`**

```text
404/410 dianggap sukses (event-nya emang udah gak ada) — sama semangatnya kayak
DeviceCalendarService.deleteTask yang juga fire-and-forget dari sisi pemanggil.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/GoogleDriveService.kt

**`import com.ruangkerja.companion.util.AppJson`**

```text
[BARU, v2.2.161] Cadangan ke Google Drive milik pengguna (Drive API v3). Setiap cadangan adalah berkas baru,
sehingga cadangan lama tidak pernah tertimpa (misalnya oleh data kosong setelah pasang ulang).
```

**`private fun findId(token: String, query: String): String? {`**

```text
Id berkas buatan aplikasi ini yang cocok dengan [query] Drive, atau null.
```

**`suspend fun folder(token: String): String = withContext(Dispatchers.IO) {`**

```text
Folder "Ruang Kerja Ringkas" di Drive Saya; dibuat bila belum ada.
```

**`private fun send(start: Request.Builder, token: String, file: File, type: String) {`**

```text
[v2.2.165] Unggah "resumable": cara multipart/media hanya untuk berkas sampai 5 MB, sedangkan cadangan berisi foto
bisa lebih besar. Langkah 1 mengirim keterangan berkas, Drive membalas alamat sesi; langkah 2 mengirim isinya.
```

**`suspend fun upload(token: String, folderId: String, file: File): Unit = withContext(Dispat`**

```text
Cadangan untuk dipulihkan: selalu berkas baru.
```

**`suspend fun putPdf(token: String, folderId: String, file: File): Unit = withContext(Dispat`**

```text
PDF untuk dibaca: diperbarui di tempat bila namanya sudah ada, supaya tidak menumpuk.
```

**`suspend fun latest(token: String): DriveBackup? = withContext(Dispatchers.IO) {`**

```text
Cadangan terbaru yang dibuat aplikasi ini, atau null bila belum ada.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/HttpClients.kt

**`internal object HttpClients {`**

```text
[BARU, 30 Nov — audit SOLID DIP, langkah 1; menggantikan AiHttpClient.kt] SATU tempat untuk semua klien HTTP app.
Dulu ada empat klien OkHttp terpisah (AiHttpClient, OpenAiCompatibleService, GoogleCalendarService, JinaExtractor),
masing-masing dengan connection pool dan thread dispatcher sendiri. Sekarang semuanya diturunkan dari satu
klien dasar lewat `newBuilder()`: connection pool dan dispatcher DIBAGI, hanya batas waktu yang berbeda
per kegunaan. Nilai batas waktu SAMA PERSIS dengan sebelumnya (callTimeout 0 = tanpa batas, sama dengan default lama).
Kelas yang butuh HTTP menerima [OkHttpClient] lewat konstruktor (default: klien di sini), jadi tes bisa
memberi klien palsu tanpa menyentuh jaringan.
```

**`val ai: OkHttpClient by lazy {`**

```text
ai-proxy, Gemini BYOK, dan penyedia OpenAI-compatible (Groq/Cerebras): connect 30 s, read 75 s, seluruh panggilan 90 s.
Deadline Mind Map server 55 detik; ruang 75/90 detik agar klien tidak membatalkan sebelum server selesai (9 Nov).
```

**`val calendar: OkHttpClient by lazy {`**

```text
Google Calendar API: connect 30 s, read 30 s, tanpa batas seluruh panggilan.
```

**`val drive: OkHttpClient by lazy {`**

```text
Unggah/unduh berkas Google Drive: jeda baca/tulis lebih longgar untuk berkas berisi foto, tanpa batas seluruh panggilan.
```

**`val image: OkHttpClient by lazy {`**

```text
Foto profil (AvatarLoader): connect 15 s, read 20 s, seluruh panggilan 30 s; TIDAK mengikuti pengalihan https → http.
```

**`val webReader: OkHttpClient by lazy {`**

```text
Pengambil isi halaman web (Jina Reader): connect 20 s, read 40 s, tanpa batas seluruh panggilan.
```

**`val diagnostics: OkHttpClient by lazy {`**

```text
[BARU, 13 Des — v2.2.129] Laporan galat ke Supabase milik pengembang: connect 10 s, read 15 s, seluruh panggilan 25 s.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/JinaExtractor.kt

**`class JinaExtractor(`**

```text
Pengambil isi halaman web lewat Jina Reader (r.jina.ai) — implementasi [WebContentExtractor].
[UBAH, 29 Nov — audit SOLID langkah 3] Dulu `object` yang dipanggil langsung dari MaterialController;
sekarang `class` di balik interface supaya layanan ekstraksi bisa diganti/ditambah. [apiKey] dipanggil
TIAP permintaan (bukan sekali di awal), jadi key yang baru disimpan di Pengaturan langsung terpakai.
null/kosong = permintaan anonim (batas laju Jina paling ketat).
Perbaikan kualitas & keandalan (29 Nov):
- API key opsional dikirim lewat header Authorization (Bearer) kalau tersedia.
- Gagal sementara (HTTP 429/5xx, putus/timeout jaringan) dicoba ulang sampai 2 kali dengan jeda.
- Response SELALU ditutup (dulu bocor di jalur error HTTP) dan tiap kegagalan jadi pesan Indonesia
yang jelas (429 = sibuk, 402/403 = kuota/akses, offline, timeout), bukan "HTTP 429" atau pesan mentah.
- Judul halaman (baris "Title:" di header Jina) sekarang ikut dikembalikan, dulu dibuang.
- Header `X-Retain-Images: none`: gambar tidak ikut jadi teks materi (URL gambar cuma mengotori teks
dan potongan RAG; materi di app ini berbasis teks). Hapus baris header-nya kalau mau gambar kembali.
- Jina kadang membalas status 200 dengan peringatan "Target URL returned error ..." di header dan isi
kosong; sekarang dikenali dan dijadikan pesan error, bukan "Konten terlalu pendek".
```

**`private val client: OkHttpClient = HttpClients.webReader`**

```text
[UBAH, 30 Nov — audit SOLID DIP] Klien HTTP disuntik lewat konstruktor (default: HttpClients.webReader, connect 20 s / read 40 s seperti dulu).
```

**`val HEADER_MARKERS = listOf("Markdown Content:", "Text Content:", "HTML Content:")`**

```text
[FIX] SEBELUMNYA request ini pakai header "X-Return-Format: text". Ternyata (dikonfirmasi
dari README resmi jina-ai/reader) itu artinya "kasih document.body.innerText MENTAH,
LEWATIN proses readability sama sekali" — sama kayak "X-Return-Format: markdown" yang
eksplisit, DUA-DUANYA sengaja MEMATIKAN filtering. Itu sebabnya hasilnya "semua teks
dimasukkan, gak rapi": nav bar, iklan, footer, cookie banner — SEMUA halaman ke-dump rata
tanpa struktur, karena bukan Jina yang gagal milah, tapi diminta buat JANGAN milah.
Mode DEFAULT Jina (header format TIDAK DIKIRIM SAMA SEKALI — termasuk X-Return-Format dan
penggantinya X-Respond-With, jangan ditambah) justru yang lewatin Readability.js ("reader
mode" browser) DULU sebelum dikonversi ke Markdown — ini yang bikin Jina Reader bisa milah
konten inti & buang navigasi otomatis. Bonus: hasilnya Markdown terstruktur (heading/bullet
asli), bukan teks rata — lebih cocok juga buat parser markdown lain di app ini.
```

**`val builder = try {`**

```text
[FIX, 29 Okt — audit RENDAH #2] Request.Builder().url() bisa lempar
IllegalArgumentException kalau targetUrl hasil input user gak valid jadi URL (karakter
aneh, dst) — dibungkus biar pemanggil (lewat UI) selalu nerima Exception dengan pesan
konsisten, bukan exception platform mentah.
```

**`private suspend fun fetchWithRetry(req: Request, hasKey: Boolean): String {`**

```text
Jalankan [req]; ulangi untuk kegagalan sementara. Mengembalikan isi respons atau melempar pesan siap tampil.
```

**`val markerIdx = lines.indexOfFirst { line -> HEADER_MARKERS.any { line.trimStart().startsW`**

```text
Jina SELALU nutup blok header (Title/URL Source/Published Time, dst — apa pun
fieldnya, urutan apa pun) dengan baris penanda "<Format> Content:" sebelum body
asli mulai. Cari penanda itu dan ambil semua SETELAHNYA — lebih tahan banting
daripada nebak satu-satu field header yang mungkin muncul, karena kalau Jina nambah
field baru di masa depan pun penanda ini yang tetap jadi acuan.
```

**`val isHeaderLine = { line: String ->`**

```text
Fallback kalau suatu saat penanda di atas gak ketemu (format berubah total) —
heuristik lama, tapi udah dibenerin biar match header asli ("URL Source:").
```

## app/src/main/kotlin/com/ruangkerja/companion/network/NoteImageStore.kt

**`import com.ruangkerja.companion.data.sync.NoteImageRemote`**

```text
[BARU, v2.2.165] Foto catatan di Supabase Storage, bucket privat `note-images`, satu folder per akun
(`<id akun>/<nama berkas>`). Aturan di server hanya mengizinkan pemilik folder membaca, menulis, dan menghapusnya.
Memakai REST Storage langsung dengan OkHttp, jadi tidak menambah pustaka.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/OpenAiCompatibleService.kt

**`@Serializable data class OaRespMsg(val content: String? = null)`**

```text
[FIX] DTO RESPONS dipisah dari OaMsg (request). Model reasoning (mis. gpt-oss di Groq/Cerebras) bisa
membalas `content: null` kalau token habis dipakai buat "berpikir" — dulu itu jadi kegagalan parse
generik ("respons tidak terbaca"). Sekarang content opsional + finish_reason dibaca buat pesan yang tepat.
```

**`class OpenAiCompatibleService(`**

```text
Backend generik buat provider mana pun yang OpenAI-compatible (chat/completions,
auth Bearer di header) — Groq, Cerebras, atau endpoint custom yang user isi sendiri
di Settings > Lanjutan. Satu class ini yang bikin arsitektur AI di app nggak kebatas
cuma provider yang dikenal — asal OpenAI-compatible, tinggal pasang baseUrl-nya.
Katalog model di tier gratis provider kayak gini dikenal gampang berubah (ada laporan
katalog Cerebras pernah menyusut drastis dalam hitungan bulan) — makanya kalau model
di posisi sekarang balikin 404, otomatis coba model berikutnya di daftar dulu sebelum
benar-benar menyerah.
```

**`private val client: OkHttpClient = HttpClients.ai`**

```text
[UBAH, 30 Nov — audit SOLID DIP] Klien HTTP disuntik lewat konstruktor (default: HttpClients.ai).
```

**`private suspend fun call(`**

```text
[UBAH, 9 Nov] Batas HTTP BYOK OpenAI-compatible disamakan dengan jalur Gemini (connect 30 s, read 75 s,
seluruh panggilan 90 s); sejak 30 Nov nilainya hidup di HttpClients.ai.
```

**`val httpReq = try {`**

```text
[FIX] Base URL custom yang kosong/salah bikin Request.Builder.url() melempar
IllegalArgumentException (bukan IOException) — dulu lolos jadi pesan mentah OkHttp.
```

**`val maxAttempts = models.size * keys.size`**

```text
[FIX] sama kayak bug di GeminiDirectBackend.call() — `retry` ke-pakai bareng buat rotasi
model MAUPUN key, tapi dibandingkan ke `keys.size` doang. Kalau modelnya >1,
budget abis sebelum semua key sempet dicoba. Budget yang bener: models×keys.
```

**`if (modelIdx < models.size - 1) { modelIdx++; return@withContext call(messages, sys, retry`**

```text
Kemungkinan besar nama model ini sudah dihentikan provider — coba model
berikutnya di daftar dulu sebelum melempar error ke pemanggil.
```

**`override suspend fun complete(messages: List<Pair<String, String>>, sys: String, maxTokens`**

```text
Satu-satunya titik masuk fitur AI kelas induk [PromptedAiBackend] ke penyedia kompatibel-OpenAI ini.
[UBAH, 25 Okt] Parameter `feature` ditambahkan di PromptedAiBackend buat kebutuhan ai-proxy (lihat
AiEngine.kt/AiProxyClient.kt) — di sini SENGAJA tidak dipakai: jalur BYOK manggil provider asli
LANGSUNG pakai key milik user sendiri, bukan lewat ai-proxy, jadi urutan provider per fitur yang
diatur di situ tidak relevan buat jalur ini.
[UBAH, 13 Nov] Signature bertambah `thinkingLevel` (lihat PromptedAiBackend.complete di
AiEngine.kt) tapi SENGAJA diabaikan total di sini — Groq/Cerebras/Custom BYOK gak punya
konsep "thinking level" Gemini, dan keputusan eksplisit William: fitur ini "reasoning
effort 1 model" (Gemini), BUKAN pemilihan provider/model lain lewat parameter ini.
```

## app/src/main/kotlin/com/ruangkerja/companion/network/SupabaseUrl.kt

**`internal fun supabaseBaseUrlOf(raw: String): String {`**

```text
Alamat Supabase dari build dirapikan sebelum dipakai OkHttp: skema dobel ("https://https://…"), spasi, tanda kutip,
garis miring terbalik, dan "/" di ujung. http:// dipertahankan hanya bila itu satu-satunya skema yang tertulis.
(Dipindah dari AiProxyClient, v2.2.165, supaya dipakai juga oleh penyimpanan foto.)
```

## app/src/main/kotlin/com/ruangkerja/companion/network/WebContentExtractor.kt

**`data class ExtractedPage(val title: String, val content: String)`**

```text
Hasil ekstraksi satu halaman web: [title] (boleh kosong kalau sumbernya tidak memberi judul) dan
[content] (teks Markdown isi halaman, sebelum dirapikan MarkdownStructureCleaner).
```

**`interface WebContentExtractor {`**

```text
[BARU, 29 Nov — audit SOLID langkah 3 (DIP/OCP)] Kontrak pengambil isi halaman web buat fitur "Impor dari URL".
Pemakai (MaterialController.importFromUrl) bergantung ke interface ini, BUKAN ke layanan tertentu —
ganti/tambah layanan ekstraksi (mis. Jina Reader sekarang, layanan lain atau jalur lewat server nanti)
cukup bikin kelas baru yang mengimplementasikan interface ini, tanpa menyentuh pemakainya.
Kontrak: lempar [Exception] dengan pesan siap tampil (bahasa Indonesia baku) kalau gagal; jangan
mengembalikan konten kosong/terlalu pendek sebagai "sukses".
```

## app/src/main/kotlin/com/ruangkerja/companion/notification/BootReceiver.kt

**`class BootReceiver : BroadcastReceiver() {`**

```text
AlarmManager di-clear tiap reboot HP — receiver ini nyalain ulang semua pengingat
tugas yang masih aktif & belum selesai begitu HP nyala lagi. Baca tasks.json
lewat FileBackgroundDataReader (bukan lewat LocalStorage/ViewModel) biar cepat dan
nggak gantung ke lifecycle Activity yang belum tentu ada saat boot.
[UBAH, 4 Des — audit SOLID DIP, langkah 7] Dulu receiver ini membuka tasks.json dan
mendekodenya sendiri; kini lewat pembaca baca-saja, dan aturan "tugas mana yang
dipasang ulang" ada di tasksToRearm (ReceiverRules.kt).
```

**`tasksToRearm(FileBackgroundDataReader(appContext.filesDir).tasks())`**

```text
tasks() melempar bila tasks.json rusak; perilaku lama dipertahankan: pengecualian ditangkap di
catch bawah dan pemasangan ulang pengingat harian/saran di bawah ikut terlewat.
```

**`if (prefs.getBoolean("draft_suggestion_notif_enabled", false)) {`**

```text
[FIX, 16 Okt — temuan audit notifikasi] Re-arm scheduleSuggestionCheck KELEWAT
di sini dari awal — pola persis sama kayak daily_reminder_enabled di atas
("pola sama persis" malah udah ditulis sendiri di komentar AppViewModel.
setDraftSuggestionNotifEnabled), tapi boot receiver ini cuma nyalain ulang yang
daily doang. Akibatnya: kalau toggle "Saran Draft" aktif, notifikasi Android buat
saran draft→workspace berhenti PERMANEN abis HP reboot (semua alarm AlarmManager
kehapus pas reboot, termasuk yang setInexactRepeating kayak punya fitur ini) —
gak nongol lagi sampai togglenya dimatiin-nyalain manual. Sekarang disamain.
```

**`} finally {`**

```text
Gagal baca/parsing tasks.json — nggak fatal, cuma reminder nggak ke-reschedule.
```

## app/src/main/kotlin/com/ruangkerja/companion/notification/DailyReminderReceiver.kt

**`class DailyReminderReceiver : BroadcastReceiver() {`**

```text
Dipanggil AlarmManager tiap ±jam 20:00 (lewat NotificationHelper.scheduleDailyCheck).
Cuma nampilin notifikasi kalau "Pengingat Harian" aktif DAN user belum buka bab
apapun hari ini (dicek dari "last_active_date" yang di-update AppViewModel.selectChapter).
Kalau user udah belajar hari ini, receiver ini diam aja — nggak spam.
```

**`if (prefs.getString("last_active_date", null) == today) return`**

```text
udah aktif hari ini
```

## app/src/main/kotlin/com/ruangkerja/companion/notification/DraftSuggestionCheckReceiver.kt

**`class DraftSuggestionCheckReceiver : BroadcastReceiver() {`**

```text
[BARU, Fase 3 ekosistem draft] Dipanggil AlarmManager tiap ±jam 19:00 (lewat
NotificationHelper.scheduleSuggestionCheck). Baca suggestions.json lewat pembaca baca-saja
(BackgroundDataReader, bukan lewat LocalStorage/AppRepository penuh) — sengaja ringan, sama kayak
DailyReminderReceiver yang baca SharedPreferences langsung, biar receiver background ini
nggak perlu nyalain seluruh graf data aplikasi cuma buat satu pengecekan singkat.
Cuma nampilin notifikasi (SATU, terkelompok) kalau "Saran Draft" aktif DAN ada minimal
satu suggestion yang (a) statusnya masih PENDING/SEEN/SNOOZED (belum ditindaklanjuti) DAN
(b) draft sumbernya udah "didiemin" >=DRAFT_DORMANT_MS DAN (c) gak lagi di-snooze. Kalau
semua sudah ACCEPTED/DISMISSED, masih "anget" (baru disave, belum 7 hari), lagi di-snooze,
atau memang belum ada saran sama sekali, diam saja — nggak spam (spek: "RELEVANCE >
FREQUENCY").
[FIX, 17 Okt — masukan William] Dulu SAMA SEKALI gak peduli umur draft maupun
snoozedMatchUntil — notif ini nagih dari HARI PERTAMA sebuah draft match, bahkan buat
MEDIUM yang pop-up-nya sendiri gak pernah muncul, dan pencet "Nanti" gak ngaruh apa-apa ke
notif ini (cuma ngecek status, bukan draft.snoozedMatchUntil). Sekarang ikut baca
drafts.json (lewat pembaca baca-saja yang sama, bukan lewat LocalStorage — filosofi ringan di atas
tetap dipegang) buat cross-check umur & status snooze tiap draft, pakai aturan SAMA PERSIS
kayak AppViewModel.checkDormantMatches() (satu angka ambang, DRAFT_DORMANT_MS, dari
util/DraftMatcher.kt — biar dua sisi gak diam-diam beda nilai).
[UBAH, 4 Des — audit SOLID DIP, langkah 7] Pembacaan berkas pindah ke BackgroundDataReader, dan aturan
"saran mana yang layak diberi notifikasi" pindah ke ReceiverRules.kt (unresolvedSuggestions,
countEligibleSuggestions) supaya dapat diuji tanpa Android. Isi aturan dan urutan pengecekan tidak berubah.
```

**`val suggestions = try { reader.draftSuggestions() } catch (_: Exception) { return }`**

```text
Berkas belum ada = daftar kosong (berhenti di pengecekan unresolved); berkas rusak = berhenti diam-diam, seperti sebelumnya.
```

**`val drafts = try { reader.drafts() } catch (_: Exception) { emptyList() }`**

```text
drafts.json rusak diperlakukan sebagai tanpa draf (tidak ada saran yang layak), seperti sebelumnya.
```

## app/src/main/kotlin/com/ruangkerja/companion/notification/NotificationHelper.kt

**`object NotificationHelper {`**

```text
Pengingat notifikasi lokal untuk deadline tugas — murni AlarmManager + BroadcastReceiver,
TANPA Firebase/push service, konsisten sama filosofi "self-hosted, tanpa dependensi luar".
Ini independen dari DeviceCalendarService: jalan walau HP nggak punya app kalender yang aktif.
Asumsi waktu deadline: jam 09:00 WIB di tanggal deadline (sama kayak asumsi DeviceCalendarService),
karena Task.deadline cuma nyimpen tanggal (yyyy-MM-dd) tanpa jam.
```

**`const val SUGGESTION_CHANNEL_ID = "draft_suggestions"`**

```text
[BARU, Fase 3 ekosistem draft] Channel TERPISAH dari "task_reminders" — ini saran, bukan
tenggat waktu, jadi importance-nya sengaja lebih rendah (DEFAULT, bukan HIGH) sesuai spek:
"notification Draft bukan notification darurat". Request code & notif ID beda dari yang
dipakai reminder harian, biar dua-duanya bisa aktif bareng tanpa saling timpa.
```

**`private fun ensureChannel(context: Context, id: String, name: String, importance: Int, des`**

```text
[DIGABUNG, audit duplikasi 2 Okt] Dulu createChannel & createSuggestionChannel dua salinan identik
yang beda cuma id/nama/deskripsi/importance.
```

**`fun canScheduleExact(context: Context): Boolean {`**

```text
Bisa jadwalin alarm PERSIS di waktunya atau nggak (kebijakan Android 12+).
```

**`fun scheduleReminder(context: Context, task: Task) {`**

```text
Jadwalin pengingat. Kalau waktunya udah lewat atau reminder nonaktif, nggak ngapa-ngapain.
```

**`private fun applyQuietHours(context: Context, triggerAt: Long): Long {`**

```text
Kalau "Jam Tenang" aktif dan waktunya jatuh 22:00–06:00, tunda ke jam 06:00 berikutnya.
```

**`private fun receiverPendingIntent(context: Context, receiver: Class<*>, requestCode: Int):`**

```text
[DIGABUNG, audit duplikasi 2 Okt] Dulu dailyPendingIntent & suggestionPendingIntent dua salinan yang beda
cuma kelas receiver dan request code.
```

**`fun scheduleDailyCheck(context: Context) {`**

```text
Cek tiap jam 20:00 — DailyReminderReceiver yang nentuin perlu notif atau nggak
(baca "last_active_date", cuma notif kalau hari ini belum buka bab apapun).
```

**`fun scheduleSuggestionCheck(context: Context) {`**

```text
Cek tiap ±jam 19:00 (beda sejam dari reminder harian jam 20:00, biar nggak nongol
bareng) — DraftSuggestionCheckReceiver yang nentuin perlu notif atau nggak (baca
suggestions.json, cuma notif kalau ada yang statusnya masih PENDING/SEEN/SNOOZED).
```

**`internal fun buildSuggestionNotification(context: Context, count: Int): Notification {`**

```text
Beda dari buildNotification() biasa — tap notifikasi ini buka LANGSUNG ke halaman
Notifikasi (lewat EXTRA_OPEN_NOTIFICATIONS), bukan cuma ke Beranda, karena isinya
memang daftar saran yang perlu ditinjau di sana. Satu notifikasi TERKELOMPOK untuk
semua saran yang belum ditindaklanjuti (bukan satu notifikasi per saran) — sesuai
larangan spam di spek ekosistem draft.
```

## app/src/main/kotlin/com/ruangkerja/companion/notification/ReceiverRules.kt

**`/** Tugas yang pengingatnya harus dipasang ulang setelah HP menyala: pengingat aktif dan t`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 7] Aturan keputusan receiver alarm, dipisah dari `BroadcastReceiver` supaya dapat
diuji tanpa Android. Isi aturannya disalin apa adanya dari `BootReceiver` dan `DraftSuggestionCheckReceiver`.
```

**`internal fun tasksToRearm(tasks: List<Task>): List<Task> =`**

```text
Tugas yang pengingatnya harus dipasang ulang setelah HP menyala: pengingat aktif dan tugas belum selesai (status 2 = selesai).
```

**`internal fun unresolvedSuggestions(suggestions: List<DraftSuggestion>): List<DraftSuggesti`**

```text
Saran yang belum ditindaklanjuti (status PENDING, SEEN, atau SNOOZED).
```

**`internal fun countEligibleSuggestions(unresolved: List<DraftSuggestion>, drafts: List<Draf`**

```text
Jumlah saran yang layak diberi notifikasi: draf sumbernya masih ada, sudah didiamkan sedikitnya [DRAFT_DORMANT_MS]
(satu ambang yang sama dengan `AppViewModel.checkDormantMatches()`), dan tidak sedang ditunda (`snoozedMatchUntil`).
```

## app/src/main/kotlin/com/ruangkerja/companion/ocr/OcrHelper.kt

2.2.167: foto diperkecil hanya bila sisi terpanjang tetap minimal 2400 px; arah EXIF diberikan ke ML Kit, bitmap tidak diputar ulang.

**`suspend fun recognizeAll(context: Context, uris: List<Uri>, onProgress: (Int, Int) -> Unit`**

```text
[BARU, v2.2.163] Beberapa foto (mis. halaman buku) dibaca berurutan menjadi satu teks.
```

## app/src/main/kotlin/com/ruangkerja/companion/ocr/OcrTextCleaner.kt

2.2.168: jangan menomori ulang daftar di sini. Nomor dari dokumen asli (misalnya soal 15 sampai 28) harus utuh; penomoran ulang hanya untuk impor web. Catatan lama di bawah soal penomoran sudah tidak berlaku.

**`object OcrTextCleaner {`**

```text
[BARU, 23 Des — rencana "Rapikan OCR PDF" (bagian A, 22 Des): tidy OCR text tanpa AI]
Rapi-rapi hasil scan/OCR PdfTextExtractor SEBELUM ditampilkan/disimpan — MURNI algoritma teks
(tanpa AI/jaringan), pola sama seperti MarkdownStructureCleaner (dipakai impor URL).
SENGAJA TIDAK memakai MarkdownStructureCleaner.clean() APA ADANYA — pipeline itu penuh heuristik
KHUSUS HALAMAN WEB (buang blok padat-link navigasi, potong boilerplate "baca juga"/"kebijakan
privasi", aturan per-domain Wikipedia/Brainly) yang tidak relevan sama sekali buat teks hasil
scan buku/dokumen cetak (tidak ada link markdown, tidak ada domain sumber) — malah berisiko
salah tembak (mis. buku yang kebetulan ada bagian "Lihat Juga" di daftar isi bisa ikut
terpotong). Cuma SATU bagiannya yang genuinely generik & aman dipakai ulang di sini:
[MarkdownStructureCleaner.fixListNumbering] (fungsi publik, bukan web-specific — merapikan
penomoran/sub-penomoran dari indentasi, berguna buat daftar isi/bab bernomor hasil OCR).
Ditambah 2 pembersihan generik ala-OCR di sini sendiri: (1) buang spasi tepi tiap baris dan
lipat 3+ baris kosong beruntun jadi 2 (ML Kit OCR sering ninggalin spasi liar di ujung baris &
jarak antar-baris yang tidak konsisten antar-halaman PDF), (2) tiap halaman HASIL SCAN yang
mengandung baris kosong doang kelihatan (gambar/halaman kosong yang gagal OCR) tetap
dipertahankan apa adanya — BUKAN dibuang — karena tidak ada cukup informasi buat membedakan
"halaman memang kosong" dari "OCR gagal total", dan membuang diam-diam bisa menyembunyikan
kegagalan OCR yang sebetulnya perlu diketahui pengguna.
TIDAK menyentuh akurasi OCR itu sendiri (ML Kit tetap apa adanya) — ini cuma TIDY hasilnya.
```

**`fun clean(raw: String): String {`**

```text
trimEnd() per baris SENGAJA (bukan trim() dua sisi, pola sama kayak
MarkdownStructureCleaner.collapseBlankLines) — spasi di AWAL baris adalah indentasi yang
dibaca fixListNumbering() di bawah buat sub-penomoran ("1.1", "2.3"); kalau ikut dibuang,
semua daftar bernomor hasil OCR kehilangan info tingkatnya dan jadi rata satu level.
```

## app/src/main/kotlin/com/ruangkerja/companion/ocr/PdfTextExtractor.kt

2.2.167: lapisan teks dibaca dulu untuk semua halaman (murah), jadi batas 50 halaman OCR ditolak sebelum OCR dimulai. Gagal membaca lewat PdfBox (termasuk kehabisan memori) berarti jatuh ke OCR. Teks di dalam gambar pada halaman yang sudah punya cukup teks tidak dibaca. Catatan lama di bawah soal PdfBox belum dikerjakan sudah tidak berlaku.

2.2.167: halaman dirender ke sisi terpanjang 2400 px (skala maksimal 4) agar huruf kecil terbaca; catatan batas 3000 px di bawah sudah tidak berlaku.

**`private const val MAX_DIMENSION_PX = 3000`**

```text
[FIX, 29 Okt — audit RENDAH #1] Batas sisi terpanjang bitmap HASIL upscale — PDF dengan
halaman berdimensi ekstrem (dibuat sengaja atau nggak) sebelumnya bisa minta alokasi
bitmap raksasa (page.width*2 x page.height*2 x 4 byte ARGB_8888) dan bikin OOM lokal pas
scan OCR-PDF. Jumlah halaman udah dibatasi (maks 30, di bawah) tapi dimensi per halaman
belum. Nilai 3000 longgar buat ukuran halaman wajar (A4 2x upscale ~1190x1684, jauh di
bawah ini) tapi tetap ngebatasin alokasi puncak ke ~36MB per bitmap — boleh disetel ulang
kalau ketemu kasus nyata yang perlu beda di device.
```

**`private const val MAX_PAGES = 50`**

```text
[UBAH, 23 Des — rencana "Rapikan OCR PDF" bagian D, 22 Des] Dinaikkan dari 30. Render+OCR
per halaman (bitmap penuh + ML Kit) perlu beberapa detik per halaman — 30 sering kurang
buat satu bab/modul utuh (dilaporkan sebagai salah satu titik lemah di
audit-menyeluruh-21des2026.md). 50 dipilih sebagai KEPUTUSAN JUDGMENT CALL, bukan angka
yang diukur dari waktu nyata di perangkat (BELUM DIUJI): cukup longgar buat sebagian besar
bab/modul, tapi sengaja tidak dihapus batasnya sama sekali — PdfTextExtractor masih
me-render SETIAP halaman jadi bitmap utuh lalu OCR satu-satu (bagian B/C dari rencana —
baca teks langsung dari layer teks PDF lewat PdfBox-Android, hindari render+OCR kalau PDF
sudah py teks asli — BELUM dikerjakan), jadi PDF yang jauh lebih panjang dari ini tetap
berisiko lambat/ANR di perangkat. Bila 50 halaman di perangkat nyata masih terlalu lambat
atau kurang, angka ini gampang disetel ulang satu tempat ini saja.
```

**`val scale = maxOf(1, minOf(2, MAX_DIMENSION_PX / maxOf(page.width, page.height, 1)))`**

```text
Upscale 2x kalau masih di bawah MAX_DIMENSION_PX, turun ke faktor lebih kecil
(minimal 1x, gak pernah pecahan di bawah itu) kalau 2x bakal ngelewatin batas.
```

**`OcrTextCleaner.clean(sb.toString())`**

```text
[BARU, 23 Des — rencana "Rapikan OCR PDF" bagian A] Dulu cuma .trim() keseluruhan —
spasi liar tiap baris & baris kosong berlebih antar-halaman (lazim dari OCR ML Kit)
dibiarkan apa adanya. OcrTextCleaner murni algoritma teks (tanpa AI), lihat berkas itu
kenapa TIDAK memakai MarkdownStructureCleaner.clean() penuh (pipeline itu khusus halaman web).
```

## app/src/main/kotlin/com/ruangkerja/companion/rag/ChunkRetrieval.kt

**`private const val CHUNK_TARGET_SIZE = 900`**

```text
── [BARU] Logic murni buat RAG (Diskusi grounded) — chunking teks materi jadi potongan yang
cocok buat embedding, dan cosine similarity buat cari yang paling relevan pas user nanya.
Sengaja dipisah dari network/ (yang manggil API) dan data/db/ (yang nyimpen) — file ini
PURE FUNCTION, gak nyentuh network/storage sama sekali, jadi gampang diverifikasi lewat
simulasi tanpa perlu device/API asli (sama kayak pola BlockManager.parseBlocks()). ──
```

**`// Titik potong "layak" minimal ada di separuh kedua window pencarian — kalau titik potong`**

```text
[KOREKSI, 11 Nov — "PLANNING IMPLEMENTASI RKR: PERBAIKAN RAG, CHUNKING, DAN AUTOMATIC
EMBEDDING" §1] chunkText() di bawah DULU cuma mecah per-paragraf (baris kosong) lalu
gabung-sampe-pas — tapi gak pernah ngecek apakah SATU paragraf sendirian udah lebih gede
dari CHUNK_TARGET_SIZE (mis. 1 paragraf 5.000 karakter tanpa baris kosong di tengahnya bisa
masuk JADI SATU chunk, lebih gede dari target). Helper di bawah (findBreakPoint +
splitOversizedParagraph) nutup celah itu: paragraf yang sendirian > CHUNK_TARGET_SIZE
dipecah DULU jadi beberapa potongan <= target, prioritas titik potong: baris
kosong > baris baru > akhir kalimat > spasi (sesuai urutan di dokumen §1), baru-kalau-gak-ada
satupun titik potong yang masuk akal (mis. 1 kata/URL panjang tanpa spasi) jatuh ke potongan
per-karakter. Tidak mengubah cosineSimilarity()/topKSimilar() di bawah sama sekali.
```

**`private const val MIN_SPLIT_RATIO = 0.5`**

```text
Titik potong "layak" minimal ada di separuh kedua window pencarian — kalau titik potong
terbaik yang ketemu ada di awal banget (mis. baris baru di karakter ke-5 dari window 900),
hasilnya jadi potongan mini yang nyisain hampir seluruh window gak kepake. Di bawah batas
ini, mending jatuh ke potongan per-karakter (lebih merata) daripada dipaksa ikut titik potong
yang kebetulan ada tapi jelek posisinya.
```

**`private fun findBreakPoint(text: String, limit: Int): Int? {`**

```text
Cari posisi potong terbaik di dalam `text` (cuma di window karakter 0 until [limit]),
prioritas: baris kosong (\n\n) > baris baru (\n) > akhir kalimat (. ! ? diikuti
spasi/akhir-window) > spasi mana pun. Null kalau gak ada satupun yang "layak" (lihat
MIN_SPLIT_RATIO) — caller lalu jatuh ke potongan per-karakter. Posisi yang dikembalikan
adalah index SETELAH karakter pemisahnya, jadi `text.substring(0, pos)` gak menyertakan
pemisah itu sendiri (aman buat langsung di-trim tanpa kehilangan kata).
```

**`private fun safeCharCut(text: String, limit: Int): Int {`**

```text
Posisi potong darurat per-karakter, dipakai cuma kalau findBreakPoint() gak nemu titik
potong layak sama sekali. Mundur 1 posisi kalau pas jatuh di tengah surrogate pair (emoji/
karakter astral Unicode) biar karakternya gak korup jadi dua tanda tanya lepas.
```

**`private fun splitOversizedParagraph(paragraph: String, maxSize: Int): List<String> {`**

```text
Pecah SATU paragraf yang sendirian udah > [maxSize] jadi beberapa potongan, masing-masing
dijamin <= [maxSize] (lihat bukti invariant di catatan chunkText()). Paragraf yang sudah
<= [maxSize] dikembalikan apa adanya (satu elemen, no-op) — jalur normal (bukan-kepanjangan)
sama sekali tidak kena perubahan ini.
```

**`private val BLANK_PARAGRAPH_BREAK = Regex("\n\\s*\n")`**

```text
[BARU, 30 Nov — audit efisiensi] Pemisah paragraf dibuat sekali, bukan tiap chunkText() dipanggil.
```

**`internal fun chunkText(text: String): List<String> {`**

```text
Pecah teks materi (markdown mentah) jadi beberapa chunk buat di-embed satu-satu. Dipisah
per PARAGRAF (baris kosong, niru pola parseBlocks() di editor) lalu digabung sampe deket
CHUNK_TARGET_SIZE karakter — chunk yang terlalu kecil (1 kalimat doang) kurang informatif
buat di-embed, kepotong kegedean (1 chunk = seluruh dokumen) bikin similarity search gak
presisi (embedding-nya jadi "rata-rata" terlalu banyak topik sekaligus). Target 900 karakter
itu kira-kira 1-2 paragraf materi kuliah/sekolah — bukan angka baku, keputusan awal yang
gampang di-tuning kalau hasil pencarian kerasa kurang pas.
[KOREKSI, 11 Nov] Paragraf yang SENDIRIAN udah > CHUNK_TARGET_SIZE sekarang dipecah dulu
lewat splitOversizedParagraph() sebelum ikut logika gabung-sampe-pas di bawah — jadi INVARIANT
"setiap chunk hasil akhir <= CHUNK_TARGET_SIZE" selalu terjaga, baik paragrafnya pendek
(digabung kayak biasa) maupun kepanjangan (dipecah dulu, baru masing-masing potongan ikut
digabung/dipisah kayak paragraf biasa).
```

**`internal fun topKSimilar(queryEmbedding: List<Float>, chunks: List<MaterialChunk>, k: Int)`**

```text
Cari [k] chunk paling mirip sama [queryEmbedding] dari [chunks] — brute-force (hitung
cosine similarity ke SEMUA chunk, urutin, ambil teratas). Buat jumlah chunk materi personal
(ratusan sampe rendah-ribuan), ini cepet — gak butuh index/database vektor beneran. Kalau
suatu saat jumlah chunk-nya udah jutaan, baru brute-force ini jadi bottleneck — jauh di
luar skala pemakaian app catatan personal.
```

## app/src/main/kotlin/com/ruangkerja/companion/report/ReportPdfBuilder.kt

**`data class ChapterReportData(`**

```text
Data satu bab yang udah diringkas buat laporan (jumlah materi/flashcard dihitung
sekali di ViewModel, bukan di sini, biar builder ini nggak nyentuh repo sama sekali —
murni fungsi rendering, gampang dipakai ulang buat renderer DOCX nanti).
```

**`object ReportPdfBuilder {`**

```text
Renderer PDF laporan belajar per-workspace, ditulis manual pakai android.graphics.pdf.PdfDocument
+ StaticLayout (API bawaan Android, TANPA dependency baru) — konsisten sama prinsip proyek ini
(full control, minim dependency luar). Paginasi otomatis: tiap blok teks diukur dulu tingginya,
kalau nggak muat di sisa halaman, halaman baru dibuka sebelum blok itu digambar.
```

**`private const val PAGE_W = 595`**

```text
A4 @ 72dpi
```

**`private fun loadImage(file: File): Bitmap? = try {`**

```text
Foto catatan yang diperkecil agar PDF dan memori tetap ringan; null bila berkasnya tidak ada atau rusak.
```

**`fun drawParagraph(text: String, size: Float, color: Int, bold: Boolean = false, spaceBefor`**

```text
indent (baru) — offset dari MARGIN kiri, dipakai buat nunjukkin kedalaman struktur
SECARA VISUAL (bukan cuma lewat nomor/font). Sebelumnya semua elemen (Bab, Materi,
heading, paragraf, bullet) rata di margin yang sama persis — makanya PDF-nya keliatan
"gepeng", nggak ada kesan menjorok padahal nomornya udah berjenjang (1 / 1.1 / 1.1.1).
```

**`fun drawQuoteBox(text: String, spaceAfter: Float = 8f) {`**

```text
── Kotak Contoh (blockquote) — kotak abu-abu dengan bar aksen di kiri, niru tampilan
di editor. Diukur dulu tingginya (StaticLayout) baru digambar, sama pola-nya kayak
drawParagraph. ──
```

**`fun drawTable(rows: List<List<String>>, spaceAfter: Float = 10f) {`**

```text
── Tabel — grid beneran (garis + sel), bukan teks pipe mentah. Kolom lebar SAMA RATA
(disederhanain, bukan auto-sizing per isi) — cukup buat tabel ringkasan, bukan DTP
presisi. Cek ruang per-BARIS (bukan per-tabel), jadi bisa kepotong halaman kalau
tabelnya panjang — header TIDAK diulang di halaman baru (disederhanain juga). ──
```

**`drawParagraph(ws.name, 22f, Color.BLACK, bold = true, spaceAfter = 4f)`**

```text
── Header ──
```

**`drawParagraph("Ringkasan Progres", 15f, Color.BLACK, bold = true, spaceAfter = 6f)`**

```text
── Ringkasan progres ──
```

**`drawParagraph("Rincian Bagian", 15f, Color.BLACK, bold = true, spaceAfter = 8f)`**

```text
── Rincian bab — isi CATATAN LENGKAP tiap materi (bukan cuplikan ringkasan AI lagi,
permintaan user), dengan penomoran bertingkat: 1 = bab, 1.1 = materi, 1.1.1 = heading
(Judul/H1) di dalam isi materi. Heading level 2 (Subjudul) ditebalin tapi TANPA nomor
sendiri, biar penomorannya gak sampe 4 tingkat. ──
```

**`parseMdLines(mat.content).forEach { line ->`**

```text
Heading di konten materi bisa H1 ATAU H2 (dua-duanya yang didukung
editor & AiPrompts.MARKDOWN_RULES app ini). H3+ cuma mungkin muncul
dari konten hasil impor URL (Jina Reader), bukan dari editor/AI sendiri
— tetap ditangani biar gak pecah, tapi disederhanain satu gaya (jangan
sampai kelihatan lebih penting dari H2, sesuai prinsip "kedalaman
heading harus sesuai kebutuhan, bukan sekadar ukuran font berjenjang
tanpa arti"). Sebelumnya H2 s.d. H6 SEMUA dirender identik (11f/abu),
nol pembeda — sekarang H1 > H2 > H3+ jelas beda, tanpa nambah level
penomoran baru (matNum.subNum di H1 aja, biar gak lebih dari 3 tingkat
nomor: Bab.Materi.Heading).
Daftar bernomor ("1. item") sebelumnya ke-flatten jadi bullet titik
kayak daftar biasa — sekarang dirender pakai angka urut beneran
(di-hitung ulang di sini, BUKAN dipakai angka aslinya dari teks, biar
tetap rapi kalau AI/user penomorannya kurang presisi). orderedNum
di-reset ke 0 tiap kali runtun bullet-bernomornya keputus (ganti jadi
paragraf/heading/bullet-biasa/dll), biar list KEDUA di materi yang sama
mulai dari 1 lagi, bukan nyambung dari list pertama.
indent 32 buat heading/paragraf isi materi (satu tingkat lebih dalam
dari judul Materi yang 16), 44 buat bullet (satu tingkat lagi di bawah
paragraf) — biar keliatan menjorok sesuai kedalamannya, bukan rata semua.
```

**`if (data.tasks.isNotEmpty()) {`**

```text
── Daftar tugas ──
```

**`fun build(context: Context, data: WorkspaceReportData): File {`**

```text
Perilaku LAMA — tulis ke cache internal, buat di-share sementara lewat FileProvider.
Dipertahanin apa adanya kalau suatu saat butuh alur share lagi.
```

**`fun buildToDocuments(context: Context, data: WorkspaceReportData): Uri? {`**

```text
BARU — simpen LANGSUNG ke folder publik Documents/Ruang Kerja/ lewat MediaStore, biar
permanen & keliatan di file manager biasa (bukan cache sementara buat di-share). Butuh
API 29+ (Android 10) — MediaStore.MediaColumns.RELATIVE_PATH gak ada di API sebelum itu.
Cek versi di RUNTIME (bukan cuma @RequiresApi) biar aman walau minSdk project di bawah 29.
Gak butuh permission tambahan — nulis file BARU lewat MediaStore selalu diizinkan tanpa
WRITE_EXTERNAL_STORAGE, izin itu cuma buat modifikasi file MILIK APP LAIN.
```

**`private sealed class MdLine {`**

```text
Bersihin syntax markdown dasar dari ringkasan AI biar kebaca polos di cuplikan PDF —
bukan renderer lengkap kayak MarkdownRenderer.kt, cuma buat teks pendek satu paragraf.
── Parser markdown SANGAT ringan, khusus buat render laporan ini — beda tujuan dari
parseBlocks() di editor/ (itu bikin RichTextState buat Compose, laporan ini gak nyentuh
Compose sama sekali). Ngenalin heading (#/##), paragraf, Tabel, dan Kotak Contoh (quote)
sebagai blok terpisah, masing-masing dirender caranya sendiri (lihat drawTable/
drawQuoteBox di render()). ──
```

**`private val bulletRegexMd = Regex("^\\s*(?:[-*•▪◦]|\\d+[.)])\\s+")`**

```text
Regex bullet — SAMA pola-nya kayak bulletRegex di util/MindMapParser.kt (dash, asterisk,
bullet char, atau list bernomor), biar konsisten ngenalin format list di seluruh app.
```

**`private val MD_HEADING_LINE = Regex("^(#{1,6})\\s+(.*)")`**

```text
[BARU, 30 Nov — audit efisiensi] Regex dibuat sekali; dulu dibuat ulang tiap baris/teks saat membuat PDF.
```

**`private val orderedMarkerRegexMd = Regex("^\\s*\\d+[.)]\\s+")`**

```text
Sub-pola KHUSUS buat bedain "1. item" (bernomor) dari "- item"/"• item" (bullet biasa) —
dua-duanya kena bulletRegexMd, tapi cuma yang ini yang harus dirender sebagai daftar
bernomor (bukan diratain jadi titik semua kayak sebelumnya).
```

**`private val stripLeadingLabelMd = Regex("^(?:\\d+|[A-Za-z])[.)]\\s+")`**

```text
Label "1. "/"2) "/"A. " dst yang kadang ditempel AI SENDIRI di teks heading (ikutin
AiPrompts.MARKDOWN_RULES) — dibuang dari judul sebelum dirender, biar gak numpuk sama
nomor hierarki (matNum.subNum) yang di-generate ReportPdfBuilder sendiri.
```

**`private fun parseMdLines(raw: String): List<MdLine> {`**

```text
Deteksi baris tabel/pemisah/kutipan (isTableRow, isTableSeparator, isQuoteLine) DIPAKAI BERSAMA dengan
parser editor (BlockManager) lewat util/MarkdownLines.kt — sebelumnya diduplikasi di sini biar report/
tidak bergantung ke editor/, sekarang tempat netralnya util/. Cell-parsing-nya (parseTableLines)
DI-IMPORT dari TableEditor.kt, bukan diduplikasi, soalnya itu logic yang lebih substansial
(splitting per sel) — biar sekali sumber.
[FIX, 21 Nov — Kelompok A audit SOLID] stripQuotePrefix (buang "> " dari baris kutipan) juga
udah pindah ke util/MarkdownLines.kt, nutup DRY-violation yang sebelumnya ada di sini (dulu
diketik ulang 2x inline). Versi di util ini PUNYA SENDIRI (bukan reuse punya BlockManager.kt
yang private) — lihat catatan panjang di definisinya soal perbedaan whitespace-handling.
```

**`val buf = StringBuilder()`**

```text
Buffer generik buat blok yang lagi "terbuka" — bisa paragraf ATAU satu item bullet.
Sebelumnya cuma ada SATU buffer tanpa status (selalu jadi Para), jadi baris bullet
ikut ketelen dan digabung rata sama baris paragraf biasa → semua list flatten jadi
satu paragraf. Sekarang statusnya dilacak (bufIsBullet), dan baris bullet BARU selalu
nutup dulu blok sebelumnya (apa pun jenisnya) sebelum mulai item baru — jadi tiap
bullet jadi MdLine.Bullet sendiri-sendiri, bukan nyambung ke tetangganya.
```

**`val quoteLines = mutableListOf(stripQuotePrefix(line))`**

```text
[FIX, 21 Nov — Kelompok A audit SOLID, DRY] Dulu diketik ulang inline di sini
(`line.removePrefix(">").trim()` / `lines[j].trim().removePrefix(">").trim()`),
sekarang pakai stripQuotePrefix() bersama dari util/MarkdownLines.kt — nol
ubahan hasil (fungsi barunya persis disalin dari ekspresi inline yang lama,
lihat catatan panjang di definisinya soal kenapa BUKAN reuse punya
BlockManager.kt).
```

**`result.add(MdLine.Heading(headingMatch.groupValues[1].length, stripLeadingLabelMd.replace(`**

```text
stripLeadingLabelMd buang label "1. "/"2) "/"A. " dst yang AI tempel sendiri
di teks heading (sesuai AiPrompts.MARKDOWN_RULES) — TANPA ini, hasilnya
dobel sama nomor hierarki yg di-generate render()-nya sendiri (kejadian
beneran: "1.1.1 1. Apa Itu Akuntansi?"). Sekarang cuma nomor hierarki yang
tampil, judul aslinya bersih.
```

**`flushBuf()`**

```text
Baris bullet baru → tutup blok sebelumnya dulu (Para ATAU Bullet lain),
baru buka item bullet baru.
```

**`if (buf.isNotEmpty()) buf.append(" ")`**

```text
Lanjutan baris tanpa marker: nyambung ke blok yang lagi terbuka (paragraf
biasa, ATAU bullet yang teksnya wrap ke baris berikutnya tanpa marker baru).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/assets/ImageVectorRecolor.kt

**`internal fun ImageVector.recolored(map: (Color) -> Color): ImageVector {`**

```text
[BARU, 6 Des — v2.2.112] Menyalin ImageVector dengan setiap warna isi/garis polos (SolidColor)
dilewatkan ke [map]; bentuk, ukuran, dan properti garis tidak berubah. Dipakai untuk mewarnai
ulang ilustrasi Empty State dari satu berkas XML sumber (lihat RkrIllustrationPalette).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/assets/RkrContentPreview.kt

**`enum class RkrContentPreview(@DrawableRes val res: Int) {`**

```text
[BARU, 6 Des — v2.2.112] 9 Content Preview RKR (ubin raster WebP Lossless 192x192 px =
96dp pada xhdpi, `res/drawable-xhdpi/tile_*.webp`; tidak ada duplikat PNG/WebP bernama sama).
Latar ubin sudah menyatu di gambar (gelap), jadi dipakai sebagai gambar utuh, tidak diberi tint.
```

**`@Composable`**

```text
Ukuran asli aset 96dp; boleh diperkecil (mis. 40.dp untuk baris daftar) — perubahan ukuran skala-turun saja.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/assets/RkrIcon.kt

**`enum class RkrIcon(@DrawableRes val res: Int) {`**

```text
[BARU, 6 Des — v2.2.112, integrasi RKR Asset Library v1] Katalog ikon UI RKR (31 ikon Asset Library v1 + 54 ikon tambahan v2.2.113 + 12 ikon v2.2.115) (VectorDrawable
`res/drawable/ic_*.xml`). Satu sistem ikon untuk semua tema: bentuk, siluet, dan maknanya tetap,
warna SELALU ditentukan pemanggil lewat `tint` (garis ikon berwarna putih di berkas XML, tanpa
`android:tint` statis), sehingga mengikuti tema/aksen aplikasi apa adanya.
Pemakaian: `Icon(RkrIcon.Home.vector(), contentDescription, tint = AppAccent)`.
Ikon garis saja (tanpa varian terisi); status aktif dibedakan lewat warna oleh pemanggil.
Aturan penamaan: nama resource `ic_<nama>` snake_case = entri enum PascalCase di bawah.
```

**`Home(R.drawable.ic_home),`**

```text
Navigasi
```

**`Folder(R.drawable.ic_folder),`**

```text
Ruang Kerja / Bab
```

**`ContentMateri(R.drawable.ic_content_materi),`**

```text
Jenis isi Bab
```

**`Add(R.drawable.ic_add),`**

```text
Aksi
```

**`Success(R.drawable.ic_success),`**

```text
Status
```

**`ChevronRight(R.drawable.ic_chevron_right),`**

```text
[BARU, v2.2.113] 54 ikon tambahan, digambar dengan gaya yang sama (24 dp, garis 1,75, ujung bulat)
Panah dan buka-tutup
```

**`Sparkles(R.drawable.ic_sparkles),`**

```text
Aksi, pilihan, berkas, tampilan, akun
```

**`Bell(R.drawable.ic_bell),`**

```text
Status, notifikasi, sinkron
```

**`Link(R.drawable.ic_link),`**

```text
Berkas dan lampiran
```

**`Bold(R.drawable.ic_bold),`**

```text
Toolbar editor
```

**`Flag(R.drawable.ic_flag),`**

```text
v2.2.115 — ikon untuk sisa pemakaian Material
```

**`Lock(R.drawable.ic_lock);`**

```text
v2.2.125 — gembok untuk kolom kata sandi di form masuk dengan email
```

**`@Composable`**

```text
ImageVector dari resource ikon — dipakai langsung oleh `Icon(...)` atau parameter bertipe ImageVector yang sudah ada.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/assets/RkrIllustration.kt

**`enum class RkrIllustration(@DrawableRes val res: Int) {`**

```text
[BARU, 6 Des — v2.2.112; 7 ilustrasi ditambah 7 Des — v2.2.115] 13 ilustrasi Empty State RKR (VectorDrawable 200x160dp,
`res/drawable/es_*.xml`). Warnanya dipetakan ulang ke token tema saat digambar
(lihat RkrIllustrationPalette), jadi tampil benar di mode Terang/Gelap dan semua aksen.
Tidak memakai `drawable-night/`: mode tema aplikasi dipilih di dalam aplikasi (ThemeMode),
bukan mengikuti konfigurasi malam sistem, sehingga qualifier `-night` tidak akan ikut berganti.
```

**`EmptyActivity(R.drawable.es_07_empty_activity),`**

```text
[BARU, 7 Des — v2.2.115] 7 ilustrasi tambahan, digambar dengan gaya dan palet yang sama.
```

**`@Composable`**

```text
Palet ilustrasi saat ini, diturunkan dari token tema (Terang: permukaan putih; Gelap: permukaan abu).
```

**`@Composable`**

```text
Ukuran bawaan aset 200x160dp; ubah lewat [modifier] bila perlu (mis. `Modifier.size(...)`).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/assets/RkrIllustrationPalette.kt

**`@Immutable`**

```text
[BARU, 6 Des — v2.2.112] Pemetaan 6 warna tertanam di ilustrasi Empty State RKR (`es_*.xml`,
dirancang untuk tema gelap-hijau) ke token tema aplikasi, supaya ilustrasi mengikuti mode
Terang/Gelap DAN aksen yang dipilih (dan kelak tema Nusantara/International) dari SATU berkas
sumber. Logika ini murni (tanpa Android/Compose runtime) sehingga bisa diuji unit.
Peran tiap warna sumber:
- 232825 → permukaan (isi kartu/bidang)
- 173A2E → isi bernuansa aksen (permukaan dicampur aksen; opak supaya bentuk bertumpuk tidak tembus)
- 3FD6A0 → aksen utama
- 9BC4AE → garis lembut bernuansa aksen (aksen dicampur teks)
- 46504A → garis netral (permukaan dicampur teks redup)
- 5E8A74 → titik hias redup (aksen dicampur permukaan)
Warna di luar enam ini diteruskan apa adanya.
```

**`fun from(surface: Color, text: Color, textMuted: Color, accent: Color): RkrIllustrationPal`**

```text
Turunan dari 4 token tema: permukaan, teks, teks redup (opak), dan aksen.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/AddTaskSheet.kt

**`private val AddTaskReminderPresets = listOf(30 to "30 mnt", 60 to "1 jam", 1440 to "1 hari`**

```text
[UPDATE, 26 Nov] Catatan di bawah soal "TaskScreen.kt TETAP ADA" sudah BASI — TaskScreen.kt
dikosongkan & rute "tasks" dihapus (permintaan William: semua logic pindah ke Jadwal). Satu-satunya
pemanggil AddTaskSheet sekarang JadwalScreen.kt.
[BARU, 25 Nov — permintaan William: "Tambah fitur kelola Tugas penuh di Jadwal", salah satu
dari 2 opsi yang ditawarkan buat "gabungin Todo List ke Jadwal jadi satu tempat", dipilih
LANGSUNG oleh William lewat pilihan eksplisit — BUKAN opsi "jadiin JadwalScreen satu-satunya
pintu", jadi `TaskScreen.kt` (tab "Tugas") TETAP ADA APA ADANYA, cuma sekarang `JadwalScreen.kt`
JUGA bisa dipakai buat nambah Tugas baru, bukan cuma Agenda (ScheduleEntry).
File ini EKSTRAKSI MURNI (bukan tulis ulang) dari seluruh isi blok `if (showAdd)` di
`TaskScreen.kt` SEBELUM ronde ini — logic form/validasi/permission/OAuth-nya NOL diubah, cuma
dipindah dari "nested di dalam TaskScreen" jadi "composable publik berdiri sendiri" biar bisa
dipanggil dari 2 layar (persis pola yang sama dipakai 21-22 Nov buat `ScheduleEntryDialog`/
`JadwalEntryRow`, pindah dari WorkspaceListScreen.kt ke CommonComponents.kt biar JadwalScreen.kt
bisa pinjam — preseden itu sudah terbukti aman/dikonfirmasi build sukses).
[KEPUTUSAN PENTING — kenapa TIDAK sekalian ekstrak permission-launcher buat baris Tugas YANG
SUDAH ADA (toggle kalender/pengingat di TaskRow, TaskScreen.kt)] Plumbing
ensureCalendarPermission/ensureNotificationPermission/ensureGoogleCalendarAccess dipakai DUA
tempat di TaskScreen.kt — (a) form tambah-Tugas ini, DAN (b) aksi overflow-menu di baris Tugas
yang SUDAH ADA (sinkron-kalender/pengingat utk Tugas lama). Menyatukan keduanya ke satu sumber
akan berarti menyentuh ulang jalur (b) yang SUDAH JALAN & SENSITIF (OAuth Google Calendar) demi
alasan DRY semata — resikonya TIDAK sepadan buat ronde ini. Jadi file ini py COPY plumbing-nya
sendiri (independen, dipakai HANYA buat form tambah-Tugas), sementara TaskScreen.kt
MEMPERTAHANKAN salinan plumbing-nya sendiri (nol diubah) buat jalur (b). Duplikasi ini SENGAJA,
bukan kelupaan — ditulis eksplisit di CHANGELOG.
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
Sheet "Tugas Baru" — form lengkap (judul/deskripsi/deadline/prioritas/Ruang Kerja opsional/
sinkron-kalender/pengingat), dipakai TaskScreen.kt (tab "Tugas", perilaku lama) DAN
JadwalScreen.kt (BARU, lewat menu "+" 2-pilihan Agenda/Tugas). Pure callback-based — fungsi
ini NOL tahu soal AppViewModel, pemanggil yang nentuin apa yang terjadi pas "Tambah" dipencet
(`onAdd`) dan apa yang terjadi kalau Google Calendar gagal diakses (`onCalendarUnavailable`,
nerima pesan buat ditampilkan pakai snackbar MILIK layar pemanggil sendiri — sheet ini sendiri
TIDAK punya SnackbarHost, biar nggak ada masalah pesan ke-render di dalam modal sheet).
```

**`initialWorkspaceId: String? = null`**

```text
[BARU, v2.2.149] Ruang Kerja yang sudah terpilih saat lembar dibuka dari layar Ruang Kerja.
```

**`var pendingAfterDate by remember { mutableStateOf<(() -> Unit)?>(null) }`**

```text
Opsi yang diketuk sebelum ada tanggal; dijalankan setelah tanggal dipilih.
```

**`var pendingCalGrant by remember { mutableStateOf<(() -> Unit)?>(null) }`**

```text
Penjaga izin kalender/notifikasi + OAuth Google Calendar — SALINAN independen dari yang ada
di TaskScreen.kt (lihat catatan panjang di atas file ini soal kenapa tidak disatukan).
```

**`is GoogleCalendarAuth.AuthOutcome.NeedsConsent -> {}`**

```text
gak mungkin balik NeedsConsent lagi dari sini
```

**`ModalBottomSheet(`**

```text
[FIX, referensi desain William] ModalBottomSheet niru referensi: ikon di kiri tiap field,
garis tipis di bawah sebagai pemisah (bukan kotak numpuk), Prioritas jadi teks+garis-bawah
(bukan chip), Ruang Kerja dipencet buka picker sendiri (bukan chip inline).
```

**`if (deadline.isBlank()) { pendingAfterDate = { showTimePicker = true }; showDatePicker = t`**

```text
Jam butuh tanggal: pilih tanggal dulu, lalu pemilih jam terbuka.
```

**`@Composable`**

```text
── Pola field "ikon di kiri, label di atas kontennya, garis tipis di bawah" — dipindah apa
adanya dari TaskScreen.kt (dulu `TaskFieldRow`, private di sana) biar dipakai bareng di sini. ──
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
Picker Ruang Kerja sebagai bottom sheet terpisah — dipindah apa adanya dari TaskScreen.kt.
```

**`@Composable`**

```text
Baris toggle reusable buat opsi kalender/pengingat — dipindah apa adanya dari TaskScreen.kt.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/CommonComponents.kt

**`data class CardMenuAction(`**

```text
── CardOverflowMenu — menu titik tiga reusable buat card apapun. Dulu DropdownMenu (bubble
mengambang deket ikon), sekarang ModalBottomSheet (nyelip dari bawah, kayak referensi Drive
yang dikasih user) — dipicu SAMA PERSIS dari 2 jalur yang udah ada (tap titik tiga ATAU
tekan-lama item), soalnya keduanya udah sama-sama cuma nge-toggle `expanded` dari luar.
```

**`action.onClick()`**

```text
Jalanin aksinya duluan (langsung, kayak versi DropdownMenu
lama), animasi nutup sheet-nya nyusul di belakang.
```

**`@OptIn(ExperimentalFoundationApi::class)`**

```text
── AppCard — warm surface, soft shadow, radius dari token Radius.card ────
```

**`@Composable`**

```text
── IconBox — accent-soft bg ──────────────────────────────
```

**`@Composable`**

```text
── Pill / badge ──────────────────────────────────────────
```

**`@Composable`**

```text
── Section label ─────────────────────────────────────────
```

**`@Composable`**

```text
── PrimaryBtn ────────────────────────────────────────────
[UBAH, 19 Okt — ronde 4/4 redesign popup] Tambah `trailingIcon` (default false = PERSIS
perilaku lama, ikon di KIRI teks) — dibutuhkan buat tombol "Pindahkan →" di popup saran
draft (ikon panah di KANAN teks). Parameter baru di-taruh di AKHIR daftar, jadi semua
pemanggil lain yang udah ada tetap jalan tanpa ubahan.
```

**`@Composable`**

```text
── GhostBtn ──────────────────────────────────────────────
```

**`@Composable`**

```text
── AppInput ──────────────────────────────────────────────
```

**`keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.found`**

```text
[BARU, 8 Des — v2.2.118, login baru] Untuk kolom email dan kata sandi. Bawaan = perilaku lama (tidak ada pemakai lama yang berubah).
```

**`leading: (@Composable () -> Unit)? = null,`**

```text
[BARU, 12 Des — v2.2.125, form masuk email] Ikon di kiri kolom dan sudut yang bisa diubah. Bawaan = perilaku lama.
```

**`caps: TextCaps = TextCaps.Sentences`**

```text
[BARU, 14 Des — v2.2.130] Huruf kapital otomatis. Bawaan = awal kalimat; judul/nama memakai Words; email, kata sandi, URL, pencarian memakai None.
```

**`@Composable`**

```text
── AppInputFlat — versi TANPA kotak/latar dari AppInput di atas. AppInput SENGAJA
dibiarin apa adanya (masih dipakai ~16 tempat lain di app ini) — field baru ini
buat dialog yang mau ikutin arah yang udah dimulai DraftEditorOverlay
(WorkspaceListScreen.kt: "dulu dialog kecil AppInput berkotak... sekarang TANPA
kotak/border, mirip rasa nulis di notebook beneran"). Bedanya sama draft: di sini
ada beberapa field berdekatan dalam satu dialog, jadi tetap dikasih garis tipis di
bawah tiap field (bukan kotak PENUH) — biar tetap ada pemisah antar-field tanpa
balik jadi "kotak-kotak numpuk". ──
```

**`@Composable`**

```text
── EmptyState — dashed card + badge ikon, dipakai buat semua kondisi "belum ada
data". EmptyIconBadge dipisah dari EmptyView supaya bisa dipakai berdiri sendiri
di tempat yang udah punya struktur/tombol sendiri (Mind Map, Diskusi, Search) —
biar nggak numpuk kartu di dalam kartu, tapi ikonnya tetap konsisten se-app. ──
```

**`@Composable`**

```text
Entrance halus (fade + scale) — bikin elemen kosong kerasa "muncul dengan sengaja"
pas layar dibuka, bukan cuma nongol diem kayak elemen statis biasa. Dipisah dari
EmptyView supaya dipakai bareng oleh tempat yang cuma pakai EmptyIconBadge polos
tanpa card (Mind Map, Diskusi, Search) — biar transisi masuknya konsisten se-app.
```

**`illustration: RkrIllustration? = null`**

```text
[BARU, 6 Des — v2.2.112] Ilustrasi Empty State RKR (opsional); bila diisi, menggantikan lencana ikon.
```

**`if (actionLabel != null && onAction != null) {`**

```text
Ajakan bertindak langsung di kartu kosong — bukan cuma nunjukin kondisi kosong,
tapi juga jalan pintas buat ngisinya, tanpa harus nyari tombol lain di layar.
```

**`@Composable`**

```text
── EmptyHint — versi ringkas satu baris, buat sub-bagian kecil di tengah halaman
yang udah rame konten lain (mis. daftar ringkas di dalam kartu Progress) — EmptyView
penuh bakal kelihatan numpuk kartu-dalam-kartu kalau dipasang di situ. ──
```

**`private fun Modifier.border(width: Dp, color: Color, shape: RoundedCornerShape, pathEffect`**

```text
Helper for dashed border
```

**`@Composable`**

```text
── AppDialog ─────────────────────────────────────────────
[UBAH, 19 Okt — ronde 4/4 redesign popup] Tambah `icon` opsional (default null = PERSIS
perilaku lama, tanpa badge). Diselipin SEBELUM `content` (bukan sesudah) tapi tetap AMAN
buat semua ~18 pemanggil `AppDialog` yang ada di app ini (dicek satu-satu) — semuanya
manggil dengan persis 2 argumen posisi (title, onDismiss) + trailing lambda buat content,
gak ada yang lewatin argumen posisi ke-3, jadi `icon` otomatis jatuh ke default null dan
trailing lambda tetap ke-bind ke `content` (parameter TERAKHIR) seperti biasa.
```

**`@Composable`**

```text
── Sebagian HP (terutama Honor/Magic OS dengan kamera punch-hole) ngelaporin
tinggi status bar yang jauh lebih gede dari yang keliatan aslinya, bikin header
keliatan ngambang jauh dari atas layar. Batasin maksimal 32dp — cukup buat nutupin
status bar HP kebanyakan, tapi nggak bakal se-berlebihan itu di HP yang "ngaku" lebih. ──
```

**`@Composable`**

```text
── AppHeader — matches reference header ──────────────────
```

**`titleContent: (@Composable () -> Unit)? = null,`**

```text
── [BARU] Slot opsional buat GANTI area judul jadi composable custom (misal field yang
bisa diketik langsung), bukan cuma Text. Default null = PERSIS PERILAKU LAMA (Text
biasa) — semua ~15 pemanggil AppHeader yang lain di app ini TETAP jalan tanpa ubahan.
Dipake NotebookEditor.kt biar judul materi bisa diedit LANGSUNG di header, gak perlu
field terpisah lagi di badan halaman. ──
```

**`@Composable`**

```text
── EntranceItem — fade + slide up ───────────────────────
```

**`data class SpeedDialItem(val label: String, val icon: ImageVector, val onClick: () -> Unit`**

```text
── SpeedDialFab ──────────────────────────────────────────
```

**`@Composable`**

```text
Tombol ikon polos 38dp (header & toolbar). [DIGABUNG, audit duplikasi 2 Okt] Dulu HeaderIconBtn
(WorkspaceListScreen) dan DraftToolbarBtn (DraftEditor) dua salinan identik yang beda cuma ukuran ikon
(20dp vs 19dp); keduanya sekarang pembungkus satu baris yang memanggil ini.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/EditorBlockList.kt

**`// ── EditorBlockList (BARU v84) — seluruh loop render blok (Teks/Quote/Tabel) + tap-catch`**

```text
[PECAH, 4 Des — audit SOLID SRP, langkah 1] Dipindah apa adanya dari NotebookEditor.kt (dulu private
di berkas itu; kini internal karena beda berkas). Isi dan komentar tidak diubah; hanya modifier
`private` menjadi `internal`. Tanggung jawab berkas ini: menggambar daftar blok (Teks/Kotak Contoh/Tabel),
area ketuk kosong, dan pil status simpan/AI.
```

**`@Composable`**

```text
── EditorBlockList (BARU v84) — seluruh loop render blok (Teks/Quote/Tabel) + tap-catcher
area kosong + status auto-save floating, DIPISAH dari NotebookEditor buat fix "cursor/
seleksi berat pas drag". AKAR MASALAH yang ketemu: di NotebookEditor, baris baca
activeState.currentSpanStyle/currentHeadingStyle/isUnorderedList/dst (buat nyalain tombol
toolbar sesuai posisi kursor) ada di SCOPE COMPOSABLE YANG SAMA kayak seluruh loop blok ini
— dan properti-properti itu BERUBAH TIAP FRAME pas nge-drag seleksi (bukan cuma pas ganti
blok). Karena gak ada BATAS composable antara pembacaan itu sama loop blok, Compose kepaksa
nyusurin ULANG SELURUH isi loop (walau isi tiap blok akhirnya di-skip individual) tiap kali
itu kejadian — biayanya numpuk sebanding jumlah blok di dokumen, jalan di TIAP FRAME drag.
Motong jadi composable terpisah kayak di bawah ini bikin Compose bisa SKIP manggil ulang
SELURUH function ini kalau parameter-nya (blocks/focusedBlockIndex/liveText/dst) gak
beneran berubah — toolbar di NotebookEditor tetep recompose tiap drag (WAJAR, dia emang
harus nampilin status format live), tapi EditorBlockList di bawah TIDAK IKUT KETARIK lagi.
PARAMETER PENTING: onFocusBlock & onCommitSlash HARUS lambda yang di-`remember` stabil dari
pemanggil (lihat NotebookEditor) — bukan lambda inline biasa, soalnya lambda baru tiap
recomposition bikin Compose ngira parameter-nya "beda" walau isinya sama, yang balikin lagi
masalah yang mau difix. `blocks` (SnapshotStateList) & `blockManager` (class biasa yang
di-remember sekali di NotebookEditor) udah stabil dengan sendirinya, gak perlu perlakuan
khusus.
key(block.id) di tiap iterasi: identitas eksplisit per blok (BUKAN cuma posisi index) buat
Compose — biar insert/hapus blok di tengah dokumen (Tabel/Kotak Contoh) gak bikin state
blok-blok SETELAHNYA (FocusRequester/BringIntoViewRequester yang udah di-remember(block.id))
ketuker slot-nya. Sejalan sama pola remember(block.id) yang emang udah dipake dari awal,
cuma sekarang ditegasin di level composable-nya juga.
CATATAN JUJUR: fix ini ngilangin biaya "nyusurin semua blok tiap frame drag" di LEVEL APP.
KALAU habis ini di-test di HP masih kerasa berat, itu artinya sisa bebannya emang dari
DALEM BasicRichTextEditor sendiri (kerja internal library ngitung ulang layout/annotated
string tiap event seleksi, di LUAR kendali kode kita) — baru di titik itu opsi (a) balik ke
markdown-mentah+preview jadi relevan lagi. Coba fix ini dulu sebelum mikir opsi (a). ──
```

**`BoxWithConstraints(modifier) {`**

```text
[FIX8] Box -> BoxWithConstraints — maxHeight dari sini dipakai buat tinggi minimum blok
Teks TERAKHIR di bawah (gantiin angka tebakan 400dp yang kebukti nyisain "zona mati" di
draft/materi yang isinya dikit — user ngirim tangkapan layar nunjukin persis batasnya).
```

**`val availableHeight = maxHeight`**

```text
[FIX9] Ditangkep ke val biasa DI SINI — BoxWithConstraintsScope.maxHeight ke-blok
Kotlin (@LayoutScopeMarker) kalau diakses implisit dari DALAM scope lain (ColumnScope
dari Column{} di bawah). Val Dp biasa gak punya masalah itu.
```

**`val keyboardController = LocalSoftwareKeyboardController.current`**

```text
[FIX5] Buat blok Quote (BasicRichTextEditor, Compose murni — beda dari Block.Text yang
native EditText di atas) — requestFocus() doang gak jamin IME kebuka LAGI kalau View
ini UDAH "focused" dari sebelumnya (IME ditutup manual gak ngilangin fokus Compose-nya
juga). Diminta muncul eksplisit lewat keyboardController.show() sekalian.
```

**`Box(`**

```text
── Tap di area KOSONG (di bawah/sekitar konten, gak kena blok mana pun) =
fokus ke blok teks TERAKHIR, kursor ke UJUNG teksnya — niru "klik di bawah
baris terakhir" ala Word, biar gak harus presisi nge-tap pas di teksnya.
DI BELAKANG (Z-order sebelum) Column konten — tap yang KENA blok asli tetap
ditangani blok itu sendiri duluan (blok di depan/atas selalu menang), ini
cuma nadah tap yang "tembus" karena gak ada apa-apa di posisi itu. ──
```

**`val seenBlockIds = HashSet<BlockId>()`**

```text
Hardening key(block.id) — SARAN AUDIT: id di-generate UUID lewat newId()/textBlock()/
quoteBlock() di BlockManager, jadi HARUSNYA selalu unik — tapi itu cuma dijaga lewat
DISIPLIN di semua call site pembuatan Block, bukan jaminan struktural. key() Compose
MEWAJIBKAN key unik antar-saudara di scope yang sama; kalau suatu saat ada jalur baru
yang somehow ngasih id yang udah kepake (mis. undo/redo restore snapshot lama, fitur
duplicate-block, atau nanti pull dari sync cloud yang bawa id yang udah ada di lokal),
Compose CRASH KERAS ("Key ... was already used"), bukan cuma glitch kecil.
Guard ini: kalau ketemu id yang somehow udah muncul sebelumnya di render PASS ini,
block yang duplikat jatuh ke key gabungan sama index (kehilangan continuity state-nya
doang, mis. posisi fokus/scroll blok itu) alih-alih bikin SELURUH layar crash. Jalur
normal (id selalu unik, kondisi hari ini) sama sekali gak kepengaruh — tetep key murni
block.id kayak sebelumnya.
```

**`Box(Modifier.fillMaxWidth()) {`**

```text
BasicRichTextEditor DIGANTI NativeTextField (v90, mesin EditText native
— lihat NativeTextField.kt) — placeholder-nya masih pola sama, dicek dari
liveText yang confirmed reaktif, bukan baca state langsung.
```

**`modifier = Modifier`**

```text
[FIX7]+[FIX8] Blok Teks TERAKHIR dikasih tinggi minimum =
SISA RUANG BENERAN (maxHeight dari BoxWithConstraints,
bukan angka tebakan lagi) — tap di ruang kosong bawah jadi
tap ASLI ke EditText native ini (touch->focus->IME bawaan
Android, TERBUKTI reliable), bukan lewat requestFocus()
terprogram doang yang ternyata gak cukup buat manggil
keyboard balik walau fokus/kursor Compose-nya kepindah
(lihat NativeTextField.kt [FIX5]/[FIX6] — itu tetep
dipertahankan sebagai jaring pengaman kasus tepi).
```

**`LaunchedEffect(isFocused, focusRequestSeq) {`**

```text
[FIX5] Ditambah focusRequestSeq sebagai key kedua — dulu cuma
LaunchedEffect(isFocused), jadi kalau blok INI SAJA yang di-tap
ulang (isFocused TETEP true dari awal, gak pernah balik false),
efek ini gak pernah restart & requestFocus() gak pernah kepanggil
lagi. focusRequestSeq naik tiap ada permintaan fokus baru dari
onFocusBlock (lihat NotebookEditor), walau ke blok yang sama.
```

**`val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManag`**

```text
[FIX6] Jaring pengaman: panggilan tegas SHOW_FORCED
langsung, buat jaga-jaga keyboardController.show() di
internal-nya senasib sama SHOW_IMPLICIT (bisa diabaikan
sistem abis user nutup manual).
```

**`androidx.compose.animation.AnimatedVisibility(`**

```text
── Status auto-save FLOATING di atas konten — sebelumnya di Row TERPISAH
di bawah yang tinggi-nya berubah tergantung ada-nggaknya teks (kosong = cuma
padding, ada teks = padding+tinggi teks), jadi kolom konten di atasnya (yang
pakai weight(1f)) ikut nyusut-melebar tiap kali status itu muncul/ilang — itu
penyebab kerasa "geser-geser". Sekarang float di ATAS konten via Box overlay,
sama sekali nggak ikut alur layout, jadi nggak ada yang ke-reflow lagi. ──
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/EditorToolbar.kt

**`/** Status format di posisi kursor sekarang, sudah dinormalisasi supaya toolbar tidak perl`**

```text
[PECAH, 4 Des — audit SOLID SRP, langkah 1] Toolbar format dipindah dari NotebookEditor.kt. Berkas ini
hanya tahu dua hal: (1) status format di posisi kursor (ToolbarFormatState, diturunkan dari blok yang
fokus) dan (2) cara menggambarnya (EditorToolbar). Tindakan yang dipicu tombol diteruskan lewat lambda,
jadi toolbar tidak mengenal CommandDispatcher, pemilih gambar, maupun AI.
```

**`internal data class ToolbarFormatState(`**

```text
Status format di posisi kursor sekarang, sudah dinormalisasi supaya toolbar tidak perlu tahu jalur asalnya.
```

**`internal fun toolbarFormatStateOf(focusedBlockNow: Block?): ToolbarFormatState {`**

```text
Menurunkan status format dari blok yang sedang fokus. Dibaca LANGSUNG tiap recomposition (bukan
derivedStateOf/di-remember) supaya toolbar ikut berubah real-time saat kursor pindah.
[v92] Bercabang menurut tipe blok fokus: Block.Quote membaca API RichTextState (currentSpanStyle dkk),
Block.Text (native) membaca isInlineStyleActiveAt(inlineStyles, ...) langsung ke daftar rentang gaya.
Isi fungsi disalin apa adanya dari NotebookEditor.kt.
```

**`@Composable`**

```text
Toolbar format — satu baris chip gaya + satu baris ikon format (TETAP tampil terus). Memancarkan dua
Row langsung ke Column pemanggil.
@param onAiAction null = tombol AI disembunyikan; selain itu menerima kode aksi
("continue", "rewrite", "expand", "shorten", "improve", "tone").
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/ExportActions.kt

**`internal fun shareExportFile(ctx: Context, file: File, mime: String, chooserTitle: String)`**

```text
── Berbagi file ekspor lewat share sheet. [DIGABUNG, audit duplikasi 2 Okt] Dulu blok
"URI FileProvider + ACTION_SEND + chooser" ditulis ulang di 6 tempat (ekspor ruang kerja ×2 dan
ekspor bab ×2 — masing-masing satu salinan di tampilan grid dan satu di daftar —, ekspor materi, dan
ekspor data), bedanya cuma MIME dan judul chooser. Sekarang satu fungsi. ──
```

**`internal fun launchExportShare(`**

```text
Bangun file ekspor di background lalu bagikan; hasil kosong atau gagal ditampilkan lewat Toast.
Dipakai menu kartu Ruang Kerja dan kartu Bab (tampilan grid & daftar memakai fungsi yang sama).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/MarkdownRenderer.kt

**`private val HR_LINE = Regex("^(-{3,}|\\*{3,}|_{3,})$")`**

```text
[BARU, 12 Nov — Tahap 1 arsitektur, 2 gap yang ketemu pas audit] HR_LINE: baris isinya CUMA
---/***/___ (≥3 karakter sama) dirender sbg horizontal divider — SEBELUMNYA jatuh ke paragraf
biasa & tampil mentah apa adanya. LINK_TAG: dipakai di dalam mdInline() (beda dari IMAGE_TAG
yang dicek per-BARIS) — link SEBELUMNYA gak ditangani sama sekali, "[teks](url)" tampil
mentah persis. Teks link ditampilin bergaris-bawah + warna aksen (nunjukkin "ini link"),
SENGAJA belum bisa diketuk (buka URL) — di luar scope perbaikan "markdown mentah kelihatan"
ini, fitur terpisah kalau suatu saat dibutuhkan.
```

**`private val LINK_TAG = Regex("\\[([^\\]]*)]\\(([^)]*)\\)")`**

```text
[UBAH, 22 Des — temuan audit SEDANG T5 "audit-menyeluruh-21des2026.md"] Ditambah grup tangkap kedua
buat alamatnya (dulu dibuang, cuma label yang disimpan) — dipakai bikin link bisa DIKETUK di mdInline()
di bawah, menuntaskan "fitur terpisah" yang sengaja ditunda 12 Nov (lihat catatan di mdInline()).
```

**`@Composable`**

```text
── Markdown renderer — heading, bold/italic, checklist, list, quote, code, tabel, gambar ──
```

**`line.trimStart().startsWith("'''") -> {`**

```text
code block '''...'''
```

**`if (i < lines.size) i++`**

```text
lewati fence penutup
```

**`line.trimStart().startsWith("|") -> {`**

```text
tabel | a | b |
```

**`ALIGN_TAG.find(line) != null -> {`**

```text
perataan paragraf <center>...</center> / <right>...</right>
```

**`val quoteLines = mutableListOf(line.drop(2))`**

```text
Kumpulin SEMUA baris "> " yang berurutan jadi satu grup — sebelumnya
tiap baris dapet bar aksennya sendiri-sendiri (kelihatan kepotong-potong),
padahal itu satu kategori yang sama ("Contoh"). Sekarang satu bar aksen
nyambung buat seluruh grup, isinya baru dipecah per baris di dalam.
```

**`HR_LINE.matches(line.trim()) -> { HorizontalDivider(color = AppBorder, modifier = Modifier`**

```text
Horizontal divider ---/***/___ — SEBELUMNYA gak ada case buat ini sama sekali,
jatuh ke paragraf biasa (else) & tampil mentah. Dicek SETELAH blockquote/tabel/
code-block (biar gak kesenggol separator tabel yang juga pakai "-") tapi SEBELUM
checklist/bullet (biar "---" gak kecoba dicocokin ke pola list dulu).
```

**`val trimmed = line.trimStart()`**

```text
.trimStart() dulu buat deteksi & indent-nya dihitung dari sisa spasi di
depan — sebelumnya list yang DI-INDENT (sub-poin, sering muncul di
Ringkasan hasil AI) nggak kedetect sama sekali karena regex-nya dulu
nempel langsung ke line mentah, jatuh ke paragraf biasa & tanda mentahnya
(misal "*") ikut kelihatan apa adanya.
```

**`val trimmed = line.trimStart()`**

```text
Sebelumnya titik bullet-nya digeser pakai .padding(top = 8.dp) SETELAH
.size(5.dp) — urutan modifier itu bikin batas Box efektifnya jadi nggak
presisi lagi buat nyamain baris pertama teks (kelihatan nggak pas kalau
ukuran fontnya beda). Sekarang titiknya ditaro di kotak pembanding yang
tingginya PERSIS samain lineHeight teks, terus dipusatkan di situ —
presisi ngikutin baris pertama berapa pun ukuran fontnya. Deteksinya juga
sekarang trim-aware (lihat catatan di CHECKLIST_MARKER di atas).
```

**`private fun mdInline(raw: String): AnnotatedString = buildAnnotatedString {`**

```text
Parse format inline: **bold**, _italic_, dan kode `seperti ini` jadi AnnotatedString.
```

**`raw.startsWith("[", idx) -> {`**

```text
[BARU, 12 Nov; UBAH 22 Des — temuan audit SEDANG T5] "[teks](url)" — SEBELUMNYA tampil
mentah persis "[teks](url)". Teks-nya ditampilin bergaris-bawah (nunjukkin "ini link").
[UBAH, 22 Des] url-nya SEKARANG dipakai (bukan dibuang): kalau skemanya http/https, label
dibungkus LinkAnnotation.Url supaya BISA DIKETUK — Compose Text menangani buka-tautannya
sendiri lewat LocalUriHandler (pola sama yang sudah dipakai SettingsDataGroup.kt/
AkunMasukHero.kt buat tautan lain di app ini, bukan mekanisme baru). Skema SELAIN
http/https (mis. "tel:"/"intent:" dari materi hasil impor/AI yang aneh) SENGAJA tidak
dibuat bisa diketuk — tetap digarisbawahi doang kayak sebelumnya, biar tidak membuka
aplikasi/aksi lain yang tidak terduga dari isi materi. Edit-mode (NativeTextState) BELUM
disentuh sama sekali oleh perubahan ini — itu mesin teks terpisah yang tidak melewati
mdInline(), lihat NotebookEditor.kt; teks masih tampil mentah "[label](url)" pas diedit.
[FIX, 12 Nov — build AndroidIDE William: "Functions which invoke @Composable
functions must be marked with the @Composable annotation" / "@Composable
invocations can only happen from the context of a @Composable function"]
SEBELUMNYA pakai `color = AppAccent` di sini — AppAccent itu `@Composable get()`
(baca MaterialTheme.colorScheme.primary, lihat Theme.kt) jadi gak bisa dibaca dari
mdInline() yang SENGAJA bukan @Composable. Dibuang warnanya (garis-bawah doang
udah cukup nunjukkin "ini link", sama kayak pola underline/strikethrough yang
dari awal juga cuma pakai textDecoration tanpa warna sama sekali) — LinkAnnotation.Url
di bawah juga TIDAK dikasih styles/warna, demi alasan yang sama (konstruktornya
sendiri plain, bukan @Composable, jadi aman dipanggil di sini).
```

**`val validOpen = idx + 1 < raw.length && !raw[idx + 1].isWhitespace() &&`**

```text
Syarat markdown standar: nggak ada spasi nempel di dalam pembuka/penutup —
bedain "*emphasis*" dari "2 * 3" (perkalian). Penting di sini soalnya fungsi
ini BENERAN ngilangin karakter penandanya dari hasil tampilan (bukan cuma
nyembunyiin kayak di editor) — kalau ke-anggep italic, tanda kalinya lenyap.
```

**`@Composable`**

```text
[BARU, 12 Nov — Tahap 1 arsitektur, 2 dari 4 titik "markdown mentah kelihatan" yang ketemu
pas audit: front/back TabFlashcard.kt + catatan TabMindMap.kt] Pengganti drop-in buat Text()
biasa di tempat yang nampilin SATU field teks pendek (bukan dokumen multi-blok) yang isinya
bisa aja ada bold/italic/strikethrough/underline/kode dari AI (flashcard/mind map didukung
"Bantu AI"/"Buat dengan AI") — MarkdownText() PENUH (Column multi-baris, heading/tabel/code-
block/gambar) gak cocok dipasang di sini (layoutnya beda, flashcard misalnya butuh
textAlign=Center yang gak didukung MarkdownText). mdInline() doang yang dipakai ulang, jadi
heading/list/blockquote/tabel/gambar/hr SENGAJA tidak diproses di sini (bukan lupa — field
ini emang gak diharapkan punya struktur blok). 2 titik LAIN dari audit yang sama (preview
kartu Materi + judul fallback materi) pakai markdownToPlainPreview() di util/MarkdownPreview.kt
sebagai gantinya (String polos buat preview satu-baris, beda kebutuhan dari sini yang masih
butuh AnnotatedString berstyle).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/MindMapCanvas.kt

**`@Composable`**

```text
Warna sebuah kategori. Kategori BUKAN taksonomi tetap (spek Mind Map): warna dipilih per KELOMPOK makna
(lihat MindMapCategories.Family), dan kategori teks bebas di luar kosakata mendapat warna stabil dari hash
namanya. Proses generate (algoritma ataupun AI) tidak perlu peduli warna — fungsi ini satu-satunya sumbernya.
```

**`private class VNode(val node: MindMapNode, val depth: Int, val stepNo: Int) {`**

```text
Node yang sedang tampil (anak node yang diciutkan tidak ikut dibuat).
```

**`var hidden = 0`**

```text
jumlah turunan yang tersembunyi kalau node ini diciutkan
```

**`private class Seg(`**

```text
Satu ruas garis siap gambar (kurva kubik); koordinat sudah dalam piksel konten.
```

**`@Composable`**

```text
Canvas mind map POHON BEBAS KEDALAMAN dengan zoom/pan: satu kolom per tingkat (kiri → kanan), node bisa
diciutkan/dibuka, urutan langkah bernomor, label hubungan di garis, dan cross-link putus-putus antar cabang.
Arsitektur: SubcomposeLayout — SETIAP node (dan label hubungan) di-compose & diukur dulu (real Compose Text,
jadi wrapping/ellipsis akurat), baru posisi & garis dihitung dari hasil ukur itu (lihat MindMapLayout), semua
dalam SATU proses yang pasti sinkron. Ini menghindari pola lama (onGloballyPositioned + state map lintas-frame)
yang terbukti bikin teks node kadang nggak ke-render.
@param root akar TAMPILAN (bisa sub-cabang saat "fokus"). Cross-link yang salah satu ujungnya di luar [root]
tidak digambar; ujung yang tersembunyi di cabang diciutkan diarahkan ke leluhur terdekat yang terlihat.
@param highlightIds null = tanpa filter; selain itu node di luar himpunan ini diredupkan (filter kategori).
```

**`val colorById = HashMap<String, Color>()`**

```text
Warna dihitung di sini (context @Composable) karena categoryColor() baca tema dinamis —
TIDAK BISA dipanggil dari dalam measure-lambda SubcomposeLayout (bukan context @Composable).
```

**`val placeables = HashMap<String, Placeable>()`**

```text
── 1) Ukur semua node + label hubungan ──
```

**`fun toBox(v: VNode): LayoutBox<VNode> {`**

```text
── 2) Tata letak ──
```

**`val segs = ArrayList<Seg>()`**

```text
── 3) Garis hierarki + posisi label hubungan ──
```

**`fun visibleBox(id: String): LayoutBox<VNode>? {`**

```text
── 4) Cross-link (putus-putus) ──
```

**`if (b.x > a.x + a.w - 1f) {`**

```text
tujuan di kolom kanan
```

**`} else if (a.x > b.x + b.w - 1f) {`**

```text
tujuan di kolom kiri
```

**`} else {`**

```text
kolom sama: lengkung ke kanan
```

**`@Composable`**

```text
── Tampilan satu node: gaya mengikuti tingkat (root / cabang utama / sub-node) ──
```

**`@Composable`**

```text
Tombol buka/ciut cabang; saat diciutkan menampilkan jumlah node yang tersembunyi.
```

**`@Composable`**

```text
Label kecil di garis (hubungan ke induk atau cross-link); latar menutupi garis di belakangnya.
```

**`@Composable`**

```text
── Zoom controls bar ────────────────────────────────────────
```

**`@Composable`**

```text
Legenda kategori yang BENAR-BENAR dipakai di peta (bukan daftar tetap), sekaligus filter — berbentuk DROPDOWN yang bisa
dikecilkan: tertutup = satu pil kecil (pratinjau warna + jumlah kategori, atau kategori yang sedang difilter dengan tombol ✕),
terbuka = daftar kategori. Ketuk satu kategori untuk menerangkan node berkategori itu (dan jalurnya) dan meredupkan sisanya;
ketuk lagi (atau ✕) untuk reset. Kartu menempel di sudut kiri-bawah, jadi saat dibuka ia tumbuh ke ATAS.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/MindMapLayout.kt

**`internal class LayoutBox<T>(val tag: T, val depth: Int, val w: Float, val h: Float, val re`**

```text
Kotak node untuk tata letak pohon (kiri → kanan). Murni hitungan (tanpa Compose) supaya bisa disimulasikan.
[tag] = pembawa data pemanggil (mis. node + Placeable); [relW] = lebar label hubungan ke induk (0 = tak ada).
```

**`fun <T> layout(root: LayoutBox<T>, gapX: Float, rootGap: Float, siblingGap: Float): Result`**

```text
Tata letak pohon KEDALAMAN BEBAS: satu kolom per tingkat (lebar kolom = node terlebar di tingkat itu),
jarak antar kolom = [gapX] + lebar label hubungan terlebar di kolom tujuan (supaya label tidak menimpa node),
anak ditumpuk vertikal dan induk diletakkan di tengah blok anaknya. [rootGap] = jarak antar anak langsung
root (cabang utama dilonggarkan), [siblingGap] = jarak antar saudara di tingkat lebih dalam.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/NativeTextField.kt

**`private class SelectionAwareEditText(context: Context, attrs: AttributeSet? = null) : Edit`**

```text
EditText custom cuma buat expose onSelectionChanged — EditText BAWAAN gak punya listener
publik buat ini (TextWatcher cuma nangkep perubahan ISI teks, bukan gerak kursor/seleksi
tanpa ngetik, misal pas user TAP doang buat mindahin kursor).
```

**`@Composable`**

```text
Pengganti BasicRichTextEditor buat Block.Text — EditText Android ASLI lewat AndroidView.
[v92] Beda dari v90/v91: gaya inline (Bold/Italic/dst) SEKARANG span ASLI langsung dari
[NativeTextState.inlineStyles] — bukan lagi disamarkan dari teks markdown mentah. Buffer
EditText murni teks + span, gak ada karakter markdown inline. TextWatcher SEKARANG dua
langkah: (1) baca balik span PENANDA yang ADA (extractInlineStyles/extractHeadingLines —
posisinya udah otomatis bener digeser Android sendiri), (2) sinkronin ke state, (3) gambar
ulang semua span (applyLiveSpans, termasuk styling visual prefix baris yang emang harus
discan ulang tiap kali).
[FIX15] Heading (HeadingLineMarker) ikutan disinkron di jalur yang SAMA — niru persis pola
inlineStyles, per-baris (bukan satu Int headingLevel per-blok kayak [FIX13] yang dibatalkan).
SINKRONISASI 2 ARAH Compose↔View sama persis prinsipnya kayak v91 (baca komentar update{}
di bawah) — cuma sekarang yang dibandingin bukan cuma teks, tapi teks+gaya+heading, biar gak
ke-trigger gambar-ulang tiap kali PADAHAL asalnya dari EditText sendiri (infinite loop).
```

**`focusRequestToken: Int = 0,`**

```text
[FIX5] Token yang SELALU naik tiap kali pemanggil BENERAN mau minta fokus dipindah ke
sini (lihat NotebookEditor.kt/EditorBlockList — dipasok dari focusRequestSeq). Dulu cuma
ada shouldHaveFocus (Boolean) — begitu View ini UDAH punya fokus & IME ditutup MANUAL
(mis. back sekali, yang di Android cuma nyembunyiin IME, GAK ngilangin View focus),
shouldHaveFocus TETEP true dari awal ke awal, gak pernah "berubah" jadi requestFocus()
gak pernah keulang & keyboard gak pernah muncul lagi — cuma tap presisi ke baris teks
yang jalan (itu lewat jalur sentuhan asli Android, bukan lewat shouldHaveFocus).
```

**`val currentOnFocusChanged = rememberUpdatedState(onFocusChanged)`**

```text
`factory` di AndroidView cuma jalan SEKALI — listener yang di-setup di dalamnya bakal
nyimpen closure lambda yang lagi berlaku SAAT ITU doang. `rememberUpdatedState` nyimpen
referensi yang SELALU ke-update, listener baca lewat itu (lihat juga catatan v91 yang
sama soal ini).
```

**`val lastAppliedFocusToken = remember { intArrayOf(focusRequestToken - 1) }`**

```text
[FIX5] Nyimpen token TERAKHIR yang udah "dilayani" — array biasa (bukan Compose state),
dibaca/ditulis sinkron di dalam update{} doang, gak butuh reaktivitas Compose sendiri.
```

**`inputType = android.text.InputType.TYPE_CLASS_TEXT or`**

```text
[BARU, 14 Des — v2.2.130] Huruf kapital di awal kalimat. Diatur SEBELUM setText supaya tidak memicu apa pun.
Bendera MULTI_LINE ikut dipasang agar tombol Enter tetap membuat baris baru dan EditText tetap multi-baris
(sama dengan perilaku bawaan sebelumnya).
```

**`gravity = Gravity.TOP or Gravity.START`**

```text
[FIX10] Dulu gravity gak pernah di-set eksplisit — gak kelihatan masalahnya
karena view-nya emang selalu pas-pasan sama isinya. Begitu [FIX8] ngasih
tinggi minimum gede ke blok TERAKHIR (biar tap ruang kosong kena field
beneran), teks pendek jadi "ketarik" ke tengah vertikal box yang sekarang jauh
lebih tinggi dari isinya. Dikunci ke TOP|START biar teks selalu nempel di
atas apapun tinggi box-nya.
```

**`val extractedStyles = extractInlineStyles(s)`**

```text
Baca DULU span yang ADA (posisinya udah digeser bener sama Android
sendiri seiring user ngetik) — baru gambar ulang semuanya (termasuk
styling visual prefix baris yang emang harus discan fresh tiap kali).
```

**`applyLiveSpans(editableText, state.inlineStyles, state.headingLines, appliedSpans, palette`**

```text
setText() di atas TIDAK micu TextWatcher (listener baru kepasang SETELAH
baris itu) — jadi span (termasuk styling prefix baris) gak pernah kepasang
buat ISI AWAL blok (misal buka catatan lama). Panggil manual sekali di sini.
```

**`val stateText = state.text`**

```text
Baca text & inlineStyles/headingLines TANPA SYARAT (subscription Compose ke
state yang BENERAN dibaca). Bandingin SEMUANYA (bukan cuma teks) — kalau cuma
teks yang dibandingin, toggle format dari toolbar (teks SAMA, cuma gaya/heading
berubah) gak bakal ke-detect sebagai "perubahan dari luar", gak pernah ke-render.
```

**`val headingLinesChanged = !headingLinesEqual(currentHeadingLines, stateHeadingLines)`**

```text
[FIX15] Ganti dari bandingin Int headingLevel jadi bandingin List<HeadingLineMarker>
— toggle Normal/Judul/Subjudul di toolbar (teks & inline style SAMA, cuma heading
baris tertentu yang berubah) tetep harus ke-detect biar ke-render ulang.
```

**`editText.setSelection(stateSelStart, stateSelEnd)`**

```text
Teks & gaya SAMA, cuma seleksi yang beda (misal tap area kosong = fokus ke
akhir dokumen) — dorong seleksi doang.
```

**`if (shouldHaveFocus && focusRequestToken != lastAppliedFocusToken[0]) {`**

```text
[FIX5] Minta fokus native SECARA LANGSUNG — interop fokus Compose↔View lewat
AndroidView gak selalu reliable, manggil method View aslinya lebih pasti jalan.
requestFocus() doang GAK CUKUP buat mastiin keyboard MUNCUL LAGI: kalau EditText
ini UDAH punya View focus dari sebelumnya (mis. user nutup keyboard manual/back
sekali, yang di Android CUMA nyembunyiin IME, TIDAK ngilangin View focus),
requestFocus() jadi no-op (emang udah fokus) dan keyboard tetep gak nongol lagi
walau shouldHaveFocus tetep true dari awal. Makanya dicek lewat focusRequestToken
(SELALU naik tiap ada permintaan fokus baru dari pemanggil, walau ke blok yang
SAMA) — begitu beda dari token terakhir yang dilayani, IME diminta muncul SECARA
EKSPLISIT lewat InputMethodManager, bukan cuma andelin efek samping requestFocus().
```

**`imm?.showSoftInput(editText, InputMethodManager.SHOW_FORCED)`**

```text
[FIX6] SHOW_IMPLICIT bisa DIABAIKAN DIAM-DIAM sama Android kalau sistem
"merasa" keyboard baru aja ditutup manual sama user buat View ini — PERSIS
skenario tap-area-kosong abis keyboard diturunkan. SHOW_FORCED itu permintaan
tegas yang gak kena aturan "hormati penutupan manual barusan" itu.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/NoteImage.kt

**`private suspend fun decodeNoteImage(path: String): android.graphics.Bitmap? = withContext(`**

```text
Baca gambar lokal dengan batas ukuran, di luar thread utama. null bila berkasnya tidak ada atau rusak.
```

**`@Composable`**

```text
Gambar catatan, ditampilkan utuh (tidak dipotong). Dipakai editor dan mode baca.
```

**`val filesDir = LocalContext.current.filesDir`**

```text
[v2.2.165] Catatan dari perangkat lain menyimpan alamat folder perangkat itu; berkasnya ada di folder foto sini.
```

**`@Composable`**

```text
Blok gambar di mode edit: pratinjau dengan tombol naik, turun, dan hapus.
```

**`@Composable`**

```text
Gulir ke blok yang baru disisipkan/dipindah. [ready] = isinya sudah punya tinggi akhir.
```

**`delay(400)`**

```text
tunggu papan ketik dan fokus selesai bergeser
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/NotebookEditor.kt

**`// ── Model blok — dokumen dipecah jadi urutan blok Teks & Tabel. Tabel SELALU`**

```text
[PECAH, 4 Des — audit SOLID SRP, langkah 1] Berkas ini dulu 721 baris. Kini hanya merakit layar editor
(judul, undo/redo, simpan otomatis, aksi AI, pemilih gambar). Daftar blok pindah ke EditorBlockList.kt,
toolbar dan penurunan status format ke EditorToolbar.kt. Perilaku tidak berubah.
```

**`// isTableRow/isTableSeparator/isQuoteLine/stripQuotePrefix/addQuotePrefix/textBlock/quote`**

```text
── Model blok — dokumen dipecah jadi urutan blok Teks & Tabel. Tabel SELALU
tampil sebagai grid asli langsung di alur dokumen. Teks sekarang pakai Compose
Rich Editor (RichTextState) — WYSIWYG beneran (com.mohamedrejeb.richeditor),
bukan lagi markdown mentah yang syntax-nya disembunyiin doang secara visual.
GANTI ARSITEKTUR BESAR dari versi sebelumnya — beberapa catatan penting:
1. DEPENDENCY BARU wajib ditambahin manual ke build.gradle (nggak ada di zip ini):
implementation("com.mohamedrejeb.richeditor:richeditor-compose:1.0.0")
2. Tabel TETAP hybrid pakai kode custom (TableGrid di TableEditor.kt) — library-nya nggak
punya dukungan tabel bawaan, jadi bagian ini nggak disentuh sama sekali.
3. Checklist toolbar masih DIBUANG — nggak ketemu API resmi buat itu di dokumentasi
library-nya, dari pada nebak nama method yang mungkin nggak ada. Blockquote ("Kotak
Contoh") SEBALIKNYA udah ditambahin lagi di v54 — bukan lewat API library (nggak ada),
tapi blok terpisah custom yang nyimpen prefix "> " manual, pola sama kayak tabel.
4. Aksi AI sekarang kerja di LEVEL SATU BLOK PENUH (toMarkdown/setMarkdown),
bukan lagi bisa pilih sebagian teks doang — soalnya posisi seleksi
(state.selection) itu di ruang teks-hasil-render, sedangkan markdown mentah
beda panjang karena ada syntax char; nggak ada API confirmed buat translate
antara dua ruang itu, jadi disederhanain ke seluruh isi blok biar aman.
5. Insert tabel sekarang nambah blok BARU setelah blok yang lagi fokus (bukan
motong persis di posisi kursor kayak sebelumnya) — alasan sama kayak no.4.
6. Insert gambar nempel di AKHIR blok yang fokus, bukan presisi di kursor.
7. Undo/redo BALIK LAGI, tapi sekarang HYBRID CUSTOM (persis kayak tabel) — bukan pakai
RichTextState bawaan (state.undo()/state.redo() TIDAK ADA, konfirmasi gagal compile
"Unresolved reference" di rc13). Nyimpen snapshot markdown seluruh dokumen sendiri
(undoStack/redoStack di dalam Composable), restore-nya lewat parseBlocks ulang. Histori-nya
jadi SATU gabungan se-dokumen (bukan per-blok) — lihat blok kode di dekat "liveText".
8. Toolbar disatuin jadi SATU baris aja (nggak ada lagi mode "lagi nyeleksi"
vs "normal" yang gonta-ganti) — lebih simpel & nggak butuh deteksi seleksi.
GANTI KOMPONEN di v62: dari RichTextEditor (material3) ke BasicRichTextEditor —
dugaan kuat RichTextEditor punya default background terisi ngikutin konvensi TextField
Material3 (beda sama OutlinedTextField/BasicTextField yang transparan), itu penyebab
Kotak Contoh kelihatan kayak kotak terpisah walau nggak ada background eksplisit yang
ditambahin sendiri. BasicRichTextEditor CONFIRMED ada (kelihatan di riwayat rilis
library-nya — "Expose BasicRichTextEditor"), tapi:
- Path package-nya (com.mohamedrejeb.richeditor.ui.BasicRichTextEditor, tanpa
.material3) itu inferensi dari konvensi library, bukan liat langsung di source.
- Parameter `placeholder` KEMUNGKINAN nggak ada di versi Basic ini (beda sama
BasicTextField Compose yang juga nggak punya placeholder bawaan) — makanya
placeholder Block.Text diganti Box overlay manual baca liveText, dan placeholder
Block.Quote dibuang aja (udah pre-fill "Contoh: " pas disisipkan, jadi jarang beneran
butuh state kosong).
- `textStyle` kemungkinan besar tetap ada (BasicTextField Compose juga punya ini).
GANTI BESAR di v65: Heading ("Judul"/"Subjudul") sebelumnya diterapin lewat
toggleSpanStyle(fontSize=X, fontWeight=Bold) doang — ini CUMA ngebesarin & nebelin teks,
TANPA penanda semantik apa pun. Efeknya: kelihatan kayak heading pas ngedit, tapi pas
disimpen (toMarkdown) nggak keluar sebagai "#"/"##", cuma jadi teks tebal biasa — hilang
pas dibuka lagi di penampil. Ketemu akar & solusinya langsung dari dokumentasi RESMI
(https://mohamedrejeb.github.io/compose-rich-editor/headings/, bukan tebakan lagi):
library-nya PUNYA API heading khusus (`HeadingStyle` enum: Normal/H1..H6,
`state.setHeadingStyle(HeadingStyle.H2)`, `state.currentHeadingStyle`) yang CONFIRMED
round-trip lossless ke "#"/"##" markdown standar — dokumentasinya bahkan eksplisit bilang
pendekatan SpanStyle lama itu "breaks the moment a user applies partial formatting",
persis masalah yang kejadian. Sekarang "Judul" → HeadingStyle.H1, "Subjudul" → H2.
Block & newId() PINDAH ke editor/core/Block.kt (Fase 1 migrasi arsitektur "jalan tengah" —
compose-rich-editor TETAP dipakai apa adanya sebagai Layer 1, gak di-fork; Block jadi bagian
Layer 2 "RKR Editor Engine"). Diimport di atas — bentuk & isi persis sama, murni pindah lokasi.
```

**`// ── [DIHAPUS, tahap 4 dead-code] Slash command ("/"): enum SlashCommand, commitSlashComm`**

```text
isTableRow/isTableSeparator/isQuoteLine/stripQuotePrefix/addQuotePrefix/textBlock/quoteBlock/
parseBlocks/blocksToText PINDAH ke editor/controller/BlockManager.kt (Fase 1 lanjutan —
pindahan murni, gak ubah logic). Diimport di atas.
```

**`/**`**

```text
── [DIHAPUS, tahap 4 dead-code] Slash command ("/"): enum SlashCommand, commitSlashCommand(),
SlashCommandMenu, CaretPopupPositionProvider, dan konstanta SLASH_TRIGGER_ID (editor/core/Block.kt).
Terverifikasi tidak ada pemanggilnya, dan tidak ada satu pun registerTrigger("slash") di kode
aktif — sejak mesin editor pindah ke EditText native, deteksi "/" memang tidak ada (lihat
catatan di atas BlockManager.kt), jadi menu ini mustahil muncul. Kalau fitur ini mau dibangun
ulang, mulai dari deteksi "/" di blok Text native; versi lama (berbasis Trigger RichTextState)
ada di companion-v2.2.3-20260930.zip. ──
```

**`@OptIn(ExperimentalFoundationApi::class)`**

```text
Editor materi WYSIWYG — pakai Compose Rich Editor (com.mohamedrejeb.richeditor), lihat
catatan lengkap di komentar atas file soal dependency baru & batasan hasil migrasi.
Auto-save didebounce 800ms, selalu jalan tanpa toggle, plus ikon Simpan manual di header.
@param onClose dipanggil saat user tap panah kembali di header (satu-satunya jalur keluar —
selalu save dulu sebelum nutup).
@param onPickImage suspend function yang nyalin gambar terpilih ke storage lokal app dan
balikin path absolut buat disisipkan ke Markdown.
```

**`startInReadMode: Boolean = false,`**

```text
[BARU, 15 Des] true = materi dibuka dalam mode baca (tampilan rapi, tanpa papan ketik); ikon pensil di header pindah ke mode edit.
```

**`val blocks = remember { parseBlocks(initialContent).toMutableStateList().also { normalizeB`**

```text
Selalu ada tempat mengetik di sekitar tabel/kotak contoh/gambar, dan di akhir dokumen (lihat normalizeBlocks).
```

**`var lastSavedText by remember { mutableStateOf(liveText) }`**

```text
[BARU, 15 Des] Isi yang TERAKHIR tersimpan. Dulu autosave menyimpan tanpa membandingkan, sehingga cukup membuka
materi (tanpa mengetik apa pun) sudah menaikkan updatedAt, memicu sinkron, dan mengirim ulang teks untuk indeks
pencarian. Kini simpan hanya jika judul atau isi benar-benar berbeda dari yang tersimpan.
```

**`val focusRequestSeq = remember { mutableIntStateOf(0) }`**

```text
[FIX5] Token kepisah dari focusedBlockIndex — masalahnya: onFocusBlock (lihat di bawah)
dulu cuma `focusedBlockIndex = idx`. Kalau idx-nya SAMA kayak yang lagi kesimpen (kasus
paling umum: dokumen isi 1 blok, atau tap-area-kosong nunjuk balik ke blok yang emang
udah "focused" secara logika walau IME-nya lagi ketutup manual), Compose nganggep NILAI
GAK BERUBAH — apapun yang harusnya bereaksi ke situ (LaunchedEffect(isFocused) di Quote,
atau NativeTextField yang baca shouldHaveFocus) gak pernah keulang, keyboard gak pernah
nongol lagi. focusRequestSeq SELALU naik tiap ada PERMINTAAN fokus baru (baik dari tap
area kosong maupun dari blok lain yang di-tap langsung), dialirin ke EditorBlockList buat
dipakai sebagai token pembeda "ini permintaan BARU" di NativeTextField/Quote's effect.
```

**`val writtenText = remember(liveText) { liveText.lineSequence().filterNot { LOCAL_IMAGE_LIN`**

```text
Baris gambar (alamat berkas) tidak ikut dihitung sebagai tulisan.
```

**`val historyManager = remember { HistoryManager() }`**

```text
── Undo/redo HYBRID custom — dibangun sendiri di luar library (persis kayak tabel),
biar nggak gantung ke API RichTextState yang nggak ketemu buktinya. Nyimpen snapshot
markdown SELURUH DOKUMEN (gabungan semua blok, bukan per-blok). Restore-nya parseBlocks
ulang dari snapshot itu. Stack bookkeeping-nya di HistoryManager (Fase 3). ──
```

**`val keepIndex = focusedBlockIndex`**

```text
Sebelumnya selalu lompat ke blok TERAKHIR abis undo/redo (makanya kerasa "geser-geser"
— posisi baca/scroll ketarik ke bawah tiap kali). Sekarang dipertahanin di INDEX yang
sama (di-clamp biar tetep valid), jadi nggak lompat kalau lagi ngedit di tengah dokumen.
```

**`fun doSave(): Boolean {`**

```text
@return true jika ada yang disimpan (judul atau isi berbeda dari yang tersimpan terakhir).
```

**`LaunchedEffect(Unit) {`**

```text
── PENTING: sebelumnya pakai derivedStateOf { blocksToText(blocks) } buat ngedeteksi
perubahan, TERNYATA nggak ke-trigger pas ngetik di RichTextEditor (undo/redo & auto-save
jadi mandek — dilaporkan langsung dari device). Kemungkinan besar RichTextState (state
punya library luar) nggak nge-propagate lewat derivedStateOf kalau cuma dibaca via
.toMarkdown() dari luar. Diganti total ke POLLING manual tiap 300ms yang baca
blocksToText(blocks) langsung — nggak gantung asumsi reactivity Compose ke state
punya library lain. wordCount/charCount/auto-save/histori-undo semua dari SATU sumber
(liveText, `mutableStateOf<String>` biasa yang dijamin reaktif) di loop ini. ──
```

**`// ── Aksi AI di SELURUH ISI blok yang fokus — dua jalur (Text=NativeTextState/`**

```text
richState/focusedTextBlock/defaultTableRows/insertTableAtCursor/insertQuoteAtCursor/
removeTableBlock/removeQuoteBlock PINDAH ke BlockManager (Fase 1) — diakses lewat
blockManager.xxx() di bawah, pindahan murni gak ubah logic sama sekali.
```

**`fun applyAIAction(action: String) {`**

```text
── Aksi AI di SELURUH ISI blok yang fokus — dua jalur (Text=NativeTextState/
Quote=RichTextState), API baca/tulis teksnya beda nama (.text vs .toMarkdown()).
[PECAH, 23 Nov — Kelompok B audit SOLID, item #2] Logic baca-teks-fokus/tulis-balik
pindah ke focusedBlockSourceText()/writeAiResultToBlock() (editor/controller/
EditorAiImageActions.kt, baru) — di sini TINGGAL wiring Compose (aiLoading/Toast/
scope.launch), nol ubahan perilaku. ──
```

**`val prepared = stripLinksForAi(source.text)`**

```text
[UBAH, 21 Des — v2.2.144] Teks lebih panjang dari satu permintaan (AI_ACTION_MAX_CHARS) dipecah per bagian dan
diproses berurutan; hanya teks di atas AI_ACTION_TOTAL_MAX_CHARS yang ditolak (bukan dipotong diam-diam).
"Lanjutkan" selalu satu permintaan (konteks sudah dibatasi di focusedAiSource).
[UBAH, 21 Des — v2.2.146] Alamat tautan/gambar markdown dibuang dari bahan yang dikirim (label tetap): teks impor web
bisa 2x lebih panjang karena alamat saja. Teks di editor tidak diubah sampai hasil AI diterapkan.
```

**`var failure: String? = null`**

```text
[FIX] Dulu kegagalan AI = hasil null = tidak ada umpan balik sama sekali. Sekarang
pesan kegagalannya (koneksi / server / API) tampil lewat Toast.
```

**`result = if (pieces.size == 1) parts[0] else buildString {`**

```text
Satu bagian: hasil dipakai apa adanya (perilaku lama). Beberapa bagian: tiap hasil dirapikan
ujungnya lalu disambung dengan pemisah asli (paragraf/baris) dari teks sumber.
```

**`Toast.makeText(ctx, "Hasil AI tampak kehilangan banyak isi atau angka dari teks asli, tida`**

```text
[BARU, 22 Des — guard validasi hasil, temuan audit TINGGI T1] "rewrite"/"improve"/"tone"
WAJIB mempertahankan panjang & angka teks asli (lihat AiResultValidation.kt) — kalau model
melanggar ini (menyusut drastis dan/atau kehilangan angka), hasil DITOLAK di sini, bukan
diam-diam diterapkan seperti sebelumnya.
```

**`if (blocks.none { it === source.block } || !writeAiResultToBlock(source, action, result)) `**

```text
Blok asal bisa sudah diganti (sisip tabel/gambar atau urungkan selama AI bekerja).
```

**`fun addImage(uri: Uri) {`**

```text
[UBAH, v2.2.164] Foto dari galeri atau kamera disisipkan sebagai blok gambar di posisi kursor.
```

**`val onFocusBlock = remember { { idx: Int -> focusedBlockIndex = idx; focusRequestSeq.intVa`**

```text
── PENTING (v84, fix cursor/seleksi berat): dua callback ini di-`remember` EKSPLISIT
(bukan lambda inline biasa) supaya referensinya STABIL lintas recomposition — biar
EditorBlockList(...) di bawah bisa di-SKIP Compose pas cuma status toolbar yang berubah
(currentSpanStyle/currentHeadingStyle/dst, baca di bawah). Kalau lambda-nya dibiarin
dibikin ulang tiap recomposition, EditorBlockList bakal keanggep "parameternya beda"
tiap kali walau isinya sama persis — parameter lain (blocks/blockManager) SUDAH stabil
dengan sendirinya (SnapshotStateList & class biasa yang di-remember sekali), cuma dua
lambda closure ini yang butuh dijamin manual. ──
```

**`AppHeader(`**

```text
── Header: AppHeader yang sama kayak semua layar lain. Judulnya SEKARANG ikut judul
materi yang lagi diketik (live), bukan label generik "Editor Materi" lagi — jadi
header nunjukin materi APA yang lagi dibuka, bukan sekadar nama layarnya. Fallback
"Tanpa Judul" pas masih kosong (dokumen baru), niru pola umum app catatan lain.
Undo/Redo balik lagi di sini, sekarang manggil performUndo/performRedo custom
(lihat catatan di atas file) — bukan lagi state.undo()/redo() yang nggak ada. ──
── Header: AppHeader yang sama kayak semua layar lain. Judul SEKARANG diketik
LANGSUNG di sini (titleContent) — field besar terpisah yang dulu ada di badan
halaman (di bawah toolbar) UDAH DIBUANG, ini satu-satunya tempat edit judul.
Style disamain kayak Text() default AppHeader (18sp SemiBold) biar konsisten sama
header layar lain, bukan sebesar 21sp/Bold yang dulu (itu ukuran buat konteks
badan halaman, kegedean buat baris header yang sempit). ──
```

**`val runAiMenuAction: (String) -> Unit = { action -> applyAIAction(action) }`**

```text
── Toolbar format. Status format diturunkan di sini (dibaca LANGSUNG tiap recomposition,
lihat toolbarFormatStateOf di EditorToolbar.kt) dan digambar oleh EditorToolbar. [PECAH, 4 Des — SRP] ──
```

**`Column(Modifier.weight(1f).fillMaxWidth()) {`**

```text
── Konten — nggak pakai card lagi, langsung nempel di background halaman ──
```

**`if (readMode) {`**

```text
── v84: loop blok DIPINDAH ke composable terpisah EditorBlockList (berkas EditorBlockList.kt, bukan di
sini) — lihat komentar panjang di deket onFocusBlock/onCommitSlash di
atas buat alasannya. Parameter di bawah ini SENGAJA cuma yang beneran dibutuhin
isinya (bukan seluruh state NotebookEditor), biar Compose bisa nge-skip manggil
ulang seluruh isi EditorBlockList pas activeState.currentSpanStyle/dst di toolbar
(bawah dikit dari sini, atas file) berubah tiap drag seleksi. ──
```

**`Column(`**

```text
[BARU, 15 Des] Mode baca: isi dirender rapi oleh MarkdownText (judul, daftar, tabel, kutipan, gambar),
tanpa kolom ketik sehingga papan ketik tidak muncul. Blok editor tetap hidup di memori, jadi kembali ke
mode edit tidak kehilangan apa pun.
```

**`SelectionContainer { MarkdownText(liveText) }`**

```text
Tekan lama untuk memilih dan menyalin teks.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/ProfileAvatar.kt

**`class ProfilRingkas(`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Bagian profil yang dibutuhkan tampilan ringkas (ikon header Beranda, baris
profil di drawer, sapaan): siapa yang masuk, profilnya, fotonya, dan nama depan untuk sapaan. Paket kecil agar layar
tidak perlu mengenal AppViewModel (pola ISP yang sama dengan paket Ui lain).
```

**`@Composable`**

```text
Foto profil bulat. Urutan tampilan: foto bila sudah ada, kalau tidak huruf pertama nama (atau email), kalau tidak juga
ikon akun. Tanpa login, nama dan email keduanya null, jadi yang tampil ikon akun (placeholder lama di header).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/ReadMode.kt

**`internal fun opensInReadMode(content: String): Boolean = content.isNotBlank()`**

```text
[BARU, 15 Des — mode baca Materi dan Draf] Satu tempat untuk aturan "kapan editor dibuka dalam
mode baca": materi atau draf yang SUDAH ada isinya dibuka untuk dibaca (tanpa papan ketik, tanpa
toolbar); yang masih kosong (baru dibuat) langsung masuk mode edit karena tidak ada yang bisa dibaca.
Dipakai NotebookEditorScreen (Materi) dan DraftEditorOverlay (Draf).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/ScheduleEntryParts.kt

**`// [PINDAH, 21 Nov — Kelompok A audit SOLID] JadwalEntryRow, scheduleEntryMinutes, dan`**

```text
[PECAH, 5 Des — audit SOLID SRP] Dipindah apa adanya dari CommonComponents.kt (isi dan komentar tidak diubah; modifier
`private` pada deklarasi tingkat atas menjadi `internal` karena kini beda berkas).
```

**`@Composable`**

```text
[PINDAH, 21 Nov — Kelompok A audit SOLID] JadwalEntryRow, scheduleEntryMinutes, dan
ScheduleEntryDialog TADINYA tinggal di WorkspaceListScreen.kt (diubah private → internal 18
Nov biar bisa dipakai ulang dari JadwalScreen.kt, lihat catatan lama di situ). Sekarang
dipindah ke sini SEMATA-MATA karena ketiganya genuinely dipakai BERSAMA oleh dua layar
(WorkspaceListScreen.kt via BerandaDashboard.kt, dan JadwalScreen.kt) — jadi lebih pas
tinggal di file komponen bersama ini daripada numpang di salah satu layar pemanggilnya.
Isi/logic/validasi DISALIN APA ADANYA, nol ubahan perilaku. JadwalScreen.kt &
WorkspaceListScreen.kt sama-sama sudah `import com.ruangkerja.companion.ui.components.*`,
jadi perpindahan ini TIDAK butuh perubahan import apa pun di kedua file pemanggil.
[TIDAK DIUJI DI COMPILER] sama kayak seluruh ronde Kelompok A — lihat CHANGELOG.
```

**`internal fun scheduleEntryMinutes(hhmm: String): Int {`**

```text
"HH:mm" → menit sejak 00:00, buat ngurutin ScheduleEntry per jam. Parsing GAGAL AMAN (balik
0, bukan crash) kalau user ngetik format aneh di field teks bebas jam mulai/selesai.
```

**`@Composable`**

```text
Dialog tambah/ubah ScheduleEntry. Jam mulai/selesai SENGAJA teks bebas (placeholder "08:00"),
BUKAN TimePickerDialog Material3 — keputusan sadar buat ngejaga risiko perubahan tetap kecil
di ronde ini (gak ada compiler buat verifikasi API time-picker yang belum pernah dipakai di
manapun di codebase ini sebelumnya). Lihat CHANGELOG soal ini sebagai follow-up yang masuk akal.
```

**`FlowRow(`**

```text
[FIX, 24 Nov — laporan William: di dialog "Jadwal Baru", chip hari "Min"
(Minggu) gak kelihatan/gak kepencet] AKAR MASALAH: Row biasa TANPA
horizontalScroll/wrap — begitu total lebar 7 chip (Sen..Min) lebih lebar dari
lebar dialog (Dialog bawaan Compose nge-clamp lebar jendelanya sendiri,
nggak selebar layar penuh), chip ke-7 (Min) KEPOTONG DI LUAR batas jendela
dialog — bukan ketutup/ ketimpa apa pun, posisinya beneran di luar jendela
yang bisa dirender, jadi SAMA SEKALI gak bisa dipilih. Ini bug beneran, bukan
cuma kosmetik (Minggu gak pernah bisa jadi hari jadwal berulang selama ini).
DIGANTI ke FlowRow (androidx.compose.foundation.layout, sudah tercakup wildcard
import file ini, STABLE/non-experimental sejak lama — bukan API baru yang
beresiko) — perilakunya identik Row kalau semua chip muat, tapi otomatis lanjut
ke baris ke-2 kalau kepanjangan, jadi SEMUA 7 chip SELALU kelihatan & bisa
dipencet di ukuran layar berapa pun, tanpa perlu digeser/scroll yang gak
kelihatan ada indikatornya. Isi/logic tiap chip (warna terpilih, klik
toggle) NOL diubah — cuma wadah barisnya yang diganti.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/TableEditor.kt

**`internal fun parseTableLines(lines: List<String>): List<List<String>> {`**

```text
── Helper tabel markdown + grid tabel inline. Dipakai NotebookEditor DAN DraftEditor:
parseTableLines/buildTableMarkdown buat mecah & menyusun markdown tabel, TableGrid buat
nge-render tabel sebagai grid inline permanen di alur dokumen (live-preview) — bukan lewat
dialog terpisah lagi. ──
```

**`@Composable`**

```text
── Grid tabel inline PERMANEN (hybrid: kode custom di luar editor teks, karena Compose Rich Editor
nggak punya tabel bawaan). [DIGABUNG, tahap 5 audit editor] Dulu ada DUA salinan identik —
InlineTableBlock (NotebookEditor.kt) dan DraftTableGrid (DraftEditor.kt, disalin "apa adanya biar
konsisten look-nya"); bedanya cuma callback [onFocus]. Sekarang satu komposabel, [onFocus] opsional:
- NotebookEditor mengisinya: tiap sel BasicTextField lapor lewat onFocus() saat disentuh. Tanpa itu
focusedBlockIndex STALE (nunjuk blok lain/lama) kalau user mengetik di sel tabel lalu insert
Tabel/Kotak Contoh lagi, dan insert-nya "lompat" ke tempat yang tak diduga (bug lama, sudah di-FIX).
- DraftEditor TIDAK mengisinya (null): tombol format toolbar Draft sengaja no-op saat fokus di sel
tabel, jadi fokusnya tidak perlu dilacak. Tanpa onFocus, sel tidak memasang pengamat fokus sama
sekali — perilaku Draft identik dengan sebelum digabung. ──
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/TaskManageRow.kt

**`private fun taskRowPriColor(p: Int) = when (p) { 2 -> Danger; 1 -> Warn; else -> Success }`**

```text
[BARU, 26 Nov — permintaan William: "Aku mau semua logic dari halaman [Tugas & Jadwal] itu di
pindah [ke halaman Jadwal]"] Baris tugas LENGKAP (centang status, pil prioritas+status, tenggat,
ikon kalender/pengingat, menu titik-tiga: sinkron kalender / pengingat / hapus) — dulu
`TaskRow` PRIVATE di TaskScreen.kt, sekarang dipindah apa adanya ke sini biar JadwalScreen.kt
bisa pakai. Isi tampilan & aksi NOL diubah dari versi TaskScreen.kt, cuma ditambah parameter
`showDivider` (garis tipis bawah baris dimatikan kalau baris ditaruh DI DALAM kartu yang sudah
punya pemisah sendiri). Komposabel ini murni callback (nol akses AppViewModel) — pola sama
kayak AddTaskSheet.kt & ScheduleEntryDialog.
```

**`fun taskStatusLabel(s: Int) = when (s) { 2 -> "Selesai"; 1 -> "Dikerjakan"; else -> "Belum`**

```text
Label status tugas: 0 = Belum, 1 = Dikerjakan, 2 = Selesai (dipakai juga filter status di Jadwal).
```

**`CardMenuAction(if (task.favorited) "Hapus dari Favorit" else "Tambah ke Favorit", RkrIcon.`**

```text
[BARU, 27 Nov] Satu-satunya jalan menandai tugas sebagai Favorit.
```

**`Column(Modifier.fillMaxWidth()) {`**

```text
Sengaja TANPA background/border kartu per tugas (arahan lama: tab Tugas jangan terlalu
ngandelin card) — aksen warna prioritas di kiri + garis tipis di bawah cukup misahin baris.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/components/TextCaps.kt

**`enum class TextCaps {`**

```text
[BARU, 14 Des — v2.2.130] Aturan huruf kapital otomatis pada kolom ketik. Dulu tidak ada kolom yang memintanya, jadi
papan ketik tidak mengkapitalkan apa pun dan pengguna harus menekan Shift sendiri di awal tiap kalimat.
Dipilih per kolom di tempat pemakaian:
- [Sentences] (bawaan `AppInput` dan `AppInputFlat`): isi, deskripsi, pesan Diskusi, isi Materi dan Draf.
- [Words]: judul dan nama (nama ruang kerja, bab, tugas, Materi, Draf, lokasi, nama tampilan).
- [None]: email, kata sandi, URL, kata kunci konfirmasi, jam, hubungan antarnode, dan pencarian.
Papan ketik hanya menyarankan, bukan memaksa: pengguna tetap bisa menghapus huruf kapital yang disarankan.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/AktivitasScreen.kt

**`private enum class ActType { MATERI, CATATAN, RINGKASAN, TUGAS, LAINNYA }`**

```text
[DIBANGUN, 26 Nov — permintaan William: "Buat halaman aktivitas jadi layak gini, yang sekarang
masih kosong" + screenshot rancangan] Tab "Aktivitas": 4 kartu statistik (Materi, Catatan,
Ringkasan, Tugas Selesai), chip filter, dan linimasa per hari (Hari Ini / Kemarin / tanggal)
untuk 7 hari terakhir.
ASAL DATA — PENTING DIBACA: app ini TIDAK punya tabel/log aktivitas. Linimasa di sini
DITURUNKAN dari stempel waktu yang sudah ada di data (createdAt/updatedAt), tanpa mengubah
skema atau menambah penyimpanan baru. Konsekuensinya, ada pendekatan yang SENGAJA dipilih dan
perlu diketahui:
1. SATU BARIS PER ITEM. Materi/draft yang dibuat dalam 7 hari tampil sekali ("Menambahkan"),
pada waktu dibuat — edit sesudahnya tidak jadi baris baru. Materi/draft yang dibuat
SEBELUM jendela tapi diubah di dalamnya tampil sebagai "Memperbarui" pada waktu
updatedAt terakhir.
2. "Diubah" = updatedAt lebih dari 60 detik setelah createdAt. updatedAt juga ikut berubah
kalau item cuma ditandai favorit / disinkron dari perangkat lain, jadi sesekali ada baris
"Memperbarui" yang sebenarnya bukan edit isi.
3. Bab (Chapter) menyimpan catatan DAN ringkasan dalam SATU baris data dengan SATU updatedAt,
jadi tidak bisa dibedakan mana yang diubah. Aturannya: hanya catatan terisi → "Catatan";
hanya ringkasan terisi → "Ringkasan"; dua-duanya terisi → jenis "Lainnya" (muncul hanya
di filter Semua, TIDAK dihitung di kartu statistik); keduanya kosong → tidak ditampilkan.
Membuat peta pikiran juga menyentuh updatedAt bab, jadi bisa tercatat sebagai
"Memperbarui ringkasan".
4. "Menyelesaikan tugas" memakai updatedAt tugas berstatus Selesai sebagai perkiraan waktu
selesai (tidak ada stempel waktu selesai khusus). Mengubah tugas selesai itu belakangan
(mis. sinkron kalender) menggeser waktunya.
Angka di kartu statistik = jumlah baris jenis itu pada 7 hari terakhir (bukan total seumur
hidup). Zona waktu = zona perangkat, sama seperti DateUtils.formatDisplayDate.
```

**`private fun buildActivityEvents(`**

```text
Menurunkan daftar kejadian 7 hari terakhir dari data yang ada (lihat catatan di atas).
```

**`if (c.summary.isNullOrBlank()) continue`**

```text
[UBAH, 12 Des — v2.2.127] Catatan bab dihapus (K-50): hanya ringkasan yang tercatat sebagai aktivitas bab.
```

**`fun AktivitasScreen(`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh (6 anggota dipakai); kini lima aliran data dan aksi membuka draft.
```

**`@Composable`**

```text
Ringkasan seluruh todo (dipindah dari Beranda): cincin persentase dan jumlah per status.
```

**`Box(Modifier.width(32.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {`**

```text
Kolom kiri: lingkaran ikon + garis penghubung vertikal ke baris berikutnya di hari yang sama.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/AkunGroup.kt

**`/** Kata yang harus diketik pengguna untuk membuka tombol hapus akun (dibandingkan tanpa p`**

```text
[PINDAH, 6 Des — v2.2.111, halaman Akun] Dipindah dari SettingsAccountGroups.kt (kini hanya berisi catatan) ke berkas
ini, karena grup ini sekarang bagian halaman Akun (AkunScreen), bukan lagi Pengaturan. Isi dan komentar TIDAK diubah,
selain tipe parameter `SettingsAkun` yang berganti nama menjadi [AkunUi].
```

**`internal const val DELETE_KEYWORD = "HAPUS"`**

```text
Kata yang harus diketik pengguna untuk membuka tombol hapus akun (dibandingkan tanpa peduli huruf besar-kecil).
```

**`@Composable`**

```text
── Grup: Akun & Sinkronisasi (opsional, V2.0.1) ───────────
```

**`var showEmailDialog by remember { mutableStateOf(false) }`**

```text
[UBAH, 12 Des — v2.2.125] Tampilan "belum masuk" pindah ke AkunMasukHero.kt (status memuat/galat/pemberitahuan ikut ke sana);
di sini tinggal status lembar form email.
```

**`val deleteLoading by akun.deleteLoading.collectAsState()`**

```text
[BARU, 7 Des — v2.2.116, hapus akun]
```

**`LaunchedEffect(user) { if (user == null) { showDeleteConfirm = false; deleteKeyword = "" }`**

```text
Berhasil dihapus -> pengguna otomatis keluar (user jadi null): tutup dialog dan kosongkan isian.
```

**`if (user == null) {`**

```text
[UBAH, 12 Des — v2.2.125] Belum masuk = tampilan penuh AkunMasukHero (bukan lagi kartu pengaturan); sudah masuk = kartu
Akun & Sinkronisasi seperti sebelumnya.
```

**`if (accountMismatchEmail != null) {`**

```text
[BARU] Akun beda dari yang terakhir disinkron di HP ini -> JANGAN nampilin tombol
sinkron biasa (bakal ditolak SyncManager kalau dipencet, lihat checkAccount).
Ganti sama peringatan + jalur resolusi eksplisit.
```

**`SettingsDivider()`**

```text
[BARU, 7 Des — v2.2.116] Hapus akun: sengaja dipisah jauh dari "Keluar" dan diberi warna bahaya.
```

**`if (showSwitchConfirm) {`**

```text
Konfirmasi eksplisit SEBELUM data lokal kehapus — pola sama kayak dialog hapus workspace
di WorkspaceListScreen.kt, biar konsisten gayanya di seluruh app.
```

**`if (showDeleteConfirm) {`**

```text
[BARU, 7 Des — v2.2.116, hapus akun] Konfirmasi dua langkah: baca peringatan, lalu ketik kata kunci. Tombol
konfirmasi mati sampai kata kunci cocok, dan seluruh dialog terkunci selama permintaan ke server berjalan.
```

**`internal fun formatLastSynced(ts: Long?): String {`**

```text
Format ringkas "kapan terakhir sinkron" — belum ada helper waktu-relatif lain di project ini,
jadi ditulis sendiri di sini, sengaja SEDERHANA (cuma buat satu baris status kecil), bukan
utility umum buat dipakai di tempat lain.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/AkunLoginDialogs.kt

**`private enum class EmailMode(val title: String, val action: String, val subtitle: String) `**

```text
[BARU, 8 Des — v2.2.118, login baru] Lembar dan dialog untuk cara masuk selain Google (sejak v2.2.125 form email berupa lembar dari bawah). Seluruh logika (validasi, panggilan
server, pesan galat) ada di LoginController; berkas ini hanya tampilan, sehingga tidak ada aturan yang tertulis dua kali.
```

**`private val FieldShape = RoundedCornerShape(14.dp)`**

```text
Sudut kolom isian di lembar dan dialog ini (lebih membulat daripada kolom isian bawaan aplikasi).
```

**`@Composable`**

```text
Kolom kata sandi dengan gembok di kiri dan tombol tampil/sembunyi di kanan. Tidak menyimpan apa pun selain status tampil di dalam komposisi.
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
[UBAH, 12 Des — v2.2.125] Dulu `EmailAuthDialog` (dialog tengah dengan tombol teks). Kini lembar dari bawah: judul besar dan
tombol tutup, kolom berikon, "Lupa kata sandi?" di kanan, satu tombol aksi selebar lembar, dan tautan ganti mode di bawahnya.
Tiga mode (masuk, daftar, atur ulang) dan seluruh logikanya TIDAK berubah; hanya bentuk tampilannya.
```

**`val loadingNow by rememberUpdatedState(loading)`**

```text
Selama permintaan berjalan, lembar tidak boleh ditutup (geser ke bawah ditolak), sama seperti dialog lamanya.
```

**`@Composable`**

```text
Baris kecil di dasar lembar: teks biasa lalu tautan aksen untuk berpindah mode.
```

**`@Composable`**

```text
Muncul setelah pengguna membuka tautan "atur ulang kata sandi" dari email dan sesi pemulihan berhasil dibuat.
Dipasang di tingkat aplikasi (MainActivity) karena tautan bisa dibuka dari layar mana pun.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/AkunMasukHero.kt

**`@Composable`**

```text
[BARU, 12 Des — v2.2.125, tampilan baru halaman Akun] Tampilan halaman Akun saat BELUM masuk: ikon besar, judul, daftar
manfaat, tombol Google (putih), pembatas "atau gunakan metode lain", lalu Discord, Facebook, dan Email. Dulu tampilan ini
berupa satu kartu pengaturan berisi baris "Belum Masuk" dan empat tombol persegi di dalam AkunGroup.
Hanya tampilan: seluruh aksi (masuk Google, masuk sosial, buka form email) dan seluruh status (memuat, galat, pemberitahuan)
tetap berasal dari [AkunUi]/[MasukUi] seperti sebelumnya, sehingga tidak ada aturan masuk yang tertulis dua kali.
```

**`Box(`**

```text
Ikon awan putus dalam lencana bersudut membulat.
```

**`Column(`**

```text
Manfaat masuk. Kalimatnya sengaja mengikuti perilaku nyata: sinkron berjalan sekali sesudah masuk dan lewat tombol
"Sinkron" (tidak otomatis tiap aplikasi dibuka), jadi tidak ditulis "otomatis".
```

**`SocialProvider.values().forEach { provider ->`**

```text
Tombol sosial membuka peramban lalu kembali lewat AuthCallbackActivity.
```

**`Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, vertic`**

```text
Catatan kaki. Hanya Kebijakan Privasi yang disebut karena hanya itu yang punya halaman (Ketentuan Layanan belum ada).
"Tidak dihapus saat masuk" benar: data lokal baru dihapus lewat "Pindah ke Akun Ini", setelah konfirmasi dan cadangan.
```

**`@Composable`**

```text
Satu baris manfaat: lingkaran bercentang (atau ikon kilau untuk fitur AI) lalu teks.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/AkunScreen.kt

**`/** Grup Akun: login Google dan sinkronisasi. (Dulu 'SettingsAkun' di SettingsScreen.kt; i`**

```text
[BARU, 6 Des — v2.2.111] Halaman Akun, terpisah dari Pengaturan. Isinya: kartu profil (foto, nama yang bisa diubah,
email) dan grup Akun & Sinkronisasi (masuk, sinkron, keluar, pindah akun; [AkunGroup]). Pengaturan tinggal Tampilan,
Lanjutan, Notifikasi, dan Data & Privasi. Dibuka dari ikon profil di header Beranda dan baris profil di drawer.
```

**`class AkunUi(`**

```text
Grup Akun: login Google dan sinkronisasi. (Dulu `SettingsAkun` di SettingsScreen.kt; isinya sama.)
```

**`val deleteLoading: StateFlow<Boolean>,`**

```text
[BARU, 7 Des — v2.2.116, hapus akun]
```

**`val masuk: MasukUi`**

```text
[BARU, 8 Des — v2.2.118, login baru]
```

**`class MasukUi(`**

```text
Cara masuk selain Google (v2.2.118): email + kata sandi, Discord, Facebook, serta pengisian kata sandi baru setelah tautan atur ulang.
```

**`class ProfilUi(`**

```text
Profil di halaman Akun: aliran state dan tiga aksi (simpan nama, hapus pesan galat, segarkan dari server).
```

**`LaunchedEffect(user?.id) { if (user != null) profil.refresh() }`**

```text
Buka halaman = ambil profil terbaru (nama yang diubah di perangkat lain). Gagal = diam, salinan lokal tetap dipakai.
```

**`@Composable`**

```text
Kartu profil: foto, nama, email, dan tombol ubah nama. Hanya tampil setelah masuk.
```

**`var wasSaving by remember { mutableStateOf(false) }`**

```text
Dialog ditutup sendiri begitu penyimpanan selesai tanpa galat; bila galat, dialog tetap terbuka dan menampilkannya.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/BagikanMasukDialog.kt

**`import android.widget.Toast`**

```text
[BARU, v2.2.163] Memilih Workspace tujuan untuk isi yang dibagikan dari aplikasi lain, lalu menyimpannya sebagai catatan.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/BerandaDashboard.kt

**`// [BARU, 16 Nov — redesain Beranda] Dasbor baru: Progres (reuse CompletionRing dari`**

```text
[PECAH, 21 Nov — Kelompok A audit SOLID] Seluruh isi file ini TADINYA bagian dari
WorkspaceListScreen.kt (composable BerandaDashboard + semua sub-bagiannya) — dipindah ke file
terpisah ini SEMATA-MATA buat ngecilin ukuran WorkspaceListScreen.kt yang sebelumnya 1087 baris
jadi dua file yang lebih kecil & fokus satu tanggung jawab (SRP), BUKAN perubahan tampilan/
perilaku apa pun. Isi tiap composable DISALIN APA ADANYA (copy-paste), nol ubahan logic.
`BerandaDashboard` & `MateriTerbaruRow` DIUBAH visibility dari `private` jadi `internal` (satu-
satunya perubahan non-kosmetik di sini) karena sekarang dipanggil LINTAS FILE dari
WorkspaceListScreen.kt (top-level `private` di Kotlin itu scope-nya PER FILE, bukan per
package) — project ini single-module jadi `internal` otomatis kebaca di semua file app ini,
pola sama persis kayak CompletionRing (ProgressScreen.kt) atau JadwalEntryRow (sekarang di
CommonComponents.kt, lihat catatan di sana). Composable turunan yang CUMA dipanggil di dalam
file ini sendiri (GreetingHeader, TodoHariIniSection/Row, ProgresRingRow, AksesCepatRow/Item,
LanjutkanCard, MateriTerbaruSection/RowItem, JadwalHariIniSection/TimelineRow) TETAP `private`
— nol ubahan visibility buat yang ini. `WorkspaceKamuHeader` SENGAJA TIDAK ikut pindah ke sini
— dia dipanggil langsung dari badan WorkspaceListScreen (bukan dari dalam BerandaDashboard) dan
lebih ke daftar Ruang Kerja (toggle Grid/List-nya), jadi tetap tinggal di sana.
[TIDAK DIUJI DI COMPILER] sama kayak seluruh ronde Kelompok A — lihat CHANGELOG.
```

**`// [UBAH TOTAL, 18-19 Nov — redesain Beranda tahap 2, Gambar 2] Urutan section BARU: salam`**

```text
[BARU, 16 Nov — redesain Beranda] Dasbor baru: Progres (reuse CompletionRing dari
ProgressScreen.kt — diubah `internal`, lihat catatan di sana), Akses Cepat (Workspace→buka
pencarian, AI→lanjut ke bab terakhir dibuka), "Lanjutkan" (bab terakhir dibuka), dan "Jadwal
Hari Ini" (ScheduleEntry BARU + Task yang deadline-nya hari ini, digabung satu daftar).
Desain referensi William (board "RKR Ruang Kerja Ringkas") dipakai buat STRUKTUR dasbornya
(ring+akses cepat+kartu lanjut+jadwal), TAPI semua teks berbau "belajar" diganti jadi netral
sesuai instruksi eksplisit William ("RKR bukan aplikasi belajar") — makanya judul-judul di
bawah cuma "Progres"/"Lanjutkan", bukan "Progres Belajar"/"Lanjutkan Belajar" kayak referensi
aslinya. Kalender & Catatan di desain referensi SENGAJA tidak diikutin (dikonfirmasi William:
"itu cuma kesalahan desain", Catatan udah ada di dalam Bab/Workspace).
```

**`@Composable`**

```text
[UBAH TOTAL, 18-19 Nov — redesain Beranda tahap 2, Gambar 2] Urutan section BARU: salam+
tagline → Progres (TETAP, lihat alasan di AktivitasScreen.kt kenapa Aktivitas jadi placeholder
kosong) → Todo Hari Ini (checklist Task INTERAKTIF, BARU — dulu Task hari-ini cuma ditampilin
statis digabung ke Jadwal Hari Ini, sekarang dipisah + bisa dicentang langsung) → Akses Cepat
(BARU: Draft/Favorit/Kalender/Todo List, ganti Workspace/AI versi lama — lihat AksesCepatRow)
→ Lanjutkan (TETAP, nol ubahan) → Materi Terbaru (BARU, lintas-workspace) → Jadwal Hari Ini
(gaya TIMELINE, SEKARANG murni ScheduleEntry — tugas hari-ini udah pindah ke Todo Hari Ini).
```

**`internal data class MateriTerbaruRow(val material: Material, val chapterName: String, val `**

```text
Baris data materi terbaru LINTAS workspace (BARU, 18-19 Nov) — nama Bab/Ruang-Kerja induk
SUDAH diresolve sebelum sampai sini (lihat `materiTerbaru` di WorkspaceListScreen), biar
Composable-nya sendiri nggak perlu tau soal lookup map sama sekali.
```

**`@Composable`**

```text
Salam + tagline (BARU, 18-19 Nov, gantiin teks "Ruang Kerja" di header lama yang sekarang
jadi wordmark "RKR" doang). `greeting` ("Selamat pagi"/dst) dihitung di WorkspaceListScreen
(nol ubahan logic-nya, cuma PINDAH dari header ke sini). [UBAH, 6 Des — v2.2.111] `greeting` sekarang
memuat nama depan pengguna yang sudah masuk ("Selamat pagi, William"); tanpa login tetap tanpa nama. Nama dirangkai
di WorkspaceListScreen dari profil akun (data/profile), bukan dari AuthUser.
```

**`@Composable`**

```text
"Todo Hari Ini" (BARU, 18-19 Nov) — checklist INTERAKTIF buat Task yang deadline-nya hari
ini (data `tasksToday` SAMA PERSIS kayak yang dulu dipakai statis di Jadwal Hari Ini, nol
ubahan filter/sumber data). BEDA dari sebelumnya: baris di sini bisa DIKETUK buat nyentang
(reuse vm.toggleTask lewat callback onToggle, pola identik TaskScreen.kt).
```

**`@Composable`**

```text
[UBAH TOTAL, 18-19 Nov — redesain Beranda tahap 2] Dulu Workspace/AI (2 item), sekarang
Draft/Favorit/Kalender/Todo List (4 item) — persis instruksi William: "Ganti ke Draft/Favorit/
Kalender/Todo List". Workspace & AI TIDAK hilang dari app, cuma akses-nya pindah:
- Workspace: sekarang section "Workspace Kamu" di bawah LanjutkanCard (lihat
WorkspaceKamuHeader) — daftarnya ITU SENDIRI Beranda ini, jadi "akses cepat" lewat search
di atasnya sudah cukup, Akses Cepat gak perlu nunjuk ke situ lagi.
- AI: SEKARANG TIDAK ADA pintu masuk global sama sekali (TIDAK dari tab, TIDAK dari Akses
Cepat, TIDAK dari kartu Beranda) — murni lewat tab Diskusi di dalam sebuah Bab, sesuai
instruksi eksplisit William: "Cuma lewat dalam sebuah Bab (buka Bab → tab Diskusi)".
[BELUM DIUJI/asumsi, lihat CHANGELOG] Pemetaan 4 tombol ini ke tujuan konkretnya ASUMSI saya
sendiri (belum dikonfirmasi eksplisit satu-satu oleh William):
- Draft   → buka drawer yang SUDAH ADA (isinya daftar Draft, sama kayak tombol Menu header
versi lama).
- Favorit → layar Favorit BARU (rute "favorit").
- Kalender→ layar Jadwal/Kalender PENUH BARU (rute "schedule"), BUKAN cuma scroll ke Jadwal
Hari Ini yang udah ada di Beranda.
- Todo List → [UBAH, 26 Nov] tab Jadwal, chip "Tugas" (halaman Tugas lama sudah dipensiunkan) —
BEDA dari "Todo Hari Ini" checklist di atas (yang itu cuma tugas tenggat HARI INI, yang ini
SEMUA tugas).
```

**`@Composable`**

```text
[UBAH, 23 Nov — laporan William: 4 kotak Akses Cepat kegedean] Padding/ikon/teks dikecilin
proporsional. [CATATAN JUJUR] tebakan terbaik, belum diukur di device beneran.
```

**`@Composable`**

```text
Kartu "Lanjutkan" — bab terakhir dibuka. Bar progres di sini JUJUR representasinya: rasio
tugas selesai di RUANG KERJA bab ini berada (bukan progres per-bab, yang memang belum ada
datanya sama sekali di model data — lihat catatan audit soal ini). Label teksnya sengaja
eksplisit "...di ruang kerja ini" biar gak kesan presisi per-bab yang sebenarnya gak ada.
```

**`Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAli`**

```text
[UBAH, 26 Nov — laporan William: kartu "Lanjutkan" terlalu besar dibanding kartu lain]
Padding Spacing.lg(16dp) → md(12dp) horizontal/10dp vertikal (sama skala kartu Progres &
Akses Cepat), jarak antar teks dirapatkan, judul 16→14sp, bar progres 6→4dp. Isi/logic
NOL diubah. [CATATAN JUJUR] ukuran tebakan proporsional, belum diukur di device.
```

**`@Composable`**

```text
"Materi Terbaru" (BARU, 18-19 Nov) — lintas SEMUA workspace, diurut updatedAt terbaru, dibatasi
5 item (`materiTerbaru` sudah di-slice di WorkspaceListScreen). Section ini SEMBUNYI TOTAL
kalau belum ada materi sama sekali di seluruh app (bukan nampilin EmptyHint kosong) — biar
Beranda nggak penuh "kotak kosong" pas user baru mulai pakai app. [KEPUTUSAN DESAIN sendiri,
belum dikonfirmasi William]. Tap → buka Bab INDUK materinya (belum ada layar detail Materi
tersendiri, lihat catatan lengkap di FavoritScreen.kt soal keterbatasan yang sama).
```

**`@Composable`**

```text
"Jadwal Hari Ini" — [UBAH, 18-19 Nov] SEKARANG murni ScheduleEntry, gaya TIMELINE (titik+garis
vertikal penghubung antar baris jam — lihat JadwalTimelineRow). Task tenggat-hari-ini yang
DULU digabung tampilannya ke sini sudah PINDAH ke TodoHariIniSection di atas (checklist bisa
dicentang — ScheduleEntry sendiri gak punya konsep "selesai", jadi makin masuk akal dipisah).
[BELUM DIUJI SECARA VISUAL] connector garis vertikal pakai pola Modifier.height(IntrinsicSize.
Min) + weight(1f) — idiom Compose yang sudah terbukti buat timeline, tapi tetap belum pernah
di-render beneran di sandbox ini (nol compiler Kotlin, lihat CHANGELOG).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/ChapterDetailScreen.kt

**`private val TABS = listOf(`**

```text
Host/scaffold layar detail bab — cuma ngatur header + pil navigasi mengambang + pindah
antar tab. Isi tiap tab ada di file terpisah biar nggak numpuk jadi satu
file raksasa:
- TabMateri.kt     → tab Materi (+ editor notebook, import OCR/URL/PDF)
- TabRingkasan.kt  → tab Ringkasan
- TabMindMap.kt    → tab Mind Map (+ dialog edit, outline, kategori)
- TabFlashcard.kt  → tab Flashcard
- TabDiskusi.kt    → tab Diskusi/chat
Semua tetap satu package (ui.screens) jadi saling kelihatan tanpa import
tambahan — fungsi tiap tab ditandai `internal` (bukan `private`) supaya
bisa dipanggil dari file ini.
```

**`private const val MINDMAP_PAGE = 2`**

```text
Tab Mind Map pakai gesture pan/zoom sendiri (detectTransformGestures) buat geser kanvas —
kalau swipe pager tetep nyala pas lagi di tab ini, geser buat mindahin kanvas malah
ke-tangkep pager jadi ganti tab. Tab lain aman: scroll horizontal tabel di NotebookEditor
ngikutin nested-scroll standar Compose, jadi nggak konflik kayak gesture custom kanvas.
```

**`private val FloatingTabBarSpace = 80.dp`**

```text
Ruang di bawah halaman tab yang disisakan untuk pil navigasi mengambang: tinggi pil 56 dp (item 48 dp + padding 4 dp
di dua sisi), jarak ke tepi 12 dp, dan napas 12 dp. Berlaku untuk SEMUA tab agar tidak ada yang tertutup pil
(tombol mengambang di tab Materi, kontrol kanvas Mind Map, dan kolom ketik Diskusi ada di bagian bawah).
```

**`internal class RingkasanUi(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3, langkah 7] Yang dibutuhkan tab Ringkasan dari luar: satu aliran state dan dua aksi.
```

**`internal class FlashcardUi(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3, langkah 7] Yang dibutuhkan tab Flashcard dari luar: tiga aliran state dan empat aksi.
```

**`internal class ChapterDetailUi(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3, langkah 7] Seluruh yang dibutuhkan layar detail Bab dari luar: Bab aktif, daftar
Materi, dan satu paket per tab ([MateriActions], [RingkasanUi], [MindMapUi], [FlashcardUi], [DiskusiUi]).
Dibuat dari AppViewModel di MainActivity; layar ini dan kelima tabnya tidak mengenal AppViewModel.
[UBAH, 12 Des — v2.2.127] Tab Catatan dihapus (keputusan pemilik proyek, K-50); aksi simpan Catatan ikut dibuang.
```

**`internal fun ChapterDetailScreen(chId: String, ui: ChapterDetailUi, onBack: () -> Unit, on`**

```text
[UBAH, 3 Des — audit SOLID ISP batch 3, langkah 7] Dulu `fun` publik menerima AppViewModel utuh; kini `internal` (paket tab
bertipe `internal`) dan menerima [ChapterDetailUi]. Satu-satunya pemanggil, MainActivity, ada di modul yang sama.
```

**`Scaffold(`**

```text
Dulu Column polos tanpa Scaffold — beda dari TaskScreen/WorkspaceDetailScreen yang
sama-sama pakai AppHeader lewat slot `topBar`. Konsekuensinya: layar ini nggak dapet
padding bawah otomatis buat navigation bar (kerasa kepotong/mepet di HP yang pakai
3 tombol navigasi, bukan gesture). Disamain strukturnya di sini.
```

**`val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0`**

```text
[UBAH, 12 Des — v2.2.128] Pil navigasi mengambang menggantikan baris tab di atas. Papan ketik terbuka
→ pil disembunyikan dan ruang cadangannya dilepas, supaya kolom ketik Diskusi menempel di papan ketik.
```

**`@Composable`**

```text
[BARU, 12 Des — v2.2.128] Pil navigasi mengambang di bawah layar detail Bab, menggantikan `ScrollableTabRow` di atas.
Tab terpilih menampilkan ikon + label, tab lain hanya ikon (label tetap dibaca pembaca layar lewat deskripsi ikon).
Tiap item setinggi 48 dp supaya sasaran sentuhnya memadai; lebar total sekitar 320 dp, muat di layar 360 dp.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/DraftEditor.kt

**`// ── DraftEditorOverlay — dulu dialog kecil (AppInput berkotak, minLines=5, tombol Simpan`**

```text
[DIPINDAH, audit item 2 — 27 Sep] DraftEditorOverlay + semua helper format/parser/serializer-nya
dipindah dari WorkspaceListScreen.kt (waktu itu 1358 baris nyampur 3 concern) ke file sendiri —
MURNI pindah kode, nggak ada logic yang berubah. Parser/serializer (parseDraftBlocks dkk.) ikut
pindah SEKALIAN ke sini (bukan dipecah lagi ke file ketiga) karena cuma dipakai DraftEditorOverlay
doang, gak ada pemanggil lain. DraftEditorOverlay sendiri berubah dari `private` jadi public —
dipanggil dari WorkspaceListScreen.kt (package sama, jadi gak perlu import tambahan di sana).
```

**`@Composable`**

```text
── DraftEditorOverlay — dulu dialog kecil (AppInput berkotak, minLines=5, tombol Simpan
manual). Sekarang overlay LAYAR PENUH: BasicTextField polos langsung di atas AppBg (TANPA
kotak/border, sama filosofinya kayak NotebookEditor buat materi), autosave debounced
berjalan sendiri di belakang layar — gak ada lagi tombol Simpan yang perlu ditekan.
initial=null berarti draft baru; draft baru & draft lama lewat overlay yang SAMA.
```

**`fun DraftEditorOverlay(`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh padahal hanya memakai 3 aksi draft; kini ketiganya dioper sebagai fungsi.
```

**`val blocks = remember(initial?.id) { mutableStateListOf<DraftBlock>().apply { addAll(parse`**

```text
[FIX2] content TextFieldValue TUNGGAL diganti daftar blok (lihat DraftBlock di atas) —
biar blok Tabel bisa dirender grid beneran, bukan teks pipe. focusedBlockId nge-track
blok Teks mana yang lagi diketik SEKARANG, dipakai tombol format (Checklist/Tebal/Judul/
Garis) buat nentuin blok mana yang harus diubah — tombol2 itu no-op kalau fokusnya lagi
di cell tabel (gak ada blok Txt yang id-nya cocok di focusedBlockId).
```

**`var focusRequestSeq by remember { mutableStateOf(0) }`**

```text
[FIX4] Token kepisah dari focusedBlockId — LaunchedEffect(focusedBlockId) yang lama BUG:
begitu keyboard ditutup manual (mis. back sekali, cuma nutup IME, overlay TETAP kebuka)
terus tap area kosong LAGI buat manggil focusEndOrCreateTrailingBlock(), blok yang
dituju SERING kali blok yang SAMA kayak sebelumnya (draft pendek cuma 1 blok teks) —
focusedBlockId di-set ke nilai yang UDAH SAMA, Compose nganggep "gak berubah", jadi
LaunchedEffect(focusedBlockId) gak restart & requestFocus() gak pernah kepanggil lagi.
Makanya "cuma bisa sekali doang". focusRequestSeq SELALU naik tiap ada permintaan fokus
terprogram (biar LaunchedEffect PASTI restart), walau target blok-nya sama kayak
sebelumnya. requestFocusOnBlock() ini yang dipanggil dari focusEndOrCreateTrailingBlock()
& insertTableBlock() (BUKAN dari onFocusChanged tap-langsung — itu udah dapet fokus asli
dari tap-nya sendiri, gak perlu diminta ulang secara terprogram).
```

**`var lastSavedTitle by remember(initial?.id) { mutableStateOf(originalTitle) }`**

```text
[FIX] Sebelumnya cuma ngebandingin content.isBlank() doang — LaunchedEffect(content) di
bawah SELALU jalan sekali pas pertama kali composable ini muncul (perilaku standar
Compose, bukan cuma pas content BERUBAH), jadi buka draft lama yang isinya udah ada,
diemin 700ms tanpa diketik apa-apa, tetep ke-autosave dan updatedAt ke-stempel ulang
seolah-olah baru diedit. lastSavedTitle/lastSavedContent ini nge-track APA YANG BENERAN
TERSIMPAN SEKARANG (bukan cuma "waktu dibuka") — autosave & commit di bawah cuma nulis
kalau title ATAU content SEKARANG beda dari ini, bukan cuma beda dari kondisi awal.
```

**`var exists by remember(initial?.id) { mutableStateOf(initial != null) }`**

```text
Udah "eksis" (ada barisnya di DB) sejak awal kalau ini draft LAMA; draft baru baru
dianggap eksis begitu autosave pertama kali beneran kesimpen (isinya udah nggak kosong).
```

**`var readMode by remember(initial?.id) { mutableStateOf(initial != null && opensInReadMode(`**

```text
[BARU, 15 Des] Draf yang sudah berisi dibuka dalam mode baca (rapi, tanpa papan ketik); draf baru langsung mode edit.
```

**`val flatContent = serializeDraftBlocks(blocks)`**

```text
Serialize SEMUA blok balik jadi satu String — sumber tunggal buat autosave, word count,
& commitAndClose. Dihitung ULANG tiap recomposition (bukan derivedStateOf) — draft
pendek, murah dihitung ulang, dan ini yang bikin scope composable ini ke-subscribe ke
SEMUA state blok (tfv tiap Txt, rows tiap Tbl) sekaligus tanpa wiring tambahan.
```

**`fun applyToFocusedText(transform: (TextFieldValue) -> TextFieldValue) {`**

```text
Terapin transform ke blok Teks yang lagi fokus. No-op kalau gak ada blok Teks yang
fokus (mis. lagi ngetik di cell tabel, atau abis insertTableBlock ngerusak fokus lama).
```

**`fun focusEndOrCreateTrailingBlock() {`**

```text
[FIX3] Dulu (SATU BasicTextField fillMaxSize) nge-tap DI MANA PUN di area konten selalu
fokusin field-nya, biar area kosong di bawah teks yang pendek pun tetep bisa dipake
buka keyboard. Sekarang tiap blok cuma setinggi isinya sendiri (fillMaxWidth doang),
jadi area kosong sisa di Column gak nempel ke composable manapun — makanya harus tap
PERSIS di baris teks. Fix: Box konten dikasih .clickable TRANSPARAN (indication=null)
yang cuma kepanggil kalau tap-nya JATUH DI RUANG KOSONG (gak kena field/tabel manapun,
yang duluan nangkep tap-nya sendiri) — mindahin kursor+fokus ke AKHIR blok Teks
TERAKHIR, atau bikin blok Teks baru kalau draft-nya diakhiri Tabel (gak ada blok Teks
buat disambung).
```

**`fun insertTableBlock() {`**

```text
[FIX2] Tombol Tabel SEKARANG bikin DraftBlock.Tbl langsung (bukan sisip teks pipe lagi
buat nunggu di-parse ulang) — blok Teks yang fokus dipotong PERSIS di posisi kursor jadi
[sebelum, TABEL BARU 2x2, sesudah], niru pola split yang udah disimulasikan Python.
[FIX3] Fokus dipindah ke blok "sesudah" yang baru (dulu di-null-in abis insert, jadi
user harus tap manual lagi) — sekarang bisa langsung lanjut ngetik abis nekan Tabel,
lewat requestFocusOnBlock() ([FIX4]) yang sama kayak focusEnd...() di atas.
```

**`if (exists) onDeleteDraft(draftId)`**

```text
dikosongin total -> hapus, jangan nyisain draft kosong
```

**`val current = Draft(`**

```text
[BARU] dismissedMatchWorkspaceId(s) & snoozedMatchUntil dibawa dari `initial` (draft
LAMA) — kalau nggak, status "udah pernah di-dismiss/di-snooze" ke-reset tiap draft
ini disimpan ulang, saran ekosistem draft yang sama bakal nyeletuk lagi padahal
udah pernah ditolak/ditunda. [FIX, 16 Okt] dismissedMatchWorkspaceIds (Set, lihat
Entities.kt) butuh perlakuan sama persis — gampang kelewat soalnya Draft(...) di
sini dibikin dari nol (bukan initial.copy()), jadi field yang gak disebut eksplisit
ke-reset ke default, BUKAN ke-preserve dari initial kayak .copy() biasanya.
```

**`favorited = initial?.favorited ?: false`**

```text
[FIX, 27 Nov] Field baru di Draft WAJIB dibawa di dua tempat ini — tanpa ini draft
favorit kehilangan tandanya tiap disimpan ulang (lihat catatan di atas).
```

**`val shouldSave = trimmedTitle != lastSavedTitle || trimmedContent != lastSavedContent`**

```text
Cuma upsert (dan nge-bump updatedAt) kalau isinya BENERAN beda dari yang udah
tersimpan — nutup draft tanpa ngedit apa-apa TIDAK menyentuh updatedAt sama sekali.
```

**`onSaveDraftAndCheckMatch(current, shouldSave) { onDismiss() }`**

```text
[FIX, laporan William 20 Sep: delay kemunculan saran di Notification Center;
FIX lagi 21 Sep: trigger sempat balik ilang karena rememberCoroutineScope() milik
Composable ini ke-cancel duluan pas Dialog di-dismiss sistem] Penyimpanan &
pengecekan sekarang jalan di viewModelScope (lihat saveDraftAndCheckMatch di
AppViewModel.kt) — onDismiss() (lewat callback onDone) baru dipanggil SETELAH
keduanya bener-bener kelar, dan coroutine-nya nggak keputus walau Dialog Compose
di sini keburu hilang dari layar duluan.
```

**`LaunchedEffect(title, flatContent) {`**

```text
Autosave debounced — nunggu 700ms jeda ketikan dulu, biar gak nulis ke disk tiap huruf.
LaunchedEffect(title, flatContent) otomatis batal-mulai-ulang tiap salah satunya berubah
(perilaku standar Compose), jadi cuma keystroke TERAKHIR yang beneran nyampe nyimpen.
[FIX] Guard "gak ada yang beda dari lastSaved" di awal nyegah autosave "hantu" pas draft
CUMA dibuka buat dibaca doang (LaunchedEffect tetap jalan sekali di awal walau gak
diapa-apain — itu kelakuan normal Compose, bukan berarti user ngedit sesuatu).
```

**`favorited = initial?.favorited ?: false`**

```text
[FIX, 27 Nov] lihat commitAndClose di atas
```

**`LaunchedEffect(focusRequestSeq) {`**

```text
[FIX4] Keyed ke focusRequestSeq (bukan focusedBlockId lagi) — lihat komentar di deklarasi
focusRequestSeq di atas buat alasannya. delay(120) niru pola SearchScreen.kt (dulu
overlay ini BUKAN Dialog jadi gak perlu; sekarang udah dibungkus Dialog, requestFocus()
sebelum animasi window-nya kelar bisa gak kena).
[FIX5] keyboardController?.show() ditambah — requestFocus() SENDIRIAN gak jamin IME
kebuka LAGI kalau field ini UDAH "focused" dari sebelumnya (back-press cuma nutup IME,
TIDAK ngilangin fokus Compose-nya) — makanya token di atas doang belum cukup, keyboard
tetep harus diminta muncul SECARA EKSPLISIT, gak boleh cuma efek samping requestFocus().
[FIX6] Ditambah panggilan InputMethodManager.SHOW_FORCED langsung juga sebagai jaring
pengaman — kalau keyboardController.show() internalnya ternyata pakai flag yang senasib
sama SHOW_IMPLICIT (bisa diabaikan sistem abis user nutup manual), panggilan tegas ini
yang mastiin keyboard beneran muncul.
```

**`if (readMode) return@LaunchedEffect`**

```text
mode baca: tidak ada kolom ketik yang bisa difokuskan
```

**`Dialog(onDismissRequest = { commitAndClose() }, properties = DialogProperties(usePlatformD`**

```text
[FIX] Sebelumnya overlay ini di-compose langsung di dalam NavHost tab "home", yang
di-padding Scaffold terluar (MainActivity.kt) buat nyisain tinggi NavigationBar bawah
(Beranda/Tugas/Progres) — imePadding() di Column jadinya ngitung "dasar layar" dari batas
ATAS NavigationBar itu, bukan dasar layar FISIK, jadi pas keyboard muncul toolbar
ke-dorong ngambang TERLALU TINGGI di atas keyboard (gap kosong warna AppBg sebesar tinggi
NavigationBar, antara toolbar & keyboard). Dialog(usePlatformDefaultWidth=false) niru pola
yang UDAH kebukti jalan di SearchScreen.kt: bikin WINDOW terpisah yang lepas total dari
padding Scaffold/NavHost, jadi fillMaxSize() di bawah beneran penuh layar fisik.
onDismissRequest diarahin ke commitAndClose() (bukan onDismiss polos) biar back-press
sistem TETAP lewat autosave/hapus-draft-kosong — BackHandler manual yang lama jadi gak
perlu lagi (malah berpotensi dobel-handle bareng onDismissRequest bawaan Dialog).
```

**`Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {`**

```text
[FIX] navigationBarsPadding() ditambahin SEBELUM imePadding() — proteksi dari system
nav bar/gesture area dulu kebawa gratis dari padding Scaffold, yang sekarang dilepas
lewat Dialog di atas; tanpa ini toolbar bisa ketutup gesture bar pas keyboard LAGI
KETUTUP. Urutan .navigationBarsPadding().imePadding() ini pola resmi Compose buat
"hindari yang lebih tinggi antara nav bar atau keyboard".
```

**`if (initial != null) {`**

```text
Titik-tiga cuma buat Hapus (draft lama doang) — tombol format (checklist/
bold/heading/tabel/divider) sengaja ditaruh di toolbar KHUSUS di bawah
(dekat keyboard), bukan di menu ini, biar gak perlu buka menu tiap format.
```

**`if (flatContent.isNotBlank()) {`**

```text
Ikon mata hanya muncul bila ada isi yang bisa dibaca.
```

**`SelectionContainer { MarkdownText(flatContent) }`**

```text
Tekan lama untuk memilih dan menyalin teks.
```

**`BoxWithConstraints(`**

```text
[FIX3] .clickable transparan ditambah di Box ini — tap yang JATUH DI RUANG KOSONG
(gak kena field/tabel manapun, itu duluan nangkep tap-nya sendiri lewat pointer
input masing-masing) lolos ke sini, manggil focusEndOrCreateTrailingBlock().
indication=null biar gak ada efek ripple, area kosong emang harusnya berasa
"nyambung" sama teks di atasnya, bukan kayak nge-tap tombol.
[FIX8] Box -> BoxWithConstraints — angka 400dp tetap (fixed) sebelumnya cuma
tebakan; di draft yang isinya dikit (sisa layar > 400dp) selalu nyisain "zona
mati" di bawahnya yang balik ngandelin .clickable+requestFocus() (TERBUKTI gak
reliable manggil keyboard, foto yang dikirim nunjukin persis batas ini). maxHeight
dari BoxWithConstraints itu tinggi AREA INI YANG SEBENERNYA — otomatis nyesuain
ke kondisi keyboard terbuka/tertutup (karena imePadding() di Column udah ngurangin
tinggi total SEBELUM nyampe sini) — jadi blok terakhir SELALU isi persis sisa
layar yang keliatan, gak lebih gak kurang, gak ada zona mati lagi.
```

**`val availableHeight = maxHeight`**

```text
[FIX9] Ditangkep ke val biasa DI SINI — BoxWithConstraintsScope.maxHeight
ke-blok Kotlin (@LayoutScopeMarker) kalau diakses implisit dari DALAM scope
lain (ColumnScope dari Column{} di bawah). Val Dp biasa gak punya masalah itu.
```

**`Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {`**

```text
[FIX2] Dulu SATU BasicTextField isi seluruh content. Sekarang blocks di-render
satu-satu — blok Teks tetep BasicTextField (format & cursor behavior gak
berubah), blok Tabel jadi TableGrid beneran. verticalScroll ditambah di
sini (dulu gak perlu, satu BasicTextField ngurus scroll-nya sendiri; sekarang
beberapa composable ditumpuk jadi Column-nya sendiri yang harus discroll).
```

**`.then(if (i == blocks.lastIndex) Modifier.heightIn(min = availableHeight) else Modifier)`**

```text
[FIX7]+[FIX8] Blok TERAKHIR dikasih tinggi minimum = SISA
RUANG BENERAN (maxHeight dari BoxWithConstraints, bukan
angka tebakan lagi) — niru fillMaxSize() versi lama, TAPI
cuma buat blok ini doang. Tujuannya: tap di "ruang kosong"
jadi tap ASLI ke BasicTextField ini (native Android
touch->focus->IME, TERBUKTI reliable — "tap presisi di
teks tetep jalan"), bukan lewat .clickable overlay +
requestFocus() terprogram yang ternyata TIDAK cukup buat
manggil keyboard balik. .clickable di atas TETAP
dipertahankan sebagai jaring pengaman buat kasus tepi
(mis. blok terakhir kebetulan lebih tinggi dari maxHeight
karena isinya udah panjang, jadi ruang kosong SEBENERNYA
udah abis di layar itu).
```

**`}`**

```text
akhir cabang mode edit (judul + kolom ketik)
```

**`if (!readMode) Row(`**

```text
── Toolbar format — dibangun khusus buat Draft, bukan migrasi ke mesin NotebookEditor
(itu block-based, dirancang buat Materi terstruktur; Draft tetap satu String panjang
buat DISIMPAN-nya, "rich"-nya dari syntax ringan + VisualTransformation read-time +
[FIX2] blok Tabel yang di-render grid beneran, biar gak perlu migrasi skema sync).
Checklist & Heading pakai TOGGLE-DI-BARIS-KURSOR, BUKAN deteksi-tap-di-atas-glyph —
sengaja dihindari karena itu butuh TextLayoutResult + pointerInput buat mapping
posisi-tap ke baris, riskan meleset tanpa bisa dites compile langsung. Toggle lewat
tombol lebih eksplisit: taruh kursor di baris yang mau diubah, baru tap tombolnya.
Semua tombol format lewat applyToFocusedText() sekarang (no-op kalau fokus lagi di
cell tabel), Tabel lewat insertTableBlock() (lihat [FIX2] di atasnya).
```

**`applyToFocusedText { insertAtCursor(it, "\n$DRAFT_DIVIDER_LINE\n") }`**

```text
[FIX] Dulu cuma "---" (3 dash, nyaris gak keliatan) — sekarang pakai
DRAFT_DIVIDER_LINE (30 dash) biar berasa kayak garis penuh di layar HP.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/DraftText.kt

**`// ── Helper format Draft — dipakai toolbar baru di atas (checklist/bold/heading/tabel/div`**

```text
[PECAH, 5 Des — audit SOLID SRP] Dipindah apa adanya dari DraftEditor.kt (isi dan komentar tidak diubah; modifier
`private` pada deklarasi tingkat atas menjadi `internal` karena kini beda berkas).
```

**`internal const val CHECKBOX_UNCHECKED = "☐"`**

```text
── Helper format Draft — dipakai toolbar baru di atas (checklist/bold/heading/tabel/divider).
SEMUA beroperasi di atas TextFieldValue (bukan String polos) khusus biar tau POSISI KURSOR
SEKARANG, jadi insert/toggle-nya kejadian PERSIS di titik yang diketik user, bukan asal
nempel di akhir teks. Sengaja dipisah dari mesin block-based NotebookEditor — Draft tetap
satu String panjang (nggak ada migrasi data model / skema sync), "rich"-nya murni dari
syntax ringan (☐/☑, **, #, |tabel|, ---) + VisualTransformation pas nge-render.
Alasan lengkap kenapa kedua editor TERPISAH (dan apa saja yang boleh dibagi): editor/ARSITEKTUR_EDITOR.md.
```

**`internal val DRAFT_DIVIDER_LINE = "-".repeat(30)`**

```text
[FIX] Dulu tombol Divider nyisipin "---" doang (3 dash) — nyaris gak keliatan sebagai garis di
layar HP biasa, dan gak ada styling apapun buat itu (VisualTransformation di bawah gak nyentuh
dash/pipe sama sekali sebelumnya). 30 dash tetep valid thematic-break Markdown (CommonMark: 3+
dash berturut = <hr>) — jadi >=3 dipertahanin di regex biar draft LAMA yang masih pakai "---"
manual ikut kena styling dim juga (backward compatible), gak cuma draft baru.
```

**`internal val DRAFT_TABLE_SEPARATOR_REGEX = Regex("^\\|[\\s:\\-|]+\\|$")`**

```text
Baris separator tabel (mis. "|---------|---------|" atau baris kosong "|         |         |")
— murni struktural/belum keisi, jadi didim + dipaksa monospace biar gak ngalihin perhatian dari
baris isi/header beneran (yang cuma dipaksa monospace tanpa didim, lihat when-block di bawah).
```

**`internal fun toggleLinePrefix(value: TextFieldValue, prefix: String): TextFieldValue {`**

```text
Toggle prefix (dipakai buat "# " Heading) di baris tempat kursor SEKARANG berada — kalau baris
itu udah diawali prefix-nya (abaikan spasi di depan), dibuang; kalau belum, ditambahin.
[FIX] Checklist DULU juga lewat fungsi generik ini dengan prefix "☐ " — masalahnya fungsi ini
cuma ngerti SATU prefix tetap, jadi nge-tap tombol Checklist di baris yang udah "☑ " (checked)
gak match stripped.startsWith("☐ ") dan malah numpuk jadi "☐ ☑ ...", DAN gak ada jalan lain buat
nulis "☑ " ke teks sama sekali (simbolnya cuma pernah dipakai buat STYLING di
rememberDraftRichTextTransformation) — checklist gak akan bisa dicentang selama-lamanya.
Checklist sekarang pakai toggleChecklistLine() sendiri di bawah yang ngerti dua-duanya &
cycle 3 state.
```

**`internal fun toggleChecklistLine(value: TextFieldValue): TextFieldValue {`**

```text
Cycle checklist di baris kursor SEKARANG: (gak ada checkbox) -> "☐ " -> "☑ " -> (gak ada
checkbox) -> ulang lagi. Ditulis TERPISAH dari toggleLinePrefix (lihat [FIX] di doc-nya) karena
butuh ngerti DUA prefix berbeda, bukan cuma satu. "☐" & "☑" sama-sama 1 code unit UTF-16 (BMP)
jadi tukar ☐<->☑ gak geser panjang teks / posisi kursor sama sekali — cuma cabang HAPUS & TAMBAH
yang perlu koreksi posisi kursor, pola sama kayak toggleLinePrefix.
```

**`value.copy(text = newText)`**

```text
panjang gak berubah -> posisi kursor gak perlu digeser
```

**`internal fun wrapSelectionBold(value: TextFieldValue): TextFieldValue {`**

```text
Bungkus teks yang lagi diseleksi dengan "**...**". Kalau gak ada seleksi (cuma kursor doang),
sisipin "****" dengan kursor pas di tengah, siap diketik langsung.
```

**`internal fun insertAtCursor(value: TextFieldValue, insertion: String): TextFieldValue {`**

```text
Sisip teks di posisi kursor SEKARANG (dipakai tombol Garis pembatas; Tabel sekarang pakai
insertTableBlock() di DraftEditorOverlay, bukan sisip teks lagi — lihat [FIX2] di bawah).
```

**`internal sealed class DraftBlock(val id: Int) {`**

```text
── [FIX2] Tabel Draft SEBELUMNYA "rich"-nya cuma teks pipe di-monospace-in lewat
VisualTransformation — kelurus tapi tetep teks polos, bukan tabel beneran (gak ada
border/cell/tombol tambah baris-kolom). VisualTransformation emang gak bisa gambar grid;
dia cuma bisa ganti GAYA teks, gak bisa bikin layout 2D. Jadi sekarang content Draft
dipecah jadi daftar blok Teks/Tabel DI RUNTIME doang (DraftBlock) — blok Tabel dirender
sebagai grid Compose beneran (border + BasicTextField per cell) lewat TableGrid — komposabel
yang SAMA dengan tabel di NotebookEditor (TableEditor.kt), yang juga jadi sumber
parseTableLines()/buildTableMarkdown() (bukan nulis ulang parser).
Yang DISIMPAN ke DB/sync TETAP satu String polos kayak sebelumnya (serializeDraftBlocks)
— draft lama/baru tetap kompatibel, TIDAK ada migrasi skema.
Konversi teks->tabel HANYA kejadian pas: (1) draft dibuka pertama kali (parseDraftBlocks
baca ulang konten tersimpan), atau (2) tombol Tabel ditekan (insertTableBlock, bikin blok
baru langsung tanpa lewat teks). ENGGAK ada scan-ulang tiap keystroke — ngetik manual
"|begini|" gak otomatis jadi grid sampai draft ditutup-buka lagi (dihindari sengaja,
scan tiap keystroke = segmen berubah tiap ketikan = fokus/kursor gampang keganggu).
```

**`val focusRequester = FocusRequester()`**

```text
[FIX3] Tiap blok Teks punya FocusRequester SENDIRI (dulu cuma blok pertama yang
punya) — biar fokus bisa dipindah ke BLOK MANA PUN secara terprogram: tap area
kosong di bawah semua blok (focusEndOrCreateTrailingBlock) atau abis insertTableBlock.
```

**`internal fun isDraftTableLine(line: String): Boolean {`**

```text
Baris dianggap bagian tabel kalau (setelah di-trim) diawali & diakhiri "|" dan panjangnya
>1 (biar satu karakter "|" nyasar doang gak keanggep tabel). Heuristik SAMA persis kayak
yang dulu dipakai VisualTransformation, cuma sekarang dipakai buat SEGMENTASI blok.
```

**`internal fun parseDraftBlocks(text: String): List<DraftBlock> {`**

```text
Pecah content mentah jadi daftar blok Teks/Tabel. Udah disimulasikan di Python dulu
(round-trip parse->serialize buat ~10 kasus tepi: kosong, tabel di awal/akhir/tengah,
dua tabel berdempet, baris kosong di sekitar tabel, dst) sebelum ditulis di sini.
```

**`if (blocks.last() is DraftBlock.Tbl) {`**

```text
[FIX7] Kalau draft diakhiri Tabel (jarang, biasanya cuma konten lama), tetep tambahin
satu blok Teks kosong di akhir — biar SELALU ada field asli buat "nyerap" tap di ruang
kosong bawah layar (lihat pemakaian .heightIn(min=...) di blok TERAKHIR, DraftEditorOverlay).
```

**`internal fun serializeDraftBlocks(blocks: List<DraftBlock>): String =`**

```text
Kebalikan parseDraftBlocks — gabung semua blok balik jadi satu String buat disimpan.
Blok Tabel lewat buildTableMarkdown() (sama persis dipakai TableEditor.kt/NotebookEditor).
```

**`@Composable`**

```text
VisualTransformation READ-TIME doang (teks yang BENERAN tersimpan tetap markdown polos) —
nge-bold rentang "**...**" & mbesarin baris "# "/"## ", nge-dim+coret baris checklist yang
udah dicentang, plus [FIX] nge-dim baris divider ("---" dst) & bikin baris tabel (diawali "|")
monospace biar kolomnya kebaca sejajar (baris separator "|---------|---------|" ikut didim
karena struktural, bukan isi). Sebelumnya tabel & divider PLAIN aja, gak disentuh sama sekali
di sini walau komentar desain di atas DraftEditorOverlay udah nyebut keduanya sebagai bagian
dari "rich". OffsetMapping.Identity karena panjang teks yang dirender SAMA PERSIS kayak
aslinya (cuma nambah gaya, bukan nyembunyiin karakter) — gak perlu mapping manual.
Warna (AppTextDim) WAJIB ditangkep di sini (konteks composable), BUKAN di dalam lambda
VisualTransformation-nya sendiri — itu jalan di luar composition, sama kasusnya kayak Str
yang sempet salah dipanggil di dalam scope.launch beberapa sesi lalu.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/FavoritScreen.kt

**`/**`**

```text
[BARU, 18-19 Nov — Task #49 "Bangun sistem Favorit"] Layar Favorit — bagian KEDUA dari fitur
Favorit (bagian PERTAMA: field `favorited` di 5 entity + toggleFavoriteXxx() di AppViewModel,
sudah dikerjakan & diverifikasi duluan, lihat Entities.kt/AppViewModel.kt). Sesuai instruksi
eksplisit William: "Yang bisa di masukkan ke favorit itu semua, tapi nanti di dalam favorit
ada kategori nya sendiri, dan itu di tandai dengan icon heart, atau hati(love)" — LINTAS JENIS
(Workspace/Chapter/Material/Task/Draft), dikategorikan per jenis, ikon hati buat toggle.
Layar ini SENDIRI yang filter `.favorited` dari flow GLOBAL (vm.workspaces/allChapters/
allMaterials/tasks/drafts — SEMUANYA sudah ada, allChapters/allMaterials BARU ditambah ronde
ini) — bukan AppViewModel yang expose list ter-filter, biar nggak nambah StateFlow baru lagi
tiap butuh kombinasi filter (lihat catatan di AppViewModel.kt dekat toggleFavoriteWorkspace).
Navigasi per jenis (disesuaikan rute yang BENERAN ada di NavHost, MainActivity.kt — TIDAK ada
rute "material/{id}" atau "task/{id}" di codebase ini):
- Workspace favorit → buka Workspace-nya langsung (onOpenWorkspace).
- Chapter favorit   → buka Chapter-nya langsung (onOpenChapter).
- Material favorit  → BELUM ada layar detail Materi tersendiri, materi dilihat di dalam tab
Materi suatu Bab — jadi diarahkan ke Chapter INDUK materinya (onOpenChapter(chapterId)),
BUKAN dibuka langsung ke materinya. [BELUM DIUJI/asumsi jujur, lihat CHANGELOG]
- Task favorit      → TaskScreen.kt juga TIDAK punya rute per-tugas (daftar datar semua
tugas) — diarahkan ke layar Tugas (onOpenTasks), BUKAN ke tugas spesifiknya. Keterbatasan
ini APA ADANYA, bukan disembunyikan.
- Draft favorit     → overlay draftEditTarget yang SAMA PERSIS dipakai di drawer Beranda
(vm.setDraftEditTarget), dipanggil LANGSUNG dari sini (overlay-nya dirender global di
MainActivity.kt, bereaksi ke state vm ini ada di layar mana pun).
```

**`class FavoriteActions(`**

```text
[BARU, 30 Nov — audit SOLID ISP] Aksi yang dipakai layar Favorit (tandai/lepas favorit per jenis + buka draft),
dikelompokkan supaya layar tidak perlu mengenal AppViewModel.
```

**`fun FavoritScreen(`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh (11 anggota dipakai); kini lima aliran data dan [actions].
```

**`onClick = { onOpenChapter(m.chapterId) }`**

```text
Belum ada layar detail Materi tersendiri — arahkan ke Bab induknya.
```

**`onClick = onOpenTasks`**

```text
Belum ada rute per-tugas — arahkan ke layar Tugas (daftar datar).
```

**`@Composable`**

```text
Kartu pembungkus satu kategori Favorit — pola kartu+divider PERSIS sama kayak
JadwalHariIniSection di WorkspaceListScreen.kt, cuma generic lewat tipe T.
```

**`IconButton(onClick = onToggleFavorite, modifier = Modifier.size(40.dp)) {`**

```text
[CATATAN] Bukan IconActionBtn biasa (tint-nya SELALU AppTextMuted, lihat
CommonComponents.kt) — hati di layar ini perlu kelihatan "aktif" (merah/Danger) biar
jelas beda dari ikon biasa, konsisten sama makna universal ikon hati ke-isi.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/HomeDrawer.kt

**`// ── Side drawer Beranda, niru pola sidebar chat AI (list ringkas + "baru" di atas +`**

```text
[DIPINDAH, audit item 2 — 27 Sep] HomeDrawerContent & HomeDrawerRow dipindah dari
WorkspaceListScreen.kt (waktu itu 1358 baris nyampur 3 concern: layar Beranda, drawer, &
draft editor) ke file sendiri — MURNI pindah kode, nggak ada logic yang berubah. Aman tanpa
perubahan import di MainActivity.kt: package-nya SAMA (com.ruangkerja.companion.ui.screens),
dan visibilitas Kotlin itu per-package bukan per-file, jadi HomeDrawerContent (public) tetap
langsung kepanggil dari sana persis kayak sebelumnya.
```

**`@Composable`**

```text
── Side drawer Beranda, niru pola sidebar chat AI (list ringkas + "baru" di atas +
pengaturan di bawah). Isinya DRAFT (catatan cepat) — bukan Ruang Kerja, itu tetap di
konten utama Beranda kayak sebelumnya.
[FIX, 22 Sep] Gak private lagi — dipanggil dari RuangKerjaApp (MainActivity.kt) sekarang,
soalnya ModalNavigationDrawer yang make dia udah pindah ke sana. ──
```

**`profil: ProfilRingkas, onProfile: () -> Unit`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Baris profil di bawah Pengaturan: foto + nama akun yang sedang masuk.
```

**`ModalDrawerSheet(drawerContainerColor = AppBgCard, drawerContentColor = AppText, drawerSha`**

```text
Lebar dinaikin sedikit (280→312dp) & radius sudut dihapus total (RectangleShape) —
drawer sekarang persegi tegas, bukan melengkung di sisi kanannya.
```

**`val preview = draftDisplayTitle(d)`**

```text
[UBAH, 19 Okt] Logic cuplikan diekstrak ke util/DraftNaming.kt (draftDisplayTitle) biar
dipakai bareng popup saran & NotificationCenterScreen juga — bukan cuma di drawer ini.
```

**`CardMenuAction("Pindahkan", RkrIcon.Folder.vector(), onClick = onMove),`**

```text
[BARU, 18 Okt — masukan William: "siapkan juga pemindahan custom jadi user
bisa pindahin itu sesuka hati"] Entry point pemindahan MANUAL — beda dari
saran otomatis (ekosistem draft), ini user yang milih sendiri Ruang Kerja
tujuannya, kapan aja, gak harus nunggu ada kecocokan kata kunci dulu.
Icons.Default.Folder dipilih (bukan ikon panah/"move") biar aman dari resiko
mismatch namespace AutoMirrored kayak yang sempat bikin build gagal sebelumnya.
```

**`CardMenuAction(if (d.favorited) "Hapus dari Favorit" else "Tambah ke Favorit", RkrIcon.Fav`**

```text
[BARU, 27 Nov] Satu-satunya jalan menandai draft sebagai Favorit.
```

**`@Composable`**

```text
[BARU, 6 Des — v2.2.111] Baris profil di drawer: foto dan nama akun yang sedang masuk, ketuk untuk membuka halaman Akun.
Belum masuk: ikon akun dengan "Akun" dan ajakan masuk.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/JadwalParts.kt

**`/** Menu 2-pilihan (Agenda/Tugas) dipicu FAB Jadwal — gaya & struktur niru 'CreateMenuShee`**

```text
[PECAH, 5 Des — audit SOLID SRP] Dipindah apa adanya dari JadwalScreen.kt (isi dan komentar tidak diubah; modifier
`private` pada deklarasi tingkat atas menjadi `internal` karena kini beda berkas).
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
Menu 2-pilihan (Agenda/Tugas) dipicu FAB Jadwal — gaya & struktur niru `CreateMenuSheet`
(WorkspaceListScreen.kt, private di sana jadi TIDAK bisa dipinjam langsung — tulis ulang
versi kecil khusus di sini, label/ikon beda konteks).
```

**`@Composable`**

```text
Kartu kalender bulan — grid 7 kolom (Minggu di kolom pertama, SESUAI referensi gambar
William), dibangun pakai Column+Row biasa (BUKAN LazyVerticalGrid) karena cuma dipanggil
dari dalam SATU `item{}` LazyColumn induk — nge-nest lazy-di-dalam-lazy butuh constraint
tinggi manual & lebih riskan dipastikan benar tanpa compiler/preview, sedangkan grid 6×7
sel biasa ringan banget buat di-render penuh tanpa virtualisasi.
```

**`val leadingBlanks = firstOfMonth.dayOfWeek.value % 7`**

```text
java.time.DayOfWeek.value: 1=Senin..7=Minggu. Grid ini Minggu-kolom-pertama, jadi
jumlah sel kosong di depan = dayOfWeek.value % 7 (Minggu(7)%7=0 — pas, Senin(1)%7=1
sel kosong, ..., Sabtu(6)%7=6 sel kosong).
```

**`@Composable`**

```text
Baris "Agenda Mendatang" — Agenda (ScheduleEntry) bisa diketuk buat ubah (reuse
ScheduleEntryDialog, lewat callback `onClick`); Tugas SENGAJA TIDAK bisa diketuk (lihat
catatan cakupan panjang di atas file ini — belum ada layar edit Tugas yang dibuka dari sini).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/JadwalScreen.kt

**`/** Permintaan satu-kali dari luar (Beranda/Favorit) agar Jadwal langsung membuka chip "Tu`**

```text
[DITULIS ULANG TOTAL, 24 Nov — permintaan langsung William: "Halaman jadwal di buat kayak
gini bisa kan?" + screenshot referensi (kalender grid bulan + sel per-tanggal, tab "Semua/
Agenda/Tugas", detail per-tanggal "Agenda"+"Todo List", "Agenda Mendatang"). Versi SEBELUMNYA
(18 Nov) cuma daftar flat ScheduleEntry dikelompokkan per NAMA HARI (Senin..Minggu), lepas
dari tanggal kalender beneran — versi ini gantinya satu kalender bulan sungguhan + detail per
tanggal yang dipilih.
[KEPUTUSAN SKEMA — PENTING, baca sebelum ubah apa pun di sini] ScheduleEntry TIDAK dikasih
field tanggal spesifik baru (TETAP daysOfWeek: Set<Int> berulang-mingguan, lihat Entities.kt —
SENGAJA TIDAK diubah skemanya ronde ini). Jadi "Agenda" di kalender ini = ScheduleEntry yang
daysOfWeek-nya cocok sama day-of-week tanggal itu (diproyeksikan ke kalender beneran, bukan
data tanggal-spesifik baru), sedangkan "Tugas"/Todo List = Task.deadline (field yang MEMANG
sudah tanggal spesifik, "yyyy-MM-dd") yang sama persis dengan tanggal itu. Titik dua-warna di
grid: hijau (Success) = ada Agenda di tanggal itu, kuning/amber (Warn) = ada Tugas bertenggat
di tanggal itu — bukan biru seperti referensi gambar, SENGAJA pakai 2 warna semantik yang
SUDAH ADA di token tema (Success/Warn) dari pada nulis warna baru yang belum ada pasangan
light/dark-nya diverifikasi (lihat ui/theme/Color.kt — cuma Danger/Success/Warn yang punya
pola itu).
[SENGAJA DIPANGKAS dari referensi, demi 1 file per ronde & minim risiko — lihat CHANGELOG
buat daftar lengkap]: (1) Header global "RKR + cari/notifikasi/profil" dari referensi TIDAK
diduplikasi di sini — tetap pakai AppHeader standar yang sudah dipakai semua layar lain,
biar nggak nambah parameter/callback baru ke MainActivity.kt (yang berarti ronde ini CUMA
nyentuh 1 file). (3) Baris "Agenda Mendatang" buat Tugas SENGAJA tidak bisa diketuk (belum ada
layar edit Tugas tersendiri yang bisa dibuka dari sini) — baris Agenda tetap bisa diketuk buat
ubah (reuse ScheduleEntryDialog, sama seperti baris di kartu "Agenda" biasa).
[UBAH, 26 Nov — permintaan William: "Aku mau semua logic dari halaman [Tugas & Jadwal] itu di
pindah [ke Jadwal]" + "di halaman jadwal utama bikin Fab nya bisa bikin Todo list atau jadwal,
dikasih pilihan kayak di beranda"] Halaman TaskScreen.kt (rute "tasks") DIPENSIUNKAN — seluruh
logic-nya pindah ke sini:
- FAB buka menu 2-pilihan (Jadwal / Todo List), lihat `JadwalCreateMenuSheet` di bawah.
"Todo List" pakai `AddTaskSheet` (ui/components/AddTaskSheet.kt, ekstraksi form "Tugas Baru").
- Chip "Tugas" sekarang membuka MANAJER TUGAS penuh (semua tugas, bukan per-tanggal): filter
status Semua/Belum/Dikerjakan/Selesai, centang, pil prioritas/status, tenggat, menu titik-tiga
(sinkron Google Calendar/kalender HP, pengingat, hapus) lewat `TaskManageRow`
(ui/components/TaskManageRow.kt, dipindah apa adanya dari TaskRow TaskScreen.kt).
- Plumbing izin kalender/notifikasi + OAuth Google Calendar (ensure*) DISALIN dari TaskScreen.kt
ke sini (TaskScreen.kt dikosongkan, jadi ini satu-satunya salinan untuk baris tugas).
- Kartu "Todo List" di Akses Cepat Beranda & item Favorit mengarah ke sini lewat
`JadwalLaunchRequest` (langsung membuka chip "Tugas").
```

**`internal object JadwalLaunchRequest { var openTasksTab: Boolean = false }`**

```text
Permintaan satu-kali dari luar (Beranda/Favorit) agar Jadwal langsung membuka chip "Tugas".
Plain var cukup — dibaca SEKALI saat JadwalScreen pertama kali dikomposisi lalu di-reset.
```

**`class JadwalAgenda(`**

```text
[BARU, 2 Des — audit SOLID ISP batch 3] Bagian Agenda yang dibutuhkan layar Jadwal dari luar: satu aliran state dan tiga aksi.
Dibuat dari AppViewModel di MainActivity; layar ini tidak mengenal AppViewModel.
```

**`class JadwalTugas(`**

```text
[BARU, 2 Des — audit SOLID ISP batch 3] Bagian Tugas yang dibutuhkan layar Jadwal dari luar: empat aliran state dan tujuh aksi.
Dibuat dari AppViewModel di MainActivity; layar ini tidak mengenal AppViewModel.
```

**`fun JadwalScreen(agenda: JadwalAgenda, tugas: JadwalTugas) {`**

```text
[UBAH, 2 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (15 anggota dipakai); kini [JadwalAgenda] dan [JadwalTugas].
```

**`val workspaces by tugas.workspaces.collectAsStateWithLifecycle()`**

```text
[BARU, 25 Nov — kelola Tugas di Jadwal] 3 StateFlow baru yang dibutuhkan AddTaskSheet
(workspaces/currentUser) + penanganan error vm.addTask/vm.deleteTask (taskError), pola
identik TaskScreen.kt.
```

**`val today = remember { try { DateUtils.currentDate() } catch (e: Exception) { LocalDate.no`**

```text
Pola identik layar lain (WorkspaceListScreen.kt todayDow) — gagal AMAN ke LocalDate.now()
device kalau DateUtils sempat melempar, bukan nge-crash seluruh layar.
```

**`var filterType by remember { mutableIntStateOf(if (JadwalLaunchRequest.openTasksTab) 1 els`**

```text
-1 = Semua, 0 = Agenda, 1 = Tugas
```

**`var taskStatusFilter by remember { mutableIntStateOf(-1) }`**

```text
khusus chip Tugas: -1 Semua, 0 Belum, 1 Dikerjakan, 2 Selesai
```

**`var showCreateMenu by remember { mutableStateOf(false) }`**

```text
[BARU, 25 Nov] showCreateMenu = menu 2-pilihan (Agenda/Tugas) yang dibuka FAB; showAddTask =
sheet "Tugas Baru" (AddTaskSheet). showDialog (ScheduleEntryDialog, buat Agenda) di atas
TETAP seperti sebelumnya, nol diubah.
```

**`var pendingCalGrant by remember { mutableStateOf<(() -> Unit)?>(null) }`**

```text
[BARU, 26 Nov — dipindah dari TaskScreen.kt] Plumbing izin kalender/notifikasi + OAuth Google
Calendar buat menu titik-tiga baris tugas. Logic NOL diubah dari TaskScreen.kt (lihat catatan
panjang di sana dulu soal login = preferensi, gagal Google → turun ke kalender HP).
```

**`val upcoming = remember(scheduleEntries, tasks, today) {`**

```text
"Agenda Mendatang" — jendela 14 hari ke depan DARI HARI INI (bukan dari selectedDate),
biar daftar ini tetap stabil walau user lagi geser-geser bulan di kalender. Agenda
(ScheduleEntry berulang) ikut muncul di SETIAP tanggal yang day-of-week-nya cocok dalam
jendela itu (bisa lebih dari sekali kalau entry-nya berulang >1x dalam 14 hari) — Tugas
cuma muncul SEKALI persis di tanggal deadline-nya, dan yang statusnya sudah "Selesai"
(status==2) disaring keluar (gak ada gunanya diingatkan lagi).
```

**`FloatingActionButton(`**

```text
[UBAH, 25 Nov] Dulu langsung buka ScheduleEntryDialog (cuma Agenda). Sekarang buka
menu 2-pilihan dulu (Agenda/Tugas) — lihat JadwalCreateMenuSheet di bawah file ini.
```

**`item {`**

```text
[BARU, 26 Nov] Manajer Tugas penuh (isi bekas TaskScreen.kt): filter status + semua tugas.
```

**`if (showDialog) {`**

```text
Dialog tambah/ubah — REUSE ScheduleEntryDialog (CommonComponents.kt) apa adanya, NOL
ubahan dari versi sebelumnya.
```

**`if (showCreateMenu) {`**

```text
[BARU, 25 Nov] Menu 2-pilihan dipicu FAB — "Agenda" buka ScheduleEntryDialog (perilaku
lama), "Tugas" buka AddTaskSheet (BARU, lihat ui/components/AddTaskSheet.kt).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/LegalLinks.kt

**`internal object LegalLinks {`**

```text
[BARU, 7 Des — v2.2.117, kesiapan rilis] Alamat halaman hukum yang dihosting lewat GitHub Pages (sumber: folder `docs/`
di repo, berkas `privasi.html` dan `hapus-akun.html`). Alamat yang sama harus dimasukkan di Play Console (kebijakan
privasi dan tautan hapus akun), di layar persetujuan OAuth Google, dan di pengaturan aplikasi Facebook.
Bila alamat Pages berubah, cukup ubah di sini dan di tiga tempat itu.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/LicensesDialog.kt

**`private class OssEntry(val name: String, val owner: String, val license: String)`**

```text
[BARU, 6 Des — kesiapan rilis] Layar "Lisensi Sumber Terbuka" (dialog di Pengaturan > Data & Privasi). Memuat lisensi aplikasi
sendiri (MIT, berkas LICENSE di akar repo) dan daftar pustaka pihak ketiga beserta lisensinya, sebagai atribusi yang umumnya
dipersyaratkan lisensi Apache-2.0 dan MIT saat biner didistribusikan. Daftar mengikuti `dependencies` di app/build.gradle;
bila dependensi runtime ditambah atau dihapus, ubah juga [OSS_LIBRARIES] di bawah. Dependensi debug dan tes tidak ikut rilis.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/LoginBrandButton.kt

**`/** Penyedia masuk yang punya logo. 'fileName' = nama berkas drawable (tanpa ekstensi) yan`**

```text
[BARU, 8 Des — v2.2.119, logo penyedia login] Tombol masuk dengan logo penyedia.
Logo resmi Google, Discord, dan Facebook TIDAK ikut di kode ini: itu merek dagang masing-masing dan tiap penyedia punya
aturan pemakaian sendiri (tombol "Masuk dengan Google", logo Discord, logo "f" Facebook). Berkas logo resmi diunduh pemilik
proyek dari halaman merek penyedia dan diletakkan di `app/src/main/res/drawable/` dengan nama persis di [LoginBrand.fileName].
Logo dicari saat aplikasi berjalan (bukan lewat `R.drawable.x`), jadi aplikasi TETAP terbangun dan berjalan walau berkas
belum ada: tombolnya memakai ikon umum sebagai pengganti. Berkas logo sengaja BUKAN berawalan `ic_` (itu ikon garis putih
milik RkrAssetResourcesTest) melainkan `brand_`.
```

**`internal enum class LoginBrand(val fileName: String?) {`**

```text
Penyedia masuk yang punya logo. `fileName` = nama berkas drawable (tanpa ekstensi) yang disediakan pemilik proyek.
```

**`Email(null)`**

```text
Email tidak punya merek; memakai ikon surat RKR (`ic_mail`) yang selalu ada.
```

**`@Composable`**

```text
Logo penyedia bila berkasnya ada; bila tidak, ikon umum "masuk" yang ikut diwarnai tema.
```

**`@Composable`**

```text
Tombol seragam untuk semua cara masuk: bentuk pil, logo di kiri teks, isi di tengah.
[UBAH, 12 Des — v2.2.125, tampilan baru halaman Akun] Dulu persegi bergaris tinggi 44dp. `light` = isi putih dengan teks
gelap (dipakai tombol Google, mengikuti tampilan tombol masuk Google); lainnya berisi warna kartu dengan garis tipis.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/MindMapDialogs.kt

**`// ── Detail node (mode lihat) ──────────────────────────────`**

```text
[PECAH, 5 Des — audit SOLID SRP] Dipindah apa adanya dari TabMindMap.kt (isi dan komentar tidak diubah; modifier
`private` pada deklarasi tingkat atas menjadi `internal` karena kini beda berkas).
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
── Detail node (mode lihat) ──────────────────────────────
```

**`MarkdownInlineText(node.note, color = AppText, fontSize = 14.sp, lineHeight = 20.sp)`**

```text
[FIX, 12 Nov — Tahap 1 arsitektur, audit "markdown mentah kelihatan"] note
bisa hasil "Buat dengan AI"/"Lengkapi dengan AI" — MarkdownInlineText render
bold/italic/strikethrough/kode-nya, bukan tampil mentah.
```

**`GhostBtn("Sub-node", onAddChild, Modifier.weight(1f), icon = RkrIcon.Add.vector())`**

```text
Sub-node bisa punya sub-node lagi: tombol ini ada di SETIAP node, di tingkat berapa pun.
```

**`internal fun linkText(outgoing: Boolean, relation: String, other: String): String = when {`**

```text
Teks satu cross-link di daftar: "→ menyebabkan · Node" / "← Node · menyebabkan"; tanpa label, tidak mengarang label generik.
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
── Edit node (mode edit) ─────────────────────────────────
```

**`EyebrowLabel("Struktur")`**

```text
Struktur di ATAS (tambah sub-node, hubungkan, geser) supaya mudah ditemukan — sub-node bisa punya sub-node lagi.
```

**`@Composable`**

```text
── Pemilih kategori: kosakata sebagai saran, teks bebas tetap boleh ──
```

**`@Composable`**

```text
── Dialog: tambah node ──
```

**`@Composable`**

```text
── Dialog: cross-link (pilih node tujuan, lalu jenis hubungan) ──
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/NotificationCenterScreen.kt

**`private val STATUS_TABS = listOf(`**

```text
[BARU, Fase 2 ekosistem draft] "RKR Notification Center" — riwayat saran draft->workspace,
dikelompokkan per hari (spek bagian 7B). BEDA dari notifikasi Android (Fase 3, belum
digarap): ini persisten, nyimpen histori & status, hidup di dalam app doang.
[UBAH, 18 Okt — masukan William: "buat ada beberapa kategori... belum direspon... nanti...
udah dilihat belum dipindah... diabaikan"] Dulu CUMA dikelompokkan per TANGGAL, semua status
kecampur jadi satu list panjang. Sekarang ada TAB status dulu (pola "kotak masuk"), baru di
DALAM tab itu dikelompokkan per tanggal kayak sebelumnya (groupSuggestionsByDay gak berubah
sama sekali, cuma sekarang dipanggil di list yang UDAH difilter per status). Urutan tab dari
yang paling perlu aksi ke yang udah "kelar": Belum Direspon (PENDING) → Nanti (SNOOZED) →
Dilihat (SEEN) → Diabaikan (DISMISSED) → Dipindahkan (ACCEPTED). Default buka di tab PENDING.
```

**`fun NotificationCenterScreen(`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh (2 anggota dipakai); kini hanya riwayat saran dan aksi membuka ulang.
```

**`val pagerState = rememberPagerState(pageCount = { STATUS_TABS.size })`**

```text
[UBAH, 19 Okt — masukan William: "buat agak bisa pindah dari tab satu ke tab lain
dengan cara di slide mirip kayak di halaman bab"] selectedTab lokal diganti pagerState —
pola SAMA persis dengan ChapterDetailScreen.kt (tab row + HorizontalPager, indikator &
Tab.selected ngikutin pagerState.currentPage) biar kedua layar yang sama-sama punya tab
konsisten caranya pindah tab: tap ATAU geser, bukan cuma tap kayak dulu.
```

**`Column(horizontalAlignment = Alignment.CenterHorizontally) {`**

```text
[UBAH, 7 Des — v2.2.115] Ditambah ilustrasi Empty State; teks dan kondisinya tetap.
```

**`Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {`**

```text
[BARU, 18 Okt] Beda dari pesan kosong total di atas — ini kosong KARENA
tab yang lagi dipilih memang tidak memiliki isi, bukan karena belum pernah ada saran.
```

**`SuggestionRow(s, onClick = { onReopenSuggestion(s) })`**

```text
[UBAH, 19 Okt — masukan William: "untuk munculin pop up nya
nggak usah di tutup halaman notifikasi biar aja tetep di
dalam sana, ribet kalau harus buka tutup lagi"] Dulu onBack()
dipanggil abis reopenSuggestion() biar pop-up-nya (yang waktu
itu CUMA dirender di WorkspaceListScreen/Beranda) kelihatan.
Sekarang pop-up draftMatch (& overlay edit draft, chapterPicker,
newChapterPrompt) dipindah ke level RuangKerjaApp (MainActivity.
kt) — nempel DI ATAS NavHost, jadi otomatis muncul di layar MANA
PUN termasuk di sini. onBack() gak perlu lagi — malah
nutup halaman ini tiap kali, yang sekarang justru dihindari.
```

**`val actionable = s.status == "SEEN" || s.status == "SNOOZED" || s.status == "PENDING"`**

```text
Cuma saran yang belum "kelar" (masih SEEN/SNOOZED/PENDING) yang bisa di-tap buat munculin
lagi pop-up 4-aksinya — yang udah ACCEPTED/DISMISSED itu histori doang, dibaca aja.
```

**`val (icon, desc) = when (s.status) {`**

```text
[FIX, 18 Okt — masukan William: "jangan 'kemungkinan cocok', kayak plin-plan"] Sama
persis dengan popup di WorkspaceListScreen.kt: ganti hedging "Kemungkinan sesuai dengan"
jadi pernyataan langsung, tetap dibedain lewat kadar kata-katanya per confidence.
```

**`private fun groupSuggestionsByDay(list: List<DraftSuggestion>): List<Pair<String, List<Dra`**

```text
Kelompokkan per tanggal (berdasar updatedAt, biar riwayat status TERBARU yang nentuin
posisinya, bukan kapan pertama kali disaranin), label "Hari ini"/"Kemarin" buat 2 hari
terakhir, tanggal biasa buat yang lebih lama — sesuai contoh di spek bagian 7B.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/ProgressScreen.kt

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
── Layout section ini diadaptasi dari referensi Kotlin/Compose yang dikasih user (dashboard
bergaya "bento": cincin lingkaran buat rasio penyelesaian, kartu per-ruang-kerja pakai bar,
sudut lebih membulat) — TAPI dikonversi ke token warna gelap kita sendiri, bukan warna terang
aslinya. Bagian yang murni fitur baru di referensi (AI Coach/feedback, Focus Timer Pomodoro,
shortcut ke Tugas) sengaja NGGAK diikutin, sesuai instruksi "fitur tetap sama".
[UBAH, 23 Nov — Kelompok B #8 audit SOLID, ISP pilot] Dulu `fun ProgressScreen(vm: AppViewModel)`
— nerima SELURUH AppViewModel (106 fungsi/56 StateFlow) padahal layar ini nyatanya cuma baca 2
StateFlow doang (workspaces, tasks), nol panggil fungsi apa pun. Sesuai arahan audit ("ganti jadi
2-4 parameter lambda/state spesifik, MULAI dari layar ber-pemakaian-rendah sebagai pilot
sebelum nyapu semua 17 layar" — ProgressScreen salah satu dari 5 kandidat yang disebut eksplisit
di laporan), sekarang nerima LANGSUNG 2 StateFlow yang dipakai, bukan `vm` utuh. Nama parameter
SENGAJA beda dari nama lokal (`workspacesFlow`/`tasksFlow` vs `workspaces`/`tasks` di baris
bawah) — biar nggak ada shadowing parameter-oleh-val-lokal yang sama nama (fungsional aman di
Kotlin, tapi bikin bingung baca & belum pernah dipakai pola ini di file lain project ini).
Satu-satunya call site (MainActivity.kt, composable("progress")) ikut diubah jadi
`ProgressScreen(vm.workspaces, vm.tasks)` — isi/logic badan fungsi di bawah ini NOL berubah
selain baris val workspaces/tasks yang sekarang manggil parameter baru, bukan `vm.xxx` lagi.
`AppRepository`/`LocalStorage` (poin #9 di audit, "nunggu/bareng poin #8") BELUM disentuh sama
sekali ronde ini — itu giliran berikutnya, SENGAJA dipisah biar satu hal per ronde.
```

**`Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {`**

```text
Sengaja TANPA kartu — cuma kartu ringkasan paling atas yang dipertahankan
sebagai "hero", sisanya jadi section polos biar Progres gak numpuk kartu.
```

**`@Composable`**

```text
Cincin rasio penyelesaian digambar manual pakai Canvas — diadaptasi dari referensi, tapi
warnanya pakai token gelap kita (AppBgMuted buat track, Success buat progres).
[FIX, 16 Nov — dipakai bareng Beranda] Dulu `private` (cuma kepake di file ini). Diubah jadi
`internal` (satu kata doang, TANPA ubah isi/logic) biar WorkspaceListScreen.kt (satu package
yang sama: com.ruangkerja.companion.ui.screens) bisa pakai cincin yang SAMA PERSIS buat kartu
"Progres" di Beranda — biar nggak ada dua implementasi canvas-ring yang kebetulan mirip tapi
diam-diam beda kalau salah satu diubah nanti.
[UBAH, 23 Nov — laporan William: "kartu Progres" di Beranda kerasa kegedean] Parameter
size/stroke/fontSize BARU, semuanya DEFAULT ke nilai LAMA (84.dp/8.dp/17.sp) — tab Progres
sendiri (pemanggilnya di bawah, baris ~49) manggil CompletionRing(completionRatio) TANPA
parameter baru ini, jadi ukurannya di tab Progres NOL BERUBAH. Yang berubah cuma pemanggilan
dari ProgresRingRow (BerandaDashboard.kt) yang sekarang ngirim nilai lebih kecil secara
eksplisit — lihat catatan di situ. [CATATAN JUJUR] Angka pengecilan di sini TEBAKAN TERBAIK
(proporsional, bukan diukur dari device beneran) — kalau masih kurang/kelebihan kecil, tinggal
bilang, gampang disetel lagi.
```

**`Column(modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizonta`**

```text
Sengaja TANPA background/border kartu — 4 kotak berjejer kayak kemarin kelihatan
penuh kartu (arahan terbaru: Progres jangan terlalu ngandelin card). Badge ikon kecil
di atas cukup buat identitas visual per stat, tanpa bingkai di sekeliling tile-nya.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/SearchScreen.kt

**`@Composable`**

```text
Search universal — cari lintas workspace/bab/materi sekaligus, ditampilkan sebagai
overlay full-screen (bukan route NavHost baru, biar gampang dipanggil dari mana aja).
Hasil "materi" ngarah ke ID bab-nya (materi nggak punya layar sendiri).
```

**`search: (String) -> List<SearchResult>,`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh padahal cuma memanggil search(); kini hanya fungsi pencariannya.
```

**`LaunchedEffect(query) {`**

```text
Debounce kecil biar nggak nge-filter ulang di SETIAP karakter kalau user ngetik cepat
```

**`delay(120)`**

```text
kasih waktu Dialog selesai animasi muncul dulu sebelum minta fokus
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/SettingsAccountGroups.kt

**(akhir berkas)**

```text
[DIKOSONGKAN, 6 Des — v2.2.111, halaman Akun] Berkas ini tidak berisi kode lagi dan AMAN DIHAPUS. AkunGroup pindah ke
AkunGroup.kt (bagian halaman Akun), DataGroup pindah ke SettingsDataGroup.kt. Berkas ini sengaja disertakan dalam zip
(bukan hanya dihapus) agar proyek tetap terbangun walaupun berkas lama belum sempat dihapus: tanpa ini, AkunGroup dan
DataGroup akan terdeklarasi dua kali.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/SettingsAiGroups.kt

**`// ── [BARU] Grup: Fitur Lanjutan ───────────────────────────`**

```text
[PECAH, 5 Des — audit SOLID SRP] Dipindah apa adanya dari SettingsScreen.kt (isi dan komentar tidak diubah; modifier
`private` pada deklarasi tingkat atas menjadi `internal` karena kini beda berkas).
```

**`@Composable`**

```text
── [BARU] Grup: Fitur Lanjutan ───────────────────────────
Saklar induk untuk pengaturan tambahan. Untuk sekarang isinya baru satu: Konfigurasi API (API key
sendiri). Dimatikan = konfigurasi API tetap TERSIMPAN tapi tidak dipakai, aplikasi kembali ke AI
bawaan (lihat AiEngine.advancedEnabled). Grup "Konfigurasi AI" (kartu status, info model, Tes
koneksi AI) sudah dihapus — hanya berguna saat debugging, dan penyebab kegagalan AI sekarang
tampil langsung di pesan error tiap fitur.
```

**`@Composable`**

```text
[BARU, 29 Nov — perbaikan Jina] API key Jina Reader (opsional) untuk "Impor dari URL". Tanpa key permintaan
bersifat anonim dengan batas laju paling ketat; dengan key batasnya lebih longgar dan impor lebih stabil.
Key hanya dipakai saat Fitur Lanjutan aktif (bagian ini hanya tampil saat saklar itu aktif).
```

**`@Composable`**

```text
Konfigurasi API (BYOK): form API key sendiri. Form diisi dari konfigurasi TERSIMPAN (bukan yang
sedang berlaku) dan dibaca ulang setiap bagian ini muncul lagi setelah saklar dinyalakan.
```

**`ai.advancedEnabled = true`**

```text
Form ini hanya tampil saat Fitur Lanjutan aktif — simpan nilai itu secara eksplisit, supaya
tidak ikut berubah lewat nilai bawaan (yang bergantung ada/tidaknya key tersimpan).
```

**`ai.advancedEnabled = true`**

```text
tetap aktif setelah key dihapus (lihat komentar di tombol Simpan)
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/SettingsDataGroup.kt

**`// ── Grup: Data & Privasi ──────────────────────────────────`**

```text
[PINDAH, 6 Des — v2.2.111, halaman Akun] Dipindah dari SettingsAccountGroups.kt, yang namanya sudah tidak sesuai
isinya setelah Akun dipisah dari Pengaturan. Isi dan komentar TIDAK diubah.
```

**`@Composable`**

```text
── Grup: Data & Privasi ──────────────────────────────────
```

**`val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent(`**

```text
Impor lewat Storage Access Framework (GetContent) — user milih file JSON hasil "Ekspor
Data" sebelumnya, hasilnya Uri (bukan path langsung), makanya restoreFromFile terima Uri.
```

**`SettingsRow(`**

```text
[BARU, 13 Des — v2.2.129] Laporan galat otomatis: BAWAAN MENYALA (keputusan William), dimatikan di sini.
```

**`SettingsRow(icon = RkrIcon.Link.vector(), title = "Kebijakan Privasi", desc = "Data apa ya`**

```text
[BARU, 7 Des — v2.2.117] Kebijakan privasi dan petunjuk hapus akun (halaman web; dibuka di peramban).
```

**`if (showImportConfirm) {`**

```text
Konfirmasi SEBELUM buka file picker — impor bisa nimpa data yang ID-nya sama, jadi user
harus ngerti risikonya dulu (pola sama kayak dialog switch-akun & hapus workspace).
```

**`@Composable`**

```text
── Halaman Tentang ───────────────────────────────────────
```

**`SettingsRow(icon = RkrIcon.File.vector(), title = "Lisensi Sumber Terbuka", desc = "Lisens`**

```text
[BARU, 6 Des — kesiapan rilis] Atribusi lisensi aplikasi dan pustaka pihak ketiga.
```

**`@Composable`**

```text
[BARU, 13 Des — v2.2.129] Menjelaskan secara terbuka apa yang dikirim laporan galat, ke mana, dan berapa lama disimpan,
lalu menampilkan contoh laporan (data perangkat milik pengguna sendiri, jejak karangan).
```

**`if (BuildConfig.DEBUG) {`**

```text
Tombol uji hanya ada di build debug (yang Anda pasang dari AndroidIDE); tidak muncul di build rilis.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/SettingsScreen.kt

**`// [UBAH, 2 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (±37 anggota di`**

```text
── Settings full-screen, mobile-first, list-grouped (pola shadcn Dialog/Settings) ──
```

**`/** Grup Tampilan: tema, warna aksen, bahasa. */`**

```text
[UBAH, 2 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (±37 anggota dipakai). Kini tiap grup
menerima paket kecil yang berisi HANYA state dan aksi miliknya; AppViewModel dirakit ke paket-paket ini di
MainActivity. Grup "Lanjutan" memakai antarmuka peran AI [AiSettings], bukan AiEngine konkret.
```

**`class SettingsTampilan(`**

```text
Grup Tampilan: tema, warna aksen, bahasa.
```

**`class SettingsNotifikasi(`**

```text
Grup Notifikasi: jam tenang, pengingat harian, saran draft.
```

**`/** Grup Data: ekspor dan pemulihan dari berkas. */`**

```text
[PINDAH, 6 Des — v2.2.111] Grup Akun (login Google dan sinkronisasi) tidak lagi di Pengaturan; kelasnya kini `AkunUi`
di AkunScreen.kt dan tampil di halaman Akun.
```

**`class SettingsData(`**

```text
Grup Data: ekspor dan pemulihan dari berkas.
```

**`private enum class SettingsPage { TAMPILAN, NOTIFIKASI, LANJUTAN, PENGGUNAAN, KONEKSI, DAT`**

```text
Halaman di dalam Pengaturan. `null` berarti daftar kategori.
```

**`fun SettingsScreen(`**

```text
[UBAH, v2.2.158] Satu halaman panjang diganti daftar kategori; tiap kategori punya halaman sendiri. Perpindahan halaman
disimpan di sini (bukan rute navigasi), supaya paket parameter dan perakitan di AppNavRoutes tidak berubah.
```

**`var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }`**

```text
rememberSaveable: pemilih berkas impor bisa membuat Activity dibuat ulang; halaman Data harus tetap terbuka.
```

**`key(page) {`**

```text
key: tiap halaman punya posisi gulir sendiri.
```

**`@Composable`**

```text
── Daftar kategori ───────────────────────────────────────
```

**`@Composable`**

```text
── Grup: Tampilan ────────────────────────────────────────
```

**`@Composable`**

```text
── Grup: Notifikasi ──────────────────────────────────────
```

**`LaunchedEffect(dailyReminder, draftSuggestionNotif) {`**

```text
Cek ulang tiap kali salah satu toggle notifikasi nyala, biar hint izin selalu akurat
(misal user cabut izin dari Setelan HP di luar app, terus balik lagi ke sini).
```

**`notifikasi.setDailyReminderEnabled(checked)`**

```text
Switch-nya SELALU langsung merespons — izin notifikasi dicek terpisah
di bawah, nggak nge-block toggle-nya sendiri kalau izin belum ada/ditolak.
```

**`@Composable`**

```text
── Reusable: Card group dengan title di luar (pola shadcn) ──
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/SettingsServiceGroups.kt

**`import android.net.Uri`**

```text
[BARU, v2.2.159] Halaman Penggunaan AI dan Koneksi.
[UBAH, v2.2.161] Halaman Koneksi mendapat Google Drive (cadangkan dan pulihkan).
[UBAH, v2.2.160] Kuota akun dan perangkat digabung jadi satu angka.
```

**`private fun resetTimeLabel(): String {`**

```text
Jam setempat saat kuota diatur ulang: server menghitung per hari UTC.
```

**`@Composable`**

```text
── Halaman Penggunaan AI ─────────────────────────────────
```

**`val quota = if (data.account.left <= data.device.left) data.account else data.device`**

```text
Server membatasi per akun dan per perangkat dengan cara hitung berbeda; yang ditampilkan hanya batas
yang paling cepat habis, supaya pengguna melihat satu angka saja.
```

**`@Composable`**

```text
── Halaman Koneksi ───────────────────────────────────────
```

**`@Composable`**

```text
── Google Drive ──────────────────────────────────────────
```

**`LaunchedEffect(Unit) {`**

```text
Saat halaman dibuka hanya memeriksa: layar izin baru muncul setelah tombol Sambungkan ditekan.
```

**`fun withDrive(progress: String, block: suspend (String) -> Unit) {`**

```text
Ambil token baru (token lama bisa kedaluwarsa), lalu jalankan [block].
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TabDiskusi.kt

**`private fun thinkingLevelLabel(level: String?): String = when (level) {`**

```text
── TAB: DISKUSI ──────────────────────────────────────────
[BARU, 13 Nov] Label tampilan level thinking — dipisah dari nilai yang dikirim ke server
("low"/"medium"/"high", lihat AiEngine.chatThinkingLevel) biar teks Indonesia di sini bebas
diubah kapan aja tanpa nyentuh kontrak nilai yang disimpan/dikirim.
```

**`@Composable`**

```text
[BARU, 16 Nov — permintaan William: animasi streaming "jangan tiba-tiba banyak"] Reveal
bertahap PURE TAMPILAN — data `msg.text` di StateFlow/penyimpanan SELALU utuh & akurat
persis seperti sebelumnya (tidak disentuh sama sekali di sini), cuma versi yang DITAMPILKAN
yang "mengejar" secara animasi tiap kali teksnya tumbuh. Ini sengaja ditaruh di layer UI
doang (TabDiskusi.kt) — TIDAK ada perubahan apa pun ke AppViewModel/AiEngine/AiProxyClient/
ChatStreamEvent (kontrak streaming yang baru selesai TAHAP 2 kemarin tidak disentuh).
Kenapa perlu: provider yang BENERAN native-streaming (Gemini/Cloudflare/SiliconFlow/
OpenRouter) kirim delta kecil2 jadi sudah kelihatan nyicil dari sendirinya — TAPI provider
fallback yang buffered (groq/nvidia/zai/cohere/aionlabs, lihat §3.1 audit streaming 14 Nov)
kirim SATU delta gede isi jawaban lengkap sekaligus, yang kalau ditampilkan apa adanya ya
persis keluhan "tiba-tiba banyak". Animatable dipilih (bukan loop delay manual) karena bisa
"mengejar" target yang terus berubah (delta baru datang sebelum animasi lama kelar) tanpa
perlu nulis ulang logic cancel/restart sendiri. Reset checkpoint (teks mengecil — lihat
AppViewModel.sendChat, strategi restart_from_beginning) SENGAJA snap langsung (bukan
animasi mundur, yang bakal aneh dilihat) baru lanjut animasi maju lagi dari situ. Begitu
status bukan STREAMING lagi (Done/ServerError), fungsi ini dilewati total — pesan lama di
riwayat tetap tampil instan, nol biaya animasi.
```

**`val durasiMs = ((target - revealed.value) * 12).toInt().coerceIn(80, 1200)`**

```text
~12ms/karakter buat delta kecil terasa halus, dibatasi 80ms–1200ms biar delta
RAKSASA (provider buffered di atas) tetap selesai kebaca cepat, bukan nunggu lama.
```

**`internal class DiskusiUi(`**

```text
[BARU, 30 Nov — audit SOLID ISP] Seluruh yang dibutuhkan tab Diskusi dari luar: lima aliran state dan enam aksi.
Dibuat dari AppViewModel di MainActivity (lewat ChapterDetailUi); tab ini tidak mengenal AppViewModel.
```

**`internal fun TabDiskusi(ch: Chapter, diskusi: DiskusiUi) {`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh (11 anggota dipakai); kini [DiskusiUi].
```

**`val threads by diskusi.threads.collectAsStateWithLifecycle()`**

```text
[BARU, 13 Nov — permintaan William: histori multi-thread + pilih level thinking]
```

**`val streamingMsg = msgs.lastOrNull { it.status == "STREAMING" }`**

```text
[BARU, 16 Nov — permintaan William: "layarnya ikut turun"] Efek di atas cuma jalan pas
JUMLAH pesan berubah (placeholder STREAMING baru dibuat) — begitu placeholder itu ADA,
ukurannya terus membesar tiap delta (lihat AppViewModel.sendChat, updateChatMessage) tanpa
msgs.size berubah lagi, jadi list TIDAK ikut turun lagi selama sisa streaming. Efek baru
ini yang nutup itu — keyed ke PANJANG teks pesan yang lagi STREAMING, bukan ke isi
persisnya (biar gak retrigger kalau cuma status yang berubah tanpa teks berubah).
"isNearBottom" sengaja dicek dulu: kalau user lagi scroll ke atas baca riwayat lama,
jangan dipaksa balik ke bawah tiap delta masuk — pola umum di aplikasi chat.
```

**`Column(Modifier.fillMaxSize().imePadding()) {`**

```text
.imePadding() di sini yang bikin SELURUH kolom (daftar pesan + input) ikut naik
pas keyboard muncul, bukan ketutup diem di tempat kayak sebelumnya.
```

**`Row(`**

```text
[BARU, 13 Nov] Header: riwayat percakapan (kiri) + pilih level thinking (kanan).
CATATAN SKOPE SENGAJA: tombol thinking SELALU ditampilkan (gak disembunyikan pas
provider BYOK non-Gemini aktif di Pengaturan > Lanjutan) — menghindari plumbing
reaktif baru dari situ ke sini. Note kecil di bawah dropdown yang menjelaskan cakupan,
bukan menyembunyikan kontrolnya. Loading mid-switch-thread BUKAN per-thread (lihat
AppViewModel.sendChat) — edge case kecil yang sengaja diterima apa adanya, bukan bug.
```

**`leadingIcon = { Icon(RkrIcon.Sparkles.vector(), null, modifier = Modifier.size(14.dp)) }`**

```text
[CATATAN] AutoAwesome dipilih (bukan ikon "otak"/psikologi yang kurang
pasti ada di paket material-icons-extended) — juga konsisten sama ikon
tombol "Bantu" AI yang sudah ada di TabFlashcard/TabRingkasan.
```

**`Text(`**

```text
[CATATAN JUJUR, 13 Nov — lihat keputusan-implementasi-ai-proxy §16] Berlaku
nyata HANYA kalau: (a) pakai API key Gemini sendiri di Pengaturan > Lanjutan
(langsung berfungsi), ATAU (b) mode bawaan SETELAH server ai-proxy diupdate
(BELUM — field terkirim tapi diabaikan server saat ini). HAPUS paragraf ini
begitu ai-proxy sudah forward field ini ke Gemini.
```

**`BoxWithConstraints(Modifier.fillMaxWidth()) {`**

```text
BoxWithConstraints buat tau lebar layar yang tersedia, jadi 85% itu jadi
BATAS MAKSIMAL doang (buat pesan panjang) — bubble pendek kayak "halo"/"test"
sekarang ngikutin lebar teksnya sendiri (wrapContentWidth), nggak dipaksa lebar.
```

**`.animateContentSize()`**

```text
[BARU, 16 Nov] Bubble assistant yang lagi STREAMING tumbuh
tinggi tiap delta — animateContentSize() bikin pertambahan
tingginya ikut dianimasikan (gak loncat kotak), konsisten
sama reveal teks di atas. Aman dipasang buat SEMUA bubble
(bukan cuma yang streaming) — bubble yang sudah selesai
ukurannya statis, jadi efeknya nol ongkos buat riwayat lama.
```

**`val shown = rememberRevealedText(msg.text, msg.status == "STREAMING")`**

```text
[BARU, 16 Nov] Lihat rememberRevealedText() di atas — animasi
reveal PURE tampilan, msg.text aslinya tidak disentuh.
```

**`if (msg.status == "STREAMING") {`**

```text
[BARU, 14-15 Nov — streaming native Diskusi] Pesan assistant
dengan status STREAMING SEKARANG sudah "ada" di msgs sejak
awal (lihat AppViewModel.sendChat), teksnya tumbuh pelan-pelan
lewat item yang SAMA (key=msg.id tidak berubah) — bukan lagi
nunggu item loading terpisah di bawah baru muncul di akhir.
Indikator kecil ini cuma penanda "masih nulis", bukan pengganti
bubble kosong seperti dulu.
```

**`if (loading && msgs.none { it.status == "STREAMING" }) {`**

```text
[UBAH, 14-15 Nov] Spinner mandiri ini SEKARANG hanya tampil di jeda SANGAT
singkat antara tap kirim dan placeholder pesan assistant (status STREAMING)
benar-benar masuk ke msgs (lihat AppViewModel.sendChat) — begitu placeholder
itu ada, indikator di DALAM bubble-nya sendiri (di atas) yang mengambil alih.
Tanpa syarat msgs.none{...} ini, dua indikator bakal tampil berbarengan
(bubble kosong + spinner mandiri) begitu placeholder muncul.
```

**`if (loading) {`**

```text
[BARU, 14-15 Nov — streaming native Diskusi] Dulu tombol ini SELALU tombol kirim
(cuma redup/nonaktif pas loading, tidak bisa dipakai apa-apa). Sekarang, pas
loading, tombol yang SAMA jadi tombol stop (vm.cancelChat()) — dikonfirmasi lewat
audit 14 Nov bahwa TIDAK ADA cara apa pun membatalkan chat yang sedang berjalan
sebelum ini (Job-nya dulu tidak pernah disimpan sama sekali).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TabFlashcard.kt

**`@Composable`**

```text
── TAB: FLASHCARD ────────────────────────────────────────
```

**`internal fun TabFlashcard(`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh (7 anggota dipakai); kini hanya 3 state dan 4 aksi flashcard.
```

**`cardsState.error?.let { err ->`**

```text
[FIX] Error pembuatan flashcard otomatis dulu tidak pernah ditampilkan (state-nya ada di
ViewModel tapi tab ini tidak membacanya). Gaya & pola sama dengan TabRingkasan.
```

**`MarkdownInlineText(if (isFlipped) card.back else card.front, color = AppText, fontWeight =`**

```text
[FIX, 12 Nov — Tahap 1 arsitektur, audit "markdown mentah kelihatan"]
front/back bisa hasil "Bantu AI" (generateFlashcards) yang bisa aja nulis
**istilah** dll — MarkdownInlineText (ui/components/MarkdownRenderer.kt)
render bold/italic/strikethrough/kode-nya, bukan tampil mentah.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TabMateri.kt

**`internal fun materialDisplayTitle(mat: Material): String {`**

```text
── TAB: MATERI ───────────────────────────────────────────
[FIX, 12 Nov — Tahap 1 arsitektur, audit "markdown mentah kelihatan"] SEBELUMNYA cuma strip
"###"/"##"/"#" di depan + "**" kalau kebetulan nutup satu baris penuh — bold di TENGAH baris,
italic, list marker ("- "), dkk tetap lolos mentah (mis. baris pertama "**Catatan** penting"
bakal nyisain "** penting" nongol di judul). Ganti ke markdownToPlainPreview() yang nutup
semua kasus itu (lihat util/MarkdownPreview.kt) — perilaku lain (ambil baris pertama non-
blank, batas 60 karakter, fallback "Tanpa judul") TETAP SAMA.
```

**`val firstLine = mat.content.lineSequence().map { markdownToPlainPreview(it) }.firstOrNull `**

```text
Baris yang pratinjaunya kosong (mis. hanya gambar atau tabel) dilewati.
```

**`private suspend fun copyImageToLocal(context: android.content.Context, uri: android.net.Ur`**

```text
Foto kamera modern gampang 4000x3000px+ (puluhan MB kalau di-decode mentah-mentah).
Sebelum ini, gambar di-copy APA ADANYA tanpa dikecilin sama sekali — resiko OutOfMemory
pas ditampilkan dan boros storage. Sekarang: turunin resolusi ke maks ~1280px sisi
terpanjang + kompres WebP, plus betulin rotasi EXIF (soalnya decode-ulang-lalu-compress
nggak otomatis bawa metadata rotasi asli, jadi kalau di-skip foto bisa keliatan miring).
```

**`@Suppress("DEPRECATION")`**

```text
[v2.2.165] WebP lebih ringkas daripada JPEG pada mutu setara. Disandi langsung dari bitmap asli (tanpa JPEG antara).
```

**`internal class MateriActions(`**

```text
[BARU, 2 Des — audit SOLID ISP batch 3] Seluruh aksi yang dibutuhkan tab Materi dari luar (enam aksi).
Dibuat dari AppViewModel di MainActivity (lewat ChapterDetailUi); tab ini tidak mengenal AppViewModel.
```

**`internal fun TabMateri(ch: Chapter, mats: List<Material>, actions: MateriActions, onOpenEd`**

```text
[UBAH, 2 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (6 anggota dipakai); kini [MateriActions].
```

**`androidx.activity.compose.BackHandler(enabled = selectionMode) {`**

```text
[BARU] Laporan William: back HP pas mode pilih (selectionMode) malah pindah ke layar
sebelumnya (keluar Bab), bukan batalin pilihan dulu — padahal tombol "Batal" di toolbar
atas udah ngelakuin itu, cuma back HP yang belum ditangani sama sekali (NavHost yang
nangkep duluan, langsung pop). BackHandler cuma aktif (`enabled`) pas selectionMode
nyala, jadi dia yang mengonsumsi back SEKALI itu; begitu selectionMode mati lagi,
`enabled = false` bikin event back jatuh tembus ke NavHost seperti biasa (nggak perlu
kode tambahan buat "kembalikan" perilaku default).
```

**`if (ocrLoading || ocrError != null) {`**

```text
Indikator loading/error OCR ini tetap ada meski card "Teks Materi" (paste-text)
udah dihapus — soalnya dipakai bareng buat impor PDF/foto lewat SpeedDialFab juga,
bukan cuma buat paste-text manual yang sekarang dihilangkan.
```

**`Text(`**

```text
[FIX, 12 Nov — audit sama kayak materialDisplayTitle() di atas]
SEBELUMNYA mat.content ditampilin mentah (cuma newline->spasi),
jadi kalau materinya mulai dengan "# Judul"/"**bold**"/list/dst,
syntax-nya nongol apa adanya di preview kartu ini.
```

**`IconButton(onClick = {`**

```text
[BARU, 27 Nov] Satu-satunya jalan menandai materi sebagai Favorit — pola sama kayak Pin di atas
(kalau ada yang belum favorit, semua jadi favorit; kalau semua sudah, semua dilepas).
```

**`class EditorUi(`**

```text
[BARU, 2 Des — audit SOLID ISP batch 3] Yang dibutuhkan layar Editor Materi dari luar: aliran target editor dan tiga aksi.
Dibuat dari AppViewModel di MainActivity; layar ini tidak mengenal AppViewModel.
```

**`@Composable`**

```text
Destinasi navigasi buat Editor Materi — dulu Dialog, sekarang layar biasa (lihat catatan
panjang di EditorController.kt (EditorTarget) soal kenapa). Baca target dari state VM yang di-set
lewat vm.openEditor(...); kalau null (kebuka lewat cara lain / state ke-reset), mundur aja.
```

**`fun NotebookEditorScreen(editor: EditorUi, onBack: () -> Unit) {`**

```text
[UBAH, 2 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (4 anggota dipakai); kini [EditorUi].
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TabMindMap.kt

**`internal class MindMapUi(`**

```text
── TAB: MIND MAP ─────────────────────────────────────────
Peta POHON BEBAS kedalaman (spek Mind Map): ketuk node → detail (path, kategori, hubungan, rincian, cross-link);
chevron di node = ciut/buka cabang; legenda kategori = filter; "Fokus" = tampilkan satu cabang saja; mode Edit =
ubah/tambah/hapus/geser node, atur kategori & urutan, dan buat cross-link. Kepadatan tinggi ditangani lewat zoom,
ciut/buka, fokus, dan filter — batas tampilan BUKAN batas struktur pengetahuan.
[BARU, 3 Des — audit SOLID ISP batch 3] Seluruh yang dibutuhkan tab Mind Map dari luar: tiga aliran state dan dua belas aksi.
Dibuat dari AppViewModel di MainActivity (lewat ChapterDetailUi); tab ini tidak mengenal AppViewModel.
```

**`internal fun TabMindMap(ch: Chapter, mindMapUi: MindMapUi) {`**

```text
[UBAH, 3 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (15 anggota dipakai); kini [MindMapUi].
```

**`val mapKey = mm?.root?.id`**

```text
State tampilan per peta: id root berubah tiap peta baru dibuat/dihapus → semuanya kembali ke awal.
```

**`OutlinedButton(`**

```text
Jalur 1: algoritma dari ringkasan (offline, tanpa AI)
```

**`OutlinedButton(`**

```text
Jalur 2: algoritma dari outline yang diketik sendiri
```

**`OutlinedButton(`**

```text
Jalur 3: AI (butuh internet)
```

**`var waitSeconds by remember { mutableStateOf(0) }`**

```text
[UBAH, 20 Des — v2.2.140] Selama AI bekerja (bisa sampai sekitar 60 dtk) keterangan di bawah tombol
berganti jadi pesan tunggu, lalu pesan "masih bekerja" setelah 20 dtk. Pola teks keterangan yang sama.
```

**`TextButton(onClick = { mindMapUi.startManual(ch); editMode = true }) {`**

```text
Jalur 4: manual sepenuhnya
```

**`Column(`**

```text
── Header toolbar ──
```

**`val trail = MindMapOps.pathTo(data.root, focusNode.id).drop(1)`**

```text
Navigasi antar-level: ketuk salah satu tingkat di jalur untuk naik ke sana; "Seluruh peta" = kembali ke root.
```

**`val topPad = with(density) { headerHeightPx.toDp() }`**

```text
── Canvas ──
```

**`if (!editMode) {`**

```text
── Kontrol bawah ──
```

**`if (selected != null) {`**

```text
── Lembar detail / edit node ──
```

**`collapsed = collapsed - parentId`**

```text
buka induknya supaya node baru langsung terlihat
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TabRingkasan.kt

**`@Composable`**

```text
── TAB: RINGKASAN ────────────────────────────────────────
```

**`internal fun TabRingkasan(`**

```text
[UBAH, 30 Nov — audit SOLID ISP] Dulu menerima AppViewModel utuh (3 anggota dipakai); kini hanya state dan dua aksinya.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TambahMateriDialog.kt

**`class TambahMateriUi(`**

```text
Aksi yang dibutuhkan dialog "Tambah Materi" di layar Ruang Kerja. Dibuat dari AppViewModel di AppNavRoutes.
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
[BARU, v2.2.149] Menambah catatan langsung dari Workspace. [UBAH, v2.2.157] Bawaannya langsung di Workspace
(penampung tersembunyi, dibuat setelah isinya benar-benar ada); Bagian bisa dipilih kalau sudah ada.
Host ini selalu ada di komposisi layar, juga saat [visible] bernilai false, supaya pemilih foto, kamera, dan PDF tetap
terdaftar untuk menerima hasil.
```

**`var pendingTarget by rememberSaveable { mutableStateOf("") }`**

```text
Bagian tujuan yang dikunci saat sumber dipilih. String kosong = langsung di Workspace.
```

**`val targetId = chapters.firstOrNull { it.id == selectedId }?.id`**

```text
null = langsung di Workspace
```

**`if (job?.isActive == true) progress = "Membaca halaman $p dari $t..."`**

```text
Pembacaan PDF bisa masih berjalan sesaat setelah dibatalkan; jangan hidupkan lagi status sibuk.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TugasRuangKerjaDialog.kt

**`class TugasRuangKerjaUi(`**

```text
Yang dibutuhkan dialog tugas di layar Ruang Kerja. Dibuat dari AppViewModel di AppNavRoutes.
```

**`@Composable`**

```text
[BARU, v2.2.149] Tugas milik satu Ruang Kerja: lihat, ketuk untuk ganti status, dan tambah lewat [AddTaskSheet] yang sama
dengan tab Jadwal (Ruang Kerja sudah terpilih). Ubah dan hapus tetap di tab Jadwal.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/WorkspaceDetailScreen.kt

**`class BabMenuActions(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3] Aksi menu kartu Bab (Duplikat, Ekspor Bab, Favorit) yang dipakai
[ChapterCardGrid] dan [ChapterRow]; keduanya tidak perlu mengenal aksi daftar Bab yang lain.
```

**`class DaftarBabUi(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3] Seluruh yang dibutuhkan layar daftar Bab dari luar: lima aliran state,
delapan aksi daftar (tambah, tambah banyak, ubah, pindah, hapus, ganti tampilan, buat dari topik, buat dari teks),
dan [menu] untuk kartu. Dibuat dari AppViewModel di MainActivity; layar ini tidak mengenal AppViewModel.
```

**`class CatatanWorkspaceUi(`**

```text
[BARU, v2.2.157] Catatan yang berada langsung di Workspace (tidak di dalam Bagian).
```

**`val openTools: (chapterId: String) -> Unit`**

```text
Membuka Ringkasan, Mind Map, Flashcard, dan Diskusi untuk catatan langsung.
```

**`fun WorkspaceDetailScreen(`**

```text
[UBAH, 3 Des — audit SOLID ISP batch 3] Dulu menerima AppViewModel utuh (16 anggota dipakai); kini [DaftarBabUi].
```

**`materi: TambahMateriUi,`**

```text
[BARU, v2.2.149] Tambah Materi dan Tugas langsung dari Ruang Kerja.
```

**`val chapters = remember(allSections) { allSections.filterNot { it.isRootNotes } }`**

```text
Penampung catatan langsung tidak tampil sebagai Bagian; isinya tampil sebagai daftar Catatan di bawah.
```

**`val toolsId = remember(roots, notes) { notes.firstOrNull()?.chapterId }`**

```text
Alat AI dibuka pada penampung yang memang berisi catatan.
```

**`var showAddMateri by rememberSaveable { mutableStateOf(false) }`**

```text
rememberSaveable: pemilih foto/PDF bisa membuat Activity dibuat ulang; dialognya harus tetap ada untuk menerima hasil.
```

**`val context = LocalContext.current`**

```text
── Scan Daftar Isi: infrastruktur OCR/PDF sama persis kayak yang dipakai TabMateri,
bedanya hasil teksnya dikirim ke daftar.generateFromText (bukan addMaterial).
```

**`Scaffold(`**

```text
FAB dipindah dari slot `floatingActionButton` bawaan Scaffold (posisi default Material3)
ke overlay manual dengan padding PERSIS sama kayak SpeedDialFab yang dipakai di halaman
Materi (bottom=20dp, end=16dp) — biar tingginya konsisten pas pindah bab↔materi.
FAB sendiri sekarang SpeedDialFab (4 opsi) bukan FAB tunggal — lihat catatan di bawah.
```

**`if (ocrLoading || chapterGenLoading || ocrError != null || chapterGenState.error != null) `**

```text
Status pembuatan bab otomatis (scan OCR / AI dari topik) — overlay ngambang di atas,
lepas dari state kosong/grid/daftar karena bisa kepicu dari kondisi mana pun.
```

**`@Composable`**

```text
── Aksi menu kartu Bab. [DIGABUNG, audit duplikasi 2 Okt] Dulu daftar aksi + fungsi ekspor bab ditulis
dua kali persis sama di ChapterCardGrid dan ChapterRow (grid vs daftar). Sekarang satu sumber. ──
```

**`CardMenuAction(if (ch.favorited) "Hapus dari Favorit" else "Tambah ke Favorit", RkrIcon.Fa`**

```text
[BARU, 27 Nov] Lihat catatan di workspaceMenuActions (WorkspaceListScreen.kt).
```

**`Column(`**

```text
Samain gaya sama kartu Ruang Kerja di Beranda: TANPA fill/background, tapi dikasih
outline 1dp tipis biar tetep ada batas antar tile bab. Angka bab TETAP tanpa kotak
latar (teks polos). Ukuran font disamain persis sama ChapterRow (list) di bawah
biar "ukurannya konsisten" walau tampilannya grid vs list.
```

**`Column(Modifier.fillMaxWidth()) {`**

```text
TANPA AppCard & TANPA kotak latar di angka, tapi dikasih garis pembatas tipis di
bawah tiap baris (sama kayak ChapterRow-nya Ruang Kerja) — polos total ternyata bikin
batas antar bab nggak kerasa, apalagi di mode terang. Panah ">" di ujung kanan DIHAPUS
— titik tiga (CardOverflowMenu) udah cukup jadi satu-satunya affordance.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/WorkspaceListParts.kt

**`// ── Menu FAB Beranda — ModalBottomSheet "Mulai sesuatu" niru gambar referensi William`**

```text
[PECAH, 5 Des — audit SOLID SRP] Dipindah apa adanya dari WorkspaceListScreen.kt (isi dan komentar tidak diubah; modifier
`private` pada deklarasi tingkat atas menjadi `internal` karena kini beda berkas).
```

**`@OptIn(ExperimentalMaterial3Api::class)`**

```text
── Menu FAB Beranda — ModalBottomSheet "Mulai sesuatu" niru gambar referensi William
(pola ala Drive: judul+subjudul di atas, opsi dikelompokkan dalam satu kartu dengan
ikon+judul+deskripsi+chevron per baris, Batal berdiri sendiri di bawah kartu). Pola
hide()-dulu-baru-dismiss sama persis kayak CardOverflowMenu di CommonComponents.kt —
biar animasi nutupnya mulus, bukan ujug-ujug ilang. ──
```

**`@Composable`**

```text
── Aksi menu kartu Ruang Kerja. [DIGABUNG, audit duplikasi 2 Okt] Dulu daftar aksi (Ubah nama, Duplikat,
Ekspor, Laporan PDF, Pin, Hapus) PLUS fungsi ekspornya ditulis dua kali persis sama di WorkspaceCardGrid
dan WorkspaceCard (tampilan grid vs daftar) — menambah satu menu di salah satunya membuat dua tampilan
itu beda diam-diam. Sekarang satu sumber; kedua tampilan cuma beda tata letak. ──
```

**`CardMenuAction(if (ws.favorited) "Hapus dari Favorit" else "Tambah ke Favorit", RkrIcon.Fa`**

```text
[BARU, 27 Nov — Favorit gak bisa di-set dari mana pun, layar Favorit selalu kosong]
```

**`Column(`**

```text
TANPA fill/background (bukan AppCard), tapi dikasih outline 1dp tipis biar tetep
ada batas antar tile — kalau polos tanpa apa-apa, di grid malah lebih parah nggak
kelihatan batasnya dibanding mode list (nggak ada garis pemisah natural kayak divider).
[UBAH, 23 Nov — laporan William: kartu Ruang Kerja mode Grid kegedean] Padding/ikon/teks
dikecilin proporsional. [CATATAN JUJUR] tebakan terbaik, belum diukur di device beneran.
```

**`Column(Modifier.fillMaxWidth()) {`**

```text
TANPA AppCard, tapi dikasih garis pembatas tipis di bawah tiap baris — pas dicoba
ternyata tanpa itu beneran nggak kerasa ada batas antar item (apalagi di mode terang,
AppBgCard cuma beda dikit banget dari AppBg).
[UBAH, 23 Nov — laporan William: baris Ruang Kerja mode List kegedean] Padding/ikon/teks
dikecilin proporsional. [CATATAN JUJUR] tebakan terbaik, belum diukur di device beneran.
```

**`/** Label section "Workspace Kamu" (BARU, 18-19 Nov) — satu-satunya pengganti akses tab/ka`**

```text
[PECAH, 21 Nov — Kelompok A audit SOLID] Composable dasbor Beranda (BerandaDashboard,
GreetingHeader, TodoHariIniSection/Row, ProgresRingRow, AksesCepatRow/Item, LanjutkanCard,
MateriTerbaruSection/RowItem, JadwalHariIniSection/TimelineRow, data class MateriTerbaruRow)
SUDAH PINDAH ke file baru BerandaDashboard.kt (package yang sama, ui.screens) — murni biar
file ini nggak sebesar sebelumnya (dulu 1086 baris), ISI/LOGIC-nya DISALIN APA ADANYA, nol
ubahan perilaku. JadwalEntryRow, scheduleEntryMinutes, dan ScheduleEntryDialog (dulu di bawah
file ini, dipakai bareng JadwalScreen.kt) SUDAH PINDAH juga ke ui/components/CommonComponents.kt
— lebih pas di situ karena genuinely dipakai BERSAMA oleh WorkspaceListScreen.kt (lewat
BerandaDashboard.kt) dan JadwalScreen.kt, bukan cuma "numpang" di salah satu layar pemanggilnya.
WorkspaceKamuHeader di bawah ini TETAP TINGGAL di sini (BUKAN ikut pindah ke BerandaDashboard.kt)
karena dia dipanggil LANGSUNG dari badan WorkspaceListScreen (bukan dari dalam BerandaDashboard)
dan lebih berkaitan erat sama daftar Ruang Kerja (toggle Grid/List yang dia tampilkan ada tepat
di atas WorkspaceCardGrid/WorkspaceCard). [TIDAK DIUJI DI COMPILER] sama kayak seluruh ronde
Kelompok A — lihat CHANGELOG.
```

**`@Composable`**

```text
Label section "Workspace Kamu" (BARU, 18-19 Nov) — satu-satunya pengganti akses tab/kartu
Workspace lama. Toggle Grid/List PINDAH ke sini (dulu di header paling atas) — fiturnya TETAP
ADA, nol ubahan logic (masih vm.toggleLayoutGrid() yang sama), cuma lebih dekat ke daftar
Ruang Kerja yang dia pengaruhi.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/screens/WorkspaceListScreen.kt

**`@Composable`**

```text
Tombol ikon header — POLOS (cuma ikon, tanpa kotak/border), biar Beranda gak numpuk
"kotak" di mana-mana. [UBAH, 18-19 Nov] Dulu dipanggil 4x (Menu/Cari/Grid/Pengaturan) di
header lama, SEKARANG cuma 3x (Cari/Notifikasi/Profil) — Menu & Grid pindah tempat, lihat
catatan panjang di topBar WorkspaceListScreen soal ke mana perginya. Composable ini sendiri
nol ubahan isi.
```

**`@Composable`**

```text
[BARU, 6 Des — v2.2.111] Tombol profil di header: foto akun bulat (huruf nama bila foto belum ada, ikon akun bila belum masuk).
```

**`class WorkspaceMenuActions(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3, langkah 6a] Aksi menu kartu Ruang Kerja (Duplikat, Ekspor, Laporan PDF, Pin,
Favorit) yang dipakai [workspaceMenuActions], [WorkspaceCardGrid], dan [WorkspaceCard]; ketiganya tidak perlu
mengenal AppViewModel maupun aksi daftar yang lain.
```

**`class DaftarRuangKerjaUi(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3, langkah 6a] Bagian "daftar Ruang Kerja" yang dibutuhkan Beranda dari luar:
empat aliran state (daftar, kesiapan data, tampilan grid, Draft yang sedang dipindahkan manual), tujuh aksi
(ganti tampilan, tambah, ubah, hapus, cari, batal dan pilih pada pemindahan manual), dan [menu] untuk kartu.
Bagian dasbor/Jadwal dan Draft ada di [BerandaDashboardUi] dan [BerandaDraftUi] (langkah 6b).
```

**`class BerandaDashboardUi(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3, langkah 6b] Bagian dasbor Beranda (Progres, Jadwal Hari Ini, Lanjutkan, Materi
Terbaru) yang dibutuhkan dari luar: lima aliran state dan empat aksi (centang Tugas, tambah, ubah, dan hapus Jadwal).
```

**`class BerandaDraftUi(`**

```text
[BARU, 3 Des — audit SOLID ISP batch 3, langkah 6b] Bagian pembuatan Draft dari Beranda: pemicu overlay editor
(`showCreate`, dibagi dengan menu samping lewat ViewModel) dan tiga aksi simpan untuk [DraftEditorOverlay].
```

**`fun WorkspaceListScreen(`**

```text
[UBAH, 3 Des — audit SOLID ISP batch 3, langkah 6a dan 6b] Dulu menerima AppViewModel utuh (30 anggota dipakai); kini
[ruangKerja] (daftar Ruang Kerja), [dasbor] (dasbor dan Jadwal), dan [draftUi] (Draft).
```

**`profil: ProfilRingkas, onProfile: () -> Unit, onNotifications: () -> Unit, onOpenDrawer: (`**

```text
[UBAH, 6 Des — v2.2.111, halaman Akun] `onSettings` diganti `profil` + `onProfile`: ikon profil di header kini foto
akun dan membuka halaman Akun (bukan Pengaturan; Pengaturan tetap lewat drawer). `profil` juga memberi nama sapaan.
```

**`onOpenTasks: () -> Unit, onOpenSchedule: () -> Unit, onOpenFavorit: () -> Unit`**

```text
[BARU, 18-19 Nov — redesain Beranda tahap 2, Akses Cepat baru Draft/Favorit/Kalender/Todo
List] 3 callback navigasi baru buat Akses Cepat yang BARU (lihat AksesCepatRow di bawah).
"Draft" Akses Cepat SENGAJA TIDAK dapet callback baru — reuse onOpenDrawer yang SUDAH ADA
(drawer isinya daftar draft, sama kayak tombol Menu header versi lama).
```

**`val scheduleEntries by dasbor.scheduleEntries.collectAsStateWithLifecycle()`**

```text
[BARU, 16 Nov — redesain Beranda: Progres ring, Akses Cepat, "Lanjutkan", Jadwal Hari Ini]
Lihat AppViewModel.kt buat sumber scheduleEntries/lastChapterCard. Dasbor ini SENGAJA
nambah balik elemen "berkotak" yang SEBELUMNYA sengaja dihapus dari Beranda (lihat catatan
"[DIHAPUS] 3 pil..." di bawah) — keputusan EKSPLISIT William (desain referensi + minta
fitur Todo/Jadwal beneran dibikin, bukan cuma kosmetik), BUKAN kelupaan soal keputusan lama.
```

**`val allChapters by dasbor.allChapters.collectAsStateWithLifecycle()`**

```text
[BARU, 18-19 Nov — redesain Beranda tahap 2, Gambar 2: section "Materi Terbaru"] allChapters/
allMaterials BARU di AppViewModel (lintas-workspace, beda dari vm.chapters/vm.materials yang
ke-scope ke Bab/Ruang-Kerja yang lagi dibuka — lihat catatan di AppViewModel.kt). Dipakai
JUGA buat resolve nama Bab/Ruang-Kerja induk tiap Materi Terbaru (materiTerbaru di bawah).
```

**`var materiTerbaru by remember { mutableStateOf<List<MateriTerbaruRow>>(emptyList()) }`**

```text
[FIX, 20 Nov — laporan William: app nggak bisa dibuka dari icon (nyangkut lama di splash
lalu force-close TANPA pesan error, tapi sukses kalau dibuka lewat tombol Run AndroidIDE)
SETELAH pasang v2.2.44/45] BELUM ROOT-CAUSE-CONFIRMED — belum ada stack trace logcat asli
(log yang dikirim 19 Nov cuma tab "Log IDE", isinya operasional Gradle/editor doang, bukan
output app-nya sendiri). Ini mitigasi DEFENSIF berdasarkan dugaan masuk akal, pola sama
kayak hotfix v2.2.43 (defensif dulu, root-cause nunggu bukti): `materiTerbaru` di bawah ini
dulu dihitung LANGSUNG di body @Composable lewat remember{} — jalan di MAIN THREAD, nyortir
SEMUA `allMaterials` LINTAS-WORKSPACE (data baru v2.2.44, beda dari `materials` biasa yang
ke-scope 1 workspace) tiap kali Beranda pertama kali dirender. Kalau data materi William
sudah banyak menumpuk (sudah dipakai berbulan-bulan), ini kerjaan yang lumayan — cocok sama
gejala "kayak ngumpulin data besar sekaligus" yang dia laporkan, DAN cocok sama kenapa lewat
Run AndroidIDE (device lebih longgar resource-nya saat itu) bisa lolos sedangkan lewat icon
(start dingin biasa, RAM/CPU lebih berebut sama app lain) nggak. Dipindah ke LaunchedEffect
+ Dispatchers.Default (coroutine background, BUKAN main thread) di bawah — kalaupun ini
BUKAN akar masalah sebenarnya, perubahan ini aman (hasil akhirnya identik, cuma telat
sepersekian detik) dan tetap pantas dilakukan buat jaga-jaga ke depan.
```

**`val ch = chById[m.chapterId] ?: return@mapNotNull null`**

```text
mapNotNull — materi yang Bab/Ruang-Kerja induknya gak ketemu (data gak konsisten,
harusnya gak mungkin tapi gagal AMAN kalau terjadi) DILEWATI, bukan nge-crash.
```

**`val todayDow = remember { try { DateUtils.currentZoned().dayOfWeek.value } catch (e: Excep`**

```text
DateUtils.currentZoned()/.todayDateString() — pola & sumber jam SAMA PERSIS kayak `hour`
di bawah (userZoneId terpusat), BUKAN Calendar.getInstance()/java.util.Date langsung.
[HOTFIX, 17 Nov — William lapor force close setelah v2.2.42] Dibungkus try/catch — baris
`.dayOfWeek.value` ini jalan TANPA SYARAT tiap Beranda dirender (Beranda = layar pembuka
app), jadi kalau ini yang nge-throw di device William (compile sukses TIDAK berarti aman
di runtime — saya gak punya salinan DateUtils.kt buat mastiin), efeknya PERSIS app force
close tiap dibuka tanpa pesan error apa pun, karena exception di tengah composition Compose
nutup activity-nya langsung. Kalau gagal, todayDow jatuh ke 0 (gak pernah cocok 1-7),
"Jadwal Hari Ini" cuma gak nampilin ScheduleEntry — gagal AMAN, bukan ngehang seluruh app.
```

**`val tasksToday = remember(tasks, todayStr) { tasks.filter { it.deadline == todayStr }.sort`**

```text
[CATATAN JUJUR, lihat CHANGELOG] "Tugas hari ini" di sini dicocokkan ke
DateUtils.todayDateString() APA ADANYA (string sama persis), BUKAN parsing tanggal manual —
kalau format Task.deadline ternyata beda dari todayDateString(), daftar ini akan tampil
kosong (gagal AMAN, bukan nampilin data salah/crash), bukan ketebak-tebak formatnya di sini.
```

**`val showCreateDraft by draftUi.showCreate.collectAsStateWithLifecycle()`**

```text
[FIX, 22 Sep] showCreateDraft dipindah ke AppViewModel — dipicu dari 2 tempat beda file:
FAB di sini, DAN side drawer yang udah pindah ke RuangKerjaApp/MainActivity.kt (lihat
komentar di sana buat alasan drawer-nya pindah). State-nya harus dibagi lewat ViewModel,
gak bisa lagi local `remember` punya layar ini.
[DIPINDAH, 19 Okt] draftEditTarget (overlay-nya) udah pindah RENDER-nya ke
RuangKerjaApp/MainActivity.kt — lihat catatan relokasi di bawah, dekat bekas lokasinya.
```

**`val hour = remember { DateUtils.currentZoned().hour }`**

```text
[FIX, 11 Okt — audit] Calendar.getInstance() (ikut timezone DEVICE) diganti
DateUtils.currentZoned() (userZoneId terpusat, lihat util/DateUtils.kt) — pelanggaran
prinsip Date & Time Standardization yang kelewat pas migrasi 9 file 26-27 Sep (baris ini
baru ada di file ini belakangan, abis split WorkspaceListScreen 28 Sep). import java.util.*
yang jadi nggak kepake sama sekali di file ini ikut dibuang. Perilaku berubah dikit DENGAN
SENGAJA: salam sekarang tetap ngikutin WIB walau timezone device beda, sesuai keputusan
"zona waktu aplikasi" di dokumen audit 11 Okt — remember{} tetap sekali-hitung per
komposisi, TIDAK ditambah mekanisme refresh baru (scope perbaikan ini cuma ganti sumber jam).
```

**`val greetingName by profil.greetingName.collectAsStateWithLifecycle()`**

```text
[BARU, 6 Des — v2.2.111] Nama depan hanya ada bila sudah masuk ("Selamat pagi, William"); tanpa login tetap "Selamat pagi".
```

**`Scaffold(`**

```text
[FIX, 22 Sep] Side drawer Beranda ("ala chat AI") DIPINDAH ke RuangKerjaApp
(MainActivity.kt), ngebungkus Scaffold PALING LUAR di sana (termasuk bottom nav bar-nya)
— bukan di sini lagi. Alasannya: dibungkus di LAYAR INI doang bikin drawer cuma nutupin
konten NavHost, sedangkan bottom nav bar (slot Scaffold luar yang terpisah) gak ikut
ketutup — dulu ditambal dengan nyembunyiin bottom bar manual pas drawer kebuka, tapi itu
JUSTRU bikin Scaffold luar resize mendadak (isi kelihatan "digeser ke bawah", animasinya
nabrak). Trigger-nya (ikon Menu di header bawah) tetap di sini — cuma buka drawer-nya
sekarang lewat callback onOpenDrawer dari RuangKerjaApp, bukan drawerState lokal lagi.
FAB Beranda dibikin lebih kecil (SmallFloatingActionButton) & lebih rendah (bottom=16dp,
sedikit di bawah punya bab/materi yang 20dp) — dipindah dari slot Scaffold ke overlay
manual biar ukurannya nggak dipaksa jadi ukuran FAB standar 56dp.
[UBAH, 18-19 Nov — redesain Beranda tahap 2, Gambar 2: header baru ikon buku+"RKR"/cari/
lonceng notifikasi/profil] Header LAMA (Menu/salam+"Ruang Kerja"/Cari/Grid-List/Pengaturan)
diganti total. 2 hal yang HILANG dari header TIDAK dihapus dari app, cuma PINDAH tempat:
- Menu (buka drawer berisi daftar Draft) → sekarang lewat item "Draft" di Akses Cepat
(lihat AksesCepatRow baru di bawah) — onOpenDrawer TETAP dipanggil persis sama.
- Toggle Grid/List → pindah jadi tombol kecil di sebelah label "Workspace Kamu" (lihat
WorkspaceKamuHeader di bawah), bukan dihapus — fiturnya tetap ada, cuma lebih dekat ke
konten yang dia pengaruhi (daftar Ruang Kerja), bukan nempel di header paling atas.
[UBAH, 6 Des — v2.2.111] Ikon profil dulu hanya pengganti visual yang membuka Pengaturan (app belum punya layar
Profil). Sekarang halaman Akun ada: ikon ini menampilkan foto akun (atau ikon akun bila belum masuk) dan membuka
halaman Akun lewat `onProfile`.
```

**`HeaderIconBtn(RkrIcon.Bell.vector(), "Notifikasi", onNotifications)`**

```text
onNotifications SUDAH dipasang dari MainActivity.kt sejak lama (lihat
composable("home")), tapi SEBELUM ini belum pernah benar-benar dipanggil
di dalam badan WorkspaceListScreen — sekarang baru dipakai di sini.
```

**`if (isReady && workspaces.isNotEmpty()) {`**

```text
── Kartu ringkasan (Ruang Kerja/Aktif/Selesai) dipindah KELUAR dari
LazyColumn/LazyVerticalGrid — sebelumnya jadi baris pertama LazyColumn doang,
jadi ikut ke-scroll ilang DAN gak pernah muncul di mode grid sama sekali.
Sekarang statis di atas, dipakai bareng dua mode. ──
```

**`val overdueTasks = tasks.count { it.status != 2 && DateUtils.isDeadlineOverdue(it.deadline`**

```text
[DIHAPUS] 3 pil "Ruang Kerja/Aktif/Selesai" — dobel sama tab Progres (yang
malah lebih detail) dan gak actionable buat layar pilih-Ruang-Kerja ini,
plus jadi elemen paling "berkotak" yang tersisa padahal arah Beranda udah
dikurangin kotaknya dari beberapa ronde sebelumnya. Banner overdue TETAP
ada karena itu genuinely actionable, beda kelas sama statistik vanity.
```

**`LazyColumn(`**

```text
[UBAH, 16 Nov] Dulu Box statis isinya EmptyView doang. Sekarang
LazyColumn — dasbor (Progres/Akses Cepat/Lanjutkan/Jadwal) HARUS tetap
kelihatan walau belum ada Ruang Kerja sama sekali (Jadwal/Progres independen
dari Ruang Kerja), EmptyView jadi item PALING BAWAH, bukan satu-satunya isi.
```

**`contentPadding = PaddingValues(Spacing.lg, Spacing.sm, Spacing.lg, 96.dp),`**

```text
[DIKEMBALIKAN, 26 Nov] 96dp = jarak aman biar baris/kartu TERAKHIR gak
ketutup tombol "+" ngambang (FAB 56dp + jarak bawah 20dp = 76dp area
FAB, +20dp buffer). Sempat dikecilin ke 76dp (v2.2.56) buat ngejar
"ruang hitam" di bawah Beranda — ternyata NOL efek, karena ruang itu
BUKAN dari angka ini; sumber aslinya inset bar-sistem yang kehitung
dobel (lihat catatan FIX 26 Nov di MainActivity.kt, NavHost). Makanya
dikembalikan ke nilai semula, sama persis dengan 5 layar lain ber-FAB.
```

**`item { EyebrowLabel("Workspace Kamu") }`**

```text
[BARU, 18-19 Nov] Label "Workspace Kamu" — SENGAJA tanpa toggle
Grid/List di cabang kosong ini (nggak ada apa-apa buat di-toggle).
```

**`items(workspaces, key = { it.id }) { ws ->`**

```text
[FIX, 23 Nov — laporan William: scroll daftar Ruang Kerja (mode List)
"berhenti-berhenti"/nggak smooth] Dulu tiap item dibungkus
EntranceItem(idx) (fade+slide-in, delay sampai 192ms+animasi 240ms —
lihat CommonComponents.kt). EntranceItem pakai `remember` LOKAL ke
composable itemnya sendiri — begitu item ke-scroll KELUAR layar lalu
balik lagi ke dalam viewport (lazy list membuang & membuat ulang
composable di luar jendela tampilnya), animasinya PUTAR ULANG dari
awal. Jadi makin banyak/makin sering di-scroll, makin sering tiap
item "nongol belakangan" alih-alih langsung kelihatan — itu yang
kerasa sebagai "berhenti terus, nggak smooth". Mode Grid (lihat
WorkspaceCardGrid di atas) TIDAK PERNAH pakai EntranceItem sama
sekali — nggak ada laporan serupa dari mode itu — jadi mode List di
sini SEKARANG DISAMAKAN: EntranceItem dihapus, kartu langsung tampil
tanpa delay/animasi, sama seperti mode Grid. EntranceItem sendiri
TIDAK dihapus dari CommonComponents.kt (masih dipakai TaskScreen.kt
& WorkspaceDetailScreen.kt — SENGAJA tidak disentuh, bukan bagian
dari laporan ini).
```

**`Box(Modifier.align(Alignment.BottomEnd).padding(bottom = 20.dp, end = 16.dp)) {`**

```text
FAB dibikin IDENTIK persis sama semua layar (Beranda/bab/materi) — komponen sama
(FloatingActionButton standar 56dp), shape sama, ukuran ikon sama, padding sama
persis (bottom=20dp, end=16dp). Kalau beda-beda dikit aja, pas transisi geser
antar halaman FAB-nya kelihatan "loncat" karena dia ikut kebawa animasi slide
layar — bukan animasi khusus yang dipasang ke FAB itu sendiri. Sekarang buka
menu 2 pilihan (Draft/Ruang Kerja) dulu — tampilan FAB-nya sendiri TETAP sama.
[DIKEMBALIKAN, 26 Nov] Sempat dibungkus `if (!fabFitsInline)` (v2.2.58, FAB inline di
bawah daftar kalau konten pendek) — dibuang lagi: dibangun di atas diagnosis "ruang
hitam = konten pendek" yang SALAH. Sumber aslinya inset bar-sistem dobel (lihat
MainActivity.kt, NavHost). FAB balik ke perilaku asli: selalu ngambang di pojok.
```

**`if (fabMenuOpen) {`**

```text
[FIX, 22 Sep — masukan William] Menu 2-pilihan (Draft/Ruang Kerja) tadinya
DropdownMenu polos (bubble kecil nempel FAB) — sekarang ModalBottomSheet dengan
judul+deskripsi per opsi, niru gambar referensi yang dikasih William ("Mulai
sesuatu" ala Drive). Ditaruh sebagai overlay TERPISAH dari Box FAB di atas (bukan
anchored kayak DropdownMenu), soalnya ModalBottomSheet emang bukan dropdown — dia
nempatin dirinya sendiri relatif ke layar, bukan ke composable pemicunya.
```

**`if (showScheduleDialog) {`**

```text
[BARU, 16 Nov] Dialog tambah/ubah ScheduleEntry — dipicu dari tombol "+" ATAU tap salah
satu baris jadwal di section "Jadwal Hari Ini" (lihat BerandaDashboard/JadwalHariIniSection
di bawah file ini).
```

**`if (showCreateDraft) {`**

```text
── Draft — dulu dialog kecil (AppInput berkotak, minLines=5, tombol Simpan manual).
Sekarang overlay LAYAR PENUH tanpa kotak/border (mirip rasa nulis di notebook beneran),
autosave berjalan sendiri (gak perlu tombol Simpan) — lihat DraftEditorOverlay di bawah.
showCreateDraft sebagai TRIGGER tetap sama persis kayak sebelumnya, cuma yang
di-render pas aktif yang berubah.
```

**`val manualMoveDraft by ruangKerja.manualMoveDraft.collectAsStateWithLifecycle()`**

```text
[DIPINDAH, 19 Okt — masukan William: "untuk munculin pop up nya nggak usah di tutup
halaman notifikasi biar aja tetep di dalam sana, ribet kalau harus buka tutup lagi"]
draftEditTarget (overlay "Lihat"), draftMatch (popup saran — dulu di sini, dengan
Ingatkan-nanti/Lihat/Pindahkan/Batal), DAN chapterPicker (lanjutan draftMatch, muncul
kalau tombol "Pindahkan" ditekan & workspace tujuan punya >1 bab) semuanya dipindah ke
RuangKerjaApp (MainActivity.kt) — dirender DI ATAS NavHost di sana sekarang, bukan di
sini lagi. Alasannya: trigger-nya (SuggestionRow di NotificationCenterScreen) ada di
LAYAR LAIN (bukan Beranda), jadi kalau popup-nya masih dirender di sini, dia gak akan
pernah kebaca sama sekali selama user masih di halaman Notifikasi — NavHost cuma
nge-compose SATU rute aktif pada satu waktu. State & isi dialognya tetap sama persis di
AppViewModel, cuma lokasi RENDER-nya yang pindah. newChapterPrompt (lanjutan chapterPicker,
kalau user pilih "+ Buat Bab Baru") ikut pindah juga — lihat catatan di bekas lokasinya,
tepat di bawah manualMoveDraft ini.
[BARU, 18 Okt — masukan William: "siapkan juga pemindahan custom jadi user bisa pindahin
itu sesuka hati"] Beda dari draftMatch (itu OTOMATIS dari kecocokan kata kunci, sekarang
dirender di MainActivity.kt — lihat catatan relokasi di atas) — ini user MANUAL milih
Ruang Kerja tujuan sendiri, dari mana aja (lihat vm.startManualMove, dipicu dari menu
titik tiga draft di drawer). Abis pilih Ruang Kerja, nyambung ke chapterPicker yang SAMA
persis (ikut dirender di MainActivity.kt juga sekarang) — gak bikin alur/dialog Bab
terpisah.
```

**`renameTarget?.let { ws ->`**

```text
[DIPINDAH, 19 Okt] newChapterPrompt ("Muncul abis user mutusin draft perlu Bab BARU, baik
dari alur otomatis draftMatch maupun pemindahan manual di atas — field nama udah keisi
SARAN dari generateChapterName(), util/DraftNaming.kt") ikut pindah ke MainActivity.kt
bareng draftMatch/chapterPicker — alasan sama persis: dia lanjutan chapterPicker ("+ Buat
Bab Baru"), jadi harus kebaca juga walau trigger-nya dari luar Beranda.
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/theme/Color.kt

**`enum class AccentChoice(val label: String, val dark: Color, val light: Color) {`**

```text
── Accent options — 5 pilihan sesuai referensi, + Terracotta (diadaptasi dari foto referensi
warna yang dikasih user: merah bata gelap → krem, tapi dicerahin/redupin dikit di sini biar
tetep kebaca sebagai aksen di layar gelap tanpa jadi seneon 5 pilihan lain) ──────────
[UBAH, 17 Des — audit UI U-2, disetujui William] Shade aksen yang gagal kontras WCAG AA (4,5:1)
digeser, hue tetap: terang Indigo 6366F1->4F46E5, Teal 0D9488->0F766E, Emerald 059669->047857
(putih di atasnya dulu 4,47 / 3,74 / 3,77, sekarang 6,29 / 5,47 / 5,48); gelap Terracotta
C2552D->DE7550 (teks gelap di atasnya dulu 3,88, sekarang 5,66). Blue dan Violet sudah lolos.
Dikunci tes ThemeContrastTest.
```

**`val DarkBg        = Color(0xFF121212)  // dulu 0xFF141210 (warm) — netral, kepekatan sama `**

```text
── DARK — Netral (bukan Stone/warm lagi) ──────────────────
Dulu palet "Stone" (abu-abu condong hangat) dipakai di sini — stone-950 murni (0C0A09)
awalnya kerasa "hampir hitam pekat"/gak nyaman di mata lama-lama (apalagi di AMOLED),
makanya digeser ke titik tengah stone-950/stone-900 (0xFF141210, deket baseline dark
theme Material 121212) biar masih gelap & fokus tapi gak lagi berasa pure black.
[UBAH, 21 Okt — masukan William: "aksen background nya kenapa kayak agak warm ya?
Kenapa nggak hitam biasa aja"] Rona hangat/stone-nya dihilangin SEKARANG — tiap warna
di bawah diganti ke abu-abu murni (R=G=B, dihitung dari rata-rata R/G/B versi warm-nya)
PERSIS DI TINGKAT KETERANGAN YANG SAMA, jadi kepekatan & kontras TIDAK berubah (gak
balik ke masalah stone-950 yang bikin diganti di awal) — cuma rona hangatnya yang
hilang. DarkBg hasilnya pas ketemu 121212, baseline dark theme Material beneran.
DarkText/DarkTextMuted SENGAJA tetap apa adanya — itu warna TEKS, bukan "aksen
background" yang ditanya, dan warnanya udah nyaris netral dari awal.
```

**`val DarkBg        = Color(0xFF121212)`**

```text
dulu 0xFF141210 (warm) — netral, kepekatan sama persis
```

**`val DarkBgCard    = Color(0xFF191919)`**

```text
dulu 0xFF1C1917 (warm) — netral, kepekatan sama persis
```

**`val DarkBgAccent  = Color(0xFF262626)`**

```text
dulu 0xFF292524 (warm) — netral, kepekatan sama persis
```

**`val DarkText      = Color(0xFFFAFAF9)`**

```text
stone-50 — TETAP, lihat catatan di atas
```

**`val DarkTextMuted = Color(0xFFA8A29E)`**

```text
stone-400 — TETAP, lihat catatan di atas
```

**`val DarkBorder    = Color(0xFF404040)`**

```text
dulu 0xFF44403C (warm) — netral, tetap jelas kelihatan
```

**`val LightBg        = Color(0xFFFAFAF9)  // stone-50`**

```text
── LIGHT — Stone/Warm ────────────────────────────────────
```

**`val LightBg        = Color(0xFFFAFAF9)`**

```text
stone-50
```

**`val LightBgCard    = Color(0xFFFFFFFF)`**

```text
white
```

**`val LightBgMuted   = Color(0xFFF5F5F4)`**

```text
stone-100
```

**`val LightText      = Color(0xFF1C1917)`**

```text
stone-900
```

**`val LightTextMuted = Color(0xFF57534E)`**

```text
stone-600
```

**`val LightBorder    = Color(0xFFE7E5E4)`**

```text
stone-200
```

**`val Danger       = Color(0xFFF43F5E)`**

```text
── Semantic — sama di semua tema ─────────────────────────
Danger/Success/Warn = warna ISIAN (ikon, titik, garis, latar tint): cukup 3:1. JANGAN dipakai
sebagai warna TEKS — di mode terang kontrasnya 3,5 / 2,4 / 2,1:1. Untuk teks pakai AppDanger /
AppSuccess / AppWarn (Theme.kt), yang memilih varian terbaca per tema.
```

**`val DangerLight       = Color(0xFFE11D48)`**

```text
[BARU, 17 Des — audit UI U-2] Varian TEKS mode terang (>= 4,5:1 di latar, kartu, dan BgMuted).
Mode gelap memakai DangerDark / Success / Warn apa adanya (sudah >= 5,6:1).
DangerLight = warna `error` skema terang (putih di atasnya 4,70:1; dulu F43F5E 3,67:1).
```

**`val DangerTextLight   = Color(0xFFBE123C)`**

```text
rose-700: 5,76 sampai 6,29:1
```

**`val SuccessTextLight  = Color(0xFF047857)`**

```text
emerald-700: 5,03 sampai 5,48:1
```

**`val WarnTextLight     = Color(0xFFB45309)`**

```text
amber-700: 4,60 sampai 5,02:1
```

**`val IdentitySpectrum = listOf(`**

```text
Identity colors untuk workspace/chapter — 6 pilihan calm
```

**`Color(0xFF6366F1),`**

```text
indigo
```

**`Color(0xFF0D9488),`**

```text
teal
```

**`Color(0xFF2563EB),`**

```text
blue
```

**`Color(0xFF7C3AED),`**

```text
violet
```

**`Color(0xFF059669),`**

```text
emerald
```

**`Color(0xFFF59E0B)`**

```text
amber
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/theme/DesignTokens.kt

**`object Radius {`**

```text
── Radius — mengikuti gaya halaman masuk/Akun: sudut lembut. Tombol utama berbentuk pil (lihat PrimaryBtn/GhostBtn).
```

**`val control = 12.dp`**

```text
input teks, menu kecil
```

**`val card    = 16.dp`**

```text
kartu konten
```

**`val dialog  = 24.dp`**

```text
AppDialog & AlertDialog
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/theme/Strings.kt

**`enum class AppLanguage(val label: String) {`**

```text
── Bahasa aplikasi — FONDASI multi-bahasa, bukan migrasi penuh. Ratusan string tersebar di
~20 file layar (Task, Progress, Workspace, Flashcard, dst) — migrasi semuanya sekaligus
terlalu besar & berisiko buat satu sesi. Yang dicakup di sini: judul halaman + judul/subjudul
5 grup di Pengaturan, teks fitur Impor/Ekspor Data, dan label 3 tab navigasi bawah (Beranda/
Tugas/Progres) — dipilih karena paling sering kelihatan (nav bar tampil di semua layar utama).
Layar lain nyusul bertahap, satu layar per sesi.
CATATAN SOAL ARAB (RTL): teks Arab-nya bakal kebaca benar (Compose Text render skrip Arab
secara native), TAPI arah LAYOUT (posisi ikon, alignment kiri/kanan) belum ikut ke-mirror
otomatis ke kanan-ke-kiri cuma dari ganti teks doang — itu kerjaan terpisah (perlu atur
LayoutDirection), belum masuk sesi ini.
```

**`val navActivity: String, val navSchedule: String`**

```text
[BARU, 18 Nov — restrukturisasi nav bawah jadi 3 tab: Beranda/Aktivitas/Jadwal]
navTasks/navProgress di atas SENGAJA TETAP ADA (tidak dihapus) — rute "tasks"/"progress"
masih hidup di NavHost (lihat MainActivity.kt), cuma lepas dari TABS/bottom-nav.
```

**`val Str: L10n @Composable get() = when (LocalAppLanguage.current) {`**

```text
Akses cepat ke bundel string sesuai bahasa aktif — pola sama kayak AppBg/AppText dkk di
Theme.kt (auto switch, tanpa perlu passing parameter manual di tiap Composable).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/theme/Theme.kt

**`onPrimary          = Color(0xFF191919),`**

```text
[UBAH, 21 Okt] Dulu 0xFF1C1917 (stone-900, warm) — disamain ke neutralisasi
DarkBgCard di Color.kt (lihat catatan di sana), dipakai di sini juga biar teks/ikon
di atas tombol primary & state error gak ninggalin rona hangat sendirian.
```

**`surfaceContainerLowest  = DarkBg,`**

```text
[BARU, 17 Des — audit UI U-5] Peran wadah Material yang dulu tidak diisi (bawaan
Material 3 bernuansa ungu-kebiruan) dipetakan ke palet netral: DropdownMenu memakai
surfaceContainer, Switch (trek mati) memakai surfaceContainerHighest.
```

**`error              = DangerLight,`**

```text
[UBAH, 17 Des — U-2] Danger (F43F5E) -> DangerLight (E11D48): putih di atas `error`
dulu 3,67:1, sekarang 4,70:1.
```

**`val AppShapes = Shapes(`**

```text
[BARU, 17 Des — audit UI U-3] Bentuk komponen Material (menu, snackbar, chip, pemilih tanggal)
dulu memakai bawaan Material 3 (4 sampai 28dp) dan tidak mengikuti token Radius. Sekarang satu
skala: kontrol/kartu 8dp, lapisan modal 16dp. Dialog dan lembar bawah sudah memberi `shape`
sendiri (Radius.dialog), jadi tidak berubah; FloatingActionButton (large) tetap 16dp.
```

**`val AppBg          @Composable get() = MaterialTheme.colorScheme.background`**

```text
── Shorthand aliases — otomatis switch light/dark ────────
```

**`const val TEXT_DIM_ALPHA_DARK  = 0.50f`**

```text
[UBAH, 17 Des — U-2] alpha 0,45 -> 0,50 (gelap) / 0,62 (terang): kontras terendah di latar, kartu,
dan BgMuted dulu 4,10 (gelap) dan 2,85 (terang), sekarang >= 4,74 di keduanya. Tetap lebih redup
dari AppTextMuted, jadi hierarki teks utama > muted > dim terjaga.
```

**`val AppDanger      @Composable get() = if (LocalIsDark.current) DangerDark else DangerText`**

```text
[BARU, 17 Des — U-2] Warna semantik untuk TEKS (>= 4,5:1 di kedua tema). Untuk ikon/titik/latar
tint tetap pakai Danger / Success / Warn (Color.kt).
```

## app/src/main/kotlin/com/ruangkerja/companion/ui/theme/Type.kt

**`val AppTypography = Typography(`**

```text
── Skala tipografi aplikasi — lantai 12sp (keputusan William, 17 Des 2026; K-56). ──
Dulu layar memakai ratusan fontSize literal (22 nilai berbeda, 9,5 sampai 30sp, sepertiganya di
bawah 12sp) dan skala ini nyaris tidak dipakai. Gaya yang TIDAK ditulis di sini tetap memakai
bawaan Material 3 (titleMedium 16, titleSmall 14, bodySmall 12, labelLarge 14, labelMedium 12);
semuanya sudah di atas lantai. Layar dimigrasi bertahap ke gaya-gaya ini (Fase 2 audit UI).
Pemetaan untuk migrasi (ukuran literal lama -> gaya):
25 judul besar        -> headlineLarge     20 judul layar      -> headlineMedium
17-18 judul bagian    -> titleLarge        16 judul kartu      -> titleMedium
14-15 isi utama       -> bodyLarge/titleSmall    13 isi biasa  -> bodyMedium
12-12,5 keterangan    -> bodySmall/labelMedium   <12 (9,5-11,5) -> labelSmall (12)
```

**`labelSmall     = TextStyle(fontFamily=FontFamily.Default, fontWeight=FontWeight.Medium, fo`**

```text
[UBAH, 17 Des] 11sp -> 12sp (lantai ukuran teks). lineHeight 16sp mengikuti bawaan Material 3.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/AppJson.kt

**`internal val AppJson = Json { ignoreUnknownKeys = true }`**

```text
[BARU, 30 Nov — audit SOLID DIP, langkah 1] Konfigurasi Json bersama. Dulu 11 instance `Json { ignoreUnknownKeys = true }`
tersebar di LocalStorage, SyncMetaStore, tiga klien jaringan, MindMapCodec, dua receiver, dan AppViewModel; semuanya
berkonfigurasi sama, jadi cukup satu. `Json` aman dipakai antar-thread.
```

**`internal val AppJsonPretty = Json { ignoreUnknownKeys = true; prettyPrint = true }`**

```text
Untuk berkas yang dibaca manusia (cadangan sebelum ganti akun).
```

## app/src/main/kotlin/com/ruangkerja/companion/util/BackupArchive.kt

**`object BackupArchive {`**

```text
[BARU, v2.2.165] Susunan berkas cadangan: data.json (semua data) dan images/<nama> (foto yang dipakai catatan).
Cadangan lama yang hanya berisi data.json tetap bisa dipulihkan.
```

**`fun write(out: OutputStream, dataJson: String, imagesDir: File, names: Collection<String>)`**

```text
Menulis [dataJson] beserta foto di [imagesDir] yang namanya ada di [names]; foto yang berkasnya tidak ada dilewati.
```

**`fun read(input: InputStream, staging: File): String? {`**

```text
Membaca cadangan: mengembalikan isi data.json (null bila tidak ada) dan menaruh foto-fotonya di [staging].
```

**`val name = entry.name.removePrefix(IMAGES)`**

```text
Nama entri berasal dari berkas pilihan pengguna: hanya nama polos yang diterima (tanpa "../").
```

**`fun adoptImages(staging: File, imagesDir: File, wanted: Collection<String>): Int {`**

```text
Memindahkan foto yang memang dirujuk data dari [staging] ke [imagesDir]. Mengembalikan jumlah yang dipindahkan.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/BoundedRead.kt

**`object BoundedRead {`**

```text
[BARU, 9 Des — v2.2.121, audit pra-rilis S-4] Membaca teks dari aliran dengan BATAS ukuran. Dipakai impor cadangan: isi
`data.json` dalam zip dibaca seluruhnya ke memori, dan berkas zip yang dipilih pengguna bisa saja berisi entri yang sangat
besar (misalnya zip yang dimampatkan berlebihan), yang membuat aplikasi kehabisan memori. Dengan batas, impor gagal dengan
pesan jelas, bukan menutup aplikasi.
```

**`const val MAX_IMPORT_BYTES = 64L * 1024 * 1024`**

```text
Batas wajar: cadangan nyata berisi teks JSON beberapa MB saja.
```

**`fun readText(input: InputStream, maxBytes: Long): String {`**

```text
Membaca [input] sebagai UTF-8. Melempar [IOException] bila isinya melebihi [maxBytes].
```

**`fun copy(input: InputStream, output: java.io.OutputStream, maxBytes: Long): Long {`**

```text
Menyalin [input] ke [output] dan mengembalikan jumlah byte. Melempar [IOException] bila melebihi [maxBytes].
```

## app/src/main/kotlin/com/ruangkerja/companion/util/CrashReport.kt

**`@Serializable`**

```text
[BARU, 13 Des — v2.2.129] Satu laporan galat (crash atau macet saat startup) yang dikirim ke fungsi
`submit_crash_report` di Supabase milik pengembang. Nama field `p_*` SAMA dengan nama parameter fungsi di server,
jadi hasil serialisasinya langsung menjadi isi permintaan RPC.
Apa yang BOLEH masuk (dan hanya ini): jenis kejadian, versi aplikasi, versi Android, produsen + model HP,
waktu kejadian, ID acak khusus laporan galat, dan jejak berupa NAMA kelas serta baris tumpukan pemanggilan.
Pesan galat (`Throwable.message`) SENGAJA tidak ikut, karena pesan kadang memuat potongan teks pengguna.
Tidak ada ID akun, email, nama, materi, tugas, draf, atau percakapan.
Kelas ini murni Kotlin (tanpa API Android) supaya bisa diuji unit.
```

**`const val MAX_TRACE_CHARS = 7500`**

```text
Batas di server 8000 karakter; di sini lebih ketat supaya selalu diterima.
```

**`fun traceOf(throwable: Throwable, threadName: String?): String {`**

```text
Jejak untuk exception: nama kelas + baris tumpukan, rantai penyebab dibatasi. TANPA pesan galat.
```

**`fun traceOfFrames(title: String, frames: Array<StackTraceElement>): String {`**

```text
Jejak untuk thread yang macet (tanpa exception): hanya baris tumpukannya.
```

**`internal fun clip(text: String): String {`**

```text
Potong ke [MAX_TRACE_CHARS] pada batas baris, dengan penanda di akhir.
```

**`fun preview(report: CrashReport): String {`**

```text
Teks yang dilihat pengguna pada "Contoh Laporan": persis field yang dikirim, dalam bentuk terbaca.
```

**`fun sample(reportId: String, appVersion: String, versionCode: Int, sdk: Int, device: Strin`**

```text
Contoh laporan untuk dialog: data perangkat nyata, jejak karangan (bukan crash sungguhan).
```

## app/src/main/kotlin/com/ruangkerja/companion/util/CrashReportStore.kt

**`class CrashReportStore(private val dir: File) {`**

```text
[BARU, 13 Des — v2.2.129] Antrean laporan galat yang BELUM terkirim, disimpan sebagai berkas JSON di folder privat
aplikasi (`filesDir/diagnostics/`). Bukan lagi di folder Unduhan: berkas ini tidak terlihat aplikasi lain dan tidak
ikut Auto Backup (lihat backup_rules.xml dan data_extraction_rules.xml).
- Paling banyak [MAX_PENDING] berkas; yang tertua dibuang bila lebih, jadi crash berulang tidak memenuhi penyimpanan.
- Penulisan atomik (tulis ke `.tmp`, lalu ganti nama), supaya crash di tengah menulis tidak meninggalkan berkas setengah jadi.
- Semua akses disinkronkan: handler crash dan thread pengunggah bisa berjalan bersamaan.
```

**`fun pending(): List<File> = synchronized(storeLock) { pendingLocked() }`**

```text
Berkas yang menunggu dikirim, dari yang tertua.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/DateUtils.kt

**`object DateUtils {`**

```text
[DITULIS ULANG, 26 Sep — sesuai dokumen "RKR — Date & Time Standardization v1.0"] Satu
sumber kebenaran buat semua urusan tanggal/waktu di app ini, pakai java.time (aman dipakai
langsung — minSdk 26 udah native support, gak butuh desugaring). Versi SEBELUMNYA (SimpleDateFormat
+ "pin ke UTC biar konsisten") DIBUANG karena justru melanggar aturan inti dokumen itu sendiri:
poin 9 — "Jangan menggunakan UTC untuk memaksa semua konsep tanggal menjadi UTC. UTC adalah
standar untuk TIMESTAMP, bukan untuk semua DATE."
PEMETAAN KONSEP ke tipe data app ini (sesuai taksonomi dokumen):
- Task.deadline ("yyyy-MM-dd")     → LocalDate murni. TIDAK PERNAH disimpan/dianggap sebagai
Instant/UTC — itu justru contoh larangan eksplisit di
dokumen ("dueDate = 2026-09-27T00:00:00Z" = SALAH).
- Task.createdAt/updatedAt (Long)  → Instant (epoch millis). Field-nya TETAP Long buat sekarang
(migrasi tipe data itu sendiri di luar cakupan audit ini —
dokumen bilang "kode lama boleh tetap ada sementara migrasi"),
tapi logic pemrosesannya di sini murni java.time.
- "Jam 09:00 WIB di tanggal deadline" (buat alarm & event kalender) → persis pola ZonedDateTime
yang dicontohkan dokumen: LocalDate + LocalTime + ZoneId → ZonedDateTime → Instant.
userZoneId di bawah ini PERSIS konsep "DateTimeConfig → userZoneId → DateUtils" di dokumen,
cuma digabung jadi satu file (app ini kecil, satu object cukup) — SATU-SATUNYA tempat
"Asia/Jakarta" ditulis. File lain (NotificationHelper, DeviceCalendarService, dst.) ambil dari sini,
BUKAN nulis ZoneId/TimeZone sendiri.
```

**`val userZoneId: ZoneId = ZoneId.of("Asia/Jakarta")`**

```text
Timezone tunggal buat app ini — belum ada setting timezone per-user, jadi di-hardcode
sesuai target pengguna (Indonesia). SATU-SATUNYA tempat nilai ini ditulis.
```

**`var clock: Clock = Clock.systemUTC()`**

```text
Seam buat testing (Clock.fixed(...) di unit test) — default clock sistem beneran.
Semua fungsi "current...()" di bawah lewat sini, bukan Instant.now()/System.currentTimeMillis()
langsung, sesuai anjuran dokumen bagian CLOCK/TESTING.
```

**`private val DISPLAY_SHORT = DateTimeFormatter.ofPattern("d MMM yyyy", ID_LOCALE)`**

```text
"25 Sep 2026"
```

**`private val DISPLAY_LONG = DateTimeFormatter.ofPattern("d MMMM yyyy", ID_LOCALE)`**

```text
"25 September 2026"
```

**`private val DISPLAY_WITH_DAY = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", ID_LOCALE)`**

```text
"Jum, 25 Sep 2026"
```

**`/** "yyyy-MM-dd" → LocalDate. Null kalau kosong/format salah — TIDAK exception ke pemanggi`**

```text
── LocalDate (deadline) — format penyimpanan SELALU ISO "yyyy-MM-dd" (LocalDate.parse/
.toString() bawaan Java sudah persis pola ini, gak perlu DateTimeFormatter kustom) ──
```

**`fun parseDeadline(deadline: String): LocalDate? =`**

```text
"yyyy-MM-dd" → LocalDate. Null kalau kosong/format salah — TIDAK exception ke pemanggil.
```

**`fun formatDeadlineDisplay(deadline: String): String = parseDeadline(deadline)?.format(DISP`**

```text
"yyyy-MM-dd" → "25 Sep 2026" (Indonesia) buat ditampilin. String asli dibalikin apa
adanya kalau gagal parse (dari pada nampilin error/kosong ke user).
```

**`/** LocalDate (via string "yyyy-MM-dd") → UTC millis buat initialSelectedDateMillis DatePi`**

```text
── Jembatan ke DatePicker Material3 — widget itu SPESIFIK minta/ngasih balik UTC-epoch
millis (dokumentasi resminya), ITU KEPUTUSAN WIDGET-NYA, bukan keputusan "deadline itu
UTC" dari app ini. Konversi cuma kejadian SESAAT persis di titik interop ini, langsung
balik ke LocalDate begitu keluar dari widget — TIDAK ada Instant/UTC yang nempel ke
deadline di luar 2 fungsi kecil ini. ──
```

**`fun deadlineToUtcMillis(deadline: String): Long? =`**

```text
LocalDate (via string "yyyy-MM-dd") → UTC millis buat initialSelectedDateMillis DatePicker.
```

**`fun utcMillisToDeadline(millis: Long): String =`**

```text
UTC millis dari DatePicker.selectedDateMillis → "yyyy-MM-dd" buat disimpan.
```

**`/** "yyyy-MM-dd" → ZonedDateTime jam [hour]:[minute] WIB di tanggal itu. Null kalau`**

```text
── Deadline → momen nyata WIB (buat alarm pengingat & mulai event kalender). Asumsi jam
09:00 WIB di tanggal deadline ini udah ada dari awal (DeviceCalendarService/NotificationHelper),
di sini cuma disatuin. Persis pola dokumen: LocalDate + LocalTime + ZoneId → ZonedDateTime
→ Instant. ──
```

**`fun deadlineZoned(deadline: String, hour: Int = 9, minute: Int = 0): ZonedDateTime? =`**

```text
"yyyy-MM-dd" → ZonedDateTime jam [hour]:[minute] WIB di tanggal itu. Null kalau
kosong/format salah. Dipakai GoogleCalendarService buat format RFC3339 langsung.
```

**`fun deadlineMomentMillis(deadline: String, hour: Int = 9, minute: Int = 0): Long? =`**

```text
Sama kayak deadlineZoned tapi langsung epoch millis — buat AlarmManager/ContentValues
on-device Calendar Provider yang emang minta Long, bukan ZonedDateTime.
```

**`fun parseTime(time: String): Pair<Int, Int> {`**

```text
"HH:mm" → (jam, menit). Kosong atau format salah dianggap 09:00.
```

**`fun taskDue(deadline: String, time: String): ZonedDateTime? {`**

```text
Momen tenggat Todo (tanggal + jam opsional) dalam WIB.
```

**`fun formatDateWithDay(deadline: String): String = parseDeadline(deadline)?.format(DISPLAY_`**

```text
"Min, 27 Des 2026"
```

**`fun formatTaskDeadline(deadline: String, time: String): String =`**

```text
"27 Des 2026" atau "27 Des 2026 · 14:30"
```

**`fun isDeadlineOverdue(deadline: String, time: String = ""): Boolean {`**

```text
Apakah "sekarang" (real time, lewat clock di atas) udah lewat jam 09:00 WIB di tanggal
deadline.
```

**`fun todayDateString(): String = currentDate().toString()`**

```text
"Hari ini" dalam kalender WIB, "yyyy-MM-dd" — dipakai nandain "udah belajar hari ini"
(AppViewModel.markStudiedToday ↔ DailyReminderReceiver baca nilai yang sama).
```

**`fun nextOccurrenceMillis(hour: Int, minute: Int): Long {`**

```text
Instant epoch millis kejadian BERIKUTNYA jam [hour]:[minute] WIB — hari ini kalau belum
lewat, besok kalau udah. Dipakai NotificationHelper buat jadwal alarm harian berulang
(pengingat 20:00, cek saran draft 19:00) — gantiin java.util.Calendar.
```

**`/** Millis → "25 Sep 2026" (Indonesia, timezone device). */`**

```text
── Timestamp absolut (createdAt/updatedAt: Long millis, "kapan saya ngelakuin X") — timezone
DEVICE (bukan userZoneId/WIB), sengaja beda dari deadline: timestamp kejadian wajarnya
ditampilin di zona waktu si pengguna lagi liat, bukan dipaksa WIB. ──
```

**`fun formatDisplayDate(millis: Long): String =`**

```text
Millis → "25 Sep 2026" (Indonesia, timezone device).
```

**`fun formatDisplayDateLong(millis: Long): String =`**

```text
Millis → "25 September 2026" (nama bulan lengkap) — buat header dokumen/laporan formal
(ReportPdfBuilder), beda konteks dari list UI biasa yang pakai bentuk singkat.
```

**`/** Millis → "barusan" / "X menit lalu" / "X jam lalu" / "X hari lalu". Dipindah dari`**

```text
── Waktu relatif ──
```

**`fun relativeTime(millis: Long): String {`**

```text
Millis → "barusan" / "X menit lalu" / "X jam lalu" / "X hari lalu". Dipindah dari
relativeDraftTime (WorkspaceListScreen.kt). SettingsScreen.formatLastSynced() SENGAJA
TIDAK dialihin ke sini — kata-katanya beda ("Disinkron X lalu" + kasus null), bukan
cuma pembulatan menit yang sama; disatuin paksa berisiko ubah teks yang keliatan user
tanpa manfaat nyata.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/DiagnosticsPrefs.kt

**`object DiagnosticsPrefs {`**

```text
[BARU, 13 Des — v2.2.129] Pengaturan laporan galat otomatis, disimpan di `app_prefs` (dikecualikan dari Auto Backup,
jadi di HP baru nilainya kembali ke bawaan).
- [isEnabled]: BAWAAN MENYALA (keputusan William 13 Des: tanpa dialog persetujuan; pengguna yang ingin mematikan
memakai saklar di Pengaturan > Data & Privasi). Bila pengaturannya tidak bisa dibaca, dianggap MATI: tanpa
mengetahui pilihan pengguna, tidak ada yang dikirim.
- [reportId]: ID acak khusus laporan galat. TIDAK berhubungan dengan akun, `ai_device_id`, maupun ID lain.
```

**`fun reportId(context: Context): String {`**

```text
Dibuat sekali, lalu dipakai terus. `commit()` (bukan `apply()`) karena bisa dipanggil dari handler crash.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/DraftMatcher.kt

**`// [BARU, 30 Nov — audit efisiensi] Regex pemisah kata dibuat sekali; regex "kata utuh" pe`**

```text
[BARU] "Ekosistem draft" — cocokin draft ke workspace pakai KATA KUNCI doang, BUKAN AI
(keputusan William 19 Sep: gratis & instan lebih penting daripada akurasi maksimal buat
fitur ini). Kata kunci diambil dari NAMA workspace doang (bukan isi chapter/materi di
dalamnya) — sengaja dangkal biar tetep simpel & murah dihitung tiap draft ditutup.
```

**`private val NON_ALNUM = Regex("[^a-z0-9]+")`**

```text
[BARU, 30 Nov — audit efisiensi] Regex pemisah kata dibuat sekali; regex "kata utuh" per kata kunci di-cache
(dulu dibuat ulang untuk tiap kata kunci x tiap Ruang Kerja x tiap draft yang dicocokkan).
```

**`private fun keywordsOf(name: String): List<String> {`**

```text
Pecah nama workspace jadi kata-kata "bermakna" — huruf kecil semua, buang kata umum
Indonesia & kata pendek (<4 huruf) SELAMA masih ada kata lain yang cukup panjang buat
jadi penanda. [FIX] Kalau HABIS difilter gitu hasilnya malah kosong sama sekali — kasus
umum: nama workspace-nya singkatan pendek kayak "IPA"/"IPS"/"PPKn" yang tiap katanya
<4 huruf — filter itu dilonggarin (≥2 huruf) KHUSUS buat kasus ini, karena singkatan
pendek justru penanda paling spesifik, bukan kata umum yang perlu disaring. Whole-word
boundary match di findMatchingWorkspace() tetap jaga dari false-positive substring.
```

**`enum class MatchConfidence { MEDIUM, HIGH }`**

```text
[BARU, Fase 1] Cuma dua tingkat karena tanpa AI gak ada dasar buat lebih dari ini —
1 kata kunci nyantol = MEDIUM (spek: "boleh ditampilkan sebagai suggestion"), 2+ = HIGH
(spek: "suggestion yang lebih terlihat"). LOW (0 kata kunci nyantol) = gak disaranin sama
sekali, ditangani lewat findMatchingWorkspace() yang return null.
```

**`const val DRAFT_DORMANT_MS = 7L * 24 * 60 * 60 * 1000L`**

```text
[BARU, 17 Okt — masukan William: pop-up/notifikasi jangan instan, tunggu draft "didiemin"
dulu] Dipakai BERSAMA oleh AppViewModel.checkDormantMatches() (pop-up dalam-app) DAN
DraftSuggestionCheckReceiver (notifikasi Android harian) — satu angka, dua tempat pakai,
biar gak ada risiko dua sisi diam-diam beda nilai. "Didiemin" diukur dari Draft.updatedAt
(BUKAN timestamp baru terpisah): draft yang masih aktif diedit otomatis nunda terus karena
updatedAt-nya ikut maju tiap disave, draft yang beneran didiemin baru lewat ambang ini.
```

**`fun findMatchingWorkspace(draft: Draft, workspaces: List<Workspace>): DraftMatch? {`**

```text
Cari workspace yang paling "cocok" buat [draft], berdasarkan berapa banyak kata kunci
(dari nama workspace) yang nongol UTUH (whole-word, regex \b — bukan potongan substring,
jadi "IPA" gak ke-anggep cocok cuma gara-gara nemu "sipa" atau semacamnya) di judul+isi
draft. Workspace yang sudah pernah di-dismiss KHUSUS UNTUK draft ini dilewati (lihat
Draft.dismissedMatchWorkspaceIds — [FIX, 16 Okt] dulu field tunggal gampang ketimpa kalau
draft sempat di-dismiss ke lebih dari satu workspace beda waktu, sekarang Set jadi SEMUA
yang pernah di-dismiss tetap diinget, bukan cuma yang terakhir), tapi tetap bisa disaranin
ulang buat draft lain.
Return null kalau nggak ada satu pun workspace yang kata kuncinya nyantol (LOW = no-op,
sesuai spek — bukan cuma "confidence rendah" tapi beneran gak disaranin sama sekali).
```

## app/src/main/kotlin/com/ruangkerja/companion/util/DraftNaming.kt

**`private val FALLBACK_PREFIXES = listOf("Catatan", "Ringkasan", "Seputar", "Catatan Singkat`**

```text
[RENAME, 27 Nov — audit penamaan] Dulu bernama ChapterNamer.kt; diganti DraftNaming.kt karena file ini
memuat DUA hal penamaan yang berasal dari draft: nama Bab usulan (generateChapterName) dan judul
tampilan draft (draftDisplayTitle). Nama fungsi TIDAK berubah, jadi pemanggil tidak perlu diubah.
[BARU, 18 Okt — ekosistem draft ronde 3, masukan William: "nama dari sistem jangan template,
lebih bervariasi"] Dulu Bab baru SELALU dinamain "Catatan Cepat" hardcode (2 tempat beda di
AppViewModel.kt: moveDraftToWorkspace & moveDraftToNewChapter). Sekarang heuristik NON-AI
(konsisten sama filosofi DraftMatcher 19 Sep "gratis & instan > akurat", dan William sendiri
milih opsi non-AI pas ditanya) — tapi hasilnya di sini CUMA SARAN, bukan final:
AppViewModel.confirmNewChapterName() tetap nanya & biarin user ganti manual dulu sebelum
Bab-nya beneran dibikin (masukan William: "perlu konfirmasi user, kalau nggak setuju user
boleh bikin nama sendiri").
```

**`fun generateChapterName(draft: Draft): String {`**

```text
Draft yang punya judul → judul itu sendiri udah nama yang pas & variatif secara alami (beda
tiap draft, gak perlu dihias apa-apa). Draft TANPA judul (draft "Catatan Cepat" memang
sengaja gak punya field judul terpisah — lihat komentar di Entities.kt) → ambil baris
pertama isinya yang gak kosong, dipotong wajar, dikasih prefix ACAK dari beberapa pilihan
(bukan satu kata tetap) biar gak kerasa template pas banyak draft tanpa judul dipindah
beruntun. Draft kosong total (judul & isi) → nama bertanggal, tetap gak hardcode satu string.
```

**`/** Judul tampilan draft buat UI — draft BERJUDUL, judulnya sendiri dipakai apa adanya. Dr`**

```text
[BARU, 19 Okt — masukan William: "untuk draft yang tanpa judul sedikit susah untuk di
kenali, bisa spoiler dikit gitu isinya"] Diekstrak dari logic yang sebelumnya CUMA ada di
HomeDrawerRow (HomeDrawer.kt, pola `d.title.ifBlank { baris pertama isinya }`) — sekarang
jadi satu sumber dipakai bareng 4 tempat: HomeDrawerRow (drawer), popup saran draftMatch,
dialog "Nama Bab Baru" (ketiganya punya objek Draft hidup), DAN SuggestionRow di
NotificationCenterScreen (cuma punya snapshot title+content, bukan Draft utuh — makanya
overload String,String di bawah, dipanggil draft.title/draft.content oleh overload Draft).
```

**`fun draftDisplayTitle(title: String, content: String, maxLen: Int = 60): String =`**

```text
Judul tampilan draft buat UI — draft BERJUDUL, judulnya sendiri dipakai apa adanya. Draft
TANPA judul: ambil baris pertama isinya yang gak kosong, dipotong sepanjang [maxLen], biar
gampang dikenali tanpa harus buka draft-nya dulu. Draft kosong total (judul & isi) →
"Draft Kosong".
```

## app/src/main/kotlin/com/ruangkerja/companion/util/JsonExtract.kt

**`internal fun extractJsonSpan(raw: String, open: Char, close: Char): String =`**

```text
Ambil potongan JSON dari balasan AI yang kadang dibungkus teks pembuka atau pagar '''json.
Mengambil dari [open] pertama sampai [close] terakhir; kalau penandanya tidak ada, kembalikan teks apa
adanya (sudah di-trim). [DIGABUNG, audit duplikasi 2 Okt] Dulu pola ini ditulis ulang 4 kali di
AppViewModel (mind map, perbaikan mind map, flashcard, bab).
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MarkdownLines.kt

**`internal fun isTableRow(line: String): Boolean = line.trim().let { it.startsWith("|") && i`**

```text
── Predikat baris markdown yang dipakai BERSAMA oleh parser editor (BlockManager.parseBlocks) dan pembuat
laporan PDF (ReportPdfBuilder). [DIGABUNG, audit duplikasi 2 Okt] Dulu masing-masing menyalin sendiri
(isTableRow/isTableRowMd, dst.) supaya report/ tidak bergantung ke editor/ — util/ adalah tempat netral untuk
keduanya. Salinan PDF juga sempat sedikit beda aturan kutipan (trim vs trimStart, hanya terasa pada baris
">" yang diikuti tab), jadi catatan bisa dianggap kutipan di satu tempat tapi bukan di tempat lain; sekarang
PDF mengikuti aturan editor. Draft memakai aturan tabel yang sengaja lebih longgar (lihat
editor/ARSITEKTUR_EDITOR.md), makanya isDraftTableLine TIDAK ikut digabung. ──
```

**`internal val TABLE_SEPARATOR_CELL = Regex("^:?-{2,}:?$")`**

```text
[BARU, 30 Nov — audit dead code/efisiensi] SATU-SATUNYA tempat pola sel pemisah tabel ("---", ":--", "--:", ":-:");
dulu ditulis di tiga tempat (di sini, TableEditor, MarkdownRenderer) dan dua di antaranya dibuat ulang tiap panggilan.
```

**`internal val WHITESPACE_RUN = Regex("\\s+")`**

```text
[BARU, 30 Nov — audit efisiensi] Satu "rentetan spasi/tab/baris baru" bersama untuk util/ (MindMapCategories,
MindMapOps, MindMapParser); dulu `Regex("\\s+")` dibuat ulang di tiap panggilan.
```

**`internal fun stripQuotePrefix(line: String): String = line.trim().removePrefix(">").trim()`**

```text
[BARU, 21 Nov — Kelompok A audit SOLID, perbaikan DRY ReportPdfBuilder] Buang prefix "> " dari
baris kutipan, versi FULL-TRIM (buang SEMUA whitespace sebelum ">" dan SEMUA whitespace setelah
">", bukan cuma satu spasi) — persis perilaku yang SEBELUMNYA diketik ulang inline 2x di
ReportPdfBuilder.parseMdLines() sebagai `line.trim().removePrefix(">").trim()` /
`lines[j].trim().removePrefix(">").trim()`. SENGAJA dibuat fungsi BARU di sini (BUKAN
nyambungin ReportPdfBuilder ke stripQuotePrefix() yang udah ada di editor/controller/
BlockManager.kt) — audit awal ngira keduanya identik (sama-sama "buang prefix kutipan"), tapi
pas dicek ulang teliti, BlockManager punya aturan SEDIKIT lebih sempit (trimStart() + cuma
buang SATU spasi setelah ">", bukan trim() penuh) — buat baris semacam ">   teks" (banyak spasi
setelah ">") atau baris mentah yang belum di-trim sama sekali, hasilnya BEDA (nyisa whitespace
ekstra kalau pakai punya BlockManager). BlockManager.kt SENGAJA TIDAK disentuh sama sekali di
ronde ini — itu file yang baru dapet hotfix defensif v2.2.47 soal crash Materi (lihat
CHANGELOG), jadi bukan tempat yang aman buat iseng nyamain whitespace-handling walau kelihatan
kecil. Fungsi ini HANYA dipakai ReportPdfBuilder — nol ubahan perilaku PDF yang dihasilkan,
murni pindahin 2 baris reimplementasi identik jadi 1 fungsi bersama. [TIDAK DIUJI DI COMPILER]
sama kayak seluruh ronde Kelompok A — lihat CHANGELOG.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MarkdownPreview.kt

**`private val PREVIEW_HEADING = Regex("^#{1,6}\\s+")`**

```text
[BARU, 12 Nov — Tahap 1 "REKOMENDASI FINAL ARSITEKTUR": audit nemu beberapa preview/judul
satu-baris (kartu Materi, dkk.) yang nampilin syntax Markdown mentah ke user — lihat
rag-chunking-android/working-agreement buat konteks audit lengkapnya.
Fungsi di sini BEDA tujuan dari MarkdownText (ui/components/MarkdownRenderer.kt): itu
renderer PENUH (AnnotatedString berstruktur, buat ditampilin multi-baris apa adanya) — ini
cuma buat preview/judul SATU BARIS yang di-maxLines/ellipsis, jadi yang dibutuhin String
POLOS bersih, bukan styling. Sengaja LOSSY: boleh sedikit kurang presisi (mis. italic
`*kata*`/`_kata_` tunggal SENGAJA tidak di-strip di sini — regex yang aman buat bedain itu
dari perkalian "2 * 3" atau nama_variabel butuh logic sama ribetnya kayak mdInline() yang gak
cocok buat konteks lossy-preview ini) — yang penting dijamin BERSIH dari heading/bold/link/
gambar/list/quote/code-fence/tabel/horizontal-rule, yang jauh lebih sering & lebih mencolok
munculnya di materi/konten AI daripada italic tunggal.
```

**`internal fun markdownToPlainPreview(text: String): String {`**

```text
Ubah teks Markdown (bisa multi-baris) jadi satu baris String polos buat preview/judul
pendek — strip heading/quote/checklist/bullet/numbered/hr/code-fence/tabel per baris, lalu
gabung spasi dan strip image/link/bold/strike/underline/inline-code. Lihat catatan file di
atas soal kenapa italic tunggal (`*`/`_`) SENGAJA tidak ikut di-strip.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MarkdownStructureCleaner.kt

**`object MarkdownStructureCleaner {`**

```text
Pembersih struktur markdown hasil ekstraksi web — MURNI algoritma teks (regex/heuristik),
TANPA panggilan AI/jaringan sama sekali. Dipakai AppViewModel.importFromUrl() sebagai langkah
DEFAULT (gratis, instan) sebelum (opsional, kalau masih perlu) langkah AI "structureCleanup"
(AiPrompts.kt) yang jauh lebih mahal (token + latensi + resiko kepotong di dokumen panjang).
Menangani DUA hal konkret yang paling sering bikin hasil impor URL "berantakan":
1. Blok yang isinya PADAT LINK (nav, "pencarian populer", daftar kata terkait, dst yang ikut
ke-scrape bareng readability) — dibuang pakai heuristik "link density", pola yang sama
dipakai algoritma boilerplate-removal umum (mis. Boilerpipe).
2. Penomoran & sub-penomoran list yang berantakan/hilang — dirapikan pakai indent-stack,
pola SAMA PERSIS kayak fix util/MindMapParser.kt (pop dulu semua level yang lebih dalam
dari baris sekarang, baru cocokkan/push — BUKAN reset paksa ke root kalau ketemu indentasi
"di antara" dua level yang udah tercatat).
YANG SENGAJA TIDAK ditangani di sini (butuh pemahaman semantik, gak ada heuristik teks murni
yang cukup andal buat ini): mengenali teks yang KEHILANGAN struktur tabelnya (kolom/barisnya
udah kegencet jadi paragraf datar) dan mengubahnya balik jadi tabel Markdown. Itu masih lewat
action AI "structureCleanup" kalau user memilih untuk memakainya secara manual.
```

**`private val WORD = Regex("[a-zA-ZÀ-ÿ]{2,}")`**

```text
Dipakai isLinkHeavy() buat ngitung "kata penghubung" DI LUAR link — lihat penjelasan
lengkap di komentar isLinkHeavy. À-ÿ nyakup huruf berdiakritik Latin umum (kayak "matéri").
```

**`private val MD_IMAGE = Regex("!\\[[^\\]]*\\]\\([^)]*\\)")`**

```text
[BARU, 29 Nov — perbaikan Jina] Gambar Markdown "![alt](url)" dan tautan tanpa teks "[](url)" (ikon/logo
yang jadi link) cuma mengotori teks materi dan potongan RAG. Gambar dibuang DULU, baru tautan kosong —
jadi "[![logo](img)](href)" (gambar di dalam link) ikut bersih jadi kosong lalu hilang.
```

**`private val BLANK_PARAGRAPH_BREAK = Regex("\n\\s*\n")`**

```text
[BARU, 30 Nov — audit efisiensi] Dua regex pelipat baris kosong dibuat sekali (dulu dibuat ulang tiap panggilan).
```

**`private val TRAILING_BOILERPLATE_MARKERS = listOf(`**

```text
── 0.5) Pemotong boilerplate akhir-halaman — GENERAL, lintas situs (beda dari aturan
Wikipedia/Brainly di atas yang KHUSUS satu domain) ────────────────────────────────────
Kasus nyata yang mengungkap celah ini: artikel dari situs bank (OCBC) yang kebawa utuh
alamat kantor, daftar produk per-segmen (Individu/UKM/Korporasi/Syariah/Digital), notice
cookie, dan navigasi footer lengkap ("Login/Compare/Poinseru/dst") — SEMUANYA lolos dari
stripLinkHeavyBlocks() di bawah, karena isinya PLAIN TEXT (bullet "• Nyala", "• Premier
Banking", dst), bukan link markdown "[teks](url)". isLinkHeavy() cuma ngitung link, jadi
kalau hasil ekstraksi Jina buat blok itu udah gak nyisain markup link-nya sama sekali,
heuristik itu buta total — link count 0, gak pernah keanggep "link-heavy".
Fix-nya BUKAN nambah kasus khusus per-situs (bakal gak abis, tiap bank/toko online punya
footer beda) — polanya sama kayak cutWikipediaReferences: cari SATU penanda yang HAMPIR
SELALU nunjukkin "konten artikel selesai, mulai furniture situs", potong semua setelahnya.
Bedanya, penanda di sini UMUM lintas situs (bukan citation marker spesifik MediaWiki),
jadi taruh di sini sebagai heuristik umum, bukan di registry applyDomainRules().
Penanda WAJIB muncul sebagai baris pendek BERDIRI SENDIRI (≤60 karakter, bukan nyempil di
tengah paragraf panjang) — biar aman kalau ada artikel yang KEBETULAN membahas salah satu
topik ini beneran (mis. artikel tentang hukum privasi data yang genuinely ngebahas
"kebijakan privasi" sebagai bagian dari analisis, bukan cuma label footer).
```

**`"produk dan layanan", "fitur lainnya", "hubungi kami", "ekosistem kami"`**

```text
[BARU] Ditemukan dari kasus nyata OCBC yang TERNYATA masih lolos biarpun "alamat kantor
pusat" udah ada di daftar — lihat fix normalizeMarkerLine() di bawah buat akar masalah
sebenarnya (bukan daftar penanda yang kurang, tapi normalisasinya yang gak nyampe situ).
Tiga ini ditambah sekalian karena kepastian sama-sama muncul di kasus nyata itu.
```

**`private val LEADING_MARKDOWN_DECORATION = Regex("^[#*\\-•\\s]+")`**

```text
[FIX] SEBELUMNYA: rawLine.trim().trimStart('#','*','-','•').trim().lowercase(). trimStart
berhenti di karakter PERTAMA yang gak ada di set-nya — spasi BUKAN anggota set itu, jadi
"### **Alamat Kantor Pusat**" (heading DIGABUNG bold, umum buat heading footer yang
di-emphasis) cuma kebuang "###"-nya doang: trimStart berhenti pas ketemu spasi SEBELUM
sempat nyentuh "**" yang nempel abis spasi itu. Hasilnya "**alamat kantor pusat**" —
startsWith("alamat kantor pusat") GAGAL, padahal markernya ADA di daftar. Dikonfirmasi
lewat simulasi: varian plain/bold-doang/heading-doang/bullet semua lolos di versi lama,
tapi heading+bold gabungan (persis kasus OCBC yang dilaporin) & bold+italic gabungan
berdua GAGAL kecocokan sama sekali. Fix: regex buang SEMUA run karakter dekorasi+spasi di
depan sekaligus (gak berhenti di spasi), baru trim sisa "**"/"__" yang nyangkut di ujung.
```

**`val rest = line.removePrefix(marker)`**

```text
Penanda dianggap "berdiri sendiri" kalau: (a) itu doang isi barisnya, ATAU
(b) langsung disusul ":"/"?" (pola umum widget, mis. "Baca Juga: <daftar judul
artikel lain>" — SERING nyambung jadi satu baris panjang tanpa newline di hasil
ekstraksi Jina, jadi TIDAK bisa disyaratkan baris pendek keseluruhan), ATAU
(c) total barisnya emang pendek (≤60) biarpun gak diikuti tanda baca tertentu.
```

**`private fun applyDomainRules(text: String, sourceUrl: String?): String {`**

```text
── 0) Pengecualian per-sumber ───────────────────────────────────────────────────────────
Registry aturan KHUSUS per-domain — buat situs dengan struktur "bagian yang gak perlu"
yang KONSISTEN & DIKENAL, di mana heuristik umum di bawah (link-density dkk, yang harus
aman buat SEMUA situs tak dikenal) kurang presisi atau sengaja gak cukup agresif. Beda
dari heuristik umum, aturan di sini boleh SPESIFIK & "berani" karena cuma nyala kalau host
URL sumbernya eksplisit cocok.
Tambahin domain baru + aturannya di sini kalau nemu situs lain yang heuristik umum kurang
pas buat itu — BUKAN dengan ngoprek lagi heuristik umum di bawah (itu yang bikin siklus
"benerin situs A, situs B ikut kesenggol", persis yang kejadian pas kbbi.web.id vs
Wikipedia kemarin — density-by-length pas buat satu, salah tembak di yang lain).
```

**`WIKIMEDIA_HOSTS.any { host.endsWith(it) } -> cutWikipediaReferences(text)`**

```text
Wikipedia BUKAN cuma satu situs — Wiktionary/Wikibooks/Wikisource/dst adalah
"sodara"-nya, sama-sama jalan di software MediaWiki yang SAMA PERSIS, termasuk
konvensi sitasi "↑" yang sama. Wikibooks & Wikiversity malah relevan langsung buat
"materi" (isinya literally buku teks/modul pembelajaran terbuka).
```

**`host.endsWith("brainly.co.id") -> cleanBrainly(text)`**

```text
Brainly.co.id (Q&A tugas sekolah — sangat umum dipakai pelajar Indonesia).
Dikonfirmasi lewat pencarian beberapa halaman beneran (bukan tebakan): SETIAP
halaman konsisten punya (1) placeholder "Iklan" berulang nyempil di tengah konten
(slot iklan yang gak ke-filter readability), (2) section "Pertanyaan baru di
[Mapel]" di akhir yang isinya daftar pertanyaan LAIN yang GAK ADA HUBUNGANNYA —
widget "mungkin kamu suka", bukan bagian dari jawaban yang lagi diimpor.
```

**`private val WIKI_CITE_MARKER = Regex("\\[↑]\\([^)]*cite_(?:ref|note)-")`**

```text
Konvensi MediaWiki Cite extension (SAMA di semua edisi bahasa Wikipedia, bukan cuma yang
Indonesia): tiap item daftar rujukan SELALU diawali link dengan teks PERSIS "↑" menuju
anchor "#cite_ref-.../#cite_note-...". Ini dipakai sebagai penanda, BUKAN judul section
("Referensi"/"Catatan kaki"/dst) — dikonfirmasi lewat fetch langsung kalau judul section
itu SERING HILANG pas diekstrak (nyambung langsung dari paragraf terakhir ke daftar
rujukan tanpa heading pemisah), jadi gak reliable buat dijadiin patokan potong.
```

**`val lineStart = text.lastIndexOf('\n', match.range.first).let { if (it == -1) 0 else it + `**

```text
Potong di AWAL BARIS yang memuat marker (bukan persis di posisi match) — kalau
dipotong pas di tengah baris, nomor list-nya ("1. ") nyangkut jadi baris ganjil tanpa
isi di baliknya.
```

**`val cutIdx = lines.indexOfFirst {`**

```text
"### Pertanyaan baru di [Mapel]" SELALU jadi widget "pertanyaan lain" di akhir
halaman — begitu ketemu, semua baris SETELAHNYA ikut kepotong (bukan cuma baris
heading-nya doang), karena isinya emang bukan bagian dari jawaban yang lagi diimpor.
```

**`private fun stripLinkHeavyBlocks(text: String): String {`**

```text
── 1) Buang blok yang mayoritas isinya link (nav/daftar populer/dst) ──────────────────
```

**`private fun isLinkHeavy(block: String, minLinks: Int = 4, minWordRatio: Double = 0.25): Bo`**

```text
[DIREVISI] Deteksi blok navigasi/daftar-rujukan pakai sinyal "rasio kata penghubung",
BUKAN lagi rasio panjang-teks-di-dalam-link. Versi SEBELUMNYA (density by char length)
ketauan SALAH TEMBAK pas dites pakai artikel Wikipedia asli: gaya tulisan Wikipedia itu
SENDIRI padat link internal di tengah prosa yang sah (mis. "Penerapan penting teori
kuantum termasuk [kimia kuantum](...), [optik kuantum](...), ... dan [laser](...)" —
rasio panjangnya ketauan 0.51, DI ATAS ambang density lama 0.5, jadi paragraf ISI ARTIKEL
ASLI ikut kebuang dikira navigasi. Dikonfirmasi lewat simulasi sebelum revisi ini ditulis.
Sinyal barunya: buang SEMUA link (teks+url) sepenuhnya dari blok, sisain yang di LUAR
link doang, lalu hitung berapa banyak "kata" (>=2 huruf beruntun) yang TERSISA. Daftar
navigasi murni ("kata1, kata2, kata3, ...") nyaris NOL kata penghubung di luar link-nya
sendiri — cuma koma/pemisah. Prosa beneran (SEBERAPA PUN padat link-nya) SELALU punya
kata kerja/konjungsi/artikel penghubung ("termasuk", "dan", "seperti", "yang", "adalah")
yang jumlahnya sebanding sama jumlah link-nya. Rasio kata-per-link yang RENDAH → navigasi;
yang TINGGI (walau link-nya banyak) → prosa sah, dipertahankan.
```

**`fun fixListNumbering(text: String): String {`**

```text
── 2) Rapikan penomoran + sub-penomoran dari indentasi ─────────────────────────────────
Indent-stack: pop dulu semua level yang LEBIH DALAM dari baris sekarang, baru cocokkan
level yang sama (lanjutin counter-nya) atau push level baru (mulai counter dari 1). Sub-
nomor ("1.1", "2.3") dibentuk dari GABUNGAN counter tiap level di stack, ditulis sebagai
AWALAN TEKS BIASA rata kiri (BUKAN pakai indentasi) — editor app ini cuma mendukung daftar
satu tingkat, jadi hierarki direpresentasikan lewat labelnya sendiri ("2.1. ..."), bukan
lewat indentasi/sub-daftar bersarang.
Dua baris kosong berturut-turut (bukan cuma satu — satu baris kosong di antara item list
masih dianggap list yang sama) MENUTUP konteks list saat ini (counter di-reset), begitu
juga baris non-kosong yang BUKAN item bernomor.
```

**`val stack = mutableListOf<IntArray>()`**

```text
[indentWidth, counter] per level
```

**`private fun collapseBlankLines(text: String): String =`**

```text
── 3) Rapikan baris kosong berlebih (sisa "lubang" dari blok yang dibuang, dst) ────────
[UBAH, 29 Nov] trimEnd per baris DULU, baru lipat baris kosong beruntun — dulu urutannya kebalik, jadi baris
yang isinya cuma spasi (sisa gambar/tautan yang dibuang) lolos dari pelipatan dan menyisakan "lubang".
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MindMapCategories.kt

**`internal object MindMapCategories {`**

```text
Kosakata kategori & hubungan mind map + pengelompokan warna.
Sesuai spek Mind Map: kategori BUKAN template wajib dan tidak dikunci pada jumlah/jenis tertentu — daftar
[VOCABULARY] hanyalah kosakata yang disarankan (dipakai di prompt AI dan pemilih kategori). Teks bebas
tetap diterima apa adanya (lihat [normalize]); node boleh juga tanpa kategori.
```

**`val RELATIONS: List<String> = listOf(`**

```text
Kosakata linking phrase (saran di UI & prompt; teks bebas tetap boleh). Sesuai spek: pakai frasa yang
MENJELASKAN hubungan — bukan label generik ("terkait", "berhubungan", "link"), lihat [cleanRelation].
```

**`fun cleanRelation(raw: String?): String {`**

```text
Rapikan label hubungan DARI AI/impor: label generik dikosongkan (peta menampilkan garis tanpa label, bukan label
yang tidak menjelaskan apa-apa). Label ketikan pengguna sendiri TIDAK disaring.
```

**`enum class Family { NETRAL, INTI, STRUKTUR, PROSES, HUBUNGAN, PENERAPAN, PERINGATAN, CATAT`**

```text
Kelompok warna. LAIN = kategori teks bebas di luar kosakata; NETRAL = tanpa kategori.
```

**`private val synonyms: Map<String, String> = mapOf(`**

```text
Padanan istilah umum ke kosakata. Nilai kosong = sengaja "tanpa kategori" (mis. PENJELASAN dari format lama).
```

**`fun normalize(raw: String?): String {`**

```text
Rapikan kategori mentah: cocokkan ke kosakata (tak peka huruf besar/kecil), selain itu teks bebas ≤ 24 huruf.
```

**`fun infer(label: String): String {`**

```text
Tebakan kategori dari AWALAN label (jalur algoritma/offline): hanya kalau label DIMULAI dengan kata
kosakata, mis. "Contoh kasus" → Contoh, "Tahap 1" → Tahapan. Kalau tak ada yang cocok → "" (tanpa
kategori); tidak pernah memaksa kategori.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MindMapCodec.kt

**`internal object MindMapCodec {`**

```text
Baca/tulis mind map sebagai JSON (disimpan di Chapter.mindMapJson dan ikut tersinkron sebagai teks, jadi
tidak ada perubahan skema).
- Format v2 (sekarang): {"v":2,"root":{id,label,category?,relation?,ordered?,note?,children?[...]},"links":[{from,to,relation?}]}
- Format LAMA (sebelum pohon bebas kedalaman): {"root":"Judul","branches":[{label,type,children:[{label,type}]}]} —
tetap bisa dibaca (diubah ke pohon; tipe lama dipetakan ke kategori baru), jadi peta yang sudah tersimpan tidak hilang.
- Keluaran AI yang terpotong (batas token) diselamatkan sebanyak mungkin lewat [repairTruncated].
Dibuat manual lewat JsonElement (bukan kelas @Serializable) supaya toleran terhadap field hilang/salah tipe
dan tidak terkena jebakan encodeDefaults.
```

**`fun decode(raw: String, fresh: Boolean = false): MindMapData? {`**

```text
@param fresh true untuk keluaran AI: id dari sumber hanya penanda sementara (mis. "n3") sehingga diganti
UUID baru dan link dipetakan ulang. false untuk data tersimpan: id asli dipertahankan (link tetap valid).
```

**`return if (fresh) sane.copy(links = sane.links.take(MindMapOps.aiLinkCap(MindMapOps.count(`**

```text
Keluaran AI dibatasi jumlah cross-link-nya; data tersimpan (hasil edit manual) tidak pernah dipangkas.
```

**`fun decodeAi(raw: String): MindMapData? {`**

```text
Baca balasan AI (boleh dibungkus teks/pagar '''json, boleh terpotong).
```

**`fun repairTruncated(raw: String): String? {`**

```text
Balasan AI sering terpotong di tengah elemen karena batas token. Cari titik potong terakhir yang
jatuh tepat setelah '}' / ']' (elemen yang sudah lengkap), tutup kurung yang masih terbuka, dan ambil
kandidat pertama yang valid. null kalau tak ada yang bisa diselamatkan.
```

**`private fun fromFirstBrace(raw: String): String {`**

```text
── internal ──────────────────────────────────────────
```

**`private fun closersFor(prefix: String): String? {`**

```text
Penutup untuk kurung yang masih terbuka di [prefix], terdalam dulu. null kalau ada string yang menggantung.
```

**`val idMap = HashMap<String, String>()`**

```text
id sumber → id akhir
```

**`else -> ""`**

```text
PENJELASAN (bawaan lama) dan yang tak dikenal = tanpa kategori
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MindMapCondenser.kt

**`internal object MindMapCondenser {`**

```text
[BARU, 21 Des — v2.2.145] Pemadat materi untuk bahan baku Mind Map, TANPA AI (instan, tanpa kuota).
Masalah sebelumnya: materi yang lebih panjang dari jatah dipotong di ekornya, jadi AI hanya membaca bagian awal
(dokumen 29 ribu karakter: sepertiga pertama saja) dan bagian akhir tidak pernah muncul di peta.
Sekarang SEMUA materi bab diperlakukan sebagai satu kolam dan diisi per tingkat kepentingan, dari yang paling
penting ke yang paling rinci, sampai jatah karakter habis:
0. judul dan sub-judul (baris "#", huruf kapital semua, atau bernomor pendek tanpa titik)
1. kalimat pertama tiap paragraf
2. butir daftar, baris judul tabel
3. baris isi tabel dan kalimat kedua paragraf
4. kalimat ketiga paragraf
5. sisanya
Bila satu tingkat tidak muat seluruhnya, yang diambil tersebar merata di SEMUA materi dan seluruh panjang dokumen
(bukan hanya bagian awal). Hasil disusun kembali sesuai urutan asli. Materi yang sudah muat dalam jatah tidak diubah.
Fungsi murni (tanpa Android, tanpa jaringan) supaya mudah diuji.
```

**`fun condense(materials: List<Pair<String, String>>, budget: Int): List<String> {`**

```text
@param materials pasangan (judul, isi) materi bab, urutan dipertahankan.
@param budget jatah total karakter untuk SELURUH isi materi (judul materi tidak dihitung di sini).
@return isi tiap materi setelah dipadatkan, urutan dan jumlahnya sama dengan [materials].
```

**`val ratio = remaining.toDouble() / cost`**

```text
Tingkat ini tidak muat seluruhnya: ambil sebagian dengan jarak merata di sepanjang kolam.
```

**`private fun parse(material: Int, content: String, out: MutableList<Piece>, startParagraph:`**

```text
Pecah satu materi menjadi potongan bertingkat; mengembalikan nomor paragraf berikutnya yang masih bebas.
```

**`if (line.isEmpty() || NOISE_LINE.matches(line)) {`**

```text
Baris kosong dan baris pemisah tanpa isi (<br>, ---, ***) hanya memutus paragraf.
```

**`val level = if (!inTable || TABLE_SEPARATOR.matches(line)) 2 else 3`**

```text
Baris judul tabel dan pemisahnya (tingkat 2) lebih penting dari baris isinya (tingkat 3).
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MindMapOps.kt

**`internal data class NodeMeta(val id: String, val category: String?, val relation: String?,`**

```text
Metadata hasil AI "enrich" untuk satu node (id = id singkat di prompt, mis. "n3"). Field null = tak disebut AI.
```

**`internal data class MindMapEnrichment(val nodes: List<NodeMeta>, val links: List<MindMapLi`**

```text
Hasil AI "enrich": metadata node + usulan cross-link.
```

**`internal object MindMapOps {`**

```text
Operasi MURNI pada pohon mind map (tanpa state, tanpa Android) — semua perubahan lewat sini supaya
invariannya (id unik, label tidak kosong, link valid, kedalaman/ukuran terbatas) dijaga di satu tempat
lewat [sanitize].
```

**`const val MAX_DEPTH = 12`**

```text
Batas TEKNIS (bukan batas struktur pengetahuan): melindungi tampilan dari data patologis.
```

**`fun find(root: MindMapNode, id: String): MindMapNode? {`**

```text
── Baca ──────────────────────────────────────────────
```

**`fun allNodes(root: MindMapNode): List<MindMapNode> {`**

```text
Semua node, urutan DFS (induk dulu).
```

**`fun parentMap(root: MindMapNode): Map<String, String> {`**

```text
id anak → id induk (root tidak punya entri).
```

**`fun categoriesUsed(root: MindMapNode): List<String> =`**

```text
Kategori yang dipakai, urutan kemunculan (untuk legenda).
```

**`fun matchingIds(root: MindMapNode, category: String): Set<String> {`**

```text
id node berkategori [category] + semua leluhurnya (supaya jalur ke node itu tetap terang saat difilter).
```

**`fun defaultCollapsed(data: MindMapData): Set<String> {`**

```text
Peta sangat besar (> [COLLAPSE_THRESHOLD] node): ciutkan cabang di kedalaman ≥ 3 (spek: collapse/expand untuk materi
panjang). Tiga tingkat teratas (root, cabang, sub-cabang) tetap terlihat; yang lebih dalam dibuka lewat chevron "+N".
Peta yang lebih kecil tampil UTUH — dulu batasnya 45 node dan mulai dari kedalaman 2, sehingga peta menengah terlihat
"kurang rinci" padahal rinciannya hanya tersembunyi.
```

**`fun collapseAll(root: MindMapNode): Set<String> =`**

```text
Ciutkan semua node bercabang di bawah [root] kecuali [root] sendiri.
```

**`private fun mapNode(n: MindMapNode, id: String, f: (MindMapNode) -> MindMapNode): MindMapN`**

```text
── Ubah ──────────────────────────────────────────────
```

**`fun remove(data: MindMapData, id: String): MindMapData {`**

```text
Hapus node beserta seluruh turunannya (root tidak bisa dihapus). Link yang menunjuk node hilang ikut terbuang.
```

**`fun move(data: MindMapData, id: String, delta: Int): MindMapData {`**

```text
Geser node [delta] posisi di antara saudaranya (−1 = naik, +1 = turun).
```

**`fun cleanLabel(s: String): String = s.replace("**", "").replace(WHITESPACE_RUN, " ").trim(`**

```text
── Validasi ──────────────────────────────────────────
```

**`fun sanitize(data: MindMapData, mergeRepeats: Boolean = false): MindMapData {`**

```text
Pastikan data layak pakai, apa pun asalnya (AI, JSON tersimpan, edit manual): label dirapikan dan node
berlabel kosong dibuang, id dibuat unik, kategori dinormalkan, `ordered` hanya untuk node beranak ≥ 2,
node di kedalaman [MAX_DEPTH] menampung SELURUH turunannya sebagai anak langsung (jadi paling dalam MAX_DEPTH + 1; tidak ada yang dibuang), total node
dibatasi [MAX_NODES], dan link yang tidak valid (id hilang, ke diri sendiri, sudah terhubung lewat
hierarki, ganda) dibuang. Jumlah link TIDAK dibatasi di sini (lihat [aiLinkCap]). [mergeRepeats] — khusus data
impor — menggabungkan node yang hanya mengulang (lihat [mergeRepeatsDeep]).
```

**`return sanitizeStructure(base.copy(root = mergeRepeatsDeep(base.root)))`**

```text
Putaran kedua: invarian (ordered ≥ 2 anak, link valid, id unik) dihitung ulang setelah node digabung.
```

**`private fun mergeRepeatsDeep(n: MindMapNode): MindMapNode {`**

```text
Spek (cek REDUNDANCY & ARTIFICIAL DEPTH): node yang hanya mengulang node lain digabung. (a) anak berlabel SAMA dengan
induknya (Aset › Aset › Kas) → turunannya naik satu tingkat; (b) saudara berlabel sama → satu node, anaknya digabung.
Top-down supaya anak hasil gabungan ikut diperiksa di tingkatnya. Hanya untuk data impor (AI/parser).
```

**`fun aiLinkCap(nodeCount: Int): Int = maxOf(5, nodeCount / 3)`**

```text
Batas jumlah cross-link yang diterima dari AI (bukan dari edit manual — pengguna tidak dibatasi): spek meminta
cross-link hanya bila bermakna, jadi keluaran AI yang membludak dipangkas. Link manual tidak pernah dibuang diam-diam.
```

**`fun toPromptTree(data: MindMapData): Pair<String, Map<String, String>> {`**

```text
── AI "enrich" ───────────────────────────────────────
Teks pohon buat prompt: satu node per baris "n<i>: label [kategori]", indentasi 2 spasi per tingkat.
```

**`fun enrich(data: MindMapData, meta: MindMapEnrichment, idByShort: Map<String, String>): Mi`**

```text
Gabungkan hasil AI ke peta TANPA mengubah label/hierarki: kategori & hubungan hanya mengisi yang masih
kosong (hasil edit pengguna tidak ditimpa), `ordered` hanya bisa dinyalakan, cross-link ditambahkan.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MindMapParser.kt

**`object MindMapParser {`**

```text
Parser outline/markdown → pohon mind map TANPA AI (jalur offline: dari Ringkasan atau outline tempelan).
[DITULIS ULANG sesuai spek Mind Map] Dulu hasilnya dipaksa 3 tingkat (root → cabang → anak) dan semua level
yang lebih dalam diratakan jadi anak cabang terakhir, sehingga hierarki materi hilang. Sekarang hierarkinya
dipertahankan sedalam teksnya: judul `#`…`######` = tingkat 1…6, baris polos mengikuti indentasi, dan bullet
berada satu tingkat di bawah judul/baris induknya (bullet beranak bila diberi indentasi). Daftar bernomor
("1." / "1)") ditandai sebagai urutan (ordered), dan kategori hanya ditebak dari AWALAN label (lihat
MindMapCategories.infer) — tidak pernah dipaksa. Paragraf (kalimat tanpa indentasi tepat di bawah judul)
BUKAN node: spek menolak "mengubah paragraf menjadi daftar node", jadi kalimat itu disimpan sebagai
rincian (note) judulnya dan dibuka lewat detail node.
```

**`fun parseOutline(raw: String, fallbackRoot: String, forceRoot: Boolean = false): MindMapDa`**

```text
@param forceRoot true → root SELALU [fallbackRoot] (jalur Ringkasan: judul bab). false → kalau baris
pertama polos & tanpa indentasi, dipakai sebagai root.
@return null kalau tidak ada satu pun cabang yang bisa dibentuk.
```

**`val plainStack = ArrayList<Int>()`**

```text
tumpukan indentasi baris polos
```

**`val bulletStack = ArrayList<Int>()`**

```text
tumpukan indentasi bullet dalam satu blok
```

**`var lastDepth = 0`**

```text
tingkat item non-bullet terakhir
```

**`var afterHeading = false`**

```text
true bila item terakhir judul (atau paragraf rincian judul itu)
```

**`if (i == 0 && heading == null && !isBullet && introRegex.matches(line.trim())) continue`**

```text
Baris pembuka basa-basi ("Berikut ringkasannya:") bukan konsep.
```

**`private fun isSentence(text: String): Boolean =`**

```text
Kalimat/paragraf (bukan istilah singkat): berakhir tanda baca kalimat atau ≥ 9 kata.
```

**`.replace(WHITESPACE_RUN, " ")`**

```text
jaga-jaga ada \n/\r/tab nyelip di tengah teks
```

**`private fun bulletLevel(stack: MutableList<Int>, indent: Int): Int {`**

```text
Level bullet DALAM SATU BLOK: indentasi lebih dalam ≥ 2 spasi = anak bullet sebelumnya. Selisih < 2 spasi
dianggap sama (toleran terhadap indentasi tak rapi dari AI/ketikan manual).
```

**`private fun plainLevel(stack: MutableList<Int>, indent: Int): Int {`**

```text
Level baris polos dari indentasi relatif (indent-stack standar ala Python/YAML); level 0 = paling kiri.
Pop dulu semua level yang lebih dalam dari baris sekarang, BARU cek apakah indent ini pas dengan nenek
moyang yang tersisa atau level baru di bawahnya. (BUG LAMA yang sudah diperbaiki: indent "di antara"
dua level — mis. 3 spasi di antara 2 dan 4 — dulu me-reset seluruh stack dan hierarki ikut runtuh.)
```

## app/src/main/kotlin/com/ruangkerja/companion/util/MindMapSource.kt

**`internal object MindMapSource {`**

```text
Bahan baku mind map untuk AI. [BARU] Dulu AI hanya melihat RINGKASAN bab, sehingga peta tidak mungkin lebih rinci daripada
ringkasannya — padahal spek meminta mind map dibangun dari MATERI, bukan dari ringkasan materi. Sekarang AI menerima ringkasan
(sebagai kerangka) DAN materi sumber (sebagai rincian), dengan batas total supaya permintaan tidak membengkak di tier gratis
(±4 ribu token).
```

**`fun build(summary: String, materials: List<Pair<String, String>>, summaryCap: Int = 4000, `**

```text
@param materials pasangan (judul, isi) materi bab, urutan dipertahankan.
[UBAH, 21 Des — v2.2.145] Semua materi dipadatkan SEBAGAI SATU KOLAM oleh [MindMapCondenser] (tanpa AI): judul dan
kalimat pertama tiap paragraf dari SELURUH materi didahulukan, rincian menyusul sampai jatah habis. Sebelumnya tiap materi
dipotong di ekornya, sehingga materi panjang hanya terbaca bagian awalnya. Jatah total [totalCap] dipakai bersama:
ringkasan paling banyak [summaryCap], sisanya untuk materi (minimal [minMaterialsCap]). Materi yang sudah muat tidak diubah.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/NoteImages.kt

**`object NoteImages {`**

```text
[BARU, v2.2.165] Foto catatan disimpan sebagai berkas di filesDir/materi_images, dan isi catatan hanya menyimpan
alamatnya: ![keterangan](/…/materi_images/nama.jpg). Fungsi murni di sini mengenali alamat itu, supaya cadangan bisa
membawa berkasnya dan pemulihan bisa mengarahkan alamatnya ke folder di perangkat tujuan.
```

**`fun isSafeName(name: String): Boolean =`**

```text
Nama berkas yang aman dipakai sebagai nama di dalam folder foto (tanpa folder, tanpa "." di awal).
```

**`fun referencedNames(texts: Iterable<String>): Set<String> =`**

```text
Nama semua berkas foto yang dirujuk oleh teks-teks ini.
```

**`fun relocate(content: String, imagesDir: String): String = REF.replace(content) { m ->`**

```text
Mengganti folder pada setiap alamat foto dengan [imagesDir] (folder foto di perangkat ini). Nama berkas tetap.
```

**`fun nameIfImageLine(line: String): String? =`**

```text
Nama berkas bila [line] seluruhnya berupa satu foto catatan, selain itu null.
```

**`fun hidePaths(text: String): String = REF.replace(text, "[foto]")`**

```text
Teks dengan alamat foto yang terselip di tengah kalimat diganti "[foto]".
```

## app/src/main/kotlin/com/ruangkerja/companion/util/NotifyThrottle.kt

**`internal class NotifyThrottle(private val minIntervalMs: Long) {`**

```text
[BARU, 5 Des — audit fondasi data] Pembatas laju untuk pemberitahuan yang bisa datang bertubi-tubi, misalnya
kegagalan menulis saat simpan otomatis editor (tiap beberapa ratus milidetik). Murni (waktu dikirim dari luar)
sehingga dapat diuji tanpa Android.
```

**`fun shouldNotify(nowMs: Long): Boolean {`**

```text
`true` bila pemberitahuan boleh ditampilkan sekarang; panggilan yang diizinkan memulai jeda baru.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/StartupDiagnostics.kt

**`object StartupDiagnostics {`**

```text
[BARU, 26 Nov — app v2.2.60 "nyangkut di splash lalu ditendang keluar"] Pencatat diagnostik startup MINIMAL.
[DIUBAH, 13 Des — v2.2.129] Dulu menulis berkas `rkr-diagnostik-*.txt` ke folder Unduhan (lewat MediaStore). Berkas itu
DIHAPUS sepenuhnya: tidak ada lagi yang ditulis ke Unduhan. Sekarang:
1. Exception yang tak tertangani di thread mana pun → laporan disimpan di folder PRIVAT aplikasi (CrashReportStore),
lalu diteruskan ke handler bawaan (app tetap crash seperti biasa — ini hanya MENCATAT, tidak menelan error).
2. "Jaga main thread": bila komposisi pertama belum selesai dalam [HANG_MS], tumpukan pemanggilan main thread dicatat.
3. Pada peluncuran berikutnya, laporan yang tertunda dikirim ke Supabase milik pengembang (CrashReportUploader).
Seluruhnya mengikuti saklar "Laporan Galat Otomatis" (DiagnosticsPrefs; bawaan menyala). Bila dimatikan, tidak ada yang
dicatat atau dikirim, dan laporan tertunda dihapus. Yang dikirim hanya yang tertulis di CrashReport (tanpa pesan galat).
SEMUA jalur dibungkus try/catch: pencatat ini tidak boleh jadi penyebab crash baru.
```

**`private const val UPLOAD_DELAY_MS = 3000L`**

```text
Jeda sebelum mengunggah, supaya tidak berebut sumber daya dengan startup.
```

**`fun install(context: Context) {`**

```text
Dipanggil sedini mungkin di MainActivity.onCreate. Aman dipanggil berulang.
```

**`Thread({`**

```text
Kirim laporan dari peluncuran sebelumnya. Di thread sendiri, jadi startup tidak menunggu jaringan.
```

**`fun markFirstComposition() {`**

```text
Dipanggil dari LaunchedEffect pertama di setContent — artinya komposisi pertama selesai.
```

**`fun setReportingEnabled(context: Context, enabled: Boolean) {`**

```text
Dipakai saklar di Pengaturan. Dimatikan → laporan yang masih menunggu dikirim ikut dihapus.
```

**`fun sendTestReport(context: Context) {`**

```text
Hanya dipanggil dari tombol uji di build DEBUG (dialog "Contoh Laporan"): menyimpan satu laporan uji lalu langsung
mengirim antrean, supaya jalur kirim ke Supabase bisa dibuktikan tanpa menunggu crash sungguhan. Mengikuti saklar.
```

**`fun sampleReport(context: Context): CrashReport = CrashReport.sample(`**

```text
Laporan contoh untuk dialog "Contoh Laporan": data perangkat nyata, jejak karangan.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/TextCondenser.kt

**`internal object TextCondenser {`**

```text
[BARU, 22 Des — v2.2.147] Pemadat satu teks panjang untuk bahan baku prompt AI, TANPA AI (instan, tanpa kuota).
Masalah sebelumnya: Ringkasan mengirim seluruh materi tanpa batas (bab 55 ribu karakter ikut semuanya, server
menolak di atas 120 ribu dan model cadangan gratis sering gagal/terpotong), sedangkan Flashcard dan Bab dari teks
memotong ekor lewat take(n), jadi hanya bagian awal yang terbaca.
Sekarang teks yang melebihi jatah dipadatkan oleh MindMapCondenser (judul, kalimat pertama tiap paragraf, butir
daftar, dst., tersebar merata dari awal sampai akhir). Teks yang sudah muat TIDAK diubah sama sekali.
Fungsi murni (tanpa Android, tanpa jaringan) supaya mudah diuji.
```

**`return condensed.ifBlank { text.take(budget) }.let { if (it.length > budget) it.take(budge`**

```text
Jaring pengaman: bila pemadat tidak menghasilkan apa pun, jatuh ke pemotongan lama.
```

## app/src/main/kotlin/com/ruangkerja/companion/util/WorkspaceTasks.kt

**`fun tasksForWorkspace(tasks: List<Task>, workspaceId: String): List<Task> =`**

```text
[BARU, v2.2.149] Tugas milik satu Ruang Kerja untuk ditampilkan di layarnya: yang belum selesai lebih dulu, lalu
tenggat terdekat (format `yyyy-MM-dd`, yang tanpa tenggat paling belakang), lalu yang paling lama dibuat.
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/AccountDeletionController.kt

**`internal class AccountDeletionController(`**

```text
[BARU, 7 Des — v2.2.116, hapus akun] Penghapusan akun dari dalam aplikasi (syarat Google Play untuk aplikasi yang
punya pembuatan akun). Terpisah dari AccountSyncController supaya bisa diuji hanya dengan pengganti `CloudSync`.
Yang dilakukan: minta `CloudSync.deleteAccount()` (server menghapus akun dan seluruh datanya, lalu HP mereset catatan
sinkron dan keluar). Sukses -> [onDeleted] dipanggil sekali (AppViewModel memakainya untuk melupakan profil di HP dan
mengosongkan status sinkron). Gagal -> [error] berisi pesan, akun TIDAK berubah, pengguna boleh mencoba lagi.
Konfirmasi ke pengguna (ketik kata kunci) ada di layar; controller ini tidak menanyakannya lagi.
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/AccountSyncController.kt

**`internal class AccountSyncController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-8 setelah DraftSuggestionController,
TaskController, ScheduleController, MindMapController, FlashcardController, PreferencesController,
ExportController] Seluruh logic akun dan sinkronisasi cloud — status login (`currentUser`), login Google,
keluar, sinkron manual/otomatis-setelah-login, deteksi dan penyelesaian akun-berbeda
(`accountMismatchEmail`, `switchAccount`) — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar &
logic nol diubah). Perubahan mekanis saja: `viewModelScope` → parameter `scope`,
`getApplication<Application>()` → parameter `app` (satu tempat: `filesDir` untuk backup sebelum pindah akun).
`SyncManager` tadinya dibuat di AppViewModel tetapi HANYA dipakai blok ini, jadi sekarang diberikan
langsung ke controller (AppViewModel membuatnya saat membuat controller).
AppViewModel TETAP jadi pintu depan: semua nama publik lama dipertahankan sebagai delegasi,
jadi NOL layar/UI yang perlu diubah. Kelas ini `internal`; satu-satunya blok init (di bawah `currentUser`) hanya meluncurkan penyalin status login di thread latar.
```

**`private val auth: AuthSession,`**

```text
[UBAH, 4 Des — audit SOLID DIP, langkah 5] Sesi login lewat antarmuka, bukan object SupabaseAuthManager.
```

**`private val _currentUser = MutableStateFlow<AuthUser?>(null)`**

```text
Login opsional buat sinkronisasi/materi/tugas — jangan gate fitur-fitur itu di belakang
ini. [UBAH, 27 Okt] PENGECUALIAN: fitur AI bawaan (jalur ai-proxy, bukan BYOK) sekarang
WAJIB login — lihat komentar lengkap di SupabaseAuthManager.kt & CHANGELOG 27 Okt.
[UBAH, 2 Des — perbaikan startup] Dulu `= SupabaseAuthManager.currentUser`, yang menyentuh object itu LANGSUNG di
main thread saat AppViewModel dibuat; inisialisasinya membuat klien Supabase (Ktor, memuat kotlin-reflect) dan
membuat komposisi pertama macet >6 detik di HP yang lambat (rkr-diagnostik-20261201-235659.txt). Kini main thread
tidak menyentuh object itu sama sekali: status login disalin ke flow lokal oleh coroutine di Dispatchers.Default
(di sanalah object diinisialisasi). Nilai awal null sama dengan keadaan "belum login/masih Initializing" yang
memang sudah ada; selebihnya perilaku tidak berubah (login, sinkron, dan tunggu-status-setelah-login memakai flow ini).
```

**`/**`**

```text
[FIX] init block yang manggil restoreSession() udah nggak perlu lagi — currentUser di
SupabaseAuthManager sekarang otomatis "hidup" & up-to-date begitu object-nya kesentuh
(val currentUser di atas), nggak butuh trigger manual lagi.
```

**`suspend fun awaitUserThenSync() {`**

```text
[BARU, 8 Des — v2.2.118] Yang dilakukan sesudah login APA PUN berhasil (Google, email, Discord, Facebook): tunggu
`currentUser` terisi lalu sinkron otomatis. Penjelasan race condition ada di komentar di bawah (dulu bagian dari
signInWithGoogle; diangkat jadi fungsi sendiri supaya semua cara masuk memakai jalur yang sama).
```

**`withTimeoutOrNull(3000) { currentUser.filterNotNull().first() }`**

```text
[FIX race condition, lihat laporan William 18 Sep] `currentUser` di
SupabaseAuthManager diturunkan dari sessionStatus lewat .map{}.stateIn(scope
MILIK OBJECT ITU SENDIRI, bukan viewModelScope) — begitu login di atas selesai, butuh SATU siklus dispatch lagi
sebelum currentUser.value beneran pindah dari null ke AuthUser. Kalau syncNow() dipanggil TANPA nunggu itu, dia
langsung liat currentUser.value == null dan diam-diam return, TANPA sync ATAU error apa pun. Timeout 3 detik cuma
jaring pengaman; syncNow() sendiri tetap aman dipanggil sesudahnya.
```

**`fun clearSyncState() {`**

```text
[BARU, 7 Des — v2.2.116] Setelah akun dihapus: kosongkan status sinkron yang tersisa di layar.
```

**`private val _syncLoading = MutableStateFlow(false)`**

```text
[BARU, V2.0.1] Sinkronisasi cloud — SEPENUHNYA opsional, cuma aktif kalau user login.
Trigger: (1) otomatis sekali abis login sukses di atas, (2) manual lewat tombol "Sinkron
Sekarang" di SettingsScreen (AkunGroup). SENGAJA TIDAK auto-sync tiap app dibuka/kembali
ke foreground buat V1 ini — biar perilakunya predictable & gampang di-debug on-device dulu
(tinggal satu baris tambahan di init kalau nanti mau nambah trigger itu juga).
```

**`private val _accountMismatchEmail = MutableStateFlow<String?>(null)`**

```text
[BARU] Non-null berarti: akun yang lagi login BEDA dari akun yang terakhir disinkron di
HP ini (lihat SyncMeta.syncedAccountId). Nilainya email akun LAMA (buat ditampilin), atau
null kalau nggak tercatat sebelumnya. SettingsScreen nampilin peringatan + tombol "Pindah
ke Akun Ini" kalau ini non-null — TIDAK ADA push/pull yang jalan otomatis selama ini
belum diselesaikan (baik lewat auto-sync abis login maupun tombol "Sinkron" manual).
```

**`fun switchAccount() = scope.launch {`**

```text
Dipanggil user EKSPLISIT lewat tombol "Pindah ke Akun Ini" (setelah konfirmasi dialog di
Settings) — lihat SyncManager.switchAccountAndPullFresh buat urutan lengkap (backup dulu,
baru wipe, baru pull fresh).
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/AppViewModel.kt

**`// [BARU, 18 Okt — ekosistem draft ronde 3] Top-level (BUKAN nested di dalam class AppView`**

```text
[UBAH, 30 Nov — audit SOLID DIP] `AppJson` pindah ke util/AppJson.kt (satu konfigurasi Json untuk seluruh app).
```

**`data class NewChapterPrompt(`**

```text
[BARU, 18 Okt — ekosistem draft ronde 3] Top-level (BUKAN nested di dalam class AppViewModel)
supaya bisa diimport & dipakai langsung dari WorkspaceListScreen.kt buat render dialog
konfirmasi nama Bab baru — lihat AppViewModel.newChapterPrompt/confirmNewChapterName().
```

**`class AppViewModel(app: Application) : AndroidViewModel(app) {`**

```text
[UBAH, 29 Nov] @OptIn(ExperimentalCoroutinesApi) dihapus dari kelas ini: flatMapLatest terakhir (chatThreads/chat)
pindah ke DiskusiController.kt, yang punya OptIn sendiri (sama seperti ChapterController dan MaterialController).
```

**`private val container: AppContainer = (app as? RkrApplication)?.container ?: AppContainer(`**

```text
[UBAH, 4 Des — audit SOLID DIP, langkah 8] Objek konkret (penyimpanan, repository, sesi login, AI, pengambil isi web,
sinkronisasi) tidak lagi dibuat di sini; diambil dari AppContainer milik RkrApplication. `as?` + cadangan
`AppContainer(app)` menjaga ViewModel tetap bisa dibuat bila Application bukan RkrApplication.
```

**`private val draftSuggestions = DraftSuggestionController(repo, repo, repo, repo, repo, vie`**

```text
[BARU, 27 Nov — pilot audit SOLID] Controller ekosistem draft; WAJIB di atas semua properti yang
mengambil StateFlow-nya (draftMatch dst) — lihat catatan urutan inisialisasi di CHANGELOG v2.2.63.
```

**`private val taskController = TaskController(repo, viewModelScope, app)`**

```text
[BARU, 28 Nov — audit SOLID, domain Tugas] Controller Tugas; WAJIB di atas properti yang mengambil
StateFlow-nya (tasks, taskError di bagian "Tasks" bawah) — urutan inisialisasi Kotlin, lihat v2.2.63.
```

**`private val scheduleController = ScheduleController(repo, viewModelScope)`**

```text
[BARU, 29 Nov — audit SOLID, domain Jadwal] Controller Jadwal; WAJIB di atas `scheduleEntries` (bagian
"ScheduleEntry" bawah) — urutan inisialisasi Kotlin, lihat v2.2.63.
```

**`private val preferencesController = PreferencesController(prefs, app)`**

```text
[BARU, 29 Nov — audit SOLID, domain Preferensi] Controller preferensi (tema/aksen/bahasa/layout/saklar
notifikasi); WAJIB SETELAH `prefs` dan SEBELUM properti delegasinya (bagian "Theme & Accent" bawah).
```

**`private val exportController = ExportController(repo, repo, repo, repo, repo, repo, app)`**

```text
[BARU, 29 Nov — audit SOLID, domain Ekspor/Backup] Controller ekspor/restore/laporan; tanpa state, jadi
urutan deklarasi tidak kritis, tetap ditaruh di sini bersama controller lain.
```

**`private val accountSyncController = AccountSyncController(container.cloudSync, container.a`**

```text
[BARU, 29 Nov — audit SOLID, domain Akun & Sinkronisasi] Controller akun + sinkronisasi cloud; WAJIB di atas
properti delegasinya (bagian "Akun & Sinkronisasi" bawah) — urutan inisialisasi Kotlin, lihat v2.2.63.
```

**`private val profileController = ProfileController(`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Profil (nama tampilan, foto); DI BAWAH accountSyncController karena
mengikuti `currentUser`-nya, dan DI ATAS properti delegasinya serta diskusiController (urutan inisialisasi Kotlin).
```

**`private val loginController = LoginController(`**

```text
[BARU, 8 Des — v2.2.118, login baru] Email + kata sandi, Discord, Facebook. Sinkron otomatis sesudah masuk memakai jalur
yang sama dengan login Google (AccountSyncController.awaitUserThenSync).
```

**`afterSignIn = { accountSyncController.awaitUserThenSync() }`**

```text
Argumen bernama (bukan trailing lambda): lambda di ujung akan terikat ke parameter terakhir `socialWaitMillis` (Long).
```

**`private val accountDeletionController = AccountDeletionController(viewModelScope, containe`**

```text
[BARU, 7 Des — v2.2.116, hapus akun] DI BAWAH profileController (memakainya saat berhasil menghapus).
```

**`private val chapterController = ChapterController(repo, repo, repo, viewModelScope)`**

```text
[BARU, 29 Nov — audit SOLID, domain Pencarian/Ruang Kerja/Editor Materi/Pembuatan Bab AI/Bab] Controller
berikut WAJIB di atas properti delegasinya. Ruang Kerja dan Pembuatan Bab AI memakai ChapterController
(copyChapterDeep, insertChaptersBulk) — dulu lewat lambda, diganti 29 Nov saat Bab dipecah.
[BARU, 29 Nov — domain Bab (daftar)] chapterController DI ATAS workspace/generation: keduanya memakainya.
```

**`private val chapterDetail = ChapterDetailController(repo, repo, viewModelScope, ai)`**

```text
[BARU, 29 Nov — audit SOLID, domain Detail Bab/Materi/Ringkasan AI] chapterDetail DI ATAS materialController
(memberinya StateFlow bab aktif) dan di atas alias `_chId` (bagian "Chapter detail" bawah).
```

**`private val webExtractor = container.webExtractor`**

```text
[BARU, 29 Nov — audit SOLID langkah 3] Pengambil isi halaman web (Jina Reader) di balik interface; API key
Jina dibaca TIAP permintaan dan hanya dipakai kalau Fitur Lanjutan aktif (sama seperti key AI pribadi).
[UBAH, 4 Des] Kini dibuat oleh AppContainer.
```

**`val currentUser: StateFlow<AuthUser?> = accountSyncController.currentUser`**

```text
── Akun & Sinkronisasi (opsional, V2.0.1) ─────────────
[PECAH, 29 Nov — audit SOLID, domain Akun & Sinkronisasi] Login Google, keluar, sinkronisasi cloud, dan
pindah akun pindah ke AccountSyncController.kt; di sini tinggal delegasi dengan nama publik yang sama
(UI tidak berubah). `SyncManager` kini dibuat oleh controller (hanya dipakai di sini).
```

**`val loginLoading: StateFlow<Boolean> = loginController.loading`**

```text
[BARU, 8 Des — v2.2.118, login baru]
```

**`fun syncNow() { accountSyncController.syncNow(); profileController.refresh() }`**

```text
[UBAH, 6 Des — v2.2.111] Sinkron juga menyegarkan profil (nama yang diubah di perangkat lain ikut masuk).
```

**`fun switchAccount() = accountSyncController.switchAccount().also { job ->`**

```text
[UBAH, 11 Des — v2.2.124, laporan William: kartu "Lanjutkan" akun lama masih menyangkut setelah ganti akun] Sesudah
pindah akun selesai (berhasil maupun gagal), data lokal sudah diganti, tapi StateFlow di memori (kartu "Lanjutkan",
pop-up saran draf, state bab terbuka) masih memegang objek akun LAMA sampai aplikasi dimulai ulang. Di sini semuanya
dibersihkan lewat resetStateBoundToAccount(). Pembungkus ini menjaga tipe kembalian (Job) tetap sama.
```

**`val accountDeleting: StateFlow<Boolean> = accountDeletionController.deleting`**

```text
[BARU, 7 Des — v2.2.116] Hapus akun (server + catatan sinkron + keluar); data lokal HP tetap.
```

**`val profile: StateFlow<UserProfile?> = profileController.profile`**

```text
── Profil (nama tampilan dan foto) ─────────────────────
```

**`val greetingName: StateFlow<String?> = profileController.greetingName`**

```text
Nama depan untuk sapaan di Beranda; null bila belum masuk.
```

**`val themeMode: StateFlow<ThemeMode> = preferencesController.themeMode`**

```text
── Theme & Accent, Bahasa, Layout ───────────────────────
[PECAH, 29 Nov — audit SOLID, domain Preferensi] State + penyimpanan SharedPreferences untuk tema, aksen,
bahasa, layout grid/daftar, dan tiga saklar notifikasi pindah ke PreferencesController.kt; di sini tinggal
delegasi dengan nama publik yang sama (UI tidak berubah). `preferencesController` dideklarasikan di
bagian atas kelas (urutan inisialisasi Kotlin, lihat v2.2.63).
```

**`fun search(query: String): List<SearchResult> = searchController.search(query)`**

```text
── Search universal: workspace, bab, materi sekaligus ──────
[PECAH, 29 Nov — audit SOLID, domain Pencarian] Logic pencarian pindah ke SearchController.kt (beserta
`SearchResult`, kini top-level di paket viewmodel); di sini tinggal delegasi dengan nama publik yang sama.
```

**`val quietHoursEnabled: StateFlow<Boolean> = preferencesController.quietHoursEnabled`**

```text
── Notifikasi: Jam Tenang & Pengingat Harian (logic di PreferencesController.kt) ──────────
```

**`private fun markStudiedToday() {`**

```text
Ditandai tiap kali user buka sebuah bab — dipakai DailyReminderReceiver buat tau
apakah user "udah belajar hari ini" (biar nggak notif kalau udah aktif).
```

**`suspend fun buildExportFile(): java.io.File = exportController.buildExportFile()`**

```text
── Ekspor Data ─────────────────────────────────────────
[PECAH, 29 Nov — audit SOLID, domain Ekspor/Backup] Kelima fungsi ekspor/restore/laporan (ekspor semua data +
restore dari zip, ekspor satu Ruang Kerja, laporan belajar PDF satu Ruang Kerja, ekspor satu Bab) dan
tiga data class bundel-nya pindah ke ExportController.kt; di sini tinggal delegasi dengan nama publik
yang sama (UI tidak berubah). Tadinya tersebar di empat bagian file ini (Ekspor Data, Workspaces,
Laporan Belajar, Chapters).
```

**`private val _showCreateDraft = MutableStateFlow(false)`**

```text
[FIX, 22 Sep — laporan William] Dulu ada isDrawerOpen di sini, dipakai RuangKerjaApp
buat nyembunyiin bottom nav bar Beranda selama drawer side-nya kebuka — soalnya dulu
drawer cuma ngebungkus konten NavHost, bukan Scaffold paling luar yang punya bottom
bar itu sendiri. Nyembunyiin/nampilin bottomBar ternyata JUSTRU sumber bug "digeser ke
bawah, animasinya berantakan" yang dilaporin William: toggle bottomBar bikin Scaffold
paling luar ngitung ulang padding-nya SAAT ITU JUGA (bertabrakan sama animasi slide
drawer). Sekarang ModalNavigationDrawer-nya dipindah ke RuangKerjaApp, ngebungkus
Scaffold paling luar (bottomBar ikut ke-scrim, gak pernah di-toggle lagi) — isDrawerOpen
gak kepake lagi, dihapus total.
showCreateDraft & draftEditTarget pindah ke sini (dari local state WorkspaceListScreen)
karena sekarang dipicu dari 2 tempat beda file: FAB + popup saran ekosistem draft (masih
di WorkspaceListScreen.kt) DAN side drawer (sekarang di RuangKerjaApp/MainActivity.kt) —
keduanya harus nyetel state yang sama biar DraftEditorOverlay-nya (tetap di-render di
WorkspaceListScreen) kebuka.
```

**`val isReady = repo.isReady().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),`**

```text
── Workspaces ────────────────────────────────────────
```

**`val storageWriteFailures: Flow<WriteFailure> = repo.writeFailures`**

```text
[BARU, 5 Des — audit fondasi data] Kegagalan menulis data ke HP; ditampilkan sebagai pesan oleh MainActivity.
```

**`val suggestionHistory = repo.suggestions().stateIn(viewModelScope, SharingStarted.WhileSub`**

```text
[BARU, Fase 2 ekosistem draft] Riwayat buat layar Notification Center.
```

**`fun upsertDraft(d: Draft) = viewModelScope.launch { repo.upsertDraft(d) }`**

```text
[BARU] Dipakai DraftEditorOverlay buat autosave — satu pintu, gak peduli draft baru atau
lama (lihat catatan lengkap di AppRepository.upsertDraft()). Menggantikan addDraft() &
updateDraft() lama yang sekarang gak kepake lagi dari UI manapun.
```

**`val draftMatch: StateFlow<Pair<Draft, DraftMatch>?> = draftSuggestions.draftMatch`**

```text
── Ekosistem draft (saran pindah draft → workspace, pemilih bab, pindah manual, dialog nama bab) ──
[DIPINDAH, 27 Nov — PILOT audit SOLID Kelompok C #10] SELURUH logic-nya sekarang ada di
DraftSuggestionController.kt (dipotong-tempel apa adanya, termasuk semua komentar sejarahnya).
Di sini tinggal delegasi satu-baris dengan nama publik YANG SAMA PERSIS, jadi layar/UI nol berubah.
`draftSuggestions` dideklarasikan di bagian atas kelas (sebelum properti di bawah ini yang
memakainya — urutan inisialisasi Kotlin, lihat CHANGELOG v2.2.63).
```

**`// [PECAH, 29 Nov — audit SOLID, domain Ruang Kerja] Tambah/ubah/hapus/pin/duplikat Ruang `**

```text
[DIPINDAH, 27 Nov] Blok init{} "cek draft dormant + pulihin kartu Lanjutkan" dulu ada DI SINI;
sekarang dipindah ke AKHIR kelas (lihat bagian paling bawah file). Alasan: di Kotlin, init{}
jalan berurutan dengan inisialisasi properti — properti yang dideklarasikan SETELAH init{}
masih NULL kalau coroutine di dalamnya jalan langsung (Dispatchers.Main.immediate + data
sudah siap = tanpa suspend). Itu penyebab crash NPE di resolveLastChapterCard (_lastChapterCard
dideklarasikan jauh di bawah) — lihat CHANGELOG v2.2.63.
```

**`fun deleteWorkspace(id: String) = workspaceController.deleteWorkspace(id)`**

```text
[PECAH, 29 Nov — audit SOLID, domain Ruang Kerja] Tambah/ubah/hapus/pin/duplikat Ruang Kerja pindah ke
WorkspaceController.kt; di sini tinggal delegasi dengan nama publik yang sama. Penyalinan bab
(`copyChapterDeep`, milik ChapterController) dipanggil lewat ChapterController.
```

**`// [PECAH, 29 Nov] buildWorkspaceReportPdf (Laporan Belajar PDF) pindah ke ExportControlle`**

```text
[PECAH, 29 Nov] buildWorkspaceExportFile + WorkspaceExportBundle pindah ke ExportController.kt (delegasinya ada di bagian "Ekspor Data" di atas).
```

**`// ── Chapters ──────────────────────────────────────────`**

```text
[PECAH, 29 Nov] buildWorkspaceReportPdf (Laporan Belajar PDF) pindah ke ExportController.kt (delegasinya ada di bagian "Ekspor Data" di atas).
```

**`fun selectWorkspace(id: String) = chapterController.selectWorkspace(id)`**

```text
── Chapters ──────────────────────────────────────────
[PECAH, 29 Nov — audit SOLID, domain Bab (daftar)] Pilih Ruang Kerja, daftar `chapters`, tambah/hapus/ubah/
pindah/duplikat bab, tambah bab massal, dan penyalinan bab (`copyChapterDeep`, `insertChaptersBulk`)
pindah ke ChapterController.kt; di sini tinggal delegasi dengan nama publik yang sama (UI tidak berubah).
```

**`// ── Chapter detail ────────────────────────────────────`**

```text
[PECAH, 29 Nov] buildChapterExportFile + ChapterExportBundle pindah ke ExportController.kt (delegasinya ada di bagian "Ekspor Data" di atas).
```

**`private val _chId: StateFlow<String?> = chapterDetail.chapterId`**

```text
── Chapter detail ────────────────────────────────────
[PECAH, 29 Nov — audit SOLID, domain Detail Bab/Materi/Ringkasan AI] Bab yang sedang dibuka pindah ke
ChapterDetailController.kt; materi (CRUD, impor URL, RAG reindex, aksi AI di editor) ke MaterialController.kt.
Di sini tinggal delegasi dengan nama publik yang sama (UI tidak berubah) dan dua fungsi koordinator lintas
domain: selectChapter() dan clearTransientState().
`_chId` dipertahankan sebagai alias read-only supaya "AI: Diskusi" (chatThreads) tidak perlu disentuh.
Urutan: alias ini WAJIB SETELAH deklarasi `chapterDetail` (atas) — urutan inisialisasi Kotlin, lihat v2.2.63.
```

**`private val mindMapController = MindMapController(repo, repo, viewModelScope, ai) { _chId.`**

```text
[BARU, 29 Nov — audit SOLID, domain Mind Map] Controller Mind Map; WAJIB SETELAH `_chId` (dipakai lewat
lambda) dan SEBELUM properti `mindMap*` di bagian "Mind Map" bawah (mengambil StateFlow-nya) — urutan
inisialisasi Kotlin, lihat v2.2.63.
```

**`private val flashcardController = FlashcardController(repo, viewModelScope, ai) { _chId.va`**

```text
[BARU, 29 Nov — audit SOLID, domain Flashcard] Controller Flashcard; aturan urutan sama seperti di atas.
```

**`private val diskusiController = DiskusiController(repo, repo, viewModelScope, ai, ai, _chI`**

```text
[BARU, 29 Nov — audit SOLID, domain Diskusi] Controller Diskusi; WAJIB SETELAH `_chId` (bab aktif dioper
ke konstruktor) dan SEBELUM properti `chatThreads`/`chat` dst di bagian "AI: Diskusi" bawah (mengambil
StateFlow-nya) — urutan inisialisasi Kotlin, lihat v2.2.63.
```

**`chapterDetail.open(id)`**

```text
[FIX] Laporan William: kerasa delay/gak stabil pas pindah halaman ke Bab. Akar
masalahnya BUKAN animasi NavHost — _chapter cuma ke-update DI DALAM
viewModelScope.launch di bawah, sementara ChapterDetailScreen mulai render DULUAN
begitu transisi NavHost kelar (baca _chapter.value lewat collectAsStateWithLifecycle
apa adanya). Kalau sebelumnya lagi buka Bab lain, _chapter.value MASIH nyimpen Bab
SEBELUMNYA sampe coroutine ini kelar — bukan cuma lambat, tapi SEMPET nampilin konten
Bab yang SALAH sekilas sebelum lompat ke Bab yang benar. Dikosongin SINKRON di sini
(sebelum launch), HANYA kalau emang ganti ke Bab lain (bukan re-select Bab yang
sama) — ChapterDetailScreen jatuh ke jalur spinner yang udah ada (ch == null), bukan
nampilin data basi.
```

**`prefs.edit().putString("last_chapter_id", id).apply()`**

```text
[BARU, 16 Nov — kartu "Lanjutkan"/akses-cepat "AI" di Beranda] selectChapter() ini
SATU-SATUNYA titik "user membuka sebuah bab" di seluruh app — sama alasannya kayak
markStudiedToday() di atas (pola persisted-pref sama persis), jadi dicatat di sini
juga. _lastChapterCard.value di-update di bawah, DI DALAM launch yang sama yang udah
resolve `ch` — sengaja TIDAK manggil resolveLastChapterCard(id) terpisah di sini biar
gak ada dua pemanggilan repo.chapter(id) yang redundan buat kejadian yang sama.
```

**`diskusiController.openLatestThread(id)`**

```text
[BARU, 13 Nov — permintaan William: histori Diskusi "kayak ai chat pada umumnya"]
Buka ulang percakapan TERAKHIR bab ini (kalau ada), bukan selalu kosong — biar
user lanjut dari mana berhenti. null (belum ada thread sama sekali di bab ini)
dibiarkan null — sendChat() yang nanti bikin thread baru begitu pesan pertama
dikirim (lazy-create, lihat catatan di sana).
```

**`try {`**

```text
[HOTFIX, 17 Nov] Dibungkus try/catch — kegagalan di sini (kartu "Lanjutkan") TIDAK
boleh ikut gagalin pengisian _chapter/_mindMap/_cards/_activeThreadId di atas, yang
SEMUANYA sudah berhasil dihitung duluan di coroutine yang sama sebelum baris ini.
```

**`} catch (e: Exception) {`**

```text
non-fatal, kartu "Lanjutkan" sekadar gak ke-update
```

**`diskusiController.resetActiveThread()`**

```text
[UBAH, 13 Nov] _chat (flat in-memory list) diganti _activeThreadId — lihat bagian
"AI: Diskusi" di bawah. Dikosongin SINKRON di sini (sebelum selectChapter() yang
menyusul resolve thread TERAKHIR bab baru secara async) — alasan SAMA PERSIS dengan
_chapter di atas: biar nggak sempat nampilin sekilas riwayat chat bab SEBELUMNYA.
```

**`suspend fun runTextAction(action: String, text: String): String? = materialController.runT`**

```text
Dipakai NotebookEditor buat aksi AI di teks terpilih. Lihat catatan [FIX] di MaterialController.runTextAction.
```

**`fun addMaterial(chId: String, content: String, title: String = "") = materialController.ad`**

```text
Materi: logic lengkap (termasuk catatan [FIX]/[DIUBAH]/[KOREKSI] lama) ada di MaterialController.kt.
```

**`val editorTarget: StateFlow<EditorTarget?> = editorController.editorTarget`**

```text
── Editor Materi ─────────────────────────────────────────
[PECAH, 29 Nov — audit SOLID, domain Editor Materi] State target editor (`EditorTarget`, kini top-level)
pindah ke EditorController.kt beserta catatan panjang kenapa editor jadi destinasi navigasi.
`saveSummary` ikut ChapterDetailController (memanggil refreshChapter() milik bab aktif).
```

**`val sumState: StateFlow<AiState> = chapterDetail.sumState`**

```text
── AI: Ringkasan ─────────────────────────────────────
[PECAH, 29 Nov] State & logic ringkasan AI pindah ke ChapterDetailController.kt.
```

**`val chatThreads: StateFlow<List<ChatThread>> = diskusiController.chatThreads`**

```text
── AI: Diskusi ───────────────────────────────────────
[PECAH, 29 Nov — audit SOLID, domain Diskusi] Percakapan per bab, kirim pesan dengan streaming + checkpoint,
pembatalan, level thinking, dan retrieval RAG pindah ke DiskusiController.kt (beserta catatan sejarah
13-15 Nov di sana); di sini tinggal delegasi dengan nama publik yang sama (UI tidak berubah).
`diskusiController` dideklarasikan di dekat `_chId` (atas, bagian Chapter detail) — urutan inisialisasi
Kotlin, lihat v2.2.63. `selectChapter()`/`clearTransientState()` tetap di sini sebagai koordinator.
```

**`val mindMap: StateFlow<MindMapData?> = mindMapController.mindMap`**

```text
── Mind Map ──────────────────────────────────────────
[PECAH, 29 Nov — audit SOLID, domain Mind Map] State + logic dipindah ke MindMapController.kt; di sini
tinggal delegasi dengan nama publik yang sama (UI tidak berubah). `mindMapController` dideklarasikan
di dekat `_chId` (atas, bagian Chapter detail) — urutan inisialisasi Kotlin, lihat v2.2.63.
```

**`fun addMindMapNode(parentId: String, label: String, category: String = "") = mindMapContro`**

```text
── Edit manual (berbasis id; root = node berinduk-kosong, tidak bisa dihapus) ──
```

**`val flashcards: StateFlow<List<Flashcard>> = flashcardController.flashcards`**

```text
── Flashcard ─────────────────────────────────────────
[PECAH, 29 Nov — audit SOLID, domain Flashcard] State + logic dipindah ke FlashcardController.kt; di sini
tinggal delegasi dengan nama publik yang sama (UI tidak berubah). `flashcardController` dideklarasikan
di dekat `_chId` (atas, bagian Chapter detail) — urutan inisialisasi Kotlin, lihat v2.2.63.
```

**`val chapterGenLoading: StateFlow<Boolean> = chapterGenerationController.chapterGenLoading`**

```text
── AI: Pembuatan Bab (topik atau scan) ────────────────
[PECAH, 29 Nov — audit SOLID, domain Pembuatan Bab AI] Logic pembuatan bab dari topik/pindaian pindah ke
ChapterGenerationController.kt; di sini tinggal delegasi dengan nama publik yang sama. Penyisipan bab
(`insertChaptersBulk`) dilakukan lewat ChapterController.
```

**`val tasks: StateFlow<List<Task>> = taskController.tasks`**

```text
── Tasks ─────────────────────────────────────────────
[DIPINDAH, 28 Nov — audit SOLID Kelompok C #10, domain ke-2] SELURUH logic Tugas (termasuk
catatan hubungan DeviceCalendarService / GoogleCalendarService / NotificationHelper) sekarang
ada di TaskController.kt (dipotong-tempel apa adanya, termasuk semua komentar sejarahnya).
Di sini tinggal delegasi satu-baris dengan nama publik YANG SAMA PERSIS, jadi layar/UI nol
berubah. `taskController` dideklarasikan di bagian atas kelas (urutan inisialisasi Kotlin,
lihat CHANGELOG v2.2.63).
```

**`val scheduleEntries: StateFlow<List<ScheduleEntry>> = scheduleController.scheduleEntries`**

```text
── ScheduleEntry — "Jadwal Hari Ini" di Beranda (BARU, 16 Nov — redesain Beranda, lihat
Entities.kt/AppRepository.kt buat alasan lengkap kenapa entity ini lokal-only) ──────────
[PECAH, 29 Nov — audit SOLID, domain Jadwal] Logic-nya pindah ke ScheduleController.kt; di sini
tinggal delegasi satu-baris dengan nama publik yang sama (UI tidak berubah). `scheduleController`
dideklarasikan di bagian atas kelas (urutan inisialisasi Kotlin, lihat v2.2.63).
```

**`private val _lastChapterCard = MutableStateFlow<Pair<Chapter, Workspace>?>(null)`**

```text
── "Lanjutkan" (kartu Beranda) & akses-cepat "AI" — bab TERAKHIR dibuka (BARU, 16 Nov) ──
key "last_chapter_id" ditulis di SATU titik: selectChapter() di atas. StateFlow di sini
CUMA buat Beranda nampilin kartunya — bukan sumber kebenaran (itu tetap SharedPreferences
+ _chapter/_chId yang udah ada), jadi aman kalau null (belum pernah buka bab apa pun, atau
bab/workspace-nya udah kehapus sejak terakhir dibuka — gak crash, kartunya cuma gak nongol).
```

**`viewModelScope.launch {`**

```text
[HOTFIX, 17 Nov] Ini fungsi yang paling DICURIGAI jadi sumber force-close William —
dipanggil dari init{} tiap app baru nyala, dan untuk user yang SEBELUMNYA udah pernah
buka bab (kayak William, yang udah punya data asli), "last_chapter_id" di SharedPreferences
udah KEISI dari pemakaian lama → fungsi ini LANGSUNG jalan penuh di awal startup, bukan
cuma kondisi kosong/baru-install. Dibungkus try/catch biar kalau ADA apa pun yang gagal
di sini (repo.chapter, repo.allWorkspacesOnce, atau apa pun), app TETAP bisa kebuka —
paling buruk kartu "Lanjutkan" gak nongol, bukan seluruh app force-close.
```

**`private fun resetStateBoundToAccount() {`**

```text
[BARU, 11 Des — v2.2.124] Bersihkan state memori yang terikat ke data akun sebelumnya (dipanggil sesudah pindah akun).
Kartu "Lanjutkan" dikosongkan dan id bab terakhirnya dibuang dari SharedPreferences: seluruh data lokal akun lama sudah
dihapus saat pindah akun, jadi id itu pasti tidak berlaku lagi. Kartu muncul lagi begitu pengguna membuka sebuah bab.
```

**`val allChapters = repo.allChaptersFlow().stateIn(viewModelScope, SharingStarted.WhileSubsc`**

```text
── Fitur "Favorit" (BARU, 18 Nov — redesain Beranda tahap 2) ────────────────────────────
Lintas-jenis (Workspace/Chapter/Material/Task/Draft) — field `favorited` ditambah di
masing-masing entity (Entities.kt). Layar Favorit sendiri yang filter `.favorited` dari
flow GLOBAL di bawah (bukan AppViewModel yang expose list ter-filter) — lebih simpel &
nggak nambah StateFlow lagi tiap butuh kombinasi filter baru.
`allChapters`/`allMaterials` BARU di sini — sebelum ini AppViewModel cuma expose
`chapters`/`materials` yang KE-SCOPE ke workspace/bab yang lagi dibuka (_wsId/_chId), bukan
semua. Favorit & "Materi Terbaru" di Beranda butuh versi global, makanya ditambah baru,
bukan reuse yang lama (biar nggak ganggu perilaku `chapters`/`materials` yang udah ada).
```

**`fun toggleFavoriteWorkspace(w: Workspace) = viewModelScope.launch { repo.insertWorkspace(w`**

```text
Workspace SENGAJA pakai insertWorkspace (bukan "updateWorkspace" — fungsi itu TIDAK ADA,
insertWorkspace di LocalStorage sudah upsert-by-id, lihat AppRepository.kt).
```

**`init {`**

```text
[DIPINDAH KE SINI, 27 Nov — FIX force-close saat startup] SENGAJA init{} DI PALING BAWAH
KELAS: semua properti (termasuk _lastChapterCard, _draftMatch, dst) sudah terinisialisasi
sebelum blok ini jalan. JANGAN taruh deklarasi properti baru di bawah blok ini, dan jangan
pindahkan init{} ini ke atas lagi.
[BARU, 17 Okt — masukan William: pop-up/notifikasi jangan instan] Sekali per app dibuka
(ViewModel baru, bukan tiap balik ke Beranda — ViewModel-nya nempel sepanjang hidup
Activity), nunggu data inti kebaca (repo.isReady()) terus cek draft mana yang udah
"didiemin" cukup lama buat akhirnya ditunjukin — lihat checkDormantMatches() di bawah.
```

**`viewModelScope.launch {`**

```text
[BARU, 11 Des — v2.2.124] Kartu "Lanjutkan" menyimpan salinan Bab dan Ruang Kerja di memori. Tarikan sinkron bisa
menghapus atau mengganti keduanya (mis. dihapus di HP lain), jadi dihitung ulang setiap sinkron selesai
(syncLoading turun dari true ke false). Murah dan idempoten; mencakup sinkron manual, otomatis sesudah login, dan pindah akun.
```

**`try { resolveLastChapterCard(prefs.getString("last_chapter_id", null)) } catch (e: Excepti`**

```text
non-fatal
```

**`try {`**

```text
[BARU, 16 Nov — kartu "Lanjutkan"/akses-cepat "AI" di Beranda] Pulihin bab terakhir
dibuka dari SharedPreferences pas app baru nyala (lihat resolveLastChapterCard &
catatan "last_chapter_id" di dekat selectChapter()).
[HOTFIX, 17 Nov] try/catch tambahan di titik panggil ini juga (bukan cuma di DALAM
resolveLastChapterCard) — jaga-jaga kalau prefs.getString() sendiri yang bermasalah,
bukan isi fungsinya.
[DIPINDAH, 27 Nov] Sekarang dijalankan DULUAN, sebelum urusan draft di bawah: dua
langkah draft itu nunggu heavyJob (awaitFullyReady) dan kartu "Lanjutkan" cuma butuh
data inti, jadi gak perlu ikut nunggu.
```

**`} catch (e: Exception) {`**

```text
non-fatal, kartu "Lanjutkan" sekadar gak ke-isi
```

**`try {`**

```text
[BARU, 27 Nov — isu "draft lama tidak terdeteksi"] Pindai draft yang belum pernah
diproses DULU (bikin entri PENDING), baru checkDormantMatches() yang memutuskan
mana yang sudah cukup lama didiemin buat dimunculin. try/catch: kegagalan di sini
(mis. file suggestions.json bermasalah) gak boleh bikin crash di viewModelScope.
```

**`} catch (e: Exception) {`**

```text
non-fatal, draft lama sekadar belum dipindai kali ini
```

**`} catch (e: Exception) {`**

```text
non-fatal
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/ChapterController.kt

**`@OptIn(ExperimentalCoroutinesApi::class)`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] Logic daftar Bab dalam satu Ruang Kerja — Ruang Kerja yang
sedang dipilih (`selectWorkspace`), daftar `chapters`, tambah, hapus, ubah info, pindah ke Ruang Kerja
lain, duplikat, tambah massal, serta dua fungsi `suspend` yang dipakai controller lain (`insertChaptersBulk`
→ ChapterGenerationController; `copyChapterDeep` → WorkspaceController) — DIPOTONG-TEMPEL apa adanya dari
AppViewModel.kt (komentar & logic nol diubah). Perubahan mekanis: `viewModelScope` → parameter `scope`;
`insertChaptersBulk` dan `copyChapterDeep` dari `private` jadi publik di dalam kelas `internal` ini
(sebelumnya diberikan ke controller lain lewat lambda).
`@OptIn(ExperimentalCoroutinesApi)` dibawa pindah karena `chapters` memakai flatMapLatest. Urutan
`_wsId` sebelum `chapters` dipertahankan (init-order, lihat v2.2.63). `_wsId` hanya dipakai di sini.
SENGAJA tetap di AppViewModel: `buildChapterExportFile` (sudah di ExportController). Chapter detail kini
di ChapterDetailController/MaterialController (29 Nov, v2.2.80); `selectChapter` jadi koordinator di AppViewModel.
Kelas ini `internal`, TANPA blok init.
```

**`suspend fun ensureDefaultChapter(wsId: String): String {`**

```text
Penampung catatan yang ditaruh langsung di Workspace (lihat RootNotes.kt); dibuat saat pertama dipakai.
```

**`val count = chapterStore.chapterCount(wsId)`**

```text
juga menunggu data lokal selesai dimuat
```

**`suspend fun insertChaptersBulk(wsId: String, items: List<Pair<String, String>>) {`**

```text
Inti insert banyak bab sekaligus, orderIndex dihitung SEKALI di awal lalu naik manual
per item — bukan query ulang tiap insert. `suspend` biasa (bukan scope.launch)
supaya bisa langsung di-`await` dari dalam coroutine lain (generateChaptersFromTopic/Text)
tanpa jadi child coroutine terpisah yang nggak ke-tunggu.
```

**`fun addChaptersBulk(wsId: String, items: List<Pair<String, String>>) = scope.launch {`**

```text
Entry point buat UI — dipakai jalur manual (tempel daftar / nomor otomatis) yang
nggak lewat AI, jadi nggak butuh loading state khusus kayak dua fungsi generate di bawah.
```

**`fun updateChapterInfo(c: Chapter) = scope.launch { chapterStore.updateChapter(c) }`**

```text
Update generik buat Edit (nama/deskripsi) — pemanggil kirim Chapter hasil `.copy()` biar
field lain (summary/notes/mindMapJson/orderIndex) nggak ikut ketiban default kosong.
```

**`suspend fun copyChapterDeep(src: Chapter, targetWsId: String, targetOrderIndex: Int, renam`**

```text
Deep-copy satu bab (bab + semua materi + flashcard) ke workspace tujuan — dipakai baik
buat Duplikat bab tunggal (target = workspace yang sama) maupun buat duplicateWorkspace
(dipanggil berkali-kali, sekali per bab, ke workspace baru).
```

**`val newId = if (src.id == rootChapterId(src.workspaceId) && targetWsId != src.workspaceId)`**

```text
Penampung catatan yang disalin ke Workspace lain harus tetap tersembunyi di sana.
```

**`favorited = false,`**

```text
[27 Nov] salinan bukan favorit
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/ChapterDetailController.kt

**`internal class ChapterDetailController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] Logic Detail Bab — bab yang sedang dibuka (`_chId`,
`chapter`), muat ulang, simpan catatan/ringkasan, dan ringkasan AI (`sumState`, `summarize`,
`clearSumError`) — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol diubah).
Perubahan mekanis: `viewModelScope` → parameter `scope`.
SENGAJA tetap di AppViewModel: `selectChapter()` dan `clearTransientState()` — keduanya mengoordinasi
lintas domain (Mind Map, Flashcard, Diskusi `_activeThreadId`, kartu "Lanjutkan", prefs, streak belajar).
Controller ini hanya menyediakan dua langkah miliknya: [open] (bagian SINKRON: kosongkan bab lama, set id,
reset status ringkasan) dan [load] (bagian async: baca bab dari repo dan isi `chapter`), plus
[clearSummaryState] buat clearTransientState(). Urutan pemanggilannya di AppViewModel PERSIS urutan lama.
Kelas ini `internal`, TANPA blok init.
```

**`fun open(id: String) {`**

```text
Bagian SINKRON selectChapter(): lihat catatan panjang [FIX] di AppViewModel.selectChapter().
```

**`suspend fun load(id: String): Chapter? {`**

```text
Bagian async selectChapter(): baca bab dari repo, isi `chapter`, kembalikan hasilnya (bisa null).
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/ChapterGenerationController.kt

**`internal class ChapterGenerationController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] Pembuatan Bab dengan AI (dari topik atau teks hasil
pindai): status loading/error, parse JSON hasil AI, dan penyisipan bab — DIPOTONG-TEMPEL apa adanya dari
AppViewModel.kt (komentar & logic nol diubah). Perubahan mekanis: `viewModelScope` → parameter `scope`,
`insertChaptersBulk(...)` dipanggil lewat `ChapterController` (v2.2.78 memakai lambda; diganti 29 Nov
saat domain Bab dipecah). `ChapterJson` ikut pindah
(hanya dipakai di sini).
Kelas ini `internal`, TANPA blok init.
```

**`private fun generateChapters(wsId: String, emptyMessage: String, onDone: () -> Unit, reque`**

```text
[DIGABUNG, audit duplikasi 2 Okt] Dulu dua fungsi ini kerangkanya identik (loading, parse JSON, cek kosong,
sisipkan bab, tangani error); beda cuma panggilan AI-nya dan pesan "kosong". Pesan "kosong" untuk hasil
pindai juga diganti kalimat baku (aturan: teks aplikasi tidak boleh informal).
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/DiskusiController.kt

**`import com.ruangkerja.companion.network.ChatStreamEvent`**

```text
[BARU, 14-15 Nov — streaming native Diskusi] dipakai sendChat() versi streaming di bawah.
```

**`private const val STREAM_PERSIST_INTERVAL_MS = 700L`**

```text
[BARU, 30 Nov — audit efisiensi] Jeda minimum antar-penulisan chat_messages.json selama jawaban Diskusi mengalir.
Lihat catatan di sendChat() dan LocalStorage.updateChatMessage(persist).
```

**`private val SIMPLE_CHAT_PATTERNS = setOf(`**

```text
[BARU, 11 Nov — dokumen sama §4] Pola percakapan sederhana yang TIDAK butuh pencarian materi
(salam/terima kasih/konfirmasi/perpisahan/tanya identitas asisten) — dicocokkan PERSIS (bukan
"contains"/substring) sesudah dinormalisasi lewat isSimpleChatTurn() di bawah, SENGAJA supaya
pesan yang KEBETULAN memuat salah satu kata ini di tengah pertanyaan akademik (mis. "Oke, tapi
kenapa transaksi ini dicatat debit?") tetap lanjut ke buildRagContext(). Dokumen eksplisit
melarang aturan "semua pertanyaan pendek dilewati" — daftar di bawah SENGAJA tidak memuat
pertanyaan pendek yang masih bisa menyinggung materi ("Apa itu akuntansi?", "Apa maksudnya?",
"Jelaskan perbedaannya.", dst — semua itu HARUS tetap lolos retrieval).
```

**`"hai", "halo", "hallo", "hi", "hey", "pagi", "siang", "sore", "malam",`**

```text
Salam
```

**`"terima kasih", "terimakasih", "makasih", "makasih ya", "makasih banyak",`**

```text
Ucapan terima kasih
```

**`"oke", "ok", "oke deh", "oke sip", "baik", "baiklah", "siap", "ya", "iya", "yap", "yoi",`**

```text
Konfirmasi sederhana
```

**`"dadah", "bye", "sampai jumpa", "sampai nanti", "selesai", "cukup", "segini dulu", "udahan`**

```text
Perpisahan
```

**`"siapa kamu", "siapa kau", "kamu siapa", "kau siapa", "siapa namamu",`**

```text
Identitas asisten (tanya LANGSUNG ke asisten, bukan soal materi)
```

**`internal fun isSimpleChatTurn(text: String): Boolean {`**

```text
True kalau [text] SECARA UTUH (bukan sebagian/mengandung) cuma basa-basi yang gak butuh
pencarian materi — lihat SIMPLE_CHAT_PATTERNS. Normalisasi: lowercase, trim, buang tanda baca
akhir (.!?,) doang — SENGAJA tidak mengubah/membuang isi TENGAH kalimat, jadi sebuah pesan
panjang yang kebetulan DIAWALI kata sapaan ("Oke, tapi kenapa X?") tidak akan match (match
harus sama persis utuh dengan salah satu pola, bukan prefix/substring). Konservatif sesuai
instruksi dokumen — kalau ragu, function ini mengembalikan false (tetap jalankan retrieval).
```

**`@OptIn(ExperimentalCoroutinesApi::class)`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] Logic Diskusi (AI chat per bab) — daftar percakapan bab aktif
(`chatThreads`), percakapan yang dibuka (`activeThreadId`), isi percakapan (`chat`), status kirim
(`chatLoading`), level thinking, kirim pesan dengan streaming + checkpoint (`sendChat`), pembatalan
(`cancelChat`), dan retrieval RAG (`buildRagContext`) — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt
(komentar & logic nol diubah). Perubahan mekanis: `viewModelScope` → parameter `scope`; `_chId` → parameter
`activeChapterId` (StateFlow bab aktif milik ChapterDetailController, dioper lewat konstruktor).
Dua fungsi BARU murni sebagai pintu bagi koordinator `AppViewModel.selectChapter()`/`clearTransientState()`
yang dulu menulis `_activeThreadId` langsung: `openLatestThread(chapterId)` (isi satu baris yang sama persis
dengan dulu) dan `resetActiveThread()`. Keduanya dipanggil di titik dan urutan yang sama seperti sebelumnya.
`isSimpleChatTurn` + `SIMPLE_CHAT_PATTERNS` ikut pindah ke file ini (hanya dipakai sendChat).
`@OptIn(ExperimentalCoroutinesApi)` dibawa pindah karena `chatThreads`/`chat` memakai flatMapLatest. Kelas ini
`internal`, TANPA blok init. AppViewModel tetap pintu depan dengan nama publik yang sama.
```

**`private val userName: () -> String? = { null }`**

```text
[BARU, 6 Des — v2.2.111] Nama depan pengguna yang sudah masuk (null bila belum masuk atau nama kosong), dibaca
TIAP giliran supaya perubahan nama langsung berlaku. Dikirim ke AI sebagai catatan opsional (AiPrompts.chatSystem).
```

**`private val _chatThinkingLevel = MutableStateFlow(chatService.chatThinkingLevel)`**

```text
[BARU] Level thinking Gemini yang dipilih user ("low"/"medium"/"high", null = Default) —
dibungkus StateFlow di sini biar Compose bisa collectAsStateWithLifecycle, tapi disimpan
di AiEngine (SharedPreferences) supaya tetap kepilih tiap buka app. HANYA berlaku ke
Gemini (lihat GeminiDirectBackend.thinkingConfigFor) — provider lain (Groq/Cerebras/Custom di
Pengaturan > Lanjutan) mengabaikannya sepenuhnya, sesuai keputusan eksplisit William.
```

**`fun selectChatThread(threadId: String) { _activeThreadId.value = threadId }`**

```text
Buka thread yang sudah ada (dipilih dari daftar riwayat).
```

**`fun newChatThread() { _activeThreadId.value = null }`**

```text
"+ Percakapan baru" — TIDAK langsung bikin ChatThread (lihat catatan di atas), cuma
mengosongkan tampilan; thread beneran baru tercipta pas sendChat() pertama kali dipanggil.
```

**`private var chatJob: Job? = null`**

```text
[BARU, 14-15 Nov — streaming native Diskusi, lihat project doc
audit-rencana-streaming-checkpoint-14nov2026.md] Job dari sendChat() SEKARANG disimpan di
sini (dulu TIDAK PERNAH disimpan sama sekali, dikonfirmasi lewat audit 14 Nov — tidak ada
cara apa pun membatalkan sendChat() yang sedang jalan sebelum perubahan ini). cancelChat()
di bawah SATU-SATUNYA pemanggil .cancel() ini.
```

**`fun cancelChat() { chatJob?.cancel() }`**

```text
Batalkan sendChat() yang sedang berjalan (kalau ada). Lihat catatan panjang di dalam
sendChat() soal bagaimana ini benar-benar menghentikan koneksi jaringan OkHttp, bukan
cuma berhenti menunggu hasilnya di sisi Kotlin. Aman dipanggil kapan pun, termasuk kalau
tidak ada yang sedang berjalan (chatJob null / sudah selesai → tidak melakukan apa-apa).
```

**`var assistantMsg: ChatMsg? = null`**

```text
[BARU, 14-15 Nov] nullable, bukan lateinit — dipakai kedua catch block di bawah
utk tahu APAKAH pesan asisten sempat dibuat sebelum kegagalan terjadi (lihat
catatan di catch(Exception) soal kenapa ini penting).
```

**`var turnThreadId: String? = null`**

```text
[FIX, 29 Nov] Thread yang DIPAKAI giliran ini; dicatat begitu sudah pasti, dipakai catch(Exception) di
bawah. Dulu cabang itu membaca _activeThreadId.value, yang bisa sudah pindah thread (user buka thread
lain selagi menunggu) sehingga pesan error masuk ke percakapan yang salah.
```

**`val existingId = _activeThreadId.value`**

```text
Lazy-create thread: belum ada thread aktif (baru tap "Percakapan baru" ATAU
memang belum pernah chat sama sekali di bab ini) → bikin ChatThread baru SEKARANG,
judul otomatis dari pesan pertama (markdownToPlainPreview sama seperti preview
kartu Materi di TabMateri, biar konsisten kalau pesannya kebetulan ada markdown-nya).
```

**`val history = (priorMsgs.filter { it.role == "user" || it.status == "COMPLETED" } + userMs`**

```text
[UBAH, 14-15 Nov — streaming native Diskusi] priorMsgs DIFILTER ke
role=="user" || status=="COMPLETED" sebelum dikirim ke AI — dulu TIDAK
difilter sama sekali (field status belum ada). Bug laten yang ketemu lewat
audit 14 Nov: pesan "Error: ..." dari giliran yang gagal ikut kebaca AI sbg
jawabannya SENDIRI di giliran berikutnya (lihat project doc §5.4). Pesan
STREAMING/FAILED/CANCELLED sekarang konsisten tidak pernah ikut histori ini.
```

**`val isSimple = isSimpleChatTurn(text)`**

```text
[KOREKSI, 11 Nov — "PLANNING IMPLEMENTASI RKR: PERBAIKAN RAG, CHUNKING, DAN
AUTOMATIC EMBEDDING" §4] DULU buildRagContext() (= 1 panggilan Gemini Embedding)
dipanggil buat SETIAP pesan, termasuk basa-basi kayak "Hai."/"Oke."/"Terima kasih."
yang jelas gak butuh pencarian materi. isSimpleChatTurn() di atas cuma match PERSIS
(bukan substring) ke daftar basa-basi tertutup — pertanyaan akademik pendek apa pun
("Apa itu akuntansi?" dst) TETAP lewat buildRagContext() seperti biasa, sesuai
larangan dokumen soal "semua pertanyaan pendek dilewati". Fallback konteks bab juga
sengaja ikut di-skip utk giliran basa-basi ini (dokumen: "jangan sertakan fallback
konteks bab jika memang tidak diperlukan") — ctx jadi null sepenuhnya, chatService.chat()
jalan modal riwayat percakapan doang, PERSIS kelakuan sebelum RAG ada sama sekali.
```

**`var current = ChatMsg(threadId = threadId, role = "assistant", text = "", status = "STREAM`**

```text
[BARU, 14-15 Nov] Pesan asisten dibuat SEKARANG, kosong, status STREAMING — beda
dari dulu (ChatMsg assistant baru "ada" setelah chatService.chat() balik lengkap SEKALI
pancar). id-nya TETAP SAMA sepanjang satu jawaban; chatStore.updateChatMessage (BUKAN
insertChatMessage lagi) dipakai tiap kali isinya berubah — lihat catatan panjang
di LocalStorage.updateChatMessage kenapa insertChatMessage() lama tidak boleh
dipanggil ulang utk ini (bakal bikin id dobel di chat_messages.json & bikin
LazyColumn items(key=id) di TabDiskusi crash).
```

**`var lastPersistMs = 0L`**

```text
[BARU, 30 Nov — audit efisiensi] Tulis ke disk dibatasi: tiap potongan token cukup memperbarui state di
memori (layar tetap mengalir), sedangkan chat_messages.json (seluruh thread) hanya ditulis ulang
paling cepat tiap STREAM_PERSIST_INTERVAL_MS dan PASTI di status akhir. Checkpoint tetap melindungi
jawaban kalau proses mati (paling banyak ±0,7 detik teks yang belum tertulis).
```

**`acc.setLength(0)`**

```text
keepText null = restart total (backend SAAT INI belum punya
checkpoint sama sekali, dikonfirmasi audit 14 Nov — lihat project
doc §7.1) ATAU memang sengaja restart. keepText terisi =
MENGGANTIKAN akumulasi lama sepenuhnya (bukan ditambahkan) —
discardedCharacters di event ini artinya sebagian teks lama memang
harus dibuang, itulah inti checkpoint.
```

**`is ChatStreamEvent.Status, is ChatStreamEvent.Heartbeat -> return@collect`**

```text
Belum ditampilkan di UI versi ini (lihat TabDiskusi) — sengaja
dilewati di sini, bukan lupa ditangani.
```

**`if (unpersisted) chatStore.updateChatMessage(current)`**

```text
Aliran berakhir tanpa event Done/ServerError: pastikan potongan terakhir yang masih di memori tertulis.
```

**`val base = assistantMsg`**

```text
[BARU, 14-15 Nov] WAJIB ditangani TERPISAH dari catch(Exception) generik di
bawah — kalau tidak, pembatalan user lewat cancelChat() bakal kesimpen sbg
pesan "Error: ..." seolah kegagalan asli, padahal user sendiri yang membatalkan.
withContext(NonCancellable) WAJIB membungkus tulisan terakhir ini: begitu Job
ini berstatus cancelling, titik suspend APA PUN (termasuk chatStore.updateChatMessage
yang menulis ke disk) langsung melempar CancellationException lagi kalau TIDAK
dibungkus ini — status CANCELLED & checkpoint terakhir berisiko TIDAK PERNAH
benar-benar tersimpan. Dilempar ulang (bukan ditelan) di baris paling akhir —
begitu cara structured concurrency Kotlin diberi tahu coroutine ini memang
selesai DIBATALKAN, bukan selesai normal.
```

**`val base = assistantMsg`**

```text
[CATATAN] threadId/userMsg di atas sudah pasti ke-set begitu kita sampai sini
lewat jalur normal — tapi assistantMsg bisa saja MASIH null kalau gagalnya
justru SEBELUM pesan asisten sempat dibuat (mis. gagal simpan thread/pesan
user, jarang terjadi tapi mungkin). Cabang null di bawah mempertahankan PERSIS
kelakuan lama utk kasus itu: sisipkan pesan error baru (tidak ada apa pun yang
bisa diupdate). Cabang non-null menyimpan checkpoint terakhir (acc) kalau ada,
bukan cuma teks error polos — supaya sebagian jawaban yang sempat diterima
tidak hilang begitu saja dari layar.
```

**`turnThreadId?.let { tid ->`**

```text
[KETEMU SAAT VERIFIKASI MANUAL, 14-15 Nov] status="FAILED" di sini WAJIB
eksplisit, BUKAN dibiarkan default ("COMPLETED") — kalau dibiarkan default,
pesan error ini bakal ikut lolos filter role=="user"||status=="COMPLETED"
di giliran chat berikutnya dan kebaca AI sbg jawabannya sendiri, PERSIS bug
lama yang coba diperbaiki field status ini (lihat project doc §5.4).
```

**`private suspend fun buildRagContext(question: String, chapterId: String): String? {`**

```text
[BARU] Retrieval buat RAG — embed PERTANYAAN user (taskType beda dari embed DOKUMEN pas
reindexMaterial, confirmed emang harus beda dari dokumentasi resmi Gemini), cari 5 chunk
paling mirip di bab ini, gabung jadi teks konteks. GAGAL DIAM-DIAM (return null) kalau
apa pun meleset (offline, belum ada chunk buat bab ini, dst) — sendChat() di atas tetep
jalan pakai fallbackCtx (ringkasan bab) doang, PERSIS kelakuan SEBELUM RAG ada. RAG murni
nambah, gak pernah bikin Diskusi berhenti kerja kalau lagi gak tersedia.
```

**`suspend fun openLatestThread(chapterId: String) {`**

```text
[BARU, 29 Nov — pintu buat koordinator AppViewModel] Dulu `_activeThreadId.value = ...` ditulis langsung
dari selectChapter()/clearTransientState() di AppViewModel; isinya dipindah apa adanya ke dua fungsi ini.
Buka percakapan TERAKHIR bab [chapterId] (null kalau belum ada thread). Dipanggil selectChapter().
```

**`fun resetActiveThread() { _activeThreadId.value = null }`**

```text
Kosongkan percakapan aktif SINKRON. Dipanggil clearTransientState().
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/DraftSuggestionController.kt

**`internal class DraftSuggestionController(`**

```text
[BARU, 27 Nov — PILOT audit SOLID Kelompok C #10 (SRP): "pecah AppViewModel jadi controller
per-domain, pilot di ekosistem Draft-Suggestion dulu"] Seluruh logic ekosistem draft — saran
pindah draft ke workspace (draftMatch), pemilih bab (chapterPicker), pindah manual
(manualMoveWorkspacePicker), dialog nama bab baru (newChapterPrompt), dan semua transisi status
DraftSuggestion (PENDING/SEEN/SNOOZED/DISMISSED/ACCEPTED) — DIPOTONG-TEMPEL apa adanya dari
AppViewModel.kt (komentar & logic nol diubah) ke kelas ini. Dua perubahan mekanis saja:
`viewModelScope.launch` → `scope.launch` (parameter `scope` diisi AppViewModel dengan
viewModelScope — umur sama), dan `checkDormantMatches()` jadi publik (dipanggil dari init{}
AppViewModel). Komentar lama yang menyebut "viewModelScope"/"di atas kelas ini" dibiarkan
apa adanya sebagai catatan sejarah — maksudnya sekarang `scope`/AppViewModel.
AppViewModel TETAP jadi pintu depan: semua nama publik lama (draftMatch, moveDraftToWorkspace, dst)
dipertahankan sebagai delegasi satu-baris, jadi NOL layar/UI yang perlu diubah.
Kelas ini `internal` & TANPA blok init — nggak ada coroutine yang jalan di konstruktor, jadi
kelas bug init-order v2.2.63 nggak bisa terulang di sini.
```

**`private val _draftMatch = MutableStateFlow<Pair<Draft, DraftMatch>?>(null)`**

```text
── [BARU, Fase 1+2] Ekosistem draft — draft yang kata kuncinya cocok sama nama salah satu
workspace disaranin buat dipindahin (lihat util/DraftMatcher.kt). draftMatch null = gak
ada saran ditampilin; non-null = pop-up 4-aksi (Lihat/Pindahkan/Nanti/Abaikan) lagi
ditampilin di WorkspaceListScreen. chapterPicker dipakai kalau workspace tujuan punya
>1 bab. Tiap transisi status (SEEN/SNOOZED/DISMISSED/ACCEPTED) direkam ke DraftSuggestion
(lihat suggestionHistory di atas) buat layar Notification Center — id-nya STABIL
(suggestionId) biar draft yang diedit dikit UPDATE entri lama, bukan bikin baru
(spek "duplicate prevention"). ──
```

**`private val _manualMoveWorkspacePicker = MutableStateFlow<Draft?>(null)`**

```text
[BARU, 18 Okt — ekosistem draft ronde 3, masukan William: "pemindahan custom... pindahin
sesuka hati"] Pintu masuk MANUAL — beda dari _draftMatch/_chapterPicker di atas yang
SELALU dipicu dari hasil auto-match (DraftMatcher), ini bisa dipicu dari draft APAPUN
kapan aja (tombol "Pindahkan" di drawer — lihat HomeDrawer.kt), mulai dari user milih
SENDIRI Ruang Kerja tujuannya. Begitu dipilih, funnel ke _chapterPicker yang SAMA persis
kayak alur auto-match (reuse penuh — termasuk "Bab Baru" + prompt nama di bawah), gak ada
dialog/logic baru buat tahap pilih-Bab-nya.
```

**`private val _newChapterPrompt = MutableStateFlow<NewChapterPrompt?>(null)`**

```text
[BARU, 18 Okt — ekosistem draft ronde 3, masukan William: "ditanya... nama buatan sendiri
atau dari sistem"] Dulu moveDraftToWorkspace()/moveDraftToNewChapter() LANGSUNG bikin Bab
baru nama hardcode "Catatan Cepat" tanpa nanya. Sekarang dua-duanya mampir ke sini dulu —
nyodorin nama HEURISTIK (generateChapterName, non-AI — lihat util/DraftNaming.kt) buat
dikonfirmasi/diedit user lewat dialog (confirmNewChapterName), BUKAN langsung dieksekusi.
(NewChapterPrompt deklarasinya top-level, bukan di sini — lihat atas class ini — soalnya
perlu diakses dari WorkspaceListScreen.kt buat render dialognya, StateFlow publik gak
boleh "bocorin" tipe private.)
```

**`fun confirmNewChapterName(name: String) {`**

```text
User konfirmasi (atau edit) nama Bab baru di dialog — baru di sini Bab-nya BENERAN
dibikin & draft-nya dipindah. Nama kosong (user ngehapus semuanya) jatuh balik ke saran
heuristik, bukan dibiarin jadi Bab tanpa nama.
```

**`fun cancelNewChapterPrompt() { _newChapterPrompt.value = null }`**

```text
Dialog nama Bab ditutup TANPA konfirmasi (back/Batal) — draft tetap draft, gak ada Bab
yang kebikin, gak ada yang dipindah.
```

**`private suspend fun upsertSuggestionStatus(`**

```text
Update-in-place kalau entrinya udah ada (createdAt & field lain yang gak disebut tetep
kebawa), bikin baru kalau belum. Dipanggil dari semua titik transisi status di bawah.
```

**`suspend fun checkDraftMatch(draft: Draft) {`**

```text
Dipanggil abis draft ditutup (commitAndClose di DraftEditorOverlay) — BUKAN tiap
autosave, biar gak nyeletuk pop-up di tengah user masih ngetik. Skip total kalau
draft ini lagi di-snooze ("Nanti" — lihat snoozeDraftMatch()).
[UBAH] Dulu `fun` biasa yang nge-launch coroutine sendiri buat nulis suggestion (fire-
and-forget) — penulisannya bisa aja belum kelar pas draft editor udah kebuka ketutup
dan user langsung buka halaman Notifikasi, jadi kelihatan "delay" padahal cuma balapan
sama coroutine yang belum selesai. Sekarang `suspend fun`, DITUNGGU sampai selesai
nulis sebelum draft editor beneran ketutup — lihat saveDraftAndCheckMatch() di bawah,
dipanggil dari commitAndClose() yang sekarang juga nunggu (lewat rememberCoroutineScope).
[UBAH, 17 Okt — masukan William: "kalau udah ketemu langsung diminta pindah, harusnya
tunggu sampai draft didiemin dulu"] Dulu HIGH confidence langsung munculin pop-up di
sini juga (lihat histori git/CHANGELOG kalau perlu versi lama). Sekarang checkDraftMatch
CUMA nyatet match-nya (status PENDING) — gak peduli HIGH/MEDIUM, dua-duanya DIAM dulu.
Pop-up/notifikasi beneran baru nongol belakangan lewat checkDormantMatches() (dalam-app)
& DraftSuggestionCheckReceiver (notif Android), begitu draft ini "didiemin" >=7 hari
(DRAFT_DORMANT_MS) — lihat komentar di util/DraftMatcher.kt.
```

**`suspend fun checkDormantMatches() {`**

```text
[BARU, 17 Okt — ekosistem draft timing] Dipanggil SEKALI tiap app dibuka (lihat init{}
di atas kelas ini). Saran yang masih PENDING (match ketemu, tapi belum PERNAH
ditunjukin ke user) baru dimunculin pop-up-nya begitu draft sumbernya "didiemin"
(Draft.updatedAt) >=DRAFT_DORMANT_MS DAN gak lagi di-snooze. Cuma SATU yang ditunjukin
per app-open (pola sama kayak pop-up modal lainnya — satu dalam satu waktu); yang lain
tetap PENDING, actionable dari Notification Center, nunggu giliran app-open berikutnya.
Transisi PENDING→SEEN di sini PERSIS sama maknanya kayak transisi HIGH-instan yang lama
(SEEN = "udah pernah ditunjukin ke user"), cuma sekarang dipicu oleh WAKTU, bukan INSTAN.
```

**`readiness.awaitFullyReady()`**

```text
[FIX, 27 Nov] suggestions.json dimuat di heavyJob LocalStorage yang TIDAK nge-gate
isReady (cuma coreJob yang nge-gate) — tanpa nunggu ini, draftStore.suggestions().first() di
bawah bisa kebaca LIST KOSONG kalau dipanggil tepat setelah isReady (persis titik
panggil init{} AppViewModel), jadi pop-up draft dormant diam-diam gak muncul.
```

**`suspend fun scanLegacyDrafts() {`**

```text
[BARU, 27 Nov — isu "draft lama tidak terdeteksi saran pindahnya"] Pindai draft yang
BELUM PERNAH diproses: suggestion cuma dibuat oleh checkDraftMatch() yang cuma kepanggil
pas editor draft ditutup, jadi draft lama (mis. hasil restore/sinkron, atau yang gak
pernah dibuka lagi) gak pernah dapat saran. Dipanggil SEKALI tiap app dibuka dari init{}
AppViewModel, SEBELUM checkDormantMatches().
Aturan (sengaja konservatif, prinsip "relevansi di atas frekuensi"):
- Cuma draft yang gak punya entri suggestion APAPUN (draftId belum tercatat) — draft yang
pernah diproses (PENDING/SEEN/SNOOZED/DISMISSED/ACCEPTED) gak disentuh, jadi status yang
udah ada TIDAK PERNAH ketimpa balik jadi PENDING.
- Draft yang lagi di-snooze dan draft kosong dilewati; "Abaikan" per-workspace dihormati
oleh findMatchingWorkspace() (dismissedMatchWorkspaceIds).
- Cuma NYATET (status PENDING) — gak munculin pop-up/notifikasi sendiri. Kapan benar-benar
muncul tetap diatur checkDormantMatches()/receiver pakai DRAFT_DORMANT_MS dari
Draft.updatedAt (draft lama otomatis langsung memenuhi syarat, itu memang tujuannya).
- Draft tanpa kecocokan gak dicatat apa-apa, jadi dipindai ulang tiap app dibuka (murah)
— sengaja, biar kecocokan baru muncul kalau William nambah/ganti nama Ruang Kerja.
```

**`readiness.awaitFullyReady()`**

```text
WAJIB nunggu heavyJob: suggestions.json dimuat di sana. Kalau tidak nunggu, daftar
suggestion kebaca kosong → SEMUA draft keliatan "belum diproses" → entri lama
(mis. DISMISSED) ketimpa/duplikat jadi PENDING. Lihat catatan di checkDormantMatches().
```

**`val candidates = withContext(Dispatchers.Default) {`**

```text
Pencocokan (Regex per kata kunci per workspace per draft) dipindah ke Dispatchers.Default
supaya gak numpuk di main thread pas startup; penulisannya tetap berurutan di bawah.
```

**`fun saveDraftAndCheckMatch(draft: Draft, shouldSave: Boolean, onDone: () -> Unit) {`**

```text
Dipanggil dari commitAndClose() — nyimpen draft (kalau isinya beneran berubah) DAN
ngecek kecocokannya, baru manggil [onDone] (biasanya onDismiss() si Composable) SETELAH
keduanya kelar. Ini mastiin saran yang muncul (kalau ada) udah bener-bener kesimpen di
penyimpanan & langsung kebaca di Notification Center begitu user balik ke Beranda.
[FIX regresi] Sengaja pakai viewModelScope di sini, BUKAN rememberCoroutineScope() milik
DraftEditorOverlay — scope Composable itu ke-cancel begitu Dialog-nya di-dismiss sistem
(misal back button Android), yang bisa kejadian SEBELUM coroutine-nya sempat kelar,
motong checkDraftMatch di tengah jalan (persis balik ke bug "trigger kadang ilang" yang
udah pernah difix). viewModelScope umurnya ikut ViewModel, bukan ikut hidup-matinya
Dialog, jadi nggak keputus walau dialog-nya udah keburu ilang dari layar.
```

**`fun reopenSuggestion(s: DraftSuggestion) {`**

```text
Notification Center — tap riwayat yang statusnya masih bisa ditindaklanjuti
(SEEN/SNOOZED) buat munculin lagi pop-up 4-aksi yang sama. Kalau draft atau workspace
aslinya udah kehapus, diam-diam gak ngapa-ngapain — histori tetap kebaca apa adanya,
cuma gak bisa ditindaklanjuti lagi.
```

**`fun clearDraftMatchPopup() { _draftMatch.value = null }`**

```text
"Lihat" — cuma nutup pop-up-nya, BUKAN nge-dismiss/snooze apapun: kalau draft-nya
ditutup lagi tanpa diedit, commitAndClose skip cek (isinya sama persis kayak
terakhir disimpan) jadi saran yang sama gak nongol ulang — tapi kalau diedit ke arah
yang beda, tetep bisa disaranin lagi. UI yang manggil ini JUGA yang buka draft-nya.
```

**`fun resetForAccountSwitch() {`**

```text
[BARU, 11 Des — v2.2.124] Dipanggil sesudah "Pindah ke Akun Ini": semua pop-up dan dialog yang masih terbuka memegang
objek Draft/Ruang Kerja/Bab milik akun LAMA di memori (data lokalnya sudah dihapus, tapi StateFlow ini tidak ikut
berubah), jadi dikosongkan supaya tidak muncul di akun yang baru. Pasangan dari `suggestionsStore.clear()` (D-01) di
LocalStorage.wipeAllLocalData, yang hanya membersihkan berkas.
```

**`fun snoozeDraftMatch() {`**

```text
"Nanti" (snooze) — BEDA dari Abaikan: ini nunda SEMUA saran buat draft ini (bukan cuma
pasangan sama workspace ini) selama beberapa jam, karena user lagi gak mau mikirin
soal ini dulu — bukan berarti sarannya salah (lihat Draft.snoozedMatchUntil).
```

**`fun dismissDraftMatch() {`**

```text
"Abaikan" — catet id workspace-nya di draft biar saran ke PASANGAN draft+workspace
ini spesifik gak nongol lagi (draft cocok ke workspace LAIN tetap bisa disaranin).
[FIX, 16 Okt — temuan audit notifikasi #2] Dulu `dismissedMatchWorkspaceId = ...` (field
tunggal) — NIMPA dismissal sebelumnya kalau draft ini pernah di-"Abaikan" ke workspace lain
duluan. Sekarang nambah ke Set (dismissedMatchWorkspaceIds), jadi semua yang pernah
di-"Abaikan" tetap diinget, bukan cuma yang paling baru.
```

**`fun moveDraftToWorkspace() {`**

```text
"Pindahkan" — kalau workspace tujuan cuma punya 1 bab, langsung pindah ke situ. Kalau
punya >1 bab, munculin chapterPicker dulu biar user milih bab yang relevan, bukan asal
dump ke satu bab generik padahal ada bab lain yang lebih pas. Kalau workspace-nya masih
KOSONG sama sekali (0 bab) — [UBAH, 18 Okt, lihat promptNewChapterName()] dulu LANGSUNG
bikin Bab "Catatan Cepat" hardcode, sekarang mampir nanya nama dulu.
```

**`finishMoveDraft(draft, match.workspace, match.confidence, targets.first())`**

```text
Workspace tanpa Bagian: draft langsung menjadi catatan di Workspace.
```

**`private fun withRootNotes(workspaceId: String, chapters: List<Chapter>): List<Chapter> {`**

```text
Pilihan "langsung di Workspace" selalu ada; penampungnya baru disimpan kalau benar-benar dipakai.
```

**`fun cancelChapterPicker() { _chapterPicker.value = null }`**

```text
Chapter picker ditutup TANPA milih bab (back/tap luar) — draft tetep draft, gak jadi dipindah.
```

**`private suspend fun suggestionConfidence(draftId: String, workspaceId: String): MatchConfi`**

```text
[DIGABUNG, audit duplikasi 2 Okt] Dulu ekspresi ini disalin di moveDraftToChapter & moveDraftToNewChapter.
```

**`fun moveDraftToChapter(chapter: Chapter) {`**

```text
User milih bab spesifik di chapterPicker.
```

**`fun moveDraftToNewChapter() {`**

```text
User milih "Bab baru" di chapterPicker — workspace-nya udah punya bab lain (atau user
masuk sini lewat pindah manual, lihat pickWorkspaceForManualMove), tapi mau taruh draft
ini di bab baru daripada nyampur ke bab yang udah ada. [UBAH, 18 Okt] Dulu LANGSUNG bikin
Bab "Catatan Cepat" hardcode di sini, sekarang mampir nanya nama dulu lewat
promptNewChapterName() — Bab-nya baru BENERAN dibikin pas user konfirmasi.
```

**`private suspend fun finishMoveDraft(draft: Draft, workspace: Workspace, confidence: MatchC`**

```text
Draft jadi Material baru di bawah [chapter], draft ASLINYA dihapus (pindah, bukan
disalin/digandakan), suggestion-nya direkam ACCEPTED + nama bab tujuan buat histori.
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/EditorController.kt

**`data class EditorTarget(val materialId: String, val chapterId: String, val title: String, `**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] State "target editor materi" — materi mana yang sedang
dibuka di layar editor — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol
diubah). `EditorTarget` tadinya nested di AppViewModel; kini top-level di paket ini.
`saveSummary` TIDAK ikut pindah (butuh refreshChapter() milik Chapter detail).
Kelas ini `internal`, tanpa blok init.
── Editor Materi — dulu Dialog (window mengambang terpisah, `windowIsFloating=true`),
yang ternyata nanganin inset keyboard beda dari window biasa dan susah dibikin bener
(dua kali coba tambal window Dialog-nya masih gagal). Dipindah jadi destinasi navigasi
biasa di MainActivity — otomatis kewarisin setup edge-to-edge yang sama kayak Diskusi
(yang emang udah kebukti jalan), gantinya nyoba nge-replikasi manual di window terpisah. ──
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/ExportController.kt

**`internal class ExportController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-7 setelah DraftSuggestionController,
TaskController, ScheduleController, MindMapController, FlashcardController, PreferencesController]
Seluruh logic ekspor, restore, dan laporan data — ekspor SEMUA data jadi .zip + restore dari .zip itu,
ekspor satu Ruang Kerja (.json), laporan belajar satu Ruang Kerja (PDF), ekspor satu Bab (.json), beserta
tiga data class bundel-nya — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol
diubah). Di AppViewModel lama kelima fungsi ini tersebar di empat bagian berbeda (Ekspor Data, Workspaces,
Laporan Belajar, Chapters); dikumpulkan di sini. Perubahan mekanis saja: `getApplication<Application>()`
→ parameter `app`. `AppJson` tetap di AppViewModel.kt (internal).
Controller TANPA state (hanya `repo` dan `app`), TANPA blok init, `internal`. Fungsinya `suspend` dan
berpindah ke Dispatchers.IO sendiri seperti sebelumnya, jadi pemanggil (SettingsScreen,
WorkspaceDetailScreen, WorkspaceListScreen) tidak berubah.
```

**`val flashcards: Map<String, List<FlashcardData>> = emptyMap(),`**

```text
[BARU, v2.2.165] Punya nilai bawaan supaya cadangan lama (tanpa keduanya) tetap terbaca.
```

**`suspend fun buildExportFile(): java.io.File = kotlinx.coroutines.withContext(kotlinx.corou`**

```text
Kumpulin SEMUA data (lintas workspace) jadi satu .zip: data.json ditambah foto yang dipakai catatan.
```

**`suspend fun restoreFromFile(uri: android.net.Uri): Result<Int> = kotlinx.coroutines.withCo`**

```text
Kebalikan dari buildExportFile — baca file .zip (lewat SAF, jadi terima Uri bukan path
langsung) hasil "Ekspor Data", lalu tulis ulang tiap item lewat insertXxx yang SAMA dipakai
alur normal (upsert by id — lihat catatan di AppRepository.insertWorkspace). Artinya kalau
ID-nya udah ada di HP ini, datanya KETIMPA sama isi file backup, bukan dobel — konfirmasi soal
ini ditampilkan di UI (SettingsScreen) sebelum fungsi ini dipanggil. Foto disalin ke folder
foto perangkat ini, dan alamatnya di isi catatan disesuaikan.
```

**`BackupArchive.adoptImages(staging, imagesDir, imageNames(bundle))`**

```text
Foto dipindahkan lebih dulu, supaya sudah ada saat catatannya muncul.
```

**`suspend fun buildWorkspaceExportFile(wsId: String): java.io.File? = kotlinx.coroutines.wit`**

```text
Sama kayak buildExportFile tapi diperkecil ke satu workspace aja, plus ikut nyertain
flashcard (yang nggak ada di ExportBundle global) biar backup satu ruang kerja lengkap.
```

**`suspend fun buildWorkspaceReportPdf(wsId: String): android.net.Uri? = kotlinx.coroutines.w`**

```text
── Laporan Belajar (PDF) ───────────────────────────────
Kumpulin data satu workspace (bab + MATERI LENGKAP per bab, bukan cuma hitungannya lagi
— permintaan user biar laporan isinya konten belajar beneran, bukan cuplikan ringkasan
AI) lalu render jadi PDF, simpen LANGSUNG ke Documents/Ruang Kerja/ publik lewat
MediaStore. Pola sama kayak buildWorkspaceExportFile di atas, bedanya hasil akhirnya
dokumen rapi bukan JSON mentah. Balikin null di Android <10 (lihat catatan di
ReportPdfBuilder.buildToDocuments).
```

**`suspend fun buildReportPdfFiles(): List<java.io.File> = kotlinx.coroutines.withContext(kot`**

```text
Laporan PDF tiap Workspace (isi catatan lengkap) di cache, untuk dibaca langsung di Google Drive.
```

**`var name = built.name`**

```text
Dua Workspace bernama sama menghasilkan nama berkas sama: segera pindahkan tiap hasil ke nama yang unik.
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/FlashcardController.kt

**`internal class FlashcardController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-5 setelah DraftSuggestionController,
TaskController, ScheduleController, MindMapController] Seluruh logic domain Flashcard — daftar kartu
bab yang terbuka (`flashcards`), loading/error, tambah, hapus, buat lewat AI, dan penyimpanan —
DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol diubah). Perubahan mekanis saja:
`viewModelScope` → parameter `scope`, `_chId.value` → lambda `chapterId()`. `FlashcardJson` ikut
pindah (hanya dipakai di sini); `AppJson` tetap di AppViewModel.kt (dipakai juga oleh ekspor) dan
kini `internal`.
Titik sambung dengan AppViewModel: [load] mengisi kartu dari database saat bab dibuka (dipanggil
dari dalam coroutine selectChapter(), sehingga `suspend`), [reset] mengosongkan kartu
(clearTransientState()), dan [clearFlashcardsError] yang memang sudah publik sejak dulu (juga
dipanggil selectChapter()).
AppViewModel TETAP jadi pintu depan: semua nama publik lama dipertahankan sebagai delegasi,
jadi NOL layar/UI yang perlu diubah. Kelas ini `internal` & TANPA blok init.
```

**`_cardsState.value = AiState(error = if (e is AiException) e.message else "Respons AI tidak`**

```text
[FIX] Dulu error ini disimpan ke _cardsState tapi TabFlashcard tidak pernah membacanya,
jadi kegagalan AI di tab ini tidak tampil sama sekali. Pesan mentah parser JSON juga
tidak layak tampil ke pengguna — diganti kalimat baku; AiException sudah siap tampil.
```

**`suspend fun load(id: String) { _cards.value = flashcardStore.flashcards(id).map { Flashcar`**

```text
── Titik sambung dengan AppViewModel (BARU, 29 Nov) ──
Isi kartu dari database untuk bab [id]. Dipanggil dari selectChapter() (di dalam coroutine).
```

**`fun reset() { _cards.value = emptyList() }`**

```text
Kosongkan kartu saja (status error tidak disentuh). Dipanggil dari clearTransientState().
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/LoginController.kt

**`internal class LoginController(`**

```text
[BARU, 8 Des — v2.2.118, login baru] Cara masuk SELAIN Google: email + kata sandi (masuk, daftar, lupa kata sandi, kata
sandi baru) dan login sosial lewat peramban (Discord, Facebook). Login Google tetap di AccountSyncController.
Tanggung jawab controller ini hanya masukan, status layar, dan pesan. Pembuatan sesi ada di [AuthSession]; yang dilakukan
SESUDAH masuk (menunggu `currentUser` terisi lalu sinkron) diberikan lewat [afterSignIn] supaya controller ini tidak
mengenal sinkronisasi. Pesan galat server dirapikan oleh `describeAuthError`.
```

**`private val recoveryEvents: MutableStateFlow<Boolean>,`**

```text
Penanda "tautan atur ulang kata sandi dibuka"; sumbernya `AuthLinkEvents.passwordRecovery`.
```

**`private val _notice = MutableStateFlow<String?>(null)`**

```text
Pesan informasi (bukan galat): email konfirmasi terkirim, tautan atur ulang terkirim, kata sandi diperbarui.
```

**`onSuccess = { _notice.value = "Jika $email terdaftar, email untuk mengatur ulang kata sand`**

```text
Kalimat sengaja tidak memastikan email itu terdaftar (mencegah orang menebak email yang punya akun).
```

**`fun signInWithSocial(provider: SocialProvider) {`**

```text
Membuka peramban ke halaman login penyedia. Selesai di peramban dan kembali lewat deep link bisa makan waktu, jadi
tombol tidak dikunci; controller menunggu `currentUser` terisi sampai [socialWaitMillis], lalu menjalankan [afterSignIn].
```

**`fun setNewPassword(password: String) {`**

```text
Dipanggil dari dialog "Atur Kata Sandi Baru" (muncul setelah tautan atur ulang dibuka; sesi pemulihan sudah aktif).
```

**`fun dismissRecovery() { recoveryEvents.value = false; _passwordError.value = null }`**

```text
Pengguna menunda mengisi kata sandi baru. Tetap masuk lewat sesi pemulihan; kata sandi lama tidak berubah.
```

**`const val SOCIAL_WAIT_MILLIS = 5 * 60 * 1000L`**

```text
Lama menunggu pengguna menyelesaikan login di peramban sebelum sinkron otomatis dibatalkan (sinkron manual tetap ada).
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/MaterialController.kt

**`private const val EXPECTED_EMBEDDING_DIMENSIONS = 768`**

```text
[BARU, 11 Nov — "PLANNING IMPLEMENTASI RKR: PERBAIKAN RAG, CHUNKING, DAN AUTOMATIC EMBEDDING"
§3B] Dipakai reindexMaterial() buat validasi embedding sebelum index lama diganti. 768 sama
persis kayak outputDimensionality yang diminta GeminiDirectBackend.embed() (jalur BYOK) dan ai-proxy
embedGemini() (jalur shared-key) — lihat network/GeminiService.kt — BUKAN angka tebakan.
```

**`@OptIn(ExperimentalCoroutinesApi::class)`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] Logic Materi — daftar materi bab aktif (`materials`), aksi
AI di teks terpilih (`runTextAction`), tambah, impor dari URL, ubah, hapus, pin, dan pengindeksan ulang
embedding buat RAG (`reindexMaterial`) — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic
nol diubah). Perubahan mekanis: `viewModelScope` → parameter `scope`; `_chId` → parameter `chapterId`
(StateFlow bab aktif milik ChapterDetailController, dioper lewat konstruktor); konstanta
EXPECTED_EMBEDDING_DIMENSIONS ikut pindah (hanya dipakai reindexMaterial).
`@OptIn(ExperimentalCoroutinesApi)` dibawa pindah karena `materials` memakai flatMapLatest. Kelas ini
`internal`, TANPA blok init. AppViewModel tetap pintu depan dengan nama publik yang sama.
```

**`private val extractor: WebContentExtractor,`**

```text
[BARU, 29 Nov — audit SOLID langkah 3] Pengambil isi halaman web di balik interface (sekarang Jina Reader).
```

**`suspend fun runTextAction(action: String, text: String): String? = textActions.textAction(`**

```text
Dipakai NotebookEditor buat aksi AI di teks terpilih. Suspend biasa (bukan viewModelScope.launch)
karena pemanggilnya perlu menunggu hasilnya buat langsung diselipkan ke teks.
[FIX] Dulu exception ditelan jadi null, dan NotebookEditor cuma diam kalau hasilnya null —
aksi AI yang gagal tampak "tidak terjadi apa-apa", mustahil dibedakan koneksi vs API. Sekarang
kegagalan dilempar apa adanya (AiException dengan pesan siap tampil); NotebookEditor yang
menangkap dan menampilkannya lewat Toast.
```

**`fun addMaterial(chId: String, content: String, title: String = "") = scope.launch {`**

```text
[FIX] Dulu materi baru CUMA di-insert, gak pernah manggil reindexMaterial() — beda dari
updateMaterial() di bawah yang sudah benar. Efeknya: materi yang baru dibuat gak pernah
punya chunk/embedding buat RAG (Diskusi grounded) sampai materinya di-edit ulang minimal
sekali. Sekarang disamain: insert dulu, baru reindex pakai id yang baru di-generate.
```

**`suspend fun importFromUrl(chId: String, url: String) { importFromUrlInto(url) { chId } }`**

```text
[DIUBAH] Impor materi dari URL: ekstrak via Jina Reader, lalu rapikan struktur pakai
MarkdownStructureCleaner — MURNI algoritma teks (regex/heuristik), NOL panggilan AI, NOL
token, instan. Ini gantiin langkah AI "structureCleanup" yang sebelumnya otomatis jalan
tiap impor — untuk KASUS UMUM (rapiin nomor/sub-nomor, buang blok navigasi/link-list yang
ikut ke-scrape) heuristik ini udah cukup, dan jauh lebih murah + gak beresiko kepotong di
dokumen panjang kayak yang sempat kejadian.
Yang TIDAK dicakup heuristik ini: mengubah teks yang kehilangan struktur tabelnya balik
jadi tabel Markdown (butuh pemahaman semantik). Action AI "structureCleanup" (AiPrompts.kt)
masih ada di kode buat itu — TINGGAL dipanggil manual lewat textActions.textAction("structureCleanup",
text) kalau nanti mau disediakan sebagai tombol opsional di editor, tapi SENGAJA TIDAK
otomatis lagi di sini.
```

**`suspend fun importFromUrlInto(url: String, target: suspend () -> String): String {`**

```text
[BARU, v2.2.149] Sama dengan [importFromUrl], tetapi Bab tujuan baru ditentukan SETELAH isi halaman berhasil diambil,
supaya impor yang gagal tidak meninggalkan Bab kosong. Mengembalikan id Bab yang dipakai.
```

**`if (cleaned.isBlank()) throw Exception("Isi halaman tidak dapat diambil (hanya berisi navi`**

```text
[BARU, 29 Nov] Kalau setelah dirapikan tidak ada isi tersisa (halaman cuma berisi navigasi/tautan),
gagal dengan pesan jelas — dulu materi kosong tetap tersimpan diam-diam.
```

**`val chId = target()`**

```text
[BARU, 29 Nov] Judul halaman dari sumber ikut jadi judul materi (dulu selalu kosong).
```

**`materialStore.updateMaterial(Material(id = id, chapterId = chId, title = title, content = `**

```text
[FIX, 27 Nov] favorited dibawa juga — Material dibuat dari nol di sini, tanpa ini materi
favorit kehilangan tandanya tiap diedit.
```

**`private fun reindexMaterial(materialId: String, chapterId: String, content: String) = scop`**

```text
[BARU] Bikin ulang embedding materi buat RAG (Diskusi grounded) — dipanggil abis materi
disimpan, TAPI di coroutine TERPISAH (bukan nunggu di dalam updateMaterial di atas) biar
simpen catatan gak pernah nunggu panggilan jaringan/AI. Best-effort SEPENUHNYA: gagal
(offline/rate-limit/dst) ya didiamkan — chunk lama (kalau ada) TETAP ada, RAG buat materi
ini cuma belum ke-update sampe kesempatan berikutnya (materi ini diedit lagi). Ini bagian
dari keputusan "hybrid": lokal PRIMARY & app fungsi penuh tanpa RAG, RAG murni enhancement.
```

**`if (vectors.size != pieces.size) return@launch`**

```text
[KOREKSI, 11 Nov — "PLANNING IMPLEMENTASI RKR: PERBAIKAN RAG, CHUNKING, DAN
AUTOMATIC EMBEDDING" §3B] DULU embedding yang hilang/rusak cuma DIFILTER
(vectors.getOrElse(idx){emptyList()} lalu .filter{isNotEmpty()}) — jadi kegagalan
SEBAGIAN (mis. 8 dari 10 potongan berhasil di-embed, AiProxyClient.embed
cuma ngecek embeddings.isNotEmpty(), BUKAN jumlahnya cocok vs texts.size — lihat
network/GeminiService.kt) tetap lolos dan MENGGANTI index lama yang lengkap dengan
yang baru tapi bolong. Index RAG materi ini jadi "setengah jadi" permanen sampai
materi diedit ulang & kebetulan embed-nya sukses penuh. Sekarang: index lama SAMA
SEKALI TIDAK DISENTUH (chunkStore.replaceChunksForMaterial TIDAK dipanggil) kalau validasi
di bawah gagal di titik mana pun — exception yang sama (catch di bawah) atau
return@launch diam-diam PERSIS kayak kegagalan jaringan biasa, konsisten sama
prinsip "RAG murni enhancement, kegagalannya gak pernah bikin materi/Diskusi rusak".
```

**`} catch (_: Exception) {`**

```text
offline/rate-limit/dst — didiamkan, lihat komentar di atas
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/MindMapController.kt

**`internal class MindMapController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-4 setelah DraftSuggestionController,
TaskController, ScheduleController] Seluruh logic domain Mind Map — peta yang sedang terbuka
(`mindMap`), status loading/error, jalur AI (buat dan lengkapi), jalur algoritma (dari ringkasan
atau outline), edit manual berbasis id, dan penyimpanan ke Chapter.mindMapJson — DIPOTONG-TEMPEL
apa adanya dari AppViewModel.kt (komentar & logic nol diubah). Perubahan mekanis saja:
`viewModelScope` → parameter `scope`, `_chId.value` → `chapterId()` (lambda yang membaca bab
aktif milik AppViewModel; controller tidak memegang `_chId` sendiri).
Titik sambung dengan AppViewModel (hanya tiga, semuanya dipanggil dari selectChapter()/
clearTransientState()): [load] mengisi peta dari JSON bab, [reset] mengosongkan peta (tanpa
menyentuh status error, sama seperti dulu), [clearState] menghapus pesan error/status.
AppViewModel TETAP jadi pintu depan: semua nama publik lama dipertahankan sebagai delegasi,
jadi NOL layar/UI yang perlu diubah. Kelas ini `internal` & TANPA blok init.
```

**`private val _mindMap = MutableStateFlow<MindMapData?>(null)`**

```text
[DITULIS ULANG sesuai spek Mind Map] Pohon BEBAS kedalaman dengan kategori bebas, urutan (ordered), label hubungan,
dan cross-link; edit berbasis ID node (bukan indeks cabang/anak). Logika pohon — edit, validasi, penggabungan
hasil AI — ada di util/MindMapOps & MindMapCodec; ViewModel hanya memegang state, memanggil AI, dan menyimpan.
```

**`private fun persistMindMapFor(chId: String, data: MindMapData) {`**

```text
[BARU, 20 Des — v2.2.140] Simpan ke bab tertentu (bukan bab yang sedang terbuka saat ini).
```

**`private fun editMindMap(block: (MindMapData) -> MindMapData) { _mindMap.value?.let { updat`**

```text
Ubah peta yang sedang terbuka lewat fungsi murni MindMapOps; tidak melakukan apa-apa kalau belum ada peta.
```

**`fun generateMindMap(ch: Chapter) = scope.launch {`**

```text
Jalur AI — menyusun struktur ADAPTIF (kedalaman & jumlah cabang mengikuti materi) sekaligus kategori, urutan,
label hubungan, dan cross-link. Balasan yang terpotong batas token tetap diselamatkan sebisanya
(MindMapCodec.repairTruncated). Butuh internet.
```

**`val source = MindMapSource.build(summary, materialStore.materialsOnce(ch.id).map { it.titl`**

```text
Ringkasan (kerangka) + materi sumber (rincian): peta bisa lebih rinci daripada ringkasannya sendiri.
```

**`persistMindMapFor(ch.id, parsed)`**

```text
[PERBAIKAN, 20 Des] Pengguna berpindah bab selama AI bekerja (bisa sampai 60 detik): hasil
disimpan ke bab ASALNYA. Dulu `updateMindMap` memakai bab yang sedang terbuka sehingga peta
bab A bisa menimpa peta bab B.
```

**`fun enrichMindMapWithAI(ch: Chapter) = scope.launch {`**

```text
Tombol "Lengkapi dengan AI" — dipakai kalau peta sudah ada (biasanya dari jalur algoritma atau hasil edit).
AI hanya melengkapi METADATA: kategori, urutan, hubungan, dan cross-link. Label & hierarki TETAP dari data lokal;
hasil digabung per id (MindMapOps.enrich) dan hanya mengisi yang masih kosong — hasil edit pengguna tidak ditimpa,
dan walau AI kebablasan mengubah label, petanya tidak akan rusak.
```

**`} else if (meta != null) {`**

```text
Pengguna sudah berpindah bab: peta yang terbuka bukan milik permintaan ini, jangan digabung.
```

**`updateMindMap(MindMapOps.enrich(_mindMap.value ?: current, meta, idByShort))`**

```text
Gabungkan ke peta TERBARU (pengguna mungkin mengedit selama AI bekerja); id yang sudah hilang diabaikan.
```

**`fun generateMindMapFromSummary(ch: Chapter) {`**

```text
Jalur ALGORITMA — murni parsing struktural dari ringkasan bab (heading/bullet Markdown yang sudah ada di
ch.summary), TANPA AI dan TANPA internet. Hierarki dipertahankan sedalam teksnya; kategori hanya ditebak dari
awalan label dan tidak pernah dipaksa — pengguna bisa mengubahnya di mode edit atau memakai "Lengkapi dengan AI".
```

**`fun generateMindMapFromOutline(ch: Chapter, outline: String) {`**

```text
Jalur ALGORITMA dari teks outline bebas yang diketik/ditempel user sendiri.
```

**`fun startManualMindMap(ch: Chapter) {`**

```text
Mulai mind map kosong untuk disusun manual sepenuhnya lewat mode edit.
```

**`fun addMindMapNode(parentId: String, label: String, category: String = "") =`**

```text
── Edit manual (berbasis id; root = node berinduk-kosong, tidak bisa dihapus) ──
```

**`fun moveMindMapNode(id: String, delta: Int) = editMindMap { MindMapOps.move(it, id, delta)`**

```text
Geser node di antara saudaranya (−1 = naik, +1 = turun) — penting untuk urutan langkah.
```

**`fun load(json: String?) { _mindMap.value = json?.let { MindMapCodec.decode(it) } }`**

```text
── Titik sambung dengan AppViewModel (BARU, 29 Nov) ──
Isi peta dari JSON tersimpan di bab (null = bab belum punya peta). Dipanggil dari selectChapter().
```

**`fun reset() { _mindMap.value = null }`**

```text
Kosongkan peta saja (status error tidak disentuh). Dipanggil dari clearTransientState().
```

**`fun clearState() { _mindMapState.value = AiState() }`**

```text
Hapus status error/loading AI. Dipanggil dari selectChapter().
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/PreferencesController.kt

**`internal class PreferencesController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-6 setelah DraftSuggestionController,
TaskController, ScheduleController, MindMapController, FlashcardController] Seluruh preferensi
tampilan dan notifikasi yang disimpan di SharedPreferences "app_prefs" — tema (terang/gelap),
aksen warna, bahasa, layout grid/daftar, serta tiga saklar notifikasi (jam tenang, pengingat
harian, notifikasi saran draft) — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar &
logic nol diubah). Perubahan mekanis saja: `getApplication<Application>()` → parameter `app`
(dua tempat, di saklar yang menjadwalkan/membatalkan alarm).
Nama key SharedPreferences, nilai default, dan urutan baca-saat-konstruksi DIPERTAHANKAN
(nilai awal dibaca sekali saat AppViewModel dibuat, persis seperti dulu).
SENGAJA TIDAK ikut pindah: `markStudiedToday()` (menulis "last_active_date", dipanggil dari
selectChapter()) — itu pencatatan aktivitas belajar, bukan preferensi pengguna; `search()` yang
kebetulan berada di antara blok tema dan blok notifikasi; dan tabel `SearchResult`.
AppViewModel TETAP jadi pintu depan: semua nama publik lama dipertahankan sebagai delegasi,
jadi NOL layar/UI yang perlu diubah. Kelas ini `internal` & TANPA blok init.
```

**`private val _themeMode = MutableStateFlow(`**

```text
── Theme & Accent ────────────────────────────────────
```

**`private val _layoutGrid = MutableStateFlow(prefs.getBoolean("layout_grid", false))`**

```text
── Layout: Grid atau Daftar (persisten per-preferensi, dipakai Beranda & halaman bab) ──
```

**`private val _quietHoursEnabled = MutableStateFlow(prefs.getBoolean("quiet_hours_enabled", `**

```text
── Notifikasi: Jam Tenang & Pengingat Harian ──────────
```

**`private val _draftSuggestionNotifEnabled = MutableStateFlow(prefs.getBoolean("draft_sugges`**

```text
[BARU, Fase 3 ekosistem draft] Toggle notifikasi Android buat saran draft-workspace —
pola sama persis kayak dailyReminderEnabled di atas, cuma jadwal & receiver-nya beda
(lihat NotificationHelper.scheduleSuggestionCheck / DraftSuggestionCheckReceiver).
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/ProfileController.kt

**`internal class ProfileController(`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Profil pengguna: nama tampilan (disimpan di server dan ikut ke semua
perangkat), foto dari akun Google, dan nama depan untuk sapaan serta Diskusi.
Aturan yang disepakati dengan William (5-6 Des):
- Nama hanya ada untuk pengguna yang sudah masuk. Tanpa login, [profile] selalu null dan sapaan tetap tanpa nama.
- Nama diisi otomatis dari Google saat akun dibuat (trigger server); pengguna boleh mengubahnya, dan nama yang
diubah itulah yang disimpan di `profiles.display_name`. Foto hanya dibaca (kolom avatar_url tidak diubah aplikasi).
- Tampilan tidak menunggu jaringan: salinan terakhir ([ProfileCache]) dipakai lebih dulu, lalu diperbarui dari server.
Gagal mengambil dari server diam-diam (salinan tetap dipakai); gagal MENYIMPAN nama dilaporkan lewat [error].
- Menyimpan nama diverifikasi dengan membaca ulang dari server, sehingga baris yang tidak ikut terubah (RLS, baris
belum ada) tidak terlihat seolah berhasil.
Kelas `internal` (pola AccountSyncController): AppViewModel membuatnya, layar hanya menerima aliran dan aksi.
```

**`val greetingName: StateFlow<String?> =`**

```text
Nama depan untuk sapaan di Beranda; null bila belum masuk atau nama kosong.
```

**`scope.launch {`**

```text
Ganti akun (atau masuk/keluar): tampilkan salinan akun itu lebih dulu, lalu segarkan dari server.
```

**`scope.launch {`**

```text
Unduh foto tiap alamatnya berubah; foto lama tetap tampil selama yang baru belum selesai.
```

**`fun refresh() {`**

```text
Ambil ulang dari server (dipanggil saat halaman Akun dibuka dan saat Sinkron ditekan). Gagal = diam.
```

**`if (user.value?.id != id) return`**

```text
Akun bisa berganti selama menunggu jaringan; hasil akun lama tidak boleh menimpa akun baru.
```

**`}`**

```text
Salinan lokal tetap dipakai.
```

**`fun saveDisplayName(raw: String) {`**

```text
Simpan nama baru. Hasilnya terlihat lewat [profile], [saving], dan [error].
```

**`fun forget() {`**

```text
Dipanggil saat keluar: hapus salinan profil dan foto dari tampilan. Data di server tidak disentuh.
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/ScheduleController.kt

**`internal class ScheduleController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-3 setelah DraftSuggestionController
dan TaskController] Seluruh logic domain Jadwal ("Jadwal Hari Ini" di Beranda dan layar Jadwal:
daftar `scheduleEntries`, tambah, ubah, hapus) DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt
(logic nol diubah). Perubahan mekanis saja: `viewModelScope` → parameter `scope` (diisi
AppViewModel dengan viewModelScope — umur sama).
ScheduleEntry LOKAL-SAJA (tidak ikut sinkron, tanpa kalender/notifikasi) — alasannya di
Entities.kt/AppRepository.kt. Domain ini TIDAK punya hubungan dengan Tugas (Task) selain
sama-sama tampil di layar Jadwal.
AppViewModel TETAP jadi pintu depan: nama publik lama (scheduleEntries, addScheduleEntry,
updateScheduleEntry, deleteScheduleEntry) dipertahankan sebagai delegasi satu-baris, jadi NOL
layar/UI yang perlu diubah. Kelas ini `internal` & TANPA blok init (kelas bug init-order
v2.2.63 tidak bisa terulang).
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/SearchController.kt

**`data class SearchResult(val id: String, val type: String, val title: String, val subtitle:`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] Logic pencarian universal (Ruang Kerja, Bab, Materi
sekaligus) DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol diubah).
`SearchResult` tadinya nested di AppViewModel (`AppViewModel.SearchResult`); kini top-level di paket
ini supaya controller tidak bergantung ke AppViewModel. Pemakainya (SearchScreen.kt) ikut disesuaikan.
Kelas ini `internal`, tanpa state, tanpa blok init.
```

**`val mats = materialStore.allMaterialsOnce().filter { it.title.contains(q, true) || it.cont`**

```text
Hasil materi diarahkan ke ID BAB-nya (bukan ID materi), soalnya materi nggak punya
layar sendiri — bukanya lewat tab Materi di ChapterDetailScreen.
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/TaskController.kt

**`internal class TaskController(`**

```text
[BARU, 28 Nov — audit SOLID Kelompok C #10 (SRP), domain ke-2 setelah DraftSuggestionController]
Seluruh logic domain Tugas — daftar tugas (`tasks`), pesan error (`taskError`), tambah, ubah
status, hapus, sinkron kalender (Google / on-device), pengingat notifikasi, dan tanda Favorit
tugas — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol diubah) ke kelas
ini. Perubahan mekanis saja: `viewModelScope.launch` → `scope.launch` (parameter `scope` diisi
AppViewModel dengan viewModelScope — umur sama) dan `getApplication<Application>()` → `app`
(parameter konstruktor; dulu dipanggil ulang di tiap fungsi).
AppViewModel TETAP jadi pintu depan: semua nama publik lama (tasks, taskError, addTask, dst)
dipertahankan sebagai delegasi satu-baris, jadi NOL layar/UI yang perlu diubah.
Kelas ini `internal` & TANPA blok init — tidak ada coroutine yang jalan di konstruktor
(`tasks` hanya `stateIn(WhileSubscribed)`, mulai mengalir saat ada yang mengumpulkan), jadi
kelas bug init-order v2.2.63 tidak bisa terulang.
```

**`val tasks = taskStore.tasks().stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyLi`**

```text
── Tasks ─────────────────────────────────────────────
```

**`fun addTask(`**

```text
═══ HUBUNGAN DeviceCalendarService / GoogleCalendarService / NotificationHelper (audit item 3,
28 Sep — ditulis biar keputusan ini eksplisit, bukan cuma kesimpulan diam-diam dari kode
yang kebetulan begini) ═══
Tiga hal ini SENGAJA independen satu sama lain, bukan kebetulan/belum sempat disatuin:
- DeviceCalendarService (on-device) & GoogleCalendarService (akun Google) = buat VISIBILITAS —
biar tugas keliatan di app Kalender HP/Google Calendar user, di antara jadwal lain
mereka. Reminder BAWAAN dua-duanya (CalendarContract.Reminders / reminders.overrides)
ini best-effort: yang beneran nampilin notifnya itu app Kalender/OS (on-device) atau
infra Google (akun Google) — BUKAN kode RKR. RKR nulis permintaannya, tapi nggak bisa
jamin kapan/apakah itu beneran muncul (bisa ketunda kebijakan baterai OEM, dll — laporan
William soal "pengingat kalender nggak muncul" ini asalnya dari sini, bukan bug nulis
data). GoogleCalendarService relatif LEBIH bisa diandalkan (infra Google), DeviceCalendarService
PALING nggak pasti (tergantung app Kalender & pengaturan baterai HP masing-masing).
- NotificationHelper = satu-satunya yang RKR BENERAN bisa jamin: AlarmManager dijadwalin
& dieksekusi oleh kode RKR sendiri, independen total dari ada/nggaknya sinkron kalender.
Makanya toggle "Sinkron ke Kalender" & "Ingatkan Aku" di TaskScreen.kt SENGAJA terpisah
(bukan satu jadi otomatis nyalain yang lain) — orang yang cuma mau tugasnya keliatan di
kalender tanpa notif RKU tambahan tetap bisa milih itu doang. TaskScreen.kt kasih hint
ke user pas Sinkron ke Kalender aktif tapi Ingatkan Aku belum (lihat SyncToggleRow kedua),
ngarahin ke jalur yang beneran bisa dijamin RKR.
Login = PREFERENSI pakai Google Calendar kalau bisa, BUKAN komitmen mutlak — kalau
googleAccessToken gagal didapat (offline dll, lihat ensureGoogleCalendarAccess di
TaskScreen.kt), jalur turun ke DeviceCalendarService on-device, SAMA kayak user yang logout.
DeviceCalendarService TIDAK boleh dihapus selama masih ada kemungkinan ini (fitur offline
bergantung penuh ke sana).
[FIX] wsId dulu gak ada di parameter sama sekali — Task.workspaceId jadi SELALU null,
padahal buildWorkspaceExportFile()/buildWorkspaceReportPdf() sudah nge-filter tugas
pakai field ini (`it.workspaceId == wsId`). Efeknya ekspor & Laporan Belajar per-Ruang-
Kerja gak akan PERNAH menyertakan tugas apa pun, tanpa error/tanda apa-apa. wsId dibuat
opsional (default null) — tetap boleh bikin tugas tanpa kaitin ke Ruang Kerja manapun.
```

**`if (googleAccessToken != null) {`**

```text
[BARU] googleAccessToken cuma keisi kalau user login DAN udah authorize scope
Calendar (lihat TaskScreen.kt: ensureGoogleCalendarAccess) — kalau nggak login,
tetap jalan kayak sebelumnya lewat DeviceCalendarService (kalender on-device).
```

**`fun toggleTask(t: Task) = setStatus(t, if (t.status == 2) 0 else 2)`**

```text
Ketukan pada lingkaran: selesai, atau batal selesai.
```

**`fun toggleTaskProgress(t: Task) = setStatus(t, if (t.status == 1) 0 else 1)`**

```text
Lewat menu: tandai sedang dikerjakan, atau batalkan tanda itu.
```

**`if (t.googleCalendarEventId != null) {`**

```text
[BARU] googleAccessToken di sini didapat best-effort/diam-diam (lihat
GoogleCalendarAuth.getAccessTokenSilently) — kalau gagal/null, event Google
Calendar-nya dibiarin nyangkut (gak nge-block hapus tugasnya sendiri), sama
persis semangatnya kayak catch(_:Exception){} di bawah buat jalur on-device.
```

**`fun toggleCalendarSync(t: Task, googleAccessToken: String? = null) = scope.launch {`**

```text
Toggle sinkron kalender buat tugas yang udah ada. Kalau googleAccessToken ada, sinkron
ke Google Calendar akun user; kalau nggak, fallback ke kalender on-device kayak sebelumnya.
```

**`fun toggleReminder(t: Task) = scope.launch {`**

```text
Toggle pengingat notifikasi lokal buat tugas yang udah ada. Butuh deadline.
```

**`fun toggleFavoriteTask(t: Task) = scope.launch { taskStore.updateTask(t.copy(favorited = !`**

```text
── Favorit (tanda favorit tugas; layar Favorit yang memfilter `tasks` — lihat catatan di AppViewModel) ──
```

## app/src/main/kotlin/com/ruangkerja/companion/viewmodel/WorkspaceController.kt

**`internal class WorkspaceController(`**

```text
[BARU, 29 Nov — audit SOLID Kelompok C #10 (SRP)] Logic Ruang Kerja — daftar (`workspaces`), tambah, ubah,
hapus, pin, duplikat — DIPOTONG-TEMPEL apa adanya dari AppViewModel.kt (komentar & logic nol diubah).
Perubahan mekanis: `viewModelScope` → parameter `scope`; `copyChapterDeep(...)` dipanggil lewat
`ChapterController` (v2.2.78 memakai lambda; diganti 29 Nov saat domain Bab dipecah).
SENGAJA TIDAK ikut pindah dan tetap di AppViewModel: `isReady`, `drafts`, `suggestionHistory`,
`deleteDraft`, `upsertDraft` (domain Draft, kebetulan berada di blok yang sama), serta
`toggleFavoriteWorkspace` (Favorit) dan `selectWorkspace` (bagian Chapters).
Kelas ini `internal`, TANPA blok init.
```

**`fun updateWorkspace(w: Workspace) = scope.launch { workspaceStore.insertWorkspace(w) }`**

```text
`insertWorkspace` di LocalStorage sifatnya upsert (replace by id), jadi update generik
(ubah nama/warna) cukup lewat ini — nggak perlu method updateWorkspace terpisah.
```

## app/src/test/kotlin/com/ruangkerja/companion/auth/AuthInputTest.kt

**`class AuthInputTest {`**

```text
[BARU, 8 Des — v2.2.118, login baru] Aturan murni masukan login. Belum dijalankan di sandbox (tanpa compiler);
jalankan `./gradlew :app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/auth/GoogleNonceTest.kt

**`class GoogleNonceTest {`**

```text
[BARU, 10 Des — audit keamanan A-1 dan A-4] Nonce masuk dengan Google (ke Google: hash SHA-256 heksadesimal; ke
Supabase: nonce mentah) dan penyamaran token pada `AuthUser.toString()`.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/db/BackgroundDataReaderTest.kt

**`class BackgroundDataReaderTest {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 7] Menjaga dua hal pada [FileBackgroundDataReader]: nama berkasnya sama dengan
yang ditulis [LocalStorage] (jadi receiver alarm tidak diam-diam membaca berkas yang salah), dan aturan berkas
belum ada = daftar kosong, berkas rusak = pengecualian. Context di-mock seperti `LocalStorageTest`.
CATATAN JUJUR: ditulis tanpa compiler; jalankan `./gradlew test` untuk memastikan.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/db/CrudStoreTest.kt

**`class CrudStoreTest {`**

```text
[BARU, 5 Des — audit SOLID OCP] Perilaku CrudStore: tiap operasi harus sama dengan kode salin-tempel lama di
LocalStorage (hapus duplikat id hanya pada insertReplacing, upsert menambah bila belum ada, berkas ditulis lebih dulu
lalu memori, kegagalan tulis tidak membatalkan pembaruan memori). Penulis berkas diganti catatan sederhana.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/db/LocalStorageAuditFixTest.kt

**`class LocalStorageAuditFixTest {`**

```text
[BARU, 10 Des — audit keamanan D-01 dan D-03] Dua perbaikan di lapis penyimpanan:
1. Memasukkan materi atau tugas dengan id yang sudah ada harus mengganti, bukan menggandakan (jalur pemulihan cadangan).
2. Mengosongkan seluruh data lokal saat ganti akun harus ikut mengosongkan saran draf.
Context di-mock seperti LocalStorageTest (LocalStorage hanya memakai `filesDir`).
```

## app/src/test/kotlin/com/ruangkerja/companion/data/db/LocalStorageTest.kt

**`class LocalStorageTest {`**

```text
[BARU, 29 Okt — audit Tahap 3] Unit test PERTAMA di proyek ini — nutup sebagian gap "nol test
coverage" dari laporan audit, fokus ke LocalStorage dulu karena itu lapisan paling berisiko
(satu-satunya jalur persistensi data user) DAN baru aja diubah buat fix B1 (tulis atomik +
quarantine file korup, lihat LocalStorage.kt). Belum nutup semua fungsi LocalStorage — ini
putaran pertama, fokus ke perilaku yang BARU diubah + roundtrip dasar, bukan audit lengkap.
Context di-mock (BUKAN Robolectric) karena LocalStorage cuma nyentuh context.filesDir doang
(lihat constructor-nya) — gak butuh simulasi Android framework penuh.
CATATAN JUJUR: file ini ditulis & ditelusuri manual tanpa compiler (sandbox nggak bisa
./gradlew), sama kayak semua perbaikan lain di putaran audit ini — WAJIB dijalanin
(./gradlew test) di AndroidIDE buat mastiin beneran lulus, bukan diasumsikan lulus dari sini.
```

**`val storage = LocalStorage(context)`**

```text
[BARU, 29 Nov — audit lapis data] 60 insert yang berjalan serentak di thread IO. Tanpa kunci tulis, dua insert
yang tumpang tindih membaca daftar lama yang sama lalu saling menimpa (lost update), sehingga jumlah akhir < 60.
```

**`val storage2 = LocalStorage(context)`**

```text
LocalStorage baru dari context yang SAMA (dir temp yang sama) — simulasikan app
ditutup lalu dibuka lagi, baca ulang dari disk dari nol.
```

**`File(dir, "workspaces.json").writeText("{ ini bukan json valid sama sekali !!!")`**

```text
Simulasikan file korup: proses mati di tengah nulis sebelum fix writeAtomic() ada,
atau korup karena sebab lain apa pun — isinya bukan JSON valid.
```

**`storage.insertWorkspace(Workspace(name = "Fisika"))`**

```text
Insert baru setelah quarantine — harus nulis ke workspaces.json yang "bersih" (slot
yang sah, bukan nimpa file korup yang masih mungkin dipulihkan manual).
```

**`storage.updateChatMessage(msg.copy(text = "Halo"), persist = false)`**

```text
Potongan token di antara dua checkpoint: memori terbarui, file TIDAK ditulis ulang.
```

**`storage.updateChatMessage(msg.copy(text = "Halo dunia", status = "COMPLETED"))`**

```text
Checkpoint berikutnya (persist default) menulis isi terbaru ke disk.
```

**`val reloaded = LocalStorage(context)`**

```text
Dimuat ulang dari disk: satu pesan saja (id tidak dobel), isinya yang terakhir.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/db/WriteFailureTest.kt

**`class WriteFailureTest {`**

```text
[BARU, 5 Des — audit fondasi data] Kegagalan menulis berkas dan penghapusan bertingkat yang berhenti di
kegagalan pertama. Kegagalan tulis disimulasikan dengan membuat DIREKTORI bernama "<berkas>.tmp": penulisan
sementara (writeAtomic) lalu gagal dengan galat I/O, tanpa bergantung pada izin berkas (berlaku juga bila tes
dijalankan sebagai root). Context di-mock seperti LocalStorageTest.
```

**`assertTrue(storage.materialsOnce("c1").isEmpty())`**

```text
Anak (materi) sudah terhapus, induk (Bab) sengaja terakhir dan masih utuh di memori dan di disk.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/profile/ProfileModelsTest.kt

**`class ProfileModelsTest {`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Aturan murni profil: merapikan nama, nama depan untuk sapaan, huruf avatar,
kelayakan URL foto, dan faktor pengecilan gambar. Tanpa Android dan tanpa jaringan.
Belum dijalankan di sandbox (tanpa compiler); jalankan `./gradlew :app:testDebugUnitTest`.
```

**`for (side in listOf(257, 511, 512, 700, 1500, 4000)) {`**

```text
Sisi terpanjang setelah dikecilkan selalu >= target selama gambar aslinya >= target.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/sync/FileSyncMetaStoreTest.kt

**`class FileSyncMetaStoreTest {`**

```text
[BARU, 10 Des — audit keamanan D-07] Berkas bookkeeping sinkron harus ditulis atomik, dan berkas yang rusak tidak
boleh ditimpa diam-diam: ia dipindahkan ke "<nama>.corrupt-<waktu>" (maksimal 3 disimpan).
```

**`(1..5).forEach { File(dir, "sync_meta.json.corrupt-${1000000000000L + it}").writeText("lam`**

```text
Lima berkas karantina lama dengan stempel waktu berbeda, lalu satu berkas rusak baru.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/sync/SyncPagingTest.kt

**`class SyncPagingTest {`**

```text
[BARU, 11 Des — audit kesiapan skala S-1] Paginasi penarikan sinkron. Dulu satu permintaan tanpa batas: pengguna dengan
baris lebih banyak daripada "Max rows" server menerima sebagian data, dan penanda sinkron tetap maju. Yang diuji di sini
hanya logika halaman ([forEachPage]); pemanggilan Supabase-nya tidak bisa diuji unit.
```

**`private class FakeServer(val total: Int) {`**

```text
Server palsu: menyimpan [total] baris bernomor 0 sampai total-1 dan melayani rentang yang diminta.
```

## app/src/test/kotlin/com/ruangkerja/companion/data/sync/SyncStepsTest.kt

**`class SyncStepsTest {`**

```text
[BARU, 5 Des — audit SOLID OCP] Daftar langkah sinkron tidak boleh berubah diam-diam: urutannya mengikuti foreign
key di supabase/schema.sql, dan tiap entitas tombstone harus punya tepat satu langkah (bila tidak, tombstone entitas
itu dilewati tanpa kabar). Hanya deskriptor yang diuji; push dan pull butuh klien Supabase dan tidak bisa diuji unit.
```

## app/src/test/kotlin/com/ruangkerja/companion/editor/controller/AiResultValidationTest.kt

**`class AiResultValidationTest {`**

```text
[BARU, 22 Des] Uji pengaman validasi hasil aksi tulis-ulang AI (lihat AiResultValidation.kt). Jalankan: `./gradlew :app:testDebugUnitTest`.
```

**`val result = "Pada suatu tahun, perusahaan ini mencatat beberapa transaksi dengan nilai to`**

```text
Panjang dijaga kira-kira sama (bahkan lebih panjang) dari aslinya, tapi semua angka
diganti kata — mensimulasikan kasus nyata "0-Dimensional" jadi "-Dimensional" di
catatan AiPrompts.kt: penyusutan BUKAN satu-satunya gejala "meringkas diam-diam".
```

## app/src/test/kotlin/com/ruangkerja/companion/editor/controller/AiTextChunkerTest.kt

**`class AiTextChunkerTest {`**

```text
[BARU, 21 Des — v2.2.144] Uji pemecah teks aksi AI (AiTextChunker.kt). Fungsi murni, tanpa Context.
Belum dijalankan di Gradle (tidak ada Gradle di tempat penulisan); jalankan `./gradlew :app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/editor/controller/AiTextPrepTest.kt

**`class AiTextPrepTest {`**

```text
[BARU, 21 Des — v2.2.146] Uji pembuang alamat tautan sebelum teks dikirim ke AI. Jalankan: `./gradlew :app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/editor/core/MarkdownStyleCodecTest.kt

**`class MarkdownStyleCodecTest {`**

```text
[BARU, 15 Des — v2.2.132] Tes regresi untuk force close saat membuka materi hasil impor halaman web
(IndexOutOfBoundsException di markdownToStyledText, laporan galat v2.2.131) dan untuk garis bawah pada
nama berkas/URL. Murni JVM. Belum dijalankan di sandbox (tanpa compiler); jalankan `:app:testDebugUnitTest`.
```

**`val md = "**pembuka tanpa penutup\n\n## Judul\nisi **tebal**"`**

```text
Sebelum perbaikan: "**" di baris 0 berpasangan dengan "**" di baris 3, menelan tiga newline,
lalu lineStartOffsets[2] melempar IndexOutOfBoundsException untuk baris heading.
```

## app/src/test/kotlin/com/ruangkerja/companion/network/AiPromptsChatSystemTest.kt

**`class AiPromptsChatSystemTest {`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] Nama pengguna di prompt Diskusi: opsional, dirapikan, dan selalu disertai aturan
"sebut hanya bila wajar". [UBAH, 22 Des] 2 tes baru ditambah untuk perbaikan jatah konteks (lihat AiPrompts.chatSystem).
Dijalankan & LULUS di sandbox lewat kotlinc murni (AiPrompts.kt + MindMapCategories.kt + TextCondenser.kt +
MindMapCondenser.kt tidak punya dependency Android/Compose) — bukan lagi "belum dijalankan"; tetap jalankan
`./gradlew :app:testDebugUnitTest` di AndroidIDE untuk konfirmasi penuh (classpath modul sebenarnya).
```

**`@Test`**

```text
[BARU, 22 Des — perbaikan T3 audit-menyeluruh-21des2026.md] ctx.take(600) SEBELUMNYA membuang
hampir seluruh hasil RAG (sampai 5 kutipan x 900 karakter = ~4500 karakter, lihat
DiskusiController.buildRagContext) sebelum sampai ke AI. 2 tes berikut membuktikan jatah baru
(CHAT_CONTEXT_MAX_CHARS) benar-benar dipakai, dan tetap ADA batas (bukan tanpa batas sama sekali).
```

## app/src/test/kotlin/com/ruangkerja/companion/network/CrashReportUploaderTest.kt

**`class CrashReportUploaderTest {`**

```text
[BARU, 13 Des — v2.2.129] Bentuk permintaan ke Supabase dan pemetaan kode HTTP. Kunci di bawah ini PALSU (hanya untuk
menguji format). Murni JVM, tanpa jaringan. Belum dijalankan di sandbox (tanpa compiler).
```

## app/src/test/kotlin/com/ruangkerja/companion/network/EmbeddingRouteTest.kt

**`class EmbeddingRouteTest {`**

```text
[BARU, 14 Des — v2.2.130, audit keamanan N-1] Kunci sendiri non-Gemini tidak boleh lagi jatuh ke `ai-proxy` untuk
embedding. Murni JVM. Belum dijalankan di sandbox (tanpa compiler); jalankan `:app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/network/HttpClientsTest.kt

**`class HttpClientsTest {`**

```text
[BARU, 30 Nov — audit SOLID DIP, langkah 1] Menjaga dua hal: batas waktu tiap klien SAMA dengan sebelum disatukan,
dan ketiga klien berbagi connection pool + dispatcher (itu inti penyatuannya). Murni JVM, tanpa jaringan.
Belum dijalankan di sandbox (tanpa compiler); jalankan `./gradlew :app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/notification/ReceiverRulesTest.kt

**`class ReceiverRulesTest {`**

```text
[BARU, 4 Des — audit SOLID DIP, langkah 7] Mengunci aturan keputusan receiver alarm (ReceiverRules.kt) tanpa Android.
Aturan "saran layak diberi notifikasi" punya riwayat perbaikan (masukan 17 Okt: jangan menagih draf yang baru disimpan
atau sedang ditunda), jadi tiap cabangnya diuji.
CATATAN JUJUR: ditulis tanpa compiler; jalankan `./gradlew test` untuk memastikan.
```

## app/src/test/kotlin/com/ruangkerja/companion/ocr/OcrTextCleanerTest.kt

**`class OcrTextCleanerTest {`**

```text
[BARU, 23 Des — rencana "Rapikan OCR PDF" bagian A] Uji OcrTextCleaner. Jalankan: `./gradlew :app:testDebugUnitTest`.
```

**`val raw = "1. Bab Satu\n2. Bab Dua\n2. Bab Tiga"`**

```text
Pola sama seperti fixListNumbering() yang dipakai ulang di sini — buktikan benar-benar terpanggil.
```

**`assertTrue(result.contains("3. Bab Tiga"))`**

```text
dirapikan dari "2." duplikat jadi "3." berurutan
```

## app/src/test/kotlin/com/ruangkerja/companion/rag/ChunkRetrievalTest.kt

**`class ChunkRetrievalTest {`**

```text
[BARU, 11 Nov — "PLANNING IMPLEMENTASI RKR: PERBAIKAN RAG, CHUNKING, DAN AUTOMATIC EMBEDDING"
§2] Unit test buat chunkText() — 10 skenario persis sesuai daftar di dokumen. Cuma nguji
chunkText() (satu-satunya fungsi yang eksplisit diminta diuji; topKSimilar()/cosineSimilarity()
tidak disentuh perbaikan ini jadi tidak ditambah test baru di sini). Tidak butuh mock/Context
apa pun — ChunkRetrieval.kt murni PURE FUNCTION (lihat komentar header file itu sendiri),
malah lebih sederhana dari LocalStorageTest.kt yang masih perlu mock Context.
CATATAN JUJUR (sama kayak LocalStorageTest.kt): file ini ditulis & ditelusuri manual tanpa
compiler — sandbox tempat ini ditulis tidak punya Android SDK/Gradle cache sama sekali
(sdk.dir di local.properties nunjuk ke path di HP, bukan ke sandbox ini), jadi ./gradlew
sama sekali tidak bisa dijalankan dari sini. WAJIB dijalankan (`./gradlew :app:testDebugUnitTest`)
di AndroidIDE buat mastiin beneran lulus, bukan diasumsikan lulus dari sini.
```

**`@Test`**

```text
1. Input kosong menghasilkan list kosong.
```

**`@Test`**

```text
2. Input satu paragraf pendek menghasilkan satu chunk.
```

**`@Test`**

```text
3. Beberapa paragraf dapat digabungkan.
```

**`@Test`**

```text
4. Paragraf tunggal yang panjang berhasil dipecah.
```

**`val longParagraph = repeatWord("kata", 300)`**

```text
1 "paragraf" (tanpa baris kosong di tengah) > 900 karakter.
```

**`@Test`**

```text
5. Tidak ada chunk yang melebihi 900 karakter.
```

**`append(repeatWord("alpha", 300))`**

```text
paragraf super panjang, tanpa baris kosong
```

**`@Test`**

```text
6. Tidak ada kata yang hilang akibat pemotongan.
```

**`val rejoinedTokens = result.joinToString(" ").split(Regex("\\s+")).filter { it.isNotBlank(`**

```text
Tokenisasi ulang hasilnya (bukan .contains() mentah — "kata1" adalah substring dari
"kata10"/"kata11"/dst, jadi .contains() doang bisa salah lolos walau katanya beneran
hilang). Cek keanggotaan token PERSIS sebagai gantinya.
```

**`@Test`**

```text
7. Urutan isi materi tetap dipertahankan.
```

**`@Test`**

```text
8. Teks yang hanya berisi spasi tidak menghasilkan chunk.
```

**`@Test`**

```text
9. Teks dengan karakter Unicode dan bahasa Indonesia tetap diproses.
```

**`assertTrue(result[0].contains("📚"))`**

```text
emoji buku, cek surrogate pair utuh
```

**`@Test`**

```text
10. Paragraf yang sangat panjang tanpa spasi tetap bisa diproses tanpa crash.
```

**`val text = "a".repeat(5000)`**

```text
1 "kata" raksasa — tidak ada spasi/baris baru/tanda baca sama sekali, jadi
findBreakPoint() pasti gagal nemu titik potong dan harus jatuh ke safeCharCut().
```

## app/src/test/kotlin/com/ruangkerja/companion/ui/assets/RkrAssetResourcesTest.kt

**`class RkrAssetResourcesTest {`**

```text
[BARU, 6 Des — v2.2.112] Menjaga konvensi resource aset RKR (dibaca langsung dari src/main/res,
jadi tidak butuh perangkat): nama snake_case, tanpa duplikat nama beda format (PNG/WebP),
ikon bergaris putih (siap di-tint), ilustrasi hanya memakai 6 warna yang dipetakan palet,
Content Preview raster hanya di drawable-xhdpi dan hanya WebP.
```

## app/src/test/kotlin/com/ruangkerja/companion/ui/assets/RkrIllustrationPaletteTest.kt

**`class RkrIllustrationPaletteTest {`**

```text
[BARU, 6 Des — v2.2.112] Pemetaan warna ilustrasi Empty State ke token tema + penyalinan ImageVector.
```

## app/src/test/kotlin/com/ruangkerja/companion/ui/components/ReadModeTest.kt

**`class ReadModeTest {`**

```text
[BARU, 15 Des — v2.2.131, mode baca] Aturan kapan Materi dan Draf dibuka dalam mode baca. Murni JVM.
Belum dijalankan di sandbox (tanpa compiler); jalankan `:app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/ui/theme/ThemeContrastTest.kt

**`class ThemeContrastTest {`**

```text
[BARU, 17 Des — v2.2.133, audit UI U-2] Mengunci kontras WCAG 2.1 AA (4,5:1 untuk teks, tombol,
dan ikon bermakna) pada pasangan warna tema, supaya perubahan palet di kemudian hari tidak
diam-diam menurunkannya lagi. Murni JVM. Belum dijalankan di sandbox (tanpa compiler);
jalankan `:app:testDebugUnitTest`.
```

**`private fun over(fg: Color, bg: Color, alpha: Float): Color = Color(`**

```text
fg dengan alpha di atas bg (campuran per kanal, seperti Compose).
```

**`private val onPrimaryDark = Color(0xFF191919)`**

```text
sama dengan onPrimary skema gelap di Theme.kt
```

## app/src/test/kotlin/com/ruangkerja/companion/util/BoundedReadTest.kt

**`class BoundedReadTest {`**

```text
[BARU, 9 Des — v2.2.121] Batas ukuran baca impor cadangan (audit pra-rilis S-4). Belum dijalankan di sandbox (tanpa compiler).
```

## app/src/test/kotlin/com/ruangkerja/companion/util/CrashReportStoreTest.kt

**`class CrashReportStoreTest {`**

```text
[BARU, 13 Des — v2.2.129] Antrean laporan galat: simpan/baca, batas 3 berkas (yang tertua dibuang), berkas rusak tidak
membuat galat, dan penulisan tidak menyisakan berkas sementara. Belum dijalankan di sandbox (tanpa compiler).
```

## app/src/test/kotlin/com/ruangkerja/companion/util/CrashReportTest.kt

**`class CrashReportTest {`**

```text
[BARU, 13 Des — v2.2.129] Menjaga janji privasi laporan galat: jejak hanya berisi nama kelas dan baris tumpukan,
TIDAK pernah pesan galat; ukuran selalu di bawah batas server; nama field cocok dengan parameter fungsi RPC.
Murni JVM. Belum dijalankan di sandbox (tanpa compiler); jalankan `:app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/util/MindMapCondenserTest.kt

**`class MindMapCondenserTest {`**

```text
[BARU, 21 Des — v2.2.145] Uji pemadat materi Mind Map (MindMapCondenser.kt) dan perakitnya (MindMapSource.build).
Fungsi murni, tanpa Context. Jalankan dengan `./gradlew :app:testDebugUnitTest`.
```

**`assertTrue((1..40).all { out.contains("BAB A$it") })`**

```text
40 judul pendek harus lebih dulu muat daripada kalimat rincian mana pun.
```

## app/src/test/kotlin/com/ruangkerja/companion/util/TextCondenserTest.kt

**`class TextCondenserTest {`**

```text
[BARU, 22 Des — v2.2.147] Uji TextCondenser (pemadat satu teks untuk Ringkasan, Flashcard, Bab dari teks).
Fungsi murni, tanpa Context. Jalankan dengan `./gradlew :app:testDebugUnitTest`.
```

**`assertTrue(Regex("bagian (1[8-9]\\d|200)").containsMatchIn(out))`**

```text
Kalimat pertama tersebar merata, jadi minimal satu dari sepersepuluh bagian terakhir harus ikut.
```

**`assertTrue(Regex("bagian ([1-9]|1\\d|20)\\b").containsMatchIn(out))`**

```text
Dan satu dari sepersepuluh bagian pertama.
```

## app/src/test/kotlin/com/ruangkerja/companion/viewmodel/AccountDeletionControllerTest.kt

**`class AccountDeletionControllerTest {`**

```text
[BARU, 7 Des — v2.2.116, hapus akun] AccountDeletionController diuji dengan pengganti `CloudSync` (tanpa Supabase dan
jaringan). Scope memakai Dispatchers.Unconfined seperti tes controller lain; [FakeCloud.gate] menahan permintaan
supaya keadaan "sedang menghapus" bisa diperiksa. Belum dijalankan di sandbox (tanpa compiler);
jalankan `./gradlew :app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/viewmodel/FlashcardControllerTest.kt

**`class FlashcardControllerTest {`**

```text
[BARU, 2 Des — DIP langkah 3] FlashcardController diuji dengan penyimpanan dan penghasil flashcard palsu:
tanpa LocalStorage, tanpa jaringan, tanpa Context.
```

## app/src/test/kotlin/com/ruangkerja/companion/viewmodel/LoginControllerTest.kt

**`class LoginControllerTest {`**

```text
[BARU, 8 Des — v2.2.118, login baru] LoginController diuji dengan pengganti `AuthSession` (tanpa Supabase dan jaringan).
Scope memakai Dispatchers.Unconfined seperti tes controller lain. Belum dijalankan di sandbox (tanpa compiler);
jalankan `./gradlew :app:testDebugUnitTest`.
```

## app/src/test/kotlin/com/ruangkerja/companion/viewmodel/ProfileControllerTest.kt

**`class ProfileControllerTest {`**

```text
[BARU, 6 Des — v2.2.111, halaman Akun] ProfileController diuji tanpa Supabase, SharedPreferences, maupun jaringan:
cukup tiga pengganti (server, salinan lokal, pengunduh foto). Scope memakai Dispatchers.Unconfined seperti tes
controller lain, sehingga setiap `launch` selesai sebelum pemanggilnya kembali kecuali sengaja ditahan ([gate]).
Belum dijalankan di sandbox (tanpa compiler); jalankan `./gradlew :app:testDebugUnitTest`.
```

**`var ignoreUpdate = false`**

```text
true = server menerima perintah tetapi tidak mengubah baris (mis. RLS menolak diam-diam).
```

## app/src/test/kotlin/com/ruangkerja/companion/viewmodel/ScheduleControllerTest.kt

**`class ScheduleControllerTest {`**

```text
[BARU, 1 Des — DIP langkah 2] Bukti bahwa controller kini dapat diuji tanpa LocalStorage/berkas:
ScheduleController hanya bergantung pada antarmuka ScheduleStore, jadi cukup diberi implementasi palsu.
```

## app/src/main/kotlin/com/ruangkerja/companion/ocr/PdfTableLayout.kt

```
Tabel dikenali dari posisi kata: minimal 3 baris bernominal dan 2 kolom angka (dikelompokkan menurut
tepi kanan). Kalimat panjang atau daftar soal sengaja tidak dijadikan tabel. Ambang jarak dinyatakan
sebagai kelipatan ukuran huruf. Pengecualian: jurnal dua baris (debet lalu kredit) dan daftar
bernomor berurutan minimal 8 baris. Diuji dengan koordinat pdfplumber; koordinat PdfBox di perangkat
bisa sedikit berbeda.
```

## app/src/main/kotlin/com/ruangkerja/companion/ocr/PdfGridLayout.kt

```
Garis tabel Word berupa kotak isian tipis, jadi kotak tipis yang diisi dihitung sebagai garis. Bingkai
tanpa pembagi kolom diabaikan. Tabel dibatalkan bila satu sel melintasi beberapa kolom dan diakhiri
nominal: garis tegak yang ada diperpanjang ke bawah dulu; kalau tetap begitu, dibaca lewat
PdfTableLayout. Baris judul dua sisi dikenali dari Debet/Kredit yang berselang-seling, supaya baris
isi seperti "Debet Debet Kredit" tidak dianggap judul. Halaman berotasi tidak dibaca garisnya.
```

## Jatah token Diskusi (v2.2.174, ai-proxy v64)

```
Diskusi dihitung per token, fitur AI lain tetap per permintaan. Angka batas ada di server
(usage/tokens.ts, DAILY_DISKUSI_TOKEN_CAP). Field stats "diskusi" boleh kosong supaya aplikasi
tetap jalan bila server dikembalikan ke v63. Embedding dikirim per 100 potongan karena Gemini
menolak lebih dari 100 teks dalam satu batch.
```

## Saringan pendaftaran (v2.2.175)
Penolakan dilakukan di server lewat hook "Before User Created" karena pemeriksaan di aplikasi bisa dilewati. Aturan tanda + dan titik Gmail hanya untuk pendaftaran email; akun Google sudah diverifikasi Google. Daftar domain dipatok ke commit 5eb01f8 disposable-email-domains. Teks pesan hook dikenali `describeAuthError`, jadi keduanya harus diubah bersamaan.

## Tarik untuk muat ulang (v2.2.176)
`SyncRefreshBox` dipasang per rute, bukan di seluruh NavHost, supaya editor dan Diskusi tidak ikut tersinkron saat ditarik. Status putarnya dipegang sendiri, bukan dari `syncLoading`, agar sinkron otomatis tidak memunculkan lingkaran dan lingkaran tidak macet bila sinkron selesai seketika. Keadaan kosong diberi `verticalScroll` karena tarikan hanya terbaca dari isi yang bisa digulir.

## Pesan galat (v2.2.177)
Teks mentah pengecualian hanya ditulis ke Logcat (tag `RKRAuth`, `RKRSync`), tidak ke layar. Kode `[16]` dari Google berjenis pembatalan tetapi sebenarnya penolakan akun, jadi diperiksa lebih dulu. Penyebab galat yang belum dikenali dilihat di Logcat.

## Pencarian Diskusi (v2.2.177)
Urutan dari kemiripan embedding dan dari kata kunci (BM25) digabung lewat reciprocal rank fusion, jadi kedua skor tidak perlu disamakan skalanya. Pertanyaan sebelumnya hanya ditempel bila pertanyaan baru terlihat sebagai lanjutan, supaya pergantian topik tidak tercemar.

`userMessage` meneruskan pesan hanya bila mengandung kata Indonesia dan tidak ada tanda teks teknis. Pesan buatan sendiri yang baru harus memenuhi syarat itu.

## Pilihan catatan dan indeks (v2.2.178)
Pilihan kosong berarti semua. Bila hanya sebagian dipilih, ringkasan Bagian tidak ikut dikirim karena isinya bisa berasal dari catatan lain; catatan terpilih yang belum terindeks dikirim langsung. Flashcard tetap memakai ringkasan Bagian.

Indeks ditunda karena editor menyimpan otomatis setiap jeda mengetik. Embedding potongan yang teksnya sama dipakai ulang.

## Tabel editor dan cache Markdown (v2.2.178)
Hanya sel aktif yang memakai `BasicTextField`; sisanya `Text`, karena ratusan kolom isian sekaligus adalah beban utama. `Block.markdownCache` memakai `derivedStateOf` hanya untuk blok Text dan Table yang seluruh isinya berupa state Compose. Blok Quote tidak di-cache karena `RichTextState` tidak menjamin setiap perubahan gaya terpantau.

`SelectionContainer` Diskusi membungkus seluruh `LazyColumn`. Pesan yang sudah jauh di luar layar dilepas dari komposisi, jadi pilihan hanya andal untuk pesan di sekitar layar.

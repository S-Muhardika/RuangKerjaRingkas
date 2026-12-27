# Panduan: Akun, sinkron, dan keamanan

Urutan pasang dan daftar tes v2.2.111 sampai v2.2.124. Kembali ke [versi terbaru dan daftar kategori](../PANDUAN_PASANG_DAN_TES.md).

## v2.2.124 — Kartu "Lanjutkan" tidak menyangkut sesudah pindah akun (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas berubah: `app/build.gradle`, `viewmodel/AppViewModel.kt`, `viewmodel/DraftSuggestionController.kt`, `CHANGELOG.md`, `docs/KEPUTUSAN.md`, dan panduan ini. Tidak ada berkas baru dan tidak ada tes baru.
Perintah: `./gradlew assembleDebug`. Titik rawan kompilasi: `switchAccount()` di `AppViewModel` kini berbentuk `accountSyncController.switchAccount().also { job -> job.invokeOnCompletion { ... } }` (tipe kembalian tetap `Job`), dan `resetStateBoundToAccount()` memanggil `draftSuggestions.resetForAccountSwitch()` yang baru.
Tes di HP:
1. Masuk dengan akun A, buka satu bab (kartu "Lanjutkan" di Beranda muncul).
2. Keluar, masuk dengan akun B, buka Akun, lalu ketuk "Pindah ke Akun Ini" dan konfirmasi. Sesudah sinkron selesai, kartu "Lanjutkan" harus hilang (atau tidak menampilkan bab akun A) tanpa menutup aplikasi.
3. Buka satu bab di akun B: kartu harus muncul lagi dengan bab itu.
4. Hapus satu bab dari HP lain dengan akun yang sama (atau tunggu data sinkron yang menghapusnya), sinkronkan di HP ini: kalau bab itu adalah bab terakhir dibuka, kartunya harus hilang.
5. Pop-up saran draf akun A tidak boleh muncul di akun B sesudah pindah akun.

## v2.2.123 — Sinkron per halaman (build sukses)
Menjalankan tes di HP: di AndroidIDE buka **Jalankan task**, cari `:app:testDebugUnitTest`, centang, lalu ketuk ▶ (jangan lewat Terminal: `aapt2` versi komputer tidak bisa jalan di HP). Berkas tambahan: `app/src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` (isi `mock-maker-subclass`) supaya tes yang memakai `mock()` dapat berjalan di AndroidIDE. Hasil pertama (11 Des): 156 tes, 138 lulus, 18 gagal; semuanya gagal karena Mockito tidak bisa memasang agen di JVM HP, bukan karena kode.
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: `data/sync/SyncPaging.kt`, `SyncPagingTest.kt`, `docs/audit/kesiapan-skala-dan-gerbang-akses-11des2026.md`.
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test` (tes baru: 8 di `SyncPagingTest`). Titik rawan kompilasi di `SyncSteps.kt`: impor `io.github.jan.supabase.postgrest.query.Order`, pemanggilan `order("updated_at", Order.ASCENDING)` dan `range(awal..akhir)` (rentang `LongRange`) di dalam `select { }`, serta pemakaian tipe `R` di dalam lambda pada fungsi `inline` `standardSyncStep`. Bila gagal, kirim lognya.
Tes di HP:
1. Sinkronkan seperti biasa dari halaman Akun: harus berhasil tanpa galat, data tidak berubah.
2. Ubah satu materi atau tugas, sinkronkan, lalu cek di HP kedua (atau setelah keluar dan masuk lagi di HP yang sama): perubahan harus sampai.
3. Opsional untuk menguji halaman sungguhan: ubah `PULL_PAGE_SIZE` di `SyncPaging.kt` dari 500 menjadi 2, build, keluar lalu masuk lagi dan sinkron. Seluruh ruang kerja, bab, materi, dan tugas harus muncul lengkap. Kembalikan ke 500 sesudahnya.
4. Dashboard Supabase: Settings > API > **Max rows** harus minimal 500 (bawaan 1000).

## v2.2.122 — Perbaikan audit keamanan: nonce Google, impor cadangan, pindah akun (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: `auth/GoogleNonce.kt`, `GoogleNonceTest.kt`, `LocalStorageAuditFixTest.kt`, `FileSyncMetaStoreTest.kt`, `docs/audit/keamanan-menyeluruh-10des2026.md`.
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test` (tes baru: 5 + 3 + 4). Titik rawan kompilasi: konstruktor sekunder `FileSyncMetaStore(File)`, `private companion object` di kelas itu, dan lambda `listFiles { ... }` di `SyncMetaStore.kt` serta tesnya. Bila gagal, kirim lognya.
Tes di HP:
1. Keluar, lalu Masuk dengan Google dengan opsi "Skip nonce checks" MASIH menyala: harus berhasil.
2. Dashboard Supabase: Authentication > Sign In / Providers > Google > matikan "Skip nonce checks" > Save. Keluar, lalu Masuk dengan Google lagi: harus berhasil. Bila muncul "Nonces mismatch", nyalakan kembali opsi itu dan kirim lognya; jangan dibiarkan mati.
3. Pulihkan cadangan tanpa menghapus apa pun lebih dulu: "Ekspor Data", lalu "Impor Data" memakai zip itu. Daftar materi dan tugas tidak boleh bertambah ganda.
4. (Bila punya dua akun) Akun A memiliki saran draf di Pusat Notifikasi; pindah ke akun B lewat "Pindah ke Akun Ini": Pusat Notifikasi akun B tidak boleh menampilkan saran milik akun A.

## v2.2.121 — Batas ukuran impor cadangan (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: `util/BoundedRead.kt`, `BoundedReadTest.kt`.
Tes di HP: di Pengaturan, jalankan "Ekspor Data" lalu "Impor Data" memakai zip hasil ekspor itu; data harus pulih seperti biasa. (Kasus zip sangat besar tidak perlu diuji manual; sudah dicakup tes unit.)

## v2.2.120 — Login PKCE, perbaikan audit pra-rilis (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Titik rawan kompilasi (belum bisa diperiksa di sandbox): `import io.github.jan.supabase.auth.FlowType` dan `flowType = FlowType.PKCE`. Bila gagal, kirim lognya.
**Dashboard:** Authentication > Sign In / Providers > Email: bila ada template email buatanmu sendiri, pastikan tetap memakai `{{ .ConfirmationURL }}`. Tidak ada Redirect URL baru.
Tes di HP (SEMUA tautan email harus dibuka di HP yang sama dengan yang meminta):
1. Daftar email, buka tautan konfirmasi di HP itu: aplikasi terbuka dan akun sudah masuk.
2. Lupa kata sandi, minta tautan, ketuk tautan di email pada HP yang sama: dialog "Buat Kata Sandi Baru" muncul. Simpan lalu masuk lagi dengan kata sandi baru. (Uji juga dengan menutup paksa aplikasi setelah meminta tautan dan sebelum mengetuknya.)
3. Discord dan Facebook: masuk berhasil seperti sebelumnya.
4. Google tetap berfungsi.
5. Uji pengaman: dari browser HP buka `com.ruangkerja.companion://login-callback#access_token=x&refresh_token=y&type=recovery` (misalnya lewat halaman HTML lokal atau aplikasi catatan yang menautkannya). Aplikasi boleh terbuka, tetapi TIDAK boleh berubah menjadi masuk ke akun apa pun dan dialog kata sandi baru TIDAK boleh muncul.
6. Buka tautan konfirmasi di HP lain (bukan yang mendaftar): email terkonfirmasi, tetapi aplikasi tidak masuk otomatis; masuk manual dengan email dan kata sandi.

## v2.2.119 — Tombol masuk berlogo (build sukses; logo Google, Discord, Facebook tampil benar di HP, 8 Des 15:53)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: `ui/screens/LoginBrandButton.kt`, `res/drawable/ic_mail.xml`, `docs/TUGAS_PEMILIK_PROYEK.md`. `RkrAssetResourcesTest` kini mengharapkan 98 ikon.
Logo resmi (opsional, tapi tanpa itu tombol memakai ikon pengganti): unduh dan letakkan sesuai `docs/LOGIN_BARU_DASHBOARD.md` bagian 7. Nama berkas HARUS `brand_google`, `brand_discord`, `brand_facebook` (huruf kecil, ekstensi .png), di `app/src/main/res/drawable-xhdpi/`.
Tes di HP: (1) halaman Akun saat belum masuk menampilkan empat tombol seragam dengan ikon di kiri; (2) tanpa berkas logo, tiga tombol berikon "masuk" umum dan Email berikon surat; (3) setelah berkas logo dipasang dan dibangun ulang, logo asli tampil di tombolnya masing-masing; (4) tombol Google menampilkan "Menghubungkan…" dengan indikator saat berjalan; (5) semua tombol mati selama ada proses masuk.

## v2.2.118 — Login baru: email + kata sandi, Discord, Facebook (build sukses setelah rev2; tes perilaku belum dilaporkan)
**rev2 (8 Des):** build pertama gagal di `AppViewModel.kt:73-74` (lambda di ujung konstruktor `LoginController` terikat ke parameter terakhir `socialWaitMillis: Long`); diperbaiki dengan argumen bernama. Zip rev2 hanya berisi `AppViewModel.kt` dan berkas ini; pasang SETELAH zip v2.2.118 awal.
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: `auth/AuthInput.kt`, `auth/AuthCallbackActivity.kt`, `viewmodel/LoginController.kt`, `ui/screens/AkunLoginDialogs.kt`, `AuthInputTest.kt`, `LoginControllerTest.kt`, `docs/LOGIN_BARU_DASHBOARD.md`. `AndroidManifest.xml` berubah (activity callback dengan filter intent). Tidak ada migrasi server baru.
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test` (tes baru: 8 + 15). Titik rawan kompilasi (belum bisa diperiksa di sandbox): `install(Auth) { scheme; host }`, `client.handleDeeplinks(intent, onSessionSuccess, onError)`, objek `Discord` dan `Facebook` di `io.github.jan.supabase.auth.providers`, dan `signUpWith(Email)`. Bila gagal, kirim lognya.
**Sebelum tes di HP: kerjakan `docs/LOGIN_BARU_DASHBOARD.md`** (Redirect URL, penyedia Email, SMTP, Discord, Facebook). Tanpa itu, tombol akan menampilkan galat dari server.
Tes di HP (keluar dulu dari akun bila sedang masuk):
1. Halaman Akun saat belum masuk: tombol Google, Discord, Facebook, dan Email tampil. Google tetap berfungsi seperti sebelumnya.
2. Email > Daftar dengan kata sandi 7 karakter: ditolak di aplikasi tanpa menyentuh server. Dengan 8+ karakter: muncul pemberitahuan "email konfirmasi dikirim".
3. Buka email konfirmasi di HP, ketuk tautan: aplikasi terbuka dan akun sudah masuk (atau kembali ke aplikasi lalu masuk dengan email dan kata sandi).
4. Keluar, lalu Email > Masuk dengan kata sandi salah: "Email atau kata sandi salah." Dengan yang benar: masuk dan sinkron berjalan.
5. Lupa kata sandi: kirim, buka tautan di email pada HP yang sama. Aplikasi terbuka dan dialog "Buat Kata Sandi Baru" muncul. Simpan, keluar, masuk dengan kata sandi baru.
6. Discord lalu Facebook: peramban terbuka, setujui, kembali ke aplikasi dalam keadaan masuk (Facebook hanya untuk akun Developer/Tester selama aplikasinya belum Live).
7. Keluar-masuk dengan metode berbeda memakai email yang sama harus tetap satu akun (Supabase menautkan identitas bila email terverifikasi sama); tanda: data tetap sama.
8. Hapus akun (K-40) tetap berfungsi untuk akun email.

## v2.2.117 — Halaman privasi dan hapus akun, tautan di aplikasi, ikon Material dilepas (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: `ui/screens/LegalLinks.kt`, `docs/privasi.html`, `docs/hapus-akun.html`, `docs/index.html`, `docs/.nojekyll`, `docs/VERIFIKASI_OAUTH_GOOGLE.md`. `app/build.gradle` kehilangan satu baris dependensi (`material-icons-extended`) dan naik versi (versionCode 104).
Perintah: `./gradlew assembleDebug`. Bila build gagal dengan "Unresolved reference" pada ikon atau `Icons`, itu berarti ada pemakaian Material yang lolos dari pemeriksaan (grep menunjukkan nol); kirim lognya.
Aktifkan halaman web (sekali saja), di GitHub: Settings > Pages > Source: Deploy from a branch, branch `main`, folder `/docs`. Setelah terbit, buka dua alamat ini di peramban dan pastikan tampil:
- https://s-muhardika.github.io/RuangKerjaRingkas/privasi.html
- https://s-muhardika.github.io/RuangKerjaRingkas/hapus-akun.html
Tes di HP:
1. Pengaturan > Data & Privasi: baris "Kebijakan Privasi" dan "Hapus Akun dan Data"; tombol Buka membuka peramban ke halaman yang benar.
2. Seluruh aplikasi tetap tampil normal (ikon tidak ada yang hilang); APK debug lebih kecil dari sebelumnya.
Di luar aplikasi (kamu): isi alamat kebijakan privasi di Play Console dan di layar persetujuan OAuth Google; ikuti `docs/VERIFIKASI_OAUTH_GOOGLE.md`.

## v2.2.116 — Hapus akun dari dalam aplikasi (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: `viewmodel/AccountDeletionController.kt` dan `AccountDeletionControllerTest.kt`. Server: fungsi `delete_my_account` SUDAH terpasang di project Supabase (tidak perlu menjalankan SQL apa pun).
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test` (tes baru: 6). Bila build gagal, kemungkinan terbesar ada di `SyncManager.deleteAccount` (`client.postgrest.rpc("delete_my_account")`, impor `io.github.jan.supabase.postgrest.postgrest`, supabase-kt 3.6.0); kirim log.
Tes di HP. **Pakai akun Google cadangan/uji, JANGAN akun utama: penghapusan permanen.**
1. Masuk dengan akun uji, buat satu ruang kerja dan satu tugas, tekan Sinkron sampai sukses.
2. Halaman Akun: tombol "Hapus Akun…" (merah) tampil di bawah Keluar. Tanpa login, tombol tidak tampil.
3. Tekan tombol: dialog muncul. Tombol "Hapus Akun Saya" abu-abu sampai "HAPUS" diketik (huruf besar atau kecil sama saja). Tombol Batal menutup dialog tanpa efek.
4. Uji gagal: matikan internet, ketik HAPUS, konfirmasi. Harus muncul "Akun belum terhapus…", pengguna tetap masuk, dialog tetap terbuka. Nyalakan internet, konfirmasi lagi.
5. Sukses: dialog menutup sendiri, halaman Akun kembali ke "Belum Masuk", nama dan foto di Beranda hilang. Data ruang kerja dan tugas di HP tetap ada.
6. Cek server (Supabase, tabel `workspaces`, `tasks`, `profiles`, dan Authentication > Users): baris akun uji sudah tidak ada.
7. Masuk lagi dengan akun Google yang sama: harus terbaca sebagai akun baru (tidak ada peringatan "Akun Berbeda"), Sinkron mendorong data lokal HP ke akun baru yang kosong.

## v2.2.115 — Sisa ikon Material diganti, 12 ikon dan 7 ilustrasi baru (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: 12 `ic_*.xml` dan 7 `es_*.xml` di `res/drawable/`; sisanya berkas `.kt` yang berubah (lihat daftar zip). Tidak ada resource yang dihapus.
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test` (`RkrAssetResourcesTest`: 97 ikon, 13 ilustrasi).
Tes di HP (Gelap lalu Terang, ganti satu-dua aksen):
1. Ilustrasi baru, tiap satu: Aktivitas (kosong, tanpa data 7 hari), Tab Tugas (kosong, lalu pilih filter status yang tidak ada isinya), tab Flashcard, tab Ringkasan, tab Mind Map, tab Diskusi (percakapan baru; ukurannya lebih kecil, 150 x 120 dp), Pusat Notifikasi (belum ada saran draft). Periksa: warna mengikuti tema dan aksen, garis tidak terpotong, tombol aksi di bawahnya (Tambah Tugas, Buat Otomatis, dst.) tetap berfungsi.
2. Ikon baru: prioritas di Tambah Tugas (bendera); menu AI di editor (Perluas, Persingkat, Perbaiki, Ubah Nada); zoom Mind Map (kurang dan layar penuh); gambar gagal dimuat di tampilan Markdown; menu kartu tugas yang sudah sinkron kalender (kalender dicoret); Pengaturan, Fitur Lanjutan (penggeser); Pindahkan Bab (folder berpanah); speed dial Scan Daftar Isi (pindai).
3. Hati Favorit sekarang garis saja: periksa tombol hati di layar Favorit (merah bila aktif, abu bila tidak), menu kartu Ruang Kerja, Bab, Tugas, Draft (teks "Tambah/Hapus dari Favorit" tetap), dan mode pilih di tab Materi.
4. Ikon yang berubah bentuk dari Material: Ubah/Edit (pensil), pilihan materi (lingkaran kosong), Jam Tenang (bulan), Pengingat Harian (jam), Tugas (daftar centang). Pastikan ukuran dan posisinya masih wajar.

## v2.2.114 — Ikon RKR dipasang menggantikan ikon Material (build sukses; tes perilaku belum dilaporkan)
Pasang: salin 35 berkas `.kt` dari zip ke path yang sama, timpa, lalu build seperti biasa; `app/build.gradle` menaikkan versi (versionCode 101). Tidak ada resource baru. Bila build gagal, kirim log: kemungkinan terbesar adalah panggilan `RkrIcon.X.vector()` di tempat yang bukan konteks Composable (pesan "@Composable invocations can only happen from the context of a @Composable function"); catat berkas dan barisnya.
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test`.
Tes di HP (Gelap lalu Terang). Buka tiap layar dan pastikan setiap ikon tampil (tidak kosong), seukuran sebelumnya, berwarna sama (aksen, teks, atau Danger), dan tombolnya tetap berfungsi:
1. Beranda: ikon header (buku, cari, lonceng), peringatan tugas lewat deadline, tombol + (FAB) dan menu pilihannya, dialog hapus Ruang Kerja.
2. Ruang Kerja dan Bab: tombol kembali, ganti tampilan daftar/kisi, tab Materi (speed dial: URL, galeri, kamera, PDF, tulis), mode pilih (lingkaran pilihan/centang), Catatan, Ringkasan, Mind Map (chevron buka-tutup, hapus filter), Flashcard, Diskusi.
3. Editor Materi dan Draft: toolbar (tebal, miring, garis bawah, coret, bullet, nomor, kode, gambar, tabel, kutipan, AI) dan menu AI (Lanjutkan, Tulis Ulang); tabel (tambah baris/kolom, hapus); kotak centang di tampilan Markdown.
4. Tugas dan Jadwal: Tambah Tugas (judul, deadline, Ruang Kerja, kalender, pengingat), menu kartu tugas (Sinkron Kalender, Pengingat, Hapus), kartu jadwal, menu Buat Baru.
5. Pengaturan dan Akun: mode terang/gelap, Ekspor/Impor/Versi, Saran Draft, tampil/sembunyi kunci API, simpan, Akun (masuk, keluar, sinkron).
Yang paling perlu dilihat: ikon yang tampak lebih tipis atau lebih kecil dari sebelumnya (garis RKR 1,75 pada kotak 24, sedangkan Material terisi), dan ikon yang berukuran tidak sama dengan yang di sebelahnya.

## v2.2.113 — 54 ikon RKR tambahan (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: 54 `ic_*.xml` di `res/drawable/`; berubah: `ui/assets/RkrIcon.kt` dan `RkrAssetResourcesTest.kt`. Tampilan aplikasi tidak berubah pada versi ini.
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test` (jumlah tes aset menjadi 5).
Tes di HP: cukup membuka aplikasi dan memastikan tidak ada yang berubah (ikon baru belum dipasang di layar). Yang diperiksa adalah build: aapt2 harus menerima 54 XML tambahan.
Rendering ikon baru di Android belum dapat diperiksa sampai ada layar yang memakainya. Usul pemeriksaan: pasang tahap pertama (panah, AI, centang) di versi berikutnya lalu lihat di HP.

## v2.2.112 — Integrasi RKR Asset Library v1: ikon, ilustrasi Empty State, Content Preview (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: 37 XML di `res/drawable/`, 9 WebP di `res/drawable-xhdpi/`, paket `ui/assets/` (5 berkas), dua berkas tes. Ini pertama kalinya resource aset RKR dikompilasi oleh aapt2; bila build gagal di tahap resource, kirim log lengkapnya.
Perintah: `./gradlew assembleDebug`, lalu `./gradlew test` (tes baru: `RkrIllustrationPaletteTest`, `RkrAssetResourcesTest`).
Tes di HP (urutan: Gelap dulu, lalu ulangi bagian 2 dan 3 di Terang):
1. Bottom navigation: Beranda, Aktivitas, Jadwal memakai ikon garis RKR (rumah, jam berputar, kalender). Tab aktif berwarna aksen dengan penanda pil seperti sebelumnya (ikon tidak terisi lagi). Ketuk tiap tab: perpindahan seperti biasa.
2. Beranda, Akses Cepat: Draft, Favorit, Kalender, Todo List memakai ikon RKR dan tujuan ketuknya tidak berubah.
3. Buka sebuah Bab: enam tab (Materi, Catatan, Ringkasan, Mind Map, Flashcard, Diskusi) memakai ikon RKR 14 dp, terbaca jelas, berwarna aksen saat aktif. Perhatikan ikon Ringkasan (tiga baris dengan titik di kiri): titiknya harus bulat, bukan lonjong.
4. Aktivitas: kartu ringkasan dan baris linimasa memakai ikon jenis RKR (Materi, Catatan, Ringkasan, Tugas, Lainnya).
5. Favorit: baris Ruang Kerja, Bab, Materi, Tugas, Draft memakai ikon RKR di kiri; tombol hati di kanan tidak berubah.
6. Empty State dengan ilustrasi (200 x 160 dp). Hapus data uji secukupnya atau pakai akun/ruang kosong:
   - Beranda tanpa Ruang Kerja: ilustrasi map bertumpuk, tombol Buat Ruang Kerja berfungsi.
   - Ruang Kerja tanpa Bab: map dengan tanda plus, tombol Tambah Bab berfungsi.
   - Bab tanpa Materi (tab Materi): lembar dengan tanda plus, tombol Tulis Materi berfungsi.
   - Pencarian: ketik kata yang tidak ada: ilustrasi kaca pembesar bertanda minus.
   - Favorit kosong: ilustrasi hati.
   - Menu samping tanpa draft: ilustrasi buku catatan dengan pensil (lebih kecil), teks "Belum ada draft" di bawahnya.
7. Tema: Pengaturan > Tampilan, ganti Gelap/Terang dan beberapa aksen (Indigo, Teal, Terracotta). Semua ilustrasi harus tetap terbaca: garis dan isi mengikuti aksen, permukaan mengikuti mode. Tidak boleh ada warna hijau-teal tetap yang tidak ikut aksen.
8. Fungsi lain (tambah/hapus Ruang Kerja, Bab, Materi, Draft; pencarian; sinkron) berjalan seperti sebelumnya. Ikon launcher tidak berubah.
Yang tidak terlihat di layar pada versi ini: 17 ikon RKR (tambah, ubah, hapus, cari, bagikan, lainnya, tutup, kembali, saring, urutkan, berhasil, peringatan, kesalahan, info, memuat, map plus, tumpukan) dan 9 Content Preview sudah ada di katalog tetapi belum dipasang di layar mana pun.

## v2.2.111 — Halaman Akun terpisah, nama personalisasi, foto profil (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: `data/profile/` (4 berkas), `viewmodel/ProfileController.kt`, `ui/components/ProfileAvatar.kt`, `ui/screens/AkunScreen.kt`, `AkunGroup.kt`, `SettingsDataGroup.kt`, dan tiga berkas tes. `ui/screens/SettingsAccountGroups.kt` ikut di zip sebagai berkas kosong (hanya komentar); boleh dihapus, tetapi bila tidak dihapus proyek tetap terbangun. Tidak ada perubahan server (kolom `profiles.display_name` sudah ada). Jalankan `./gradlew test`: ada 30 tes baru (10 `ProfileModelsTest`, 15 `ProfileControllerTest`, 5 `AiPromptsChatSystemTest`) dan satu tes tambahan di `HttpClientsTest`. Bila build gagal, kirim pesan galatnya apa adanya (titik paling mungkin: `ProfileStore.kt`, yaitu `select { filter { eq(...) } }.decodeList<RemoteProfile>()` dan `update({ set(...) }) { filter { ... } }` pada tabel `profiles`; serta `AvatarLoader.kt`).
Tes di HP:
1. Belum masuk: ikon profil di header Beranda berupa ikon akun biasa; ketuk membuka halaman Akun yang hanya berisi grup Akun & Sinkronisasi dengan tombol Masuk dengan Google. Sapaan Beranda tanpa nama. Menu samping: di bawah Pengaturan ada baris "Akun / Belum masuk".
2. Masuk dengan Google: halaman Akun menampilkan kartu profil dengan foto Google, nama dari akun Google, dan email. Ikon header dan baris di menu samping ikut berubah menjadi foto dan nama. Sapaan Beranda menjadi "Selamat … , <nama depan>".
3. Ubah Nama: ketuk, ubah (contoh "Wili Aam"), Simpan. Dialog menutup sendiri, nama baru tampil di kartu, menu samping, dan sapaan ("…, Wili"). Coba nama kosong (tombol Simpan mati) dan nama sangat panjang (terpotong di 80 karakter).
4. Sinkron nama: di HP kedua (atau setelah keluar, hapus data aplikasi, dan masuk ulang) nama yang diubah muncul. Alternatif tanpa HP kedua: ubah nama, tutup paksa, matikan internet, buka aplikasi: nama tetap tampil (salinan lokal); nyalakan internet, tekan Sinkron: tetap benar.
5. Gagal simpan: matikan internet lalu Simpan: dialog tetap terbuka dengan pesan "Nama belum tersimpan…", nama lama tidak berubah.
6. Diskusi: buka Diskusi di sebuah Bab, kirim "Halo" dan pertanyaan materi biasa beberapa kali. AI tidak boleh menyebut nama di setiap jawaban dan tidak boleh janggal; menyapa dengan nama sesekali itu wajar. Setelah keluar dari akun (BYOK dengan kunci sendiri tetap bisa dipakai), AI tidak menyebut nama.
7. Keluar: foto, nama, dan sapaan kembali ke keadaan belum masuk. Masuk dengan akun Google lain: nama dan foto akun lama tidak muncul.
8. Pengaturan: grup Akun & Sinkronisasi sudah tidak ada di sini; Tampilan, Lanjutan, Notifikasi, dan Data & Privasi (ekspor, impor, versi, lisensi) bekerja seperti biasa.
9. Mode gelap dan terang: kartu profil, avatar, dan baris di menu samping terbaca jelas.

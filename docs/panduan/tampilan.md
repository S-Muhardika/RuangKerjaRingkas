# Panduan: Tampilan dan navigasi

Urutan pasang dan daftar tes v2.2.125 sampai v2.2.139. Kembali ke [versi terbaru dan daftar kategori](../PANDUAN_PASANG_DAN_TES.md).

## v2.2.139 — Perbaikan UI Fase 2f: Akun, Aktivitas, Progres, Cari, Favorit, Notifikasi, Lisensi, detail Ruang Kerja
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Tidak ada berkas baru, tidak ada migrasi, tidak ada perubahan data.
Perintah: `./gradlew assembleDebug`. Tidak ada tes unit baru. Perubahan hanya nilai literal (ukuran teks, sudut, ukuran tombol, jarak baris), jadi risiko kompilasi rendah; satu-satunya pemakaian simbol yang perlu dilihat adalah `Radius.control` di `ProgressScreen.kt` dan `SearchScreen.kt` (keduanya sudah mengimpor `ui.theme.*`).
Tes di HP (mode terang DAN gelap; kirim screenshot bila ada yang janggal):
1. Akun: kartu akun, teks galat merah (coba login dengan sandi salah), dan keterangan kecil di bawahnya terbaca 12sp tanpa terpotong.
2. Aktivitas: tiga angka ringkasan dengan label di bawahnya (2 baris bila panjang) tidak saling menumpuk; teks pada daftar kejadian terbaca.
3. Progres: kartu stat (label di bawah ikon), daftar ruang kerja dengan "n/m Selesai" berwarna, dan kotak ikon stat kini bersudut 8dp.
4. Cari: ketik kata yang ada. Pada tiap hasil, label "Ruang Kerja"/"Bab"/"Materi" 12sp di pil kecil di kanan tidak mendorong judul sampai terpotong parah.
5. Favorit: tombol hati lebih mudah diketuk (40dp); baris tetap rapi, subjudul 12sp.
6. Notifikasi: label tab dan teks waktu/keterangan terbaca.
7. Detail Ruang Kerja: chip, teks bantuan "Ambil teks dari foto atau PDF…", dan dialog/baris bab terbaca; judul panjang tidak menabrak tombol.
8. Pengaturan > Lisensi: daftar pustaka dan keterangan bawah terbaca.
Belum termasuk: Fase 3 (tinjauan visual dari screenshot). Pengecualian yang masih tersisa dari fase sebelumnya (kotak toolbar editor 30dp, tombol hapus kutipan 26dp, tombol tandai selesai tugas 24dp, label bilah navigasi 11sp) dicatat di K-58 sampai K-60.

## v2.2.138 — Warna Aksen jadi baris yang bisa dibuka
Hanya `SettingsScreen.kt` yang berubah kodenya; v2.2.137 harus sudah terpasang (zip ini menimpa berkas yang sama, aman dipasang di atasnya). Perintah: `./gradlew assembleDebug`. Titik rawan kompilasi: `remember` di dalam isi grup Pengaturan (sudah ada pola yang sama di baris Bahasa), `RkrIcon.ChevronUp`.
Tes di HP:
1. Pengaturan > Tampilan: baris "Warna Aksen" tertutup menampilkan bulatan warna aktif dan panah ke bawah. Ketuk barisnya: enam warna muncul dua baris tiga-tiga dengan label 12sp (Terracotta tidak terpotong). Pilih satu: warna aplikasi berubah dan tanda centang pindah. Ketuk lagi: menutup.
2. Mode terang dan gelap: bulatan di baris tertutup ikut berganti warna.
Tes v2.2.137 di bawah tetap berlaku, kecuali butir 1 (digantikan di atas).

## v2.2.137 — Perbaikan UI Fase 2d+2e: Pengaturan, Jadwal, Tugas, Draf
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Tidak ada berkas baru, tidak ada migrasi, tidak ada perubahan data.
Perintah: `./gradlew assembleDebug`. Tidak ada tes unit baru. Titik rawan kompilasi: `AiProvider.CUSTOM` di `SettingsAiGroups.kt` (impor `network.AiProvider` sudah ada); selebihnya nilai literal.
Tes di HP (mode terang DAN gelap; kirim screenshot bila ada yang janggal):
1. Pengaturan > Tampilan: baris pilihan warna aksen. Enam bulatan dengan label (Indigo ... Terracotta) kini 12sp dan bisa digeser ke samping; semua label terbaca tidak terpotong. Pilih satu warna dan cek berubah.
2. Pengaturan > AI: buka "Konfigurasi API". Empat tombol penyedia (Gemini, Groq, Cerebras, Lainnya (custom)) muat satu baris; "Lainnya (custom)" tidak terpotong. Kolom API key dan Base URL bersudut 8dp.
3. Pengaturan > Data dan Privasi: paragraf keterangan, saklar Laporan Galat, dan teks izin (kuning) terbaca dan tidak saling menimpa.
4. Jadwal: kalender bulanan. Panah bulan sebelumnya/berikutnya lebih besar. Nama hari (Sen, Sel, ...) 12sp. Ketuk satu tanggal; daftar di bawah menampilkan tanggal dan hari dengan rapi (kolom tanggal 54dp tidak terpotong).
5. Tugas: lembar "Tugas Baru" (tombol +). Tombol tutup (X) lebih besar; isi tanggal lalu hapus dengan tombol X kecil di sebelah tanggal (kini 40dp). Cek hitung karakter "n/500", catatan kecil, dan chip pengingat terbaca.
6. Daftar Tugas: baris tugas (judul, tanggal tenggat, pil prioritas) terbaca. Tombol bulat tandai selesai masih 24dp (ditunda).
7. Editor Draf: keterangan di bawah (hitungan kata) 12sp.
Belum termasuk: Akun, Aktivitas, Progres, Cari, Favorit, Notifikasi, detail Ruang Kerja (Fase 2f); tombol bulat tandai selesai di baris tugas masih 24dp.

## v2.2.136 — Perbaikan UI Fase 2c: Mind Map
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Tidak ada berkas baru, tidak ada migrasi, tidak ada perubahan data.
Perintah: `./gradlew assembleDebug`. Tidak ada tes unit baru. Titik rawan kompilasi: hampir tidak ada (nilai literal; `Radius.*` sudah terimpor lewat `ui.theme.*`).
Tes di HP (mode terang DAN gelap; sebaiknya pakai bab yang punya mind map besar, kirim screenshot bila ada yang janggal):
1. Tab Mind Map dengan peta yang sudah ada: tulisan node, label hubungan kecil di garis, nomor langkah, dan angka node tersembunyi kini minimal 12sp. Peta terlihat lebih besar; tekan "Sesuaikan ke layar" dan cek tidak ada node saling menimpa atau label hubungan yang menimpa node.
2. Bilah zoom di kanan bawah: tiga tombol lebih lebar (40dp), tidak menutupi kartu Kategori di kiri bawah pada layar sempit, ketuk "+" dan "-" lebih mudah.
3. Kartu Kategori (legenda) dibuka: teks 12sp, baris kategori bisa diketuk.
4. Layar kosong (belum ada mind map): tiga tombol (Susun Otomatis, Tempel Outline, Buat dengan AI) bersudut 8dp, keterangan kecil di bawahnya 12sp tidak terpotong; tautan "Atau susun manual dari kosong".
5. Lembar detail node: jalur induk, kategori, catatan, daftar sub-node, hubungan silang terbaca.
6. Mode Edit: ketuk node, lembar edit (Sub-node, Hubungkan, Naik, Turun) tombolnya muat satu baris; pilihan hubungan dan kategori; hapus hubungan silang (ikon sampah 40dp) tidak menekan baris lain.
7. Lembar "Hubungkan" dan "Tempel Outline": daftar node tujuan dan kolom outline terbaca.
Belum termasuk: Pengaturan, Jadwal/Tugas/Draf, dan layar lain menyusul.

## v2.2.135 — Perbaikan UI Fase 2b: detail bab
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Tidak ada berkas baru, tidak ada migrasi, tidak ada perubahan data.
Perintah: `./gradlew assembleDebug`. Tidak ada tes unit baru. Titik rawan kompilasi: hampir tidak ada (hanya nilai literal, `Radius.*` yang sudah terimpor lewat `ui.theme.*`).
Tes di HP (mode terang DAN gelap; kirim screenshot bila ada yang janggal):
1. Buka sebuah bab. Tab Materi: daftar kartu materi, keterangan waktu ("2 jam lalu") dan cuplikan isi kini 12sp, kartu bersudut 8dp. Tahan satu materi untuk mode pilih; tombol di bilah atas masih muat.
2. Editor Materi: header punya empat tombol (mode baca, urungkan, ulangi, simpan) yang lebih lebar. Judul materi masih terbaca cukup panjang di layar sempit. Hitung kata dan karakter di bawah terbaca.
3. Mode baca Materi: ikon pensil lebih besar dan mudah diketuk. Teks isi tidak berubah ukuran (12sp, lantai).
4. Bilah alat format (tebal, miring, judul, dan lain-lain): tulisan tombol teks kini 12sp; bilah masih bisa digulir dan tidak terpotong.
5. Tabel dan blok kode di Materi dan mode baca: sudut 8dp, teks sel terbaca.
6. Tab Diskusi: kolom ketik dan tombol kirim/lampir (48dp), chip mode berpikir, teks sambutan ("Tanyakan sesuatu tentang ..."), catatan kecil di bawah. Buka riwayat percakapan lalu hapus satu: tombol sampah lebih mudah ditekan dan tidak membuat baris menu terlalu tinggi.
7. Tab Ringkasan dan Flashcard: pesan galat (bila ada), tombol "Bantu", kartu flashcard ("Ketuk untuk balik" kini 12sp), tombol hapus kartu di pojok kanan atas lebih besar dan tidak menimpa tulisan "Pertanyaan/Jawaban".
Belum termasuk: bilah alat format (kotak 30dp) dan tombol hapus blok kutipan (26dp) masih kecil, ditunda karena melebarkan tata letak; Mind Map, Pengaturan, Jadwal/Tugas/Draf, dan layar lain menyusul.

## v2.2.134 — Perbaikan UI Fase 2a: Beranda dan komponen bersama
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Tidak ada berkas baru, tidak ada langkah migrasi, tidak ada perubahan data.
Perintah: `./gradlew assembleDebug`. Tidak ada tes unit baru (perubahan hanya ukuran, sudut, dan nilai literal tampilan). Titik rawan kompilasi: hampir tidak ada; `Radius.card`, `Radius.control`, `CircleShape`, dan `heightIn` sudah tercakup impor yang ada.
Tes di HP (mode terang DAN gelap; kirim screenshot Beranda bila ada yang janggal, itu juga bahan Fase 3):
1. Beranda: sapaan, kartu Progres ("Selesai", "Aktif"), empat kotak Akses Cepat, kartu Lanjutkan, dan Jadwal Hari Ini. Teks terkecil kini 12sp. Cek empat label Akses Cepat tidak terpotong atau turun baris, dan tulisan LANJUTKAN tidak terlalu besar. Dulu Akses Cepat pernah dikecilkan atas laporanmu (23 Nov), jadi bila sekarang terasa kebesaran, katakan.
2. Header Beranda: tombol Cari, Notifikasi, dan foto akun lebih lebar (48dp). Judul RKR masih terlihat penuh di layar sempit.
3. Daftar Ruang Kerja dalam mode Grid dan Daftar: nama dan deskripsi terbaca, tidak ada yang bertumpuk. Ketuk tombol Grid/Daftar di sebelah kanan "Workspace Kamu" lebih mudah.
4. Lembar "Mulai sesuatu" (tombol +): judul, keterangan, dan baris "Batal".
5. Laci Draft: tombol "Draft Baru", baris Notifikasi dengan lencana hitungan (bentuk kapsul), tanggal ubah draf, Pengaturan.
6. Editor Draf: lima tombol bilah alat (Checklist, Tebal, Judul, Tabel, Garis) muat satu baris dan lebih mudah diketuk.
7. Pengingat jadwal: pilihan hari (Sen, Sel, ...) masih satu rangkaian rapi dan tidak terlalu tinggi.
8. Kolom isian (judul, nama, hitung karakter pada kolom panjang) dan kartu kosong ("Belum ada ...") terbaca dan tidak bergeser aneh.
Belum termasuk: layar lain (detail bab, Mind Map, Pengaturan, Jadwal/Tugas, Akun, Aktivitas) masih dengan ukuran lama; label bilah navigasi bawah tetap 11sp menunggu keputusan.

## v2.2.133 — Perbaikan UI Fase 1: kontras, bentuk, dan fondasi tema
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: tes `ui/theme/ThemeContrastTest.kt`. Tidak ada langkah migrasi dan tidak ada perubahan data.
Perintah: `./gradlew assembleDebug`, lalu `:app:testDebugUnitTest` dari menu "Jalankan task". Tes baru: `ThemeContrastTest` (8). Titik rawan kompilasi: parameter `surfaceContainerLowest` sampai `surfaceContainerHighest` pada `darkColorScheme`/`lightColorScheme` (butuh Material 3 1.2 ke atas; BOM 2026.03 memenuhi), `Shapes(...)` dengan `RoundedCornerShape(Dp)` di `Theme.kt`, dan `Color(red =, green =, blue =)` di tes.
Tes di HP (cek di mode terang DAN gelap; kirim screenshot bila ada yang janggal, terutama mode terang):
1. Pengaturan > Tampilan: ganti aksen ke Indigo, Teal, Emerald (terang) dan Terracotta (gelap). Tombol utama dan teks berwarna aksen harus terbaca jelas; warnanya sedikit lebih tua di mode terang dari sebelumnya.
2. Teks redup (keterangan kecil, tanggal, placeholder) lebih terbaca di mode terang, tetapi tetap lebih redup dari teks biasa.
3. Teks merah: tombol "Hapus" di dialog hapus Ruang Kerja dan Bab, "Hapus Akun Saya", pesan galat Ringkasan dan Flashcard, "Hapus jadwal ini". Di mode terang merahnya lebih tua; di mode gelap tidak berubah.
4. Teks peringatan di Pengaturan (izin) dan tombol konfirmasi impor cadangan: di mode terang oranye lebih tua.
5. Mode gelap: buka menu riwayat dan mode berpikir di Diskusi. Latar menu abu netral (bukan keunguan). Sakelar yang mati tampak jelas.
6. Bentuk: tombol utama dan tombol garis kini sudut 8dp (dulu 10dp); menu, chip, dan pemilih tanggal sudut 8dp. Dialog dan lembar bawah harus sama seperti sebelumnya.
7. Label "Ringkasan" di daftar Bab dan label kecil lain tidak terpotong dan tidak menyebabkan baris terlalu sesak.
8. Opsional, dengan TalkBack: tombol zoom Mind Map, ikon mata kunci API, lingkaran centang tugas, dan tombol hapus kartu flashcard kini diucapkan dengan nama yang jelas.
Belum termasuk (Fase 2): ukuran teks literal di layar (di bawah 12sp) dan bentuk literal diganti bertahap per layar; target sentuh 48dp.

## v2.2.132 — Perbaikan force close saat membuka materi dan garis bawah di URL
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: tes `editor/core/MarkdownStyleCodecTest.kt`. Tidak ada langkah migrasi.
Perintah: `./gradlew assembleDebug`, lalu `:app:testDebugUnitTest` dari menu "Jalankan task". Tes baru: `MarkdownStyleCodecTest` (7). Titik rawan kompilasi: fungsi lokal `closeOnLine` di dalam `markdownToStyledText` (memakai variabel `markdown` di luarnya) dan impor `underscoreCanOpen`/`underscoreCanClose` di `MarkdownRenderer.kt`.
Tes di HP:
1. Buka kembali materi yang tadi membuat aplikasi berhenti (teks "Apa itu Python?" dari halaman AWS). Materi harus terbuka dalam mode baca tanpa force close. Ketuk ikon pensil: mode edit juga harus terbuka, dan judul bagian (H2 dan H3) tampil sebagai judul.
2. Di materi itu, cari alamat gambar atau tautan yang mengandung garis bawah (misalnya `aws-library_illustration_culture_2_1200.jpg`). Garis bawah harus tetap ada di mode baca maupun mode edit.
3. Ketik satu kata di materi itu, simpan, lalu buka lagi. Alamat bergaris bawah tetap utuh (tidak berubah menjadi `*...*`).
4. Ketik `_miring_` di antara dua spasi: kata menjadi miring. Ketik `nama_variabel_panjang`: tetap teks biasa.
5. Ketik `**tebal` di satu baris tanpa penutup, lalu buat baris judul di bawahnya dan `**` di baris lain: tidak boleh force close, dan judul tampil benar.
6. Hasil lama: materi yang sudah terlanjur disimpan dari editor sebelum perbaikan ini mungkin sudah berisi `*...*` di alamat bergaris bawah. Perbaikan ini tidak memulihkannya otomatis. Kalau menemukan satu, perbaiki manual atau impor ulang halamannya.
7. Kirim laporan: buka Pengaturan > Data & Privasi > Contoh Laporan di build debug dan pastikan jalur laporan galat masih bekerja.

## v2.2.131 — Mode baca Materi dan Draf
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: `ui/components/ReadMode.kt` dan tes `ui/components/ReadModeTest.kt`. Tidak ada langkah migrasi.
Perintah: `./gradlew assembleDebug`, lalu `:app:testDebugUnitTest` dari menu "Jalankan task". Tes baru: `ReadModeTest` (2). Titik rawan kompilasi: `titleContent = if (readMode) null else ({ ... })` di `NotebookEditor.kt` (lambda `@Composable` di cabang `else`; bila gagal, pisahkan menjadi `val titleSlot: (@Composable () -> Unit)? = ...`), dan `} else Row(...) {` di slot `actions` header yang sama.
Tes di HP:
1. Buka materi yang sudah berisi: tampil dalam mode baca (judul biasa di header, isi rapi, tanpa toolbar, papan ketik tidak muncul). Cek judul, daftar, checklist, tabel, kutipan, dan gambar.
2. Ketuk ikon pensil di header: masuk mode edit, toolbar muncul, isi dan posisi sama seperti sebelumnya. Ketik satu kata, lalu ketuk ikon mata: mode baca langsung menampilkan kata baru itu. Kembali, lalu keluar: perubahan tersimpan.
3. Buka materi, jangan mengubah apa pun, lalu kembali. Tanggal "diubah" materi tidak boleh berubah dan sinkron tidak perlu terpicu. Ini perubahan perilaku: sebelumnya membuka materi sudah menyimpannya ulang.
4. Buat materi baru: langsung mode edit. Buat materi dengan judul saja tanpa isi lalu buka lagi: mode edit.
5. Buka draf yang sudah berisi: mode baca dengan tombol "Edit" di kanan atas. Ketuk Edit: mode edit, kursor di akhir teks, papan ketik muncul. Ikon mata di samping "Selesai" kembali ke mode baca tanpa menutup draf.
6. Draf baru: langsung mode edit. Draf dengan tabel, checklist, judul bagian, dan garis pembatas tampil rapi di mode baca. Checklist di mode baca belum bisa dicentang (hanya tampilan).
7. Putar layar dan tekan tombol kembali di mode baca: draf dan materi menutup tanpa dialog dan tanpa kehilangan isi.

## v2.2.130 — Kapitalisasi otomatis, N-1 selesai
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: `ui/components/TextCaps.kt`, `network/EmbeddingRoute.kt`, dan tes `network/EmbeddingRouteTest.kt`. Tidak ada langkah di server atau dashboard.
Perintah: `./gradlew assembleDebug`, lalu `:app:testDebugUnitTest` dari menu "Jalankan task". Tes baru: `EmbeddingRouteTest` (4). Titik rawan kompilasi: `internal fun TextCaps.toKeyboard()` (impor `KeyboardCapitalization`), parameter `caps` baru pada `AppInput`/`AppInputFlat`, dan `requireNotNull(cfg).key` pada `when` di `AiEngine.embed`.
Tes di HP:
1. Tambah tugas: ketik judul "belajar akuntansi dasar"; tiap awal kata otomatis kapital. Ketik deskripsi "ini catatan. ini kalimat kedua"; awal kalimat kapital.
2. Buat ruang kerja, bab, dan topik: huruf awal tiap kata kapital. Buka editor Materi: huruf pertama tiap kalimat kapital, tombol Enter tetap membuat baris baru, dan judul materi kapital di tiap kata.
3. Draf: judul kapital tiap kata, isi blok teks kapital tiap kalimat. Sel tabel kapital tiap kalimat.
4. Pastikan TIDAK dikapitalkan: email dan kata sandi di form masuk, URL impor, kolom pencarian, jam jadwal, kata kunci hapus akun.
5. Diskusi: kolom ketik mulai dengan huruf kapital. Flashcard depan dan belakang: kapital tiap kalimat.
6. Ketik ulang pada teks yang sudah ada: teks lama tidak berubah sendiri (kapitalisasi hanya berlaku saat mengetik).
7. (N-1, sulit dicek langsung) Pakai kunci sendiri Groq atau Cerebras dengan Fitur Lanjutan menyala, simpan satu materi, lalu buka Diskusi: jawaban tetap muncul memakai ringkasan bab, tanpa galat.

## v2.2.129 — Laporan galat otomatis ke Supabase, berkas Unduhan dihapus (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Server sudah dimigrasi (tabel `crash_reports` dan fungsi `submit_crash_report`), tidak ada langkah di dashboard. Berkas baru: `util/CrashReport.kt`, `util/CrashReportStore.kt`, `util/DiagnosticsPrefs.kt`, `network/CrashReportUploader.kt`, dan tiga berkas tes baru. Berkas berubah: `util/StartupDiagnostics.kt`, `network/HttpClients.kt`, `MainActivity.kt`, `ui/screens/SettingsDataGroup.kt`, `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`, `app/build.gradle`, `HttpClientsTest.kt`, serta dokumen.
Perintah: `./gradlew assembleDebug`, lalu jalankan `:app:testDebugUnitTest` dari menu "Jalankan task". Tes baru: `CrashReportTest` (11), `CrashReportStoreTest` (6), `CrashReportUploaderTest` (7), dan satu di `HttpClientsTest`. Titik rawan kompilasi: `CrashReport.serializer()` pada kelas `@Serializable` yang punya `companion object`, `"%013d-%04d".format(...)` di `CrashReportStore`, impor `Color`, `FontFamily`, `verticalScroll` di `SettingsDataGroup.kt`, dan `BuildConfig.VERSION_CODE`.
Tes di HP:
1. Pengaturan > Data & Privasi: ada baris "Laporan Galat Otomatis" dengan saklar yang MENYALA bawaan, dan baris "Contoh Laporan".
2. Ketuk "Lihat": dialog menjelaskan kapan dikirim, ke mana, isi, yang tidak dikirim, dan menampilkan contoh dengan model HP-mu sendiri. Dialog bisa digulir dan ditutup.
3. Pada build debug, di dialog itu ada tombol "Kirim laporan uji (build debug)". Ketuk, tunggu sekitar 10 detik dengan internet aktif, lalu kabari aku: aku cek tabel `crash_reports` dan membuktikan jalur kirimnya. Ini satu-satunya cara membuktikan pengiriman tanpa menunggu crash sungguhan.
4. Matikan saklar, tutup aplikasi sepenuhnya, buka lagi: saklar tetap mati. Ketuk tombol uji lagi: tidak ada yang terkirim (aku cek tabel).
5. Periksa folder Unduhan: tidak ada berkas `rkr-diagnostik-*.txt` yang baru. Berkas lama dari versi sebelumnya masih ada bila pernah dibuat; hapus manual.
6. Pastikan aplikasi tetap terbuka normal dan tidak terasa lebih lambat saat dibuka (pengiriman jalan di thread latar, 3 detik setelah start).

## v2.2.128 — Pil navigasi mengambang di detail bab (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas berubah: `ui/screens/ChapterDetailScreen.kt`, `app/build.gradle`, `CHANGELOG.md`, `docs/KEPUTUSAN.md`, `docs/PANDUAN_PASANG_DAN_TES.md`. Tidak ada tes unit yang berubah.
Perintah: `./gradlew assembleDebug`. Titik rawan kompilasi: impor baru `androidx.compose.animation.*` (AnimatedVisibility di dalam `Row`), `selectable(... role = Role.Tab ...)`, dan `WindowInsets.ime.getBottom(LocalDensity.current)`.
Tes di HP:
1. Buka satu bab: baris tab di atas hilang; pil mengambang muncul di bawah dengan lima item (Materi, Ringkasan, Mind Map, Flashcard, Diskusi). Item terpilih menampilkan ikon dan nama; yang lain hanya ikon.
2. Ketuk tiap item dan geser halaman ke kiri atau kanan: pil mengikuti halaman yang tampil, dan animasi lebar label halus.
3. Tab Materi: tombol mengambang (speed dial) di kanan bawah tidak tertutup pil dan tetap bisa diketuk.
4. Tab Mind Map: tombol di kiri dan kanan bawah kanvas berada di atas pil; geser kanvas tidak berpindah tab; pindah tab hanya lewat pil.
5. Tab Diskusi: kolom ketik berada di atas pil. Ketuk kolom ketik: papan ketik muncul, pil hilang, dan kolom ketik menempel di atas papan ketik tanpa celah besar. Tutup papan ketik: pil muncul lagi.
6. Daftar di tab Ringkasan, Flashcard, dan Materi: isi terakhir bisa digulir sampai terlihat penuh di atas pil.
7. Cek mode terang dan gelap, serta HP dengan tombol navigasi tiga tombol: pil tidak menempel ke tombol sistem. Pada layar sangat sempit (di bawah 340 dp) pil bisa terpotong; kabari bila terjadi.

## v2.2.127 — Fitur Catatan dihapus; persiapan ganti nama repositori (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas `ui/screens/TabCatatan.kt` DIHAPUS: hapus berkas itu dari proyek (zip tidak bisa menghapus). Jika tidak dihapus, build tetap bisa jalan, tetapi berkas itu memanggil aksi yang sudah tidak ada dan akan gagal kompilasi.
Perintah: `./gradlew assembleDebug`, lalu `:app:testDebugUnitTest` dari menu Jalankan task. Tidak ada tes yang berubah. Titik rawan kompilasi: `ChapterDetailScreen.kt` (nomor halaman pager 0 sampai 4 dan `MINDMAP_PAGE = 2`), serta `ChapterDetailUi` yang kehilangan satu parameter (pemanggilnya hanya `AppNavRoutes.kt`).
Tes di HP:
1. Buka satu bab: lima tab (Materi, Ringkasan, Mind Map, Flashcard, Diskusi). Tab Catatan tidak ada.
2. Tab Mind Map: geser kanvas tidak boleh berpindah tab (pager dimatikan di tab ini), dan tab lain tetap bisa digeser.
3. Daftar bab di ruang kerja (tampilan grid dan list): hanya penanda "Ringkasan" yang muncul; bab yang dulu berisi catatan tidak lagi menampilkan penanda "Catatan".
4. Layar Aktivitas: tidak ada baris "Memperbarui catatan bab"; "Membuat catatan cepat" (draf) tetap ada.
5. Pengaturan > Data: kalimat privasi menyebut "materi, tugas, draf".
6. Flashcard, ringkasan, dan Diskusi tetap jalan seperti biasa.
Catatan lama: isi catatan bab tidak dihapus dan tidak tampil. Jika suatu saat ingin membacanya, isinya ada di zip hasil Ekspor Data (bidang `notes` pada bab).

Urutan pergantian nama repositori (dikerjakan pemilik proyek, nama baru yang diasumsikan: `RuangKerjaRingkas`; ganti dulu jika ingin nama lain, lalu minta penyesuaian URL):
1. GitHub > repositori > Settings > General > Repository name > ganti, lalu Rename. Alamat lama tidak mengalihkan halaman GitHub Pages, jadi tautan lama di Play, Facebook, dan Google akan mati sampai diperbarui.
2. Push v2.2.127 ke repositori. Di komputer atau AndroidIDE: `git remote set-url origin https://github.com/S-Muhardika/RuangKerjaRingkas.git`.
3. Cek Settings > Pages (branch `main`, folder `/docs`), lalu buka https://s-muhardika.github.io/RuangKerjaRingkas/ dan `privasi.html`.
4. Supabase > Authentication > URL Configuration > Site URL: https://s-muhardika.github.io/RuangKerjaRingkas/. Redirect URL aplikasi (`com.ruangkerja.companion://login-callback`) tidak berubah.
5. Meta (aplikasi Facebook) > Pengaturan aplikasi > Dasar: Privacy Policy URL dan User Data Deletion diganti ke alamat baru (`privasi.html` dan `hapus-akun.html`).
6. Pasang v2.2.127 di HP: tombol "Kebijakan Privasi" di halaman Akun membuka alamat baru. Aplikasi versi lama masih menunjuk alamat lama.
7. Google OAuth belum diajukan, jadi tidak ada yang perlu diubah di sana; gunakan alamat baru saat mengisinya.

## v2.2.126 — Penamaan netral: kata "belajar" diganti di teks aplikasi dan dokumen publik (build sukses)
Pasang SESUDAH v2.2.125 (berkas `AkunMasukHero.kt` dan `AkunLoginDialogs.kt` di zip ini memuat perubahan v2.2.125 juga): salin berkas dari zip ke path yang sama, timpa, lalu build. Hanya teks yang berubah; tidak ada berkas baru dan tidak ada tes yang berubah.
Perintah: `./gradlew assembleDebug`. Tidak ada titik rawan kompilasi baru (hanya isi string).
Tes di HP:
1. Halaman Akun (keluar): tidak ada kata "belajar"; bandingkan dengan gambar rancangan.
2. Layar Progres: judul "Progres", subjudul "Pantau konsistensi aktivitasmu".
3. Pengaturan > Notifikasi: nyalakan pengingat harian dan tunggu atau picu; judul notifikasi "Belum ada aktivitas hari ini".
4. Buat ruang kerja baru dan bab baru: teks bantuan dan contoh isian tidak menyebut belajar atau kuliah.
5. Ekspor laporan PDF: baris judul "Laporan Ruang Kerja".
Sesudah push: halaman https://s-muhardika.github.io/RuangKerjaRingkas/ dan `privasi.html` menampilkan teks baru (GitHub Pages butuh sekitar satu sampai dua menit).

## v2.2.125 — Tampilan baru halaman Akun dan form masuk email (build sukses)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: `ui/screens/AkunMasukHero.kt`, `res/drawable/ic_lock.xml`. Berkas berubah: `AkunGroup.kt`, `AkunLoginDialogs.kt`, `LoginBrandButton.kt`, `CommonComponents.kt` (`AppInput`), `RkrIcon.kt`, `RkrAssetResourcesTest.kt`, `app/build.gradle`, CHANGELOG, KEPUTUSAN, panduan ini.
Perintah: `./gradlew assembleDebug`, lalu jalankan `:app:testDebugUnitTest` dari menu Jalankan task (tes yang berubah: `RkrAssetResourcesTest`, kini 99 ikon). Titik rawan kompilasi: `rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = ...)` dan `SheetValue.Hidden` di `EmailAuthSheet`; parameter `leading` dan `shape` baru di `AppInput`; `ButtonDefaults.outlinedButtonColors(containerColor = ..., disabledContainerColor = ...)` di `LoginBrandButton`; `border = null` pada `OutlinedButton`.
Tes di HP:
1. Keluar dari akun, buka halaman Akun: tampilannya harus mengikuti gambar keempat (ikon besar, daftar manfaat, tombol Google putih, pembatas, Discord/Facebook/Email, catatan kaki). Cek terang dan gelap.
2. Ketuk "Kebijakan Privasi" di bawah: halaman privasi terbuka di peramban.
3. Ketuk "Masuk dengan Email": lembar naik dari bawah. Kolom Email dan Kata sandi tidak tertutup papan ketik saat mengetik; tombol mata menampilkan dan menyembunyikan kata sandi; "Lupa kata sandi?" membuka mode atur ulang; "Daftar" membuka mode daftar; "Kembali ke Masuk"/"Masuk" kembali.
4. Selama proses masuk berjalan (tombol berubah "Memproses…"), lembar tidak boleh bisa ditutup dengan geser atau tombol X.
5. Masuk dengan Google, Discord, dan Facebook tetap jalan seperti sebelumnya, dan galat atau pemberitahuan tampil di bawah tombol.
6. Setelah masuk: halaman Akun yang sudah masuk (kartu profil, sinkron, keluar, hapus akun) tidak berubah.

# Panduan: Struktur kode dan fondasi

Urutan pasang dan daftar tes v2.2.65 sampai v2.2.110. Kembali ke [versi terbaru dan daftar kategori](../PANDUAN_PASANG_DAN_TES.md).

## v2.2.110 — Kesiapan rilis: layar lisensi, credentials stabil, dokumen Data Safety (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Satu berkas baru di `main` (`ui/screens/LicensesDialog.kt`); tidak ada yang perlu dihapus. Gradle akan mengunduh `androidx.credentials` 1.6.0; sinkronkan proyek bila diminta. Bila build gagal, kirim pesan galatnya apa adanya (kemungkinan: `SupabaseAuthManager.kt` bila ada API yang hanya ada di 1.7 alpha; sepengetahuan saya tidak ada).
Tes di HP:
1. Pengaturan > Data & Privasi: baris "Lisensi Sumber Terbuka" tampil di bawah "Versi Aplikasi"; ketuk Lihat: dialog dapat digulir dan ditutup; teks terbaca di tema terang dan gelap.
2. Login Google (wajib, karena `androidx.credentials` berganti versi): keluar dari akun lalu masuk lagi lewat tombol masuk di Pengaturan. Pilih akun, pastikan masuk berhasil dan nama atau email tampil.
3. Sinkron setelah login berhasil, dan fitur AI bawaan (butuh login) menjawab.
4. Batalkan pemilih akun di tengah proses: aplikasi tidak macet dan tidak menampilkan galat aneh.

## v2.2.109 — OCP: CrudStore generik dan daftar langkah sinkron (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: `data/db/CrudStore.kt`, `data/sync/SyncSteps.kt`, dan dua berkas tes. Tidak ada berkas yang perlu dihapus. Jalankan `./gradlew test`: ada 14 tes baru (11 `CrudStoreTest`, 3 `SyncStepsTest`); `LocalStorageTest` dan `WriteFailureTest` yang sudah ada harus tetap lulus, karena merekalah yang menjaga perilaku `LocalStorage`. Bila build gagal, kirim pesan galatnya apa adanya (titik paling mungkin: `standardSyncStep` di `SyncSteps.kt`, fungsi inline dengan tipe reified yang belum pernah dikompilasi).
Tes di HP (perilaku harus sama persis seperti sebelumnya):
1. Buat, ubah nama, sematkan, dan hapus Ruang Kerja, Bab, dan Materi; tutup paksa aplikasi lalu buka lagi: semuanya tetap seperti terakhir.
2. Tugas, Jadwal, dan Draf: tambah, ubah, hapus, lalu buka ulang aplikasi.
3. Diskusi: kirim pesan dengan jawaban streaming, buat utas kedua, hapus utas: pesan utas yang dihapus ikut hilang, utas lain utuh.
4. Hapus Materi yang sudah di-embed lalu tanya di Diskusi: tidak ada kutipan dari Materi yang sudah dihapus.
5. Sinkronisasi (wajib, karena kode sinkron tidak bisa diuji tanpa akun): login Google, tekan Sinkron di Pengaturan. Pastikan berhasil; ubah satu Ruang Kerja, Bab, Materi, Tugas, dan Draf, hapus satu Bab, sinkron lagi, lalu cek di HP kedua atau setelah masuk ulang bahwa perubahan dan penghapusan tiba. Flashcard: buat satu set, sinkron, lalu cek di perangkat lain.
6. Ganti akun Google lalu tekan "Pindah ke Akun Ini": data lokal lama terhapus, data akun baru muncul.

## v2.2.108 — SRP langkah 2: pecah tujuh berkas UI terbesar (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Ada 10 berkas baru (`AppRootDialogs.kt`, `AppNavigation.kt`, `AppNavRoutes.kt`, `WorkspaceListParts.kt`, `MindMapDialogs.kt`, `JadwalParts.kt`, `SettingsAiGroups.kt`, `SettingsAccountGroups.kt`, `DraftText.kt`, `ScheduleEntryParts.kt`); tidak ada berkas yang perlu dihapus. Tidak ada perubahan perilaku, jadi seluruh tampilan harus sama persis seperti sebelumnya. Bila build gagal, kirim pesan galatnya apa adanya (kemungkinan paling besar: referensi ke deklarasi `private` yang terlewat atau impor yang kurang).
Tes di HP (jelajahi semua layar yang disentuh):
1. Beranda: buka menu buat (tombol +), buat Ruang Kerja, tekan lama kartu untuk menu aksi, ganti tampilan daftar dan grid, buka drawer dari Beranda.
2. Bilah bawah: pindah antara Beranda, Aktivitas, dan Jadwal; masuk ke Bab lalu kembali; bilah bawah tersembunyi di luar tiga tab itu.
3. Bab, tab Mind Map: ketuk node (lembar detail), ubah node, ganti kategori, tambah node, tautkan node, buka garis besar.
4. Jadwal: ganti bulan, ketuk tanggal, buka menu buat, tambah entri jadwal lewat dialog, lihat daftar mendatang.
5. Pengaturan: buka tiap grup (Tampilan, Notifikasi, AI dan Lanjutan, Akun, Data); isi kunci Jina; ubah konfigurasi API; tekan Masuk dan Keluar akun; ekspor dan impor data.
6. Draf: buat Draf, ketik dengan format tebal, miring, judul, dan daftar; tutup dan buka lagi, isi harus sama.
7. Dialog tingkat akar: tutup Draf yang berisi kata kunci nama Ruang Kerja, dan buka Draf dari Pusat Notifikasi; dialog pencocokan Draf harus tetap muncul di layar mana pun.
8. Putar layar dan buka kembali aplikasi dari recent apps: tampilan dan posisi tetap.

## v2.2.107 — Fondasi data: kegagalan tulis terlihat dan hapus bertingkat yang aman (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Ada dua berkas baru di `main` (`util/NotifyThrottle.kt`) dan dua berkas tes baru; tidak ada berkas yang perlu dihapus. Revisi 2 menambahkan `ui/screens/ChapterDetailScreen.kt` (isinya sama dengan v2.2.101): bila build menolak `ChapterDetailUi`, `RingkasanUi`, atau `FlashcardUi` sebagai "Unresolved reference" di rute Bab `MainActivity`, berkas itu di proyek masih versi sebelum v2.2.101. Jalankan `./gradlew test`: ada 7 tes baru (4 di `WriteFailureTest`, 3 di `NotifyThrottleTest`).
Tes perilaku di HP (perilaku normal harus sama persis seperti sebelumnya):
1. Hapus sebuah Bab yang punya Materi, Flashcard, dan percakapan Diskusi: Bab hilang dan tidak ada sisa di Bab lain.
2. Hapus sebuah Ruang Kerja yang punya beberapa Bab, Tugas, dan Flashcard: Ruang Kerja dan Bab hilang; Tugas yang tertaut tetap ada tetapi tanpa Ruang Kerja.
3. Buat Flashcard dengan AI lalu tutup paksa aplikasi dan buka lagi: Flashcard tetap ada.
4. Pesan "Data tidak dapat disimpan..." sulit dipancing di HP (butuh penyimpanan penuh). Bila suatu saat muncul, catat apa yang sedang dikerjakan, lalu kosongkan ruang penyimpanan dan ulangi.

## v2.2.106 — SRP langkah 1: pecah NotebookEditor (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Ada dua berkas baru (`EditorBlockList.kt`, `EditorToolbar.kt`, keduanya di `ui/components/`); tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku editor harus sama persis seperti sebelumnya):
1. Buka sebuah Materi di editor: judul, isi, dan jumlah kata/karakter tampil benar.
2. Toolbar: tekan Bold, Italic, Underline, Coret, Bullet, Nomor, Kode, dan chip Normal/Judul/Subjudul; tombolnya menyala sesuai posisi kursor (pindahkan kursor ke teks tebal, ke judul, ke daftar: status tombol ikut berubah).
3. Sisipkan Tabel, Kotak Contoh, dan Gambar; hapus Tabel dan Kotak Contoh dengan tombol silang.
4. Menu AI (ikon bintang): enam aksi tampil, aksi berjalan, pil "AI sedang menulis…" muncul, dan galat tampil sebagai pesan.
5. Urungkan dan Ulangi dari header; pil "Disimpan otomatis" muncul setelah berhenti mengetik; ikon Simpan menampilkan "Tersimpan".
6. Ketuk ruang kosong di bawah teks: kursor pindah ke akhir blok terakhir dan keyboard terbuka. Pada Kotak Contoh, ketuk lalu keyboard terbuka juga.
7. Seret seleksi teks panjang: tidak lebih berat dari sebelumnya.

## v2.2.105 — DIP langkah 8: AppContainer dan RkrApplication (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Ada dua berkas baru (`AppContainer.kt`, `RkrApplication.kt`) dan `AndroidManifest.xml` ikut berubah (atribut `android:name` pada `<application>`); tidak ada berkas yang perlu dihapus. Pastikan KEDUA berkas baru itu ikut disalin: tanpa `RkrApplication.kt` atau tanpa perubahan manifest, aplikasi tetap jalan memakai cadangan `AppContainer(app)`, tetapi `LocalStorage` kembali satu per `AppViewModel`.
Tes (perilaku harus sama seperti sebelumnya; ini menyentuh jalur pembuatan semua data):
1. Buka aplikasi dari keadaan tertutup: layar pertama tampil secepat sebelumnya dan semua data lama ada.
2. Lakukan satu hal di tiap area: tambah Ruang Kerja dan Bab, tambah Materi, buat Ringkasan (AI), kirim pesan Diskusi, ganti tema di Pengaturan.
3. Pengaturan > Akun: masuk dengan Google, Sinkron Sekarang, lalu Keluar.
4. Tutup paksa aplikasi lalu buka lagi: data dan sesi login tetap ada.
5. Restart HP dengan pengingat tugas aktif: pengingat tetap berbunyi (menguji proses yang dihidupkan receiver tanpa membuat container).
6. Tombol Kembali sampai keluar aplikasi lalu buka lagi: aplikasi terbuka normal (menguji `AppViewModel` baru memakai container yang sama).

## v2.2.104 — DIP langkah 7: pembaca data latar belakang untuk receiver (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Ada empat berkas baru (dua di `main`, dua tes); tidak ada berkas yang perlu dihapus. Jalankan `./gradlew test`: ada 10 tes baru (3 di `BackgroundDataReaderTest`, 7 di `ReceiverRulesTest`); semuanya harus lulus.
Tes perilaku di HP:
1. Buat Tugas dengan pengingat aktif, restart HP; pengingat tetap berbunyi pada waktunya (menguji `BootReceiver`).
2. Aktifkan Pengingat Harian dan Saran Draf, restart HP, lalu cek keduanya masih aktif (alarm terpasang ulang).
3. Saran Draf: buat draf yang cocok dengan sebuah Ruang Kerja, diamkan lebih dari 7 hari (atau ubah tanggal HP), notifikasi saran muncul pada jam pengecekan; draf yang baru disimpan atau sedang ditunda tidak memicu notifikasi.

## v2.2.103 — DIP langkah 6: antarmuka LocalDataSource (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Ada satu berkas baru (`data/db/LocalDataSource.kt`); tidak ada berkas yang perlu dihapus.
Tes (perilaku harus sama seperti sebelumnya; ini perubahan tipe saja, tetapi semua data lokal lewat jalur ini):
1. Buka aplikasi: Ruang Kerja, Bab, Materi, Tugas, dan Draf yang sudah ada tampil lengkap (tidak ada yang hilang atau kosong).
2. Tambah, ubah, dan hapus satu Ruang Kerja, Bab, Materi, Tugas, entri Jadwal, dan Draf; tutup paksa aplikasi lalu buka lagi: perubahan tetap ada.
3. Hapus sebuah Bab yang punya Flashcard dan Diskusi, lalu cek tidak ada sisa Flashcard atau percakapan yatim di Bab lain.
4. Diskusi: kirim pesan dan biarkan jawaban AI mengalir sampai selesai; tutup lalu buka lagi, pesan tersimpan utuh tanpa pesan ganda.
5. Pengaturan > Akun: Pindah Akun membersihkan data lokal akun lama (bila bisa dites).
6. Ekspor Data menghasilkan berkas dengan isi yang lengkap.

## v2.2.102 — DIP langkah 5: antarmuka AuthSession (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Ada dua berkas baru (`auth/AuthSession.kt`, `auth/SupabaseAuthSession.kt`); tidak ada berkas yang perlu dihapus.
Tes (perilaku harus sama seperti sebelumnya):
1. Buka aplikasi dari keadaan tertutup: layar pertama tampil secepat sebelumnya (tidak macet beberapa detik; ini menguji bahwa perbaikan startup v2.2.94 masih berlaku).
2. Pengaturan > Akun: status "belum masuk" tampil; tombol Masuk dengan Google membuka pilihan akun; setelah masuk, email tampil dan sinkron otomatis berjalan.
3. Sinkron Sekarang berhasil; Keluar mengembalikan ke keadaan belum masuk.
4. Dalam keadaan belum masuk, fitur AI bawaan (misalnya Ringkasan) menampilkan pesan "butuh masuk"; setelah masuk, fitur yang sama berjalan normal.
5. Tutup lalu buka lagi aplikasi: sesi login tetap ada (tidak keluar sendiri).
6. Jadwal: tugas dengan sinkron kalender masih bisa dipakai (layar ini ikut membaca status login).

## v2.2.101 — ISP batch 3, langkah 7: ChapterDetailScreen (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (layar detail Bab harus tampil dan berperilaku sama seperti sebelumnya; semua tab ikut dites karena perakitannya dipindah):
1. Buka sebuah Bab: judul dan deskripsi Bab tampil di header; tab Materi, Catatan, Ringkasan, Mind Map, Flashcard, dan Diskusi bisa dipindah dengan ketuk maupun geser (di tab Mind Map geser layar tidak berpindah tab).
2. Materi: tambah Materi baru, impor dari URL, buka editor, sematkan (pin), tandai Favorit, dan hapus.
3. Catatan: ketik, tutup Bab, buka lagi; catatan tetap tersimpan.
4. Ringkasan: buat ringkasan; pesan galat (bila ada) bisa ditutup.
5. Mind Map: buat dengan AI, dari Ringkasan, dari kerangka, dan manual; tambah, ubah, hapus, dan geser simpul; tambah dan hapus tautan; hapus peta.
6. Flashcard: buat dengan AI, tambah kartu manual, hapus kartu, tutup pesan galat.
7. Diskusi: kirim pesan, buat percakapan baru, ganti dan hapus percakapan, ubah tingkat berpikir, batalkan jawaban yang sedang berjalan.
8. Pindah ke Bab lain dari daftar Bab: isi tiap tab berganti sesuai Bab yang dibuka.

## v2.2.100 — ISP batch 3, langkah 6b: WorkspaceListScreen, bagian dasbor, Jadwal, dan Draft (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku Beranda harus sama seperti sebelumnya):
1. Dasbor: Progres (jumlah Tugas selesai dan aktif), kartu Lanjutkan, Materi Terbaru, dan Akses Cepat (Draft, Favorit, Kalender, Todo List) tampil dan bisa dibuka.
2. Tugas Hari Ini: centang satu Tugas dan statusnya berubah.
3. Jadwal Hari Ini: tombol + menambah agenda; ketuk satu baris untuk mengubah atau menghapus agenda.
4. Tombol + (kanan bawah) lalu Draft: editor Draft layar penuh terbuka; tulis sesuatu, simpan otomatis berjalan, tutup, dan saran pindah ke Bab tetap muncul seperti biasa. Hapus Draft kosong tidak meninggalkan sisa.
5. Draft dari menu samping tetap membuka editor yang sama.
6. Daftar Ruang Kerja (bagian v2.2.99) tetap bekerja: buat, ubah nama, duplikat, hapus, ganti tampilan, cari.

## v2.2.99 — ISP batch 3, langkah 6a: WorkspaceListScreen, bagian daftar Ruang Kerja (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku Beranda harus sama seperti sebelumnya):
1. Beranda: daftar Ruang Kerja tampil (pertama kali sesaat tampil pemuat, lalu daftar atau keadaan kosong); tombol ganti tampilan Grid dan Daftar bekerja dan pilihan tetap tersimpan.
2. Tombol +: buat Ruang Kerja baru; Draft baru tetap terbuka seperti biasa.
3. Menu kartu: Ubah nama, Duplikat, Ekspor (berkas JSON terbagikan), Buat Laporan PDF (pesan "tersimpan di Documents/Ruang Kerja"), Pin ke atas dan lepas, tambah dan hapus Favorit, Hapus (dengan konfirmasi).
4. Cari: pencarian Ruang Kerja, Bab, dan Materi; hasilnya bisa dibuka.
5. Pindahkan Draft manual dari menu samping: dialog "Pindahkan ke Ruang Kerja" tampil, daftar Ruang Kerja bisa dipilih, dan Batal menutupnya.
6. Dasbor (Progres, Jadwal Hari Ini, Akses Cepat, Materi Terbaru) tetap tampil dan berfungsi seperti sebelumnya.

## v2.2.98 — ISP batch 3, langkah 5: WorkspaceDetailScreen (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku halaman daftar Bab harus sama seperti sebelumnya):
1. Buka sebuah Ruang Kerja: daftar Bab tampil; tombol di kanan atas mengganti tampilan Grid dan Daftar, dan pilihan tetap tersimpan setelah aplikasi ditutup dan dibuka lagi.
2. Tombol +: Tambah Bab, Tambah Banyak Bab, Buat Otomatis (AI) dari topik, dan Scan Daftar Isi (foto, kamera, PDF); status dan pesan galat pembuatan Bab tampil di atas.
3. Menu kartu Bab: Edit (nama dan deskripsi), Duplikat, Pindahkan ke Ruang Kerja lain, Ekspor Bab (berkas JSON terbagikan), tambah dan hapus Favorit, Hapus (dengan konfirmasi).
4. Ketuk Bab untuk membuka detailnya; kembali ke daftar dan jumlah Bab di judul benar.

## v2.2.97 — ISP batch 3, langkah 4: TabMindMap (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku tab Mind Map harus sama seperti sebelumnya):
1. Bab tanpa peta: buat dengan AI dari materi, dari Ringkasan, dari Outline, dan buat manual; pesan galat AI (bila ada) tampil.
2. Peta yang sudah ada: geser dan zoom kanvas (swipe antar tab tidak aktif di tab ini), ketuk node, ciut/buka cabang, Fokus, filter kategori.
3. Mode Edit: ubah node (label, kategori, hubungan, urutan, rincian), tambah node anak, geser urutan node, hapus node, buat dan hapus cross-link.
4. Perkaya dengan AI; Hapus peta lalu buat ulang.
5. Pindah ke bab lain dan kembali: peta bab masing-masing tetap benar.

## v2.2.96 — ISP batch 3, langkah 3: JadwalScreen (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku tab Jadwal harus sama seperti sebelumnya):
1. Kalender: ganti bulan, pilih tanggal; titik hijau (Agenda) dan kuning (Tugas) tetap muncul; daftar "Agenda Mendatang" benar.
2. Agenda: tombol + lalu Jadwal; tambah, ubah, dan hapus agenda.
3. Tugas: tombol + lalu Todo List; tambah tugas dengan tenggat, prioritas, dan Ruang Kerja. Centang selesai, tandai favorit, hapus.
4. Menu titik tiga pada tugas: sinkron ke kalender (Google bila sudah login, kalender HP bila belum), pengingat (izin notifikasi tetap diminta), hapus tugas yang sudah tersinkron.
5. Kartu Todo List di Beranda dan item Favorit tugas tetap membuka Jadwal langsung di chip Tugas.
6. Pesan galat tugas (bila ada) tampil sebagai snackbar.

## v2.2.95 — ISP batch 3, langkah 2: TabMateri dan NotebookEditorScreen (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku tab Materi serta editor harus sama seperti sebelumnya):
1. Tab Materi: daftar materi tampil; tombol + lalu Tulis Materi membuka editor; simpan, lalu kembali dan materi muncul di daftar.
2. Impor dari URL (Jina), Foto dari Galeri, Ambil Foto, dan Impor PDF: hasilnya masuk sebagai materi baru.
3. Ketuk materi untuk membuka editor; tahan untuk mode pilih. Dalam mode pilih: sematkan, favorit, ekspor Markdown, bagikan, dan hapus; tombol kembali HP membatalkan pilihan lebih dulu.
4. Editor: aksi teks AI (jika diaktifkan) dan sisipkan gambar; tutup editor dengan tombol kembali.
5. `./gradlew :app:testDebugUnitTest` tetap lulus.

## v2.2.94 — Perbaikan startup: klien Supabase tidak lagi dibuat di main thread (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes:
1. Buka aplikasi dari keadaan mati total (tutup dari daftar aplikasi terbaru): layar pertama harus muncul lebih cepat, tanpa macet di splash. Bila masih lambat, kirim berkas `rkr-diagnostik-*.txt` yang baru di folder Unduh.
2. Pengguna yang sudah login: status login di Pengaturan muncul sesudah beberapa saat (awalnya "belum login" sesaat, lalu berubah); fitur AI bawaan dan Sinkron tetap berjalan.
3. Login Google lalu Sinkron otomatis; Keluar; ganti akun.

## v2.2.93 — ISP batch 3, langkah 1: SettingsScreen (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (tampilan dan perilaku Pengaturan harus sama seperti sebelumnya):
1. Tampilan: ganti mode gelap, warna aksen, dan bahasa; pilihan tetap tersimpan setelah aplikasi ditutup dan dibuka lagi.
2. Fitur Lanjutan: nyalakan, isi dan simpan API key, hapus konfigurasi; simpan dan hapus kunci Jina.
3. Notifikasi: jam tenang, pengingat harian, saran draft (izin notifikasi tetap diminta seperti biasa).
4. Akun: login Google, Sinkron, Keluar, ganti akun.
5. Data: Ekspor dan Impor (pemulihan) dari berkas.

## v2.2.92 — DIP langkah 4: composition root (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Berkas baru: `AppContainer.kt` dan `RkrApplication.kt`. `AndroidManifest.xml` ikut berubah (atribut `android:name`); tidak ada berkas yang perlu dihapus.
Tes (perilaku harus sama seperti sebelumnya):
1. Aplikasi terbuka normal; data Ruang Kerja, Bab, Materi tetap tampil (tidak ada data ganda atau hilang).
2. Putar layar atau ganti tema/bahasa lalu kembali: data tetap sama, tidak ada layar kosong sesaat.
3. Diskusi (kirim pesan), impor URL (Jina), Login Google dan Sinkron, ganti akun.
4. Pengingat Tugas dan Jadwal tetap berbunyi; boot ulang HP lalu pengingat tetap terpasang.
5. `./gradlew :app:testDebugUnitTest` tetap lulus.

## v2.2.91 — DIP langkah 3: antarmuka AiEngine dan sinkronisasi (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (perilaku harus sama seperti sebelumnya):
1. Diskusi: kirim pesan (mengalir), batalkan, ganti tingkat berpikir; jawaban dengan RAG (embedding materi).
2. Ringkasan AI, Mind Map (buat dan perkaya), Flashcard (buat dengan AI), aksi teks AI pada Materi, pembuatan Bab dari topik/teks.
3. Pengaturan Fitur Lanjutan: nyalakan, isi dan simpan API key, hapus konfigurasi; kunci Jina.
4. Login Google lalu Sinkron; ganti ke akun lain (cadangan dibuat, data ditarik ulang).
5. `./gradlew :app:testDebugUnitTest`: `FlashcardControllerTest` (6 tes) dan `ScheduleControllerTest` (3 tes) harus lulus.

## v2.2.90 — DIP langkah 2: antarmuka peran untuk lapisan data (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa. Tidak ada berkas yang perlu dihapus.
Tes (perilaku harus sama seperti sebelumnya):
1. Beranda dan Ruang Kerja: tambah, ubah nama, hapus Ruang Kerja; Bab ikut terhapus.
2. Bab: tambah, pindah, duplikat, hapus; Materi (tambah, ubah, hapus, impor URL); Flashcard (buat dan simpan).
3. Diskusi: kirim pesan, batalkan, buat/pilih/hapus utas; pencarian; Jadwal; Tugas; Draft dan saran pindah ke Bab.
4. Ekspor dan restore; ganti akun (cadangan) dan sinkron.
5. `./gradlew :app:testDebugUnitTest`: `ScheduleControllerTest` (3 tes) harus lulus, tes lain tetap lulus.

## v2.2.89 — DIP lapis data langkah 1: satu klien HTTP dan satu Json (rev2: build sukses; tes perilaku belum dilaporkan)
Pasang (rev2): salin berkas dari zip ke path yang sama, timpa (yang berubah dari rilis pertama hanya `AppViewModel.kt`). Hapus manual `network/AiHttpClient.kt` (di zip isinya kosong; kalau dibiarkan tetap aman).
Tes (perilaku harus sama):
1. Diskusi: kirim pesan (jalur ai-proxy), lalu coba dengan API key Gemini pribadi dan Groq/Cerebras kalau ada.
2. Materi: impor dari URL (Jina) dan tambah Tugas dengan pengingat kalender Google (jika dipakai).
3. Ekspor/restore, ganti akun (cadangan JSON), dan boot ulang HP (pengingat Tugas tetap jadi).
4. `./gradlew :app:testDebugUnitTest`: `HttpClientsTest` (4 tes) harus lulus.

## v2.2.88 — ISP Aktivitas, Favorit, Flashcard, Diskusi (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build seperti biasa.
Tes (semua harus berperilaku sama seperti sebelumnya):
1. Tab Aktivitas: linimasa 7 hari terakhir tampil; ketuk draft membuka editor draft; ketuk bab/tugas berpindah layar.
2. Favorit: tandai/lepas hati pada Ruang Kerja, Bab, Materi, Tugas, dan Draft; daftar ikut berubah. Ketuk draft membuka editor.
3. Tab Flashcard: buat kartu dengan AI, tambah kartu manual, hapus kartu, pesan galat bisa ditutup.
4. Tab Diskusi: kirim pesan, batalkan saat mengalir, buat/pilih/hapus utas, ganti tingkat berpikir.

## v2.2.87 — ISP layar kecil (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip, build. Tidak ada file baru atau penghapusan.

Tes (semuanya harus persis seperti sebelumnya):
1. Beranda > ikon cari: ketik kata, hasil muncul; ketuk hasil Ruang Kerja/Bab/Materi membuka tujuannya.
2. Bab > tab Catatan: ketik lalu Simpan; tutup-buka bab, catatan tetap ada.
3. Bab > tab Ringkasan: tombol buat ringkasan, loading, pesan error + tombol Tutup.
4. Pusat Notifikasi: daftar saran draft tampil; ketuk satu membuka ulang saran.
5. Draft: buat draft baru (tombol di Beranda), ketik, tunggu autosave, tutup; buka lagi dari daftar draft; kosongkan isi lalu tutup (draft terhapus); menu "Hapus"; saran pindah ke Ruang Kerja muncul seperti biasa.

## v2.2.86 — Hapus layar debug "Cek Limit AI" (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip, lalu hapus manual `app/src/main/kotlin/com/ruangkerja/companion/debug/AiUsageDebugActivity.kt` (sudah dikosongkan di zip) dan foldernya.

Tes:
1. Build sukses; di app drawer HP hanya ada SATU ikon (Ruang Kerja Ringkas). Kalau ikon "Cek Limit AI" masih ada, itu sisa pemasangan lama: pasang ulang/hapus app lalu pasang lagi.
2. Chat Diskusi, Ringkasan AI, dan embedding (simpan materi) tetap jalan lewat server.

## v2.2.85 — Tulis disk streaming Diskusi dibatasi (build sukses; tes perilaku belum dilaporkan)

Pasang: zip ini KUMULATIF dengan v2.2.84 (cukup pasang yang ini; hapus manual tiga file resource di bagian v2.2.84).

Tes:
1. Diskusi: kirim pertanyaan yang jawabannya panjang. Teks tetap mengalir halus seperti sebelumnya.
2. Biarkan jawaban selesai, tutup paksa app, buka lagi: jawaban lengkap dan status Selesai.
3. Kirim pertanyaan panjang, lalu tutup paksa app SAAT jawaban masih mengalir. Saat dibuka lagi, sebagian jawaban sebelum ±1 detik terakhir masih ada.
4. Tombol batalkan: jawaban sebagian tersimpan dengan status Dibatalkan.
5. Matikan internet di tengah jawaban: pesan berstatus Gagal tersimpan dengan teks sebagian.
6. `./gradlew test`: tes baru di `LocalStorageTest` lulus.

## v2.2.84 — Pembersihan dead code dan Regex (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip lalu HAPUS MANUAL tiga file resource sisa templat (zip tidak bisa menghapus):
`app/src/main/res/layout/activity_main.xml`, `app/src/main/res/xml/interaction_service.xml`, `app/src/main/res/xml/recognition_service.xml`.
Lalu Sync Gradle dan build.

Tes (semuanya harus tampil dan berfungsi seperti sebelumnya):
1. Tema terang dan gelap: warna kartu, tombol bahaya/sukses/peringatan tidak berubah.
2. Editor materi/draft: tombol daftar bernomor dan daftar poin (nyalakan/matikan di baris yang sudah bernomor).
3. Tabel: sisipkan tabel, edit sel, lihat di mode baca (baris pemisah `---` tidak tampil sebagai data).
4. Ekspor PDF laporan Ruang Kerja: judul, **tebal**, *miring*, `kode` tampil benar.
5. Mind map: impor dari teks dan tambah simpul; Impor URL tetap jalan.
6. `./gradlew test` tetap lulus.

## v2.2.83 — Kunci tulis penyimpanan lokal (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip lalu build. Tidak ada file baru, migrasi, atau penghapusan.

Tes:
1. Pakai app seperti biasa: buat Ruang Kerja/Bab/Materi/Tugas, edit, hapus. Semua tetap tersimpan setelah app ditutup paksa lalu dibuka lagi.
2. Diskusi: kirim pesan lalu, selagi jawaban mengalir, tambah Tugas atau ubah materi. Pesan Diskusi dan perubahan lain sama-sama tersimpan.
3. Opsional, di AndroidIDE: jalankan `./gradlew test`. Tes baru `insert paralel dari banyak coroutine tidak ada yang hilang` harus lulus (60 dari 60).

## v2.2.82 — Perbaikan impor URL (Jina) dan interface pengekstrak (belum dites)

Pasang: timpa file dari zip lalu build (satu file baru: `network/WebContentExtractor.kt`). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes:
1. Impor dari URL artikel biasa (mis. Wikipedia atau blog): materi baru muncul dengan JUDUL terisi dari judul halaman, isi tanpa URL gambar dan tanpa tautan kosong `[](...)`.
2. Impor URL yang salah ketik atau tidak ada (404), dan saat mode pesawat: muncul pesan error berbahasa Indonesia yang jelas, bukan "HTTP 404" mentah atau pesan teknis.
3. Pengaturan > Lanjutan (aktifkan Fitur Lanjutan) > "Pengambilan Konten Web": isi Jina API key, Simpan, lalu impor URL lagi; hapus key lewat "Hapus key". Kalau punya key tidak valid, impor menampilkan "API key Jina ditolak".
4. Impor beberapa URL berturut-turut sampai kena batas: harus muncul pesan "sedang sibuk" (bukan gagal diam-diam), dan percobaan ulang otomatis terjadi sebelumnya.
5. Diskusi: kirim pesan lalu langsung pindah ke percakapan lain saat menunggu, dengan sengaja gagal (mode pesawat): pesan error tidak boleh muncul di percakapan yang baru dibuka.

## v2.2.81 — Pecah domain Diskusi (belum dites)

Pasang: timpa file dari zip lalu build (satu file baru: `viewmodel/DiskusiController.kt`; `AppViewModel.kt` ikut berubah). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (perilaku seharusnya sama persis):
1. Buka Bab A yang sudah punya riwayat Diskusi: percakapan TERAKHIR terbuka otomatis. Pindah ke Bab B: riwayat Bab A tidak sempat muncul sekilas. Bab tanpa percakapan: tampilan kosong.
2. Kirim pesan pertama di bab tanpa percakapan: thread baru muncul di riwayat dengan judul dari pesan itu, jawaban mengalir bertahap (streaming), lalu selesai.
3. Tombol stop saat jawaban mengalir: jawaban berhenti, teks yang sudah masuk tetap ada (bukan pesan "Error"). Kirim pesan berikutnya: pesan yang dibatalkan tidak ikut terbaca AI.
4. "Percakapan baru", pilih percakapan lama dari riwayat, dan hapus percakapan (yang sedang dibuka maupun bukan) bekerja.
5. Salam singkat ("Hai", "Terima kasih") dijawab tanpa menunggu pencarian materi; pertanyaan tentang isi materi tetap dijawab berdasarkan materi. Pemilih level thinking tetap kepilih setelah app dibuka ulang.

## v2.2.80 — Pecah Detail Bab, Materi, dan Ringkasan AI (belum dites)

Pasang: timpa file dari zip lalu build (dua file baru: `viewmodel/ChapterDetailController.kt` dan `viewmodel/MaterialController.kt`; `AppViewModel.kt` dan `ChapterController.kt` (komentar saja) ikut berubah). Tidak ada migrasi dan tidak ada file yang harus dihapus.

Tes (perilaku seharusnya sama persis):
1. Buka Bab A lalu Bab B: Bab B tidak sempat menampilkan isi Bab A sekilas. Buka lagi Bab A: Mind Map, Flashcard, dan riwayat Diskusi terakhir ikut berganti.
2. Tambah materi baru, lalu ubah: tersimpan. Di Diskusi, pertanyaan tentang isi materi itu dijawab berdasarkan materi (RAG terindeks).
3. Impor materi dari URL: masuk sebagai materi baru dengan struktur rapi. Pin dan hapus materi bekerja.
4. Di editor materi, aksi AI di teks terpilih (rapikan/ringkas dst.) tetap mengganti teks; kalau gagal muncul Toast pesan error.
5. Tombol Ringkas dengan AI di tab Ringkasan: loading muncul, hasil tersimpan; bab tanpa materi menampilkan "Tambahkan materi dulu."; simpan catatan/ringkasan manual langsung tampil di layar.

## v2.2.79 — Pecah domain Bab (daftar) (belum dites)

Pasang: timpa file dari zip lalu build (satu file baru: `viewmodel/ChapterController.kt`; `WorkspaceController.kt` dan `ChapterGenerationController.kt` ikut berubah). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (perilaku seharusnya sama persis):
1. Buka sebuah Ruang Kerja: daftar Bab muncul sesuai urutan. Tambah Bab satu per satu (nama saja, dan dengan deskripsi).
2. Tambah Bab massal (tempel daftar, dan nomor otomatis): semua Bab masuk di akhir daftar, baris kosong dilewati.
3. Ubah nama/deskripsi Bab, lalu pindahkan Bab ke Ruang Kerja lain: muncul di Ruang Kerja tujuan, hilang dari asal.
4. Duplikat Bab: salinan "(Salinan)" muncul dengan materi dan flashcard yang sama, tidak jadi favorit. Hapus Bab: hilang.
5. Duplikat Ruang Kerja (memakai fungsi salin yang sama): isi Bab, materi, flashcard ikut tersalin. Pembuatan Bab dengan AI masih menambahkan Bab di akhir daftar.

## v2.2.78 — Pecah empat domain kecil (build sukses rev2; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip lalu build (empat file baru di `viewmodel/`: `SearchController.kt`, `WorkspaceController.kt`, `EditorController.kt`, `ChapterGenerationController.kt`; dua file layar ikut berubah: `SearchScreen.kt`, `TabMateri.kt`). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (perilaku seharusnya sama persis):
1. Pencarian: ketik 2 huruf atau lebih; hasil Ruang Kerja, Bab, dan Materi muncul dan bisa dibuka (hasil Materi membuka Bab-nya).
2. Ruang Kerja: tambah, ubah nama/warna, pin, hapus. "Duplikat": salinan muncul dengan akhiran "(Salinan)", berisi semua bab, materi, dan flashcard, serta tidak ikut jadi favorit.
3. Editor Materi: buka materi baru dan materi lama dari tab Materi; editor terbuka dengan isi yang benar, simpan lalu kembali: perubahan tersimpan.
4. Pembuatan Bab AI: dari topik (Ruang Kerja > buat bab dengan AI) dan dari pindaian teks: indikator loading tampil, bab muncul di akhir daftar. Mode pesawat: muncul pesan error.
5. Duplikat satu Bab (bukan Ruang Kerja) masih berjalan, karena memakai fungsi salin yang sama.

## v2.2.77 — Pecah domain Akun & Sinkronisasi (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip lalu build (satu file baru: `viewmodel/AccountSyncController.kt`). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (Pengaturan > Akun; perilaku seharusnya sama persis; perlu koneksi internet):
1. Masuk dengan Google: indikator loading tampil, lalu status login berubah, dan sinkron otomatis berjalan (waktu "terakhir sinkron" terisi).
2. Tombol "Sinkron Sekarang": berjalan, waktu terakhir sinkron diperbarui. Matikan internet lalu coba: muncul pesan error, bukan crash.
3. Keluar: status kembali ke belum login.
4. Kalau punya dua akun: masuk dengan akun BERBEDA dari yang terakhir disinkron: muncul peringatan dan tombol "Pindah ke Akun Ini"; sinkron tidak berjalan otomatis sebelum dikonfirmasi. Setelah "Pindah ke Akun Ini": data akun baru tampil.

## v2.2.76 — Pecah domain Ekspor/Backup (belum dites)

Pasang: timpa file dari zip lalu build (satu file baru: `viewmodel/ExportController.kt`). Tidak ada migrasi dan tidak ada file yang perlu dihapus. Format file ekspor tidak berubah.

Tes (perilaku seharusnya sama persis):
1. Pengaturan > Ekspor Data: file .zip terbentuk dan bisa dibagikan. Lalu "Pulihkan dari file" dengan zip itu: muncul konfirmasi, data kembali, dan jumlah Ruang Kerja yang dilaporkan benar.
2. Menu Ruang Kerja > Ekspor: file .json terbentuk dan bisa dibagikan.
3. Menu Ruang Kerja > Laporan Belajar (PDF): PDF tersimpan di Documents/Ruang Kerja dan bisa dibuka.
4. Menu Bab > Ekspor: file .json terbentuk dan bisa dibagikan.
5. Pulihkan dari file yang BUKAN hasil ekspor (mis. zip lain): muncul pesan error, bukan crash.

## v2.2.75 — Pecah domain Preferensi (build sukses; tes perilaku ditunda William)

Pasang: timpa file dari zip lalu build (satu file baru: `viewmodel/PreferencesController.kt`). Tidak ada migrasi dan tidak ada file yang perlu dihapus. Pengaturan lama pengguna tetap terbaca (nama key tidak berubah), jadi TIDAK perlu hapus data aplikasi.

Tes (di Pengaturan; perilaku seharusnya sama persis):
1. Ganti tema terang/gelap dan aksen warna: berubah langsung. Tutup app sepenuhnya lalu buka lagi: pilihan masih sama.
2. Ganti bahasa: berubah dan tetap setelah app dibuka ulang.
3. Beranda: ganti tampilan grid/daftar. Setelah app dibuka ulang, pilihan tetap.
4. Hidupkan "Pengingat Harian": alarm terjadwal (notifikasi muncul sesuai jadwal; kalau perlu tes cepat, pakai cara yang biasa kamu pakai). Matikan: tidak ada notifikasi lagi.
5. Hidupkan lalu matikan "Notifikasi Saran Draft" dan "Jam Tenang": saklar mengikuti dan tetap setelah app dibuka ulang.

## v2.2.74 — Pecah domain Flashcard (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip lalu build (dua file baru: `FlashcardController.kt` dan `MindMapController.kt`; zip ini sudah mencakup v2.2.73). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (perilaku seharusnya sama persis; semua di tab Flashcard sebuah Bab):
1. Bab dengan ringkasan: "Buat dengan AI". Kartu muncul dan ditambahkan di bawah kartu yang sudah ada.
2. Tambah kartu manual (depan dan belakang), lalu hapus satu kartu.
3. Tutup app sepenuhnya lalu buka Bab yang sama: kartu masih ada. Pindah ke Bab lain: kartu Bab itu yang tampil, bukan kartu Bab sebelumnya.
4. Mode pesawat lalu "Buat dengan AI": muncul pesan error di tab Flashcard. Buka Bab lain lalu kembali: pesan error hilang.

## v2.2.73 — Pecah domain Mind Map (belum dites)

Pasang: timpa file dari zip lalu build (ada satu file baru: `viewmodel/MindMapController.kt`). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (perilaku seharusnya sama persis; semua di tab Mind Map sebuah Bab):
1. Bab yang sudah punya ringkasan: "Buat dengan AI". Peta muncul; indikator loading tampil lalu hilang.
2. "Dari ringkasan" (tanpa AI), lalu "Lengkapi dengan AI": kategori/hubungan terisi, label dan hierarki tidak berubah.
3. Edit manual: tambah node, ubah label/kategori, geser naik/turun, tambah dan hapus tautan, hapus node.
4. Tutup app sepenuhnya lalu buka Bab yang sama: peta masih ada (tersimpan). Pindah ke Bab lain: peta Bab itu yang tampil, bukan peta Bab sebelumnya.
5. "Hapus peta": peta hilang dan tidak muncul lagi setelah app dibuka ulang.
6. Mode pesawat lalu "Buat dengan AI": muncul pesan error, bukan crash.

## v2.2.72 — Pecah domain Jadwal (belum dites)

Pasang: timpa file dari zip lalu build (ada satu file baru: `viewmodel/ScheduleController.kt`). Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (perilaku seharusnya sama persis):
1. Layar Jadwal: tambah jadwal rutin (judul, jam, lokasi, pilih hari): muncul di hari yang dipilih dan di kartu "Jadwal Hari Ini" Beranda (kalau hari ini termasuk).
2. Coba simpan tanpa judul, atau tanpa memilih hari: tidak ada yang tersimpan.
3. Ubah jadwal (jam atau hari): perubahan tampil di Jadwal dan Beranda.
4. Hapus jadwal: hilang dari keduanya.
5. Tutup app sepenuhnya lalu buka lagi: jadwal masih ada (lokal).

## v2.2.71 — Saklar Fitur Lanjutan mati = selalu AI bawaan RKR (belum dites)

Pasang: timpa file dari zip lalu build. Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (di Pengaturan > Fitur Lanjutan; key Gemini terisi di form):
1. Saklar MATI, key tetap terisi: kirim pesan di Diskusi. Balasan mengalir bertahap (streaming = tanda lewat ai-proxy; lewat Gemini langsung balasan datang sekaligus). Ringkas satu Materi: berhasil.
2. Saklar MATI, logout, pakai fitur AI: muncul pesan "butuh masuk (login)". Sebelumnya, dengan key lama tersimpan, AI tetap jalan tanpa login.
3. Saklar HIDUP dengan key Gemini valid: Diskusi datang sekaligus (tanpa streaming), fitur AI lain berhasil tanpa login.
4. Matikan saklar lalu hidupkan lagi: form masih berisi key tadi (key tidak terhapus).
5. Materi baru yang di-embed lalu ditanya di Diskusi (saklar mati): jawaban masih memakai konteks materi.

## v2.2.70 — Pecah domain Tugas (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip lalu build. Tidak ada migrasi dan tidak ada file yang perlu dihapus.

Tes (perilaku seharusnya sama persis, semua lewat layar Jadwal kecuali dicatat):
1. Buat tugas baru dengan deadline: muncul di daftar Jadwal dan di kartu Tugas Beranda.
2. Ketuk centang tugas tiga kali: status berganti belum → proses → selesai → belum. Dari Beranda juga bisa.
3. Aktifkan "Ingatkan Aku" pada tugas berdeadline: pengingat terjadwal. Tandai selesai: pengingat dibatalkan.
4. Aktifkan "Sinkron ke Kalender" (login Google: ke Google Calendar; tanpa login: ke kalender HP). Matikan lagi: event hilang.
5. Aktifkan sinkron atau pengingat pada tugas TANPA deadline: muncul pesan "Tugas ini belum punya deadline."
6. Hapus tugas yang tersinkron: tugas hilang dan event kalendernya ikut terhapus.
7. Tandai tugas Favorit dari menu, buka tab Favorit: tugas ada di sana.

## v2.2.69 — Pecah GeminiService (build sukses; tes perilaku belum dilaporkan)

Pasang: timpa file dari zip lalu build. Tidak ada migrasi.

Setelah build sukses, hapus satu file kosong (isinya hanya komentar, tidak ada yang memanggil):
1. `app/src/main/kotlin/com/ruangkerja/companion/network/GeminiService.kt`

Tes (perilaku seharusnya sama persis; yang dicek jalur yang lewat kode baru):
1. Login, buka Diskusi, kirim pesan: balasan mengalir bertahap (streaming lewat ai-proxy). Tekan Stop di tengah jawaban: berhenti.
2. Ringkas satu Materi, buat Mind Map, dan buat Kartu: ketiganya berhasil (jalur ai-proxy non-streaming).
3. Buka Materi yang sudah di-embed dan tanya di Diskusi: jawaban masih memakai konteks materi (embedding lewat ai-proxy).
4. Logout lalu pakai fitur AI: muncul pesan "butuh masuk (login)", bukan crash.
5. Layar debug statistik AI (AiUsageDebugActivity): angka provider/perangkat/akun tampil.
6. Hanya kalau punya key sendiri: Pengaturan > Lanjutan, isi key Gemini, ulangi langkah 1 dan 2. Balasan Diskusi datang sekaligus (tanpa streaming), dan fitur lain berhasil tanpa login.

## v2.2.68 — Rename file (sudah dites William: build sukses)

Pasang: timpa file dari zip lalu build. Tidak ada migrasi.

Setelah build sukses, hapus tiga file kosong dari project (isinya hanya komentar, tidak ada yang memanggil):
1. `app/src/main/kotlin/com/ruangkerja/companion/network/CalendarService.kt`
2. `app/src/main/kotlin/com/ruangkerja/companion/util/ChapterNamer.kt`
3. `app/src/main/kotlin/com/ruangkerja/companion/ui/screens/TaskScreen.kt`

Tes: karena tidak ada perubahan perilaku, cukup pastikan build sukses dan tiga alur ini masih jalan: tambah Tugas dengan "Sinkron ke Kalender" (kalender perangkat), pindahkan draft ke Ruang Kerja (nama Bab usulan muncul), dan judul draft di drawer tampil seperti biasa.

## v2.2.67 — Favorit (sudah dites William: jalan)

Pasang: tidak ada migrasi database. Timpa file dari zip, build, pasang.

Tes di perangkat:
1. Beranda → menu titik tiga kartu Ruang Kerja → "Tambah ke Favorit" → buka Beranda → Favorit: Ruang Kerja itu muncul.
2. Ulangi untuk Bab (menu kartu bab), Tugas (menu baris tugas di Jadwal), Draft (menu titik tiga di drawer).
3. Materi: tahan lama satu atau beberapa materi → ikon hati di bilah atas → muncul di Favorit.
4. Sinkron, lalu cek Favorit lagi: tandanya harus tetap ada (Ruang Kerja, Bab, Materi, Tugas, Draft).
5. Edit isi draft favorit lalu simpan, edit materi favorit lalu simpan: tandanya harus tetap ada.
6. Duplikat Ruang Kerja/Bab favorit: salinannya tidak ikut favorit.
7. Di layar Favorit, ikon hati melepas favorit seperti biasa.

Catatan: status favorit hanya tersimpan di perangkat ini, tidak ikut sinkron antar-perangkat.

## v2.2.66 — Pindai draft lama (sudah dites William: aman)

Pasang: tidak ada migrasi. Efek yang diharapkan: draft lama yang cocok nama Ruang Kerja muncul sebagai saran di Notifikasi; pop-up maksimal satu per app dibuka.

## v2.2.65 — Judul draft ikut sinkron (sudah dites William: aman)

Pasang: migrasi `supabase/migrations/20261127_drafts_title.sql` harus jalan SEBELUM app dipasang (sudah dijalankan ke Supabase RKR pada 27 Nov 2026). Tanpa kolom `title`, sinkron gagal; tidak ada data yang rusak dan aman diulang.

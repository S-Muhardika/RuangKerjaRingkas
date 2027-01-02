# Panduan Pasang dan Tes per Versi

Urutan pasang, langkah migrasi, dan daftar tes di perangkat. Riwayat perubahan ada di `CHANGELOG.md` (root project). Halaman ini hanya memuat versi terbaru, dari yang paling baru.

| Kategori lain | Cakupan |
|---|---|
| [APK rilis dan GitHub Actions](panduan/apk-rilis.md) | Membangun, menandatangani, dan memasang APK |
| [Catatan panjang dan AI](panduan/ai-dan-teks.md) | v2.2.140 sampai v2.2.149 |
| [Tampilan dan navigasi](panduan/tampilan.md) | v2.2.125 sampai v2.2.139 |
| [Akun, sinkron, dan keamanan](panduan/akun-dan-keamanan.md) | v2.2.111 sampai v2.2.124 |
| [Struktur kode dan fondasi](panduan/struktur-kode.md) | v2.2.65 sampai v2.2.110 |

## v2.2.179 — Tab bisa disembunyikan dan riwayat di kartu (BELUM DIKONFIRMASI BUILD)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

1. Periksa tab bawah: lebih pendek, mudah diketuk, dan tidak menutupi kartu pertanyaan Diskusi.
   Di halaman Bagian, ketuk panah di ujung tab bawah: tab hilang dan isi halaman sampai ke bawah. Di Diskusi panah ke atas ada di dalam kartu; di tab lain ada tombol bulat di kanan bawah (di Mind Map berada di atas tombol zoom). Ketuk panah itu: tab kembali.
2. Sembunyikan tab, keluar dari Bagian, lalu masuk lagi: tab tetap tersembunyi.
3. Di Diskusi, ketuk ikon jam di sebelah +: pilih percakapan lain, hapus satu, dan buat percakapan baru.
4. Tanyakan rumus penyusutan: jawabannya tanpa `\[` atau `\frac`.

## v2.2.178 — Pilih catatan, tabel di editor, dan pilih teks Diskusi
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

1. Buka catatan dengan banyak tabel: gulir dan ketik terasa lebih ringan daripada versi sebelumnya.
2. Ketuk sebuah sel: papan ketik muncul dan kursor berada di akhir teks. Pindah ke sel lain, lalu ke paragraf di luar tabel.
3. Ubah beberapa sel, tambah baris dan kolom, tutup catatan, lalu buka lagi: semua perubahan tersimpan.
4. Ubah isi sel, ketuk Urungkan lalu Ulangi: isi sel ikut berubah.
5. Di Diskusi, tekan lama satu pesan lalu tarik gagang pilihan ke pesan di bawahnya, kemudian salin: kedua pesan ikut tersalin.
6. Pada Bagian dengan dua catatan atau lebih, ketuk "Semua catatan", pilih satu, lalu tanyakan isi catatan lain di Diskusi: AI tidak memakai catatan yang tidak dipilih (gunakan percakapan baru).
7. Dengan satu catatan terpilih, buat Ringkasan dan Mind Map AI: hasilnya hanya memuat isi catatan itu. Hasil lama tergantikan.
8. Pilih "Semua catatan" kembali, lalu keluar dari Bagian dan masuk lagi: pilihan kembali ke semua.
9. Di Diskusi, periksa kartu pertanyaan: tombol + membuka "Pilih catatan" dan "Percakapan baru"; Thinking ada di kanan; kartu tetap di atas papan ketik dan melebar saat teks panjang.

## v2.2.177 — Pencarian Diskusi dan pesan galat
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

1. Keluar akun, ketuk "Masuk dengan Google", lalu tutup pemilih akun: tertulis "Login dibatalkan.".
2. Matikan internet, masuk dengan email: tertulis pesan tidak dapat terhubung.
3. Sambungkan Google Kalender atau Drive, lalu batalkan di layar izin: pesan singkat, tanpa kode.
4. Dalam keadaan masuk, matikan internet lalu tarik Beranda: pesan tidak dapat terhubung.
5. Di Diskusi, tanyakan satu istilah yang ada di catatan panjang: jawabannya memakai isi catatan itu.
6. Lanjutkan dengan "contohnya?": jawabannya masih tentang istilah yang sama.
7. Matikan internet lalu buat ringkasan atau ekspor ke Drive: pesan berbahasa Indonesia tanpa kode.
8. Di Diskusi, tekan lama jawaban lalu pilih teks; ketuk "Salin" dan tempel di catatan: tanpa tanda `**` atau `#`.
9. Ketik pertanyaan panjang: kolomnya melebar ke bawah. Tabel dan subjudul di jawaban tidak menampilkan tanda mentah.

## v2.2.176 — Tarik untuk muat ulang
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

1. Dalam keadaan masuk akun, tarik Beranda dari atas: muncul lingkaran putar, lalu hilang.
2. Ubah atau tambah catatan di perangkat kedua, sinkronkan, lalu tarik di perangkat pertama: perubahan muncul.
3. Ulangi di isi Ruang Kerja, Jadwal, Aktivitas, dan Favorit, termasuk saat daftarnya kosong.
4. Matikan internet lalu tarik: muncul pesan kegagalan dan lingkaran putar berhenti.
5. Keluar dari akun lalu tarik: tidak terjadi apa-apa.
6. Gulir ke bawah lalu kembali ke atas: tidak memicu muat ulang tanpa ditarik lebih jauh.

## v2.2.175 — Saringan pendaftaran
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

Server (sekali saja):

1. Terapkan `supabase/migrations/20270101_signup_guard.sql` ke database.
2. Di dasbor Supabase buka Authentication, Hooks, Add hook, pilih "Before User Created", jenis Postgres, schema `public`, fungsi `hook_before_user_created`, lalu aktifkan.

Tes (keluar dari akun dulu):

1. Daftar dengan alamat `@mailinator.com`: ditolak dengan pesan email sekali pakai.
2. Daftar dengan alamat Gmail Anda yang ditambah `+1`: ditolak.
3. Daftar dengan alamat Gmail yang sudah terdaftar tetapi diberi titik di tengahnya: ditolak.
4. Daftar dengan alamat baru yang normal: email konfirmasi masuk.
5. Pada layar "Cek Email Anda", "Salah alamat? Ganti email" sejajar.

## v2.2.174 — Jatah Diskusi per token

Server (ai-proxy v64) dan database sudah terpasang. Yang perlu dibangun hanya aplikasinya.

1. Buka Pengaturan, Penggunaan AI. Tampil "Sisa jatah Diskusi hari ini" dalam persen dan sisa permintaan fitur AI lain.
2. Catat kedua angka, kirim satu pesan di Diskusi sampai jawabannya selesai, lalu tekan Muat Ulang. Persen Diskusi turun sedikit atau tetap; sisa permintaan fitur lain tidak berkurang.
3. Buat ringkasan atau flashcard. Sisa permintaan fitur lain berkurang, persen Diskusi tetap.
4. Tambahkan materi yang sangat panjang (lebih dari sekitar 80.000 karakter), lalu tanyakan isinya di Diskusi.
5. Keluar dari akun, daftar dengan email baru. Tampil "Cek Email Anda"; tombol "Sudah Konfirmasi, Masuk" membuka formulir masuk.

## v2.2.173 — Judul otomatis
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

1. Impor PDF: judul catatan sama dengan nama berkas.
2. Foto dari galeri atau kamera: judul diambil dari baris pertama teks.
3. Bagikan PDF atau foto dari aplikasi lain ke RKR: judul juga terisi.

## v2.2.172 — Tabel dibaca dari garisnya (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Zip ini sudah termasuk v2.2.171.

Tes: impor ulang PDF Pengantar Akuntansi ke catatan baru, lalu buka mode baca.

1. Halaman 12 (posisi normal akun): menjadi tabel empat kolom.
2. Halaman 14, 26, dan 43: kolom sesuai aslinya.
3. Halaman 28 (neraca, tanpa garis): sama seperti sebelumnya.
4. Halaman 15: ada tabel jurnal, dan judul buku besar berbunyi "Saldo Debet" dan "Saldo Kredit".
5. Halaman 22: jurnal dua baris menjadi tabel.
6. Halaman 39: kolom NO, PERKIRAAN, dan JUMLAH terpisah.
7. Impor tidak terasa jauh lebih lama.

## v2.2.171 — Perbaikan tabel PDF (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

Tes: impor ulang PDF Pengantar Akuntansi ke catatan baru, lalu buka mode baca.

1. Halaman 14: tanggal berada di baris akunnya.
2. Halaman 26 dan 43: judul kolom berbunyi seperti "NERACA SALDO DEBET".
3. Halaman 21 dan 25: kalimat keterangan berada di luar tabel, baris pertama tabel tidak tebal.

## v2.2.170 — Tabel berkolom dari PDF (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Zip ini sudah termasuk v2.2.169.

Tes: impor ulang PDF Pengantar Akuntansi ke catatan baru, lalu buka mode baca.

1. Halaman 14 (jurnal) dan 24 (neraca saldo): jumlah berada di kolom Debet atau Kredit sesuai aslinya.
2. Halaman 28 (neraca): Aktiva dan Pasiva berdampingan.
3. Halaman 26 (kertas kerja): tabel dapat digeser ke samping.
4. Bandingkan beberapa angka dengan PDF. Judul kolom bertingkat bisa terbagi tidak rapi, dan sebagian soal transaksi tetap berupa teks biasa.

## v2.2.169 — Simbol poin PDF (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

Tes: impor ulang PDF Pengantar Akuntansi, lihat halaman 4 dan 5 ("Laporan laba-rugi", "Laporan arus kas"): tiap poin diawali "•".

## v2.2.168 — Perbaikan hasil impor PDF (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

Tes dengan PDF Pengantar Akuntansi:

1. Halaman 3: nomor "3. Pemakai" dan "4. Bidang" sesuai aslinya.
2. Halaman 14 (jurnal): "KAS" dan jumlahnya berada pada baris yang sama.
3. Nomor halaman tidak muncul sendirian di antara paragraf.

## v2.2.167 — Teks PDF langsung, OCR foto miring, PDF lebih tajam (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.

Tes:

1. Foto selembar tulisan dengan ponsel tegak, lalu mendatar, lewat impor kamera: teksnya terbaca benar di keduanya.
2. Impor foto lama dari galeri yang tampil tegak: teks terbaca.
3. Impor PDF berhuruf kecil (catatan kaki, tabel): bandingkan dengan versi lama. Prosesnya boleh sedikit lebih lambat.
4. Impor PDF hasil ekspor Word (teksnya bisa diseleksi): cepat selesai dan ejaannya persis.
5. Impor PDF berteks lebih dari 50 halaman: berhasil. PDF hasil pindaian tetap terbaca lewat OCR.

## v2.2.166 — Sinkron foto antarponsel (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa (berkas baru: `data/sync/NoteImageSync.kt`, `network/NoteImageStore.kt`, `network/SupabaseUrl.kt`, `supabase/migrations/20261229_note_images_bucket.sql`, dan tes `NoteImageSyncTest.kt`), lalu push. Bucket Supabase sudah dibuat; SQL-nya tidak perlu dijalankan lagi.

Tes:

1. Di ponsel pertama tambah foto baru ke catatan, lalu Akun, Sinkron. Di ponsel kedua masuk dengan akun yang sama, Sinkron, buka catatan itu: foto tampil. Coba juga foto lama (JPEG).
2. Matikan internet di tengah sinkron, nyalakan lagi, Sinkron: foto yang tertinggal menyusul.
3. Ekspor Data dan PDF dengan foto baru (WebP): foto ikut dan tampil.
4. Hapus akun: hanya dengan akun percobaan.

## v2.2.165 — Foto ikut cadangan dan PDF (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa (dua berkas baru di `util/`: `NoteImages.kt` dan `BackupArchive.kt`, serta tes `NoteImagesTest.kt`), lalu push.

Tes:

1. Siapkan catatan berisi foto, satu set flashcard, dan satu draf.
2. Pengaturan, Ekspor Data: simpan berkas zipnya. Di dalamnya ada `data.json` dan folder `images`.
3. Cadangkan ke Google Drive, lalu buka PDF Workspace di Drive: foto tampil, bukan alamat berkas.
4. Uji pulih yang sebenarnya, di ponsel kedua atau profil pengguna lain: pasang aplikasi tanpa data, impor zip tadi, buka catatannya. Foto, flashcard, dan draf harus ada. Jangan hapus data ponsel utama untuk tes ini.
5. Cadangan lama (hanya `data.json`) masih bisa diimpor.

Catatan: foto belum ikut sinkron akun antarponsel. Foto yang berkasnya sudah tidak ada di ponsel tidak bisa ikut dicadangkan.

## v2.2.164 — Blok gambar dan sisip di posisi kursor (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa (tiga berkas baru: `editor/core/BlockText.kt`, `ui/components/NoteImage.kt`, dan tes `BlockTextTest.kt`), lalu push.

Tes (pakai catatan percobaan lebih dulu):

1. Buka catatan lama yang berisi gambar: foto tampil di mode edit, bukan teks alamat berkas.
2. Tulis dua paragraf, taruh kursor di ujung paragraf pertama, sisipkan Tabel: tabel berada di antara keduanya. Ulangi dengan Gambar (Galeri dan Kamera) dan Kotak Contoh.
3. Pada gambar, coba naik, turun, dan hapus, lalu Urungkan dan Ulangi.
4. Tutup catatan, buka lagi, periksa mode baca: urutan isi sama dan tidak ada baris kosong yang menumpuk.
5. Hapus tabel di tengah: teks di atas dan di bawahnya tersambung.
6. Ketik blok kode yang diapit ```, simpan, buka lagi: tiga tanda itu tetap utuh.
7. Jalankan AI Tulis Ulang pada teks di dekat gambar: gambar tetap ada.

Catatan: di 2.2.164 gambar belum ikut sinkron maupun cadangan; cadangan diperbaiki di 2.2.165.

## v2.2.163 — Input catatan: kotak ikon, Bagikan, banyak foto (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa (dua berkas baru: `SharedInbox.kt`, `ui/screens/BagikanMasukDialog.kt`), lalu push.
Tes: bagikan tautan dari Chrome, teks dari WhatsApp, 3 foto dari Galeri, dan PDF dari Drive, saat aplikasi tertutup dan saat terbuka; pilih 3 foto lewat Galeri; ketuk notifikasi saran draf saat aplikasi terbuka (harus ke Notifikasi); masuk dengan Google dan Facebook masih berhasil.

## v2.2.162 — PDF terbaca di Google Drive (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.
Tes: Cadangkan Sekarang, buka folder **Ruang Kerja Ringkas** di Drive, pastikan ada PDF tiap Workspace dan satu `.zip`; cadangkan lagi, PDF tidak boleh ganda; pulihkan.

## v2.2.161 — Cadangan Google Drive (build berhasil)
Sebelum tes, di Google Cloud Console (proyek OAuth yang sama): aktifkan **Google Drive API**, lalu di layar persetujuan OAuth tambahkan cakupan `https://www.googleapis.com/auth/drive.file`.
Pasang: salin berkas dari zip ke path yang sama, timpa (dua berkas baru: `auth/GoogleDriveAuth.kt`, `network/GoogleDriveService.kt`), lalu push.
Tes: Pengaturan → Koneksi → sambungkan Google Drive → Cadangkan Sekarang → cek berkas di Drive; ubah satu catatan, lalu Pulihkan Cadangan Terbaru; coba juga mode pesawat.

## v2.2.160 — Satu angka kuota AI (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push.
Tes: buka Penggunaan AI, pastikan hanya ada satu angka sisa dan satu bilah.

## v2.2.159 — Penggunaan AI, Koneksi, aksen Emerald (belum dibangun)
Pasang: salin berkas dari zip ke path yang sama, timpa (satu berkas baru: `ui/screens/SettingsServiceGroups.kt`), lalu push. Tanpa migrasi data dan tanpa perubahan server.
Tes: buka Penggunaan AI (sudah masuk, belum masuk, mode pesawat), pakai satu fitur AI lalu Muat Ulang; buka Koneksi, sambungkan Google Kalender; pada pemasangan baru aksen harus Emerald.

## v2.2.158 — Pengaturan per kategori (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: buka tiap kategori, tekan kembali (harus ke daftar, lalu keluar); ringkasan di daftar berubah setelah ganti tema, bahasa, notifikasi, dan Fitur Lanjutan; ekspor dan impor cadangan; buka lisensi. Cek mode gelap dan terang.

## v2.2.157 — Bagian, Catatan, dan catatan langsung di Workspace (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa (satu berkas baru: `data/db/RootNotes.kt`), lalu push. Tanpa migrasi data. Zip ini sudah berisi perubahan v2.2.156.
Tes: di Workspace kosong tambah catatan lewat tulis, URL, dan PDF, pastikan tidak muncul Bagian; sematkan, favorit, hapus; buka "Ringkasan & Alat AI"; tambah Bagian lalu pilih tujuan di dialog Tambah Catatan; duplikat Workspace dan cek catatannya; pindahkan draf ke Workspace; sinkronkan akun.

## v2.2.156 — Ketuk todo langsung selesai (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: ketuk lingkaran todo di Beranda, Jadwal, dan daftar todo Ruang Kerja (sekali selesai, sekali lagi batal). Di Jadwal, pilih "Tandai Dikerjakan" dari menu dan cek lingkaran kuning serta hitungan di Aktivitas.

## v2.2.155 — Pilih dan salin teks di mode baca (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: buka Materi dan Draf berisi, tekan lama teksnya, geser pegangan seleksi melewati beberapa paragraf, salin, lalu tempel di tempat lain. Cek juga gulir layar tetap lancar.

## v2.2.154 — Progres pindah ke Aktivitas
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: buat dua todo bertenggat hari ini, centang satu di Beranda (hitungan "1/2 selesai", yang selesai turun ke bawah), lalu buka Aktivitas dan cocokkan kartu progres.

## v2.2.153 — Poles tampilan tahap 1 (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: lihat Beranda, Jadwal, Progres, Pengaturan, detail bab, dan satu dialog, di mode gelap dan terang. Cari teks terpotong di tombol atau kartu.

## v2.2.152 — Jam Todo, kalender lebih kecil, nama hari (build berhasil)
Pasang: jalankan dulu `supabase/migrations/20261227_tasks_deadline_time.sql` (WAJIB sebelum aplikasi ini dipakai; tanpa kolom itu sinkron Todo gagal), lalu salin berkas, timpa, dan push.
Tes: tambah Todo, pilih tanggal (nama hari tampil) dan pengingat lalu pilih "30 mnt" (untuk tes, pakai jam 32 menit dari sekarang); cek daftar menampilkan jam; nyalakan sinkron dan cek jam acara di kalender; sinkronkan akun lalu pulihkan di perangkat. Cek ukuran kalender di tab Jadwal.

## v2.2.151 — Pemilih tanggal dari tombol sinkron dan pengingat (build berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: tambah Todo List tanpa tanggal, lalu nyalakan "Sinkron ke Kalender". Pemilih tanggal harus terbuka; setelah "Pilih", tombol menyala. Ulangi untuk "Ingatkan Aku". Jika dibatalkan, tombol tetap mati dan tanggal tetap kosong.

## v2.2.150 — Istilah Jadwal dan Todo List (build dan uji di perangkat berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: buka tab Jadwal; filter harus "Semua", "Jadwal", "Todo List". Cek juga Beranda, Progres, Aktivitas, Favorit, dan Ruang Kerja.

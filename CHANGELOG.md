# Changelog

Semua perubahan penting pada proyek ini dicatat di berkas ini.

Format mengikuti [Keep a Changelog 1.1.0](https://keepachangelog.com/id-ID/1.1.0/) dan penomoran versi mengikuti [Semantic Versioning](https://semver.org/lang/id/). Tanggal ditulis dalam format ISO 8601 (contoh: 2026-11-30). Kategori yang dipakai: Ditambahkan, Diubah, Usang, Dihapus, Diperbaiki, Keamanan.

Catatan:

- Berkas ini hanya memuat ringkasan standar tiap versi. Narasi kerja yang lebih panjang untuk versi 2.2.16 sampai 2.2.64 disimpan apa adanya di [`docs/riwayat/`](docs/riwayat/); tiap entri menautkan ke bagian aslinya. Laporan audit untuk versi yang lebih baru ada di [`docs/audit/`](docs/audit/).
- Status build dan hasil uji di perangkat tidak dicatat di sini. Cara memasang dan menguji tiap versi ada di [`docs/PANDUAN_PASANG_DAN_TES.md`](docs/PANDUAN_PASANG_DAN_TES.md). Versi yang belum dikonfirmasi dibangun oleh pemilik proyek diberi penanda "(BELUM DIKONFIRMASI BUILD)" pada judulnya.
- Versi 2.2.55 dan 2.2.56 tidak dicatat. Perubahan sebelum 2.2.16 tidak direkonstruksi; riwayatnya hanya ada sebagai komentar di dalam kode.
- Seri perbaikan UI (2.2.133 sampai 2.2.139) memakai satu aturan yang ditulis sekali di sini dan tidak diulang di tiap entri: teks tidak lebih kecil dari 12sp; ukuran setengah (12,5; 13,5; 14,5; 15,5) dibulatkan ke 13, 14, 14, dan 16sp; sudut kartu, kolom isian, dan tombol memakai `Radius` 8dp; tombol ikon dibesarkan ke 48dp bila tata letak muat, bila tidak 40dp. Alasan dan pengecualian tiap langkah ada di `docs/KEPUTUSAN.md` (K-56 sampai K-61) dan `docs/audit/ui-17des2026.md`.
- Tautan pembanding antarversi (`[2.2.89]: https://...compare/...`) akan ditambahkan setelah tag git `v<versi>` dibuat.

## [Unreleased]
### Ditambahkan
- Deskripsi draf Release diisi dari poin singkat versi tersebut di `CATATAN_RILIS.md`.
- Workflow "Rilis APK": membangun APK rilis bertanda tangan dan menyimpannya sebagai draf GitHub Release.
- `docs/ARSITEKTUR.md` (keadaan arsitektur saat ini) dan `docs/KEPUTUSAN.md` (catatan keputusan arsitektur, K-01 sampai K-29).
- `docs/audit/`: salinan laporan audit November 2026 beserta indeks, dan `docs/riwayat/`: arsip narasi lama changelog (Oktober dan November 2026) dengan jangkar per versi.
### Diubah
- Seluruh komentar di berkas Kotlin dipindahkan ke `CATATAN_KODE.md`. Kode tidak berubah.
- APK hasil GitHub Actions memakai konfigurasi dan kunci tanda tangan dari GitHub Secrets.
- APK hasil GitHub Actions diunduh langsung sebagai berkas `.apk`, tanpa ZIP.
- `CHANGELOG.md` ditulis ulang mengikuti Keep a Changelog 1.1.0: bagian `[Unreleased]`, tanggal ISO, kategori standar, satu entri per versi, bahasa formal, dan tautan ke arsip untuk versi lama.
- `README.md` bagian 13 (dokumentasi) diperbaiki agar menunjuk ke berkas yang benar-benar ada.
- Tes unit memakai `mock-maker-subclass` (`app/src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`). Mockito 5 bawaan (inline) tidak dapat memasang agennya di JVM AndroidIDE, sehingga 18 tes yang memakai `mock()` gagal di perangkat; semua yang di-mock (`Context`, antarmuka sinkron) tidak final, jadi mock subclass cukup.

### Dokumen
- `README.md` ditulis ulang: logo, fitur dan teknologi terkini, data dan privasi, serta cara membangun. Riwayat panjang yang sudah usang dilepas (tetap ada di riwayat Git).
- Situs `docs/` disusun ulang per kategori: Pengguna, Panduan, Teknis, dan Rilis publik. Panduan versi lama dipindah ke `docs/panduan/`, Catatan Keputusan dan daftar audit dikelompokkan per topik.
- `README.md` mencatat bahwa pengembangan dibantu Claude, AI buatan Anthropic.
- Situs `docs/` memakai tampilan baru yang dibangun dari berkas markdown lewat `docs/_build/build.py`, dengan gaya di `docs/assets/site.css`.
- `docs/privasi.html` (berlaku sejak 13 Desember 2026) dan `docs/PLAY_DATA_SAFETY.md` diselaraskan dengan perilaku kode: Auto Backup Android, berkas diagnostik crash di folder Unduhan, pengiriman otomatis potongan Materi untuk indeks pencarian (termasuk pengecualian kunci sendiri non-Gemini), nama depan pada Diskusi untuk kunci sendiri, URL impor beserta parameter, dan token Google Kalender yang tidak disimpan aplikasi. Tiga keputusan perilaku (N-1, N-9, N-5) dicatat sebagai terbuka di bagian 6 Data Safety.

## [2.2.179] - 2027-01-02 (BELUM DIKONFIRMASI BUILD)
### Ditambahkan
- Tab di bagian bawah halaman Bagian dapat disembunyikan dengan tombol panah, dan ditampilkan lagi lewat panah ke atas: di Diskusi berada di dalam kartu pertanyaan, di tab lain berupa tombol bulat di kanan bawah. Saat tersembunyi, tab tidak menyisakan ruang. Pilihan ini diingat.
- Tab bawah diperkecil dan jaraknya ke tepi dipersempit, sehingga isi halaman lebih tinggi.
### Diubah
- Riwayat percakapan Diskusi menjadi ikon di sebelah tombol + pada kartu pertanyaan. Baris judul percakapan di bagian atas dihapus.
### Diperbaiki
- AI diminta menulis rumus sebagai teks biasa. Sebelumnya rumus dapat tampil mentah dalam notasi LaTeX.

## [2.2.178] - 2027-01-02
### Ditambahkan
- Pilihan catatan untuk Diskusi, Ringkasan, dan Mind Map AI. Bawaannya semua catatan. Pilihan berlaku untuk ketiga tab selama Bagian yang sama dibuka, dan muncul bila Bagian berisi dua catatan atau lebih.
### Diubah
- Kolom pertanyaan Diskusi menjadi satu kartu: kolom ketik di atas, lalu tombol + (pilih catatan, percakapan baru), pilihan Thinking, dan tombol kirim. Pilihan Thinking dan catatan dipindahkan dari bagian atas layar ke kartu ini.
- Sel tabel di editor tampil sebagai teks biasa; hanya sel yang diketuk yang menjadi kolom isian. Sebelumnya setiap sel adalah kolom isian, sehingga catatan dengan banyak tabel terasa berat.
- Teks Markdown tiap blok dan tabel disimpan di cache, dan baru disusun ulang bila blok itu berubah. Sebelumnya seluruh catatan disusun ulang setiap 300 ms.
- Daftar blok editor tidak lagi digambar ulang setiap kali teks berubah.
- Indeks pencarian catatan disusun 10 detik setelah perubahan terakhir, dan hanya potongan yang berubah yang dikirim ke layanan embedding. Sebelumnya seluruh catatan diproses ulang pada setiap simpan otomatis, termasuk memakai kuota API key pengguna sendiri.
### Diperbaiki
- Teks di Diskusi dapat dipilih melintasi beberapa pesan. Sebelumnya pilihan berhenti di satu pesan.

## [2.2.177] - 2027-01-02
### Ditambahkan
- Di Diskusi, teks pesan dapat dipilih dan disalin, dan setiap jawaban memiliki tombol "Salin".
- Kolom pertanyaan Diskusi menampung beberapa baris (hingga lima baris terlihat).

### Diubah
- Diskusi mencari isi catatan dengan menggabungkan pencarian makna dan pencarian kata kunci. Bila pencarian makna gagal, kata kunci tetap dipakai.

### Diperbaiki
- Pertanyaan lanjutan di Diskusi (misalnya "contohnya?") kini dicari bersama pertanyaan sebelumnya.
- Pesan galat ekspor, impor, pemindaian, AI, kalender, dan profil tidak lagi menampilkan teks mentah.
- Tanda `**` di dalam tabel dan tanda `####` pada subjudul tampil apa adanya.
- Membatalkan login Google menampilkan kode galat teknis. Kini tertulis "Login dibatalkan.".
- Pesan galat login Google, izin Google Kalender dan Drive, serta sinkronisasi menampilkan keterangan berbahasa Indonesia, bukan teks mentah dari sistem atau server.

## [2.2.176] - 2027-01-01
### Ditambahkan
- Tarik layar dari atas untuk menyinkronkan data dari cloud di Beranda, isi Ruang Kerja, Jadwal, Aktivitas, dan Favorit. Hanya aktif bila sudah masuk akun. Kegagalan sinkron ditampilkan sebagai pesan singkat.

## [2.2.175] - 2027-01-01
### Keamanan
- Aturan pendaftaran di server (`hook_before_user_created` dan tabel `signup_blocked_domains`) menolak 12.730 domain email sekali pakai beserta subdomainnya, alamat bertanda +, dan variasi titik atau `googlemail.com` dari akun Gmail yang sudah ada. Daftar domain berasal dari proyek disposable-email-domains (CC0). Aturan baru berlaku sesudah diterapkan ke database dan diaktifkan di Supabase. Akun yang sudah ada tidak terpengaruh.

### Diperbaiki
- Teks "Salah alamat?" dan "Ganti email" pada layar "Cek Email Anda" tidak sejajar.
- Penolakan pendaftaran tampil sebagai pesan yang jelas.

## [2.2.174] - 2027-01-01
### Diubah
- Diskusi memakai jatah token harian sendiri (300.000 per akun dan per perangkat, paling sedikit 1.000 per pesan) dan tidak lagi mengurangi 60 permintaan milik fitur AI lain. Token diperkirakan dari jumlah karakter. Berlaku di server (ai-proxy v64) sejak 31 Desember 2026, juga untuk aplikasi versi lama.
- Halaman Penggunaan AI menampilkan sisa jatah Diskusi dalam persen.
- Sesudah mendaftar dengan email, formulir berganti menjadi layar "Cek Email Anda" yang menyebut alamat tujuan dan folder Spam. Pesan pada formulir masuk diperbesar.

### Ditambahkan
- Tabel `ai_token_daily` serta fungsi `reserve_ai_tokens` dan `adjust_ai_tokens` di database.

### Diperbaiki
- Pemrosesan embedding untuk materi yang terbagi menjadi lebih dari 100 potongan gagal. Potongan kini dikirim per 100.

## [2.2.173] - 2026-12-31
### Ditambahkan
- Judul catatan hasil impor terisi otomatis: PDF memakai nama berkas, foto dan kamera memakai baris pertama teks. Judul dari aplikasi yang membagikan tetap dipakai.

## [2.2.172] - 2026-12-30
### Diubah
- Tabel PDF yang bergaris dibaca dari garisnya (PdfBox), sehingga kolom, sel kosong, dan judul kolom mengikuti aslinya. Tabel tanpa garis tetap dikenali dari posisi teks.

### Diperbaiki
- Judul kolom "Saldo" yang bercabang menjadi "Saldo Debet" dan "Saldo Kredit".
- Baris pertama isi tabel tidak lagi ikut menjadi judul kolom.
- Tanggal dan uraian yang terbagi dua baris disatukan, begitu juga nomor dan nama akun di kertas kerja.
- Daftar bernomor terbagi menjadi kolom NO, PERKIRAAN, dan JUMLAH.
- Jurnal pendek dua baris menjadi tabel.
- Tabel jurnal dengan garis yang tidak lengkap tetap terbaca.

## [2.2.171] - 2026-12-30
### Diperbaiki
- Judul kolom tabel bertingkat digabung per kolom, tanpa kolom kosong tambahan.
- Tanggal jurnal berada di baris akunnya.
- Kalimat keterangan berada di luar tabel.
- Tabel tanpa judul kolom tidak lagi menebalkan baris pertama.
- Neraca saldo yang satu kolomnya kosong di halaman itu tetap menjadi tabel.

## [2.2.170] - 2026-12-30
### Ditambahkan
- Tabel berisi angka pada PDF berteks (jurnal, neraca saldo, neraca, kertas kerja) diimpor sebagai tabel berkolom, sehingga kolom Debet dan Kredit tetap terpisah.
### Diubah
- Tabel dengan lebih dari empat kolom pada tampilan baca dapat digeser ke samping.

## [2.2.169] - 2026-12-30
### Diperbaiki
- Simbol poin dari PDF tampil sebagai "•", tidak lagi sebagai karakter yang tidak terbaca.

## [2.2.168] - 2026-12-30
### Diperbaiki
- Nomor daftar hasil impor PDF dan foto tidak lagi diubah menjadi urutan mulai dari 1.
- Baris tabel pada PDF berteks dibaca menurut posisinya, sehingga nama akun dan jumlahnya tetap sebaris.
- Nomor halaman PDF tidak ikut masuk ke catatan.

## [2.2.167] - 2026-12-29
### Ditambahkan
- Teks PDF dibaca langsung dari lapisan teksnya (PdfBox-Android). OCR hanya dipakai untuk halaman pindaian atau halaman yang teksnya sedikit atau rusak.
### Diubah
- Batas PDF menjadi 200 halaman, dengan paling banyak 50 halaman yang perlu OCR (sebelumnya 50 halaman).
### Diperbaiki
- Foto yang diambil miring atau tegak dibaca OCR sesuai arah aslinya.
- Halaman PDF dirender lebih tajam sebelum dibaca OCR (sisi terpanjang 2400 piksel, sebelumnya sekitar 1700).

## [2.2.166] - 2026-12-29
### Ditambahkan
- Foto di catatan ikut sinkron akun antarperangkat, disimpan privat per akun. Menghapus akun ikut menghapus fotonya.
### Diubah
- Foto baru di catatan disimpan sebagai WebP, bukan JPEG.

## [2.2.165] - 2026-12-29
### Diperbaiki
- Foto di catatan ikut masuk cadangan (Ekspor Data dan Google Drive) dan dipulihkan bersama catatannya, termasuk di ponsel lain.
- Flashcard dan draf ikut masuk cadangan; sebelumnya tidak ikut.
- PDF laporan dan PDF di Google Drive menampilkan foto, bukan teks alamat berkas.
- Unggahan Google Drive memakai cara unggah bertahap (resumable), sehingga berkas di atas 5 MB tidak ditolak.

## [2.2.164] - 2026-12-29

### Ditambahkan
- Gambar di catatan tampil sebagai foto saat mengedit, dengan tombol naik, turun, dan hapus.
- Foto dapat diambil langsung dari kamera lewat tombol Gambar.

### Diubah
- Gambar, tabel, dan kotak contoh disisipkan di posisi kursor, sehingga bisa berada di antara dua paragraf.
- Gambar ditampilkan utuh, tidak dipotong.

### Diperbaiki
- Blok kode (```) tidak lagi rusak setelah catatan disimpan.
- Hasil AI yang tidak dapat diterapkan karena catatan sudah berubah kini disertai pemberitahuan.
- Judul otomatis tidak lagi "Tanpa judul" bila catatan diawali gambar atau tabel.

## [2.2.163] - 2026-12-28

### Ditambahkan
- Bagikan ke Ruang Kerja Ringkas: teks, tautan, foto, dan PDF dari aplikasi lain langsung menjadi catatan.
- Beberapa foto (maksimal 10) dapat dibaca menjadi satu catatan.

### Diubah
- Pilihan sumber di Tambah Catatan menjadi kotak ikon.

## [2.2.162] - 2026-12-28

### Diubah
- Cadangan Google Drive disimpan di folder Ruang Kerja Ringkas, disertai PDF tiap Workspace yang bisa dibaca langsung di Drive.

## [2.2.161] - 2026-12-28

### Ditambahkan
- Koneksi: Google Drive (izin `drive.file`) untuk mencadangkan data dan memulihkan cadangan terbaru.

### Diubah
- Kebijakan privasi: mencantumkan cadangan Google Drive; berlaku 28 Desember 2026.

## [2.2.160] - 2026-12-28

### Diubah
- Penggunaan AI: kuota akun dan perangkat ditampilkan sebagai satu angka sisa (batas yang paling cepat habis).

## [2.2.159] - 2026-12-27

### Ditambahkan
- Pengaturan: halaman Penggunaan AI (sisa kuota harian akun dan perangkat).
- Pengaturan: halaman Koneksi (status Google Kalender, sambungkan, dan kelola di akun Google).

### Diubah
- Warna aksen bawaan menjadi Emerald. Pilihan yang sudah disimpan pengguna tidak berubah.

## [2.2.158] - 2026-12-27
### Diubah
- Pengaturan menjadi daftar kategori (Tampilan, Notifikasi, Fitur Lanjutan, Data & Privasi, Tentang); tiap kategori punya halaman sendiri.
- Halaman Data & Privasi dipisah menjadi "Cadangan" dan "Privasi"; versi dan lisensi pindah ke "Tentang".

## [2.2.157] - 2026-12-27
### Ditambahkan
- Catatan dapat ditaruh langsung di Workspace tanpa Bagian, lengkap dengan sematkan, favorit, hapus, serta Ringkasan dan alat AI.
### Diubah
- Istilah "Bab" menjadi "Bagian" dan "Materi" menjadi "Catatan"; aktivitas draf diberi label "Draft".
- Bab "Umum" otomatis dari versi sebelumnya tampil sebagai catatan langsung di Workspace.
### Diperbaiki
- Aksi "Tandai Dikerjakan" di tab Jadwal tersambung, dan laporan PDF menghitung Bagian dengan benar.

## [2.2.156] - 2026-12-27
### Diubah
- Ketuk lingkaran todo langsung menandai selesai, ketuk lagi membatalkan.
- Status "Dikerjakan" dipilih lewat menu titik tiga todo dan ditandai lingkaran kuning.

## [2.2.155] - 2026-12-27
### Ditambahkan
- Teks di mode baca Materi dan Draf dapat dipilih dan disalin (tekan lama).

## [2.2.154] - 2026-12-27
### Diubah
- Ringkasan progres todo dipindah dari Beranda ke bagian atas tab Aktivitas, ditambah jumlah per status.
- "Todo Hari Ini" di Beranda menampilkan hitungan selesai; todo yang sudah dicentang tetap terlihat di bagian bawah daftar.

## [2.2.153] - 2026-12-27
### Diubah
- Tampilan diselaraskan dengan halaman Akun: sudut lebih membulat, tombol berbentuk pil, judul bagian tanpa huruf kapital semua, judul halaman lebih tegas, keterangan kosong berlencana ikon.
- Beranda: sapaan lebih besar, jarak antarbagian lebih lega, ikon dalam lencana lingkaran.

## [2.2.152] - 2026-12-27
### Ditambahkan
- Jam opsional pada Todo List, dipakai untuk pengingat dan acara kalender. Tanpa jam tetap 09.00.
### Diubah
- Kalender bulan di tab Jadwal diperkecil.
- Pemilih tanggal dan kolom tanggal Todo menampilkan nama hari.

## [2.2.151] - 2026-12-27
### Diubah
- Di lembar tambah, "Sinkron ke Kalender" dan "Ingatkan Aku" dapat diketuk walau tanggal belum diisi; pemilih tanggal terbuka lebih dulu.

## [2.2.150] - 2026-12-26
### Diubah
- Istilah diseragamkan di seluruh aplikasi: "Agenda" menjadi "Jadwal", dan "Tugas" menjadi "Todo" atau "Todo List".

## [2.2.149] - 2026-12-24
### Ditambahkan
- Tambah Materi langsung dari layar Ruang Kerja: tulis, URL, galeri, kamera, atau PDF, dengan pilihan Bab tujuan.
- Tugas per Ruang Kerja: lihat, ganti status, dan tambah; jumlah tugas terbuka tampil di judul layar.
### Diubah
- Ruang Kerja tanpa Bab tidak lagi mewajibkan pembuatan Bab lebih dulu; Bab "Umum" dibuat otomatis.

## [2.2.148] - 2026-12-23
### Ditambahkan
- Hasil "Tulis Ulang", "Perbaiki", dan "Ubah Nada" ditolak bila menyusut lebih dari 35% atau kehilangan angka dari teks asli.
- Tautan `http`/`https` dapat diketuk pada mode baca.
### Diubah
- Batas halaman PDF untuk pengenalan teks naik dari 30 menjadi 50; hasilnya dirapikan (spasi di ujung baris, baris kosong berlebih, penomoran daftar).
### Diperbaiki
- Diskusi hanya mengirim 600 karakter pertama konteks materi, sehingga sebagian besar kutipan hasil pencarian terbuang. Batasnya kini 6.000 karakter.
### Catatan
- Tautan pada mode edit masih tampil sebagai teks markdown.

## [2.2.147] - 2026-12-22
### Diubah
- Ringkasan, Flashcard, dan Bab dari teks kini memadatkan materi panjang secara merata (tanpa AI, tanpa kuota) alih-alih mengirim seluruhnya atau memotong ekornya. Sebelumnya Ringkasan mengirim semua materi tanpa batas (bab 55 ribu karakter ikut semuanya, server menolak di atas 120 ribu karakter dan model cadangan sering gagal atau terpotong), sedangkan Flashcard hanya membaca 6.000 karakter pertama dan Bab dari teks 4.000 karakter pertama. Sekarang judul, kalimat pertama tiap paragraf, dan butir daftar didahulukan dan diambil dari awal sampai akhir materi. Materi yang sudah muat dalam jatah tidak diubah.
- Jatah Ringkasan 20.000 karakter (`AiPrompts.SUMMARY_INPUT_CHARS`); Flashcard 6.000 dan Bab dari teks 4.000 tetap, tetapi kini tersebar merata.
### Catatan
- Berkas baru: `util/TextCondenser.kt` dan tesnya `TextCondenserTest.kt` (memakai `MindMapCondenser` yang sudah ada).
- Pengguna belum diberi tahu di layar bahwa materi dipadatkan.

## [2.2.146] - 2026-12-21
### Diperbaiki
- "Tulis Ulang" dan aksi AI editor lain merusak teks panjang. Uji nyata dengan artikel Wikipedia (18.500 karakter mentah, diproses 2 bagian): hasilnya menyusut ke 4.300 karakter, seluruh angka hilang ("0-Dimensional" menjadi "-Dimensional"), daftar pustaka hilang, dan muncul judul serta "Kesimpulan" yang tidak ada di sumber.
- Alamat tautan dan gambar markdown (`[label](https://...)`) kini dibuang dari bahan yang dikirim ke AI; label tetap. Editor belum punya fitur tautan, sehingga teks impor web berisi alamat mentah yang melipatduakan panjang teks. Artikel di atas menjadi 8.900 karakter dan cukup satu permintaan. Teks di editor tidak berubah sampai hasil AI diterapkan, dan hasil AI memang tidak memuat tautan (seperti sebelumnya).
- Instruksi Tulis Ulang, Perbaiki, dan Nada diperketat: panjang hasil kira-kira sama, semua informasi, angka, tanggal, nama, dan urutan dipertahankan, tanpa judul, pembuka, atau kesimpulan tambahan, dan bagian yang bukan kalimat (daftar pustaka) disalin apa adanya. Perintah diberi tahu bahwa teks bisa hanya potongan dokumen.
- Aturan heading berjenjang (dibuat untuk ringkasan) tidak lagi mendorong model menambah judul pada aksi editor.
### Diubah
- Teks aksi editor yang lebih panjang dari 3.000 karakter dikirim sebagai fitur `textActionLong`, sehingga server dapat memilih model yang lebih kuat dari model kecil untuk teks pendek. Server yang belum diperbarui tetap menerimanya (memakai urutan provider bawaan).
### Catatan
- Zip ini kumulatif: memuat semua berkas v2.2.144, v2.2.145, dan v2.2.146. Pasang sekali saja.

## [2.2.145] - 2026-12-21
### Diubah
- Bahan baku Mind Map dari AI kini dipadatkan tanpa AI dan tanpa kuota. Semua materi bab diperlakukan sebagai satu kolam: judul dan sub-judul didahulukan, lalu kalimat pertama tiap paragraf, butir daftar, dan baris judul tabel, lalu rincian, sampai jatah karakter habis. Bagian yang diambil tersebar di seluruh materi, urutan asli dipertahankan, dan baris kosong seperti `<br>` dibuang.
- Sebelumnya materi yang lebih panjang dari jatah dipotong di ekornya, sehingga AI hanya membaca bagian awal (dokumen 29 ribu karakter: sepertiga pertama). Materi yang sudah muat dalam jatah tidak berubah.
- Jatah total bahan baku tetap sekitar 13.000 karakter: ringkasan paling banyak 4.000, sisanya untuk materi (minimal 9.000).

## [2.2.144] - 2026-12-21
### Diubah
- Menu AI di editor Materi kini menerima teks sampai 30.000 karakter (sebelumnya 3.000). Teks yang lebih panjang dari 10.000 karakter dipecah di batas paragraf, baris, atau kalimat, diproses per bagian secara berurutan, lalu hasilnya disambung kembali dengan pemisah aslinya. Chip "AI sedang menulis…" menampilkan nomor bagian yang sedang diproses.
- Bila satu bagian gagal, tidak ada teks yang diubah dan muncul pesan galat.
- "Lanjutkan" memakai 6.000 karakter terakhir sebagai konteks (sebelumnya 3.000).
- Batas jawaban AI untuk aksi editor dinaikkan dari 2.000 ke 6.000 token agar tulisan panjang tidak terpotong.
### Catatan
- Tiap bagian memakai satu jatah AI harian akun (batas 60 per hari); teks 30.000 karakter memakai sampai 3 jatah.

## [2.2.143] - 2026-12-20
### Diubah
- Menu AI editor > Lanjutkan menulis lebih panjang: sekitar 1 sampai 2 paragraf (120 sampai 200 kata), sebelumnya 2 sampai 4 kalimat.

## [2.2.142] - 2026-12-20
### Diubah
- Menu AI di editor Materi (Lanjutkan, Tulis Ulang, Perluas, Persingkat, Perbaiki, Ubah Nada) kini bekerja pada teks yang ditandai. Bila tidak ada teks yang ditandai, aksi berlaku pada seluruh kotak teks yang sedang aktif. Hanya bagian yang ditandai yang diganti; gaya teks di luarnya tetap.
- "Lanjutkan" menambahkan hasilnya di bawah teks asli. Sebelumnya hasil menggantikan seluruh kotak teks.
### Diperbaiki
- Aksi AI yang menggantikan teks ditolak dengan pesan bila teks yang diproses lebih dari 3.000 karakter. Sebelumnya AI hanya membaca 3.000 karakter pertama tetapi hasilnya menggantikan seluruh kotak, sehingga sisa teks hilang; sejak 2.2.141 satu kotak bisa sampai 60.000 karakter sehingga risikonya membesar.
- Bila teks berubah saat AI bekerja dan bagian sumbernya tidak ditemukan lagi, hasil tidak diterapkan dan muncul pesan.

## [2.2.141] - 2026-12-20
### Diperbaiki
- Editor Materi: seleksi teks pada dokumen panjang tidak lagi berhenti di "batas tak terlihat". Dokumen kini dipecah menjadi kotak teks terpisah hanya bila satu kotak melebihi 60.000 karakter (sebelumnya 4.000), sehingga teks sekitar 29 ribu karakter menjadi satu kotak dan bisa diseleksi utuh.
### Catatan
- Seleksi tetap tidak bisa menyeberangi tabel, kotak contoh (kutipan), atau dokumen yang lebih panjang dari 60.000 karakter karena itu kotak terpisah.

## [2.2.140] - 2026-12-20
### Diubah
- Tab Mind Map: selama AI menyusun peta, keterangan di bawah tombol "Buat dengan AI" berganti menjadi "AI sedang menyusun mind map, harap tunggu beberapa saat. Biasanya 15–60 detik.", lalu setelah 20 detik menjadi pesan bahwa proses masih berjalan dan aplikasi sebaiknya tetap terbuka.
### Diperbaiki
- Mind Map AI: bila pengguna berpindah bab saat AI masih bekerja, hasilnya kini disimpan ke bab asalnya. Sebelumnya hasil ditulis ke bab yang sedang terbuka. Hal yang sama berlaku untuk pesan galat dan "Lengkapi dengan AI".

## [2.2.139] - 2026-12-19
### Diubah
- Akun, Aktivitas, Progres, Cari, Favorit, Notifikasi, Lisensi, dan detail Ruang Kerja mengikuti aturan seri UI (28 ukuran teks diseragamkan di sembilan berkas).
- Tombol hati di daftar Favorit 40dp (sebelumnya 32dp). Label stat di Aktivitas dan Progres diberi jarak baris 16sp agar tidak menumpuk pada 12sp.
### Dokumen
- K-62.

## [2.2.138] - 2026-12-19
### Diperbaiki
- Pengaturan > Tampilan: "Warna Aksen" kini baris yang dibuka dengan diketuk (enam warna, tiga per baris), sama seperti "Konfigurasi API". Baris yang bisa digeser ke samping pada 2.2.137 diganti.
- Kenapa baris yang sama berubah dua versi berturut-turut: teks 12sp membuat label warna (mis. "Terracotta") tidak muat satu baris, jadi 2.2.137 harus mengubahnya. Bentuk yang dipilih di sana tidak sesuai pola layar Pengaturan, dan 2.2.138 mengoreksinya.
### Dokumen
- K-61.

## [2.2.137] - 2026-12-19
### Diubah
- Pengaturan, Jadwal, Tugas, dan Draf mengikuti aturan seri UI. Pilihan penyedia AI memberi ruang lebih untuk "Lainnya (custom)"; pilihan warna aksen dibuat bisa digeser (diganti di 2.2.138).
- Tombol ikon: panah bulan kalender dan tombol tutup Tugas Baru 48dp, hapus tanggal 40dp. Tombol "tandai selesai" di baris tugas tetap 24dp (membesarkannya menggeser tata letak baris).
### Dokumen
- K-60.

## [2.2.136] - 2026-12-19
### Diubah
- Mind Map mengikuti aturan seri UI, termasuk label di kanvas; peta tampil sedikit lebih besar pada zoom yang sama.
- Tombol zoom dan hapus hubungan silang 40dp; bilah zoom dirapatkan agar tidak menabrak kartu Kategori.
### Dokumen
- K-59.

## [2.2.135] - 2026-12-18
### Diubah
- Detail bab (Materi, Diskusi, Ringkasan, Flashcard, editor, tabel, penyaji markdown) mengikuti aturan seri UI. Gelembung percakapan dan penanda kutipan tidak berubah.
- Tombol ikon: kirim/lampir Diskusi dan Edit mode baca 48dp; header editor, hapus percakapan, dan hapus kartu 40dp. Bilah alat format (30dp) dan hapus blok kutipan (26dp) ditunda karena melebarkan tata letak.
### Dokumen
- K-58.

## [2.2.134] - 2026-12-18
### Diubah
- Beranda, laci Draft, dan komponen bersama mengikuti aturan seri UI; lencana hitungan di laci berbentuk kapsul.
- Tombol ikon di header Beranda, "Tambah Jadwal", Daftar/Grid, dan bilah alat Draft 48dp (bilah alat jadi sekitar 10dp lebih tinggi); pilihan hari pengingat jadwal minimal 40dp.
### Dokumen
- K-57 (kenapa ukuran teks dibulatkan, bukan dipetakan ke gaya Material).

## [2.2.133] - 2026-12-17
### Diubah
- Kontras warna memenuhi WCAG 2.1 AA: aksen terang Indigo, Teal, Emerald dan aksen gelap Terracotta digeser (hue tetap), teks redup dinaikkan, warna `error` mode terang diperbaiki.
- Teks galat, peringatan, dan berhasil memakai varian yang terbaca per tema di 12 berkas layar.
- Bentuk komponen Material dan tombol utama/ghost 8dp; warna wadah Material dipetakan ke palet netral; `labelSmall` dan `Pill` naik ke 12sp.
### Diperbaiki
- Tujuh tombol ikon kini punya deskripsi untuk pembaca layar.
### Ditambahkan
- Tes unit `ThemeContrastTest` (8 tes) untuk kontras pasangan warna tema.
### Dokumen
- K-56 dan `docs/audit/ui-17des2026.md`.

## [2.2.132] - 2026-12-15
### Diperbaiki
- Aplikasi berhenti mendadak (force close) saat membuka materi yang isinya teks panjang dari halaman web. Penyebabnya parser markdown editor: penanda tebal, miring, coret, garis bawah, atau kode yang pembukanya tidak punya penutup di baris yang sama dipasangkan dengan penutup di baris lain, sehingga daftar awal baris menjadi lebih pendek dari jumlah baris dan `IndexOutOfBoundsException` terlempar saat memetakan baris judul. Sekarang penutup harus berada di baris yang sama; tanpa itu, penanda dibiarkan sebagai teks biasa. Pemetaan baris judul juga tidak lagi dapat melempar galat.
- Garis bawah di dalam kata (`nama_berkas`, `snake_case`, alamat URL) tidak lagi dianggap cetak miring. Sebelumnya garis bawah itu dibuang dari tampilan dan, setelah materi disimpan dari editor, ditulis ulang sebagai `*...*` sehingga alamat gambar dan tautan rusak. Cetak miring dengan `_kata_` di batas kata tetap berfungsi. Aturan yang sama dipakai di tampilan baca.
### Ditambahkan
- Tes unit `MarkdownStyleCodecTest` (7 tes).
### Dokumen
- K-55 (aturan penutup gaya inline dan garis bawah).

## [2.2.131] - 2026-12-15
### Ditambahkan
- Mode baca untuk Materi dan Draf. Materi atau draf yang sudah berisi dibuka dalam mode baca: isi dirender rapi (judul, daftar, checklist, tabel, kutipan, gambar), tanpa toolbar dan tanpa papan ketik. Di Materi, ikon pensil di header membuka mode edit, dan di mode edit ikon mata kembali ke mode baca. Di Draf, tombol "Edit" membuka mode edit (kursor di akhir teks), dan ikon mata di mode edit kembali ke mode baca. Materi dan draf yang masih kosong langsung dibuka dalam mode edit.
- Tes unit `ReadModeTest`.
### Diubah
- Editor Materi hanya menyimpan bila judul atau isi berbeda dari yang tersimpan terakhir. Sebelumnya cukup membuka materi sudah menyimpannya ulang: `updatedAt` naik, sinkron terpicu, dan teks materi dikirim lagi untuk indeks pencarian.
### Dokumen
- K-54 (mode baca).

## [2.2.130] - 2026-12-14
### Ditambahkan
- Kapitalisasi otomatis pada kolom ketik. Kolom judul dan nama (judul tugas, nama ruang kerja, nama bab, topik, judul materi dan draf, nama dan lokasi jadwal, nama tampilan) memakai huruf kapital di awal tiap kata. Kolom isi (deskripsi, kartu flashcard, input Diskusi, label dan catatan mind map, isi editor Materi dan Draf, sel tabel) memakai huruf kapital di awal kalimat. Email, kata sandi, URL, pencarian, jam, dan kata kunci hapus akun tidak dikapitalkan. Enum `TextCaps` (`ui/components/TextCaps.kt`), parameter `caps` pada `AppInput` dan `AppInputFlat`, dan flag `TYPE_TEXT_FLAG_CAP_SENTENCES` pada kolom ketik asli (`NativeTextField`).
- Tes unit `EmbeddingRouteTest`.
### Diubah
- Audit keamanan N-1: kunci sendiri non-Gemini (Groq, Cerebras, Custom) tidak lagi memanggil `ai-proxy` untuk embedding indeks pencarian. `AiEngine.embed` kini menentukan jalur lewat `embeddingRoute` (`network/EmbeddingRoute.kt`) dan mengembalikan daftar kosong untuk kasus itu; pemanggil sudah menangani daftar kosong (indeks tidak dibuat, Diskusi memakai ringkasan bab).
### Dokumen
- `docs/privasi.html`, `docs/PLAY_DATA_SAFETY.md`, dan `README.md` diselaraskan dengan N-1. K-53 (kapitalisasi, N-1, N-9 dipertahankan, Progres dan pengingat harian dipertahankan).
- Label build v2.2.129 dicabut (build sukses). Laporan audit SOLID 14 Desember ditambahkan di `docs/audit/`.

## [2.2.129] - 2026-12-13
### Ditambahkan
- Laporan galat otomatis. Saat aplikasi crash, atau komposisi pertama belum selesai dalam 6 detik, laporan teknis (jenis kejadian, versi aplikasi dan Android, model perangkat, waktu, ID acak khusus laporan, serta nama kelas dan baris tumpukan tanpa pesan galat) disimpan di `files/diagnostics/` dan dikirim ke fungsi `submit_crash_report` di Supabase pada peluncuran berikutnya. Berkas baru: `util/CrashReport.kt`, `util/CrashReportStore.kt`, `util/DiagnosticsPrefs.kt`, `network/CrashReportUploader.kt`; klien `HttpClients.diagnostics`.
- Pengaturan > Data & Privasi: saklar "Laporan Galat Otomatis" (bawaan menyala, tanpa dialog persetujuan) dan tombol "Contoh Laporan" yang menjelaskan apa yang dikirim, ke mana, dan lama penyimpanannya.
- Tombol "Kirim laporan uji" di dialog "Contoh Laporan", hanya pada build debug, untuk membuktikan jalur kirim ke Supabase.
- Tes unit: `CrashReportTest`, `CrashReportStoreTest`, `CrashReportUploaderTest`, dan satu tes baru di `HttpClientsTest`.
- Server (migrasi `crash_reports_dan_submit_crash_report`): tabel `crash_reports` dengan RLS tanpa kebijakan, dan fungsi `submit_crash_report` (security definer, `search_path` kosong) dengan batas ukuran, 5 laporan per ID per hari, 300 per hari secara global, 2000 baris total, dan retensi 90 hari.
### Dihapus
- Berkas `rkr-diagnostik-*.txt` di folder Unduhan (MediaStore) tidak ditulis lagi. Berkas yang sudah ada di perangkat tidak dihapus otomatis.
### Diubah
- `backup_rules.xml` dan `data_extraction_rules.xml` mengecualikan `files/diagnostics/` dari Auto Backup dan transfer perangkat.
### Dokumen
- `docs/privasi.html` dan `docs/PLAY_DATA_SAFETY.md` diselaraskan (baris laporan galat, butir N-5 selesai); K-52; label build v2.2.128 dicabut (build sukses).

## [2.2.128] - 2026-12-12
### Diubah
- Navigasi tab di detail bab pindah dari baris tab di atas menjadi pil mengambang di bawah (`FloatingTabBar` di `ChapterDetailScreen.kt`). Tab terpilih menampilkan ikon dan label, tab lain hanya ikon. Papan ketik terbuka: pil disembunyikan dan ruang cadangannya dilepas, sehingga kolom ketik Diskusi menempel di papan ketik. Halaman tab menyisakan 80 dp di bawah untuk pil, supaya tombol mengambang Materi, kontrol kanvas Mind Map, dan kolom ketik Diskusi tidak tertutup (K-51).

## [2.2.127] - 2026-12-12
### Dihapus
- Fitur Catatan pada detail bab (keputusan pemilik proyek, K-50). Tab Catatan, `TabCatatan.kt`, dan aksi `saveNotes` (di `ChapterDetailUi`, `AppNavRoutes`, `AppViewModel`, `ChapterDetailController`) dibuang. Detail bab kini memiliki lima tab: Materi, Ringkasan, Mind Map, Flashcard, Diskusi; indeks halaman Mind Map menjadi 2.
- Penanda "Catatan" pada kartu bab di daftar ruang kerja, dan aktivitas "Memperbarui catatan bab" di layar Aktivitas (kini hanya ringkasan yang tercatat sebagai aktivitas bab).
### Diubah
- Bidang `Chapter.notes` dan kolom `chapters.notes` sengaja dipertahankan (tidak ada migrasi): catatan lama tidak tampil lagi di aplikasi, tetapi tetap ada di berkas JSON, ekspor, dan cloud. Flashcard tidak dihapus.
- Nama repositori dirancang menjadi `RuangKerjaRingkas`: `LegalLinks.BASE`, tautan di `docs/`, `rootProject.name`, dan nama tema (`Theme.RuangKerjaRingkas`) disesuaikan. Urutan pergantian di sisi GitHub, Supabase, dan Meta ada di `docs/PANDUAN_PASANG_DAN_TES.md`.
- Teks di halaman privasi, hapus akun, beranda, README, dan bahan Data Safety tidak lagi menyebut Catatan sebagai fitur.

## [2.2.126] - 2026-12-12
### Diubah
- Penamaan: kata "belajar" tidak lagi menjadi identitas aplikasi. Teks yang terlihat pengguna di layar Akun, Beranda, Progres, Pengaturan, notifikasi pengingat harian, laporan PDF, halaman web (beranda dan kebijakan privasi), README, dan bahan Data Safety serta verifikasi OAuth Google diganti dengan sebutan netral (ruang kerja, aktivitas, data). "Progres Belajar" menjadi "Progres", notifikasi "Belum belajar hari ini" menjadi "Belum ada aktivitas hari ini", dan "Laporan Belajar" menjadi "Laporan Ruang Kerja". Perilaku fitur tidak berubah.
- `app_name` di `strings.xml` kini "Ruang Kerja Ringkas" (sebelumnya "AIStudyCompanion"; nilai ini tidak dipakai label peluncur, yang sudah memakai nama yang benar).
### Dokumen
- Laporan `docs/audit/kata-belajar-dan-penghapusan-fitur-12des2026.md` (sebaran kata, dampak menghapus flashcard dan catatan, dan keputusan yang menunggu William).

## [2.2.125] - 2026-12-12
### Diubah
- Halaman Akun saat belum masuk: ikon besar, judul "Belum Masuk", daftar manfaat, tombol Google putih berbentuk pil, pembatas "atau gunakan metode lain", lalu tombol Discord, Facebook, dan Email, dengan catatan kaki dan tautan Kebijakan Privasi (`ui/screens/AkunMasukHero.kt`). Aksi dan status masuk tidak berubah.
- Form "Masuk dengan Email" kini berupa lembar dari bawah (`EmailAuthSheet`, sebelumnya dialog `EmailAuthDialog`): judul dan tombol tutup, kolom berikon surat dan gembok, "Lupa kata sandi?" di kanan, tombol aksi selebar lembar, dan tautan ganti mode di bawahnya. Tiga mode (masuk, daftar, atur ulang) dan logikanya tidak berubah.
- `LoginBrandButton` berbentuk pil tinggi 52 dp; parameter `light` untuk tombol Google.
- `AppInput` mendapat parameter opsional `leading` dan `shape` (bawaan sama dengan sebelumnya).
### Ditambahkan
- Ikon `ic_lock` (`RkrIcon.Lock`); tes `RkrAssetResourcesTest` kini mengharapkan 99 ikon.
### Dokumen
- Label build v2.2.124 dicabut (build sukses).

## [2.2.124] - 2026-12-11
### Diperbaiki
- Kartu "Lanjutkan" di Beranda tidak lagi menampilkan bab akun sebelumnya sesudah pindah akun. Sesudah "Pindah ke Akun Ini" selesai, kartu dikosongkan dan id bab terakhir dibuang; pop-up dan dialog saran draf yang masih terbuka serta state bab yang sedang dibuka ikut dibersihkan (K-48).
- Kartu "Lanjutkan" dihitung ulang setiap sinkron selesai, sehingga bab yang dihapus atau diganti lewat tarikan sinkron tidak lagi tersisa di kartu.

## [2.2.123] - 2026-12-11
### Diperbaiki
- Sinkron: penarikan data dari server kini dipecah per halaman 500 baris, berurutan menurut `updated_at` lalu kolom kunci (`data/sync/SyncPaging.kt`, `SyncSteps.kt`). Sebelumnya satu permintaan tanpa batas: pengguna dengan baris lebih banyak daripada batas "Max rows" server (bawaan 1000) hanya menerima sebagian data di perangkat baru, dan penanda sinkron tetap maju sehingga sisanya tidak pernah ditarik (audit kesiapan skala S-1). Tes: `SyncPagingTest`.
- Sinkron: pengiriman (upsert) dipecah per 200 baris supaya sinkron pertama dengan data besar tidak menjadi satu permintaan raksasa.

### Dokumen
- Laporan `docs/audit/kesiapan-skala-dan-gerbang-akses-11des2026.md` (batas kapasitas dan gerbang akses Meta, Google, Discord, Supabase, kuota AI) dan keputusan K-47.

## [2.2.122] - 2026-12-10
### Keamanan
- Masuk dengan Google: ke Google kini dikirim hash SHA-256 dari nonce dan ke Supabase nonce mentah (`auth/GoogleNonce.kt`), sehingga opsi "Skip nonce checks" di dashboard Supabase tidak lagi diperlukan dan harus dimatikan (audit keamanan A-1). Tes: `GoogleNonceTest`.
- `AuthUser.toString()` menyamarkan token sesi (A-4).
- Pindah akun di HP yang sama kini juga mengosongkan saran draf akun lama; sebelumnya judul dan cuplikan isi draf akun lama tampil di akun baru (D-01). Tes: `LocalStorageAuditFixTest`.
### Diperbaiki
- Pemulihan cadangan tidak lagi menggandakan materi dan tugas yang idnya sudah ada; `insertMaterial` dan `insertTask` kini mengganti entitas ber-id sama (D-03, K-46). Tes: `LocalStorageAuditFixTest`.
- `sync_meta.json` ditulis atomik, dan berkas yang rusak dipindahkan ke `sync_meta.json.corrupt-<waktu>` (maksimal 3 disimpan) alih-alih ditimpa (D-07). Tes: `FileSyncMetaStoreTest`.
### Dokumen
- Laporan audit `docs/audit/keamanan-menyeluruh-10des2026.md`; K-45 dan K-46; label build v2.2.121 dicabut (build sukses).

## [2.2.121] - 2026-12-09
### Keamanan
- Impor cadangan membatasi `data.json` hingga 64 MB (`util/BoundedRead.kt`); zip yang lebih besar ditolak dengan pesan jelas, bukan membuat aplikasi kehabisan memori (audit pra-rilis S-4). Tes: `BoundedReadTest`.
### Dokumen
- Label build v2.2.120 dicabut (build sukses).

## [2.2.120] - 2026-12-08
### Keamanan
- Login memakai alur PKCE (`flowType = FlowType.PKCE`). Sebelumnya (alur implicit) tautan `com.ruangkerja.companion://login-callback#access_token=...` dari aplikasi atau halaman web lain bisa memasukkan aplikasi ke akun penyerang. Dialog kata sandi baru kini dikenali lewat jendela waktu `RecoveryRequest` (dibuka saat permintaan atur ulang terkirim), bukan `type=recovery` di tautan.
- Aturan backup Android juga mengecualikan berkas preferensi bawaan library Supabase (lokasi penyimpanan sesi, belum diverifikasi di perangkat).
### Diubah
- `SupabaseAuthSession` menerima penyedia `SharedPreferences`; `SupabaseAuthManager.handleDeepLink` menerima `prefs`.
- Penanda `[BELUM DIUJI DI COMPILER ...]` yang sudah usang dihapus dari 21 komentar (semua berkas itu sudah terbangun sukses).
### Dokumen
- Laporan audit pra-rilis `docs/audit/pra-rilis-08des2026.md`; K-44; label build v2.2.119 dicabut.

## [2.2.119] - 2026-12-08
### Ditambahkan
- Tombol masuk berlogo untuk Google, Discord, Facebook, dan Email (`LoginBrandButton.kt`). Logo resmi diletakkan pemilik proyek sebagai `brand_google`, `brand_discord`, `brand_facebook` di `res/drawable-xhdpi/`; bila belum ada, tombol memakai ikon pengganti (logo dicari saat aplikasi berjalan, jadi build tidak bergantung pada berkas itu).
- Ikon `ic_mail` (katalog RkrIcon menjadi 98 ikon).
- `docs/TUGAS_PEMILIK_PROYEK.md`: daftar tugas pemilik proyek yang berada di luar kode.
### Diubah
- Tombol "Masuk dengan Google" kini bergaya garis seperti tombol masuk lain (sebelumnya tombol aksen penuh).
### Dokumen
- Label build v2.2.118 dicabut (build sukses setelah rev2).

## [2.2.118] - 2026-12-08
### Ditambahkan
- Cara masuk baru di halaman Akun: email + kata sandi (masuk, daftar, lupa kata sandi), Discord, dan Facebook, semuanya lewat Supabase Auth. Penyedia sosial membuka peramban lalu kembali ke aplikasi lewat deep link `com.ruangkerja.companion://login-callback` (`AuthCallbackActivity`).
- Dialog "Buat Kata Sandi Baru" yang muncul setelah tautan atur ulang kata sandi dari email dibuka.
- `auth/AuthInput.kt` (validasi email dan kata sandi, pesan galat berbahasa Indonesia, pengenal tautan), `LoginController`, `AuthInputTest`, `LoginControllerTest`.
- `docs/LOGIN_BARU_DASHBOARD.md`: langkah dashboard Supabase, Discord, dan Facebook yang wajib dikerjakan pemilik proyek.
### Diubah
- `AuthSession` bertambah lima fungsi (email, daftar, atur ulang, ganti kata sandi, login sosial). `AppInput` menerima opsi keyboard, transformasi tampilan, dan ikon akhir (bawaan tidak berubah).
- Kebijakan privasi, halaman hapus akun, dan catatan Play Data Safety memuat cara masuk baru.
### Dokumen
- Label build v2.2.117 dicabut (build sukses).

## [2.2.117] - 2026-12-07
### Ditambahkan
- Halaman web untuk GitHub Pages di `docs/`: `privasi.html` (kebijakan privasi, termasuk ringkasan bahasa Inggris dan pernyataan Limited Use Google), `hapus-akun.html` (cara hapus akun di aplikasi dan lewat email), `index.html`, dan `.nojekyll`. Kontak: satriomuhardika211@gmail.com (utama), satriomuhardika000@gmail.com (cadangan).
- Pengaturan > Data & Privasi: baris "Kebijakan Privasi" dan "Hapus Akun dan Data" yang membuka halaman di atas (`LegalLinks.kt`).
- `docs/VERIFIKASI_OAUTH_GOOGLE.md`: persiapan verifikasi scope `calendar.events` (isian, penjelasan penggunaan scope, skenario video demo, daftar periksa).
### Dihapus
- Dependensi `androidx.compose.material:material-icons-extended` dari `app/build.gradle` (kode tidak lagi memakai ikon Material sejak v2.2.115).
### Dokumen
- Label build v2.2.116 dicabut (build sukses).
- `docs/KEPUTUSAN.md`: K-41; `docs/PLAY_DATA_SAFETY.md` bagian 5; `docs/audit/integrasi-aset-rkr-06des2026.md`: tambahan bagian 13.

## [2.2.116] - 2026-12-07
### Ditambahkan
- Hapus akun dari dalam aplikasi (halaman Akun, tombol "Hapus Akun…", hanya saat sudah masuk). Dialog konfirmasi menjelaskan akibatnya dan meminta pengguna mengetik "HAPUS" sebelum tombol konfirmasi aktif. Setelah berhasil: akun dan seluruh datanya di cloud terhapus permanen, catatan sinkron di perangkat direset, pengguna keluar, nama dan foto profil di perangkat dilupakan. Data lokal di HP dan event Google Calendar yang sudah dibuat tidak dihapus. Gagal (mis. offline): akun tidak berubah, pesan galat tampil di dialog, bisa dicoba lagi.
- Fungsi server `delete_my_account()` (migrasi `delete_my_account_rpc`, `SECURITY DEFINER`, hanya menghapus akun pemanggil; tidak bisa dipanggil tanpa login). Data akun ikut terhapus lewat `ON DELETE CASCADE`.
- `AccountDeletionController` (baru) dan `CloudSync.deleteAccount()` (`SyncManager`). Tes: `AccountDeletionControllerTest` (6).
### Dokumen
- Label build v2.2.115 dicabut (build sukses).
- `docs/KEPUTUSAN.md`: K-40; `docs/PLAY_DATA_SAFETY.md` bagian 5 dan 3 diperbarui; `docs/audit/integrasi-aset-rkr-06des2026.md`: tambahan bagian 12.

## [2.2.115] - 2026-12-07
### Ditambahkan
- 12 ikon RKR untuk sisa pemakaian Material (`ic_*.xml`, gaya sama): bendera, perluas, ciutkan, tongkat ajaib, mikrofon, kurang, layar penuh, gambar rusak, kalender dicoret, penggeser, pindai, dan pindahkan folder. Katalog `RkrIcon` kini 97 entri.
- 7 ilustrasi Empty State baru (`es_07` sampai `es_13`, palet yang sama dengan enam yang lama) untuk Aktivitas, Tugas (kosong dan kosong per status), Flashcard, Ringkasan, Mind Map, Diskusi, dan Notifikasi (saran draft). Kini ada 13 ilustrasi.
### Diubah
- Seluruh sisa ikon Material (52 pemakaian) diganti ikon RKR. Tidak ada lagi pemakaian `Icons.*` di kode; impor `androidx.compose.material.icons` yang tidak terpakai dihapus dari 41 berkas. Hati Favorit kini memakai ikon garis `Favorite`; status aktif dibedakan warna seperti sebelumnya.
- `SpeedDialFab`: parameter `mainIcon` kini bertipe `ImageVector?` (bawaan ikon tambah RKR), supaya tidak ada ikon Material di nilai bawaan parameter.

## [2.2.114] - 2026-12-07
### Diubah
- Ikon RKR kini dipasang di seluruh aplikasi menggantikan ikon Material pada 221 titik di 35 berkas (tambah, tutup, hapus, ubah, cari, kembali, bagikan, menu, info, peringatan, chevron, centang, kotak pilihan, lonceng, pin, folder, buku, tautan, gambar, kamera, unggah, unduh, sinkron, lihat/sembunyi, tampilan daftar/kisi, kalender, jam, salin, toolbar editor, pengaturan, akun, terang/gelap, dan lainnya).
- Ikon Material yang tidak punya padanan jelas sengaja dipertahankan (hati Favorit, `EditNote`, `Description`, `TaskAlt`, `Flag`, `Tune`, `Fullscreen`, dan sebagian lain; sisa 52 pemakaian). Tidak ada fungsi, navigasi, atau struktur layar yang berubah.

## [2.2.113] - 2026-12-06
### Ditambahkan
- 54 ikon RKR tambahan (`res/drawable/ic_*.xml`, VectorDrawable, gaya yang sama dengan 31 ikon sebelumnya: 24 dp, garis 1,75, ujung bulat, putih untuk di-tint) untuk ikon yang dipakai aplikasi tetapi belum ada di Asset Library v1: panah dan buka-tutup (4 chevron, panah kanan), AI (`sparkles`), centang, kotak centang, radio, pin, penanda, simpan, lonceng (dua), jam, tautan, lampiran, berkas, gambar, kamera, unggah, unduh, sinkron, awan (tiga), lihat/sembunyi, tampilan daftar/kisi, pengaturan, akun, masuk, keluar, salin, kirim, henti, terang, gelap, dan 13 ikon toolbar editor (tebal, miring, garis bawah, coret, daftar poin, daftar bernomor, kutipan, kode, judul, tabel, garis pemisah, urungkan, ulangi).
- Semua ikon baru terdaftar di katalog `RkrIcon` (kini 85 entri). Tes `RkrAssetResourcesTest` menjaga jumlah dan memastikan katalog dan berkas di `res/drawable/` sama persis (4 tes menjadi 5).
### Diubah
- Tidak ada perubahan tampilan: ikon baru belum dipasang di layar mana pun. Pemasangan menggantikan ikon Material dilakukan bertahap pada versi berikutnya.
### Dokumen
- Label build v2.2.112 dicabut (build sukses).
- `docs/KEPUTUSAN.md`: K-37; `docs/audit/integrasi-aset-rkr-06des2026.md`: tambahan bagian 9.

## [2.2.112] - 2026-12-06
### Ditambahkan
- RKR Asset Library v1: 31 ikon UI (`res/drawable/ic_*.xml`, VectorDrawable), 6 ilustrasi Empty State (`res/drawable/es_*.xml`), dan 9 Content Preview WebP Lossless (`res/drawable-xhdpi/tile_*.webp`, 192 px = 96 dp). Nama resource snake_case, tanpa duplikat PNG/WebP.
- Paket `ui/assets`: katalog `RkrIcon` (31 ikon, `Icon(RkrIcon.Home.vector(), …)`), `RkrIllustration` (6 ilustrasi), `RkrContentPreview` (9 preview), dan `RkrIllustrationPalette` yang memetakan warna ilustrasi ke token tema.
- Ilustrasi Empty State mengikuti mode Terang/Gelap dan aksen yang dipilih (warna dipetakan ke token tema saat digambar dari satu berkas sumber).
- Tes: `RkrIllustrationPaletteTest` (6) dan `RkrAssetResourcesTest` (4, menjaga konvensi resource aset).
### Diubah
- Ikon RKR menggantikan ikon Material pada titik yang jelas padanannya: bottom navigation (Beranda, Aktivitas, Jadwal), Akses Cepat Beranda (Draft, Favorit, Kalender, Todo List), enam tab Bab, ikon jenis pada ringkasan Aktivitas, dan ikon jenis pada baris Favorit. Tab yang aktif kini dibedakan dengan warna aksen, tidak lagi dengan ikon terisi.
- Enam kondisi kosong memakai ilustrasi sebagai pengganti lencana ikon: belum ada ruang kerja (Beranda), belum ada bab, belum ada materi, pencarian tanpa hasil, Favorit kosong, dan daftar draft di menu samping kosong. Kondisi kosong lain tetap memakai lencana ikon.
- `EmptyView` menerima parameter opsional `illustration`; pemanggil lama tidak berubah.
- Ikon Material lain (sekitar 250 pemakaian) tidak diganti pada versi ini. Ikon launcher, navigasi, dan fungsi aplikasi tidak berubah.
### Dokumen
- Label build v2.2.111 dicabut (build sukses).
- `docs/KEPUTUSAN.md`: K-36; `docs/ARSITEKTUR.md`; `docs/audit/integrasi-aset-rkr-06des2026.md` (baru): pemetaan 46 aset, keputusan, pemeriksaan, dan sisa pekerjaan.

Rincian: [integrasi aset RKR](docs/audit/integrasi-aset-rkr-06des2026.md).

## [2.2.111] - 2026-12-06
### Ditambahkan
- Halaman Akun, terpisah dari Pengaturan (`ui/screens/AkunScreen.kt`, rute `akun`): kartu profil (foto, nama, email, tombol Ubah Nama) dan grup Akun & Sinkronisasi (masuk, sinkron, keluar, pindah akun). Pengaturan kini hanya berisi Tampilan, Lanjutan, Notifikasi, serta Data & Privasi.
- Nama tampilan yang dapat diubah dan ikut tersinkron antarperangkat, disimpan di kolom `profiles.display_name` (maksimal 80 karakter; tidak perlu perubahan server). Nama hanya ada setelah masuk. Setelah disimpan, nama dibaca ulang dari server untuk memastikan benar-benar tersimpan. Paket baru `data/profile/` (`ProfileStore`, `ProfileCache`, `AvatarLoader`, aturan murni di `ProfileModels.kt`) dan `viewmodel/ProfileController.kt`.
- Foto profil dari akun Google (hanya dibaca): diunduh lewat https saja, maksimal 2 MB, dikecilkan, dan disimpan di cache aplikasi. Tanpa foto: huruf pertama nama; tanpa login: ikon akun.
- Titik masuk ke halaman Akun: ikon profil di header Beranda (kini foto akun, sebelumnya membuka Pengaturan) dan baris profil baru di bawah Pengaturan di menu samping (foto dan nama akun; belum masuk: "Akun" dan "Belum masuk").
- Sapaan Beranda memuat nama depan setelah masuk ("Selamat pagi, William"); tanpa login tetap tanpa nama.
- Diskusi: nama depan dikirim ke AI sebagai catatan opsional bersama aturan "sebut hanya bila wajar, paling banyak sekali per jawaban, jangan dipaksakan" (K-34). Tidak dikirim bila belum masuk. Jalur lain (ringkasan, flashcard, mind map, dan seterusnya) tidak menerima nama.
- Tes: `ProfileModelsTest` (10), `ProfileControllerTest` (15), `AiPromptsChatSystemTest` (5), dan tambahan pada `HttpClientsTest` (klien gambar).
### Diubah
- Tombol Sinkron kini juga menyegarkan profil (nama yang diubah di perangkat lain ikut masuk). Keluar menghapus salinan profil dari perangkat.
- `SettingsAkun` berganti nama menjadi `AkunUi` dan pindah ke `AkunScreen.kt`; `AkunGroup` pindah ke `AkunGroup.kt` dan `DataGroup` ke `SettingsDataGroup.kt`. `SettingsAccountGroups.kt` dikosongkan dan boleh dihapus.
- `HttpClients` mendapat klien `image` (connect 15 s, read 20 s, panggilan 30 s, tidak mengikuti pengalihan https ke http).
- `WorkspaceListScreen` dan `HomeDrawerContent` menerima paket `ProfilRingkas` dan `onProfile` (menggantikan `onSettings` pada Beranda).
### Dokumen
- Label build v2.2.110 dicabut (build sukses).
- `docs/KEPUTUSAN.md`: K-34 dan K-35 (K-03 diberi catatan); `docs/ARSITEKTUR.md`; `docs/PLAY_DATA_SAFETY.md` (nama ke penyedia AI); `docs/audit/akun-profil-06des2026.md` (baru).

Rincian: [halaman Akun dan profil](docs/audit/akun-profil-06des2026.md).

## [2.2.110] - 2026-12-06
### Ditambahkan
- Layar "Lisensi Sumber Terbuka" (dialog di Pengaturan > Data & Privasi): lisensi aplikasi (MIT, hak cipta © 2026 S-Muhardika) dan daftar pustaka pihak ketiga beserta lisensinya, sebagai atribusi. Berkas baru `ui/screens/LicensesDialog.kt`.
- `docs/PLAY_DATA_SAFETY.md`: bahan jawaban formulir Data Safety Play Console, disusun dari kode dan skema server.
### Diubah
- `androidx.credentials` dan `credentials-play-services-auth` dari 1.7.0-alpha03 ke 1.6.0 (stabil). API yang dipakai (`CredentialManager`, `GetCredentialRequest`, `CustomCredential`, `GetCredentialException`) sudah ada di versi stabil.
### Dokumen
- Label build v2.2.107, v2.2.108, dan v2.2.109 dicabut (build sukses).
- `docs/KEPUTUSAN.md`: K-33; `docs/audit/kesiapan-rilis-06des2026.md` (baru): temuan dan sisa pekerjaan sebelum rilis publik.

Rincian: [kesiapan rilis](docs/audit/kesiapan-rilis-06des2026.md).

## [2.2.109] - 2026-12-05
### Diubah
- Prinsip OCP, perilaku tidak berubah: operasi tambah, ganti, ubah, hapus, dan kosongkan di `LocalStorage` kini memakai kelas generik `CrudStore` (`data/db/CrudStore.kt`) untuk sepuluh daftar (Ruang Kerja, Bab, Materi, Tugas, Draf, Jadwal, chunk, Saran, utas dan pesan Diskusi). Dulu tiap entitas menyalin pola baca-hitung-tulis-isi memori sendiri (±35 salinan); kini entitas baru cukup satu baris deklarasi. Urutan (berkas lebih dulu, lalu memori), aturan duplikat id, dan kegagalan tulis yang tidak membatalkan pembaruan memori sama seperti sebelumnya.
- Sinkronisasi: `SyncManager` tidak lagi punya satu fungsi push dan satu fungsi pull per entitas (11 fungsi hampir identik). Tiap entitas kini satu `SyncStep` di `data/sync/SyncSteps.kt` (`standardSyncStep` untuk bentuk standar, `FlashcardSyncStep` untuk flashcard), dan `syncNow()` mengulang daftar itu dengan urutan yang sama seperti dulu. Pemetaan tombstone (`tableAndIdColumnFor`) ikut dari daftar yang sama.
### Ditambahkan
- Tes `CrudStoreTest` (11 tes) dan `SyncStepsTest` (3 tes: urutan langkah mengikuti foreign key, nama tabel dan kolom id, satu langkah per entitas).
### Dokumen
- `docs/KEPUTUSAN.md`: K-32; `docs/ARSITEKTUR.md`, `docs/audit/README.md`, dan `docs/audit/ocp-crudstore-05des2026.md` (baru).

Rincian: [OCP CrudStore dan langkah sinkron](docs/audit/ocp-crudstore-05des2026.md).

## [2.2.108] - 2026-12-05
### Diubah
- Prinsip SRP, perilaku tidak berubah (langkah kedua): tujuh berkas Kotlin terbesar dipecah menurut tanggung jawab. Isi dan komentar dipindah apa adanya; satu-satunya perubahan di dalam kode adalah `private` menjadi `internal` pada deklarasi tingkat atas yang kini berbeda berkas.
  - `MainActivity.kt` (750 → 255 baris): dialog tingkat akar ke `AppRootDialogs.kt`; tab dan bilah navigasi bawah (`NavTab`, `TABS`, `AppBottomBar`) ke `AppNavigation.kt`; definisi rute `NavHost` ke `AppNavRoutes.kt` (satu fungsi ekstensi `NavGraphBuilder` per rute: `homeRoute`, `workspaceRoute`, `chapterRoute`, `editorRoute`, `activityRoute`, `scheduleRoute`, `favoritRoute`, `settingsRoute`).
  - `WorkspaceListScreen.kt` (785 → 567): menu buat, kartu, dan kepala grid ke `WorkspaceListParts.kt`.
  - `TabMindMap.kt` (725 → 343): lembar dan dialog node, kategori, tautan, dan garis besar ke `MindMapDialogs.kt`.
  - `JadwalScreen.kt` (725 → 500): menu buat, kartu kalender, dan baris mendatang ke `JadwalParts.kt`.
  - `SettingsScreen.kt` (689 → 294): grup Lanjutan dan AI ke `SettingsAiGroups.kt`; grup Akun dan Data ke `SettingsAccountGroups.kt`.
  - `DraftEditor.kt` (676 → 424): model blok Draf, penguraian, serialisasi, regex, dan transformasi teks kaya ke `DraftText.kt`.
  - `CommonComponents.kt` (601 → 476): baris dan dialog entri jadwal ke `ScheduleEntryParts.kt`.
### Dokumen
- `docs/audit/srp-berkas-ui-04des2026.md`: bagian Langkah 2; `docs/ARSITEKTUR.md` dan `docs/audit/README.md` diperbarui.

Rincian: [SRP berkas UI](docs/audit/srp-berkas-ui-04des2026.md).

## [2.2.107] - 2026-12-05
### Diperbaiki
- Kegagalan menulis data ke penyimpanan HP (disk penuh, galat I/O) tidak lagi diabaikan diam-diam: penyimpanan melaporkannya, dan layar menampilkan pesan "Data tidak dapat disimpan ke penyimpanan perangkat" (paling sering sekali tiap 15 detik, supaya simpan otomatis yang gagal berulang tidak membanjiri layar). Dulu memori sudah berubah sementara berkas tidak, dan pengguna baru tahu setelah data hilang saat aplikasi dibuka lagi.
- Menyimpan `flashcards.json` kini dilaporkan dengan cara yang sama; sebelumnya galat tulisnya dilempar ke pemanggil tanpa penangan.
- Hapus Bab dan hapus Ruang Kerja kini menulis data anak lebih dulu (chunk, percakapan, flashcard, materi, tugas) dan data induk paling akhir (Bab lalu Ruang Kerja), serta berhenti di kegagalan pertama. Dulu Ruang Kerja ditulis di urutan ketiga dan kegagalan diabaikan, sehingga kegagalan di tengah dapat meninggalkan chunk, flashcard, atau percakapan yatim. Kini kegagalan di tengah meninggalkan induk beserta sisa isinya, dan menghapus ulang menuntaskannya.
### Ditambahkan
- `WriteFailure`, `JsonFileStore.failures`, `LocalDataSource.writeFailures` (anggota ke-54), `AppRepository.writeFailures`, `AppViewModel.storageWriteFailures`, dan `util/NotifyThrottle.kt`.
- Tes `WriteFailureTest` (4 tes: kegagalan tulis dilaporkan dan berkas lama utuh, flashcard, hapus Bab, hapus Ruang Kerja) dan `NotifyThrottleTest` (3 tes).
### Dokumen
- `docs/KEPUTUSAN.md`: K-30 (kegagalan tulis dilaporkan, memori tetap diperbarui) dan K-31 (`Block` dan `DraftBlock` tetap terpisah); butir "ditunda" yang sudah selesai dihapus.

Rincian: [fondasi data](docs/audit/fondasi-data-05des2026.md).

## [2.2.106] - 2026-12-04
### Diubah
- Prinsip SRP, perilaku tidak berubah (langkah pertama): `NotebookEditor.kt` (721 baris) dipecah menurut tanggung jawab. `NotebookEditor.kt` (378 baris) tetap merakit layar editor (judul, urungkan dan ulangi, simpan otomatis, aksi AI, pemilih gambar); `EditorBlockList.kt` (262 baris) menggambar daftar blok dan pil status; `EditorToolbar.kt` (172 baris) memuat toolbar format dan penurunan status format (`ToolbarFormatState`).
- Toolbar tidak lagi mengenal `CommandDispatcher`, pemilih gambar, atau AI: tindakannya diteruskan lewat lambda, dan tombol AI disembunyikan bila lambda AI bernilai null.
### Dokumen
- `docs/audit/README.md`: baris audit multi bahasa yang tercantum dua kali dihapus, dan laporan baru ditambahkan.

Rincian: [SRP berkas UI](docs/audit/srp-berkas-ui-04des2026.md).

## [2.2.105] - 2026-12-04
### Ditambahkan
- Composition root yang sebenarnya (DIP langkah kedelapan): `AppContainer` merakit semua objek konkret (`prefs`, `syncMeta`, `repository`, `authSession`, `ai`, `webExtractor`, `cloudSync`) secara malas, dan `RkrApplication` memilikinya satu per proses; `RkrApplication` didaftarkan di AndroidManifest.xml lewat `android:name`. Koreksi: bagian ini sudah dikirim di zip v2.2.92 (`AppContainer.kt`, `RkrApplication.kt`, perubahan `AppViewModel.kt` dan AndroidManifest.xml) dan dicatat selesai, tetapi tidak terpasang di proyek; zip ini memasangnya, disesuaikan dengan perubahan v2.2.102 sampai v2.2.104.
### Diubah
- `AppViewModel` mengambil objek-objek itu dari `AppContainer` (`(app as? RkrApplication)?.container ?: AppContainer(app)`), bukan membuatnya sendiri. Akibat yang disengaja: `LocalStorage` kini satu per proses, tidak dibuat ulang tiap `AppViewModel` baru. Perilaku lain tidak berubah.

### Dokumen
- Dokumen v2.2.92 yang juga belum terpasang disertakan: `docs/audit/audit-multi-bahasa-02des2026.md`, baris di `docs/audit/README.md`, dan teks K-22 di `docs/KEPUTUSAN.md` (kini sampai langkah 8).

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.104] - 2026-12-04
### Diubah
- Prinsip DIP, perilaku tidak berubah (langkah ketujuh): `BootReceiver` dan `DraftSuggestionCheckReceiver` tidak lagi membuka dan mendekode `tasks.json`, `suggestions.json`, dan `drafts.json` sendiri; keduanya meminta daftar data lewat antarmuka `BackgroundDataReader`. Aturan keputusan receiver (tugas mana yang dipasang ulang, saran mana yang layak diberi notifikasi) dipindah ke fungsi murni di `notification/ReceiverRules.kt`. Isi aturan, urutan pengecekan, dan penanganan berkas rusak sama seperti sebelumnya.
### Ditambahkan
- `data/db/BackgroundDataReader.kt` (antarmuka dan `FileBackgroundDataReader`) dan `notification/ReceiverRules.kt`.
- Tes `BackgroundDataReaderTest` (3 tes; memastikan nama berkas sama dengan yang ditulis `LocalStorage`) dan `ReceiverRulesTest` (7 tes; aturan pemasangan ulang pengingat dan kelayakan saran draf).

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.103] - 2026-12-04
### Diubah
- Prinsip DIP, perilaku tidak berubah (langkah keenam): `AppRepository` kini bergantung pada antarmuka `LocalDataSource` (53 anggota), bukan pada kelas `LocalStorage`. `LocalStorage` mengimplementasikannya; isi fungsinya tidak berubah, hanya `override` ditambahkan. Nilai bawaan `persist = true` pada `updateChatMessage` pindah ke antarmuka (Kotlin melarang nilai bawaan pada `override`); pemanggil tidak terpengaruh.
### Ditambahkan
- `data/db/LocalDataSource.kt`.

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.102] - 2026-12-04
### Diubah
- Prinsip DIP, perilaku tidak berubah (langkah kelima): sesi login kini lewat antarmuka `AuthSession` (`currentUser`, `signInWithGoogle`, `signOut`), diimplementasikan oleh `SupabaseAuthSession`. `SyncManager`, `AccountSyncController`, `AiProxyClient`, dan `AiEngine` tidak lagi membaca object `SupabaseAuthManager` secara langsung. `SyncManager` juga menerima klien Supabase lewat fungsi (`remote`), sehingga tidak ada lagi acuan ke `SupabaseAuthManager` di dalamnya.
- `AuthUser` dipindah dari anggota bersarang `SupabaseAuthManager` menjadi tipe tingkat atas di paket `auth`; `JadwalScreen`, `SettingsScreen`, dan `AppViewModel` memakai tipe baru itu.
### Ditambahkan
- `auth/AuthSession.kt` (antarmuka dan `AuthUser`) dan `auth/SupabaseAuthSession.kt` (implementasi yang hanya meneruskan panggilan dan tidak menyentuh `SupabaseAuthManager` saat dibuat, sehingga perbaikan startup v2.2.94 tetap berlaku).

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.101] - 2026-12-03
### Diubah
- Prinsip ISP, perilaku tidak berubah (langkah ketujuh dan terakhir): `ChapterDetailScreen` tidak lagi menerima `AppViewModel`. Layar ini kini menerima satu paket `ChapterDetailUi` yang berisi Bab aktif, daftar Materi, dan satu paket per tab (`MateriActions`, aksi simpan Catatan, `RingkasanUi`, `MindMapUi`, `FlashcardUi`, `DiskusiUi`). Paket dirakit di `MainActivity` (rute `chapter/{id}`), sekali per ViewModel. Dengan ini tidak ada lagi layar atau tab di `ui/` yang menerima `AppViewModel`.

## [2.2.100] - 2026-12-03
### Diubah
- Prinsip ISP, perilaku tidak berubah (langkah kedua untuk `WorkspaceListScreen`): bagian dasbor dan Jadwal kini lewat paket `BerandaDashboardUi` (lima aliran state dan empat aksi), dan bagian pembuatan Draft lewat `BerandaDraftUi` (satu aliran state dan empat aksi). Keduanya dirakit di `MainActivity`. `WorkspaceListScreen` tidak lagi menerima `AppViewModel`.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.99] - 2026-12-03
### Diubah
- Prinsip ISP, perilaku tidak berubah (langkah pertama dari dua untuk `WorkspaceListScreen`): bagian daftar Ruang Kerja kini lewat paket `DaftarRuangKerjaUi` (empat aliran state dan tujuh aksi) beserta `WorkspaceMenuActions` (lima aksi menu kartu), yang dirakit di `MainActivity`. `WorkspaceCardGrid`, `WorkspaceCard`, dan `workspaceMenuActions` hanya menerima `WorkspaceMenuActions`. Layar masih menerima `AppViewModel` untuk dasbor, Jadwal, dan Draft; bagian itu menyusul di versi berikutnya.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.98] - 2026-12-03
### Diubah
- Prinsip ISP, perilaku tidak berubah: `WorkspaceDetailScreen` tidak lagi menerima `AppViewModel`, melainkan paket `DaftarBabUi` (lima aliran state dan delapan aksi daftar Bab) beserta `BabMenuActions` (tiga aksi menu kartu) yang dirakit di `MainActivity`. `ChapterCardGrid` dan `ChapterRow` hanya menerima `BabMenuActions`.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.97] - 2026-12-03
### Diubah
- Prinsip ISP, perilaku tidak berubah: `TabMindMap` tidak lagi menerima `AppViewModel`, melainkan paket `MindMapUi` (tiga aliran state dan dua belas aksi) yang dirakit di `ChapterDetailScreen`.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.96] - 2026-12-02
### Diubah
- Prinsip ISP, perilaku tidak berubah: `JadwalScreen` tidak lagi menerima `AppViewModel`, melainkan dua paket kecil, `JadwalAgenda` (satu aliran state dan tiga aksi) dan `JadwalTugas` (empat aliran state dan tujuh aksi), yang dirakit di `MainActivity`.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.95] - 2026-12-02
### Diubah
- Prinsip ISP, perilaku tidak berubah: `TabMateri` tidak lagi menerima `AppViewModel`, melainkan paket `MateriActions` (enam aksi) yang dirakit di `ChapterDetailScreen`; `NotebookEditorScreen` menerima paket `EditorUi` (aliran target editor dan tiga aksi) yang dirakit di `MainActivity`.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.94] - 2026-12-02
### Diperbaiki
- Startup lambat: `AccountSyncController` tidak lagi menginisialisasi `SupabaseAuthManager` (pembuatan klien Supabase dan pemuatan `kotlin-reflect`) di main thread saat `AppViewModel` dibuat; status login kini disalin ke flow lokal oleh coroutine di thread latar. Bukti: berkas `rkr-diagnostik-20261201-235659.txt`.

Rincian: [perbaikan startup Supabase](docs/audit/perbaikan-startup-supabase-02des2026.md).

## [2.2.93] - 2026-12-02
### Diubah
- Prinsip ISP dan DIP, perilaku tidak berubah: `SettingsScreen` tidak lagi menerima `AppViewModel`. Tiap grup menerima paket kecil berisi state dan aksinya (`SettingsTampilan`, `SettingsNotifikasi`, `SettingsAkun`, `SettingsData`), dan grup Lanjutan memakai antarmuka `AiSettings`, bukan `AiEngine` konkret. Perakitan dilakukan di `MainActivity`.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.92] - 2026-12-02
### Diubah
- Prinsip DIP, perilaku tidak berubah: `AppViewModel` tidak lagi membuat `LocalStorage`, `AppRepository`, `AiEngine`, `SyncManager`, `JinaExtractor`, dan `SharedPreferences` sendiri; semuanya diambil dari composition root `AppContainer`.
- `AndroidManifest.xml`: `<application>` memakai `android:name=".RkrApplication"`.
### Ditambahkan
- `AppContainer` (anggota `lazy`: `prefs`, `syncMeta`, `repository`, `ai`, `webExtractor`, `cloudSync`) dan `RkrApplication` sebagai pemiliknya (satu per proses).

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.91] - 2026-12-02
### Diubah
- Prinsip DIP, perilaku tidak berubah: enam controller AI (`ChapterDetailController`, `ChapterGenerationController`, `DiskusiController`, `FlashcardController`, `MaterialController`, `MindMapController`) tidak lagi bergantung pada kelas konkret `AiEngine`, melainkan pada antarmuka peran yang dipakainya.
- `AccountSyncController` bergantung pada antarmuka `CloudSync`, bukan `SyncManager`; `SyncManager` bergantung pada `SyncLocalStore` dan `SyncMetaStore` (antarmuka), bukan `AppRepository` dan kelas konkret.
- `SyncResult` dipindahkan dari anggota bersarang `SyncManager` menjadi kelas tingkat atas di paket `data.sync`.
- `SyncMetaStore` menjadi antarmuka; implementasi berbasis berkas bernama `FileSyncMetaStore`.
### Ditambahkan
- `network/AiRoles.kt`: `AiSummarizer`, `AiChapterGenerator`, `AiChatService`, `AiEmbedder`, `AiFlashcardGenerator`, `AiMindMapService`, `AiTextActions`, `AiSettings` (diimplementasikan `AiEngine`).
- `data/sync/CloudSync.kt`: `CloudSync`, `SyncLocalStore` (diimplementasikan `AppRepository`), dan `SyncResult`.
- `FlashcardControllerTest` (6 tes) dengan penyimpanan dan penghasil flashcard palsu.

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.90] - 2026-12-01
### Diubah
- Prinsip DIP, perilaku tidak berubah: 12 controller (`WorkspaceController`, `ChapterController`, `ChapterDetailController`, `DiskusiController`, `DraftSuggestionController`, `ExportController`, `FlashcardController`, `MaterialController`, `MindMapController`, `ScheduleController`, `SearchController`, `TaskController`) tidak lagi bergantung pada kelas konkret `AppRepository`, melainkan pada antarmuka peran yang dipakainya saja.
- `AppRepository` mengimplementasikan seluruh antarmuka peran; `AppViewModel` tetap membuat satu `AppRepository` dan meneruskannya ke controller.
### Ditambahkan
- `data/RepositoryRoles.kt`: `DataReadiness`, `WorkspaceStore`, `ChapterStore`, `MaterialStore`, `ChunkStore`, `ChatStore`, `ScheduleStore`, `TaskStore`, `DraftStore`, `FlashcardStore`.
- `ScheduleControllerTest` (3 tes) yang memakai implementasi palsu `ScheduleStore`, tanpa `LocalStorage`.

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.89] - 2026-11-30
### Diubah
- Empat `OkHttpClient` terpisah disatukan di `HttpClients` (turunan satu klien dasar; connection pool dan dispatcher dibagi, batas waktu tiap klien tetap sama). `AiProxyClient`, `GeminiDirectBackend`, `OpenAiCompatibleService`, dan `JinaExtractor` menerima `OkHttpClient` lewat konstruktor sehingga dapat diuji tanpa jaringan.
- Sebelas instance `Json { ignoreUnknownKeys = true }` disatukan menjadi `AppJson` (`util/AppJson.kt`); cadangan saat ganti akun memakai `AppJsonPretty`.
### Ditambahkan
- `HttpClientsTest` (batas waktu dan berbagi pool).
### Diperbaiki
- Galat kompilasi pada rilis pertama 2.2.89: `JinaExtractor { ... }` di `AppViewModel` mengikat lambda ke parameter `client` (parameter lambda terakhir), bukan `apiKey`; kini memakai argumen bernama `apiKey = { ... }`.
### Dihapus
- `network/AiHttpClient.kt` (digantikan `HttpClients.kt`; berkas dikosongkan dan perlu dihapus manual).

Rincian: [DIP lapis data](docs/audit/dip-lapis-data-30nov2026.md).

## [2.2.88] - 2026-11-30
### Diubah
- Prinsip ISP, perilaku tidak berubah: `AktivitasScreen`, `FavoritScreen`, tab Flashcard, dan tab Diskusi tidak lagi menerima `AppViewModel` utuh, melainkan aliran data dan aksi yang dipakainya (`FavoriteActions` untuk Favorit, `DiskusiUi` untuk Diskusi).

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.87] - 2026-11-30
### Diubah
- Prinsip ISP, perilaku tidak berubah: `SearchOverlay`, `TabCatatan`, `TabRingkasan`, `NotificationCenterScreen`, dan `DraftEditorOverlay` hanya menerima state dan aksi yang dipakainya, tidak lagi `AppViewModel` utuh.

Rincian: [perbaikan SOLID/ISP](docs/audit/perbaikan-solid-isp-30nov2026.md).

## [2.2.86] - 2026-11-30
### Dihapus
- Layar debug "Cek Limit AI" (`AiUsageDebugActivity`, ikon launcher kedua, entri manifest) beserta `AiProxyClient.fetchUsageStats()` dan DTO statistik pemakaian; aksi `stats` di server `ai-proxy` dibiarkan.

## [2.2.85] - 2026-11-30
Kumulatif dengan 2.2.84.
### Diubah
- Selama jawaban Diskusi mengalir, `chat_messages.json` tidak lagi ditulis ulang pada setiap potongan token: state di memori tetap diperbarui tiap potongan, sedangkan disk ditulis paling cepat tiap 700 ms dan pasti saat selesai, gagal, atau dibatalkan (checkpoint tetap berfungsi; paling banyak sekitar 0,7 detik teks belum tertulis bila proses mati).
### Ditambahkan
- Parameter `persist` pada `updateChatMessage` (bawaan `true`) beserta tes yang menjaganya.

Rincian: [pembersihan dan throttle streaming](docs/audit/pembersihan-dan-throttle-streaming-30nov2026.md).

## [2.2.84] - 2026-11-30
### Dihapus
- Kode mati tanpa pemanggil: `DateUtils.isValidDeadline`/`formatDeadline`, delapan warna di `Color.kt`, `AppIsDark`, 17 import tak terpakai, dependensi `datastore-preferences`, entri `appcompat`/`material`/`constraintlayout` di `libs.versions.toml`, dan resource sisa templat (`res/layout/activity_main.xml`, `res/xml/interaction_service.xml`, `res/xml/recognition_service.xml`).
### Diubah
- `Regex` yang dibuat ulang pada tiap panggilan menjadi konstanta (editor, tabel, laporan PDF, cleaner, chunking, mind map, pencocok draft); deteksi sel pemisah tabel disatukan di `TABLE_SEPARATOR_CELL`. Perilaku tidak berubah.

Rincian: [audit dead code dan efisiensi](docs/audit/audit-dead-code-efisiensi-30nov2026.md).

## [2.2.83] - 2026-11-29
### Diperbaiki
- Risiko kehilangan data: 28 fungsi tulis di `LocalStorage` kini berjalan di bawah satu `Mutex` (helper `mutate`). Sebelumnya dua penulisan yang tumpang tindih dapat saling menimpa tanpa pemberitahuan dan berbagi satu berkas `.tmp`.
### Ditambahkan
- Tes `insert paralel dari banyak coroutine tidak ada yang hilang` di `LocalStorageTest` (60 insert serentak).
- Berkas `LICENSE` (MIT, hak cipta 2026 S-Muhardika) dan rujukan lisensi di `README.md`; ditambahkan 2026-11-30 tanpa perubahan kode.

Belum dikerjakan: `save()` masih menelan galat tulis tanpa memberi tahu pengguna.

Rincian: [audit lapis data dan kunci tulis](docs/audit/audit-lapis-data-write-lock-29nov2026.md), [audit SOLID ulang dan lisensi](docs/audit/audit-solid-ulang-dan-lisensi-29nov2026.md).

## [2.2.82] - 2026-11-29
### Diubah
- `JinaExtractor` menjadi `class` di balik antarmuka `WebContentExtractor`; `MaterialController` bergantung pada antarmuka tersebut dan hasil ekstraksi berupa `ExtractedPage(title, content)`.
- `MarkdownStructureCleaner` membuang gambar Markdown dan tautan tanpa teks; impor yang hasil akhirnya kosong kini gagal dengan pesan jelas, tidak lagi menyimpan materi kosong.
### Ditambahkan
- Impor URL lebih andal: API key Jina opsional (Pengaturan > Lanjutan), retry hingga dua kali untuk HTTP 429/5xx dan gangguan jaringan, pesan galat Indonesia yang spesifik, judul halaman menjadi judul materi, dan URL gambar tidak masuk teks materi maupun potongan RAG.
### Diperbaiki
- Respons HTTP bocor saat terjadi galat; pesan galat `DiskusiController.sendChat` masuk ke thread yang dipakai giliran itu, bukan thread yang kebetulan aktif.

Rincian: [audit impor URL Jina](docs/audit/audit-jina-impor-url-29nov2026.md).

## [2.2.81] - 2026-11-29
### Diubah
- Seluruh domain Diskusi (thread, pesan, level thinking, `sendChat` dengan streaming dan checkpoint, `cancelChat`, retrieval RAG) dipindah ke `DiskusiController`; `AppViewModel` menyusut dari 778 ke 536 baris dan nama publiknya tetap sebagai delegasi. UI tidak berubah.

Rincian: [audit domain Diskusi](docs/audit/audit-diskusi-appviewmodel-29nov2026.md).

## [2.2.80] - 2026-11-29
### Diubah
- Domain Detail Bab dan Ringkasan AI dipindah ke `ChapterDetailController`; domain Materi (CRUD, impor URL, aksi AI editor, reindex embedding RAG) ke `MaterialController`. `AppViewModel` menyusut dari 864 ke 778 baris; `selectChapter()` dan `clearTransientState()` tetap di `AppViewModel` sebagai koordinator. UI tidak berubah.

Rincian: [audit detail bab dan materi](docs/audit/audit-detail-bab-materi-appviewmodel-29nov2026.md).

## [2.2.79] - 2026-11-29
### Diubah
- Domain daftar Bab dipindah ke `ChapterController` (termasuk `insertChaptersBulk` dan `copyChapterDeep`); `AppViewModel` menyusut dari 911 ke 864 baris, dan `WorkspaceController` serta `ChapterGenerationController` memakai `ChapterController` langsung.

Rincian: [audit daftar bab](docs/audit/audit-bab-daftar-appviewmodel-29nov2026.md).

## [2.2.78] - 2026-11-29
Revisi kedua (rev2) pada hari yang sama.
### Diubah
- Empat domain kecil dipindah dari `AppViewModel` ke `SearchController`, `WorkspaceController`, `EditorController`, dan `ChapterGenerationController` (948 menjadi 911 baris); `SearchResult` dan `EditorTarget` menjadi top-level di paket `viewmodel`.
### Diperbaiki
- Galat kompilasi pada `WorkspaceController`: lambda bertipe fungsi dipanggil dengan argumen bernama; diganti argumen posisi.

Rincian: [audit empat domain kecil](docs/audit/audit-empat-domain-kecil-appviewmodel-29nov2026.md).

## [2.2.77] - 2026-11-29
### Diubah
- Domain Akun dan Sinkronisasi (login Google, keluar, sinkron cloud, deteksi akun berbeda) dipindah ke `AccountSyncController`; `AppViewModel` menyusut dari 1020 ke 948 baris.

Rincian: [audit akun dan sinkronisasi](docs/audit/audit-akun-sinkron-appviewmodel-29nov2026.md).

## [2.2.76] - 2026-11-29
### Diubah
- Lima fungsi ekspor, restore, dan laporan beserta tiga data class bundelnya dikumpulkan di `ExportController`; `AppViewModel` menyusut dari 1134 ke 1020 baris. Format berkas ekspor tidak berubah, sehingga ekspor versi lama tetap dapat dipulihkan.

Rincian: [audit ekspor](docs/audit/audit-ekspor-appviewmodel-29nov2026.md).

## [2.2.75] - 2026-11-29
### Diubah
- Preferensi tampilan dan notifikasi (tema, aksen, bahasa, layout, jam tenang, pengingat harian, notifikasi saran draft) dipindah ke `PreferencesController`; `AppViewModel` menyusut dari 1180 ke 1134 baris. Nama key SharedPreferences dan nilai bawaan tidak berubah.

Rincian: [audit preferensi](docs/audit/audit-preferensi-appviewmodel-29nov2026.md).

## [2.2.74] - 2026-11-29
Kumulatif dengan 2.2.73.
### Diubah
- Logic Flashcard dipindah ke `FlashcardController`; `AppViewModel` menyusut dari 1206 ke 1180 baris.

Rincian: [audit Mind Map dan Flashcard](docs/audit/audit-mindmap-flashcard-appviewmodel-29nov2026.md).

## [2.2.73] - 2026-11-29
### Diubah
- Logic Mind Map dipindah ke `MindMapController`; `AppViewModel` menyusut dari 1293 ke 1206 baris.

Rincian: [audit Mind Map dan Flashcard](docs/audit/audit-mindmap-flashcard-appviewmodel-29nov2026.md).

## [2.2.72] - 2026-11-29
### Diubah
- Logic Jadwal (daftar, tambah, ubah, hapus jadwal rutin) dipindah ke `ScheduleController`.

Rincian: [audit Jadwal](docs/audit/audit-jadwal-appviewmodel-29nov2026.md).

## [2.2.71] - 2026-11-29
### Diperbaiki
- Saat saklar Fitur Lanjutan mati, semua AI (termasuk Diskusi streaming dan embedding) kini selalu lewat `ai-proxy`, walaupun kolom API key masih terisi; sebelumnya pref lama `gemini_api_key` membuat aplikasi tetap langsung ke Gemini.
### Diubah
- `AiEngine` tidak lagi memiliki jalur `legacyGemini`; `GeminiDirectBackend(apiKey)` dan `GeminiKeyModelRotation(rawKeys)` menerima key lewat konstruktor. Key lama tetap dimigrasi dan tidak dihapus saat saklar dimatikan.

## [2.2.70] - 2026-11-28
### Diubah
- Domain Tugas (daftar, tambah, ubah status, hapus, sinkron kalender, pengingat, Favorit tugas) dipindah ke `TaskController`; `AppViewModel` menyusut dari 1411 ke 1293 baris.

Rincian: [audit domain Tugas](docs/audit/audit-tugas-appviewmodel-28nov2026.md).

## [2.2.69] - 2026-11-28
Revisi kedua (rev2) memperbaiki galat sintaks akibat kurung penutup DTO yang terpotong saat pemecahan berkas.
### Diubah
- `GeminiService.kt` dipecah menjadi `AiProxyClient.kt` (`ai-proxy`, SSE, embed, `deviceId`) dan `GeminiDirectBackend.kt` (Gemini langsung dengan key pengguna); pemilihan `ai-proxy` atau Gemini langsung pindah ke `AiEngine.defaultBackend()`.
- Pembuatan request ke `ai-proxy` dipusatkan di `AiProxyClient.buildRequest()` (sebelumnya disalin dua kali).
### Ditambahkan
- `AiHttpClient.kt`: satu klien OkHttp bersama dengan batas waktu 30/75/90 detik (dulu tiap panggilan BYOK membuat klien baru).
### Dihapus
- `GeminiService.kt` dikosongkan (hapus manual).

Rincian: [audit pemecahan GeminiService](docs/audit/audit-langkah2-pecah-geminiservice-28nov2026.md).

## [2.2.68] - 2026-11-27
### Diubah
- Penamaan berkas disesuaikan dengan fungsinya: `CalendarService` menjadi `DeviceCalendarService`, `ChapterNamer` menjadi `DraftNaming`, dan KDoc `AiEngine` tidak lagi menyebut rantai "Gemini→Groq→Cerebras". Tidak ada perubahan perilaku; berkas lama dikosongkan (hapus manual).

Rincian: [audit penamaan dan struktur](docs/audit/audit-penamaan-struktur-27nov2026.md).

## [2.2.67] - 2026-11-27
### Ditambahkan
- Aksi "Tambah ke Favorit" / "Hapus dari Favorit" di menu opsi Ruang Kerja, Bab, Tugas, dan Draft, serta ikon Favorit pada bilah aksi pilih-banyak Materi; sebelumnya layar Favorit selalu kosong karena `toggleFavorite*` hanya dipanggil dari layar itu sendiri.
### Diperbaiki
- Tanda favorit hilang diam-diam saat sinkron (`applyRemoteUpsert*` menimpa dengan versi server tanpa `favorited`), saat `DraftEditor` membuat `Draft` baru, dan saat `AppViewModel.updateMaterial`; kini nilai lokal dipertahankan.
### Diubah
- Duplikat Ruang Kerja, Bab, dan Materi tidak lagi mewarisi status favorit. `favorited` tetap hanya lokal (tidak ikut sinkron).

## [2.2.66] - 2026-11-27
### Ditambahkan
- `DraftSuggestionController.scanLegacyDrafts()` memindai draft yang belum memiliki saran setiap aplikasi dibuka (hanya mencatat PENDING), sehingga draft lama kini mendapat saran; sebelumnya saran hanya dibuat saat editor draft ditutup.
### Diperbaiki
- `checkDormantMatches()` dapat membaca `suggestions.json` kosong karena dimuat sebelum `isReady`; kini menunggu `awaitFullyReady()`.

## [2.2.65] - 2026-11-27
### Diperbaiki
- Judul draft hilang setelah tiap sinkron: tabel `drafts` tidak memiliki kolom `title`, dan `applyRemoteUpsertDraft` menimpa seluruh draft lokal. Kini ada kolom `drafts.title` (migrasi `20261127_drafts_title.sql`), `RemoteDraft.title`, dan penggabungan yang mempertahankan snooze, abaikan, dan favorit dari lokal.

Judul yang sudah hilang sebelum perbaikan tidak dapat dipulihkan; judul lama naik ke server saat draft diedit lagi.

## [2.2.64] - 2026-11-27
### Diubah
- Ekosistem Draft-Suggestion (state, pemilih bab, dialog Bab baru, transisi status, `checkDormantMatches`) dipindah dari `AppViewModel` ke `DraftSuggestionController` (`internal class`, tanpa blok `init`) sebagai pilot pemecahan SOLID Kelompok C #10.
- `AppViewModel.kt` menyusut dari 1632 ke 1393 baris dan mendelegasikan lewat 14 fungsi dengan nama publik yang sama, sehingga tidak ada layar atau `MainActivity.kt` yang berubah.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-64-20261127)

## [2.2.63] - 2026-11-27
### Diubah
- `MainActivity.kt` kembali memakai `super.onCreate(savedInstanceState)`, membatalkan mitigasi `super.onCreate(null)` dari 2.2.62 yang terbukti bukan penyebab.
### Diperbaiki
- Force close saat startup: blok `init{}` di `AppViewModel` menjalankan coroutine yang menulis `_lastChapterCard` sebelum properti itu diinisialisasi (NPE bila data lokal sudah siap), sehingga blok dipindah ke bagian paling bawah kelas.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-63-20261127)

## [2.2.62] - 2026-11-26
### Ditambahkan
- `StartupDiagnostics` menulis berkas `rkr-diagnostik-*.txt` (stack trace dan jejak startup) ke folder Unduh bila terjadi crash atau main thread macet lebih dari 6 detik sebelum komposisi pertama; hanya mencatat, aplikasi tetap crash seperti biasa.
### Diubah
- `MainActivity.kt` memakai `super.onCreate(null)` sebagai mitigasi dugaan state navigasi usang yang membuat aplikasi keluar sendiri dari splash (penyebab belum terbukti); akibatnya aplikasi kembali ke Beranda bila proses dimatikan sistem.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-62-20261126)

## [2.2.61] - 2026-11-26
### Ditambahkan
- Halaman Aktivitas (`AktivitasScreen.kt`) ditulis ulang: empat kartu statistik yang berfungsi sebagai filter, chip filter, linimasa per hari, serta ketuk baris yang membuka bab, editor draft, atau tab Jadwal chip Tugas.
- Linimasa diturunkan dari `createdAt`/`updatedAt` data yang ada untuk 7 hari terakhir tanpa mengubah skema, sehingga bersifat perkiraan dan bukan log aktivitas sebenarnya.
### Diubah
- Rute `activity` di `MainActivity.kt` kini memanggil `AktivitasScreen(vm, onOpenChapter, onOpenTasks)`.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-61-20261126)

## [2.2.60] - 2026-11-26
### Diubah
- Manajemen tugas dipindah penuh ke Jadwal: chip "Tugas" membuka manajer tugas lengkap, FAB menawarkan pilihan Jadwal atau Todo List, dan rute `tasks` dihapus (`TaskScreen.kt` dikosongkan; `TaskManageRow.kt` dan `AddTaskSheet.kt` baru).
- Pada kartu Todo List per tanggal, mengetuk baris tidak lagi mencentang tugas; centang hanya lewat ikon bulat di kiri.
- Kartu "Lanjutkan" di Beranda (`LanjutkanCard`) dikecilkan dengan memperkecil padding, ukuran teks, dan bar progres.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-60-20261126)

## [2.2.59] - 2026-11-26
### Diubah
- `WorkspaceListScreen.kt` dikembalikan ke kondisi sebelum 2.2.56: `contentPadding` bawah menjadi 96dp lagi dan logika FAB inline dibuang, karena dibangun di atas diagnosis yang salah.
### Diperbaiki
- Strip kosong di atas bottom nav akibat inset navigation bar terhitung dua kali (Scaffold luar tidak menandai padding sebagai terkonsumsi, sedangkan Scaffold tiap layar tab menambahkannya lagi); `NavHost` kini memakai `consumeWindowInsets(padding)`.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-59-20261126)

## [2.2.58] - 2026-11-25
### Diubah
- Tombol "+" Beranda (`WorkspaceListScreen.kt`) menjadi baris biasa di bawah konten bila isi muat tanpa scroll, dan tetap mengambang di pojok bila isi panjang; keadaan muat diukur lewat `canScrollForward`/`canScrollBackward`.
### Diperbaiki
- Galat kompilasi `Unresolved reference 'fabFitsInline'`: deklarasinya berada di dalam `Column` padahal dipakai di luarnya, sehingga dipindah ke level `Box` luar.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-58-20261125-fix), [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-58-20261125)

## [2.2.57] - 2026-11-25
### Diperbaiki
- Bottom nav tidak merespons setelah Jadwal dibuka dari kartu "Kalender" di Beranda, karena `nav.navigate("schedule")` polos menumpuk rute tab tanpa skema `launchSingleTop` + `popUpTo("home"){saveState}` + `restoreState` yang dipakai `NavigationBarItem`; kini disamakan.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-57-20261125)

## [2.2.54] - 2026-11-23
### Diubah
- Penerapan awal ISP pada audit SOLID (Kelompok B, item #8): `ProgressScreen` kini menerima `workspacesFlow` dan `tasksFlow` (`StateFlow`) sebagai parameter menggantikan `AppViewModel` utuh, dan pemanggilnya di `MainActivity.kt` disesuaikan.
- Perilaku layar tidak berubah; empat layar kandidat lain dan antarmuka tipis `LocalStorage`/`AppRepository` sengaja belum dikerjakan.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-54-20261123)

## [2.2.53] - 2026-11-23
### Diubah
- Empat kartu Beranda diperkecil (padding, ukuran ikon, ukuran font): ring Progres, empat kotak Akses Cepat, kartu Ruang Kerja mode Grid, dan baris mode List; `CompletionRing` mendapat parameter `size`/`stroke`/`fontSize` dengan nilai bawaan lama.
### Diperbaiki
- Gulir daftar Ruang Kerja mode List yang tersendat: `EntranceItem` memutar ulang animasi masuk setiap kali item kembali ke layar karena `remember` lokal ikut dibuang lazy list, sehingga dihapus dari `WorkspaceListScreen.kt`.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-53-20261123)

## [2.2.52] - 2026-11-23
### Diperbaiki
- Kegagalan kompilasi `EditorAiImageActions.kt` dari v2.2.51 (dikonfirmasi log build): tiga fungsi berstatus `public` menyebut tipe `internal` `Block` dan `BlockManager` pada signature-nya.
- Ketiga fungsi (`focusedBlockSourceText`, `writeAiResultToBlock`, `appendImageMarkdownToFocusedBlock`) dijadikan `internal fun` agar visibilitasnya konsisten dengan tipe yang dipakai.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-52-20261123)

## [2.2.51] - 2026-11-23
### Diubah
- Audit SOLID Kelompok B, item #2: logika baca teks blok terfokus dan tulis balik hasil AI atau markdown gambar diekstrak dari `NotebookEditor.kt` ke tiga fungsi top-level di berkas baru `editor/controller/EditorAiImageActions.kt`.
- Referensi blok terfokus tetap diambil sekali sebelum proses suspend, sehingga hasil AI tetap menempel pada blok yang benar meskipun fokus berpindah selama menunggu.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-51-20261123)

## [2.2.50] - 2026-11-22
### Diubah
- Audit SOLID Kelompok B, item #6 (sebagian): rotasi key BYOK dan rotasi model Gemini dipindahkan dari `GeminiService.kt` ke kelas baru `network/GeminiKeyModelRotation.kt`, dengan `GeminiService` mendelegasikan melalui satu instance.
- Penetapan `modelIdx = 0` di `call()` diganti `resetModel()` karena `modelIdx` kini `val` bersetter privat; perilaku tidak berubah. Pemisahan transport dari pemetaan galat ditunda.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-50-20261122)

## [2.2.49] - 2026-11-22
### Diperbaiki
- Kegagalan kompilasi `JsonFileStore.kt` dari v2.2.48 (delapan galat "Public-API inline function cannot access non-public-API property", dikonfirmasi log build): fungsi `inline` publik mengakses properti `dir` dan `json` yang `private`.
- Properti `dir` dan `json` serta lima metode (`writeAtomic`, `quarantineCorruptFile`, `load`, `save`, `loadMap`) dijadikan `internal`; tidak ada perubahan logika.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-49-20261122)

## [2.2.48] - 2026-11-22
### Diubah
- Audit SOLID Kelompok A, murni struktural tanpa perubahan perilaku: `WorkspaceListScreen.kt` (1086 menjadi 679 baris) dipecah dan komposabel dasbor Beranda dipindahkan ke `BerandaDashboard.kt`.
- `JadwalEntryRow`, `scheduleEntryMinutes`, dan `ScheduleEntryDialog` dipindahkan ke `CommonComponents.kt` karena dipakai bersama `JadwalScreen.kt`; dialog level-root `MainActivity.kt` diekstrak menjadi `AppRootDialogs(vm)`.
- Operasi I/O berkas mentah `LocalStorage.kt` diekstrak ke kelas `JsonFileStore`, yang wajib dideklarasikan sebelum `ioScope`/`coreJob`/`heavyJob` agar tidak terjadi kondisi balapan saat inisialisasi.
- Logika SharedPreferences BYOK `AiEngine.kt` diekstrak ke `AiSettingsStore` dengan API publik `AiEngine` tetap sama, sehingga `SettingsScreen.kt` dan `AppViewModel.kt` tidak perlu diubah.
- `ReportPdfBuilder.kt` memakai fungsi bersama baru `stripQuotePrefix()` di `util/MarkdownLines.kt` untuk kutipan blockquote, terpisah dari versi `BlockManager.kt` yang aturan spasinya berbeda.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-48-20261122)

## [2.2.47] - 2026-11-20
### Diperbaiki
- Mitigasi defensif, penyebab akar belum terbukti: materi tertentu (artikel impor dengan blockquote panjang) menutup paksa aplikasi saat dibuka; jalur parser milik sendiri terbukti aman, sehingga dugaan mengarah ke `RichTextState.setMarkdown()` pada pustaka richeditor-compose.
- Pembuatan `Block.Quote` di `parseBlocks()` (`BlockManager.kt`) dibungkus try-catch; bila gagal, baris menjadi `Block.Text` dengan prefiks `> ` tetap utuh sehingga data tidak hilang.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-47-20261120)

## [2.2.46] - 2026-11-20
### Diperbaiki
- Mitigasi defensif, penyebab akar belum terbukti: aplikasi tidak dapat dibuka dari ikon (macet di splash lalu tertutup tanpa pesan galat), padahal berhasil dijalankan lewat AndroidIDE; log yang tersedia tidak memuat jejak galat aplikasi.
- Komputasi `materiTerbaru` (pengurutan seluruh materi lintas ruang kerja) di `WorkspaceListScreen.kt` dipindahkan dari main thread ke `LaunchedEffect` dengan `Dispatchers.Default`; hasil akhir identik.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-46-20261120)

## [2.2.45] - 2026-11-19
### Diperbaiki
- Hotfix: konten layar menimpa bilah navigasi bawah akibat `Modifier.height(64.dp)` pada `NavigationBar` (`MainActivity.kt`), yang memaksa tinggi tetap sehingga ruang untuk ikon dan label habis oleh inset sistem pada sebagian perangkat.
- Modifier tinggi tetap dihapus dan `NavigationBar` kembali ke tinggi otomatis Material3 (sekitar 80dp ditambah inset); ikon 20dp dan label 11sp dipertahankan.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-45-20261119)

## [2.2.44] - 2026-11-19
### Ditambahkan
- Fitur Favorit lintas jenis data: field `favorited` pada `Workspace`, `Chapter`, `Material`, `Task`, dan `Draft`, fungsi `toggleFavorite*` di `AppViewModel`, serta layar `FavoritScreen.kt` per kategori dengan ikon hati.
- Layar `JadwalScreen.kt` (jadwal mingguan berulang per hari, memakai ulang `ScheduleEntryDialog`) dan placeholder `AktivitasScreen.kt`; ditambah `allChapters`/`allMaterials` global lintas ruang kerja di `LocalStorage`, `AppRepository`, dan `AppViewModel`.
### Diubah
- Navigasi bawah menjadi tiga tab (Beranda, Aktivitas, Jadwal) dengan `NavigationBar` diperkecil; rute `tasks` dan `progress` tetap ada di `NavHost`, namun `progress` tidak lagi memiliki pintu masuk UI.
- Beranda dibangun ulang: header baru (Cari, Notifikasi, Profil), "Todo Hari Ini" interaktif, Akses Cepat menjadi Draft/Favorit/Kalender/Todo List, bagian "Materi Terbaru" dan "Workspace Kamu", serta "Jadwal Hari Ini" bergaya timeline.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-44-20261119)

## [2.2.43] - 2026-11-17
### Diperbaiki
- Hotfix defensif atas force-close setelah v2.2.42: jalur kode baru yang berjalan pada startup dan render Beranda dibungkus try/catch dengan nilai cadangan di `WorkspaceListScreen.kt`, `LocalStorage.kt`, dan `AppViewModel.kt`.
- Penyebab pasti belum terkonfirmasi karena tidak ada logcat; kandidat utamanya `DateUtils.currentZoned()` pada filter Jadwal Hari Ini dan `resolveLastChapterCard()` yang dipanggil dari `init{}`, tanpa perubahan logika maupun tampilan.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-43-20261117)

## [2.2.42] - 2026-11-17
### Ditambahkan
- Fitur Jadwal Hari Ini: entity `ScheduleEntry` (jadwal berulang mingguan, hanya lokal dan tidak ikut `SyncManager`) dengan CRUD di `LocalStorage`, `AppRepository`, dan `AppViewModel`, serta ikut dihapus oleh `wipeAllLocalData()`.
- Beranda (`WorkspaceListScreen.kt`) didesain ulang dengan ring progres, Akses Cepat (Workspace dan AI), kartu "Lanjutkan" untuk bab terakhir dibuka, dan daftar gabungan `ScheduleEntry` serta `Task` yang tenggatnya hari ini.
- Bab terakhir dibuka dicatat sebagai `last_chapter_id` di SharedPreferences pada `selectChapter()` dan dipulihkan saat `init{}` melalui `resolveLastChapterCard()`.
### Diubah
- `CompletionRing` di `ProgressScreen.kt` diubah dari `private` menjadi `internal` agar Beranda memakai cincin progres yang sama, dan teks "belajar" pada Beranda diganti dengan istilah netral.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-42-20261117)

## [2.2.41] - 2026-11-16
### Ditambahkan
- `rememberRevealedText()` di `TabDiskusi.kt` menganimasikan teks jawaban AI yang sedang di-stream dengan `Animatable`, sehingga delta besar dari provider buffered tidak muncul sekaligus; `msg.text` di penyimpanan tidak diubah.
- `Modifier.animateContentSize()` pada bubble pesan agar tinggi bubble tumbuh halus selama streaming.
- Auto-scroll selama streaming yang mengikuti pertumbuhan teks, hanya aktif bila pengguna berada dekat posisi paling bawah.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-41-20261116)

## [2.2.40] - 2026-11-15
### Ditambahkan
- Streaming native SSE untuk Diskusi pada jalur bawaan (shared-key): kontrak `ChatStreamEvent`, `GeminiService.chatStream()` dengan `callbackFlow`, dan `AiEngine.chatStream()` yang membungkus BYOK menjadi satu `Delta` dan satu `Done` tanpa streaming sungguhan.
- `ChatMsg.status` (`STREAMING`/`COMPLETED`/`FAILED`/`CANCELLED`) dan `updateChatMessage()` bersifat upsert, serta tombol stop di `TabDiskusi.kt` yang memutus koneksi jaringan melalui `Call.cancel()`.
### Diubah
- `AppViewModel.sendChat()` ditulis ulang dengan `chatJob`, placeholder `STREAMING` yang diperbarui tiap delta, serta penanganan `CancellationException` yang dipisahkan dari error; checkpoint antar-provider di server belum ada.
### Diperbaiki
- Riwayat yang dikirim kembali ke AI kini difilter hanya pesan `user` atau berstatus `COMPLETED`, sehingga pesan "Error: ..." dari kegagalan sebelumnya tidak lagi terbaca sebagai jawaban valid.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-40-20261115)

## [2.2.39] - 2026-11-13
### Ditambahkan
- Histori Diskusi multi-thread yang persisten (entity `ChatThread`, `ChatMsg` diperluas, `chat_threads.json`/`chat_messages.json`, hanya lokal), dengan thread terakhir dilanjutkan saat bab dibuka dan thread baru dibuat saat pesan pertama dikirim.
- Pilihan level thinking Gemini (Default/Rendah/Sedang/Tinggi) yang disimpan di SharedPreferences; berlaku pada model Gemini generasi 3+ dan langsung berfungsi di jalur BYOK, tetapi belum di jalur bawaan karena `ai-proxy` belum meneruskan `thinkingLevel`.
### Diubah
- UI Diskusi mendapat baris header berisi dropdown riwayat thread dan chip level thinking, sedangkan `LazyColumn` pesan kini memakai `key = { it.id }`; cascade delete dan wipe saat ganti akun ikut memperhitungkan thread dan pesan Diskusi.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-39-20261113)

## [2.2.38] - 2026-11-12
### Ditambahkan
- Renderer Markdown (`mdInline()`/`MarkdownText()`) kini menangani link `[teks](url)` (digarisbawahi, belum dapat diketuk) dan pemisah horizontal `---`/`***`/`___` yang dirender sebagai `HorizontalDivider`.
### Diubah
- Empat tempat yang sebelumnya menampilkan Markdown mentah kini memakai `markdownToPlainPreview()` (judul dan pratinjau di `TabMateri.kt`) atau `MarkdownInlineText()` (flashcard di `TabFlashcard.kt` dan catatan node di `TabMindMap.kt`).
### Diperbaiki
- Dua error kompilasi di `MarkdownRenderer.kt`: `AppAccent` adalah `@Composable get()` sehingga tidak dapat dipakai di `mdInline()`; warna dihapus dari span link dan hanya garis bawah yang dipertahankan.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-38-20261112)

## [2.2.37] - 2026-11-12
### Ditambahkan
- `ChunkRetrievalTest.kt` berisi 10 unit test untuk `chunkText()`, mencakup teks kosong, paragraf panjang, Unicode/emoji, dan kata raksasa tanpa spasi.
### Diubah
- `AppViewModel.kt`: `reindexMaterial()` menolak penyimpanan bila jumlah embedding tidak sama dengan jumlah chunk, dimensinya bukan 768, atau ada nilai non-finite; `sendChat()` melewati RAG untuk obrolan basa-basi melalui `isSimpleChatTurn()`.
### Diperbaiki
- `chunkText()` di `ChunkRetrieval.kt` kini memecah paragraf tunggal lebih dari 900 karakter (`splitOversizedParagraph()`, `findBreakPoint()`, `safeCharCut()`), sehingga tidak lagi menjadi satu chunk raksasa dengan embedding yang kurang presisi.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-37-20261112)

## [2.2.36] - 2026-11-05
### Ditambahkan
- Provider Aion Labs (`AIONLABS_MODELS`, budget harian berbasis token) menggantikan Cerebras; secret `AIONLABS_API_KEY` harus ditambahkan di Supabase dan ID modelnya belum diuji terhadap dokumentasi resmi.
- Layar "Cek Limit AI" menampilkan semua provider yang dikenal sistem beserta status `configured`, daftar `models`, dan `activeInRouting` (`usageStats()` serta `ProviderUsage`).
### Diubah
- Routing `ai-proxy` diganti dari satu rantai fallback generik menjadi provider utama dan cadangan per fitur (`FEATURE_PRIORITY`, `BASE_ORDER`); `mindmap` memakai OpenRouter dan SambaNova, `chat` memakai Gemini dan Groq, sedangkan Z.ai dan NVIDIA dikeluarkan dari routing.
- `GEMINI_MODELS` menjadi `gemini-3.8-flash`, `gemini-3.6-flash`, `gemini-3.5-flash-lite`, `gemini-2.5-flash-lite`, dan `MINDMAP_MAX_TOKENS` di `AiEngine.kt` dinaikkan dari 6000 ke 8000.
### Diperbaiki
- `AiUsageDebugActivity` tidak pernah terdaftar di `AndroidManifest.xml` sehingga layarnya tidak dapat dibuka sejak 26 Oktober; kini didaftarkan dengan intent-filter MAIN/LAUNCHER.

Rincian asli: [docs/riwayat/2026-11.md](docs/riwayat/2026-11.md#v2-2-36-20261105)

## [2.2.35] - 2026-10-29
### Ditambahkan
- Unit test pertama `LocalStorageTest.kt` dengan tiga kasus: roundtrip simpan-restart-baca, penulisan atomik tidak meninggalkan berkas `.tmp`, dan berkas korup di-quarantine, bukan ditimpa.
- Dependensi `testImplementation` berbasis JVM: JUnit4, Mockito dan mockito-kotlin, serta `kotlinx-coroutines-test` 1.9.0 yang disamakan dengan `kotlinx-coroutines-android`.
### Diubah
- `versionCode` dinaikkan dari 20 ke 21 dan `versionName` dari 2.2.34 ke 2.2.35 sesuai konvensi satu versi per pengiriman, meskipun perubahan ini hanya untuk pengujian.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-35-20261029)

## [2.2.34] - 2026-10-29
### Dihapus
- `BuildConfig.GEMINI_API_KEY`, `GROQ_API_KEY`, dan `CEREBRAS_API_KEY` dihapus dari `build.gradle` karena sisa sebelum migrasi ke `ai-proxy` dan tidak lagi direferensikan.
### Keamanan
- `backup_rules.xml` dan `data_extraction_rules.xml` kini mengecualikan `app_prefs.xml` (kunci BYOK) dan dihubungkan ke manifest; `SyncManager.pushTombstones()` menambah filter `user_id` sebagai pertahanan di samping RLS.
### Diperbaiki
- `LocalStorage.kt` menulis JSON langsung ke berkas asli sehingga proses yang mati di tengah penulisan dapat menyisakan berkas korup; kini lewat `.tmp` lalu `rename()` (`writeAtomic()`), dan berkas gagal parse di-quarantine (`quarantineCorruptFile()`).
- `deleteWorkspace()` kini membersihkan `DraftSuggestion` terkait; `PdfTextExtractor` membatasi dimensi bitmap (`MAX_DIMENSION_PX = 3000`); `JinaExtractor.extract()` mengubah URL tidak valid menjadi pesan galat yang konsisten.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-34-20261029)

## [2.2.33] - 2026-10-27
### Ditambahkan
- Kuota per akun sebagai lapisan utama: `DAILY_ACCOUNT_CAP = 60` per hari, dicek dan dinaikkan atomik lewat fungsi SQL `increment_ai_usage_account` (tabel `ai_usage_account_daily`), fail-closed (503) bila verifikasi atau pengecekan kuota gagal.
### Diubah
- Fitur AI bawaan lewat `ai-proxy` kini wajib login; materi, tugas, kalender, sinkronisasi, dan jalur BYOK tetap opsional dan tidak melewati `ai-proxy`.
- `edgePost()` selalu mengirim token sesi pengguna (`AuthUser.accessToken`); tanpa sesi aktif dilempar `AiFailure.LOGIN_REQUIRED` sebelum request, dan `ai-proxy` dideploy tanpa `--no-verify-jwt`.
- Kuota per provider dan per perangkat tetap fail-open, dengan `DAILY_DEVICE_CAP` menjadi sinyal tambahan; `AiUsageDebugActivity` menampilkan kartu "Akun ini" dan kartu perangkat.
### Keamanan
- `verifyRequestUser()` memverifikasi token lewat `supabaseAdmin.auth.getUser(token)` untuk semua action termasuk `stats`; `user_id` selalu dari hasil verifikasi, tidak pernah dari body request.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-33-20261027)

## [2.2.32] - 2026-10-27
### Ditambahkan
- `PROVIDER_DAILY_BUDGET` di `ai-proxy`: budget harian global per provider, ditandai `[RESMI]` (sekitar 70% angka resmi provider) atau `[GUESS]`, dicek sebelum provider dicoba dan dilewati ke fallback bila habis.
### Diubah
- Action `stats` dan `ProviderUsage` (field `budget: Int?`) menyertakan budget, dan `AiUsageDebugActivity` menampilkan "X / budget" per provider.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-32-20261027)

## [2.2.31] - 2026-10-26
### Ditambahkan
- Batas pemakaian harian per perangkat: `deviceId()` (UUID acak per instalasi) dikirim pada `EdgeChatReq`/`EdgeEmbedReq`, dan `ai-proxy` mencatat ke tabel `ai_usage_daily` serta menolak dengan 429 setelah `DAILY_DEVICE_CAP = 60`, fail-open bila tabel belum ada.
- Activity debug `AiUsageDebugActivity` ("Cek Limit AI", terdaftar di manifest) memakai action baru `stats` untuk menampilkan pemakaian perangkat dan jumlah panggilan berhasil per provider.
### Diubah
- Pesan galat HTTP 429 kini memakai pesan dari server bila ada, bukan teks generik.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-31-20261026)

## [2.2.30] - 2026-10-26
### Diubah
- Deteksi fitur mind map di `ai-proxy` kini membaca `payload.feature` secara eksplisit, menggantikan tebakan `maxTokens >= 5000`.
- `PromptedAiBackend.complete()` dan `EdgeChatReq` mendapat parameter/field `feature` tanpa nilai default, diteruskan hingga `callEdgeProxy()` termasuk pada kedua retry rekursif; APK lama tanpa field ini tetap berjalan (`forMindmap=false`).

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-30-20261026)

## [2.2.29] - 2026-10-25
### Dihapus
- `debug/PoeAuthTestActivity.kt` beserta package `debug/` dan entri `<activity>` di `AndroidManifest.xml` dicabut karena rencana integrasi Poe (dan Sign in with ChatGPT) dibatalkan.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-29-20261025)

## [2.2.28] - 2026-10-24
### Ditambahkan
- `debug/PoeAuthTestActivity.kt` ("Tes OAuth Poe") untuk memvalidasi alur OAuth 2.0 + PKCE Poe dengan redirect loopback `http://localhost:<port>/callback`, terdaftar di manifest dan tanpa menyentuh fitur AI yang ada.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-28-20261024)

## [2.2.27] - 2026-10-21
### Diubah
- Warna latar dark mode (`DarkBg`, `DarkBgCard`, `DarkBgMuted`, `DarkBgAccent`, `DarkBorder` di `Color.kt`, serta `Theme.kt` dan `themes.xml`) dinetralkan dari rona hangat menjadi R=G=B tanpa mengubah tingkat keterangan.
- Baris "Ingatkan nanti" pada popup "Saran Ruang Kerja" disederhanakan: ikon kotak centang dihapus dan baris kustom diganti `GhostBtn`.
### Diperbaiki
- Tombol "Batal" kini memanggil `clearDraftMatchPopup()` alih-alih `dismissDraftMatch()` yang menandai saran "Diabaikan" secara permanen.
- Tombol "Abaikan" yang hilang pada redesain sebelumnya dikembalikan sebagai tombol teks terpisah di samping "Batal".

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-27-20261021)

## [2.2.26] - 2026-10-19
### Ditambahkan
- Halaman Notifikasi (`NotificationCenterScreen.kt`) kini mendukung geser antar-tab status dengan `HorizontalPager` dan `ScrollableTabRow`, serta helper `draftDisplayTitle()` di `util/ChapterNamer.kt` yang menampilkan cuplikan isi untuk draft tanpa judul (field baru `draftContentSnapshot` pada `DraftSuggestion`).
### Diubah
- Teks antarmuka yang masih informal pada 11 berkas Kotlin diganti dengan bahasa baku; komentar kode sengaja tidak diubah.
### Diperbaiki
- Popup saran draft tidak muncul ketika dipicu dari halaman Notifikasi karena hanya dirender di `WorkspaceListScreen`; popup, pemilih bab, dialog nama bab baru, dan overlay penyuntingan draft dipindahkan ke tingkat `RuangKerjaApp`/`MainActivity.kt`.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-26-20261019)

## [2.2.25] - 2026-10-19
### Diubah
- Popup "Saran Ruang Kerja" didesain ulang secara visual (ronde 4/4 ekosistem draft) dengan badge ikon, tombol "Pindahkan" berikon panah, baris "Nanti" berikon centang dan lonceng, serta teks "Batal"; keempat aksi lama tetap sama, dan "Batal" tetap memanggil `dismissDraftMatch()` (asumsi yang belum dikonfirmasi).
- `PrimaryBtn` memperoleh parameter `trailingIcon` dan `AppDialog` memperoleh parameter `icon` di `CommonComponents.kt`, keduanya dengan nilai bawaan yang mempertahankan perilaku lama.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-25-20261019)

## [2.2.24] - 2026-10-18
### Ditambahkan
- Pemindahan draft secara manual melalui aksi "Pindahkan" pada menu titik tiga di drawer (`startManualMove`/`pickWorkspaceForManualMove`), yang memakai `_chapterPicker` yang sama dengan alur pencocokan otomatis.
- `util/ChapterNamer.kt` dengan `generateChapterName(draft)`, heuristik non-AI untuk menyarankan nama bab dari judul, baris pertama isi, atau tanggal.
### Diubah
- Pembuatan bab baru dari draft tidak lagi memakai nama tetap "Catatan Cepat"; `promptNewChapterName()` menampilkan dialog konfirmasi atau penyuntingan nama sebelum bab dibuat, dan tombol dialog pilih bab menjadi "+ Buat Bab Baru".

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-24-20261018)

## [2.2.23] - 2026-10-18
### Diubah
- Teks saran draft pada popup dan `SuggestionRow` diganti dari "kemungkinan besar berkaitan dengan"/"mungkin berkaitan dengan" menjadi "cocok dengan"/"ada kaitan dengan" berdasarkan `s.confidence`.
- Halaman Notifikasi kini memiliki tab status (Belum Direspon, Nanti, Dilihat, Diabaikan, Dipindahkan) lengkap dengan jumlah, penggolongan per tanggal di dalam tab, tab bawaan "Belum Direspon", dan pesan kosong yang dibedakan.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-23-20261018)

## [2.2.22] - 2026-10-17
### Diubah
- Popup saran draft ditunda hingga draft tidak disentuh selama 7 hari (`DRAFT_DORMANT_MS` di `DraftMatcher.kt`): `checkDraftMatch()` hanya mencatat kecocokan berstatus PENDING, dan popup baru muncul melalui `checkDormantMatches()` sekali setiap aplikasi dibuka berdasarkan `Draft.updatedAt`.
### Diperbaiki
- Notifikasi harian pukul 19:00 pada `DraftSuggestionCheckReceiver.kt` tidak memperhatikan umur draft maupun penundaan "Nanti"; kini receiver membaca `drafts.json` dan memakai `DRAFT_DORMANT_MS` yang sama.
- Pengiriman dilengkapi pada 2026-10-18: berkas `Entities.kt`, `AppRepository.kt`, `DraftEditor.kt`, `LocalStorage.kt`, `DraftMatcher.kt`, `AppViewModel.kt`, dan `DraftSuggestionCheckReceiver.kt` dikirim ulang karena build gagal akibat referensi `dismissedMatchWorkspaceIds` yang belum ada; versi tetap 2.2.22 (versionCode 8).

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-22-20261017), [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-22-20261018)

## [2.2.21] - 2026-10-16
### Diubah
- `LocalStorage.kt` kini menggabungkan `dismissedMatchWorkspaceId` (field lama) ke `dismissedMatchWorkspaceIds` setiap kali `drafts.json` dimuat lalu mengosongkan field lama di memori, sehingga penolakan lama tidak hilang dan saran lama tidak muncul kembali.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-21-20261016)

## [2.2.20] - 2026-10-16
### Diubah
- `Draft.dismissedMatchWorkspaceId` (tunggal) diganti `dismissedMatchWorkspaceIds` (`Set<String>`) agar penolakan ke satu ruang kerja tidak tertimpa penolakan ke ruang kerja lain; `DraftMatcher`, `dismissDraftMatch`, dan dua titik konstruksi `Draft` di `DraftEditor.kt` disesuaikan, field lama dipertahankan agar `drafts.json` lama tetap terbaca.
### Diperbaiki
- `deleteDraft()` di `AppRepository.kt` kini menghapus berantai semua `DraftSuggestion` terkait, sehingga entri basi tidak lagi menggelembungkan lencana Notification Center dan notifikasi harian setelah draft dihapus atau dipindahkan.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-20-20261016)

## [2.2.19] - 2026-10-16
### Diperbaiki
- `BootReceiver.kt` tidak mengaktifkan ulang `scheduleSuggestionCheck` setelah ponsel dihidupkan ulang sehingga notifikasi "Saran Draft" berhenti; blok pengaktifan ulang dengan syarat `draft_suggestion_notif_enabled` ditambahkan.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-19-20261016)

## [2.2.18] - 2026-10-15
### Diperbaiki
- Tombol FAB "+" di Beranda sempat tampak turun lalu melompat naik saat aplikasi baru dibuka karena `currentBackStackEntryAsState()` masih null pada frame pertama sehingga bottom bar tidak dirender; `currentRoute` kini bernilai bawaan `"home"` pada `MainActivity.kt`.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-18-20261015)

## [2.2.17] - 2026-10-13
### Diubah
- Versi Kotlin dipusatkan: plugin Compose dan serialization di `app/build.gradle` kini memakai `alias(libs.plugins.kotlin.compose/.serialization)` dari `gradle/libs.versions.toml`, bukan string versi `'2.3.21'` yang ditulis terpisah.
### Diperbaiki
- `versionCode`/`versionName` yang tertinggal (`2`/`"2.1.2"`) dinaikkan ke `3`/`"2.2.17"`, dan perbaikan zona waktu pada `WorkspaceListScreen.kt` diterapkan ulang karena berkas tersebut tertinggal dari berkas lain hasil audit 10–11 Oktober.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-17-20261013)

## [2.2.16] - 2026-10-11
### Diubah
- Salam di Beranda (`WorkspaceListScreen.kt`) kini memakai `DateUtils.currentZoned()` (zona waktu aplikasi, Asia/Jakarta) menggantikan `Calendar.getInstance()` yang mengikuti zona waktu perangkat, sesuai prinsip standardisasi tanggal dan waktu.
### Dihapus
- Tiga folder kosong sisa `mkdir` brace-expansion di akar proyek.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#v2-2-16-20261011)

## Berkas server (di luar APK)

Perubahan pada fungsi edge dan migrasi Supabase yang tidak ikut dalam APK.

### 2026-10-30 — migration_ai_usage_daily.sql
- Tabel `ai_usage_daily` ternyata tidak ada di database live (`to_regclass` bernilai `null`), sehingga lapisan `DAILY_DEVICE_CAP` dan `PROVIDER_DAILY_BUDGET` yang bersifat fail-open kemungkinan tidak pernah aktif; kuota per akun tetap berjalan.
- `migration_ai_usage_daily.sql` baru menyusun ulang tabel dengan PK komposit `(day, device_id, provider)`, RLS aktif tanpa policy tambahan, dan fungsi `increment_ai_usage` berupa upsert satu statement yang aman dari race.
- Hak eksekusi `increment_ai_usage` dikunci ke `service_role` saja; migrasi dijalankan lewat SQL Editor Supabase, bukan `supabase functions deploy`.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#server-migration-ai-usage-daily)

### 2026-10-30 — ai-proxy/index.ts
- Audit penuh `ai-proxy/index.ts` mengonfirmasi `user_id` selalu berasal dari token yang diverifikasi server, gerbang login fail-closed pada semua action, dan service-role key tidak pernah bocor ke respons.
- Temuan RENDAH diperbaiki: `maxTokens` dari klien sebelumnya tanpa batas atas, kini diklem ke rentang `[1, 8000]`; nilai wajar dari APK tidak berubah.

Rincian asli: [docs/riwayat/2026-10.md](docs/riwayat/2026-10.md#server-ai-proxy-index)

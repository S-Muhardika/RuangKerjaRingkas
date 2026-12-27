# Panduan Pasang dan Tes per Versi

File ini menampung instruksi yang BUKAN riwayat perubahan: urutan pasang, langkah migrasi,
dan daftar tes di perangkat. Riwayat perubahan tetap ringkas di `CHANGELOG.md` (root project).
Versi terbaru di atas.

## v2.2.157 — Bagian, Catatan, dan catatan langsung di Workspace (belum dibangun)
Pasang: salin berkas dari zip ke path yang sama, timpa (satu berkas baru: `data/db/RootNotes.kt`), lalu push. Tanpa migrasi data. Zip ini sudah berisi perubahan v2.2.156.
Tes: di Workspace kosong tambah catatan lewat tulis, URL, dan PDF, pastikan tidak muncul Bagian; sematkan, favorit, hapus; buka "Ringkasan & Alat AI"; tambah Bagian lalu pilih tujuan di dialog Tambah Catatan; duplikat Workspace dan cek catatannya; pindahkan draf ke Workspace; sinkronkan akun.

## v2.2.156 — Ketuk todo langsung selesai (belum dibangun)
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

## v2.2.152 — Jam Todo, kalender lebih kecil, nama hari (belum dibangun)
Pasang: jalankan dulu `supabase/migrations/20261227_tasks_deadline_time.sql` (WAJIB sebelum aplikasi ini dipakai; tanpa kolom itu sinkron Todo gagal), lalu salin berkas, timpa, dan push.
Tes: tambah Todo, pilih tanggal (nama hari tampil) dan pengingat lalu pilih "30 mnt" (untuk tes, pakai jam 32 menit dari sekarang); cek daftar menampilkan jam; nyalakan sinkron dan cek jam acara di kalender; sinkronkan akun lalu pulihkan di perangkat. Cek ukuran kalender di tab Jadwal.

## v2.2.151 — Pemilih tanggal dari tombol sinkron dan pengingat (belum dibangun)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: tambah Todo List tanpa tanggal, lalu nyalakan "Sinkron ke Kalender". Pemilih tanggal harus terbuka; setelah "Pilih", tombol menyala. Ulangi untuk "Ingatkan Aku". Jika dibatalkan, tombol tetap mati dan tanggal tetap kosong.

## v2.2.150 — Istilah Jadwal dan Todo List (build dan uji di perangkat berhasil)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu push. Tanpa migrasi data.
Tes: buka tab Jadwal; filter harus "Semua", "Jadwal", "Todo List". Cek juga Beranda, Progres, Aktivitas, Favorit, dan Ruang Kerja.

## APK rilis di GitHub Releases (build, pemasangan, login, dan AI berhasil)
Pasang: salin `app/build.gradle` dan `.github/workflows/release.yml`, lalu push ke `main`.
Kunci (sekali saja): `keytool -genkeypair -v -keystore rkr-rilis.jks -alias rkr -keyalg RSA -keysize 4096 -validity 10000`. Cadangkan berkas dan password di dua tempat di luar folder proyek; bila hilang, pembaruan tidak bisa dipasang di atas aplikasi lama.
Secrets: `RELEASE_KEYSTORE_BASE64` (hasil `base64 -w0 rkr-rilis.jks`) dan `RELEASE_KEYSTORE_PASSWORD`. Tiga secret konfigurasi yang sudah ada dipakai ulang.
Google Cloud: tambah OAuth client Android (paket `com.ruangkerja.companion`, SHA-1 kunci rilis). Client debug dibiarkan.
Rilis: tab Actions > "Rilis APK" > Run workflow, lalu periksa draf di Releases dan publikasikan.
Tes: sinkronkan dan ekspor cadangan, copot versi debug, pasang APK rilis, coba login, AI, dan pulihkan data.

## APK dari GitHub Actions (build, tanda tangan, pemasangan, dan login berhasil; unduhan tanpa ZIP belum diuji)
Pasang: salin `.github/workflows/build.yml`, lalu di GitHub buka Settings > Secrets and variables > Actions dan isi empat secret: `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `GOOGLE_WEB_CLIENT_ID` (nilainya sama dengan `local.properties`), dan `DEBUG_KEYSTORE_BASE64`.
Isi `DEBUG_KEYSTORE_BASE64`: di terminal AndroidIDE jalankan `base64 -w0 ~/.android/debug.keystore > ~/ks.txt`, salin seluruh isi `~/ks.txt`, lalu jalankan `rm ~/ks.txt`. Jangan taruh berkas kunci di dalam folder proyek.
Tes: push, buka run "Build APK", unduh artefak `RKR-debug.apk`, pasang di atas aplikasi lama, lalu coba login. Bila Android menolak memasang, kunci di Secrets berbeda dengan kunci aplikasi terpasang; jangan copot aplikasi lama.

## v2.2.149 — Tambah Materi dan Tugas langsung dari Ruang Kerja (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Berkas baru: `ui/screens/TambahMateriDialog.kt`, `ui/screens/TugasRuangKerjaDialog.kt`, `util/WorkspaceTasks.kt`, dan `WorkspaceTasksTest.kt`. Tanpa migrasi data; server (ai-proxy) tidak berubah.
Tes di HP:
1. Ruang Kerja baru (tanpa Bab): ketuk "Tambah Materi" > "Tulis Materi", tulis, lalu kembali. Materi harus ada di Bab "Umum".
2. Ruang Kerja yang sudah punya Bab: tombol + > "Tambah Materi", pilih Bab selain yang pertama, lalu coba URL, foto galeri, kamera, dan PDF satu per satu. Setiap kali, Bab yang dipilih terbuka dan materinya ada.
3. Impor URL yang salah pada Ruang Kerja tanpa Bab: muncul pesan gagal dan tidak ada Bab "Umum" kosong.
4. Tutup dialog saat PDF sedang dibaca, lalu buka lagi: tombol harus aktif kembali dan tidak ada materi tersimpan.
5. Ikon tugas di kanan atas Ruang Kerja: tambah tugas (Ruang Kerja sudah terpilih), ketuk untuk ganti status, cek muncul juga di tab Jadwal.

## v2.2.148 — Pengaman hasil AI editor, tautan bisa diketuk (mode baca), konteks Diskusi diperbesar, OCR dirapikan (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Pasang SETELAH v2.2.147, karena `network/AiPrompts.kt` memakai `util/TextCondenser.kt` dari versi itu. Berkas baru: `editor/controller/AiResultValidation.kt`, `ocr/OcrTextCleaner.kt`, dan tes masing-masing. Tanpa migrasi data; server (ai-proxy) tidak berubah.
Tes di HP:
1. Menu AI editor > Tulis Ulang/Perbaiki/Ubah Nada pada teks yang berisi angka (tanggal/jumlah/dll): hasil normal tetap diterapkan seperti biasa, tidak ada perubahan perilaku kalau modelnya memang menurut instruksi. Belum ada cara memicu PENOLAKAN secara sengaja dari UI (penolakan cuma terjadi kalau model AI sendiri melanggar instruksinya sendiri) — kalau suatu saat muncul pesan "Hasil AI tampak kehilangan banyak isi atau angka...", itu tandanya guard ini yang bekerja; laporkan teks aslinya supaya ambang 35% bisa dinilai ulang dari kasus nyata.
2. Buka materi hasil impor URL (ada tautan) dalam MODE BACA (ikon mata): tautan harus tampil bergaris bawah DAN bisa diketuk, membuka browser. Mode EDIT (pensil): tautan masih tampil mentah "`[label](url)`" seperti sebelumnya; ini belum dikerjakan.
3. Diskusi pada bab yang materinya sudah di-embed: tanya sesuatu yang jawabannya perlu detail spesifik dari beberapa bagian BERBEDA di materi (bukan cuma bagian awal). Sulit diukur persis tanpa perbandingan sisi-bersisi dengan versi sebelumnya; laporkan kalau jawabannya terasa sama saja atau malah lebih buruk/lebih lambat.
4. Scan/OCR sebuah PDF hasil foto/scan (bukan PDF bertipe teks asli): hasilnya harus terasa lebih rapi (tidak ada baris kosong menumpuk, spasi liar di ujung baris hilang, penomoran daftar isi kalau ada jadi berurutan). Coba juga PDF 31–50 halaman yang SEBELUMNYA ditolak dengan pesan "PDF terlalu panjang" — sekarang seharusnya bisa diproses (lebih lama, progres tetap tampil per halaman).
Belum teruji di perangkat (keempat poin di atas): kualitas nyata guard validasi AI lawan model sungguhan, kualitas jawaban Diskusi dengan konteks RAG penuh, dan waktu nyata OCR untuk PDF mendekati 50 halaman (bisa beberapa menit; perangkat perlu tetap di depan).

## v2.2.147 — Ringkasan, Flashcard, dan Bab dari teks untuk materi panjang (build sukses; tes perilaku belum dilaporkan)
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Pasang SETELAH v2.2.146 (sudah terkonfirmasi). Ada dua berkas baru: `util/TextCondenser.kt` dan tesnya `TextCondenserTest.kt`. Berkas yang diubah: `network/AiPrompts.kt`, `app/build.gradle`, `CHANGELOG.md`, dan panduan ini.
Titik rawan kompilasi: `AiPrompts` (publik) memanggil `TextCondenser` yang bertipe `internal` di dalam badan fungsi (satu modul, aman). `const val SUMMARY_INPUT_CHARS` ditaruh setelah fungsi `summarize`.
Tes di HP (bab dengan materi panjang, mis. PDF akuntansi 55 ribu karakter):
1. Buat Ringkasan. Hasilnya harus mencakup topik dari bab awal sampai akhir (siklus akuntansi dan neraca lajur, bukan hanya pengertian akuntansi), dan tidak error.
2. Buat Flashcard dari bab yang sama. Lima kartu harus menyebar, bukan semua dari bagian awal.
3. Bab dari teks (scan daftar isi) berjalan seperti biasa.
4. Materi pendek: hasil sama seperti sebelumnya.
Belum teruji di perangkat: kualitas ringkasan dari bahan yang dipadatkan; jatah 20.000 karakter perlu dinilai dari hasil nyata dan log server.

## v2.2.146 — Perbaikan hasil Tulis Ulang pada teks panjang
Pasang: zip ini KUMULATIF (memuat semua berkas v2.2.144, v2.2.145, v2.2.146), salin ke path yang sama, timpa, lalu build. Berkas baru: `editor/controller/AiTextPrep.kt` dan `AiTextPrepTest.kt` (selain berkas v2.2.144/145). Tanpa migrasi.
Titik rawan kompilasi: `AiPrompts.FAITHFUL_RULES` adalah `private const val` berisi gabungan string (`+`) dan dipakai di dalam objek yang sama; `stripLinksForAi` bertipe `internal` dan dipakai dari `NotebookEditor.kt`.
Tes di HP (artikel web yang diimpor, berisi tautan dan angka):
1. Menu AI > Tulis Ulang pada teks beberapa ribu karakter. Panjang hasil harus kira-kira sama dengan asli, semua angka tetap ada, tidak ada judul atau "Kesimpulan" baru.
2. Teks yang sebelumnya diproses 2 bagian karena banyak tautan kini cukup 1 bagian.
3. Teks pendek (di bawah 3.000 karakter) berjalan seperti biasa.
Server: fitur `textActionLong` baru berlaku setelah ai-proxy v63 terpasang. Sebelum itu aksi panjang memakai urutan provider bawaan server (Gemini lebih dulu), bukan model kecil Cloudflare.

## v2.2.145 — Mind Map: materi dipadatkan tanpa AI
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Pasang SETELAH v2.2.144 (zip ini tidak memuat berkas v2.2.144). Ada dua berkas baru (`util/MindMapCondenser.kt` dan tesnya `MindMapCondenserTest.kt`), tanpa migrasi atau perubahan data. Server tidak berubah.
Titik rawan kompilasi: `MindMapCondenser` memakai `Regex` dengan lookbehind dan `String.split(Regex)`; `MindMapSource.build` mengganti parameter `materialsCap` menjadi `totalCap` dan `minMaterialsCap` (satu-satunya pemanggil memakai nilai bawaan).
Tes di HP:
1. Buka bab yang materinya panjang (mis. dokumen persona 29 ribu karakter) lalu buat Mind Map dengan AI. Cabang peta harus mencakup topik dari awal SAMPAI akhir dokumen, tidak hanya bagian awal.
2. Bab dengan beberapa materi: tiap materi harus muncul sebagai cabang.
3. Bab dengan materi pendek (di bawah sekitar 9.000 karakter total): hasil sama seperti sebelumnya.
Belum teruji di perangkat: kualitas peta dari bahan yang dipadatkan. Cabang rincian bisa lebih tipis dari sebelumnya; bila terlalu tipis, jatah karakter bisa dinaikkan (angka di `MindMapSource.build`).

## v2.2.144 — Menu AI editor menerima teks panjang
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build (`./gradlew assembleDebug`). Ada dua berkas baru (`editor/controller/AiTextChunker.kt` dan tesnya `AiTextChunkerTest.kt`), tanpa migrasi atau perubahan data. Server ai-proxy v63 melengkapi perubahan ini (anggaran waktu aksi teks 55 detik) tetapi klien tetap jalan tanpanya.
Titik rawan kompilasi: `AiPiece` dan `splitForAi` bertipe `internal` dan dipakai dari `ui/components/NotebookEditor.kt` (satu modul); parameter baru `aiProgress` pada `EditorBlockList` punya nilai bawaan.
Tes di HP (editor Materi, dokumen ekspor sekitar 29 ribu karakter):
1. Tanpa menandai apa pun, menu AI > Perbaiki (atau Tulis Ulang): muncul pesan "Teks panjang, diproses dalam 3 bagian", chip menampilkan (1/3), (2/3), (3/3), lalu seluruh kotak berganti. Periksa bahwa sambungan antarbagian rapi dan tidak ada paragraf yang hilang.
2. Tandai satu paragraf pendek lalu Tulis Ulang: satu permintaan, hanya yang ditandai berubah (perilaku v2.2.142 tetap).
3. Matikan koneksi di tengah proses (setelah bagian 1): muncul pesan galat dan isi dokumen TIDAK berubah.
4. Menu AI > Lanjutkan pada teks panjang: lanjutan ditambahkan di akhir, teks asli tetap.
5. Tandai teks lebih dari 30.000 karakter: muncul pesan batas 30.000.
Belum teruji di perangkat: kualitas hasil gabungan antarbagian (model kecil bisa mengubah gaya antarbagian) dan waktu total untuk 3 bagian. Bila terlalu lambat atau hasil tidak konsisten, laporkan; ukuran bagian bisa diturunkan.

## v2.2.143 — Lanjutkan lebih panjang
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build. Satu teks perintah berubah (`AiPrompts.kt`), tanpa migrasi. Tes di HP: editor Materi, tulis dua tiga kalimat, menu AI > Lanjutkan: hasil kini sekitar 1 sampai 2 paragraf dan ditambahkan di bawah teks asli. Bila terlalu panjang atau terlalu pendek, sebutkan, angkanya mudah diubah.

## v2.2.142 — Menu AI editor: teks yang ditandai, Lanjutkan menambah, batas 3.000 karakter
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build (`./gradlew assembleDebug`). Tidak ada berkas baru, migrasi, atau perubahan data. Server ai-proxy tidak berubah.
Titik rawan kompilasi: `AiPrompts.TEXT_ACTION_MAX_CHARS` (const di dalam object) dipakai sebagai nilai const di `EditorAiImageActions.kt`; `NativeTextState.replaceRange` memakai `InlineStyleRange.copy` dan `HeadingLineMarker.copy`; `when` dengan `return` di tiap cabang pada `focusedAiSource` dan `writeAiResultToBlock`.
Tes di HP (di Materi, buka editor):
1. Ketik tiga kalimat, tandai SATU kalimat, menu AI > Tulis Ulang. Hanya kalimat yang ditandai berubah; dua kalimat lainnya tetap, dan huruf tebal di luar bagian yang ditandai tidak hilang.
2. Tanpa menandai apa pun, pada teks pendek, menu AI > Perbaiki: seluruh kotak teks diproses.
3. Menu AI > Lanjutkan pada teks pendek: teks asli tetap, kalimat lanjutan muncul di bawahnya.
4. Buka teks panjang (di atas 3.000 karakter), tanpa tanda, menu AI > Tulis Ulang: muncul pesan "Teks terlalu panjang untuk AI…" dan isi tidak berubah. Tandai satu paragraf lalu ulangi: berhasil.
5. Pada teks panjang yang sama, menu AI > Lanjutkan tanpa tanda: lanjutan ditambahkan di akhir kotak; teks lain tidak berubah.
6. Mulai aksi AI, lalu saat menunggu ketik/hapus teks di bagian yang ditandai: hasil tidak diterapkan dan muncul pesan "Teks berubah selama AI bekerja…". Tombol urungkan tetap mengembalikan perubahan.
Belum teruji di perangkat: tanda (seleksi) tetap terbaca saat menu AI terbuka. Bila aksi AI selalu memproses seluruh kotak walau ada yang ditandai, laporkan.

## v2.2.141 — Seleksi teks di dokumen panjang
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build (`./gradlew assembleDebug`). Satu konstanta berubah (`PARAGRAPH_SPLIT_THRESHOLD` di `BlockManager.kt`), tanpa migrasi atau perubahan data. Zip ini TIDAK memuat berkas kode v2.2.140; pasang zip v2.2.140 lebih dulu bila belum (CHANGELOG dan panduan di zip ini sudah mencakup keduanya).
Tes di HP:
1. Buka Materi yang berisi teks panjang (sekitar 29 ribu karakter, mis. hasil ekspor yang tadi). Tekan lama pada satu kata, lalu geser pegangan seleksi ke bawah/atas: seleksi harus bisa terus memanjang sampai ujung dokumen tanpa tertahan.
2. Ketik beberapa huruf di tengah dokumen panjang itu dan perhatikan jeda tampil huruf. Bila terasa tersendat (lebih dari sekejap), beri tahu: angka batas bisa diturunkan.
3. Simpan, tutup, buka lagi: isi sama persis, jumlah kata dan karakter sama seperti sebelum disimpan.
4. Materi yang berisi tabel atau kotak contoh: tabel/kotak tetap tampil sebagai komponen sendiri (seleksi memang tidak menyeberanginya).
Catatan: "Pilih Semua" bawaan Android hanya memilih satu kotak teks; pada dokumen dengan tabel atau kutipan, seleksi tetap terbatas per kotak.

## v2.2.140 — Pesan tunggu Mind Map AI dan perbaikan hasil salah bab
Pasang: salin berkas dari zip ke path yang sama, timpa, lalu build (`./gradlew assembleDebug`). Tidak ada berkas baru, migrasi, atau perubahan data. Server ai-proxy v62 sebaiknya sudah terpasang (anggaran Mind Map 60 detik), tetapi aplikasi ini tetap jalan dengan versi server sebelumnya.
Titik rawan kompilasi: `import kotlinx.coroutines.delay` dan `LaunchedEffect` di `TabMindMap.kt`; perbandingan `chapterId() == ch.id` di `MindMapController.kt` (String? dengan String).
Tes di HP:
1. Buka bab yang sudah punya ringkasan dan belum punya mind map, ketuk "Buat dengan AI". Keterangan di bawah tombol harus berubah menjadi "AI sedang menyusun mind map, harap tunggu beberapa saat…"; bila lebih dari 20 detik berganti menjadi pesan "Masih disusun…". Setelah selesai keterangan kembali ke teks semula dan peta muncul.
2. Ketuk "Buat dengan AI", lalu segera pindah ke bab lain (bab B). Bab B tidak boleh berubah menjadi peta bab A. Kembali ke bab A setelah beberapa saat: petanya sudah ada.
3. Matikan internet lalu ketuk "Buat dengan AI": pesan galat merah tampil seperti biasa di bab itu.
4. Ketuk "Lengkapi dengan AI" pada peta yang ada: perilaku seperti sebelumnya.
Catatan: bila aplikasi dimatikan paksa sistem (mis. penghemat baterai HP) saat AI bekerja, hasilnya hilang dan harus diulang; v2.2.140 tidak mengubah itu.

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

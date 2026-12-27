# Panduan: Catatan panjang dan AI

Urutan pasang dan daftar tes v2.2.140 sampai v2.2.149. Kembali ke [versi terbaru dan daftar kategori](../PANDUAN_PASANG_DAN_TES.md).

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

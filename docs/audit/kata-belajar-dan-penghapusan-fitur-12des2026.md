# Audit kata "belajar" dan dampak menghapus flashcard dan catatan (12 Desember 2026)

Permintaan William (12 Des): RKR tidak lagi dikenal sebagai aplikasi "belajar"; Diskusi dan Ringkasan bukan fitur belajar; ia mempertimbangkan menghapus **flashcard** dan **catatan**; kata "belajar" di sisanya diaudit dan diamankan.

Metode: pencarian teks di seluruh repo (kode, resource, tes, halaman web, dokumen), pembacaan kode fitur terkait, dan hitungan agregat (tanpa isi) di Supabase. Tidak ada yang dijalankan di HP atau di Gradle; semua perubahan teks berstatus BELUM DIKONFIRMASI BUILD (v2.2.126).

## 1. Sebaran kata "belajar" dan sejenisnya

| Area | Temuan | Tindakan di v2.2.126 |
|---|---|---|
| Teks aplikasi yang terlihat pengguna | 21 tempat: layar Akun (hero, lembar email, subjudul grup, dialog hapus akun), "Progres Belajar", notifikasi "Belum belajar hari ini", PDF "Laporan Belajar", Pengaturan (data, mode gelap), teks bantuan dan contoh isian ruang kerja/bab/jadwal, contoh URL "elearning.kampus.ac.id" | Diganti sebutan netral |
| Terjemahan (`Strings.kt`) | Indonesia, Inggris ("study feature"), Arab ("ميزات الدراسة") | Diganti ketiganya |
| Halaman web publik | `index.html` ("materi belajar"), `privasi.html` (3 tempat, termasuk bahasa Inggris "study content") | Diganti |
| README | Judul "AI Study Companion", "seorang pelajar", "Fitur belajar inti" | Diganti |
| Bahan rilis | `PLAY_DATA_SAFETY.md` ("isi belajar"); `VERIFIKASI_OAUTH_GOOGLE.md` (teks formulir Google: "study-planning app") | Diganti; teks formulir Google kini "workspace app for notes, materials, and tasks" |
| Bukan penamaan, dibiarkan | "Studi Kasus" (kategori mind map dan prompt AI), `aistudio.google.com` (alamat Google AI Studio), kata "pembelajaran" di tes pencarian | Tidak diubah |
| Riwayat, dibiarkan | `CHANGELOG.md` lama, `docs/riwayat/`, `docs/audit/` lama | Arsip tidak ditulis ulang |

Catatan konsistensi: teks formulir verifikasi Google, kebijakan privasi, deskripsi di GitHub Pages, dan teks di aplikasi kini seragam menyebut ruang kerja. Bila nanti ada deskripsi Play Store, pakai sebutan yang sama.

## 2. Nama "AIStudyCompanion"

- **Kabar baik:** `applicationId` dan `namespace` adalah `com.ruangkerja.companion`. Tidak ada kata "study" di nama paket Android, jadi tidak ada yang perlu diubah di sana, dan login Google, deep link, serta data lokal aman.
- **`app_name`** di `res/values/strings.xml` bernilai "AIStudyCompanion" tetapi tidak dipakai (label peluncur di `AndroidManifest.xml` sudah "Ruang Kerja Ringkas"). Diubah ke "Ruang Kerja Ringkas" di v2.2.126.
- **Yang masih memuat "AIStudyCompanion":** nama repositori GitHub (dan karena itu alamat GitHub Pages `s-muhardika.github.io/AIStudyCompanion/`), `rootProject.name` di `settings.gradle`, nama tema `Theme.AIStudyCompanion`, dan judul lama di arsip dokumen.
- **Bila repositori diganti namanya** (GitHub web: Settings > Repository name), alamat Pages berubah dan tidak dialihkan otomatis. Empat tempat harus diperbarui bersamaan: `LegalLinks.BASE` (aplikasi), Site URL di Supabase (Authentication > URL Configuration), Privacy Policy URL dan User Data Deletion di aplikasi Meta, dan layar persetujuan Google (belum diajukan, jadi belum ada yang rusak). Waktu termurah untuk melakukannya adalah sekarang, sebelum rilis publik. `rootProject.name` dan nama tema bisa diubah tanpa efek ke pengguna. Keputusan William.

## 3. Dampak menghapus **catatan**

Ukuran: kecil. Tab Catatan adalah satu kolom teks biasa per bab (`TabCatatan.kt`, 36 baris); penyunting kaya (`NotebookEditor`) milik tab Materi, bukan Catatan.

- Kode yang tersentuh: `TabCatatan.kt`, entri tab di `ChapterDetailScreen.kt`, `ChapterDetailController.saveNotes`, dua lencana "Catatan" di `WorkspaceDetailScreen.kt`, penghitung `hasNotes` di `AktivitasScreen.kt`, `RkrIcon.ContentCatatan`, teks di Pengaturan dan dokumen privasi.
- Data: field `Chapter.notes` ikut sinkron ke kolom `chapters.notes`. Menghapus tab tidak harus menghapus field; field boleh dibiarkan kosong tanpa migrasi, dan berkas lama tetap terbaca.
- Data nyata di Supabase: **3 dari 44 bab** berisi catatan (total 6.129 karakter, satu akun, yaitu akun William). Lencana "Catatan" di daftar bab menunjukkan bab mana.
- Risiko: bila tab dihapus tetapi field dibiarkan, isi 3 catatan itu tidak bisa dilihat lagi dari aplikasi (masih ada di ekspor JSON dan di cloud). Pindahkan dulu isinya ke Materi, atau putuskan menerima kehilangan akses itu.
- Tab Ringkasan, yang berisi hasil AI, tidak terpengaruh (15 bab berisi ringkasan).

## 4. Dampak menghapus **flashcard**

Ukuran: besar. Sekitar 34 berkas kode menyebutnya, ditambah tes dan aset.

- UI: `TabFlashcard.kt`, entri tab, `RkrIllustration`/`RkrContentPreview`, ikon `ic_content_flashcard`, ilustrasi `es_09_empty_flashcard`.
- Logika: `FlashcardController` (+ `FlashcardControllerTest`, 36 baris tes), `FlashcardStore`/`LocalStorage` (`flashcards.json` dan `_flashcardMap`), peran AI `AiFlashcardGenerator`, `AiPrompts.flashcards`, rute `flashcards` di `AiEngine`.
- Sinkron: `FlashcardSyncStep` di `SyncSteps.kt`, `RemoteFlashcardSet` di `SyncModels.kt`, `flashcardSetUpdatedAt` di `SyncMeta`, `touchFlashcardSet`. Bagian tes: `SyncStepsTest`, `WriteFailureTest`.
- Ekspor: bundel ekspor satu ruang kerja dan satu bab memuat flashcard; PDF laporan menghitungnya. JSON memakai `ignoreUnknownKeys = true`, jadi cadangan lama yang berisi flashcard tetap bisa dipulihkan (kartunya diabaikan) dan `sync_meta.json` lama tetap terbaca bila field-nya dihapus.
- Tes aset: `RkrAssetResourcesTest` mengunci jumlah ikon (99), ilustrasi (13), dan pratinjau (9). Menghapus aset berarti tes itu ikut diubah; atau aset dibiarkan tidak terpakai (sudah ada 8 ikon yang demikian).
- Server: tabel `flashcard_sets` (RLS aktif) dan rute `flashcards` di `ai-proxy` boleh dibiarkan; keduanya tidak berbahaya bila aplikasi berhenti memakainya. Menghapus tabel tidak bisa dibatalkan, jadi baru dilakukan sesudah data dipastikan tidak diperlukan.
- Data nyata: **8 set kartu, 50 kartu**, satu akun (William).
- Dokumen yang menyebut flashcard dan harus ikut diperbarui: `privasi.html`, `PLAY_DATA_SAFETY.md`, `index.html`, README.

Usulan urutan bila diputuskan: satu versi khusus (misalnya v2.2.127) yang menghapus UI, controller, rute AI, langkah sinkron, dan tesnya, membiarkan tabel server dan berkas lokal lama tanpa disentuh, lalu versi lanjutan bila perlu untuk membersihkan sisa.

## 5. Fitur lain yang bernuansa belajar (keputusan William)

- **Progres** (cincin, runtun hari, pengingat harian): kini bernama netral, tetapi konsepnya "konsistensi membuka bab" (`last_active_date`, `markStudiedToday`). Pertahankan sebagai ukuran aktivitas, atau hapus bersama pengingat harian.
- **Kartu "Lanjutkan"** dan **Aktivitas**: netral, tidak perlu diubah.
- Menu dan nama kode internal (`markStudiedToday`, `Str.*`) tidak terlihat pengguna dan dibiarkan.

## 6. Keputusan yang menunggu William

1. Hapus flashcard? (dampak di bagian 4)
2. Hapus tab Catatan? Bila ya, apakah 3 catatan dipindahkan dulu ke Materi? (bagian 3)
3. Ganti nama repositori GitHub sekarang? (bagian 2)
4. Pertahankan atau hapus Progres dan pengingat harian? (bagian 5)

## Keputusan pemilik proyek (12 Desember 2026)
1. Flashcard: tidak dihapus.
2. Catatan: dihapus tanpa memindahkan isinya (v2.2.127, K-50). Bidang `notes` tetap ada di data dan sinkron, tetapi tidak tampil.
3. Nama repositori: diganti. Nama yang diasumsikan `RuangKerjaRingkas`; URL di kode dan dokumen sudah disesuaikan di v2.2.127, urutan pergantian di `docs/PANDUAN_PASANG_DAN_TES.md`.
4. Progres dan pengingat harian: menunggu jawaban.

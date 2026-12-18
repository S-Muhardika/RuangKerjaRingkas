# Audit SOLID — 14 Desember 2026 (v2.2.130)

Audit baca-saja terhadap kode sumber v2.2.130. Tidak ada kode yang diubah oleh audit ini. Tidak ada yang di-compile atau dijalankan (BELUM DIUJI); semua angka berasal dari membaca dan menghitung berkas.

## 1. Ringkasan
- Tidak ada temuan TINGGI atau SEDANG. Struktur yang dibangun sejak 21 Nov (controller per domain, antarmuka peran, `CrudStore`, lapisan data berlapis) masih utuh.
- Kode yang ditambahkan sejak audit SOLID terakhir (login baru, laporan galat, pil navigasi, kapitalisasi, jalur embedding) mengikuti pola yang sama. Ada enam catatan RENDAH, semuanya opsional.
- Ukuran: 167 berkas Kotlin utama (25.484 baris) dan 28 berkas tes.

## 2. Cakupan
| Bagian | Cara |
|---|---|
| `AuthSession.kt`, `SupabaseAuthSession.kt`, `EmbeddingRoute.kt`, `AiRoles.kt` (potongan), pemanggil embedding | dibaca |
| `AppViewModel.kt` (620 baris) | hanya strukturnya: daftar controller dan jumlah fungsi; tidak dibaca baris demi baris sesi ini (dibaca penuh pada audit 29 Nov) |
| `StartupDiagnostics.kt`, `LoginController.kt`, `SyncManager.kt` | dibaca sebagian dan di-grep |
| Berkas UI | hanya dihitung ukurannya dan di-grep pola; tidak dibaca |
| Edge Function dan SQL | di luar cakupan audit ini |

## 3. Temuan per prinsip

### S — Tanggung jawab tunggal
- `AppViewModel` 620 baris dengan 107 fungsi; 91 di antaranya adalah delegasi satu baris ke controller. Perannya kini fasad, bukan tempat logika. **INFORMATIF.**
- `StartupDiagnostics` (153 baris) memegang beberapa peran sekaligus: memasang penangkap galat, mengawasi startup yang macet, menyusun laporan, dan menjalankan pengiriman. Bagian-bagian di bawahnya sudah dipisah dan punya tes (`CrashReport`, `CrashReportStore`, `CrashReportUploader`), jadi yang tersisa hanya perekat. **RENDAH.**
- Berkas UI terbesar: `WorkspaceListScreen` 583, `JadwalScreen` 497, `CommonComponents` 488 (banyak komponen kecil dalam satu berkas), `WorkspaceDetailScreen` 462. Tidak ada yang melewati 600 baris. **INFORMATIF.**

### O — Terbuka untuk perluasan
- `LocalStorage` (485 baris) sudah memakai `CrudStore`; menambah entitas tidak mengubah kelas lama (K dari 5 Des).
- `AiEngine` memilih layanan penyedia dengan `when` pada `AiProvider` (baris 155–156 dan seterusnya), dan `embeddingRoute` juga `when` pada `AiProvider`. Menambah penyedia baru berarti mengedit kedua tempat itu. Jumlah penyedia kecil dan tetap, jadi wajar. **RENDAH.**

### L — Substitusi Liskov
- Sejak v2.2.130 `AiEmbedder.embed` boleh mengembalikan daftar kosong bila embedding tidak tersedia (kunci sendiri non-Gemini). Kontraknya kini tertulis di KDoc. Pemanggil (`MaterialController.reindexMaterial`, `DiskusiController.buildRagContext`) sudah menangani ketidakcocokan jumlah vektor dan hasil kosong, jadi perilaku pengganti aman. **INFORMATIF.** Pemanggil itu belum punya tes unit untuk kasus daftar kosong (BELUM DIUJI).

### I — Segregasi antarmuka
- `AuthSession` punya 8 anggota. Pemakainya: `AiProxyClient` hanya `currentUser`; `SyncManager` dua (`currentUser`, `signOut`); `AccountSyncController` tiga (`currentUser`, `signInWithGoogle`, `signOut`); `LoginController` lima (aksi email dan sosial). `AiEngine` menerima `AuthSession` tetapi tidak memanggil anggotanya langsung (hanya meneruskannya). Memecahnya menjadi peran "keadaan" dan "aksi masuk" akan menyempitkan tiap pemakai. Ini butir opsional dari audit 30 Nov dan masih terbuka. **RENDAH.**
- `AiRoles.kt` (delapan antarmuka kecil) dan `RepositoryRoles.kt` (sepuluh peran data) tetap rapi. **INFORMATIF.**

### D — Inversi dependensi
- Controller menerima antarmuka lewat konstruktor; `AppViewModel` merakitnya dari `AppContainer`. `SupabaseAuthManager` (singleton `object`) disembunyikan di belakang `SupabaseAuthSession`. Baik.
- `StartupDiagnostics` memakai langsung `CrashReportUploader`, `CrashReportStore`, `DiagnosticsPrefs`, dan `BuildConfig`. Ia berperan sebagai titik rakit di sisi Android, jadi dapat diterima, tetapi tidak bisa diuji unit sendiri. **RENDAH.**
- Singleton statis tanpa antarmuka: `GoogleCalendarService`, `DeviceCalendarService`, `NotificationHelper`, `ReportPdfBuilder`, `OcrHelper`, `PdfTextExtractor`. Sudah diketahui dan diterima pada audit sebelumnya karena tiap-tiapnya berada di tepi Android. **INFORMATIF.**

### Keadaan global yang bisa berubah
- `JadwalLaunchRequest.openTasksTab` (`var` di dalam `object`, JadwalScreen.kt).
- `draftBlockIdSeq` (`var` tingkat berkas di `DraftText.kt`); penghitung ini tidak aman bila diakses dari beberapa thread, dan itu belum kuperiksa pemakaiannya. **RENDAH.**
- `AuthLinkEvents` dan `RecoveryRequest` (`AuthInput.kt`); dipakai untuk meneruskan peristiwa dari `AuthCallbackActivity` ke UI.
- `StartupDiagnostics` memakai tiga penanda `@Volatile`.
Butir "kurangi keadaan global" dari 30 Nov masih terbuka. **RENDAH.**

## 4. Hal yang diperiksa dan tidak bermasalah
- Tidak ada konstruksi konkret (`LocalStorage`, `AppRepository`, `AiEngine`, klien jaringan) di dalam `AppViewModel`.
- Pil navigasi dan `TextCaps` berdiri sendiri dan tidak menambah dependensi silang.
- Perubahan v2.2.130 ke `AppInput` hanya menambah parameter berstandar bawaan; pemanggil lama tidak perlu diubah.

## 5. Yang belum diuji
Kompilasi dan seluruh tes (termasuk `EmbeddingRouteTest`); perilaku di perangkat; thread-safety `draftBlockIdSeq`; alur pemanggil embedding untuk hasil kosong pada kasus kunci sendiri non-Gemini.

## 6. Rekomendasi (semua opsional, urut manfaat)
1. Pecah `AuthSession` menjadi peran keadaan (`currentUser`, `signOut`) dan peran aksi masuk; sesuaikan `AiProxyClient`, `SyncManager`, dan dua controller.
2. Pindahkan `draftBlockIdSeq` dan `JadwalLaunchRequest` ke state yang dipegang pemiliknya.
3. Pisahkan perakitan di `StartupDiagnostics` dari logika keputusan agar bagian keputusan bisa diuji.
4. Tambah tes unit untuk `reindexMaterial` dan `buildRagContext` dengan `AiEmbedder` palsu yang mengembalikan daftar kosong.

Tidak ada yang mendesak. Disarankan menunda sampai setelah rilis pertama.

## 7. Cara mengulang
Hitung baris dengan `find ... -name '*.kt' | xargs wc -l`, daftar antarmuka dengan `grep -rn "interface "`, pemakai `AuthSession` dengan `grep -rn "auth\\.\\(currentUser\\|signIn...\\)"`, dan singleton dengan `grep -rn "^object "`.

# Audit Keamanan Menyeluruh (v2.2.121)

Tanggal: 9 sampai 10 Desember 2026. Audit dari nol terhadap source yang dilampirkan William (versionCode 108, versionName 2.2.121), ditambah pembacaan langsung server Supabase (baca-saja) dan cek advisory dependensi. Laporan lama (audit pra-rilis 8 Des) hanya dipakai sebagai pembanding.

## 1. Ringkasan status
- Aplikasi: Android Kotlin + Compose, penyimpanan JSON lokal, Supabase (Auth, Postgrest, RLS), edge function `ai-proxy` v58 (verify_jwt aktif, tidak berubah sejak 29 Nov).
- Tidak ada temuan KRITIS. Ada 2 temuan TINGGI (satu di server, satu di impor cadangan), dan beberapa SEDANG yang berkaitan dengan integritas data dan kesesuaian klaim privasi.
- Server: RLS, hak eksekusi fungsi, dan gerbang autentikasi `ai-proxy` terkonfirmasi benar.
- Login klien: PKCE benar. Satu kelemahan konfigurasi tercatat (Skip Nonce Check, lihat A-1).

## 2. Cakupan dan metode
| Bagian | Cara | Pembaca |
|---|---|---|
| `auth/*`, `LoginController`, manifes, `backup_rules.xml`, `data_extraction_rules.xml` | dibaca penuh | penulis laporan |
| `data/*` (18 berkas), `ExportController`, `BoundedRead`, `AccountSyncController` | dibaca penuh | agen 1 |
| `network/*` (15 berkas), `AppContainer`, `SettingsAiGroups`, `StartupDiagnostics`, sebagian controller | dibaca penuh | agen 2 |
| `ai-proxy` v58 | 25 dari 26 berkas dibaca penuh (2519 baris); 3 berkas tipe tidak dikembalikan tool | agen 3 |
| Skema dan hak server | kueri SELECT baca-saja pada metadata | penulis laporan dan agen 3 |
| `ui/*` (56 berkas, sekitar 11.500 baris), `editor/*`, `report/*`, `ocr/*`, `notification/*` | hanya grep pola (PendingIntent, WebView, TrustManager, log, FileProvider, alarm) | penulis laporan |
| Isi tes unit | tidak dibaca (hanya dihitung: 20 berkas, 136 `@Test`) | - |

Keputusan cakupan: berkas layar UI tidak dibaca baris demi baris (sesuai skill); itu keputusan cakupan, bukan kelalaian.

Tingkat keyakinan: temuan yang DIVERIFIKASI ULANG penulis laporan langsung ke kode atau server: D-01, D-03, D-04 (mekanisme), D-06, D-07, N-1, B-1 (statis), A-1. Temuan lain berasal dari pembacaan satu agen dan belum diperiksa silang. Verifikasi oleh agen terpisah yang belum melihat pekerjaan ini tidak dilakukan (batas pemakaian sesi).

## 3. Perintah dan tools
- `gradle --offline testDebugUnitTest`: GAGAL (dependensi tidak dapat diunduh dan Android SDK tidak ada di sandbox). Satu percobaan, tidak diulang.
- OSV-Scanner, Gitleaks, Semgrep, MobSF: TIDAK dijalankan (jaringan sandbox untuk instalasi paket mati). Diganti grep manual dan pengecekan advisory lewat halaman publik.
- Kueri SQL baca-saja ke proyek `idjzudpdbhmrwyxrjqec`: identitas auth (hanya jumlah), RLS, hak fungsi, pemicu, definisi `delete_my_account` dan `handle_new_auth_user`, advisor keamanan.

## 4. Hasil build dan tes
BELUM DIUJI. Build debug v2.2.119 sampai v2.2.121 dikonfirmasi sukses oleh William, tetapi `./gradlew test` belum pernah dilaporkan. Tidak ada tes untuk `wipeAllLocalData` maupun `restoreFromFile` (grep pada `app/src/test`).

## 5. Temuan keandalan data dan sinkronisasi
| ID | Tingkat | Lokasi | Temuan dan skenario | Saran |
|---|---|---|---|---|
| D-03 | TINGGI | `viewmodel/ExportController.kt:94-95`; `data/db/CrudStore.kt:35-37` (`append` tanpa cek id) | Restore memanggil `insertMaterial` dan `insertTask`, yang hanya menambahkan ke daftar tanpa memeriksa id. Komentar di `ExportController.kt:74` menyebut "upsert by id", padahal tidak. Skenario: pengguna memulihkan zip miliknya di HP yang masih memuat sebagian data yang sama; setiap materi dan tugas muncul ganda dengan id sama. Batch upsert sinkron lalu memuat id kembar, yang ditolak PostgreSQL ("cannot affect row a second time"; bagian server ini DUGAAN, tidak diuji). | Pakai upsert per id (`updateMaterial`) atau hapus duplikat sebelum menulis. Tambah tes restore dua kali. |
| D-01 | SEDANG | `data/db/LocalStorage.kt:460-477` | `wipeAllLocalData` mengosongkan 10 store tetapi tidak `suggestionsStore` (dibuat di baris 118). Skenario: akun A punya saran draf (menyimpan judul dan isi draf), pengguna pindah ke akun B di HP yang sama; saran akun A tampil di Notification Center akun B. | Tambah `suggestionsStore.clear()` dan tes bahwa semua store kosong setelah wipe. |
| D-07 | SEDANG | `data/sync/SyncMetaStore.kt:39-44` | `sync_meta.json` ditulis langsung (`writeText`), dan gagal baca menghasilkan `SyncMeta()` kosong secara diam-diam. File terpotong membuat `syncedAccountId` null sehingga pengaman akun-berbeda mati; sinkron berikutnya dengan akun lain dapat mendorong seluruh data lokal ke akun itu. | Tulis atomik (tmp lalu rename), karantina file rusak, laporkan kegagalan. |
| D-06 | SEDANG | `data/sync/SyncManager.kt:57, 93-98` | Akhir sinkron menetapkan `tombstones = emptyList()` dari snapshot di awal. Penghapusan yang dicatat saat sinkron berjalan ikut terhapus tanpa terkirim; baris tetap hidup di server dan muncul lagi di perangkat lain. | Buang hanya tombstone yang ada di snapshot. |
| D-04 | SEDANG | `data/sync/SyncSteps.kt:64, 69` + pemicu `rkr_enforce_lww` | `updated_at` diisi jam perangkat (pemicu server hanya membandingkan, tidak memberi stempel waktu), dan pull memakai `updated_at > watermark` dengan watermark dari jam lokal. Skenario: HP B mengedit offline 10:00; HP A sinkron 10:30; HP B sinkron 11:00 dan mengirim baris bertanda 10:00; HP A tidak pernah menarik baris itu. Tidak ada data hilang, tetapi perangkat menyimpang. Perlu dua perangkat. | Cursor berbasis stempel server, atau tarik mundur beberapa menit sebagai tumpang tindih. |
| D-02 | SEDANG | `data/AppRepository.kt:318-341` | Cadangan sebelum ganti akun hanya memuat 6 jenis data; komentar menyebut "SEMUA". Jadwal, Diskusi, chunk, dan saran hilang permanen setelah wipe. | Lengkapi bundel atau koreksi komentar. |
| D-08 | SEDANG | `data/sync/SyncSteps.kt:70-72` | Pull menimpa data lokal tanpa membandingkan `updatedAt`. Versi server lama dapat menimpa ketikan terbaru saat autosave berjalan (dampak DUGAAN). | Terapkan hanya bila `remote.updatedAt >= local.updatedAt`. |
| D-09 | SEDANG | `viewmodel/ExportController.kt:259-281` | Restore tidak membuat cadangan sebelum menimpa, tidak transaksional, dan hasil tulis tidak diperiksa. | Cadangkan dulu, validasi referensi, periksa hasil. |
| D-10 | SEDANG | `util/BoundedRead.kt:15`; `ExportController.kt:86` | Batas 64 MB hanya pada entri `data.json`; 64 MB JSON menjadi byte, string, lalu objek, sehingga puncak memori bisa beberapa ratus MB. `OutOfMemoryError` bukan `Exception`, jadi lolos dari `catch` (DUGAAN, tidak diuji). Klaim "S-4 tertutup" di v2.2.121 hanya sebagian. | Turunkan batas ke 16-32 MB, batasi jumlah entri, tangkap OOM. |
| D-05 | SEDANG (DUGAAN) | `data/sync/SyncSteps.kt:69` | Pull tanpa urutan dan paginasi. Bila batas baris API 1000 (bawaan Supabase; tidak terlihat dari database, BELUM DIUJI), pull penuh dari watermark 0 hanya mengambil sebagian lalu watermark tetap maju. | Paginasi dengan `order` dan `range`. |
| D-11 | SEDANG | `data/db/JsonFileStore.kt:79-112` | Satu rekaman gagal didekode membuat seluruh berkas dikarantina dan daftar tampak kosong, tanpa pemberitahuan. | Dekode per elemen dan beri tahu pengguna. |
| D-12, D-13 | RENDAH | `CrudStore.kt:186-189`; `SyncManager.kt:62` | `clear()` mengabaikan hasil tulis; pengaman akun baru aktif setelah sinkron pertama sukses. | Periksa hasil wipe; catat akun saat login. |
| D-14 | RENDAH | `network/AiSettingsStore.kt` | Kunci BYOK dan Jina disimpan plaintext di `app_prefs` (dikecualikan dari backup). | Pertimbangkan Keystore. |
| D-15, D-16 | RENDAH, INFORMATIF | `AppRepository.kt`, `JsonFileStore.kt` | Data yatim kecil di jalur remote; tanpa fsync. | Rapikan bertahap. |

## 6. Temuan keamanan klien
| ID | Tingkat | Lokasi | Temuan | Saran |
|---|---|---|---|---|
| A-1 | SEDANG | `auth/SupabaseAuthManager.kt` (header file, catatan no. 5 dan pemanggilan `setNonce`) | Nonce mentah dikirim ke Google dan ke Supabase. Menurut dokumentasi Supabase, ke Google harus dikirim hash SHA-256 (hex), ke Supabase nonce mentah. Akibatnya muncul "Nonces mismatch" dan solusinya menyalakan Skip Nonce Check di dashboard. Dengan opsi itu aktif, token ID Google yang bocor dapat dipakai ulang (cakupan sempit: token harus untuk Web Client ID aplikasi). Status dashboard BELUM DIVERIFIKASI. | Hash nonce untuk Google, uji di HP, baru matikan opsi. |
| A-2 | RENDAH | `SupabaseAuthManager.handleDeepLink` | Jendela 55 menit setelah permintaan atur ulang membuat login sosial apa pun dianggap tautan atur ulang (dialog kata sandi baru muncul salah sasaran). Tidak berbahaya. | Perketat. |
| A-3 | RENDAH | `res/xml/backup_rules.xml`, `data_extraction_rules.xml` | Lokasi penyimpanan sesi Supabase belum diverifikasi (S-1); kemungkinan plaintext di `com.ruangkerja.companion_preferences.xml` (sudah dikecualikan dari backup). | Cek `shared_prefs/` di HP. |
| A-4 | INFORMATIF | `auth/AuthSession.kt:15` | `AuthUser` adalah data class berisi JWT; tidak ada log yang mencetaknya, tetapi `toString` akan membocorkan bila suatu saat dicetak. | Samarkan di `toString`. |
| N-1 | SEDANG | `network/AiEngine.kt:256-259`; `viewmodel/MaterialController.kt:63-67` | `embed()` jatuh ke `ai-proxy` dengan JWT sesi bila BYOK aktif dengan penyedia selain Gemini. Skenario: pengguna login mengisi kunci Groq; setiap materi yang disimpan dipotong dan dikirim ke `ai-proxy` lalu Gemini bawaan, tanpa aksi AI dari pengguna. Melanggar prinsip BYOK independen dan memakai kuota bersama. | Jangan memanggil proxy bila BYOK non-Gemini aktif; nonaktifkan RAG atau pakai embedding penyedia itu. |
| N-9 | SEDANG | `AndroidManifest.xml` (`allowBackup=true`), `res/xml/*` | Aturan hanya mengecualikan domain `sharedpref`; berkas JSON di `filesDir` (materi, chat, tugas, `sync_meta.json`) ikut Auto Backup ke Google Drive. Dokumen Data Safety menyebut data lokal "tidak pernah meninggalkan perangkat". | Putuskan sikap (kecualikan domain `file`, atau jelaskan di dokumen). Selaraskan klaim. |
| N-2 | RENDAH | `SettingsAiGroups.kt:206-217`; `AiEngine.kt:212, 256-259` | Saklar "Fitur Lanjutan" aktif dengan kunci kosong diam-diam memakai `ai-proxy`. | Tampilkan galat konfigurasi. |
| N-3 | RENDAH | `network/JinaExtractor.kt:56-91` | URL impor tanpa validasi skema/host; respons dibaca tanpa batas ukuran. URL internal atau bertoken diteruskan ke pihak ketiga. | Validasi, batasi ukuran dan jumlah potongan. |
| N-4 | RENDAH | `network/GeminiDirectBackend.kt:264, 346` | Kunci Gemini BYOK dikirim sebagai parameter `?key=`. | Pakai header `x-goog-api-key`. |
| N-5 | RENDAH | `StartupDiagnostics.kt:50-98` | Galat tak tertangani menulis stack trace ke folder Downloads publik (`rkr-diagnostik-*.txt`). | Tulis ke penyimpanan privat atau buang di rilis. |
| N-6 | RENDAH | `DiskusiController.kt:238, 283` | Pesan galat server mentah ditampilkan dan disimpan di riwayat. | Potong panjangnya. |
| N-7, N-8 | INFORMATIF | `network/HttpClients.kt`, `AiProxyClient.kt` | Klien mengikuti redirect https ke http (cleartext tetap diblokir OS); `execute()` tidak ikut dibatalkan; klien kalender dan web tanpa `callTimeout`. | Perketat. |

## 7. Temuan backend (`ai-proxy` v58 dan database)
| ID | Tingkat | Lokasi | Temuan | Saran |
|---|---|---|---|---|
| B-1 | TINGGI (statis; propagasi `cancel` BELUM DIUJI) | `streaming/handler.ts:123-126, 188-196, 239-242` | Pembatalan klien menandai `cancelled`, lalu `refundAccountUsage` dipanggil dan `trackUsage` tidak. Skenario: akun login mengirim `stream:true`, membaca isi yang diinginkan, lalu memutus koneksi sebelum event `done`; kuota akun dikembalikan dan anggaran penyedia tidak naik. Skrip dapat mengulang tanpa batas sehingga batas 60/hari dan anggaran harian tidak berlaku; kunci gratis bersama habis dan pengguna lain kena 429. | Tagih setelah delta pertama dikirim; refund hanya bila belum ada delta. Batasi konkurensi per akun. |
| B-2 | SEDANG | `index.ts:33-41, 163-165` | Tidak ada batas jumlah pesan, panjang pesan atau `system`, ukuran `texts`, ataupun body. Anggaran menghitung permintaan, bukan token. | Validasi skema dan tolak 413 sebelum menaikkan kuota. |
| B-3 | SEDANG | `index.ts:69, 130, 227`; `usage.ts:13-24, 94-105` | `deviceId` dari klien sehingga batas perangkat mudah dilewati; cek anggaran tidak atomik dan fail-open saat galat database. Dibatasi batas akun yang atomik. | Reservasi anggaran atomik via RPC. |
| B-4 | RENDAH | `index.ts:33-48` | Body di-parse dan dicatat ke log sebelum autentikasi (kunci anon publik lolos gerbang). | Autentikasi dulu, potong nilai log. |
| B-5 | RENDAH | `index.ts:228, 256-259` | Pesan galat penyedia dan nama variabel (bukan nilainya) dikembalikan ke klien. | Pesan generik plus trace id. |
| B-6 | RENDAH | `index.ts:60-63`; `usage.ts:107-158` | Aksi `stats` memberi akun mana pun status konfigurasi dan penggunaan global. | Batasi ke data akun sendiri. |
| B-7, B-8 | RENDAH | `index.ts:146-150`; `auth/supabase-admin.ts:1` | `feature` tanpa pengecekan own-property (hanya merugikan kuota sendiri); `supabase-js` belum di-pin versinya. | Pakai `Object.hasOwn`; pin versi. |
| B-9 | INFORMATIF | `gemini.ts:197`; `openai-compatible.ts:238` | `break modelLoop` tanpa syarat membuat model cadangan menjadi kode mati. | Konfirmasi disengaja. |

## 8. Temuan dependensi
Metode: pengecekan manual lewat halaman advisory publik (bukan pemindai otomatis), dan itu BUKAN pengganti penuh OSV-Scanner.
- `okhttp 4.12.0`: tidak ada kerentanan yang diketahui memengaruhi versi ini; versi stabil terbaru yang tercatat 5.5.1.
- `ktor-client-okhttp 3.0.3` (dideklarasikan eksplisit di `app/build.gradle`): versi lama. Advisory yang ditemukan tidak dapat dijangkau aplikasi: CVE-2026-68762 (DoS dekompresi WebSocket, sebelum 3.4.1; WebSocket tidak dipakai), CVE-2026-142044 (autentikasi LDAP, sisi server), CVE-2026-142043 (servlet web resources, sisi server), request smuggling `ktor-client-cio` (mesin CIO tidak dipakai). Rekomendasi tetap memperbarui; cek versi yang benar-benar terpilih lewat `./gradlew :app:dependencies`.
- `supabase-kt 3.6.0`, `kotlinx-serialization 1.7.3`, `kotlinx-coroutines 1.9.0`, `play-services-auth 21.2.0`, `credentials 1.6.0`, `googleid 1.1.1`, `ML Kit text-recognition 16.0.1`, `compose-bom 2026.03.00`, `richeditor-compose 1.0.0-rc14`: tidak ada advisory yang ditemukan, tetapi status "terbaru" TIDAK diverifikasi. BELUM DIPERIKSA.

## 9. Temuan secret dan konfigurasi
- `local.properties` ada di `.gitignore` (aman untuk repo publik); memuat URL Supabase, kunci anon, dan Web Client ID (publik atau dilindungi RLS). Nilai tidak ditampilkan.
- Kunci penyedia AI hanya dari variabel lingkungan fungsi edge (nama saja yang tercatat).
- Rilis: `minifyEnabled false` (K-33) dan tidak ada `signingConfig` di `app/build.gradle`; APK rilis harus ditandatangani terpisah dengan kunci yang SHA-1-nya terdaftar untuk login Google.

## 10. Temuan database (SQL)
Tidak ada celah. Lihat bagian 13 untuk daftar yang dikonfirmasi.

## 11. Performa
Audit statis saja; temuan ringan (GlobalScope di `BootReceiver`, pembacaan file di main thread tidak ditemukan dari grep). Profiling runtime BELUM DIUJI.

## 12. Kesesuaian klaim privasi dan kode
Selaraskan `docs/PLAY_DATA_SAFETY.md` dan `docs/privasi.html` sebelum mengisi Play Console:
- M1: BYOK digambarkan "langsung ke penyedia", padahal embedding RAG untuk BYOK non-Gemini lewat `ai-proxy` (N-1).
- M2: auto-embedding seluruh materi berjalan otomatis setiap simpan, impor, atau edit, bukan hanya saat fitur AI dipakai.
- M3: dokumen Data Safety menyebut token Google Kalender "tersimpan di perangkat"; kode tidak menyimpannya (`privasi.html` benar).
- M4: "data lokal tidak pernah meninggalkan perangkat" tidak akurat karena Auto Backup (N-9).
- M5: berkas diagnostik crash di Downloads tidak disebut (N-5).
- M6: nama depan pengguna juga dikirim ke penyedia BYOK pada Diskusi.
- M7: impor URL mengirim isi halaman dan URL (termasuk yang bertoken) ke Jina.

## 13. Dikonfirmasi aman
- RLS aktif di semua tabel publik; kebijakan data pengguna memakai `auth.uid()`. Tabel `ai_usage_*` tanpa kebijakan (disengaja, hanya service role).
- Hanya `delete_my_account` dan `touch_profile_updated_at` yang dapat dieksekusi peran `authenticated`; `anon` tidak dapat mengeksekusi fungsi apa pun. `delete_my_account` hanya menghapus `auth.uid()` milik pemanggil. Pemicu profil aman (nama dipotong 80 karakter, foto wajib `https`).
- `ai-proxy`: JWT diverifikasi ke server Auth untuk semua aksi (gagal tertutup), `userId` hanya dari token, kuota akun atomik dan dicek sebelum memanggil penyedia, host dan model penyedia adalah konstanta server (tanpa SSRF), tidak ada log isi prompt atau token, tidak ada `eval` atau impor jarak jauh.
- Klien: PKCE aktif; hanya `AuthCallbackActivity` yang diekspor untuk login; semua `PendingIntent` memakai `FLAG_IMMUTABLE`; tidak ada WebView, TrustManager, HostnameVerifier, atau logging HTTP; tidak ada zip-slip (nama entri tidak pernah dipakai sebagai jalur tulis); FileProvider tidak diekspor dan hanya melayani cache; ekspor tidak memuat rahasia; jalur BYOK dan bawaan terpisah kecuali N-1; token Kalender tidak disimpan.
- Isi tabel auth saat audit: 4 pengguna; identitas google 4, discord 1; email dan facebook 0 (login email dan Facebook belum pernah dipakai, jadi belum teruji).

## 14. False positive atau terkoreksi
- "RPC dapat dipanggil anon", "stats tanpa autentikasi", "race pada kuota akun", "refund negatif": semuanya salah setelah ditelusuri.
- Zip-slip: tidak ada.
- Advisory Ktor dan okhttp di atas: tidak dapat dijangkau atau tidak memengaruhi versi yang dipakai.
- Klaim "S-4 tertutup" (v2.2.121): benar hanya untuk `data.json` (lihat D-10).

## 15. Belum diuji
Build dan tes unit; perilaku di perangkat (semua alur login, restore, sinkron dua perangkat); apakah `cancel()` benar-benar sampai ke fungsi edge saat klien memutus (inti B-1); batas baris API Supabase; pengaturan dashboard Auth (Skip Nonce Check, Confirm email, panjang kata sandi minimal, Redirect URL, signup dan anonymous sign-in); lokasi penyimpanan sesi Supabase; keberadaan dan jenis kunci penyedia (gratis atau berbayar); pemindai otomatis dependensi dan secret; lint.

## 16. Perbaikan yang diterapkan
Tidak ada. Sesi ini hanya audit.

## 17. Peta risiko dan langkah berikutnya
| Prioritas | Item | Alasan |
|---|---|---|
| 1 | D-03, D-01, D-07 | Perbaikan kecil di klien, risiko rendah, menutup duplikasi restore, kebocoran antar akun, dan pengaman akun. |
| 2 | A-1 | Hash nonce, uji di HP, lalu matikan Skip Nonce Check. |
| 3 | B-1, B-2 | Perubahan `ai-proxy` (butuh persetujuan sebelum deploy); menutup penyalahgunaan kuota bersama. |
| 4 | N-1, N-9 dan koreksi klaim M1-M7 | Wajib selaras sebelum Data Safety diisi. |
| 5 | D-04, D-06, D-08, D-05 | Integritas sinkron multi-perangkat. |
| 6 | Sisanya | RENDAH dan INFORMATIF. |

Cara mengulang: kueri baca-saja ke Supabase (`pg_policies`, `has_function_privilege`, `pg_trigger`, advisor keamanan), `grep` pola pada `app/src/main`, baca penuh `auth/`, `data/`, `network/`, dan source `ai-proxy`; lalu jalankan `./gradlew test` dan `./gradlew :app:dependencies` di AndroidIDE.

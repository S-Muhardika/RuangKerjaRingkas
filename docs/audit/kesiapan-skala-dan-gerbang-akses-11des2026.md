# Audit Kesiapan Skala dan Gerbang Akses (11 Desember 2026)

Cakupan: semua tempat yang membatasi siapa yang boleh masuk atau seberapa banyak pengguna yang dapat dilayani, yaitu dashboard Facebook (Meta), Google, Discord, paket dan kuota Supabase, kuota penyedia AI di `ai-proxy`, batas di kode klien, serta syarat distribusi. Tujuannya: tidak ada kejutan ketika pengguna bertambah dari 4 menjadi ratusan.

Metode: pembacaan baca-saja atas proyek Supabase `idjzudpdbhmrwyxrjqec` (paket, ukuran data, advisor, log), pembacaan source klien dan `ai-proxy`, dan pembacaan dokumentasi resmi (tautan di bagian Sumber). Pengaturan dashboard Google, Meta, dan sebagian dashboard Supabase tidak bisa dibaca dari sini; bagian itu ditandai **[cek]**. Tidak ada yang dijalankan di HP atau di build, jadi semua temuan kode berstatus BELUM DIUJI secara runtime.

## 1. Ringkasan

Kondisi sekarang aman untuk 4 pengguna. Saat pengguna bertambah, ada delapan titik yang akan menahan atau merusak pengalaman, diurutkan dari yang paling mendesak:

| No | Titik | Tingkat | Muncul saat | Pemilik tindakan |
|---|---|---|---|---|
| 1 | Sinkron tarik tanpa paginasi, hasil terpotong diam-diam | TINGGI | satu tabel pengguna melewati batas baris API (default Supabase 1000) | Claude (kode, v2.2.123) |
| 2 | Email bawaan Supabase hanya 2 per jam | TINGGI (bila login email dibuka) | pendaftar email ke-3 dalam satu jam | William (SMTP sendiri) |
| 3 | Facebook Login hanya untuk akun berperan | TINGGI (bila Facebook dibuka untuk umum) | pengguna pertama yang bukan William | William + Meta |
| 4 | Supabase Free: dijeda tanpa aktivitas 1 minggu, tanpa cadangan | SEDANG | lalu lintas rendah beberapa hari, atau data rusak | William (keputusan paket) |
| 5 | Anggaran AI bersama sekitar 2.100 request per hari | SEDANG | sekitar 36 akun memakai batas harian penuh, atau 100-200 akun aktif harian dengan pemakaian wajar (perkiraan kasar) | William + Claude |
| 6 | Batas per alamat IP pada Auth | SEDANG | banyak pengguna di satu jaringan (kampus, jaringan seluler yang berbagi IP) | William (dashboard) |
| 7 | Google: status layar persetujuan, verifikasi Kalender | SEDANG **[cek]** | pengguna publik, atau 7 hari setelah otorisasi Kalender | William (Google Cloud) |
| 8 | Play Store: 12 penguji selama 14 hari, tinjauan sekitar 7 hari | INFORMATIF | hanya bila memilih Play Store | William |

Hal yang sudah aman: Discord (tidak butuh persetujuan untuk `identify` dan `email`), kuota data Supabase (13 MB dari 500 MB), 50.000 MAU Auth, RLS dan hak fungsi (audit 10 Des), advisor performa hanya indeks belum terpakai.

## 2. Temuan kode

### S-1 (TINGGI) Sinkron tarik tidak memaginasi, dan watermark maju walau data terpotong
**Status: diperbaiki di v2.2.123 (paginasi 500 baris, urutan tetap; BELUM DIKONFIRMASI BUILD, K-47). Teks di bawah menggambarkan kondisi sebelum perbaikan.**

- Bukti: `data/sync/SyncSteps.kt` baris 69 dan 113 memakai `client.from(tableName).select { filter { gt("updated_at", watermark) } }.decodeList<R>()`. Tidak ada `order`, `range`, atau `limit`. `SyncManager.kt` baris 66-95 menetapkan watermark berikutnya = `syncStartedAt` (jam saat sinkron dimulai), bukan nilai terbesar dari baris yang benar-benar terambil.
- Skenario: pengguna dengan lebih dari batas baris API pada satu tabel (misalnya 1500 materi atau bab) memasang aplikasi di HP kedua. Watermark 0, server mengembalikan hanya baris pertama sampai batas, tanpa urutan yang terjamin. Sinkron dianggap sukses, watermark diset ke jam sekarang, dan sisa baris tidak pernah ditarik lagi. Pengguna melihat data tidak lengkap tanpa pesan galat, dan perubahan berikutnya hanya membawa baris yang berubah setelah itu.
- Batas baris: default Supabase untuk Data API adalah 1000 baris per permintaan (pengetahuan umum, halaman dokumen paginasi yang kucoba baca tidak memuat angkanya, dan pengaturan proyek ini tidak terbaca dari sini). **[cek]** Settings > API > Max rows.
- Ukuran: tabel `materials` saat ini 472 kB untuk 42 baris, sekitar 11 kB per baris. Seribu baris materi berarti sekitar 11 MB dalam satu respons; ini perkiraan, dan risiko waktu habis pada permintaan sebesar itu belum terukur.
- Perbaikan yang disarankan (kecil, bisa diuji unit): tarik per halaman 500 baris dengan `order("updated_at").order("id")` dan `range(from, to)` sampai halaman terakhir lebih kecil dari ukuran halaman; watermark hanya maju bila SEMUA halaman sukses (perilaku retry yang sudah ada tetap dipakai). Dorong (push) juga dipecah per 200 baris supaya sinkron pertama dengan data besar tidak menjadi satu permintaan raksasa.
- Terkait temuan D-05 (audit 10 Des), yang sebelumnya berstatus dugaan: mekanismenya sekarang terbukti dari kode; yang masih dugaan hanya nilai batas barisnya.

### S-2 (SEDANG) Batas AI per akun tidak dikaitkan dengan anggaran bersama
- Bukti: `usage/usage.ts`: `DAILY_ACCOUNT_CAP = 60` dan `DAILY_DEVICE_CAP = 60`, sedangkan `PROVIDER_DAILY_BUDGET` berjumlah 2.167 request per hari (gemini 150, gemini-embed 100, groq 700, nvidia 300, sambanova 140, zai 150, cohere 20, siliconflow 100, cloudflare 150, openrouter 350, aionlabs 7). Komentar di kode sendiri sudah mencatat bahwa anggaran gemini hanya cukup untuk 2-3 akun yang memakai batas penuh, dan batas akun perlu diturunkan atau dibuat dinamis bila pengguna bertambah.
- Akibat: 2.167 dibagi 60 sekitar 36 akun. Setelah anggaran satu penyedia habis, `ai-proxy` melompat ke penyedia berikutnya di urutan; bila semuanya habis, permintaan gagal bagi semua pengguna pada hari itu (perilaku akhir ini kubaca dari kode dan belum kuuji). Angka sebagian besar penyedia ditandai `[GUESS]` di kode, bukan angka resmi.
- Pilihan: (a) turunkan `DAILY_ACCOUNT_CAP` menjadi 20-30 saat pengguna bertambah; (b) batas dinamis = anggaran tersisa dibagi jumlah akun aktif hari itu; (c) arahkan pengguna aktif ke kunci sendiri (BYOK) dengan pesan yang jelas; (d) naik ke penyedia berbayar. Keputusan ini milik William karena menyangkut biaya.
- Terkait B-1 dan B-2 (audit 10 Des): selama celah refund pada B-1 belum ditutup, satu akun dapat menguras anggaran bersama lebih cepat lagi.

### S-3 (RENDAH) Tabel pemakaian AI tumbuh tanpa pembersihan
`ai_usage_daily` (56 baris) dan `ai_usage_account_daily` (21 baris) menambah baris per perangkat/akun per hari tanpa retensi. Tidak mendesak; pada ribuan pengguna, tambahkan pembersihan baris lebih tua dari 30 hari.

## 3. Gerbang akses per layanan

### 3.1 Facebook / Meta (aplikasi "RKR", mode Development)
- Mode Development: hanya akun yang berperan (Admin, Developer, Tester) yang bisa masuk. Akun lain ditolak Facebook sebelum sampai ke Supabase (diuji William 10 Des: akun pembuat berhasil).
- Untuk akun tanpa peran, dokumen Meta menyatakan: aplikasi Consumer harus Live, dan izin `email` serta `public_profile` secara bawaan berstatus Standard Access yang hanya dapat diminta dari pengguna berperan. Agar pengguna umum bisa, kedua izin harus dialihkan manual ke Advanced Access. Advanced Access, menurut dokumen yang sama, memerlukan Business Verification dan pada kasus tertentu App Review. Dokumen yang sama menyebut `email` dan `public_profile` otomatis disetujui untuk Advanced Access (tanpa App Review khusus), jadi yang tersisa kemungkinan besar Business Verification, yang menurut dokumen "Dari Development ke Live" diwajibkan untuk aplikasi yang meminta Advanced Access. Dokumen Supabase untuk Facebook justru menyebut izin `email` perlu diajukan lewat App Review; kedua dokumen tidak sepenuhnya sejalan, jadi urutan pastinya baru terlihat di dashboard Meta saat mencoba Go live.
- Dashboard William sudah menampilkan langkah "Verifikasi bisnis" dan "Tinjauan Aplikasi" di daftar persyaratan, sejalan dengan itu.
- Risiko nyata: Business Verification biasanya meminta badan usaha/dokumen bisnis. Untuk pengembang perorangan ini dapat menjadi penghalang. Belum kupastikan apakah akun perorangan bisa lolos. **[cek]** Menu Tinjauan > Verifikasi di dashboard Meta.
- Saran: jangan menjanjikan Facebook Login ke pengguna umum sampai Business Verification dan Live jelas. Google, Discord, dan email tidak punya hambatan ini. Bila tidak lolos, sembunyikan tombol Facebook di build publik (perubahan kecil), atau batasi sebagai fitur penguji.
- Ketergantungan: Privacy Policy URL, petunjuk hapus data, ikon, dan kategori harus terisi (sudah disiapkan di GitHub Pages). Data Use Checkup berkala dari Meta ada atau tidak untuk aplikasi ini belum kuverifikasi. **[cek]**

### 3.2 Google
- Masuk dengan Google lewat Credential Manager hanya memakai scope dasar. Menurut halaman bantuan Google, batas 100 pengguna uji dan kedaluwarsa otorisasi 7 hari berlaku untuk scope sensitif/terbatas yang belum disetujui; untuk scope dasar, pengguna tidak harus masuk daftar uji.
- Scope `calendar.events` (sinkron Kalender Google) tergolong sensitif: selama berstatus Testing, hanya 100 pengguna uji dan otorisasi kedaluwarsa tiap 7 hari. Perlu verifikasi untuk publik (rencana ada di `docs/VERIFIKASI_OAUTH_GOOGLE.md`; opsi B menyembunyikan tombolnya dulu).
- **[cek]** Status publikasi layar persetujuan (Testing atau In production). Disarankan In production walau hanya scope dasar, supaya tidak ada pembatasan tersembunyi dan agar kedaluwarsa 7 hari tidak menimpa pengguna Kalender.
- **[cek]** SHA-1 dan SHA-256 kunci penandatanganan yang akan dipakai untuk rilis (APK GitHub, AAB Play) harus terdaftar di klien OAuth Android. Kunci debug berbeda dari kunci rilis. Tanpa ini, login Google gagal di build rilis walau berhasil di build debug.

### 3.3 Discord
- Scope `identify` dan `email` tidak ditandai butuh persetujuan di dokumentasi Discord. Tidak ada batas jumlah pengguna yang tertulis untuk login OAuth biasa. Pembatasan jumlah server hanya menyangkut bot, yang tidak dipakai di sini.
- Syarat agar login berhasil: pengguna Discord harus punya email terverifikasi.
- Status: sudah teruji (William dan log 10 Des).

### 3.4 Supabase (paket Free; dikonfirmasi lewat API organisasi "Digesto")
- Batas paket Free (halaman harga Supabase): 50.000 MAU, database 500 MB, egress 5 GB, 500.000 pemanggilan Edge Function per bulan, 2 proyek aktif. **Proyek dijeda setelah 1 minggu tanpa aktivitas.** **Tanpa cadangan harian.** Paket Pro mulai $25 per bulan: 100.000 MAU, 8 GB disk, 250 GB egress, 2 juta pemanggilan, cadangan harian 7 hari, tanpa jeda.
- Pemakaian sekarang: database 13 MB, tabel aplikasi sekitar 1,6 MB untuk 4 pengguna. Perkiraan kasar sekitar 0,4 MB per pengguna (dari data yang sangat sedikit, jadi hanya indikasi): 500 MB cukup untuk sekitar seribu pengguna serupa sebelum disk menjadi masalah.
- Jeda proyek: bila tidak ada satu pun permintaan selama seminggu, Auth, sinkron, dan AI berhenti sampai dipulihkan manual. Untuk aplikasi publik yang tidak ingin tiba-tiba mati, Pro atau aktivitas terjadwal diperlukan. Tanpa cadangan, data cloud yang rusak tidak bisa dipulihkan dari Supabase; salinan lokal di HP dan fitur ekspor menjadi satu-satunya cadangan.
- Batas Auth bawaan (dokumentasi Supabase): email dari SMTP bawaan 2 per jam di semua paket (untuk seluruh proyek); sign-up/sign-in/reset 30 permintaan per 5 menit per IP; endpoint token (login, refresh) 150 per 5 menit per IP; reset password dan konfirmasi 1 per 60 detik per pengguna. Semua bisa diubah di dashboard (ketersediaan di paket Free belum kuverifikasi). **[cek]**
  - Akibat langsung: tanpa SMTP sendiri, pendaftaran email dan reset kata sandi gagal setelah 2 email per jam. Ini sudah ada di `docs/LOGIN_BARU_DASHBOARD.md` langkah 3; statusnya belum dikerjakan.
  - Akibat tidak langsung: jaringan yang berbagi satu IP (kampus, sebagian jaringan seluler) menghabiskan 150 permintaan token per 5 menit bersama-sama, dan pengguna sah bisa menerima 429. Perlu dipertimbangkan setelah ada pengguna di satu lokasi.
- **[cek]** Pengaturan yang tidak terbaca dari sini: Max rows, Skip nonce checks (matikan setelah tes Google), Confirm email, minimum panjang kata sandi, SMTP, CAPTCHA, Leaked password protection (hanya paket berbayar, setahuku).

### 3.5 Distribusi
- Play Store: akun pribadi baru wajib uji tertutup dengan minimal 12 penguji yang ikut berturut-turut 14 hari, lalu mengajukan akses produksi; peninjauan biasanya sekitar 7 hari. Jika aplikasi memerlukan login, kredensial uji harus disediakan di Play Console.
- GitHub Releases/IzzyOnDroid: tanpa syarat itu (lihat pembahasan sebelumnya).

## 4. Dikonfirmasi aman
- Tidak ada indeks atau kebijakan RLS yang menimbulkan peringatan performa selain 8 indeks yang belum terpakai (INFO; abaikan sampai ada trafik nyata).
- `ai-proxy` menolak tanpa JWT valid, batas akun dihitung atomik di SQL, dan anggaran penyedia dicek sebelum dipanggil.
- Nonce Google sudah dihash (v2.2.122) dan login Discord kembali ke aplikasi (log 10 Des 19:17 WIB).

## 5. Belum diuji atau belum bisa dilihat
- Semua temuan kode (S-1 sampai S-3) berasal dari pembacaan source, belum dijalankan.
- Nilai Max rows, status layar persetujuan Google, konfigurasi SMTP, batas laju Auth di dashboard, dan status Business Verification Meta tidak terbaca dari sini.
- Perkiraan kapasitas (36 akun, seribu pengguna) memakai asumsi kasar dari data 4 pengguna dan angka `[GUESS]` di kode; jangan diperlakukan sebagai angka pasti.

## 6. Rencana berurutan
1. Claude, v2.2.123: paginasi tarik dan dorong sinkron dengan tes unit (S-1). Bisa dikerjakan segera tanpa keputusan tambahan.
2. William: pasang SMTP sendiri di Supabase (Resend, Brevo, atau Gmail dengan sandi aplikasi) sebelum login email dibuka; periksa Max rows; periksa status layar persetujuan Google; daftarkan SHA-1/SHA-256 kunci rilis.
3. William: putuskan Facebook (cek Verifikasi bisnis di Meta; bila terhalang, sembunyikan tombolnya di build publik).
4. William: putuskan paket Supabase sebelum rilis publik (Pro $25 per bulan menghilangkan jeda dan menambah cadangan), atau terima risiko jeda dan jalankan ekspor berkala.
5. Keputusan bersama: kebijakan batas AI saat pengguna bertambah (S-2), digabung dengan perbaikan B-1 dan B-2 di `ai-proxy` yang masih menunggu persetujuan William.
6. Setelah rilis dibuka: pantau 429 di log Auth dan pemakaian anggaran penyedia per hari; sesuaikan.

## 7. Sumber
- Supabase, batas laju Auth: https://supabase.com/docs/guides/auth/rate-limits
- Supabase, harga dan batas paket: https://supabase.com/pricing.md
- Meta, tingkat akses (Standard dan Advanced Access): https://developers.facebook.com/documentation/development/graph-api/overview/access-levels
- Meta, dari Development ke Live: https://developers.facebook.com/docs/development/release
- Meta, kustomisasi use case Facebook Login: https://developers.facebook.com/docs/development/create-an-app/facebook-login-use-case
- Google Cloud, kelola audiens aplikasi: https://support.google.com/cloud/answer/15549945
- Google Play, syarat uji akun pribadi baru: https://support.google.com/googleplay/android-developer/answer/14151465
- Discord, OAuth2 dan scope: https://docs.discord.com/developers/topics/oauth2

<p align="center">
  <img src="store_listing/play_store_icon_512x512.png" alt="Logo Ruang Kerja Ringkas" width="128">
</p>

<h1 align="center">Ruang Kerja Ringkas</h1>

<p align="center">Aplikasi Android untuk mengumpulkan catatan, mengatur jadwal dan todo, dan belajar dengan bantuan AI.</p>

<p align="center">
  <a href="https://github.com/S-Muhardika/RuangKerjaRingkas/releases">Unduh APK</a> ·
  <a href="https://s-muhardika.github.io/RuangKerjaRingkas/">Dokumentasi</a> ·
  <a href="CHANGELOG.md">Riwayat perubahan</a> ·
  <a href="https://s-muhardika.github.io/RuangKerjaRingkas/privasi.html">Privasi</a>
</p>

Dibuat oleh Satrio Muhardika dengan Kotlin dan Jetpack Compose, dikerjakan dari ponsel Android. Butuh Android 8.0 atau lebih baru. Proyek ini masih aktif dikembangkan.

## Fitur

**Catatan**
- Susunan Workspace, Bagian, dan Catatan; catatan juga bisa langsung di Workspace.
- Editor dengan judul, gaya teks, daftar, tabel, kotak contoh, dan foto.
- Masukkan isi dari ketikan, tempelan, foto (OCR di perangkat), PDF, tautan web, atau menu Bagikan aplikasi lain.
- Draf cepat tanpa Workspace, favorit, dan pencarian.

**Belajar dengan AI**
- Ringkasan, mind map, dan flashcard dari catatan.
- Diskusi: tanya jawab tentang isi catatan sendiri.
- Bantuan menulis di editor: tulis ulang, perluas, persingkat, dan perbaiki.

**Jadwal dan todo**
- Todo dengan tenggat, jam, dan pengingat.
- Sinkron ke kalender perangkat dan Google Calendar.

**Data**
- Sinkron antarperangkat setelah masuk (Google, email, Discord, atau Facebook).
- Cadangan ke berkas Zip atau Google Drive, termasuk foto.
- Laporan belajar dalam bentuk PDF.

## Data dan privasi

Catatan disimpan di perangkat dan aplikasi bisa dipakai tanpa akun. Data dikirim ke server hanya untuk fitur yang memerlukannya:

- **Masuk dan sinkron:** data ruang kerja dan foto catatan disimpan di Supabase, dibatasi per akun.
- **AI:** teks yang diproses dikirim ke penyedia AI. AI bawaan memerlukan akun dan memiliki kuota harian; dengan kunci API sendiri (Fitur Lanjutan), permintaan dikirim langsung ke penyedia.
- **Laporan galat:** laporan teknis tanpa isi catatan, bisa dimatikan di Pengaturan.

Rinciannya ada di [Kebijakan Privasi](https://s-muhardika.github.io/RuangKerjaRingkas/privasi.html).

## Teknologi

| Bagian | Pilihan |
|---|---|
| Bahasa dan UI | Kotlin 2.3.21, Jetpack Compose, Material 3 |
| Android | `minSdk` 26, `targetSdk` 36 |
| Penyimpanan lokal | Berkas JSON (`kotlinx.serialization`) |
| Server | Supabase: Auth, Postgres, Storage, dan Edge Function `ai-proxy` |
| Jaringan | OkHttp |
| OCR | ML Kit di perangkat |

Susunan kode: antarmuka Compose, `AppViewModel` dengan controller per bidang, `AppRepository`, lalu penyimpanan lokal dan sinkronisasi. Lihat [Arsitektur](docs/ARSITEKTUR.md).

## Membangun sendiri

1. Siapkan JDK 17, Android SDK 36, dan Gradle 9.0.0 (repositori ini tidak menyertakan Gradle wrapper).
2. Buat `local.properties` di akar proyek:

   ```properties
   sdk.dir=/path/ke/android-sdk
   SUPABASE_URL=https://proyek-anda.supabase.co
   SUPABASE_ANON_KEY=kunci_publik_anda
   GOOGLE_WEB_CLIENT_ID=client_id_anda
   ```

3. Jalankan `gradle assembleDebug`. Tes unit: `gradle testDebugUnitTest`.

Skema database dan kode `ai-proxy` tidak seluruhnya ada di repositori ini, sehingga proyek Supabase baru belum bisa disiapkan hanya dari sini. Sinkron dan AI bawaan memerlukan server tersebut.

Jangan memasukkan `local.properties`, keystore, atau kunci API ke Git.

## Dokumentasi

- [Catatan keputusan](docs/KEPUTUSAN.md)
- [Panduan pasang dan tes](docs/PANDUAN_PASANG_DAN_TES.md)
- [Laporan audit](docs/audit/README.md)
- [Editor](app/src/main/kotlin/com/ruangkerja/companion/editor/ARSITEKTUR_EDITOR.md) dan [mind map](app/src/main/kotlin/com/ruangkerja/companion/util/MINDMAP.md)

## Pengembangan dengan bantuan AI

Proyek ini dikembangkan dengan bantuan Claude, AI buatan Anthropic, dalam penulisan kode, audit, dan dokumentasi. Keputusan produk, pengujian di perangkat, dan rilis tetap tanggung jawab pemilik proyek.

## Lisensi

[MIT](LICENSE) © 2026 S-Muhardika. Pustaka pihak ketiga mengikuti lisensinya masing-masing; ML Kit memakai ketentuan layanan Google.

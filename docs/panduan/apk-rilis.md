# Panduan: APK rilis dan GitHub Actions

Membangun, menandatangani, dan memasang APK. Kembali ke [versi terbaru dan daftar kategori](../PANDUAN_PASANG_DAN_TES.md).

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

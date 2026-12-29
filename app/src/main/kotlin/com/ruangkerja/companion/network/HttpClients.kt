package com.ruangkerja.companion.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * [BARU, 30 Nov — audit SOLID DIP, langkah 1; menggantikan AiHttpClient.kt] SATU tempat untuk semua klien HTTP app.
 *
 * Dulu ada empat klien OkHttp terpisah (AiHttpClient, OpenAiCompatibleService, GoogleCalendarService, JinaExtractor),
 * masing-masing dengan connection pool dan thread dispatcher sendiri. Sekarang semuanya diturunkan dari satu
 * klien dasar lewat `newBuilder()`: connection pool dan dispatcher DIBAGI, hanya batas waktu yang berbeda
 * per kegunaan. Nilai batas waktu SAMA PERSIS dengan sebelumnya (callTimeout 0 = tanpa batas, sama dengan default lama).
 *
 * Kelas yang butuh HTTP menerima [OkHttpClient] lewat konstruktor (default: klien di sini), jadi tes bisa
 * memberi klien palsu tanpa menyentuh jaringan.
 */
internal object HttpClients {
    private val root: OkHttpClient by lazy { OkHttpClient.Builder().build() }

    /** ai-proxy, Gemini BYOK, dan penyedia OpenAI-compatible (Groq/Cerebras): connect 30 s, read 75 s, seluruh panggilan 90 s.
     *  Deadline Mind Map server 55 detik; ruang 75/90 detik agar klien tidak membatalkan sebelum server selesai (9 Nov). */
    val ai: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(75, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    /** Google Calendar API: connect 30 s, read 30 s, tanpa batas seluruh panggilan. */
    val calendar: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /** Unggah/unduh berkas Google Drive: jeda baca/tulis lebih longgar untuk berkas berisi foto, tanpa batas seluruh panggilan. */
    val drive: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    /** Foto profil (AvatarLoader): connect 15 s, read 20 s, seluruh panggilan 30 s; TIDAK mengikuti pengalihan https → http. */
    val image: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .build()
    }

    /** Pengambil isi halaman web (Jina Reader): connect 20 s, read 40 s, tanpa batas seluruh panggilan. */
    val webReader: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .build()
    }

    /** [BARU, 13 Des — v2.2.129] Laporan galat ke Supabase milik pengembang: connect 10 s, read 15 s, seluruh panggilan 25 s. */
    val diagnostics: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(25, TimeUnit.SECONDS)
            .build()
    }
}

package com.ruangkerja.companion.network

/**
 * [BARU, 14 Des — v2.2.130, audit keamanan N-1] Ke mana permintaan embedding (indeks pencarian Materi untuk Diskusi)
 * dikirim, ditentukan HANYA oleh penyedia kunci sendiri (BYOK) yang sedang berlaku:
 *
 * - [PROXY]: tidak memakai kunci sendiri → `ai-proxy` (AI bawaan, butuh masuk).
 * - [GEMINI_DIRECT]: kunci sendiri Gemini → langsung ke Gemini dengan kunci milik pengguna.
 * - [NONE]: kunci sendiri Groq, Cerebras, atau penyedia lain → TIDAK ADA embedding. Penyedia itu tidak dijamin punya
 *   endpoint embedding yang kompatibel, dan dulu permintaannya tetap diam-diam dikirim ke `ai-proxy` dan Gemini bawaan,
 *   melanggar janji bahwa jalur kunci sendiri berdiri sendiri. Kini tidak ada yang dikirim; Diskusi memakai ringkasan bab.
 */
internal enum class EmbeddingRoute { PROXY, GEMINI_DIRECT, NONE }

/** [provider] = penyedia kunci sendiri yang berlaku (null bila Fitur Lanjutan mati atau tidak ada konfigurasi). */
internal fun embeddingRoute(provider: AiProvider?): EmbeddingRoute = when (provider) {
    null -> EmbeddingRoute.PROXY
    AiProvider.GEMINI -> EmbeddingRoute.GEMINI_DIRECT
    else -> EmbeddingRoute.NONE
}

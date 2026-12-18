package com.ruangkerja.companion.network

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * [BARU, 14 Des — v2.2.130, audit keamanan N-1] Kunci sendiri non-Gemini tidak boleh lagi jatuh ke `ai-proxy` untuk
 * embedding. Murni JVM. Belum dijalankan di sandbox (tanpa compiler); jalankan `:app:testDebugUnitTest`.
 */
class EmbeddingRouteTest {

    @Test
    fun `tanpa kunci sendiri embedding lewat ai-proxy`() {
        assertEquals(EmbeddingRoute.PROXY, embeddingRoute(null))
    }

    @Test
    fun `kunci sendiri Gemini langsung ke Gemini`() {
        assertEquals(EmbeddingRoute.GEMINI_DIRECT, embeddingRoute(AiProvider.GEMINI))
    }

    @Test
    fun `semua penyedia kunci sendiri selain Gemini tidak membuat embedding`() {
        for (p in AiProvider.values().filter { it != AiProvider.GEMINI }) {
            assertEquals("penyedia ${p.id}", EmbeddingRoute.NONE, embeddingRoute(p))
        }
    }

    @Test
    fun `Groq Cerebras dan Custom termasuk yang tidak membuat embedding`() {
        assertEquals(EmbeddingRoute.NONE, embeddingRoute(AiProvider.GROQ))
        assertEquals(EmbeddingRoute.NONE, embeddingRoute(AiProvider.CEREBRAS))
        assertEquals(EmbeddingRoute.NONE, embeddingRoute(AiProvider.CUSTOM))
    }
}

package com.ruangkerja.companion.network

import com.ruangkerja.companion.util.CrashReport
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [BARU, 13 Des — v2.2.129] Bentuk permintaan ke Supabase dan pemetaan kode HTTP. Kunci di bawah ini PALSU (hanya untuk
 * menguji format). Murni JVM, tanpa jaringan. Belum dijalankan di sandbox (tanpa compiler).
 */
class CrashReportUploaderTest {

    private val report = CrashReport.sample("id-acak-1234", "2.2.129", 116, 34, "samsung SM-A155F", 1_796_000_000_000L)

    private fun uploader(url: String, key: String) = CrashReportUploader(url, key, OkHttpClient())

    @Test
    fun `permintaan menuju fungsi RPC dengan metode POST dan isi JSON`() {
        val req = uploader("https://contoh.supabase.co", "sb_publishable_palsu").buildRequest(report)
        assertEquals("https://contoh.supabase.co/rest/v1/rpc/submit_crash_report", req.url.toString())
        assertEquals("POST", req.method)
        assertTrue(req.body!!.contentType().toString().startsWith("application/json"))
        assertTrue(req.body!!.contentLength() > 0)
    }

    @Test
    fun `garis miring di akhir alamat dasar tidak digandakan`() {
        val req = uploader("https://contoh.supabase.co/", "sb_publishable_palsu").buildRequest(report)
        assertEquals("https://contoh.supabase.co/rest/v1/rpc/submit_crash_report", req.url.toString())
    }

    @Test
    fun `kunci format JWT dikirim di apikey dan Authorization`() {
        val req = uploader("https://contoh.supabase.co", "eyJpalsu.palsu.palsu").buildRequest(report)
        assertEquals("eyJpalsu.palsu.palsu", req.header("apikey"))
        assertEquals("Bearer eyJpalsu.palsu.palsu", req.header("Authorization"))
    }

    @Test
    fun `kunci format baru hanya di apikey, tidak di Authorization`() {
        val req = uploader("https://contoh.supabase.co", "sb_publishable_palsu").buildRequest(report)
        assertEquals("sb_publishable_palsu", req.header("apikey"))
        assertNull(req.header("Authorization"))
    }

    @Test
    fun `pengunggah tidak terkonfigurasi bila alamat atau kunci kosong`() {
        assertFalse(uploader("", "kunci").isConfigured())
        assertFalse(uploader("https://contoh.supabase.co", " ").isConfigured())
        assertTrue(uploader("https://contoh.supabase.co", "kunci").isConfigured())
    }

    @Test
    fun `kode 2xx dan 4xx selain 429 menghapus berkas`() {
        for (code in listOf(200, 204, 400, 401, 404, 422)) {
            assertEquals("kode $code", CrashUploadOutcome.DONE, classifyCrashUploadResponse(code))
        }
    }

    @Test
    fun `kode 429, 5xx, dan pengalihan dicoba lagi nanti`() {
        for (code in listOf(429, 500, 502, 503, 302)) {
            assertEquals("kode $code", CrashUploadOutcome.RETRY, classifyCrashUploadResponse(code))
        }
    }
}

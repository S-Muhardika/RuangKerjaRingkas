package com.ruangkerja.companion.util

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [BARU, 13 Des — v2.2.129] Menjaga janji privasi laporan galat: jejak hanya berisi nama kelas dan baris tumpukan,
 * TIDAK pernah pesan galat; ukuran selalu di bawah batas server; nama field cocok dengan parameter fungsi RPC.
 * Murni JVM. Belum dijalankan di sandbox (tanpa compiler); jalankan `:app:testDebugUnitTest`.
 */
class CrashReportTest {

    private fun frames(n: Int): Array<StackTraceElement> =
        Array(n) { StackTraceElement("com.contoh.Kelas$it", "fungsi", "Kelas.kt", it + 1) }

    @Test
    fun `jejak memuat nama kelas tetapi tidak pernah pesan galat`() {
        val t = IllegalStateException("isi materi pribadi pengguna")
        val trace = CrashReport.traceOf(t, "main")
        assertTrue(trace.contains("java.lang.IllegalStateException"))
        assertTrue(trace.startsWith("Thread: main"))
        assertFalse(trace.contains("isi materi pribadi"))
    }

    @Test
    fun `pesan galat pada rantai penyebab juga tidak ikut`() {
        val inner = IllegalArgumentException("rahasia-dalam")
        val outer = RuntimeException("rahasia-luar", inner)
        val trace = CrashReport.traceOf(outer, null)
        assertTrue(trace.contains("java.lang.RuntimeException"))
        assertTrue(trace.contains("Caused by: java.lang.IllegalArgumentException"))
        assertFalse(trace.contains("rahasia"))
        assertFalse(trace.startsWith("Thread:"))
    }

    @Test
    fun `rantai penyebab dibatasi`() {
        var t: Throwable = RuntimeException("dasar")
        repeat(10) { t = RuntimeException("lapis $it", t) }
        val trace = CrashReport.traceOf(t, null)
        assertEquals(CrashReport.MAX_CAUSES, Regex("Caused by: ").findAll(trace).count())
    }

    @Test
    fun `jumlah baris tumpukan dibatasi dan sisanya dihitung`() {
        val t = RuntimeException("x").apply { stackTrace = frames(100) }
        val trace = CrashReport.traceOf(t, null)
        assertEquals(CrashReport.MAX_FRAMES, Regex("    at ").findAll(trace).count())
        assertTrue(trace.contains("... 60 baris lagi"))
    }

    @Test
    fun `jejak yang terlalu panjang dipotong di bawah batas dan diberi penanda`() {
        var t: Throwable = RuntimeException("x").apply { stackTrace = frames(100) }
        repeat(CrashReport.MAX_CAUSES) { t = RuntimeException("y", t).apply { stackTrace = frames(100) } }
        val trace = CrashReport.traceOf(t, "worker")
        assertTrue(trace.length <= CrashReport.MAX_TRACE_CHARS)
        assertTrue(trace.endsWith("... dipotong"))
    }

    @Test
    fun `jejak yang pendek tidak diubah`() {
        assertEquals("abc", CrashReport.clip("abc"))
    }

    @Test
    fun `jejak thread macet memuat judul dan baris tumpukan`() {
        val trace = CrashReport.traceOfFrames("Main thread macet di:", frames(3))
        assertTrue(trace.startsWith("Main thread macet di:"))
        assertEquals(3, Regex("    at ").findAll(trace).count())
    }

    @Test
    fun `nama perangkat digabung, diberi cadangan, dan dibatasi 120 karakter`() {
        assertEquals("samsung SM-A155F", CrashReport.deviceName("samsung", "SM-A155F"))
        assertEquals("tidak diketahui", CrashReport.deviceName(null, " "))
        assertEquals(120, CrashReport.deviceName("x".repeat(200), "model").length)
    }

    @Test
    fun `serialisasi memakai nama parameter fungsi RPC`() {
        val report = CrashReport.sample("id-acak-1234", "2.2.129", 116, 34, "samsung SM-A155F", 1_796_000_000_000L)
        val text = Json.encodeToString(CrashReport.serializer(), report)
        for (name in listOf("p_report_id", "p_kind", "p_app_version", "p_version_code", "p_sdk", "p_device", "p_occurred_at", "p_trace")) {
            assertTrue("kolom $name harus ada", text.contains("\"$name\""))
        }
        assertFalse(text.contains("reportId"))
        assertEquals(report, Json.decodeFromString(CrashReport.serializer(), text))
    }

    @Test
    fun `contoh laporan lolos syarat server`() {
        val r = CrashReport.sample("id-acak-1234", "2.2.129", 116, 34, "samsung SM-A155F", 1_796_000_000_000L)
        assertTrue(r.reportId.length in 8..64)
        assertTrue(r.kind == CrashReport.KIND_CRASH || r.kind == CrashReport.KIND_HANG)
        assertTrue(r.trace.length in 1..8000)
    }

    @Test
    fun `pratinjau menampilkan setiap field yang dikirim`() {
        val r = CrashReport.sample("id-acak-1234", "2.2.129", 116, 34, "samsung SM-A155F", 1_796_000_000_000L)
        val text = CrashReport.preview(r)
        for (needle in listOf("crash", "2.2.129 (116)", "SDK 34", "samsung SM-A155F", "id-acak-1234", "IllegalStateException")) {
            assertTrue("pratinjau harus memuat $needle", text.contains(needle))
        }
    }
}

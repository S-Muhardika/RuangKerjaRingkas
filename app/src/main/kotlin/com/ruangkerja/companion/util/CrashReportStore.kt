package com.ruangkerja.companion.util

import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

private val storeLock = Any()
private val fileCounter = AtomicInteger(0)

/**
 * [BARU, 13 Des — v2.2.129] Antrean laporan galat yang BELUM terkirim, disimpan sebagai berkas JSON di folder privat
 * aplikasi (`filesDir/diagnostics/`). Bukan lagi di folder Unduhan: berkas ini tidak terlihat aplikasi lain dan tidak
 * ikut Auto Backup (lihat backup_rules.xml dan data_extraction_rules.xml).
 *
 * - Paling banyak [MAX_PENDING] berkas; yang tertua dibuang bila lebih, jadi crash berulang tidak memenuhi penyimpanan.
 * - Penulisan atomik (tulis ke `.tmp`, lalu ganti nama), supaya crash di tengah menulis tidak meninggalkan berkas setengah jadi.
 * - Semua akses disinkronkan: handler crash dan thread pengunggah bisa berjalan bersamaan.
 */
class CrashReportStore(private val dir: File) {
    private val json = Json { ignoreUnknownKeys = true }

    fun save(report: CrashReport) {
        synchronized(storeLock) {
            dir.mkdirs()
            val name = "laporan-%013d-%04d".format(System.currentTimeMillis(), fileCounter.incrementAndGet() % 10000)
            val tmp = File(dir, "$name.tmp")
            tmp.writeText(json.encodeToString(CrashReport.serializer(), report), Charsets.UTF_8)
            if (!tmp.renameTo(File(dir, "$name.json"))) tmp.delete()
            val all = pendingLocked()
            if (all.size > MAX_PENDING) all.take(all.size - MAX_PENDING).forEach { it.delete() }
        }
    }

    /** Berkas yang menunggu dikirim, dari yang tertua. */
    fun pending(): List<File> = synchronized(storeLock) { pendingLocked() }

    fun read(file: File): CrashReport? = synchronized(storeLock) {
        runCatching { json.decodeFromString(CrashReport.serializer(), file.readText(Charsets.UTF_8)) }.getOrNull()
    }

    fun delete(file: File) {
        synchronized(storeLock) { file.delete() }
    }

    fun clear() {
        synchronized(storeLock) { dir.listFiles()?.forEach { it.delete() } }
    }

    private fun pendingLocked(): List<File> =
        dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }?.sortedBy { it.name } ?: emptyList()

    companion object {
        const val MAX_PENDING = 3
    }
}

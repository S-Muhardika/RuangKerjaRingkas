package com.ruangkerja.companion.util

import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

private val storeLock = Any()
private val fileCounter = AtomicInteger(0)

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

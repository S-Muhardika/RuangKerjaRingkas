package com.ruangkerja.companion.data.db

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class WriteFailure(val filename: String, val cause: Throwable)

class JsonFileStore(internal val dir: File, internal val json: Json) {

    private val _failures = MutableSharedFlow<WriteFailure>(extraBufferCapacity = 16, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val failures: Flow<WriteFailure> = _failures

    internal fun reportFailure(filename: String, cause: Throwable) { _failures.tryEmit(WriteFailure(filename, cause)) }

    internal fun writeAtomic(file: File, text: String) {
        val tmp = File(dir, "${file.name}.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) { file.writeText(text); tmp.delete() }
    }

    internal fun quarantineCorruptFile(file: File) {
        try { file.renameTo(File(dir, "${file.name}.corrupt-${System.currentTimeMillis()}")) } catch (_: Exception) {}
    }

    internal inline fun <reified T> load(filename: String): List<T> {
        val file = File(dir, filename)
        if (!file.exists()) return emptyList()
        return try {
            json.decodeFromString(file.readText())
        } catch (_: Exception) {
            quarantineCorruptFile(file)
            emptyList()
        }
    }

    internal inline fun <reified T> saveChecked(filename: String, list: List<T>): Boolean = try {
        writeAtomic(File(dir, filename), json.encodeToString(list)); true
    } catch (e: Exception) { reportFailure(filename, e); false }

    internal inline fun <reified T> saveValueChecked(filename: String, value: T): Boolean = try {
        writeAtomic(File(dir, filename), json.encodeToString(value)); true
    } catch (e: Exception) { reportFailure(filename, e); false }

    internal inline fun <reified T> save(filename: String, list: List<T>) { saveChecked(filename, list) }

    internal inline fun <reified T> loadMap(filename: String): T {
        val file = File(dir, filename)
        if (!file.exists()) return json.decodeFromString("{}")
        return try {
            json.decodeFromString(file.readText())
        } catch (_: Exception) {
            quarantineCorruptFile(file)
            json.decodeFromString("{}")
        }
    }

}

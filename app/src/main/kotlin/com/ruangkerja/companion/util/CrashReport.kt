package com.ruangkerja.companion.util

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class CrashReport(
    @SerialName("p_report_id") val reportId: String,
    @SerialName("p_kind") val kind: String,
    @SerialName("p_app_version") val appVersion: String,
    @SerialName("p_version_code") val versionCode: Int,
    @SerialName("p_sdk") val sdk: Int,
    @SerialName("p_device") val device: String,
    @SerialName("p_occurred_at") val occurredAt: Long,
    @SerialName("p_trace") val trace: String,
) {
    companion object {
        const val KIND_CRASH = "crash"
        const val KIND_HANG = "hang"

        const val MAX_TRACE_CHARS = 7500
        const val MAX_FRAMES = 40
        const val MAX_CAUSES = 4
        private const val MAX_DEVICE_CHARS = 120
        private const val MAX_THREAD_NAME_CHARS = 60

        fun traceOf(throwable: Throwable, threadName: String?): String {
            val sb = StringBuilder()
            if (!threadName.isNullOrBlank()) sb.append("Thread: ").append(threadName.take(MAX_THREAD_NAME_CHARS)).append('\n')
            var current: Throwable? = throwable
            var depth = 0
            while (current != null && depth <= MAX_CAUSES) {
                if (depth > 0) sb.append("Caused by: ")
                sb.append(current.javaClass.name).append('\n')
                appendFrames(sb, current.stackTrace)
                current = current.cause
                depth++
            }
            return clip(sb.toString().trimEnd())
        }

        fun traceOfFrames(title: String, frames: Array<StackTraceElement>): String {
            val sb = StringBuilder()
            sb.append(title).append('\n')
            appendFrames(sb, frames)
            return clip(sb.toString().trimEnd())
        }

        private fun appendFrames(sb: StringBuilder, frames: Array<StackTraceElement>) {
            for ((i, frame) in frames.withIndex()) {
                if (i >= MAX_FRAMES) {
                    sb.append("    ... ").append(frames.size - MAX_FRAMES).append(" baris lagi\n")
                    break
                }
                sb.append("    at ").append(frame).append('\n')
            }
        }

        internal fun clip(text: String): String {
            if (text.length <= MAX_TRACE_CHARS) return text
            val marker = "\n    ... dipotong"
            val limit = MAX_TRACE_CHARS - marker.length
            val cut = text.lastIndexOf('\n', limit).let { if (it <= 0) limit else it }
            return text.substring(0, cut) + marker
        }

        fun deviceName(manufacturer: String?, model: String?): String =
            "${manufacturer.orEmpty()} ${model.orEmpty()}".trim().ifBlank { "tidak diketahui" }.take(MAX_DEVICE_CHARS)

        fun preview(report: CrashReport): String {
            val waktu = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(report.occurredAt))
            return buildString {
                append("Jenis kejadian : ").append(report.kind).append('\n')
                append("Versi aplikasi : ").append(report.appVersion).append(" (").append(report.versionCode).append(")\n")
                append("Versi Android  : SDK ").append(report.sdk).append('\n')
                append("Perangkat      : ").append(report.device).append('\n')
                append("Waktu kejadian : ").append(waktu).append('\n')
                append("ID laporan     : ").append(report.reportId).append('\n')
                append("Jejak          :\n").append(report.trace)
            }
        }

        fun sample(reportId: String, appVersion: String, versionCode: Int, sdk: Int, device: String, nowMs: Long): CrashReport =
            CrashReport(
                reportId = reportId,
                kind = KIND_CRASH,
                appVersion = appVersion,
                versionCode = versionCode,
                sdk = sdk,
                device = device,
                occurredAt = nowMs,
                trace = "Thread: main\n" +
                    "java.lang.IllegalStateException\n" +
                    "    at com.ruangkerja.companion.contoh.Kelas.fungsi(Berkas.kt:123)\n" +
                    "    at android.os.Handler.handleCallback(Handler.java:942)"
            )
    }
}

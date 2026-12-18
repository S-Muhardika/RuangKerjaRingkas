package com.ruangkerja.companion.util

import android.content.Context
import android.os.Build
import android.os.Looper
import com.ruangkerja.companion.BuildConfig
import com.ruangkerja.companion.network.CrashReportUploader
import com.ruangkerja.companion.network.CrashUploadOutcome
import java.io.File

// ═══════════════════════════════════════════════════════════════════════════════════════════
// [BARU, 26 Nov — app v2.2.60 "nyangkut di splash lalu ditendang keluar"] Pencatat diagnostik startup MINIMAL.
// [DIUBAH, 13 Des — v2.2.129] Dulu menulis berkas `rkr-diagnostik-*.txt` ke folder Unduhan (lewat MediaStore). Berkas itu
// DIHAPUS sepenuhnya: tidak ada lagi yang ditulis ke Unduhan. Sekarang:
//   1. Exception yang tak tertangani di thread mana pun → laporan disimpan di folder PRIVAT aplikasi (CrashReportStore),
//      lalu diteruskan ke handler bawaan (app tetap crash seperti biasa — ini hanya MENCATAT, tidak menelan error).
//   2. "Jaga main thread": bila komposisi pertama belum selesai dalam [HANG_MS], tumpukan pemanggilan main thread dicatat.
//   3. Pada peluncuran berikutnya, laporan yang tertunda dikirim ke Supabase milik pengembang (CrashReportUploader).
// Seluruhnya mengikuti saklar "Laporan Galat Otomatis" (DiagnosticsPrefs; bawaan menyala). Bila dimatikan, tidak ada yang
// dicatat atau dikirim, dan laporan tertunda dihapus. Yang dikirim hanya yang tertulis di CrashReport (tanpa pesan galat).
// SEMUA jalur dibungkus try/catch: pencatat ini tidak boleh jadi penyebab crash baru.
// ═══════════════════════════════════════════════════════════════════════════════════════════
object StartupDiagnostics {
    private const val HANG_MS = 6000L
    /** Jeda sebelum mengunggah, supaya tidak berebut sumber daya dengan startup. */
    private const val UPLOAD_DELAY_MS = 3000L
    @Volatile private var firstCompositionDone = false
    @Volatile private var installed = false
    @Volatile private var uploading = false

    /** Dipanggil sedini mungkin di MainActivity.onCreate. Aman dipanggil berulang. */
    fun install(context: Context) {
        try {
            if (installed) return
            installed = true
            val appContext = context.applicationContext ?: context

            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    save(appContext, CrashReport.KIND_CRASH, CrashReport.traceOf(throwable, thread.name))
                } catch (_: Throwable) {
                }
                previous?.uncaughtException(thread, throwable)
            }

            val mainThread = Looper.getMainLooper().thread
            Thread({
                try {
                    Thread.sleep(HANG_MS)
                    if (!firstCompositionDone) {
                        val trace = CrashReport.traceOfFrames(
                            "Main thread belum selesai komposisi pertama setelah $HANG_MS ms, macet di:",
                            mainThread.stackTrace
                        )
                        save(appContext, CrashReport.KIND_HANG, trace)
                    }
                } catch (_: Throwable) {
                }
            }, "rkr-startup-watchdog").apply { isDaemon = true }.start()

            // Kirim laporan dari peluncuran sebelumnya. Di thread sendiri, jadi startup tidak menunggu jaringan.
            Thread({
                try {
                    Thread.sleep(UPLOAD_DELAY_MS)
                    uploadPending(appContext)
                } catch (_: Throwable) {
                }
            }, "rkr-diagnostics-upload").apply { isDaemon = true }.start()
        } catch (_: Throwable) {
        }
    }

    /** Dipanggil dari LaunchedEffect pertama di setContent — artinya komposisi pertama selesai. */
    fun markFirstComposition() {
        firstCompositionDone = true
    }

    /** Dipakai saklar di Pengaturan. Dimatikan → laporan yang masih menunggu dikirim ikut dihapus. */
    fun setReportingEnabled(context: Context, enabled: Boolean) {
        DiagnosticsPrefs.setEnabled(context, enabled)
        if (!enabled) runCatching { store(context).clear() }
    }

    /**
     * Hanya dipanggil dari tombol uji di build DEBUG (dialog "Contoh Laporan"): menyimpan satu laporan uji lalu langsung
     * mengirim antrean, supaya jalur kirim ke Supabase bisa dibuktikan tanpa menunggu crash sungguhan. Mengikuti saklar.
     */
    fun sendTestReport(context: Context) {
        val appContext = context.applicationContext ?: context
        Thread({
            try {
                save(appContext, CrashReport.KIND_CRASH, "Thread: uji\nUji manual dari tombol build debug (bukan crash sungguhan)")
                uploadPending(appContext)
            } catch (_: Throwable) {
            }
        }, "rkr-diagnostics-test").start()
    }

    /** Laporan contoh untuk dialog "Contoh Laporan": data perangkat nyata, jejak karangan. */
    fun sampleReport(context: Context): CrashReport = CrashReport.sample(
        reportId = runCatching { DiagnosticsPrefs.reportId(context) }.getOrDefault("(dibuat saat laporan pertama)"),
        appVersion = BuildConfig.VERSION_NAME.take(32),
        versionCode = BuildConfig.VERSION_CODE,
        sdk = Build.VERSION.SDK_INT,
        device = CrashReport.deviceName(Build.MANUFACTURER, Build.MODEL),
        nowMs = System.currentTimeMillis()
    )

    private fun store(context: Context) = CrashReportStore(File(context.filesDir, "diagnostics"))

    private fun save(context: Context, kind: String, trace: String) {
        if (!DiagnosticsPrefs.isEnabled(context)) return
        val report = CrashReport(
            reportId = DiagnosticsPrefs.reportId(context),
            kind = kind,
            appVersion = BuildConfig.VERSION_NAME.take(32),
            versionCode = BuildConfig.VERSION_CODE,
            sdk = Build.VERSION.SDK_INT,
            device = CrashReport.deviceName(Build.MANUFACTURER, Build.MODEL),
            occurredAt = System.currentTimeMillis(),
            trace = trace
        )
        store(context).save(report)
    }

    private fun uploadPending(context: Context) {
        if (uploading) return
        uploading = true
        try {
            val store = store(context)
            if (!DiagnosticsPrefs.isEnabled(context)) {
                store.clear()
                return
            }
            val files = store.pending()
            if (files.isEmpty()) return
            val uploader = CrashReportUploader(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)
            if (!uploader.isConfigured()) return
            for (file in files) {
                val report = store.read(file)
                if (report == null) {
                    store.delete(file)
                    continue
                }
                if (uploader.send(report) == CrashUploadOutcome.DONE) store.delete(file) else return
            }
        } catch (_: Throwable) {
        } finally {
            uploading = false
        }
    }
}

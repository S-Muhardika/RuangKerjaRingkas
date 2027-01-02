package com.ruangkerja.companion.ui.components

import com.ruangkerja.companion.util.userMessage
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File

internal fun shareExportFile(ctx: Context, file: File, mime: String, chooserTitle: String) {
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    ctx.startActivity(Intent.createChooser(intent, chooserTitle))
}

internal fun launchExportShare(
    scope: CoroutineScope, ctx: Context, mime: String, chooserTitle: String, emptyMessage: String,
    build: suspend () -> File?
) {
    scope.launch {
        try {
            val file = build()
            if (file == null) { Toast.makeText(ctx, emptyMessage, Toast.LENGTH_SHORT).show(); return@launch }
            shareExportFile(ctx, file, mime, chooserTitle)
        } catch (e: Exception) { Toast.makeText(ctx, userMessage(e, "Gagal ekspor. Coba lagi."), Toast.LENGTH_SHORT).show() }
    }
}

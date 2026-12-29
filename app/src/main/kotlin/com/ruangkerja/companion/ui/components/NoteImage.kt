package com.ruangkerja.companion.ui.components

import androidx.compose.ui.platform.LocalContext
import com.ruangkerja.companion.util.NoteImages
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Baca gambar lokal dengan batas ukuran, di luar thread utama. null bila berkasnya tidak ada atau rusak. */
private suspend fun decodeNoteImage(path: String): android.graphics.Bitmap? = withContext(Dispatchers.IO) {
    try {
        if (!java.io.File(path).exists()) return@withContext null
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(path, bounds)
        val maxDim = 1280
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim || bounds.outHeight / (sample * 2) >= maxDim) sample *= 2
        android.graphics.BitmapFactory.decodeFile(path, android.graphics.BitmapFactory.Options().apply { inSampleSize = sample })
    } catch (_: Exception) { null }
}

/** Gambar catatan, ditampilkan utuh (tidak dipotong). Dipakai editor dan mode baca. */
@Composable
internal fun NoteImage(path: String, modifier: Modifier = Modifier, onClick: ((String) -> Unit)? = null, onLoaded: () -> Unit = {}) {
    var bitmap by remember(path) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var failed by remember(path) { mutableStateOf(false) }
    // [v2.2.165] Catatan dari perangkat lain menyimpan alamat folder perangkat itu; berkasnya ada di folder foto sini.
    val filesDir = LocalContext.current.filesDir
    val local = remember(path) {
        if (java.io.File(path).exists()) path
        else java.io.File(java.io.File(filesDir, NoteImages.DIR), java.io.File(path).name).path
    }
    LaunchedEffect(path) {
        bitmap = decodeNoteImage(local)
        failed = bitmap == null
        onLoaded()
    }
    val frame = modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(AppBgMuted)
    val current = bitmap
    when {
        current != null -> Image(
            bitmap = current.asImageBitmap(), contentDescription = "Gambar catatan",
            modifier = frame.heightIn(max = 320.dp).then(if (onClick != null) Modifier.clickable { onClick(local) } else Modifier),
            contentScale = ContentScale.Fit
        )
        failed -> Column(frame.heightIn(min = 100.dp).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)) {
            Icon(RkrIcon.ImageBroken.vector(), null, tint = AppTextDim, modifier = Modifier.size(22.dp))
            Text("Gambar tidak ada di perangkat ini.", color = AppTextDim, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
        else -> Box(frame.height(100.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = AppAccent)
        }
    }
}

/** Blok gambar di mode edit: pratinjau dengan tombol naik, turun, dan hapus. */
@Composable
internal fun EditorImageBlock(path: String, onMoveUp: () -> Unit, onMoveDown: () -> Unit, onDelete: () -> Unit, onLoaded: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        NoteImage(path, onLoaded = onLoaded)
        Row(
            Modifier.align(Alignment.TopEnd).padding(6.dp).clip(RoundedCornerShape(Radius.control)).background(AppBgCard.copy(alpha = 0.9f))
        ) {
            ImageButton(RkrIcon.ChevronUp.vector(), "Naikkan gambar", onMoveUp)
            ImageButton(RkrIcon.ChevronDown.vector(), "Turunkan gambar", onMoveDown)
            ImageButton(RkrIcon.Close.vector(), "Hapus gambar", onDelete)
        }
    }
}

@Composable
private fun ImageButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(36.dp)) {
        Icon(icon, label, tint = AppText, modifier = Modifier.size(16.dp))
    }
}

/** Gulir ke blok yang baru disisipkan/dipindah. [ready] = isinya sudah punya tinggi akhir. */
@Composable
internal fun RevealWhen(active: Boolean, ready: Boolean, onDone: () -> Unit, content: @Composable () -> Unit) {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(active, ready) {
        if (active && ready) {
            delay(400) // tunggu papan ketik dan fokus selesai bergeser
            requester.bringIntoView()
            onDone()
        }
    }
    Box(Modifier.fillMaxWidth().bringIntoViewRequester(requester)) { content() }
}

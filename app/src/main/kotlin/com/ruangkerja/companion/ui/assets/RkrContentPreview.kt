package com.ruangkerja.companion.ui.assets

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ruangkerja.companion.R

enum class RkrContentPreview(@DrawableRes val res: Int) {
    Materi(R.drawable.tile_materi),
    Catatan(R.drawable.tile_catatan),
    Ringkasan(R.drawable.tile_ringkasan),
    MindMap(R.drawable.tile_mind_map),
    Flashcard(R.drawable.tile_flashcard),
    Diskusi(R.drawable.tile_diskusi),
    FilePdf(R.drawable.tile_file_pdf),
    FileImage(R.drawable.tile_file_image),
    Attachment(R.drawable.tile_attachment);
}

@Composable
fun RkrContentPreviewImage(
    preview: RkrContentPreview,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    contentDescription: String? = null
) {
    Image(painterResource(preview.res), contentDescription, modifier.size(size))
}

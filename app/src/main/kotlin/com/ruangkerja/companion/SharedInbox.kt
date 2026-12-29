package com.ruangkerja.companion

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.IntentCompat

data class SharedContent(val text: String = "", val title: String = "", val images: List<Uri> = emptyList(), val pdf: Uri? = null)

object SharedInbox {
    var pending by mutableStateOf<SharedContent?>(null)

    fun accept(intent: Intent): Boolean {
        val many = intent.action == Intent.ACTION_SEND_MULTIPLE
        if (!many && intent.action != Intent.ACTION_SEND) return true
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return true
        val type = intent.type.orEmpty()
        val streams: List<Uri> = if (many) {
            IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
        } else {
            listOfNotNull(IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java))
        }
        val uris = streams.filter { it.scheme == "content" }
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        val content = when {
            type.startsWith("image/") && uris.isNotEmpty() -> SharedContent(images = uris.take(10))
            type == "application/pdf" && uris.isNotEmpty() -> SharedContent(pdf = uris.first())
            type.startsWith("text/") && text.isNotEmpty() -> SharedContent(text = text, title = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty())
            else -> return false
        }
        pending = content
        return true
    }
}

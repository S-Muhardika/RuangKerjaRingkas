package com.ruangkerja.companion.data.db

/**
 * [BARU, v2.2.157] Catatan yang ditaruh langsung di Workspace disimpan di satu Bab tersembunyi per Workspace (tanpa
 * mengubah skema data atau tabel server). ID-nya tetap, supaya dua perangkat tidak membuat dua penampung.
 */
fun rootChapterId(workspaceId: String): String =
    java.util.UUID.nameUUIDFromBytes("catatan-workspace:$workspaceId".toByteArray()).toString()

/** Termasuk Bab "Umum" tanpa deskripsi yang dibuat otomatis oleh v2.2.149 sampai v2.2.156. */
val Chapter.isRootNotes: Boolean
    get() = id == rootChapterId(workspaceId) || (name == "Umum" && description.isBlank())

/** Nama yang ditampilkan ke pengguna. */
val Chapter.displayName: String
    get() = if (isRootNotes) "Catatan" else name

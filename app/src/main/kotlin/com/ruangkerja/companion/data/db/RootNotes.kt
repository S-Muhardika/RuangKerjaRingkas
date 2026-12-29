package com.ruangkerja.companion.data.db

fun rootChapterId(workspaceId: String): String =
    java.util.UUID.nameUUIDFromBytes("catatan-workspace:$workspaceId".toByteArray()).toString()

val Chapter.isRootNotes: Boolean
    get() = id == rootChapterId(workspaceId) || (name == "Umum" && description.isBlank())

val Chapter.displayName: String
    get() = if (isRootNotes) "Catatan" else name

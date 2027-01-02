package com.ruangkerja.companion.util

import com.ruangkerja.companion.data.db.Material

internal fun pickNotes(all: List<Material>, selected: Set<String>): List<Material> =
    all.filter { it.id in selected }.ifEmpty { all }

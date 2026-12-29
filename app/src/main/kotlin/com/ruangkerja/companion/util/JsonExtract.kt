package com.ruangkerja.companion.util

internal fun extractJsonSpan(raw: String, open: Char, close: Char): String =
    raw.trim().let { val s = it.indexOf(open); val e = it.lastIndexOf(close); if (s >= 0 && e > s) it.substring(s, e + 1) else it }

package com.ruangkerja.companion.util

internal class NotifyThrottle(private val minIntervalMs: Long) {
    private var last: Long? = null

    fun shouldNotify(nowMs: Long): Boolean {
        val previous = last
        if (previous != null && nowMs - previous < minIntervalMs) return false
        last = nowMs
        return true
    }
}

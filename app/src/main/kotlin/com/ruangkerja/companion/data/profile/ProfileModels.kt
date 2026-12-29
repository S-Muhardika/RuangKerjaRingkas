package com.ruangkerja.companion.data.profile

data class UserProfile(val displayName: String?, val avatarUrl: String?)

const val DISPLAY_NAME_MAX = 80

const val AVATAR_URL_MAX = 2048

fun normalizeDisplayName(raw: String): String? {
    val cleaned = raw.replace(Regex("\\s+"), " ").filterNot { it.isISOControl() }.trim()
    return if (cleaned.isEmpty() || cleaned.length > DISPLAY_NAME_MAX) null else cleaned
}

fun firstName(displayName: String?): String? =
    displayName?.trim()?.split(Regex("\\s+"))?.firstOrNull()?.takeIf { it.isNotEmpty() }

fun initialOf(displayName: String?, email: String?): String? {
    fun pick(s: String?): String? = s?.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString()
    return pick(displayName) ?: pick(email)
}

fun isSafeAvatarUrl(url: String?): Boolean =
    url != null && url.length <= AVATAR_URL_MAX && url.startsWith("https://", ignoreCase = true)

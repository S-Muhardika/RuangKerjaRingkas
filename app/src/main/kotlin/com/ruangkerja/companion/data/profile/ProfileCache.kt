package com.ruangkerja.companion.data.profile

import android.content.SharedPreferences

interface ProfileCache {
    fun load(userId: String): UserProfile?
    fun save(userId: String, profile: UserProfile)
    fun clear()
}

internal class PrefsProfileCache(private val prefs: SharedPreferences) : ProfileCache {

    override fun load(userId: String): UserProfile? {
        if (prefs.getString(KEY_USER, null) != userId) return null
        return UserProfile(displayName = prefs.getString(KEY_NAME, null), avatarUrl = prefs.getString(KEY_AVATAR, null))
    }

    override fun save(userId: String, profile: UserProfile) {
        prefs.edit()
            .putString(KEY_USER, userId)
            .putString(KEY_NAME, profile.displayName)
            .putString(KEY_AVATAR, profile.avatarUrl)
            .apply()
    }

    override fun clear() {
        prefs.edit().remove(KEY_USER).remove(KEY_NAME).remove(KEY_AVATAR).apply()
    }

    private companion object {
        const val KEY_USER = "profile_user_id"
        const val KEY_NAME = "profile_display_name"
        const val KEY_AVATAR = "profile_avatar_url"
    }
}

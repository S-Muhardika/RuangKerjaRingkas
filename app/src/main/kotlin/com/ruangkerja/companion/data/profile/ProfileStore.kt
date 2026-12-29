package com.ruangkerja.companion.data.profile

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

interface ProfileStore {
    suspend fun fetch(userId: String): UserProfile?

    suspend fun updateDisplayName(userId: String, name: String)
}

@Serializable
internal class RemoteProfile(
    val id: String,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

internal class SupabaseProfileStore(private val remote: () -> SupabaseClient) : ProfileStore {

    override suspend fun fetch(userId: String): UserProfile? = withContext(Dispatchers.IO) {
        val row = remote().from("profiles").select { filter { eq("id", userId) } }.decodeList<RemoteProfile>().firstOrNull()
        row?.let { UserProfile(displayName = it.displayName, avatarUrl = it.avatarUrl) }
    }

    override suspend fun updateDisplayName(userId: String, name: String) {
        withContext(Dispatchers.IO) {
            remote().from("profiles").update({ set("display_name", name) }) { filter { eq("id", userId) } }
            Unit
        }
    }
}

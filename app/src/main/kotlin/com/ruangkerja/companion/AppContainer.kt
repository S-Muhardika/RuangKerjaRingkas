package com.ruangkerja.companion

import com.ruangkerja.companion.data.sync.NoteImageSync
import com.ruangkerja.companion.network.NoteImageStore
import com.ruangkerja.companion.util.NoteImages
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.ruangkerja.companion.auth.AuthSession
import com.ruangkerja.companion.auth.SupabaseAuthManager
import com.ruangkerja.companion.auth.SupabaseAuthSession
import com.ruangkerja.companion.data.AppRepository
import com.ruangkerja.companion.data.db.LocalStorage
import com.ruangkerja.companion.data.profile.AvatarLoader
import com.ruangkerja.companion.data.profile.AvatarSource
import com.ruangkerja.companion.data.profile.PrefsProfileCache
import com.ruangkerja.companion.data.profile.ProfileCache
import com.ruangkerja.companion.data.profile.ProfileStore
import com.ruangkerja.companion.data.profile.SupabaseProfileStore
import com.ruangkerja.companion.data.sync.CloudSync
import com.ruangkerja.companion.data.sync.FileSyncMetaStore
import com.ruangkerja.companion.data.sync.SyncManager
import com.ruangkerja.companion.data.sync.SyncMetaStore
import com.ruangkerja.companion.network.AiEngine
import com.ruangkerja.companion.network.HttpClients
import com.ruangkerja.companion.network.JinaExtractor
import com.ruangkerja.companion.network.WebContentExtractor
import java.io.File

class AppContainer(private val app: Application) {

    val prefs: SharedPreferences by lazy { app.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

    val syncMeta: SyncMetaStore by lazy { FileSyncMetaStore(app) }

    val repository: AppRepository by lazy { AppRepository(LocalStorage(app), syncMeta) }

    val authSession: AuthSession by lazy { SupabaseAuthSession { prefs } }

    val ai: AiEngine by lazy { AiEngine(app, authSession) }

    val webExtractor: WebContentExtractor by lazy {
        JinaExtractor(apiKey = { if (ai.advancedEnabled) ai.jinaApiKey.ifBlank { null } else null })
    }

    val cloudSync: CloudSync by lazy {
        val images = NoteImageSync(NoteImageStore(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)) {
            java.io.File(app.filesDir, NoteImages.DIR)
        }
        SyncManager(repository, syncMeta, authSession, { SupabaseAuthManager.client }, images)
    }

    val profileStore: ProfileStore by lazy { SupabaseProfileStore { SupabaseAuthManager.client } }
    val profileCache: ProfileCache by lazy { PrefsProfileCache(prefs) }
    val avatarSource: AvatarSource by lazy { AvatarLoader(HttpClients.image, File(app.cacheDir, "avatars")) }
}

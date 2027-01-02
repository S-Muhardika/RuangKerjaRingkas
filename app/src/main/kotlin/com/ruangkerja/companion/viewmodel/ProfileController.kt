package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.util.userMessage
import android.graphics.Bitmap
import com.ruangkerja.companion.auth.AuthUser
import com.ruangkerja.companion.data.profile.AvatarSource
import com.ruangkerja.companion.data.profile.ProfileCache
import com.ruangkerja.companion.data.profile.ProfileStore
import com.ruangkerja.companion.data.profile.UserProfile
import com.ruangkerja.companion.data.profile.firstName as firstNameOf
import com.ruangkerja.companion.data.profile.normalizeDisplayName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class ProfileController(
    private val scope: CoroutineScope,
    private val user: StateFlow<AuthUser?>,
    private val store: ProfileStore,
    private val cache: ProfileCache,
    private val avatars: AvatarSource
) {
    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile

    private val _avatar = MutableStateFlow<Bitmap?>(null)
    val avatar: StateFlow<Bitmap?> = _avatar

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    val greetingName: StateFlow<String?> =
        _profile.map { firstNameOf(it?.displayName) }.stateIn(scope, SharingStarted.Eagerly, null)

    init {
        scope.launch {
            user.map { it?.id }.distinctUntilChanged().collectLatest { id ->
                if (id == null) {
                    _profile.value = null
                } else {
                    _profile.value = cache.load(id)
                    fetchInto(id)
                }
            }
        }
        scope.launch {
            _profile.map { it?.avatarUrl }.distinctUntilChanged().collectLatest { url ->
                _avatar.value = if (url == null) null else avatars.load(url)
            }
        }
    }

    fun refresh() {
        val id = user.value?.id ?: return
        scope.launch { fetchInto(id) }
    }

    private suspend fun fetchInto(id: String) {
        try {
            val remote = store.fetch(id) ?: return
            if (user.value?.id != id) return
            cache.save(id, remote)
            _profile.value = remote
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
        }
    }

    fun saveDisplayName(raw: String) {
        val id = user.value?.id
        if (id == null) {
            _error.value = "Masuk terlebih dahulu untuk menyimpan nama."
            return
        }
        val name = normalizeDisplayName(raw)
        if (name == null) {
            _error.value = "Nama tidak boleh kosong dan paling banyak 80 karakter."
            return
        }
        if (_saving.value) return
        _saving.value = true
        _error.value = null
        scope.launch {
            try {
                store.updateDisplayName(id, name)
                val confirmed = store.fetch(id) ?: throw IllegalStateException("Profil tidak ditemukan di server.")
                if (confirmed.displayName != name) throw IllegalStateException("Server belum menyimpan perubahan.")
                if (user.value?.id == id) {
                    cache.save(id, confirmed)
                    _profile.value = confirmed
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "Nama belum tersimpan. ${userMessage(e, "Periksa koneksi internet lalu coba lagi.")}"
            } finally {
                _saving.value = false
            }
        }
    }

    fun clearError() { _error.value = null }

    fun forget() {
        cache.clear()
        _profile.value = null
        _avatar.value = null
        _error.value = null
    }
}

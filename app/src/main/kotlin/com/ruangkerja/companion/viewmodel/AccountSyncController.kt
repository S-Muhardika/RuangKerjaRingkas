package com.ruangkerja.companion.viewmodel

import android.app.Application
import com.ruangkerja.companion.auth.AuthSession
import com.ruangkerja.companion.auth.AuthUser
import com.ruangkerja.companion.data.sync.CloudSync
import com.ruangkerja.companion.data.sync.SyncResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal class AccountSyncController(
    private val syncManager: CloudSync,
    private val auth: AuthSession,
    private val scope: CoroutineScope,
    private val app: Application
) {
    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser

    init {
        scope.launch(Dispatchers.Default) {
            auth.currentUser.collect { _currentUser.value = it }
        }
    }

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError

    suspend fun awaitUserThenSync() {
        withTimeoutOrNull(3000) { currentUser.filterNotNull().first() }
        syncNow()
    }

    fun signInWithGoogle(context: android.content.Context) = scope.launch {
        _authLoading.value = true
        _authError.value = null
        auth.signInWithGoogle(context)
            .onSuccess {
                awaitUserThenSync()
            }
            .onFailure { _authError.value = it.message ?: "Login gagal." }
        _authLoading.value = false
    }
    fun signOut() = scope.launch { auth.signOut() }

    fun clearSyncState() {
        _lastSyncedAt.value = null
        _accountMismatchEmail.value = null
        _syncError.value = null
    }

    private val _syncLoading = MutableStateFlow(false)
    val syncLoading: StateFlow<Boolean> = _syncLoading
    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError
    private val _lastSyncedAt = MutableStateFlow<Long?>(null)
    val lastSyncedAt: StateFlow<Long?> = _lastSyncedAt
    private val _accountMismatchEmail = MutableStateFlow<String?>(null)
    val accountMismatchEmail: StateFlow<String?> = _accountMismatchEmail

    private fun applySyncResult(result: SyncResult) {
        when (result) {
            is SyncResult.Success -> {
                _lastSyncedAt.value = result.syncedAt
                _accountMismatchEmail.value = null
                result.imageProblem?.let { _syncError.value = it }
            }
            is SyncResult.Failure -> _syncError.value = result.message
            is SyncResult.AccountMismatch -> _accountMismatchEmail.value = result.previousEmail ?: "akun lain"
        }
    }

    fun syncNow() = scope.launch {
        if (currentUser.value == null || _syncLoading.value) return@launch
        _syncLoading.value = true
        _syncError.value = null
        applySyncResult(syncManager.syncNow())
        _syncLoading.value = false
    }

    fun switchAccount() = scope.launch {
        if (currentUser.value == null || _syncLoading.value) return@launch
        _syncLoading.value = true
        _syncError.value = null
        applySyncResult(syncManager.switchAccountAndPullFresh(app.filesDir))
        _syncLoading.value = false
    }
}

package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.sync.CloudSync
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class AccountDeletionController(
    private val scope: CoroutineScope,
    private val cloud: CloudSync,
    private val onDeleted: () -> Unit
) {
    private val _deleting = MutableStateFlow(false)
    val deleting: StateFlow<Boolean> = _deleting

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun delete() {
        if (_deleting.value) return
        _deleting.value = true
        _error.value = null
        scope.launch {
            try {
                val result = cloud.deleteAccount()
                if (result.isSuccess) {
                    onDeleted()
                } else {
                    _error.value = describeFailure(result.exceptionOrNull())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = describeFailure(e)
            } finally {
                _deleting.value = false
            }
        }
    }

    fun clearError() { _error.value = null }

    private fun describeFailure(e: Throwable?): String {
        val detail = e?.message?.takeIf { it.isNotBlank() }
        return "Akun belum terhapus" + (detail?.let { " ($it)" } ?: "") +
            ". Periksa koneksi internet lalu coba lagi."
    }
}

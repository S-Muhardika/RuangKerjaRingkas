package com.ruangkerja.companion.auth

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes

internal fun describeGoogleApiError(e: Exception, fallback: String): String {
    android.util.Log.w("RKRAuth", e.message ?: e.toString())
    return when ((e as? ApiException)?.statusCode) {
        CommonStatusCodes.CANCELED -> "Dibatalkan."
        CommonStatusCodes.NETWORK_ERROR -> "Tidak dapat terhubung. Periksa koneksi internet lalu coba lagi."
        else -> fallback
    }
}

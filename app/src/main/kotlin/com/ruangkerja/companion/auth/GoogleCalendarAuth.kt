package com.ruangkerja.companion.auth

import android.content.Context
import android.content.Intent
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object GoogleCalendarAuth {
    private val CALENDAR_SCOPE = Scope("https://www.googleapis.com/auth/calendar.events")

    sealed class AuthOutcome {
        data class Authorized(val accessToken: String) : AuthOutcome()
        data class NeedsConsent(val intentSenderRequest: IntentSenderRequest) : AuthOutcome()
        data class Failed(val message: String) : AuthOutcome()
    }

    private fun buildRequest() = AuthorizationRequest.builder()
        .setRequestedScopes(listOf(CALENDAR_SCOPE))
        .build()

    suspend fun authorize(context: Context): AuthOutcome = suspendCancellableCoroutine { cont ->
        Identity.getAuthorizationClient(context).authorize(buildRequest())
            .addOnSuccessListener { result ->
                val pendingIntent = result.pendingIntent
                if (result.hasResolution() && pendingIntent != null) {
                    cont.resume(AuthOutcome.NeedsConsent(IntentSenderRequest.Builder(pendingIntent.intentSender).build()))
                } else {
                    val token = result.accessToken
                    cont.resume(if (token != null) AuthOutcome.Authorized(token) else AuthOutcome.Failed("Google tidak mengirim access token."))
                }
            }
            .addOnFailureListener { e -> cont.resume(AuthOutcome.Failed(describeGoogleApiError(e, "Otorisasi Google Calendar gagal. Coba lagi."))) }
    }

    fun resultFromIntent(context: Context, data: Intent?): AuthOutcome {
        if (data == null) return AuthOutcome.Failed("Dibatalkan.")
        return try {
            val result = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data)
            val token = result.accessToken
            if (token != null) AuthOutcome.Authorized(token) else AuthOutcome.Failed("Izin Google Calendar ditolak atau tidak lengkap.")
        } catch (e: Exception) {
            AuthOutcome.Failed(describeGoogleApiError(e, "Gagal membaca hasil izin Google. Coba lagi."))
        }
    }

    suspend fun getAccessTokenSilently(context: Context): String? = suspendCancellableCoroutine { cont ->
        Identity.getAuthorizationClient(context).authorize(buildRequest())
            .addOnSuccessListener { result -> cont.resume(if (result.hasResolution()) null else result.accessToken) }
            .addOnFailureListener { cont.resume(null) }
    }
}

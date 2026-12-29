package com.ruangkerja.companion.auth

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.StateFlow

class SupabaseAuthSession(private val prefs: () -> SharedPreferences) : AuthSession {
    override val currentUser: StateFlow<AuthUser?> get() = SupabaseAuthManager.currentUser

    override suspend fun signInWithGoogle(context: Context): Result<Unit> = SupabaseAuthManager.signInWithGoogle(context)

    override suspend fun signOut() = SupabaseAuthManager.signOut()

    override suspend fun signInWithEmail(email: String, password: String) = SupabaseAuthManager.signInWithEmail(email, password)
    override suspend fun signUpWithEmail(email: String, password: String) = SupabaseAuthManager.signUpWithEmail(email, password)
    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        SupabaseAuthManager.sendPasswordReset(email).also { result ->
            if (result.isSuccess) RecoveryRequest.open(prefs())
        }
    override suspend fun updatePassword(newPassword: String) = SupabaseAuthManager.updatePassword(newPassword)
    override suspend fun signInWithSocial(provider: SocialProvider) = SupabaseAuthManager.signInWithSocial(provider)
}

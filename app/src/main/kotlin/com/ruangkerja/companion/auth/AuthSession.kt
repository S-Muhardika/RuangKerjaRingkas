package com.ruangkerja.companion.auth

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

data class AuthUser(val id: String, val email: String?, val accessToken: String) {
    override fun toString(): String = "AuthUser(id=$id, email=$email, accessToken=***)"
}

interface AuthSession {
    val currentUser: StateFlow<AuthUser?>

    suspend fun signInWithGoogle(context: Context): Result<Unit>

    suspend fun signOut()

    suspend fun signInWithEmail(email: String, password: String): Result<Unit>

    suspend fun signUpWithEmail(email: String, password: String): Result<SignUpOutcome>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun updatePassword(newPassword: String): Result<Unit>

    suspend fun signInWithSocial(provider: SocialProvider): Result<Unit>
}

enum class SocialProvider(val label: String) { Discord("Discord"), Facebook("Facebook") }

enum class SignUpOutcome { SignedIn, ConfirmationRequired }

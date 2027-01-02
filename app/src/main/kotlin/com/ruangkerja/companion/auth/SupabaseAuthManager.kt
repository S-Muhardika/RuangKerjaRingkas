package com.ruangkerja.companion.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.ruangkerja.companion.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.providers.Discord
import io.github.jan.supabase.auth.providers.Facebook
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CancellationException

object SupabaseAuthManager {

    val client by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Auth) {
                scheme = AuthLinks.SCHEME
                host = AuthLinks.HOST
                flowType = FlowType.PKCE
            }
            install(Postgrest)
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val currentUser: StateFlow<AuthUser?> = client.auth.sessionStatus
        .map { status ->
            (status as? SessionStatus.Authenticated)?.session?.let { session ->
                session.user?.let { AuthUser(id = it.id, email = it.email, accessToken = session.accessToken) }
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    suspend fun signInWithGoogle(context: Context): Result<Unit> {
        return try {
            val rawNonce = GoogleNonce.newRaw()
            val googleIdOption = GetSignInWithGoogleOption.Builder(serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .setNonce(GoogleNonce.hashed(rawNonce))
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(context)
            val result = credentialManager.getCredential(request = request, context = context)

            val credential = result.credential
            if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return Result.failure(Exception("Jenis kredensial dari perangkat tidak dikenali."))
            }
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

            client.auth.signInWith(IDToken) {
                idToken = googleIdTokenCredential.idToken
                provider = Google
                this.nonce = rawNonce
            }
            Result.success(Unit)
        } catch (e: GetCredentialException) {
            val chain = generateSequence(e as Throwable) { it.cause }
                .joinToString(" <- ") { it.message ?: it::class.simpleName ?: "?" }
            android.util.Log.w("RKRAuth", "${e.type}: $chain")
            val text = when {
                "[16]" in chain -> "Google menolak akun ini. Periksa akun Google di Pengaturan HP, lalu coba lagi."
                e is GetCredentialCancellationException -> "Login dibatalkan."
                e is NoCredentialException -> "Belum ada akun Google di perangkat ini. Tambahkan akun lewat Pengaturan HP, lalu coba lagi."
                else -> "Login Google gagal. Coba lagi."
            }
            Result.failure(Exception(text))
        } catch (e: GoogleIdTokenParsingException) {
            Result.failure(Exception("Gagal membaca token dari Google. Coba update Google Play Services lalu ulangi."))
        } catch (e: Exception) {
            Result.failure(Exception(describeAuthError(e.message)))
        }
    }

    suspend fun signOut() {
        try {
            client.auth.signOut()
        } catch (_: Exception) {
        }
        AuthLinkEvents.passwordRecovery.value = false
    }

    private inline fun <T> authCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: e::class.simpleName ?: "kesalahan tidak diketahui"))
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> = authCall {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<SignUpOutcome> = authCall {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        if (client.auth.currentSessionOrNull() != null) SignUpOutcome.SignedIn else SignUpOutcome.ConfirmationRequired
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = authCall {
        client.auth.resetPasswordForEmail(email = email)
    }

    suspend fun updatePassword(newPassword: String): Result<Unit> = authCall {
        client.auth.updateUser {
            password = newPassword
        }
    }

    suspend fun signInWithSocial(provider: SocialProvider): Result<Unit> = authCall {
        when (provider) {
            SocialProvider.Discord -> client.auth.signInWith(Discord)
            SocialProvider.Facebook -> client.auth.signInWith(Facebook)
        }
    }

    fun handleDeepLink(intent: android.content.Intent, prefs: android.content.SharedPreferences) {
        val link = intent.dataString
        if (!AuthLinks.isAuthLink(link)) return
        val isRecovery = AuthLinks.isRecovery(link) || RecoveryRequest.isOpen(prefs)
        client.handleDeeplinks(
            intent,
            onSessionSuccess = {
                if (isRecovery) { AuthLinkEvents.passwordRecovery.value = true; RecoveryRequest.clear(prefs) }
            },
            onError = { }
        )
    }
}

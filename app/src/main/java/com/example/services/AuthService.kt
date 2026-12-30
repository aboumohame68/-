package com.example.services

import com.example.model.AuthMode

/**
 * Auth service hook ready for Firebase Auth / Supabase Auth / Google OAuth client ID.
 * Currently operates offline with Guest/Local mode and a clean simulated Google Sign-In stub.
 *
 * DROP-IN LOCATION:
 * - Replace `signInWithGoogle()` with Credential Manager + `GetSignInWithGoogleOption`
 *   (and add your OAuth Web Client ID via the AI Studio Secrets panel / BuildConfig).
 */
interface AuthService {
    suspend fun signInWithGoogle(): Result<AuthAccount>
    suspend fun signInAsGuest(name: String): AuthAccount
    suspend fun signOut()
}

data class AuthAccount(
    val userId: String,
    val displayName: String,
    val email: String,
    val mode: AuthMode,
)

class LocalAuthServiceStub : AuthService {
    override suspend fun signInWithGoogle(): Result<AuthAccount> = Result.success(
        AuthAccount(
            userId = "google_stub_athlete",
            displayName = "Contipline Athlete",
            email = "athlete@contipline.local",
            mode = AuthMode.GOOGLE_STUB,
        ),
    )

    override suspend fun signInAsGuest(name: String): AuthAccount = AuthAccount(
        userId = "local_guest",
        displayName = name.ifBlank { "Athlete" },
        email = "",
        mode = AuthMode.GUEST,
    )

    override suspend fun signOut() = Unit
}

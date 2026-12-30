package com.example.services

import com.example.config.AppConfig
import com.example.model.AuthMode

/**
 * Clean Google Sign-In & Local Guest authentication layer.
 * Reads [AppConfig.googleAuthEnabled] and [AppConfig.googleClientId].
 * Never traps users behind an unconfigured login wall.
 */
sealed interface AuthResult {
    data class Success(val account: AuthAccount) : AuthResult
    data class NotConfigured(val messageAr: String) : AuthResult
}

data class AuthAccount(
    val userId: String,
    val displayName: String,
    val email: String,
    val mode: AuthMode,
)

class ContiplineAuthService {

    val isGoogleConfigured: Boolean
        get() = AppConfig.googleAuthEnabled && AppConfig.googleClientId.isNotBlank()

    fun signInWithGoogle(): AuthResult {
        if (!isGoogleConfigured) {
            return AuthResult.NotConfigured(
                "ربط حساب Google غير مفعّل بعد في إعدادات المشروع. يمكنك المتابعة الآن بحساب محلي وحفظ كامل تقدمك على الهاتف.",
            )
        }
        // Drop-in point: wire Jetpack Credential Manager + GetSignInWithGoogleOption here.
        return AuthResult.Success(
            AuthAccount(
                userId = "google_user",
                displayName = "رياضي Contipline",
                email = "athlete@contipline.app",
                mode = AuthMode.GOOGLE_STUB,
            ),
        )
    }

    fun signInAsGuest(name: String): AuthAccount = AuthAccount(
        userId = "local_guest",
        displayName = name.trim(),
        email = "",
        mode = AuthMode.GUEST,
    )
}

package com.example.config

/**
 * Centralized application configuration.
 * Keep secrets and production credentials in AI Studio Secrets / BuildConfig (never hardcoded).
 */
object AppConfig {
    const val APP_NAME = "Contipline"
    const val APP_VERSION = "2.0.0-phase1"

    // --- Auth (Google Sign-In) ---
    /** Set true once Credential Manager + OAuth Web Client ID is configured. */
    const val googleAuthEnabled: Boolean = false
    const val googleClientId: String = ""

    // --- Pre-Workout Ad Gate (Google Play Creator Program compliant: NO live ad SDKs) ---
    const val adsEnabled: Boolean = false
    /** When true, displays a sleek non-blocking 3s test interstitial before starting a new workout. */
    const val testAdMode: Boolean = false
    const val adUnitId: String = ""
    const val adFrequencyCapSeconds: Long = 300L
    const val testAdCountdownSeconds: Int = 3
}

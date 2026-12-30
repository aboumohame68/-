package com.example.services

import com.example.config.AppConfig

/**
 * Decoupled pre-workout interstitial ad gate (Google Play Creator Program COMPLIANT).
 * - When [AppConfig.adsEnabled] is false AND [AppConfig.testAdMode] is false, skips straight
 *   into the workout in 0ms.
 * - When [AppConfig.testAdMode] is true, shows a sleek non-blocking 3-second banner with skip.
 * - Enforces frequency capping so users are never spammed.
 */
class ContiplineAdService {
    private var lastShownAtMs: Long = 0L

    fun shouldShowPreWorkoutAd(): Boolean {
        if (!AppConfig.adsEnabled && !AppConfig.testAdMode) return false
        val now = System.currentTimeMillis()
        if (lastShownAtMs > 0L && (now - lastShownAtMs) < AppConfig.adFrequencyCapSeconds * 1000L) {
            return false
        }
        return true
    }

    fun markAdShown() {
        lastShownAtMs = System.currentTimeMillis()
    }
}

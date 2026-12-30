package com.example.services

/**
 * Centralized Ad Gate service hook (Google Play Creator Program COMPLIANT).
 *
 * IMPORTANT: No live advertising SDK (AdMob/AppLovin/Unity Ads) or AD_ID permission
 * is bundled here so the app remains eligible for the Google Play Creator Program.
 *
 * DROP-IN LOCATION:
 * - If you later opt out of the Creator Program and wire real ads, replace the
 *   SimulatedAdModal trigger inside `MainActivity` / `ContiplineViewModel` with your SDK loader
 *   and configure `frequencyCapSeconds` below.
 */
interface AdService {
    fun shouldShowExerciseAd(exerciseId: String, isAdFree: Boolean): Boolean
    fun markAdShown(exerciseId: String)
}

class SimulatedAdService(
    private val frequencyCapSeconds: Long = 0L,
) : AdService {
    private var lastShownAtMs: Long = 0L
    private val seenIds = mutableSetOf<String>()

    override fun shouldShowExerciseAd(exerciseId: String, isAdFree: Boolean): Boolean {
        if (isAdFree) return false
        val now = System.currentTimeMillis()
        if (frequencyCapSeconds > 0L && (now - lastShownAtMs) < frequencyCapSeconds * 1000L) {
            return false
        }
        return true
    }

    override fun markAdShown(exerciseId: String) {
        lastShownAtMs = System.currentTimeMillis()
        seenIds.add(exerciseId)
    }
}

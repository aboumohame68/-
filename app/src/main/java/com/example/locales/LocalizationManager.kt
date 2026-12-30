package com.example.locales

import android.content.Context
import org.json.JSONObject

/**
 * Runtime JSON-dictionary i18n loader supporting instant language switching
 * (ar RTL, en LTR, fr LTR, es LTR). Add new locales simply by dropping `<code.json>`
 * into `app/src/main/assets/locales/`.
 */
enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean,
) {
    AR("ar", "العربية", true),
    EN("en", "English", false),
    FR("fr", "Français", false),
    ES("es", "Español", false),
}

class LocalizedStrings(
    val language: AppLanguage,
    private val map: Map<String, String>,
    private val fallback: Map<String, String>,
) {
    operator fun get(key: String): String = map[key] ?: fallback[key] ?: key
}

object LocalizationManager {
    private val cache = mutableMapOf<String, Map<String, String>>()

    fun load(context: Context, language: AppLanguage): LocalizedStrings {
        val enFallback = loadMap(context, AppLanguage.EN.code)
        val active = if (language == AppLanguage.EN) enFallback else loadMap(context, language.code)
        return LocalizedStrings(language = language, map = active, fallback = enFallback)
    }

    private fun loadMap(context: Context, code: String): Map<String, String> {
        cache[code]?.let { return it }
        val parsed = runCatching {
            val raw = context.assets.open("locales/$code.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, json.optString(k, k))
                }
            }
        }.getOrDefault(emptyMap())
        cache[code] = parsed
        return parsed
    }
}

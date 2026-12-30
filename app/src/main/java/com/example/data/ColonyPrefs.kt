package com.example.data

import android.content.Context
import com.example.game.AppLanguage

/**
 * Lightweight local preferences for language, audio/haptics toggles, and onboarding flag.
 */
class ColonyPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("ares_colony_prefs", Context.MODE_PRIVATE)

    var language: AppLanguage
        get() {
            val saved = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
            return AppLanguage.entries.find { it.code == saved } ?: AppLanguage.ENGLISH
        }
        set(value) {
            prefs.edit().putString(KEY_LANGUAGE, value.code).apply()
        }

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SOUND, value).apply()
        }

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) {
            prefs.edit().putBoolean(KEY_HAPTICS, value).apply()
        }

    var hasSeenOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) {
            prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()
        }

    companion object {
        private const val KEY_LANGUAGE = "language"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_ONBOARDING = "has_seen_onboarding"
    }
}

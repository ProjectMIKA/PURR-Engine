package com.projectmika.purrtts.locale

import android.app.LocaleManager
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * ✨ PURR LOCALE STORE (v2.14 // Phase B — issue #3, zh-CN localization) ✨
 *
 * WHY: the UI was English-only (issue #3) — a zh-CN system-language user got zero
 * localized strings. This store is the language-selection mechanism for the new
 * Settings ▸ APP_LANGUAGE row:
 *
 * - API 33+: the platform per-app locale manager owns the choice (see
 *   `@xml/locales_config` in the manifest). We write through `LocaleManager` and the
 *   framework recreates Activities automatically. `selectedTag` prefers the system
 *   value, so a choice made in Android System Settings is honored too.
 * - API < 33: the choice lives in `purr_locale_prefs` and is applied by wrapping the
 *   Activity base context in `MainActivity.attachBaseContext` — the caller must
 *   recreate the Activity after `applySelection` (it returns true when needed).
 *
 * Fail-soft laws: unknown API surface or a missing system service never throws — the
 * legacy path (device language, English strings) stays fully functional.
 */
object PurrLocale {

    /** Follow the Android system language (default). */
    const val FOLLOW_SYSTEM = "system"
    const val ENGLISH = "en"
    const val SIMPLIFIED_CHINESE = "zh-CN"

    private const val PREFS_NAME = "purr_locale_prefs"
    private const val PREF_KEY = "app_locale_tag"

    /** Resolved selection: system per-app locale (API 33+) wins, then the stored pref. */
    fun selectedTag(context: Context): String {
        val systemTag = systemPerAppTag(context)
        if (systemTag != null) return systemTag
        return prefs(context).getString(PREF_KEY, FOLLOW_SYSTEM) ?: FOLLOW_SYSTEM
    }

    /**
     * Applies an in-app language selection.
     * @return true when the caller must call [android.app.Activity.recreate] (pre-API-33
     * devices — on API 33+ the platform recreates automatically).
     */
    fun applySelection(context: Context, tag: String): Boolean {
        if (Build.VERSION.SDK_INT >= 33) {
            val manager = context.getSystemService(LocaleManager::class.java) ?: return false
            manager.applicationLocales =
                if (tag == FOLLOW_SYSTEM) LocaleList.getEmptyLocaleList()
                else LocaleList(Locale.forLanguageTag(tag))
            return false
        }
        prefs(context).edit().putString(PREF_KEY, tag).apply()
        return true
    }

    /** Wraps an Activity base context with the stored locale on pre-API-33 devices. */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return base
        val tag = prefs(base).getString(PREF_KEY, FOLLOW_SYSTEM) ?: FOLLOW_SYSTEM
        if (tag == FOLLOW_SYSTEM) return base
        val locale = Locale.forLanguageTag(tag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        return base.createConfigurationContext(config)
    }

    private fun systemPerAppTag(context: Context): String? {
        if (Build.VERSION.SDK_INT < 33) return null
        return runCatching {
            val locales = context.getSystemService(LocaleManager::class.java)?.applicationLocales
            if (locales != null && !locales.isEmpty) locales[0].toLanguageTag() else null
        }.getOrNull()
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}

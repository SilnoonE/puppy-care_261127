package com.example.puppycare

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object LanguageManager {
    private const val KEY_LANGUAGE = "selected_language"

    /**
     * Applies saved in-app language preference if the user explicitly chose one.
     * When not set, Android resolves the device locale (en/ja/zh-rCN) and
     * falls back to default values/ (Korean).
     */
    fun applyLanguage(context: Context) {
        val sharedPref = context.getSharedPreferences(PetHelper.GLOBAL_PREFS, Context.MODE_PRIVATE)
        val savedLanguage = sharedPref.getString(KEY_LANGUAGE, null)
        if (!savedLanguage.isNullOrEmpty()) {
            setLocale(savedLanguage)
        }
    }

    fun setLocale(languageCode: String) {
        val normalizedTag = if (languageCode == "zh") "zh-CN" else languageCode
        val targetLocale = LocaleListCompat.forLanguageTags(normalizedTag)
        if (AppCompatDelegate.getApplicationLocales() != targetLocale) {
            AppCompatDelegate.setApplicationLocales(targetLocale)
        }
    }

    fun saveLanguage(context: Context, languageCode: String) {
        val normalizedTag = if (languageCode == "zh") "zh-CN" else languageCode
        val sharedPref = context.getSharedPreferences(PetHelper.GLOBAL_PREFS, Context.MODE_PRIVATE)
        sharedPref.edit().putString(KEY_LANGUAGE, normalizedTag).apply()
    }

    fun getLanguage(context: Context): String {
        val sharedPref = context.getSharedPreferences(PetHelper.GLOBAL_PREFS, Context.MODE_PRIVATE)
        return sharedPref.getString(KEY_LANGUAGE, "") ?: ""
    }
}

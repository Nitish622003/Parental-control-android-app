package com.example.myapplication

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import java.util.Locale

object LocaleHelper {
    private const val PREFS_NAME = "LocalePrefs"
    private const val KEY_LANG = "selected_language"

    @Suppress("DEPRECATION")
    fun setLocale(context: Context, languageCode: String): Context {
        // Save preference for reliable restoration
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit {
                putString(KEY_LANG, languageCode)
            }

        // Indonesian ISO 639-1 legacy code in Java/Android is "in", modern is "id"
        val actualCode = if (languageCode == "id") "in" else languageCode
        val locale = Locale(actualCode)
        Locale.setDefault(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val languageTags = if (languageCode == "id" || languageCode == "in") "id,in" else languageCode
            runCatching {
                context.getSystemService(LocaleManager::class.java)?.applicationLocales =
                    LocaleList.forLanguageTags(languageTags)
            }
            return context
        } else {
            val resources = context.resources
            val config = resources.configuration
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)
            return context
        }
    }

    fun getCurrentLanguage(context: Context): String {
        val saved = runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANG, null)
        }.getOrNull()
        if (saved != null) return saved

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = runCatching {
                context.getSystemService(LocaleManager::class.java)?.applicationLocales
            }.getOrNull()
            if (locales != null && !locales.isEmpty) {
                val lang = locales.get(0).language
                if (lang == "in") "id" else lang
            } else {
                val defaultLang = Locale.getDefault().language
                if (defaultLang == "in") "id" else defaultLang
            }
        } else {
            val lang = Locale.getDefault().language
            if (lang == "in") "id" else lang
        }
    }
}

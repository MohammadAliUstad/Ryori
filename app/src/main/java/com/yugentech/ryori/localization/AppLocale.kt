package com.yugentech.ryori.localization

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import java.util.Locale

object AppLocale {
    private const val PREFS = "app_locale"
    private const val KEY_TAG = "language_tag"

    fun current(context: Context): AppLanguage? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
            if (locales.isEmpty) null else AppLanguage.fromTag(locales[0].toLanguageTag())
        } else {
            AppLanguage.fromTag(storedTag(context))
        }

    fun set(activity: Activity, language: AppLanguage?) {
        if (current(activity) == language) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                if (language == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(language.tag)
        } else {
            prefs(activity).edit {
                if (language == null) remove(KEY_TAG) else putString(KEY_TAG, language.tag)
            }
            applyInPlace(activity, language?.let { Locale.forLanguageTag(it.tag) } ?: systemLocale(activity))
        }
    }

    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val tag = storedTag(base)
        if (tag == null) {
            Locale.setDefault(systemLocale(base))
            return base
        }
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val configuration = Configuration(base.resources.configuration).apply {
            setLocales(LocaleList(locale))
        }
        return base.createConfigurationContext(configuration)
    }

    fun localized(app: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return app
        val tag = storedTag(app) ?: return app
        val current = app.resources.configuration
        cachedLocalized?.let { if (it.tag == tag && it.base == current) return it.context }
        val configuration = Configuration(current).apply {
            setLocales(LocaleList(Locale.forLanguageTag(tag)))
        }
        return app.createConfigurationContext(configuration).also {
            cachedLocalized = LocalizedContext(tag, Configuration(current), it)
        }
    }

    private class LocalizedContext(val tag: String, val base: Configuration, val context: Context)

    @Volatile
    private var cachedLocalized: LocalizedContext? = null

    fun systemLocale(context: Context): Locale {
        val locales = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).systemLocales
        } else {
            Resources.getSystem().configuration.locales
        }
        return if (locales.isEmpty) Locale.getDefault() else locales[0]
    }

    @Suppress("DEPRECATION")
    private fun applyInPlace(activity: Activity, locale: Locale) {
        Locale.setDefault(locale)
        listOf(activity.resources, activity.applicationContext.resources).distinct().forEach { res ->
            val updated = Configuration(res.configuration).apply {
                setLocales(LocaleList(locale))
            }
            res.updateConfiguration(updated, res.displayMetrics)
        }
        activity.window.decorView.dispatchConfigurationChanged(Configuration(activity.resources.configuration))
    }

    private fun storedTag(context: Context): String? = prefs(context).getString(KEY_TAG, null)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

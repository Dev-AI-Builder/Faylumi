package app.faylumi.core.common

import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import java.util.Locale

object LocaleHelper {
    private const val PREFS_NAME = "faylumi_locale"
    private const val KEY_LANG_TAG = "language_tag"

    fun saveLanguageTag(context: Context, languageTag: String) {
        val safe = sanitizeTag(languageTag)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG_TAG, safe)
            .apply()
    }

    fun readSavedLanguageTag(context: Context): String {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANG_TAG, "system")
        return sanitizeTag(saved ?: "system")
    }

    fun sanitizeTag(tag: String): String = when (tag) {
        "en", "hi", "system" -> tag
        else -> "system"
    }

    fun resolveLocale(languageTag: String): Locale {
        return when (sanitizeTag(languageTag)) {
            "en" -> Locale.forLanguageTag("en")
            "hi" -> Locale.forLanguageTag("hi-IN")
            else -> Locale.getDefault()
        }
    }

    fun applyAppLanguage(context: Context, languageTag: String) {
        val safe = sanitizeTag(languageTag)
        saveLanguageTag(context, safe)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = context.getSystemService(LocaleManager::class.java)
            manager.applicationLocales = if (safe == "system") {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(safe)
            }
        } else {
            val locale = if (safe == "system") {
                Resources.getSystem().configuration.locales.get(0) ?: Locale.getDefault()
            } else {
                Locale.forLanguageTag(safe)
            }
            Locale.setDefault(locale)
        }
    }

    /**
     * Returns a ContextWrapper whose Resources/Configuration use the requested language tag
     * while preserving the underlying Activity chain so casts/unwrapping still succeed.
     */
    fun wrapContext(base: Context, languageTag: String): Context {
        val safe = sanitizeTag(languageTag)
        if (safe == "system") {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                base
            } else {
                val sysLocale = Resources.getSystem().configuration.locales.get(0) ?: Locale.getDefault()
                buildWrappedContext(base, sysLocale)
            }
        }
        val locale = Locale.forLanguageTag(safe)
        return buildWrappedContext(base, locale)
    }

    private fun buildWrappedContext(base: Context, locale: Locale): Context {
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        config.setLayoutDirection(locale)
        val configContext = base.createConfigurationContext(config)
        return LocalizedContextWrapper(base, configContext.resources, configContext.assets)
    }

    private class LocalizedContextWrapper(
        base: Context,
        private val localizedResources: Resources,
        private val localizedAssets: AssetManager
    ) : ContextWrapper(base) {
        override fun getResources(): Resources = localizedResources
        override fun getAssets(): AssetManager = localizedAssets
    }
}

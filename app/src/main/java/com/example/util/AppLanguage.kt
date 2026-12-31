package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

data class AppLanguageOption(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val shortCode: String
)

val APP_LANGUAGE_OPTIONS = listOf(
    AppLanguageOption(code = "en", nativeName = "English", englishName = "English", shortCode = "EN"),
    AppLanguageOption(code = "hi", nativeName = "हिन्दी", englishName = "Hindi", shortCode = "HI"),
    AppLanguageOption(code = "bn", nativeName = "বাংলা", englishName = "Bengali", shortCode = "BN"),
    AppLanguageOption(code = "ta", nativeName = "தமிழ்", englishName = "Tamil", shortCode = "TA"),
    AppLanguageOption(code = "te", nativeName = "తెలుగు", englishName = "Telugu", shortCode = "TE"),
    AppLanguageOption(code = "es", nativeName = "Español", englishName = "Spanish", shortCode = "ES"),
    AppLanguageOption(code = "zh", nativeName = "中文", englishName = "Chinese", shortCode = "ZH"),
    AppLanguageOption(code = "ja", nativeName = "日本語", englishName = "Japanese", shortCode = "JA")
)

fun findAppLanguage(code: String): AppLanguageOption {
    val clean = code.trim().lowercase()
    return APP_LANGUAGE_OPTIONS.firstOrNull { it.code == clean } ?: APP_LANGUAGE_OPTIONS.first()
}

fun buildLocalizedConfiguration(baseConfig: Configuration, languageCode: String): Configuration {
    val locale = Locale.forLanguageTag(findAppLanguage(languageCode).code)
    return Configuration(baseConfig).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
}

/**
 * Wraps the base context so [Context.getResources] serves strings for [languageCode]
 * while keeping [baseContext] intact for [findActivity] unwrapping (e.g., Credential Manager
 * and screen orientation control).
 */
fun Context.wrapWithLocale(languageCode: String): Context {
    val targetConfig = buildLocalizedConfiguration(resources.configuration, languageCode)
    val configContext = createConfigurationContext(targetConfig)
    val localizedResources: Resources = configContext.resources
    return object : ContextWrapper(this) {
        override fun getResources(): Resources = localizedResources
        override fun getAssets() = localizedResources.assets
    }
}

tailrec fun Context?.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

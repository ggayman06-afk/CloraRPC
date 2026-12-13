package com.clora.rpc

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** In-app language: "" follows the device, otherwise "ar" or "en". */
object Language {
    private fun prefs(context: Context) = context.getSharedPreferences("language", Context.MODE_PRIVATE)

    fun get(context: Context): String = prefs(context).getString("tag", "").orEmpty()

    fun set(context: Context, tag: String) = prefs(context).edit().putString("tag", tag).apply()

    fun wrap(base: Context): Context {
        val tag = get(base)
        if (tag.isEmpty()) return base
        val config = Configuration(base.resources.configuration)
        val locale = Locale.forLanguageTag(tag)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}

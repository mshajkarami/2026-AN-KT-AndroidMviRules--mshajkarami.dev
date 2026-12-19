package dev.mshajkarami.utils

import android.content.Context
import android.content.res.Configuration
import android.view.View
import android.view.Window
import java.util.Locale

/**
 * Enforces strict Persian (fa-IR) RTL locale and window layout direction
 * across attachBaseContext(), onCreate(), and onConfigurationChanged().
 */
object PersianLocaleHelper {

    private val persianLocale = Locale("fa", "IR")

    fun wrapContext(base: Context): Context {
        Locale.setDefault(persianLocale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(persianLocale)
        config.setLayoutDirection(persianLocale)
        return base.createConfigurationContext(config)
    }

    fun applyResourcesRtl(context: Context) {
        Locale.setDefault(persianLocale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(persianLocale)
        config.setLayoutDirection(persianLocale)
        @Suppress("DEPRECATION")
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    fun applyWindowRtl(window: Window) {
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
    }
}

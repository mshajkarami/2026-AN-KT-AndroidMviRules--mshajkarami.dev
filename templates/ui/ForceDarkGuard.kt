package dev.mshajkarami.utils

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.view.Window

/**
 * Prevents OEM OS Force-Dark engines (especially Xiaomi MIUI / HyperOS) from
 * blindly inverting Light-mode surfaces and TextField colors when OS Dark Mode is ON.
 * Call `disableForceDark(window)` in Activity.onCreate() and onResume().
 */
object ForceDarkGuard {

    fun resolveAppDarkTheme(themeMode: String, systemIsDark: Boolean): Boolean = when (themeMode.lowercase()) {
        "dark" -> true
        "light" -> false
        else -> systemIsDark
    }

    fun disableForceDark(window: Window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
            window.decorView.findViewById<View>(android.R.id.content)?.isForceDarkAllowed = false
        }
    }

    fun applyThemeWindowSurface(
        window: Window,
        isDark: Boolean,
        darkCanvasColor: Int = Color.parseColor("#0B0F17"),
        lightCanvasColor: Int = Color.WHITE
    ) {
        disableForceDark(window)
        window.setBackgroundDrawable(ColorDrawable(if (isDark) darkCanvasColor else lightCanvasColor))
    }
}

package com.masud.uniqueisland.ui

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * How the app's own screens look (never the island): Light / Dark / System, the liquid glass look, Material You and
 * the accent colour the palette is grown from. Kept in its own small preferences file so the island settings, their
 * backup and the island engine stay untouched.
 */
data class AppThemeSettings(
    val themeMode: String = MODE_SYSTEM,
    val liquidGlass: Boolean = true,
    val materialYou: Boolean = false,
    val accentColor: Long = DEFAULT_ACCENT,
) {
    companion object {
        const val MODE_SYSTEM = "system"
        const val MODE_LIGHT = "light"
        const val MODE_DARK = "dark"
        const val DEFAULT_ACCENT = 0xFF4A8CFFL
    }
}

object AppThemePrefs {
    private const val FILE = "app_theme"
    private const val KEY_MODE = "theme_mode"
    private const val KEY_GLASS = "liquid_glass"
    private const val KEY_YOU = "material_you"
    private const val KEY_ACCENT = "accent_color"

    private var prefs: SharedPreferences? = null
    private val _state = MutableStateFlow(AppThemeSettings())
    val state: StateFlow<AppThemeSettings> = _state.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs = p
        val d = AppThemeSettings()
        _state.value = AppThemeSettings(
            themeMode = p.getString(KEY_MODE, d.themeMode) ?: d.themeMode,
            liquidGlass = p.getBoolean(KEY_GLASS, d.liquidGlass),
            materialYou = p.getBoolean(KEY_YOU, d.materialYou),
            accentColor = p.getLong(KEY_ACCENT, d.accentColor),
        )
    }

    fun update(change: AppThemeSettings.() -> AppThemeSettings) {
        val next = _state.value.change()
        _state.value = next
        prefs?.edit()
            ?.putString(KEY_MODE, next.themeMode)
            ?.putBoolean(KEY_GLASS, next.liquidGlass)
            ?.putBoolean(KEY_YOU, next.materialYou)
            ?.putLong(KEY_ACCENT, next.accentColor)
            ?.apply()
    }
}

package com.example.ui.theme

import android.content.Context
import android.content.SharedPreferences
import com.example.data.models.ColorThemePreset
import com.example.data.models.FontScalePreference
import com.example.data.models.ThemeMode
import com.example.data.models.UserAppearancePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object ThemeManager {
    private const val PREFS_NAME = "msc_appearance_preferences"
    private const val KEY_THEME_MODE = "key_theme_mode"
    private const val KEY_COLOR_THEME = "key_color_theme"
    private const val KEY_USE_DYNAMIC = "key_use_dynamic"
    private const val KEY_FONT_SCALE = "key_font_scale"
    private const val KEY_REDUCE_MOTION = "key_reduce_motion"
    private const val KEY_COMPACT_MODE = "key_compact_mode"

    private var sharedPreferences: SharedPreferences? = null

    private val _preferences = MutableStateFlow(UserAppearancePreferences())
    val preferences: StateFlow<UserAppearancePreferences> = _preferences.asStateFlow()

    fun initialize(context: Context) {
        if (sharedPreferences == null) {
            sharedPreferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadFromPreferences()
        }
    }

    private fun loadFromPreferences() {
        val prefs = sharedPreferences ?: return
        val themeModeStr = prefs.getString(KEY_THEME_MODE, ThemeMode.LIGHT.name) ?: ThemeMode.LIGHT.name
        val colorThemeStr = prefs.getString(KEY_COLOR_THEME, ColorThemePreset.MAHARASHTRA_BLUE.name) ?: ColorThemePreset.MAHARASHTRA_BLUE.name
        val fontScaleStr = prefs.getString(KEY_FONT_SCALE, FontScalePreference.DEFAULT.name) ?: FontScalePreference.DEFAULT.name
        val useDynamic = prefs.getBoolean(KEY_USE_DYNAMIC, false)
        val reduceMotion = prefs.getBoolean(KEY_REDUCE_MOTION, false)
        val compactMode = prefs.getBoolean(KEY_COMPACT_MODE, false)

        val themeMode = runCatching { ThemeMode.valueOf(themeModeStr) }.getOrDefault(ThemeMode.LIGHT)
        val colorTheme = runCatching { ColorThemePreset.valueOf(colorThemeStr) }.getOrDefault(ColorThemePreset.MAHARASHTRA_BLUE)
        val fontScale = runCatching { FontScalePreference.valueOf(fontScaleStr) }.getOrDefault(FontScalePreference.DEFAULT)

        _preferences.value = UserAppearancePreferences(
            themeMode = themeMode,
            selectedColorTheme = colorTheme,
            useDynamicColors = useDynamic,
            fontScalePreference = fontScale,
            reduceMotion = reduceMotion,
            compactMode = compactMode
        )
    }

    private fun saveToPreferences(prefs: UserAppearancePreferences) {
        sharedPreferences?.edit()?.apply {
            putString(KEY_THEME_MODE, prefs.themeMode.name)
            putString(KEY_COLOR_THEME, prefs.selectedColorTheme.name)
            putString(KEY_FONT_SCALE, prefs.fontScalePreference.name)
            putBoolean(KEY_USE_DYNAMIC, prefs.useDynamicColors)
            putBoolean(KEY_REDUCE_MOTION, prefs.reduceMotion)
            putBoolean(KEY_COMPACT_MODE, prefs.compactMode)
            apply()
        }
    }

    fun updatePreferences(newPreferences: UserAppearancePreferences) {
        _preferences.value = newPreferences
        saveToPreferences(newPreferences)
    }

    fun setThemeMode(mode: ThemeMode) {
        _preferences.update { it.copy(themeMode = mode) }
        saveToPreferences(_preferences.value)
    }

    fun setColorTheme(theme: ColorThemePreset) {
        _preferences.update { it.copy(selectedColorTheme = theme) }
        saveToPreferences(_preferences.value)
    }

    fun setUseDynamicColors(enabled: Boolean) {
        _preferences.update { it.copy(useDynamicColors = enabled) }
        saveToPreferences(_preferences.value)
    }

    fun setFontScale(scale: FontScalePreference) {
        _preferences.update { it.copy(fontScalePreference = scale) }
        saveToPreferences(_preferences.value)
    }

    fun setReduceMotion(enabled: Boolean) {
        _preferences.update { it.copy(reduceMotion = enabled) }
        saveToPreferences(_preferences.value)
    }

    fun setCompactMode(enabled: Boolean) {
        _preferences.update { it.copy(compactMode = enabled) }
        saveToPreferences(_preferences.value)
    }

    fun resetToDefaults() {
        val defaultPrefs = UserAppearancePreferences(
            themeMode = ThemeMode.DARK,
            selectedColorTheme = ColorThemePreset.MAHARASHTRA_BLUE,
            useDynamicColors = false,
            fontScalePreference = FontScalePreference.DEFAULT,
            reduceMotion = false,
            compactMode = false
        )
        _preferences.value = defaultPrefs
        saveToPreferences(defaultPrefs)
    }
}

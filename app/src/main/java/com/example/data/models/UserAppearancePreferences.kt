package com.example.data.models

enum class ThemeMode(val title: String) {
    LIGHT("Light"),
    DARK("Dark"),
    FOLLOW_SYSTEM("System")
}

enum class ColorThemePreset(
    val title: String,
    val description: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val bgHex: Long
) {
    MAHARASHTRA_BLUE(
        title = "Maharashtra Blue",
        description = "Official identity blue with saffron energy",
        primaryHex = 0xFF2563EB,
        secondaryHex = 0xFFF97316,
        bgHex = 0xFF0A0E17
    ),
    ROYAL_PURPLE(
        title = "Royal Purple",
        description = "Academic excellence & AI innovation",
        primaryHex = 0xFF8B5CF6,
        secondaryHex = 0xFFEC4899,
        bgHex = 0xFF0F0C20
    ),
    GROWTH_GREEN(
        title = "Growth Green",
        description = "Career development & opportunity vitality",
        primaryHex = 0xFF10B981,
        secondaryHex = 0xFFF59E0B,
        bgHex = 0xFF081711
    ),
    SUNRISE_ORANGE(
        title = "Sunrise Orange",
        description = "Warm, vibrant & youth-focused energy",
        primaryHex = 0xFFF97316,
        secondaryHex = 0xFF3B82F6,
        bgHex = 0xFF180D05
    ),
    CRIMSON_RED(
        title = "Crimson Red",
        description = "Bold, dynamic & high-contrast leadership",
        primaryHex = 0xFFEF4444,
        secondaryHex = 0xFFF59E0B,
        bgHex = 0xFF190909
    ),
    TEAL(
        title = "Teal",
        description = "Calm, modern & technological clarity",
        primaryHex = 0xFF14B8A6,
        secondaryHex = 0xFF6366F1,
        bgHex = 0xFF041516
    ),
    MIDNIGHT(
        title = "Midnight",
        description = "OLED deep dark with cyan accents",
        primaryHex = 0xFF38BDF8,
        secondaryHex = 0xFF818CF8,
        bgHex = 0xFF020408
    ),
    DYNAMIC_SYSTEM(
        title = "Dynamic Material",
        description = "Matches device wallpaper palette (Android 12+)",
        primaryHex = 0xFF2563EB,
        secondaryHex = 0xFFF97316,
        bgHex = 0xFF0A0E17
    )
}

enum class FontScalePreference(val title: String, val scaleFactor: Float) {
    SMALL("Small", 0.85f),
    DEFAULT("Default", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra Large", 1.3f)
}

data class UserAppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val selectedColorTheme: ColorThemePreset = ColorThemePreset.MAHARASHTRA_BLUE,
    val useDynamicColors: Boolean = false,
    val fontScalePreference: FontScalePreference = FontScalePreference.DEFAULT,
    val reduceMotion: Boolean = false,
    val compactMode: Boolean = false
)

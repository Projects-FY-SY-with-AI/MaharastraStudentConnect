package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.data.models.ColorThemePreset

object ThemePresets {

    // 1. MAHARASHTRA BLUE (Default)
    val MaharashtraBlueDark: ColorScheme = darkColorScheme(
        primary = Color(0xFF2563EB),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF1E293B),
        onPrimaryContainer = Color(0xFFF1F5F9),
        secondary = Color(0xFFF97316),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF2D1F16),
        onSecondaryContainer = Color(0xFFFED7AA),
        tertiary = Color(0xFF10B981),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF0A0E17),
        onBackground = Color(0xFFF1F5F9),
        surface = Color(0xFF161F30),
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = Color(0xFF1E293B),
        onSurfaceVariant = Color(0xFF94A3B8),
        outline = Color(0xFF1E293B),
        outlineVariant = Color(0xFF334155),
        error = Color(0xFFEF4444),
        onError = Color(0xFFFFFFFF)
    )

    val MaharashtraBlueLight: ColorScheme = lightColorScheme(
        primary = Color(0xFF1D4ED8),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E3A8A),
        secondary = Color(0xFFEA580C),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF9A3412),
        tertiary = Color(0xFF059669),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF8FAFC),
        onBackground = Color(0xFF0F172A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0F172A),
        surfaceVariant = Color(0xFFF1F5F9),
        onSurfaceVariant = Color(0xFF475569),
        outline = Color(0xFFCBD5E1),
        outlineVariant = Color(0xFFE2E8F0),
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF)
    )

    // 2. ROYAL PURPLE
    val RoyalPurpleDark: ColorScheme = darkColorScheme(
        primary = Color(0xFF8B5CF6),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF2E1065),
        onPrimaryContainer = Color(0xFFEDE9FE),
        secondary = Color(0xFFEC4899),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF500724),
        onSecondaryContainer = Color(0xFFFCE7F3),
        tertiary = Color(0xFF06B6D4),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF0F0C20),
        onBackground = Color(0xFFF5F3FF),
        surface = Color(0xFF1B1633),
        onSurface = Color(0xFFF5F3FF),
        surfaceVariant = Color(0xFF282046),
        onSurfaceVariant = Color(0xFFA78BFA),
        outline = Color(0xFF3B2D64),
        outlineVariant = Color(0xFF4C3A82),
        error = Color(0xFFEF4444),
        onError = Color(0xFFFFFFFF)
    )

    val RoyalPurpleLight: ColorScheme = lightColorScheme(
        primary = Color(0xFF7C3AED),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF4C1D95),
        secondary = Color(0xFFDB2777),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFCE7F3),
        onSecondaryContainer = Color(0xFF831843),
        tertiary = Color(0xFF0891B2),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFAF5FF),
        onBackground = Color(0xFF1E1B4B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1E1B4B),
        surfaceVariant = Color(0xFFF3E8FF),
        onSurfaceVariant = Color(0xFF6B21A8),
        outline = Color(0xFFD8B4FE),
        outlineVariant = Color(0xFFE9D5FF),
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF)
    )

    // 3. GROWTH GREEN
    val GrowthGreenDark: ColorScheme = darkColorScheme(
        primary = Color(0xFF10B981),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF064E3B),
        onPrimaryContainer = Color(0xFFD1FAE5),
        secondary = Color(0xFFF59E0B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF451A03),
        onSecondaryContainer = Color(0xFFFEF3C7),
        tertiary = Color(0xFF3B82F6),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF081711),
        onBackground = Color(0xFFECFDF5),
        surface = Color(0xFF11261D),
        onSurface = Color(0xFFECFDF5),
        surfaceVariant = Color(0xFF193B2D),
        onSurfaceVariant = Color(0xFF6EE7B7),
        outline = Color(0xFF1F4D3C),
        outlineVariant = Color(0xFF2C6852),
        error = Color(0xFFEF4444),
        onError = Color(0xFFFFFFFF)
    )

    val GrowthGreenLight: ColorScheme = lightColorScheme(
        primary = Color(0xFF059669),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFFD97706),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
        tertiary = Color(0xFF2563EB),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF0FDF4),
        onBackground = Color(0xFF064E3B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF064E3B),
        surfaceVariant = Color(0xFFDCFCE7),
        onSurfaceVariant = Color(0xFF047857),
        outline = Color(0xFFA7F3D0),
        outlineVariant = Color(0xFFD1FAE5),
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF)
    )

    // 4. SUNRISE ORANGE
    val SunriseOrangeDark: ColorScheme = darkColorScheme(
        primary = Color(0xFFF97316),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF431407),
        onPrimaryContainer = Color(0xFFFFEDD5),
        secondary = Color(0xFF3B82F6),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF1E293B),
        onSecondaryContainer = Color(0xFFDBEAFE),
        tertiary = Color(0xFF10B981),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF180D05),
        onBackground = Color(0xFFFFF7ED),
        surface = Color(0xFF27150A),
        onSurface = Color(0xFFFFF7ED),
        surfaceVariant = Color(0xFF3A2113),
        onSurfaceVariant = Color(0xFFFDBA74),
        outline = Color(0xFF5A341E),
        outlineVariant = Color(0xFF764529),
        error = Color(0xFFEF4444),
        onError = Color(0xFFFFFFFF)
    )

    val SunriseOrangeLight: ColorScheme = lightColorScheme(
        primary = Color(0xFFEA580C),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFEDD5),
        onPrimaryContainer = Color(0xFF7C2D12),
        secondary = Color(0xFF2563EB),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDBEAFE),
        onSecondaryContainer = Color(0xFF1E3A8A),
        tertiary = Color(0xFF059669),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFFF7ED),
        onBackground = Color(0xFF431407),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF431407),
        surfaceVariant = Color(0xFFFFEDD5),
        onSurfaceVariant = Color(0xFF9A3412),
        outline = Color(0xFFFED7AA),
        outlineVariant = Color(0xFFFFEAD5),
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF)
    )

    // 5. CRIMSON RED
    val CrimsonRedDark: ColorScheme = darkColorScheme(
        primary = Color(0xFFEF4444),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF450A0A),
        onPrimaryContainer = Color(0xFFFEE2E2),
        secondary = Color(0xFFF59E0B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF451A03),
        onSecondaryContainer = Color(0xFFFEF3C7),
        tertiary = Color(0xFF8B5CF6),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF190909),
        onBackground = Color(0xFFFEF2F2),
        surface = Color(0xFF261010),
        onSurface = Color(0xFFFEF2F2),
        surfaceVariant = Color(0xFF3B1919),
        onSurfaceVariant = Color(0xFFFCA5A5),
        outline = Color(0xFF5C2525),
        outlineVariant = Color(0xFF783333),
        error = Color(0xFFEF4444),
        onError = Color(0xFFFFFFFF)
    )

    val CrimsonRedLight: ColorScheme = lightColorScheme(
        primary = Color(0xFFDC2626),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFEE2E2),
        onPrimaryContainer = Color(0xFF7F1D1D),
        secondary = Color(0xFFD97706),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
        tertiary = Color(0xFF7C3AED),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFEF2F2),
        onBackground = Color(0xFF450A0A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF450A0A),
        surfaceVariant = Color(0xFFFEE2E2),
        onSurfaceVariant = Color(0xFF991B1B),
        outline = Color(0xFFFECACA),
        outlineVariant = Color(0xFFFEE2E2),
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF)
    )

    // 6. TEAL
    val TealDark: ColorScheme = darkColorScheme(
        primary = Color(0xFF14B8A6),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF042F2E),
        onPrimaryContainer = Color(0xFFCCFBF1),
        secondary = Color(0xFF6366F1),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF1E1B4B),
        onSecondaryContainer = Color(0xFFE0E7FF),
        tertiary = Color(0xFFF59E0B),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF041516),
        onBackground = Color(0xFFF0FDFA),
        surface = Color(0xFF0A2224),
        onSurface = Color(0xFFF0FDFA),
        surfaceVariant = Color(0xFF123438),
        onSurfaceVariant = Color(0xFF5EEAD4),
        outline = Color(0xFF1B494E),
        outlineVariant = Color(0xFF26646B),
        error = Color(0xFFEF4444),
        onError = Color(0xFFFFFFFF)
    )

    val TealLight: ColorScheme = lightColorScheme(
        primary = Color(0xFF0D9488),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFCCFBF1),
        onPrimaryContainer = Color(0xFF115E59),
        secondary = Color(0xFF4F46E5),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE0E7FF),
        onSecondaryContainer = Color(0xFF312E81),
        tertiary = Color(0xFFD97706),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF0FDFA),
        onBackground = Color(0xFF042F2E),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF042F2E),
        surfaceVariant = Color(0xFFCCFBF1),
        onSurfaceVariant = Color(0xFF0F766E),
        outline = Color(0xFF99F6E4),
        outlineVariant = Color(0xFFCCFBF1),
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF)
    )

    // 7. MIDNIGHT (OLED)
    val MidnightDark: ColorScheme = darkColorScheme(
        primary = Color(0xFF38BDF8),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF0C1929),
        onPrimaryContainer = Color(0xFFE0F2FE),
        secondary = Color(0xFF818CF8),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF141432),
        onSecondaryContainer = Color(0xFFE0E7FF),
        tertiary = Color(0xFF34D399),
        onTertiary = Color(0xFF000000),
        background = Color(0xFF020408),
        onBackground = Color(0xFFF8FAFC),
        surface = Color(0xFF090D16),
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = Color(0xFF121826),
        onSurfaceVariant = Color(0xFF7DD3FC),
        outline = Color(0xFF1E293B),
        outlineVariant = Color(0xFF334155),
        error = Color(0xFFF87171),
        onError = Color(0xFF000000)
    )

    val MidnightLight: ColorScheme = lightColorScheme(
        primary = Color(0xFF0284C7),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE0F2FE),
        onPrimaryContainer = Color(0xFF075985),
        secondary = Color(0xFF6366F1),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE0E7FF),
        onSecondaryContainer = Color(0xFF3730A3),
        tertiary = Color(0xFF059669),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF1F5F9),
        onBackground = Color(0xFF020408),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF020408),
        surfaceVariant = Color(0xFFE2E8F0),
        onSurfaceVariant = Color(0xFF0369A1),
        outline = Color(0xFFBAE6FD),
        outlineVariant = Color(0xFFE0F2FE),
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF)
    )

    fun getColorScheme(preset: ColorThemePreset, isDark: Boolean): ColorScheme {
        return when (preset) {
            ColorThemePreset.MAHARASHTRA_BLUE, ColorThemePreset.DYNAMIC_SYSTEM ->
                if (isDark) MaharashtraBlueDark else MaharashtraBlueLight
            ColorThemePreset.ROYAL_PURPLE ->
                if (isDark) RoyalPurpleDark else RoyalPurpleLight
            ColorThemePreset.GROWTH_GREEN ->
                if (isDark) GrowthGreenDark else GrowthGreenLight
            ColorThemePreset.SUNRISE_ORANGE ->
                if (isDark) SunriseOrangeDark else SunriseOrangeLight
            ColorThemePreset.CRIMSON_RED ->
                if (isDark) CrimsonRedDark else CrimsonRedLight
            ColorThemePreset.TEAL ->
                if (isDark) TealDark else TealLight
            ColorThemePreset.MIDNIGHT ->
                if (isDark) MidnightDark else MidnightLight
        }
    }
}

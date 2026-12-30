package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeMode

/**
 * Handcrafted matte neutral design tokens inspired by Apple Fitness+ / Hevy / Strong.
 * Zero neon cyberpunk gradients, zero heavy blurs, single crisp Athletic Lime primary accent.
 */
data class ContiplinePalette(
    val isLight: Boolean,
    val background: Color,
    val cardSurface: Color,
    val groupedRowSurface: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnAccent: Color,
    val limeAccent: Color,
    val signalOrange: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
)

object ContiplineThemes {
    val DarkMatte = ContiplinePalette(
        isLight = false,
        background = Color(0xFF0C0E12),
        cardSurface = Color(0xFF161922),
        groupedRowSurface = Color(0xFF1C202B),
        divider = Color(0x14FFFFFF), // rgba(255,255,255,0.08)
        textPrimary = Color(0xFFF5F7FA),
        textSecondary = Color(0xFF949BA8),
        textOnAccent = Color(0xFF0C0E12),
        limeAccent = Color(0xFFC8F135),
        signalOrange = Color(0xFFFF5A26),
        success = Color(0xFF34D399),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFEF4444),
    )

    val LightStudio = ContiplinePalette(
        isLight = true,
        background = Color(0xFFF2F4F7),
        cardSurface = Color(0xFFFFFFFF),
        groupedRowSurface = Color(0xFFEBEFF5),
        divider = Color(0x140C0E12),
        textPrimary = Color(0xFF11141B),
        textSecondary = Color(0xFF5D6574),
        textOnAccent = Color(0xFF0C0E12),
        limeAccent = Color(0xFFB5DF24),
        signalOrange = Color(0xFFE94D1A),
        success = Color(0xFF10B981),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626),
    )

    fun resolve(mode: AppThemeMode): ContiplinePalette = when (mode) {
        AppThemeMode.DARK_MATTE -> DarkMatte
        AppThemeMode.LIGHT_STUDIO -> LightStudio
    }

    /** Crisp semantic color per muscle group for badges & 3D highlights. */
    fun muscleColor(muscleId: String?): Color = when (muscleId) {
        "chest" -> Color(0xFFFF5A26)
        "back" -> Color(0xFF3B82F6)
        "shoulders" -> Color(0xFFF59E0B)
        "arms" -> Color(0xFFA855F7)
        "core" -> Color(0xFF14B8A6)
        "quads" -> Color(0xFFC8F135)
        "glutes" -> Color(0xFFEC4899)
        "hamstrings" -> Color(0xFFFACC15)
        "calves" -> Color(0xFFFB923C)
        else -> Color(0xFFC8F135)
    }
}

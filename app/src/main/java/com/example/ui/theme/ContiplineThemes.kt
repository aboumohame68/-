package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.ThemePresetId

data class ContiplinePalette(
    val id: ThemePresetId,
    val isLight: Boolean,
    val background: Color,
    val scrimTint: Color,
    val surfaceGlass: Color,
    val surfaceElevated: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val metallicBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
)

object ContiplineThemes {
    private val presets: Map<ThemePresetId, ContiplinePalette> = mapOf(
        ThemePresetId.WARM_STEEL_AMBER to ContiplinePalette(
            id = ThemePresetId.WARM_STEEL_AMBER,
            isLight = false,
            background = Color(0xFF1A1614),
            scrimTint = Color(0xAA231B16),
            surfaceGlass = Color(0xCC241E1B),
            surfaceElevated = Color(0xE0302823),
            primaryAccent = Color(0xFFE59A3C),
            secondaryAccent = Color(0xFFC27630),
            metallicBorder = Color(0xFF5A4B3E),
            textPrimary = Color(0xFFF6EFE8),
            textSecondary = Color(0xFFC6B8AA),
            success = Color(0xFF56B87F),
            warning = Color(0xFFEBAA42),
            danger = Color(0xFFE05A4E),
        ),
        ThemePresetId.OLYMPIC_BRONZE to ContiplinePalette(
            id = ThemePresetId.OLYMPIC_BRONZE,
            isLight = false,
            background = Color(0xFF1C1A19),
            scrimTint = Color(0xAA27211D),
            surfaceGlass = Color(0xCC282320),
            surfaceElevated = Color(0xE0362F2A),
            primaryAccent = Color(0xFFD18E56),
            secondaryAccent = Color(0xFF8C929A),
            metallicBorder = Color(0xFF5F564F),
            textPrimary = Color(0xFFF4EFEA),
            textSecondary = Color(0xFFC2BAB2),
            success = Color(0xFF59B387),
            warning = Color(0xFFE3A64F),
            danger = Color(0xFFDC5E52),
        ),
        ThemePresetId.TITANIUM_NAVY to ContiplinePalette(
            id = ThemePresetId.TITANIUM_NAVY,
            isLight = false,
            background = Color(0xFF131B26),
            scrimTint = Color(0xAD131E2D),
            surfaceGlass = Color(0xCC1B2636),
            surfaceElevated = Color(0xE0253348),
            primaryAccent = Color(0xFF63C5F2),
            secondaryAccent = Color(0xFF4582B5),
            metallicBorder = Color(0xFF415975),
            textPrimary = Color(0xFFEDF4FA),
            textSecondary = Color(0xFFACC0D4),
            success = Color(0xFF4CC694),
            warning = Color(0xFFF0B454),
            danger = Color(0xFFEA6767),
        ),
        ThemePresetId.CRIMSON_CONCRETE to ContiplinePalette(
            id = ThemePresetId.CRIMSON_CONCRETE,
            isLight = false,
            background = Color(0xFF1B1516),
            scrimTint = Color(0xAD26191A),
            surfaceGlass = Color(0xCC251B1D),
            surfaceElevated = Color(0xE0342427),
            primaryAccent = Color(0xFFDF414A),
            secondaryAccent = Color(0xFFAB2C35),
            metallicBorder = Color(0xFF5D4044),
            textPrimary = Color(0xFFF7EFEF),
            textSecondary = Color(0xFFC9B4B6),
            success = Color(0xFF52B882),
            warning = Color(0xFFEAA444),
            danger = Color(0xFFFF5964),
        ),
        ThemePresetId.EMERALD_IRON to ContiplinePalette(
            id = ThemePresetId.EMERALD_IRON,
            isLight = false,
            background = Color(0xFF141C19),
            scrimTint = Color(0xAD14221D),
            surfaceGlass = Color(0xCC1C2924),
            surfaceElevated = Color(0xE0263831),
            primaryAccent = Color(0xFF3EC48E),
            secondaryAccent = Color(0xFF2B8C66),
            metallicBorder = Color(0xFF3F5E51),
            textPrimary = Color(0xFFEEF7F3),
            textSecondary = Color(0xFFAFC9BE),
            success = Color(0xFF4FD49A),
            warning = Color(0xFFEBB04C),
            danger = Color(0xFFE0645C),
        ),
        ThemePresetId.LIGHT_ATHLETIC to ContiplinePalette(
            id = ThemePresetId.LIGHT_ATHLETIC,
            isLight = true,
            background = Color(0xFFEDEAE4),
            scrimTint = Color(0xBFEFECE6),
            surfaceGlass = Color(0xE6F8F6F2),
            surfaceElevated = Color(0xF5FFFFFF),
            primaryAccent = Color(0xFFC9781E),
            secondaryAccent = Color(0xFF475569),
            metallicBorder = Color(0xFFC9C0B5),
            textPrimary = Color(0xFF1D1A17),
            textSecondary = Color(0xFF5A524B),
            success = Color(0xFF218757),
            warning = Color(0xFFC47D16),
            danger = Color(0xFFC53939),
        ),
    )

    fun resolve(preset: ThemePresetId, customAccentHex: Long?): ContiplinePalette {
        val base = presets[preset] ?: presets.getValue(ThemePresetId.WARM_STEEL_AMBER)
        return if (customAccentHex != null) {
            base.copy(primaryAccent = Color(customAccentHex))
        } else {
            base
        }
    }

    val allPresets: List<ContiplinePalette> = ThemePresetId.entries.mapNotNull { presets[it] }

    /** Signature distinct color per muscle group for Mind-to-Muscle & neural pathway glow. */
    val muscleSignatureColors: Map<String, Color> = mapOf(
        "chest" to Color(0xFFEF5350),      // Vivid Coral Red
        "back" to Color(0xFF42A5F5),       // Electric Steel Blue
        "shoulders" to Color(0xFFFFA726),  // Solar Amber
        "arms" to Color(0xFFAB47BC),       // Royal Violet
        "core" to Color(0xFF26C6DA),       // Cyan Core
        "glutes" to Color(0xFFEC407A),     // Power Magenta
        "quads" to Color(0xFF66BB6A),      // Kinetic Emerald
        "hamstrings" to Color(0xFFFFEE58), // Lightning Gold
        "calves" to Color(0xFFFF7043),     // Forge Orange
    )

    fun muscleColor(muscleId: String?): Color =
        muscleSignatureColors[muscleId] ?: Color(0xFFE59A3C)
}

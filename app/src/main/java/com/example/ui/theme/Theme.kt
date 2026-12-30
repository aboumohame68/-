package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.locales.AppLanguage
import com.example.locales.LocalizedStrings
import com.example.model.AppPreferences
import com.example.model.CardStylePreset

val LocalContiplinePalette = staticCompositionLocalOf {
    ContiplineThemes.resolve(com.example.model.ThemePresetId.WARM_STEEL_AMBER, null)
}

val LocalAppStrings = staticCompositionLocalOf {
    LocalizedStrings(AppLanguage.EN, emptyMap(), emptyMap())
}

val LocalCardStyle = staticCompositionLocalOf { CardStylePreset.FROSTED_GLASS }

@Composable
fun ContiplineTheme(
    prefs: AppPreferences,
    strings: LocalizedStrings,
    content: @Composable () -> Unit,
) {
    val palette = ContiplineThemes.resolve(prefs.themePreset, prefs.customAccentHex)
    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.primaryAccent,
            onPrimary = Color.White,
            primaryContainer = palette.primaryAccent.copy(alpha = 0.16f),
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondaryAccent,
            onSecondary = Color.White,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surfaceGlass,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.metallicBorder,
            error = palette.danger,
        )
    } else {
        darkColorScheme(
            primary = palette.primaryAccent,
            onPrimary = Color(0xFF1A1410),
            primaryContainer = palette.primaryAccent.copy(alpha = 0.22f),
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondaryAccent,
            onSecondary = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surfaceGlass,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.metallicBorder,
            error = palette.danger,
        )
    }

    val radius = when (prefs.cardStyle) {
        CardStylePreset.SHARP_TACTICAL -> 4.dp
        CardStylePreset.FROSTED_GLASS -> 16.dp
        CardStylePreset.ROUNDED_MODERN -> 24.dp
    }
    val shapes = Shapes(
        extraSmall = RoundedCornerShape((radius.value * 0.3f).dp),
        small = RoundedCornerShape((radius.value * 0.55f).dp),
        medium = RoundedCornerShape((radius.value * 0.8f).dp),
        large = RoundedCornerShape(radius),
        extraLarge = RoundedCornerShape((radius.value * 1.25f).dp),
    )

    val layoutDir = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildContiplineTypography(
        isArabic = prefs.language == AppLanguage.AR,
        scale = prefs.fontScale,
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDir,
        LocalContiplinePalette provides palette,
        LocalAppStrings provides strings,
        LocalCardStyle provides prefs.cardStyle,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}

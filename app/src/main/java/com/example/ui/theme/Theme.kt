package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.model.AppThemeMode

val LocalContiplinePalette = staticCompositionLocalOf { ContiplineThemes.DarkMatte }

private val ContiplineShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private fun buildArabicTypography(): Typography {
    val f = CairoFontFamily
    return Typography(
        displayLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, fontFeatureSettings = "tnum"),
        headlineLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, fontFeatureSettings = "tnum"),
        headlineSmall = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 26.sp, fontFeatureSettings = "tnum"),
        titleLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 24.sp, fontFeatureSettings = "tnum"),
        titleMedium = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 22.sp),
        bodyLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Normal, fontSize = 14.5.sp, lineHeight = 21.sp),
        bodyMedium = TextStyle(fontFamily = f, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
        labelLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, lineHeight = 18.sp, fontFeatureSettings = "tnum"),
        labelMedium = TextStyle(fontFamily = f, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum"),
        labelSmall = TextStyle(fontFamily = f, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp, fontFeatureSettings = "tnum"),
    )
}

@Composable
fun ContiplineTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit,
) {
    val palette = ContiplineThemes.resolve(themeMode)
    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.limeAccent,
            onPrimary = palette.textOnAccent,
            secondary = palette.signalOrange,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.groupedRowSurface,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            outline = palette.divider,
        )
    } else {
        darkColorScheme(
            primary = palette.limeAccent,
            onPrimary = palette.textOnAccent,
            secondary = palette.signalOrange,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.groupedRowSurface,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            outline = palette.divider,
        )
    }

    CompositionLocalProvider(
        LocalContiplinePalette provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildArabicTypography(),
            shapes = ContiplineShapes,
            content = content,
        )
    }
}

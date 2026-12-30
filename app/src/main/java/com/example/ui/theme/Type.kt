package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Bold),
)

val TajawalBodyFont = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal, FontWeight.Medium),
    Font(R.font.tajawal, FontWeight.Bold),
)

val BarlowCondensedFont = FontFamily(
    Font(R.font.barlow_condensed, FontWeight.Normal),
    Font(R.font.barlow_condensed, FontWeight.Bold),
)

val InterBodyFont = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.Bold),
)

fun buildContiplineTypography(isArabic: Boolean, scale: Float = 1.0f): Typography {
    val display = if (isArabic) CairoFontFamily else BarlowCondensedFont
    val body = if (isArabic) TajawalBodyFont else InterBodyFont
    val s = scale.coerceIn(0.85f, 1.2f)
    return Typography(
        displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = (38f * s).sp, lineHeight = (44f * s).sp, letterSpacing = if (isArabic) 0.sp else 0.8.sp),
        headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = (28f * s).sp, lineHeight = (34f * s).sp, letterSpacing = if (isArabic) 0.sp else 0.5.sp),
        headlineSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = (21f * s).sp, lineHeight = (27f * s).sp),
        titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = (18f * s).sp, lineHeight = (24f * s).sp),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Bold, fontSize = (15.5f * s).sp, lineHeight = (21f * s).sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = (14.5f * s).sp, lineHeight = (21f * s).sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = (13f * s).sp, lineHeight = (19f * s).sp),
        labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Bold, fontSize = (13.5f * s).sp, lineHeight = (17f * s).sp),
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = (12f * s).sp, lineHeight = (16f * s).sp),
        labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = (10.5f * s).sp, lineHeight = (14f * s).sp),
    )
}

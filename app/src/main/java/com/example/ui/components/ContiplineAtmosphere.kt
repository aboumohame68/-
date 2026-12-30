package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CardStylePreset
import com.example.model.MotionIntensity
import com.example.ui.theme.LocalCardStyle
import com.example.ui.theme.LocalContiplinePalette

/**
 * Imposing cinematic gym photography backdrop with layered translucent warm charcoal/bronze scrim
 * (never solid pure black). To swap gym photography later, simply replace:
 *  - `app/src/main/res/drawable/img_contipline_gym_bg.jpg`
 *  - `app/src/main/res/drawable/img_contipline_hero_bg.jpg`
 */
@Composable
fun GymPhotoBackdrop(
    useHeroPhoto: Boolean = false,
    motionIntensity: MotionIntensity = MotionIntensity.FULL,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val drawableRes = if (useHeroPhoto) R.drawable.img_contipline_hero_bg else R.drawable.img_contipline_gym_bg
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null

    val driftScale = if (motionIntensity == MotionIntensity.FULL && useHeroPhoto) {
        val transition = rememberInfiniteTransition(label = "ken_burns")
        val s by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(18000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "kb_scale",
        )
        s
    } else {
        1.0f
    }

    Box(modifier = modifier.fillMaxSize().background(palette.background)) {
        AsyncImage(
            model = drawableRes,
            contentDescription = stringResource(R.string.cd_gym_background),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = driftScale
                    scaleY = driftScale
                },
        )

        // Layered translucent warm charcoal/bronze tint keeping racks clearly visible
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to palette.scrimTint.copy(alpha = if (palette.isLight) 0.72f else 0.74f),
                        0.45f to palette.scrimTint.copy(alpha = if (palette.isLight) 0.56f else 0.48f),
                        1.0f to palette.scrimTint.copy(alpha = if (palette.isLight) 0.88f else 0.88f),
                    ),
                ),
        )

        // Subtle warm ambient top-light flare reflecting the active theme accent
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.primaryAccent.copy(alpha = if (useHeroPhoto) 0.22f else 0.12f),
                            Color.Transparent,
                        ),
                        center = Offset(540f, 360f),
                        radius = 900f,
                    ),
                ),
        )
    }
}

/**
 * Refined glassmorphic card obeying the user's selected CardStylePreset
 * (Frosted Glass / Sharp Tactical / Rounded Modern) and theme metallic borders.
 */
@Composable
fun ContiplineCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Boolean = false,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val style = LocalCardStyle.current
    val shape = when (style) {
        CardStylePreset.SHARP_TACTICAL -> RoundedCornerShape(4.dp)
        CardStylePreset.FROSTED_GLASS -> RoundedCornerShape(16.dp)
        CardStylePreset.ROUNDED_MODERN -> RoundedCornerShape(24.dp)
    }
    val borderColor = if (accentBorder) palette.primaryAccent.copy(alpha = 0.72f) else palette.metallicBorder.copy(alpha = 0.75f)
    val bgColor = if (elevated) palette.surfaceElevated else palette.surfaceGlass

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bgColor,
        shape = shape,
        border = BorderStroke(if (accentBorder) 1.3.dp else 1.dp, borderColor),
        tonalElevation = if (elevated) 6.dp else 2.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/** Minimal forged-steel geometric Contipline "C" emblem with Olympic barbell stroke. */
@Composable
fun ContiplineEmblem(
    modifier: Modifier = Modifier,
    accent: Color = LocalContiplinePalette.current.primaryAccent,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(size.width, size.height) * 0.36f

        val shield = Path().apply {
            moveTo(cx, cy - r * 1.25f)
            lineTo(cx + r * 1.05f, cy - r * 0.65f)
            lineTo(cx + r * 0.88f, cy + r * 0.55f)
            lineTo(cx, cy + r * 1.2f)
            lineTo(cx - r * 0.88f, cy + r * 0.55f)
            lineTo(cx - r * 1.05f, cy - r * 0.65f)
            close()
        }
        drawPath(shield, color = accent.copy(alpha = 0.14f))
        drawPath(shield, color = accent, style = Stroke(width = size.minDimension * 0.055f))

        // Open bold "C" arc
        drawArc(
            color = accent,
            startAngle = 42f,
            sweepAngle = 276f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.55f, cy - r * 0.55f),
            size = androidx.compose.ui.geometry.Size(r * 1.1f, r * 1.1f),
            style = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round),
        )

        // Interlocking Olympic barbell bar
        drawLine(
            color = Color(0xFFF3ECE4),
            start = Offset(cx - r * 0.92f, cy),
            end = Offset(cx + r * 0.92f, cy),
            strokeWidth = size.minDimension * 0.055f,
            cap = StrokeCap.Round,
        )
        listOf(-0.82f, -0.68f, 0.68f, 0.82f).forEach { frac ->
            drawLine(
                color = accent,
                start = Offset(cx + r * frac, cy - r * 0.24f),
                end = Offset(cx + r * frac, cy + r * 0.24f),
                strokeWidth = size.minDimension * 0.06f,
                cap = StrokeCap.Round,
            )
        }
    }
}

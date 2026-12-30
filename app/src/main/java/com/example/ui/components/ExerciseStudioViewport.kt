package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.WorkoutGenerator
import com.example.model.CameraPreset
import com.example.model.GraphicsQuality
import com.example.model.ModelAssetState
import com.example.model.ParsedMuscleCatalog
import com.example.model.RichExercise
import com.example.ui.theme.LocalContiplinePalette

enum class StudioViewportMode {
    ANIMATED_COACH,
    GITHUB_GLB,
}

/**
 * Unified Phase 2 bright 3D studio stage used in BOTH ExerciseDetailDialog and ActiveWorkoutDialog.
 * - Defaults to the articulated animated 3D coach with unique per-exercise movement (zero Squat fallback).
 * - One-tap switch to the original GitHub `human-muscle-rig.glb` model inside the same bright studio frame.
 * - Auto-selects the exercise's optimal CameraPreset + quick angle chips, Play/Pause, 0.5x Slow Motion, and tension toggle.
 */
@Composable
fun ExerciseStudioViewport(
    exercise: RichExercise,
    modelState: ModelAssetState,
    parsedCatalog: ParsedMuscleCatalog?,
    sceneViewFailedReason: String?,
    graphicsQuality: GraphicsQuality,
    tempoSecondsPerRep: Float,
    showMuscleTension: Boolean,
    onToggleMuscleTension: () -> Unit,
    onRetryDownload: () -> Unit,
    onSceneViewError: (String) -> Unit,
    modifier: Modifier = Modifier,
    stageHeight: Dp = 272.dp,
    initialMode: StudioViewportMode = StudioViewportMode.ANIMATED_COACH,
    externalIsPlaying: Boolean? = null,
) {
    val palette = LocalContiplinePalette.current
    var mode by remember(exercise.id) { mutableStateOf(initialMode) }
    var selectedCamera by remember(exercise.id) { mutableStateOf(exercise.cameraPreset) }
    var cameraResetToken by remember(exercise.id) { mutableIntStateOf(0) }
    var localPlaying by remember(exercise.id) { mutableStateOf(true) }
    var slowMotion by remember { mutableStateOf(false) }
    var phaseLabel by remember(exercise.id) { mutableStateOf("استعداد") }
    var liveTension by remember(exercise.id) { mutableFloatStateOf(0.5f) }

    val effectivePlaying = externalIsPlaying ?: localPlaying

    LaunchedEffect(exercise.id, exercise.cameraPreset) {
        selectedCamera = exercise.cameraPreset
        cameraResetToken += 1
    }

    val stageOverlayBg = Color(0xFF10151E).copy(alpha = 0.78f)
    val stageOverlayText = Color(0xFFF5F7FA)

    MatteCard(padding = 6.dp, modifier = modifier.fillMaxWidth()) {
        // --- Stage Frame ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            when (mode) {
                StudioViewportMode.ANIMATED_COACH -> {
                    ProceduralStudioCanvas(
                        animationKey = exercise.animationKey,
                        primaryMuscleId = exercise.primaryMuscleId,
                        secondaryMuscleIds = exercise.secondaryMuscleIds.toSet(),
                        cameraPreset = selectedCamera,
                        cameraResetToken = cameraResetToken,
                        isPlaying = effectivePlaying,
                        slowMotion = slowMotion,
                        tempoSecondsPerRep = tempoSecondsPerRep,
                        showMuscleTension = showMuscleTension,
                        quality = graphicsQuality,
                        onPhaseChanged = { label, tension ->
                            phaseLabel = label
                            liveTension = tension
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                StudioViewportMode.GITHUB_GLB -> {
                    val readyState = modelState as? ModelAssetState.Ready
                    if (readyState != null && sceneViewFailedReason == null) {
                        SceneViewMuscleViewport(
                            glbFilePath = readyState.assets.glbFilePath,
                            parsedCatalog = parsedCatalog,
                            slowMotionEnabled = slowMotion && effectivePlaying,
                            primaryMuscleId = exercise.primaryMuscleId,
                            secondaryMuscleIds = exercise.secondaryMuscleIds.toSet(),
                            highlightIntensity = 1.0f,
                            showMuscleTension = showMuscleTension,
                            quality = graphicsQuality,
                            cameraResetToken = cameraResetToken,
                            orbitDistance = 3.05f,
                            onMuscleTapped = {},
                            onLoadError = onSceneViewError,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFE9EEF5))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ModelDownloadCard(
                                state = modelState,
                                onRetry = onRetryDownload,
                                sceneViewError = sceneViewFailedReason,
                            )
                        }
                    }
                }
            }

            // --- Top Row: Mode Switcher Pill + Reset Camera ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = stageOverlayBg,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        ModeChip(
                            label = "المتحرك",
                            selected = mode == StudioViewportMode.ANIMATED_COACH,
                            onClick = { mode = StudioViewportMode.ANIMATED_COACH },
                            tag = "studio_mode_animated",
                        )
                        ModeChip(
                            label = "GitHub الأصلي",
                            selected = mode == StudioViewportMode.GITHUB_GLB,
                            onClick = { mode = StudioViewportMode.GITHUB_GLB },
                            tag = "studio_mode_github",
                        )
                    }
                }

                Surface(
                    color = stageOverlayBg,
                    shape = CircleShape,
                ) {
                    IconButton(
                        onClick = {
                            selectedCamera = exercise.cameraPreset
                            cameraResetToken += 1
                        },
                        modifier = Modifier.testTag("studio_reset_camera"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "إعادة الكاميرا للزاوية المثلى",
                            tint = stageOverlayText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // --- Bottom Stage HUD: Phase label + Live tension bar + Playback ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Phase & tension indicator pill
                Surface(
                    color = stageOverlayBg,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val dotColor = if (showMuscleTension) {
                            if (liveTension > 0.65f) Color(0xFFFF3B1F) else Color(0xFFFF8C38)
                        } else Color(0xFF94A3B8)
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Text(
                            text = if (mode == StudioViewportMode.ANIMATED_COACH) {
                                phaseLabel
                            } else {
                                WorkoutGenerator.muscleNameAr(exercise.primaryMuscleId)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = stageOverlayText,
                            maxLines = 1,
                        )
                    }
                }

                // Playback + 0.5x + Tension controls (48dp touch targets!)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (externalIsPlaying == null) {
                        Surface(color = stageOverlayBg, shape = CircleShape) {
                            IconButton(
                                onClick = { localPlaying = !localPlaying },
                                modifier = Modifier.testTag("studio_play_pause"),
                            ) {
                                Icon(
                                    imageVector = if (effectivePlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (effectivePlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = Color(0xFFC8F135),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    // 0.5x Slow motion toggle
                    Surface(
                        color = if (slowMotion) Color(0xFFC8F135) else stageOverlayBg,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { slowMotion = !slowMotion }
                            .testTag("studio_slow_motion"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SlowMotionVideo,
                                contentDescription = "حركة بطيئة 0.5x",
                                tint = if (slowMotion) Color(0xFF0C0E12) else stageOverlayText,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "0.5x",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (slowMotion) Color(0xFF0C0E12) else stageOverlayText,
                            )
                        }
                    }

                    // Tension & micro-tear toggle
                    Surface(
                        color = if (showMuscleTension) Color(0xFFFF5A26) else stageOverlayBg,
                        shape = CircleShape,
                    ) {
                        IconButton(
                            onClick = onToggleMuscleTension,
                            modifier = Modifier.testTag("studio_toggle_tension"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "إظهار توتر وتمزّق العضلات",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // --- Angle Preset Chips Row ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.ViewInAr,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            CameraPreset.entries.forEach { preset ->
                val isSelected = selectedCamera == preset && mode == StudioViewportMode.ANIMATED_COACH
                Surface(
                    color = if (isSelected) palette.limeAccent else palette.groupedRowSurface,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            mode = StudioViewportMode.ANIMATED_COACH
                            selectedCamera = preset
                        }
                        .testTag("camera_angle_${preset.name.lowercase()}"),
                ) {
                    Text(
                        text = angleShortLabel(preset),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) palette.textOnAccent else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        maxLines = 1,
                    )
                }
            }
        }

        // Compact Muscle Target Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(palette.signalOrange)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "أساسية: ${WorkoutGenerator.muscleNameAr(exercise.primaryMuscleId)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.signalOrange,
                )
            }
            if (exercise.secondaryMuscleIds.isNotEmpty()) {
                Text(
                    text = "مساعدة: ${exercise.secondaryMuscleIds.take(2).joinToString("، ") { WorkoutGenerator.muscleNameAr(it) }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        color = if (selected) Color(0xFFC8F135) else Color.Transparent,
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) Color(0xFF0C0E12) else Color(0xFFF5F7FA),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            maxLines = 1,
        )
    }
}

private fun angleShortLabel(preset: CameraPreset): String = when (preset) {
    CameraPreset.FRONT -> "أمامي"
    CameraPreset.SIDE -> "جانبي"
    CameraPreset.THREE_QUARTER -> "3D"
    CameraPreset.LOW_FLOOR -> "منخفض"
    CameraPreset.TOP_ANGLED -> "علوي"
}

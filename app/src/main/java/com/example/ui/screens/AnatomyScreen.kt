package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.MuscleCatalog
import com.example.locales.AppLanguage
import com.example.model.GraphicsQuality
import com.example.model.ModelAssetState
import com.example.ui.ContiplineUiState
import com.example.ui.components.ContiplineCard
import com.example.ui.components.ModelDownloadCard
import com.example.ui.components.SceneViewMuscleViewport
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette

@Composable
fun AnatomyScreen(
    uiState: ContiplineUiState,
    onSelectMuscle: (String) -> Unit,
    onToggleSlowMotion: () -> Unit,
    onResetCamera: () -> Unit,
    onRetryDownload: () -> Unit,
    onSceneViewError: (String) -> Unit,
    onJumpToExercises: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val isAr = uiState.snapshot.prefs.language == AppLanguage.AR
    val selectedMuscle = MuscleCatalog.findById(uiState.selectedAnatomyMuscleId) ?: MuscleCatalog.allGroups.first()
    val recovery = uiState.snapshot.muscleRecovery[selectedMuscle.id]
    val muscleColor = ContiplineThemes.muscleColor(selectedMuscle.id)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(strings["anatomy_title"], style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)

        // Compact 3D control toolbar: Slow Motion, Reset Camera, Original 3D Model badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSlowMotion,
                    modifier = Modifier.testTag("anatomy_slow_motion_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SlowMotionVideo,
                        contentDescription = strings["anatomy_slow_motion"],
                        tint = if (uiState.slowMotionEnabled) palette.primaryAccent else palette.textSecondary,
                    )
                }
                IconButton(
                    onClick = onResetCamera,
                    modifier = Modifier.testTag("anatomy_reset_camera_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings["anatomy_reset_camera"],
                        tint = palette.textPrimary,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(muscleColor),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.AccessibilityNew,
                    contentDescription = null,
                    tint = muscleColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings["anatomy_original_3d_badge"],
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
            }
        }

        // Main Interactive GitHub 3D Model Viewport (no 2D fallback)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            val readyState = uiState.modelState as? ModelAssetState.Ready
            if (readyState != null && uiState.sceneViewFailedReason == null) {
                SceneViewMuscleViewport(
                    glbFilePath = readyState.assets.glbFilePath,
                    parsedCatalog = uiState.parsedCatalog,
                    slowMotionEnabled = uiState.slowMotionEnabled,
                    primaryMuscleId = selectedMuscle.id,
                    secondaryMuscleIds = emptySet(),
                    highlightIntensity = uiState.snapshot.prefs.muscleHighlightIntensity,
                    quality = GraphicsQuality.HIGH,
                    cameraResetToken = uiState.cameraResetToken,
                    onMuscleTapped = { onSelectMuscle(it) },
                    onLoadError = onSceneViewError,
                    modifier = Modifier.testTag("anatomy_3d_viewport"),
                )
            } else {
                ModelDownloadCard(
                    state = uiState.modelState,
                    onRetry = onRetryDownload,
                    sceneViewError = uiState.sceneViewFailedReason,
                )
            }
        }

        // Muscle Selector Chips (48dp touch target safe via height/padding)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
        ) {
            items(MuscleCatalog.allGroups, key = { it.id }) { m ->
                val active = m.id == selectedMuscle.id
                val sigColor = ContiplineThemes.muscleColor(m.id)
                Surface(
                    color = if (active) sigColor.copy(alpha = 0.28f) else palette.surfaceGlass,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) sigColor else palette.metallicBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onSelectMuscle(m.id) }
                        .testTag("muscle_chip_${m.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(sigColor),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) m.nameAr else m.englishHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary,
                        )
                    }
                }
            }
        }

        // Muscle Inspection & Recovery Card
        ContiplineCard(accentBorder = true, contentPadding = 12.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) selectedMuscle.nameAr else selectedMuscle.englishHint,
                        style = MaterialTheme.typography.titleLarge,
                        color = muscleColor,
                    )
                    Text(
                        text = "${strings["anatomy_last_trained"]}: ${recovery?.lastTrainedLabel ?: "—"} • ${strings["anatomy_drag_hint"]}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                    )
                }
                Text(
                    text = "${recovery?.recoveryPercent ?: 90}%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = muscleColor,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (recovery?.recoveryPercent ?: 90) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
                color = muscleColor,
                trackColor = palette.metallicBorder.copy(alpha = 0.35f),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onJumpToExercises(selectedMuscle.id) },
                colors = ButtonDefaults.buttonColors(containerColor = muscleColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("anatomy_view_exercises_button"),
            ) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFF1A1410))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings["anatomy_view_exercises"], color = Color(0xFF1A1410))
            }
        }

        Spacer(modifier = Modifier.height(112.dp))
    }
}

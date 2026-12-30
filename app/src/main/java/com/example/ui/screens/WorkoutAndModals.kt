package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ExerciseDatabase
import com.example.data.MuscleCatalog
import com.example.locales.AppLanguage
import com.example.model.ActiveWorkoutSession
import com.example.model.AppPreferences
import com.example.model.GraphicsQuality
import com.example.model.ModelAssetState
import com.example.model.ParsedMuscleCatalog
import com.example.model.RichExercise
import com.example.model.SetType
import com.example.model.UnitSystem
import com.example.ui.components.ContiplineCard
import com.example.ui.components.GymPhotoBackdrop
import com.example.ui.components.ModelDownloadCard
import com.example.ui.components.SceneViewMuscleViewport
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette
import kotlin.math.roundToInt

@Composable
fun ExerciseDetailDialog(
    exercise: RichExercise,
    prefs: AppPreferences,
    isFavorite: Boolean,
    modelState: ModelAssetState,
    parsedCatalog: ParsedMuscleCatalog?,
    sceneViewFailedReason: String?,
    onRetryDownload: () -> Unit,
    onSceneViewError: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onStartSingle: () -> Unit,
    onOpenAlternative: (String) -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val lang = prefs.language
    val isAr = lang == AppLanguage.AR
    val primaryColor = ContiplineThemes.muscleColor(exercise.primaryMuscleId)
    var detailCameraResetToken by remember(exercise.id) { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(palette.background)) {
            GymPhotoBackdrop(motionIntensity = prefs.motionIntensity)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(exercise.localizedName(lang), style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
                    IconButton(onClick = onToggleFavorite) {
                        Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, tint = if (isFavorite) palette.danger else palette.textPrimary)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textPrimary)
                    }
                }

                // Original GitHub 3D human-muscle-rig preview highlighting target muscles
                ContiplineCard(accentBorder = true, contentPadding = 8.dp) {
                    val readyState = modelState as? ModelAssetState.Ready
                    Box(
                        modifier = Modifier.fillMaxWidth().height(280.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (readyState != null && sceneViewFailedReason == null) {
                            SceneViewMuscleViewport(
                                glbFilePath = readyState.assets.glbFilePath,
                                parsedCatalog = parsedCatalog,
                                slowMotionEnabled = false,
                                primaryMuscleId = exercise.primaryMuscleId,
                                secondaryMuscleIds = exercise.secondaryMuscleIds.toSet(),
                                highlightIntensity = prefs.muscleHighlightIntensity,
                                quality = GraphicsQuality.HIGH,
                                cameraResetToken = detailCameraResetToken,
                                orbitDistance = 2.95f,
                                onMuscleTapped = {},
                                onLoadError = onSceneViewError,
                                modifier = Modifier.testTag("detail_3d_viewport"),
                            )
                            IconButton(
                                onClick = { detailCameraResetToken += 1 },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .testTag("detail_reset_camera_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = strings["anatomy_reset_camera"],
                                    tint = palette.textPrimary,
                                )
                            }
                        } else {
                            ModelDownloadCard(
                                state = modelState,
                                onRetry = onRetryDownload,
                                sceneViewError = sceneViewFailedReason,
                            )
                        }
                    }
                    Text(
                        text = strings["anatomy_original_3d_badge"] + " • " + strings["anatomy_drag_hint"],
                        style = MaterialTheme.typography.labelSmall,
                        color = primaryColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Media / Video placeholder slot
                ContiplineCard(contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SmartDisplay, contentDescription = null, tint = palette.primaryAccent, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(if (isAr) "مساحة فيديو / حركة التمرين" else "Exercise Demo Video Slot", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text("Slot key: ${exercise.mediaSlotKey} • Tempo ${exercise.tempo} • Rest ${exercise.restSeconds}s", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }
                }

                // Prescription summary
                ContiplineCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        DetailStat(if (isAr) "المجموعات" else "Sets", "${exercise.defaultSets}")
                        DetailStat(if (isAr) "التكرارات" else "Reps", exercise.defaultReps)
                        DetailStat(if (isAr) "الراحة" else "Rest", "${exercise.restSeconds}s")
                        DetailStat("Tempo", exercise.tempo)
                    }
                }

                ContiplineCard {
                    Text(if (isAr) "خطوات التنفيذ" else "Execution Steps", style = MaterialTheme.typography.titleMedium, color = palette.primaryAccent)
                    Spacer(modifier = Modifier.height(6.dp))
                    exercise.localizedInstructions(lang).forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(if (isAr) "التنفس" else "Breathing", style = MaterialTheme.typography.labelLarge, color = palette.primaryAccent)
                    Text(exercise.localizedBreathing(lang), style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }

                ContiplineCard {
                    Text(if (isAr) "أخطاء شائعة والسلامة" else "Common Mistakes & Safety", style = MaterialTheme.typography.titleMedium, color = palette.warning)
                    exercise.localizedMistakes(lang).forEach { m ->
                        Text("• $m", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(exercise.localizedSafety(lang), style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${if (isAr) "التطور:" else "Progression:"} ${exercise.localizedProgression(lang)}", style = MaterialTheme.typography.labelMedium, color = palette.success)
                }

                if (exercise.alternativeIds.isNotEmpty()) {
                    ContiplineCard {
                        Text(if (isAr) "بدائل مقترحة" else "Alternative Swaps", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(exercise.alternativeIds) { altId ->
                                val alt = ExerciseDatabase.findById(altId) ?: return@items
                                SelectChip(alt.localizedName(lang), false) { onOpenAlternative(altId) }
                            }
                        }
                    }
                }

                Button(
                    onClick = onStartSingle,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                    modifier = Modifier.fillMaxWidth().testTag("detail_start_exercise_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "ابدأ هذا التمرين الآن" else "Log This Exercise Live")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DetailStat(label: String, value: String) {
    val palette = LocalContiplinePalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}

@Composable
fun SimulatedAdDialog(
    countdownSeconds: Int,
    onSkip: () -> Unit,
    onUpgrade: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    Dialog(onDismissRequest = { if (countdownSeconds <= 0) onSkip() }) {
        ContiplineCard(elevated = true, accentBorder = true, contentPadding = 20.dp) {
            Text(strings["ad_placeholder_title"], style = MaterialTheme.typography.headlineSmall, color = palette.primaryAccent)
            Spacer(modifier = Modifier.height(6.dp))
            Text(strings["ad_placeholder_sub"], style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                color = palette.background.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.metallicBorder),
                modifier = Modifier.fillMaxWidth().height(92.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (countdownSeconds > 0) "PREVIEW AD • ${countdownSeconds}s" else "READY TO CONTINUE",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onSkip,
                    enabled = countdownSeconds <= 0,
                    border = BorderStroke(1.dp, palette.metallicBorder),
                    modifier = Modifier.weight(1f).testTag("skip_simulated_ad_button"),
                ) {
                    Text(if (countdownSeconds > 0) "${countdownSeconds}s" else strings["btn_skip_ad"])
                }
                Button(
                    onClick = onUpgrade,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                    modifier = Modifier.weight(1.3f),
                ) {
                    Text(strings["btn_remove_ads"], style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun LiveWorkoutSessionDialog(
    session: ActiveWorkoutSession,
    prefs: AppPreferences,
    onTogglePause: () -> Unit,
    onSelectExercise: (Int) -> Unit,
    onUpdateSet: (Int, Int, Int?, Float?, Float?, SetType?) -> Unit,
    onToggleSetCompleted: (Int, Int) -> Unit,
    onAddSet: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val lang = prefs.language
    val isImperial = prefs.unitSystem == UnitSystem.IMPERIAL
    val totalSets = session.exercises.sumOf { it.sets.size }.coerceAtLeast(1)
    val doneSets = session.exercises.sumOf { log -> log.sets.count { it.completed } }
    val currentExLog = session.exercises.getOrNull(session.currentExerciseIndex) ?: return
    val currentMeta = ExerciseDatabase.findById(currentExLog.exerciseId) ?: return

    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(palette.background)) {
            GymPhotoBackdrop(motionIntensity = prefs.motionIntensity)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session.title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        Text(
                            text = "${formatSeconds(session.elapsedSeconds)} • $doneSets/$totalSets sets",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.primaryAccent,
                        )
                    }
                    IconButton(onClick = onTogglePause) {
                        Icon(if (session.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, contentDescription = null, tint = palette.textPrimary)
                    }
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.danger)
                    }
                }
                LinearProgressIndicator(
                    progress = { doneSets.toFloat() / totalSets },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = palette.primaryAccent,
                    trackColor = palette.metallicBorder.copy(alpha = 0.4f),
                )

                // Rest countdown banner
                if (session.restSecondsRemaining > 0) {
                    ContiplineCard(accentBorder = true, contentPadding = 10.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = palette.primaryAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("REST • ${formatSeconds(session.restSecondsRemaining)}", style = MaterialTheme.typography.titleLarge, color = palette.primaryAccent)
                            }
                            OutlinedButton(onClick = onSkipRest, border = BorderStroke(1.dp, palette.metallicBorder)) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Skip")
                            }
                        }
                    }
                }

                // Exercise tabs
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(session.exercises) { idx, log ->
                        val meta = ExerciseDatabase.findById(log.exerciseId)
                        SelectChip(meta?.localizedName(lang) ?: log.exerciseId, idx == session.currentExerciseIndex) {
                            onSelectExercise(idx)
                        }
                    }
                }

                // Current exercise header
                ContiplineCard(contentPadding = 12.dp) {
                    Text(currentMeta.localizedName(lang), style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                    Text(
                        "${MuscleCatalog.findById(currentMeta.primaryMuscleId)?.englishHint ?: ""} • Target ${currentMeta.defaultReps} • Tempo ${currentMeta.tempo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primaryAccent,
                    )
                }

                // Sets table
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(currentExLog.sets) { sIdx, set ->
                        val displayWeight = if (isImperial) (set.weightKg * 2.20462f).roundToInt() else set.weightKg.roundToInt()
                        val unitLabel = if (isImperial) "lb" else "kg"
                        ContiplineCard(accentBorder = set.completed, contentPadding = 10.dp) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Surface(
                                    color = palette.primaryAccent.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.clickable {
                                        val types = SetType.entries
                                        val next = types[(types.indexOf(set.setType) + 1) % types.size]
                                        onUpdateSet(session.currentExerciseIndex, sIdx, null, null, null, next)
                                    },
                                ) {
                                    Text("${sIdx + 1} ${set.setType.shortLabel}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.primaryAccent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }

                                // Weight stepper
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        onUpdateSet(session.currentExerciseIndex, sIdx, null, (set.weightKg - 2.5f).coerceAtLeast(0f), null, null)
                                    }) { Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textSecondary) }
                                    Text("$displayWeight$unitLabel", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    IconButton(onClick = {
                                        onUpdateSet(session.currentExerciseIndex, sIdx, null, set.weightKg + 2.5f, null, null)
                                    }) { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.primaryAccent) }
                                }

                                // Reps stepper
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        onUpdateSet(session.currentExerciseIndex, sIdx, (set.reps - 1).coerceAtLeast(1), null, null, null)
                                    }) { Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textSecondary) }
                                    Text("${set.reps}r", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    IconButton(onClick = {
                                        onUpdateSet(session.currentExerciseIndex, sIdx, set.reps + 1, null, null, null)
                                    }) { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.primaryAccent) }
                                }

                                // Complete checkbox button
                                Surface(
                                    color = if (set.completed) palette.success else palette.surfaceElevated,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (set.completed) palette.success else palette.metallicBorder),
                                    modifier = Modifier.clickable { onToggleSetCompleted(session.currentExerciseIndex, sIdx) }.testTag("complete_set_${sIdx}"),
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = if (set.completed) Color(0xFF0E1D14) else palette.textSecondary, modifier = Modifier.padding(10.dp).size(18.dp))
                                }
                            }
                        }
                    }
                    item {
                        OutlinedButton(onClick = { onAddSet(session.currentExerciseIndex) }, border = BorderStroke(1.dp, palette.metallicBorder), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Set")
                        }
                    }
                }

                Button(
                    onClick = onFinish,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.success),
                    modifier = Modifier.fillMaxWidth().testTag("finish_workout_button"),
                ) {
                    Text(strings["btn_finish_workout"], color = Color(0xFF0C1A12))
                }
            }
        }
    }
}

@Composable
fun RoutineBuilderDialog(
    lang: AppLanguage,
    onSave: (String, List<String>) -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    var name by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(setOf("bench_press", "barbell_row", "barbell_squat")) }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(palette.background)) {
            Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (lang == AppLanguage.AR) "بناء روتين مخصص" else "Build Custom Routine", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textPrimary) }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (lang == AppLanguage.AR) "اسم الروتين" else "Routine Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExerciseDatabase.all, key = { it.id }) { ex ->
                        val checked = ex.id in selectedIds
                        ContiplineCard(
                            modifier = Modifier.clickable {
                                selectedIds = if (checked) selectedIds - ex.id else selectedIds + ex.id
                            },
                            contentPadding = 8.dp,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = checked, onCheckedChange = {
                                    selectedIds = if (it) selectedIds + ex.id else selectedIds - ex.id
                                })
                                Text(ex.localizedName(lang), style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            }
                        }
                    }
                }
                Button(
                    onClick = { onSave(name.ifBlank { "My Routine" }, selectedIds.toList()) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (lang == AppLanguage.AR) "حفظ الروتين (${selectedIds.size})" else "Save Routine (${selectedIds.size})")
                }
            }
        }
    }
}

private fun formatSeconds(total: Int): String {
    val m = total / 60
    val s = total % 60
    return String.format(java.util.Locale.US, "%02d:%02d", m, s)
}

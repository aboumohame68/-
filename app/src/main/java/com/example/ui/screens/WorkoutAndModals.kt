package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.config.AppConfig
import com.example.data.ExerciseDatabase
import com.example.data.ModelRepository
import com.example.data.WorkoutGenerator
import com.example.model.ActiveWorkoutState
import com.example.model.BodyPartCategory
import com.example.model.CustomMusicTrack
import com.example.model.GraphicsQuality
import com.example.model.ModelAssetState
import com.example.model.ParsedMuscleCatalog
import com.example.model.RichExercise
import com.example.model.RpeRating
import com.example.model.TempoPreset
import com.example.services.MusicPlayerState
import com.example.ui.components.ExerciseStudioViewport
import com.example.ui.components.MatteCard
import com.example.ui.components.PillChip
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryMatteButton
import com.example.ui.components.WorkoutMusicMiniPlayer
import com.example.ui.theme.LocalContiplinePalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnDemandGeneratorDialog(
    initialCategory: BodyPartCategory,
    onGenerateAndStart: (BodyPartCategory, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedMinutes by remember { mutableIntStateOf(15) }

    Dialog(onDismissRequest = onDismiss) {
        MatteCard(highlightBorder = true, padding = 20.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.limeAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("توليد تمرين جديد", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = palette.textSecondary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("اختر المنطقة المستهدفة", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BodyPartCategory.entries.forEach { cat ->
                    PillChip(cat.labelAr, selectedCategory == cat) { selectedCategory = cat }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("اختر المدة (دقائق)", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 20, 30, 40).forEach { min ->
                    PillChip("$min د", selectedMinutes == min) { selectedMinutes = min }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            PrimaryLimeButton(
                text = "أنشئ التمرين وابدأ الآن",
                icon = Icons.Rounded.PlayArrow,
                onClick = { onGenerateAndStart(selectedCategory, selectedMinutes) },
                modifier = Modifier.testTag("ondemand_generate_confirm"),
            )
        }
    }
}

@Composable
fun ExerciseDetailDialog(
    exercise: RichExercise,
    isFavorite: Boolean,
    modelState: ModelAssetState,
    parsedCatalog: ParsedMuscleCatalog?,
    sceneViewFailedReason: String?,
    graphicsQuality: GraphicsQuality,
    defaultTempo: TempoPreset,
    showMuscleTensionDefault: Boolean,
    onToggleMuscleTensionDefault: () -> Unit,
    onRetryDownload: () -> Unit,
    onSceneViewError: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onStartSingle: () -> Unit,
    onOpenSubstitute: (String) -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val targetLabel = if (exercise.isTimed) "${exercise.defaultRepsOrSeconds} ثانية" else "${exercise.defaultRepsOrSeconds} تكرار"

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.nameAr, style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                    Text("${exercise.bodyPart.labelAr} • ${exercise.phaseRole.labelAr} • ${exercise.supportSurface.labelAr}", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "مفضلة", tint = if (isFavorite) palette.signalOrange else palette.textPrimary)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = palette.textPrimary)
                }
            }

            // Phase 2 Bright 3D Studio: Animated coach by default + GitHub GLB toggle + muscle tension & micro-tears
            ExerciseStudioViewport(
                exercise = exercise,
                modelState = modelState,
                parsedCatalog = parsedCatalog,
                sceneViewFailedReason = sceneViewFailedReason,
                graphicsQuality = graphicsQuality,
                tempoSecondsPerRep = defaultTempo.secondsPerRep,
                showMuscleTension = showMuscleTensionDefault,
                onToggleMuscleTension = onToggleMuscleTensionDefault,
                onRetryDownload = onRetryDownload,
                onSceneViewError = onSceneViewError,
                stageHeight = 296.dp,
            )

            MatteCard(padding = 14.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatCell("المجموعات", "${exercise.defaultSets}")
                    StatCell("الهدف", targetLabel)
                    StatCell("الراحة", "${exercise.restSeconds} ث")
                    StatCell("المستوى", exercise.difficulty.labelAr)
                }
            }

            MatteCard(padding = 14.dp) {
                Text("توجيه الأداء الصحيح", style = MaterialTheme.typography.titleMedium, color = palette.limeAccent)
                Spacer(modifier = Modifier.height(6.dp))
                Text(exercise.formCueAr, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("التنفس: ${exercise.breathingAr}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }

            MatteCard(padding = 14.dp) {
                Text("أخطاء شائعة وتنبيه السلامة", style = MaterialTheme.typography.titleMedium, color = palette.warning)
                Spacer(modifier = Modifier.height(6.dp))
                exercise.mistakesAr.forEach { m ->
                    Text("• $m", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(exercise.safetyNoteAr, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
            }

            exercise.easierSubstituteId?.let { subId ->
                ExerciseDatabase.findById(subId)?.let { sub ->
                    SecondaryMatteButton(
                        text = "بديل أسهل: ${sub.nameAr}",
                        icon = Icons.Rounded.SwapHoriz,
                        onClick = { onOpenSubstitute(sub.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            PrimaryLimeButton(
                text = "ابدأ هذا التمرين الآن",
                icon = Icons.Rounded.PlayArrow,
                onClick = onStartSingle,
                modifier = Modifier.testTag("detail_start_single_button"),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    val palette = LocalContiplinePalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}

@Composable
fun ActiveWorkoutDialog(
    state: ActiveWorkoutState,
    modelState: ModelAssetState,
    parsedCatalog: ParsedMuscleCatalog?,
    sceneViewFailedReason: String?,
    graphicsQuality: GraphicsQuality,
    musicTracks: List<CustomMusicTrack>,
    musicPlayerState: MusicPlayerState,
    musicVolume: Float,
    isMuted: Boolean,
    sfxEnabled: Boolean,
    hapticsEnabled: Boolean,
    onRetryDownload: () -> Unit,
    onSceneViewError: (String) -> Unit,
    onTogglePause: () -> Unit,
    onSelectTempo: (TempoPreset) -> Unit,
    onToggleMuscleTension: () -> Unit,
    onCompleteCurrentSet: () -> Unit,
    onSkipRest: () -> Unit,
    onSwapEasier: () -> Unit,
    onFinishWithRpe: (RpeRating) -> Unit,
    onCancel: () -> Unit,
    onMusicPlayPause: () -> Unit,
    onMusicNext: () -> Unit,
    onMusicPrevious: () -> Unit,
    onMusicToggleRepeat: () -> Unit,
    onMusicToggleShuffle: () -> Unit,
    onToggleMute: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onToggleSfx: () -> Unit,
    onToggleHaptics: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val currentLog = state.exercises.getOrNull(state.currentExerciseIndex) ?: return
    val ex = ExerciseDatabase.findById(currentLog.item.exerciseId) ?: return
    val completedSets = currentLog.sets.count { it.completed }
    val totalSets = currentLog.sets.size
    val allExercisesDone = state.exercises.all { log -> log.sets.all { it.completed } }
    var showRpeFinish by remember { mutableStateOf(false) }

    val minutes = state.elapsedSeconds / 60
    val seconds = state.elapsedSeconds % 60
    val timeStr = String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
    val targetStr = if (ex.isTimed) "${currentLog.item.targetValue} ثانية" else "${currentLog.item.targetValue} تكرار"

    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Bar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Rounded.Close, contentDescription = "إنهاء", tint = palette.textSecondary)
                }
                Text(timeStr, style = MaterialTheme.typography.headlineSmall, color = palette.limeAccent)
                IconButton(onClick = onTogglePause) {
                    Icon(if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, contentDescription = "إيقاف مؤقت", tint = palette.textPrimary)
                }
            }

            LinearProgressIndicator(
                progress = { (state.currentExerciseIndex + 1).toFloat() / state.exercises.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                color = palette.limeAccent,
                trackColor = palette.groupedRowSurface,
            )

            // Scrollable middle section: 3D Bright Studio + Current Exercise Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExerciseStudioViewport(
                    exercise = ex,
                    modelState = modelState,
                    parsedCatalog = parsedCatalog,
                    sceneViewFailedReason = sceneViewFailedReason,
                    graphicsQuality = graphicsQuality,
                    tempoSecondsPerRep = state.tempo.secondsPerRep,
                    showMuscleTension = state.showMuscleTension,
                    onToggleMuscleTension = onToggleMuscleTension,
                    onRetryDownload = onRetryDownload,
                    onSceneViewError = onSceneViewError,
                    stageHeight = 232.dp,
                    externalIsPlaying = !state.isPaused && state.restSecondsRemaining == 0,
                )

                // Current Exercise Card
                MatteCard(highlightBorder = state.restSecondsRemaining == 0, padding = 14.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("تمرين ${state.currentExerciseIndex + 1} من ${state.exercises.size}", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                        Surface(color = palette.signalOrange.copy(alpha = 0.16f), shape = RoundedCornerShape(999.dp)) {
                            Text(
                                text = WorkoutGenerator.muscleNameAr(ex.primaryMuscleId),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.signalOrange,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(ex.nameAr, style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(ex.formCueAr, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("المجموعة", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            Text("${(completedSets + 1).coerceAtMost(totalSets)} / $totalSets", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("الهدف", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            Text(targetStr, style = MaterialTheme.typography.headlineMedium, color = palette.limeAccent)
                        }
                    }
                }

                // Tempo selector row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TempoPreset.entries.forEach { t ->
                        PillChip(t.labelAr, state.tempo == t, modifier = Modifier.weight(1f)) { onSelectTempo(t) }
                    }
                }

                // Rest Timer Card
                if (state.restSecondsRemaining > 0) {
                    MatteCard(padding = 14.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("فترة راحة", style = MaterialTheme.typography.labelLarge, color = palette.warning)
                                Text("${state.restSecondsRemaining} ثانية", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                            }
                            SecondaryMatteButton("تخطّي الراحة", icon = Icons.Rounded.SkipNext, onClick = onSkipRest)
                        }
                    }
                }

                if (ex.easierSubstituteId != null) {
                    SecondaryMatteButton(
                        text = "بديل أسهل وآمن للمفاصل",
                        icon = Icons.Rounded.SwapHoriz,
                        onClick = onSwapEasier,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Embedded workout mini music player + SFX / Haptics controls
                WorkoutMusicMiniPlayer(
                    tracks = musicTracks,
                    playerState = musicPlayerState,
                    musicVolume = musicVolume,
                    isMuted = isMuted,
                    sfxEnabled = sfxEnabled,
                    hapticsEnabled = hapticsEnabled,
                    onPlayPause = onMusicPlayPause,
                    onNext = onMusicNext,
                    onPrevious = onMusicPrevious,
                    onToggleRepeat = onMusicToggleRepeat,
                    onToggleShuffle = onMusicToggleShuffle,
                    onToggleMute = onToggleMute,
                    onVolumeChange = onMusicVolumeChange,
                    onToggleSfx = onToggleSfx,
                    onToggleHaptics = onToggleHaptics,
                )
            }

            if (allExercisesDone || showRpeFinish) {
                MatteCard(highlightBorder = true, padding = 14.dp) {
                    Text("كيف كان مستوى صعوبة الجلسة؟", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text("نستخدم تقييمك لضبط التدرّج التلقائي للجلسة القادمة.", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RpeRating.entries.forEach { rpe ->
                            PillChip(rpe.labelAr, false, modifier = Modifier.weight(1f).testTag("rpe_${rpe.name.lowercase()}")) {
                                onFinishWithRpe(rpe)
                            }
                        }
                    }
                }
            } else {
                PrimaryLimeButton(
                    text = if (state.restSecondsRemaining > 0) "تخطّي الراحة والمتابعة" else "إنهاء المجموعة",
                    icon = Icons.Rounded.CheckCircle,
                    onClick = { if (state.restSecondsRemaining > 0) onSkipRest() else onCompleteCurrentSet() },
                    modifier = Modifier.testTag("active_complete_set_button"),
                )
                TextButton(onClick = { showRpeFinish = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("إنهاء الجلسة الآن وحفظ التقدم", color = palette.textSecondary)
                }
            }
        }
    }
}

@Composable
fun PreWorkoutAdDialog(
    countdownSeconds: Int,
    onSkip: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    Dialog(onDismissRequest = { if (countdownSeconds <= 0) onSkip() }) {
        MatteCard(highlightBorder = true, padding = 20.dp) {
            Text("إعلان تجريبي قبل التمرين", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("وضع الاختبار مفعّل — لا يوجد SDK إعلانات حقيقي للحفاظ على توافق التطبيق.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(14.dp))
            PrimaryLimeButton(
                text = if (countdownSeconds > 0) "تخطي وابدأ التمرين (${countdownSeconds}ث)" else "ابدأ التمرين الآن",
                onClick = onSkip,
                enabled = countdownSeconds <= 0,
            )
        }
    }
}

@Composable
fun AboutContiplineDialog(onClose: () -> Unit) {
    val palette = LocalContiplinePalette.current
    Dialog(onDismissRequest = onClose) {
        MatteCard(padding = 20.dp) {
            Text("Contipline", style = MaterialTheme.typography.headlineSmall, color = palette.limeAccent)
            Spacer(modifier = Modifier.height(4.dp))
            Text("الإصدار ${AppConfig.APP_VERSION}", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "تطبيق تدريب منزلي بوزن الجسم فقط بدون معدات وبدون إنترنت بعد أول تحميل لمجسم العضلات. تُحفظ جميع بياناتك وسجلاتك محلياً على جهازك بالكامل.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ترخيص المجسم ثلاثي الأبعاد: human-muscle-rig (CC BY 4.0) — Robin Neubauer & BodyParts3D\nالمصدر: ${ModelRepository.MODEL_DOWNLOAD_URL}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryLimeButton(text = "إغلاق", onClick = onClose)
        }
    }
}

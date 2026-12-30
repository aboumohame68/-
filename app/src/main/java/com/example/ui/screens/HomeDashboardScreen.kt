package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseDatabase
import com.example.data.WorkoutGenerator
import com.example.model.BodyPartCategory
import com.example.model.InjuryArea
import com.example.ui.ContiplineUiState
import com.example.ui.components.ContiplineLogoMark
import com.example.ui.components.MatteCard
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryMatteButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusDot
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalContiplinePalette
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    uiState: ContiplineUiState,
    onStartTodayWorkout: () -> Unit,
    onRegenerateToday: () -> Unit,
    onOpenOnDemandGenerator: (BodyPartCategory) -> Unit,
    onOpenExercise: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val profile = uiState.snapshot.profile
    val progress = uiState.snapshot.progress
    val today = uiState.todayWorkout
    val activeInjuries = profile.injuries - InjuryArea.NONE

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header: Greeting + Streak Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ContiplineLogoMark()
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (profile.name.isNotBlank()) "أهلاً، ${profile.name}" else "Contipline",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "المستوى ${progress.level} • ${profile.primaryGoal.labelAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                    )
                }
            }

            Surface(
                color = palette.cardSurface,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, palette.divider),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (progress.currentStreakDays > 0) palette.signalOrange else palette.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${progress.currentStreakDays}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                    )
                }
            }
        }

        // Compact XP Progress Strip
        MatteCard(padding = 14.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("تقدم المستوى ${progress.level}", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                Text("${progress.xpIntoCurrentLevel} / ${progress.xpPerLevel} XP", style = MaterialTheme.typography.labelMedium, color = palette.limeAccent)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (progress.xpIntoCurrentLevel.toFloat() / progress.xpPerLevel).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                color = palette.limeAccent,
                trackColor = palette.groupedRowSurface,
            )
            if (activeInjuries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.warning, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "فلتر أمان الإصابات مفعّل: ${activeInjuries.joinToString("، ") { it.labelAr }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.warning,
                    )
                }
            }
        }

        // Today's Procedurally Generated Workout Hero Card
        MatteCard(highlightBorder = true, padding = 18.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = palette.limeAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "خطة اليوم المخصّصة",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.limeAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "${today.estimatedMinutes} دقيقة",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(today.titleAr, style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(today.subtitleAr, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                today.targetMuscleIds.forEach { muscleId ->
                    Surface(
                        color = palette.groupedRowSurface,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusDot(ContiplineThemes.muscleColor(muscleId))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(WorkoutGenerator.muscleNameAr(muscleId), style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            // Preview exercise rows (tap to inspect)
            today.items.take(4).forEach { item ->
                val ex = ExerciseDatabase.findById(item.exerciseId) ?: return@forEach
                val targetLabel = if (ex.isTimed) "${item.targetValue} ث" else "${item.targetValue} تكرار"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenExercise(ex.id) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        StatusDot(ContiplineThemes.muscleColor(ex.primaryMuscleId))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(ex.nameAr, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                            if (item.substitutedForInjury && item.originalExerciseName != null) {
                                Text("بديل آمن عن: ${item.originalExerciseName}", style = MaterialTheme.typography.labelSmall, color = palette.warning)
                            }
                        }
                    }
                    Text("${item.sets} × $targetLabel", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                }
            }
            if (today.items.size > 4) {
                Text(
                    text = "+ ${today.items.size - 4} تمارين أخرى في الجلسة",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            PrimaryLimeButton(
                text = "ابدأ تمرين اليوم",
                icon = Icons.Rounded.PlayArrow,
                onClick = onStartTodayWorkout,
                modifier = Modifier.testTag("home_start_today_button"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SecondaryMatteButton(
                    text = "توليد تمرين جديد الآن",
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = { onOpenOnDemandGenerator(BodyPartCategory.CHEST) },
                    modifier = Modifier.weight(1f).testTag("home_ondemand_button"),
                )
                SecondaryMatteButton(
                    text = "بديل",
                    icon = Icons.Rounded.Refresh,
                    onClick = onRegenerateToday,
                    modifier = Modifier.testTag("home_regenerate_button"),
                )
            }
        }

        // Targeted Muscle-Group Picker Cards (2-column grid)
        SectionHeader("تحدي إضافي حسب العضلة")
        val categories = BodyPartCategory.entries
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            categories.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { cat ->
                        val catMuscles = ExerciseDatabase.byCategory(cat).map { it.primaryMuscleId }.distinct()
                        val avgRecovery = if (catMuscles.isEmpty()) 100 else catMuscles.map {
                            uiState.snapshot.muscleRecovery[it]?.recoveryPercent ?: 100
                        }.average().roundToInt()
                        val statusColor = when {
                            avgRecovery >= 80 -> palette.success
                            avgRecovery >= 50 -> palette.warning
                            else -> palette.signalOrange
                        }
                        val count = ExerciseDatabase.byCategory(cat).size

                        MatteCard(
                            modifier = Modifier.weight(1f).testTag("home_cat_${cat.name.lowercase()}"),
                            padding = 14.dp,
                            onClick = { onOpenOnDemandGenerator(cat) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(cat.labelAr, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                StatusDot(statusColor)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "جاهزية $avgRecovery%",
                                style = MaterialTheme.typography.labelLarge,
                                color = statusColor,
                            )
                            Text(
                                text = "$count تمارين بدون معدات",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

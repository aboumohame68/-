package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseDatabase
import com.example.locales.AppLanguage
import com.example.model.DailyCheckIn
import com.example.model.DayType
import com.example.ui.ContiplineUiState
import com.example.ui.components.ContiplineCard
import com.example.ui.components.ContiplineEmblem
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette

@Composable
fun HomeDashboardScreen(
    uiState: ContiplineUiState,
    onStartTodayWorkout: () -> Unit,
    onSelectProgramLength: (Int) -> Unit,
    onSubmitCheckIn: (DailyCheckIn) -> Unit,
    onRescheduleMissed: () -> Unit,
    onToggleMissedPreview: () -> Unit,
    onAddWater: (Int) -> Unit,
    onOpenExercise: (String) -> Unit,
    onOpenUpgrade: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val isAr = uiState.snapshot.prefs.language == AppLanguage.AR
    val coach = uiState.snapshot.coach
    val today = uiState.todayProgramDay
    val nutrition = uiState.nutritionTargets
    val wellness = uiState.snapshot.wellness

    var energy by remember(coach.dailyCheckIn) { mutableIntStateOf(coach.dailyCheckIn.energy) }
    var soreness by remember(coach.dailyCheckIn) { mutableIntStateOf(coach.dailyCheckIn.soreness) }
    var sleepQ by remember(coach.dailyCheckIn) { mutableIntStateOf(coach.dailyCheckIn.sleepQuality) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ContiplineEmblem(modifier = Modifier.size(38.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (uiState.snapshot.profile.name.isNotBlank()) {
                            if (isAr) "أهلاً، ${uiState.snapshot.profile.name}" else "Ready, ${uiState.snapshot.profile.name}"
                        } else "CONTIPLINE",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "${strings["home_coach_title"]} • ${strings["tagline"]}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primaryAccent,
                    )
                }
            }
            if (!uiState.snapshot.prefs.isAdFree) {
                Surface(
                    color = palette.primaryAccent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.primaryAccent),
                    modifier = Modifier.clickable { onOpenUpgrade() }.testTag("home_upgrade_pill"),
                ) {
                    Text(
                        text = "$2 PRO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.primaryAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Discipline Score + Streak Hero Card
        ContiplineCard(elevated = true, accentBorder = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(modifier = Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sweep = (coach.disciplineScore / 100f) * 360f
                        drawArc(
                            color = palette.metallicBorder.copy(alpha = 0.45f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = palette.primaryAccent,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${coach.disciplineScore}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings["home_discipline_score"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = palette.primaryAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "${strings["home_streak"]}: ${coach.streakDays} ${strings["home_days"]}",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.primaryAccent,
                        )
                    }
                    // Program Length Selector (30 / 60 / 90)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 60, 90).forEach { len ->
                            val active = coach.selectedProgramLength == len
                            Surface(
                                color = if (active) palette.primaryAccent else palette.surfaceGlass,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (active) palette.primaryAccent else palette.metallicBorder),
                                modifier = Modifier.clickable { onSelectProgramLength(len) },
                            ) {
                                Text(
                                    text = "${len}D",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) androidx.compose.ui.graphics.Color(0xFF1A1410) else palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Strict Missed-Session Accountability Notice
        if (coach.missedYesterday) {
            ContiplineCard(accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = palette.warning)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings["home_missed_warning"],
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRescheduleMissed,
                    border = BorderStroke(1.dp, palette.warning),
                    modifier = Modifier.fillMaxWidth().testTag("reschedule_missed_button"),
                ) {
                    Text(strings["btn_reschedule"], color = palette.warning)
                }
            }
        }

        // Today's Strict Program Command Card
        ContiplineCard(elevated = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = when (today.dayType) {
                        DayType.REST -> palette.success.copy(alpha = 0.22f)
                        DayType.ACTIVE_RECOVERY -> palette.secondaryAccent.copy(alpha = 0.28f)
                        DayType.DELOAD -> palette.warning.copy(alpha = 0.22f)
                        DayType.TRAINING -> palette.primaryAccent.copy(alpha = 0.22f)
                    },
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = when (today.dayType) {
                            DayType.REST -> strings["home_rest_day"]
                            DayType.ACTIVE_RECOVERY -> strings["home_active_recovery"]
                            DayType.DELOAD -> if (isAr) "أسبوع تخفيف حمل" else "DELOAD DAY"
                            DayType.TRAINING -> if (isAr) "اليوم ${today.dayNumber} / ${coach.selectedProgramLength}" else "DAY ${today.dayNumber} / ${coach.selectedProgramLength}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Icon(
                    imageVector = if (today.dayType == DayType.REST || today.dayType == DayType.ACTIVE_RECOVERY) Icons.Rounded.SelfImprovement else Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = palette.primaryAccent,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isAr) today.titleAr else today.titleEn,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "\"${if (isAr) today.commandAr else today.commandEn}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )

            if (today.exerciseIds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    today.exerciseIds.take(4).forEach { id ->
                        val ex = ExerciseDatabase.findById(id) ?: return@forEach
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenExercise(ex.id) }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "• ${ex.localizedName(uiState.snapshot.prefs.language)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = "${ex.defaultSets} × ${ex.defaultReps}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.primaryAccent,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onStartTodayWorkout,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                    modifier = Modifier.fillMaxWidth().testTag("start_today_workout_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings["btn_start_workout"])
                }
            }
        }

        // Daily Check-In Widget
        ContiplineCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings["home_checkin_title"], style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Text(
                    text = if (isAr) "اختبار تنبيه الغياب" else "Test Missed Alert",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    modifier = Modifier.clickable { onToggleMissedPreview() }.padding(6.dp),
                )
            }
            CheckInSlider(strings["home_energy"], energy) { energy = it }
            CheckInSlider(strings["home_soreness"], soreness) { soreness = it }
            CheckInSlider(strings["home_sleep"], sleepQ) { sleepQ = it }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { onSubmitCheckIn(DailyCheckIn(energy, soreness, sleepQ, "today")) },
                border = BorderStroke(1.dp, palette.primaryAccent),
                modifier = Modifier.fillMaxWidth().testTag("submit_checkin_button"),
            ) {
                Text(strings["btn_save"], color = palette.primaryAccent)
            }
        }

        // Quick Nutrition & Hydration
        ContiplineCard {
            Text(strings["home_quick_nutrition"], style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroTile(strings["home_calories"], "${wellness.caloriesLogged}/${nutrition.calories}")
                MacroTile(strings["home_protein"], "${wellness.proteinLoggedG}/${nutrition.proteinG}g")
                MacroTile(strings["home_carbs"], "${nutrition.carbsG}g")
                MacroTile(strings["home_fats"], "${nutrition.fatsG}g")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = palette.primaryAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${strings["home_water"]}: ${wellness.waterCups}/${nutrition.waterGoalCups}", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                    LinearProgressIndicator(
                        progress = { (wellness.waterCups.toFloat() / nutrition.waterGoalCups.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = palette.primaryAccent,
                        trackColor = palette.metallicBorder.copy(alpha = 0.35f),
                    )
                }
                IconButton(onClick = { onAddWater(-1) }) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = palette.textSecondary) }
                IconButton(onClick = { onAddWater(1) }) { Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.primaryAccent) }
            }
        }

        Spacer(modifier = Modifier.height(130.dp)) // Space for persistent mini-player & bottom bar
    }
}

@Composable
private fun CheckInSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    val palette = LocalContiplinePalette.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary, modifier = Modifier.width(96.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 1f..5f,
            steps = 3,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent),
        )
        Text("$value/5", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.primaryAccent)
    }
}

@Composable
private fun MacroTile(label: String, value: String) {
    val palette = LocalContiplinePalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}

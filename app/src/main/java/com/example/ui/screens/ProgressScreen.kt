package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MuscleCatalog
import com.example.locales.AppLanguage
import com.example.model.UnitSystem
import com.example.ui.ContiplineUiState
import com.example.ui.components.ContiplineCard
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    uiState: ContiplineUiState,
    onAddWater: (Int) -> Unit,
    onLogQuickMeal: (Int, Int) -> Unit,
    onUpdateSleep: (Float) -> Unit,
    onToggleSupplement: (String) -> Unit,
    onLogWeight: (Float) -> Unit,
    onAddPhotoStub: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val isAr = uiState.snapshot.prefs.language == AppLanguage.AR
    val isImperial = uiState.snapshot.prefs.unitSystem == UnitSystem.IMPERIAL
    val wellness = uiState.snapshot.wellness
    val nutrition = uiState.nutritionTargets

    var calcWeight by remember { mutableFloatStateOf(80f) }
    var calcReps by remember { mutableFloatStateOf(6f) }
    var logWeightInput by remember(uiState.snapshot.profile.weightKg) { mutableFloatStateOf(uiState.snapshot.profile.weightKg) }

    val est1RmKg = calcWeight * (1f + calcReps / 30f)
    val unitLabel = if (isImperial) "lb" else "kg"
    fun fmtWt(kg: Float): String {
        val v = if (isImperial) kg * 2.20462f else kg
        return "${v.roundToInt()} $unitLabel"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(strings["progress_title"], style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)

        // Weight Trend Chart
        ContiplineCard(elevated = true) {
            Text(if (isAr) "منحنى الوزن" else "Weight Trend", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            val pts = uiState.snapshot.weightTrend
            if (pts.size >= 2) {
                Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                    val minW = (pts.minOf { it.weightKg } - 1f)
                    val maxW = (pts.maxOf { it.weightKg } + 1f).coerceAtLeast(minW + 2f)
                    val path = Path()
                    pts.forEachIndexed { idx, entry ->
                        val x = (idx.toFloat() / (pts.size - 1)) * size.width
                        val y = size.height - ((entry.weightKg - minW) / (maxW - minW)) * size.height
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color = palette.primaryAccent, radius = 4.dp.toPx(), center = Offset(x, y))
                    }
                    drawPath(path, color = palette.primaryAccent, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = { logWeightInput = (logWeightInput - 0.5f).coerceAtLeast(35f) }) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = palette.textSecondary) }
                Text(fmtWt(logWeightInput), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                IconButton(onClick = { logWeightInput = (logWeightInput + 0.5f).coerceAtMost(200f) }) { Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.primaryAccent) }
                Button(onClick = { onLogWeight(logWeightInput) }, colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent)) {
                    Text(strings["btn_save"])
                }
            }
        }

        // Muscle Recovery Heatmap
        ContiplineCard {
            Text(strings["progress_heatmap"], style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MuscleCatalog.allGroups.forEach { m ->
                    val rec = uiState.snapshot.muscleRecovery[m.id]
                    val pct = rec?.recoveryPercent ?: 90
                    val barColor = when {
                        pct >= 80 -> palette.success
                        pct >= 60 -> palette.warning
                        else -> palette.danger
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isAr) m.nameAr else m.englishHint, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, modifier = Modifier.width(96.dp))
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = barColor,
                            trackColor = palette.metallicBorder.copy(alpha = 0.35f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("$pct%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = barColor, modifier = Modifier.width(36.dp))
                    }
                }
            }
        }

        // Personal Records (PRs)
        ContiplineCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.primaryAccent)
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings["progress_prs"], style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            uiState.snapshot.prs.take(6).forEach { pr ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(pr.exerciseName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        Text("${pr.dateKey} • ${pr.bestReps} reps", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(fmtWt(pr.bestWeightKg), style = MaterialTheme.typography.labelLarge, color = palette.primaryAccent)
                        Text("1RM ~${fmtWt(pr.estimated1RmKg)}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
            }
        }

        // Est. 1RM Calculator
        ContiplineCard {
            Text(strings["progress_1rm"], style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("${fmtWt(calcWeight)} × ${calcReps.roundToInt()} reps  →  1RM: ${fmtWt(est1RmKg)}", style = MaterialTheme.typography.titleMedium, color = palette.primaryAccent)
            Slider(value = calcWeight, onValueChange = { calcWeight = it }, valueRange = 20f..220f, colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent))
            Slider(value = calcReps, onValueChange = { calcReps = it }, valueRange = 1f..15f, steps = 13, colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent))
        }

        // Nutrition, Hydration, Sleep & Supplements
        ContiplineCard {
            Text(strings["progress_nutrition"], style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("${strings["home_calories"]}: ${wellness.caloriesLogged} / ${nutrition.calories} kcal • ${strings["home_protein"]}: ${wellness.proteinLoggedG} / ${nutrition.proteinG}g", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onLogQuickMeal(450, 35) }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, palette.metallicBorder)) {
                    Text("+450 / 35g P", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = { onAddWater(1) }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, palette.primaryAccent)) {
                    Text("+1 Water (${wellness.waterCups}/${nutrition.waterGoalCups})", style = MaterialTheme.typography.labelSmall, color = palette.primaryAccent)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Hotel, contentDescription = null, tint = palette.primaryAccent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${strings["home_sleep"]}: ${String.format(java.util.Locale.US, "%.1f", wellness.sleepHours)}h", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                Slider(value = wellness.sleepHours, onValueChange = onUpdateSleep, valueRange = 4f..11f, modifier = Modifier.weight(1f), colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent))
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Creatine", "Protein Whey", "Omega-3", "Magnesium").forEach { sup ->
                    SelectChip(sup, sup in wellness.supplementsTaken) { onToggleSupplement(sup) }
                }
            }
        }

        // Private Local Progress Photo Vault stub
        ContiplineCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings["progress_photos"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                OutlinedButton(onClick = onAddPhotoStub, border = BorderStroke(1.dp, palette.metallicBorder)) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Slot", style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                if (uiState.snapshot.progressPhotos.isEmpty()) "0 local check-in slots stored privately on-device."
                else "${uiState.snapshot.progressPhotos.size} private check-in slots logged locally.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
        }

        // Workout History
        ContiplineCard {
            Text(if (isAr) "سجل التمارين المكتملة" else "Workout History", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            uiState.snapshot.history.take(5).forEach { h ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(h.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        Text("${h.dateKey} • ${h.durationMinutes} min • ${h.totalSets} sets", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                    Text(fmtWt(h.totalVolumeKg), style = MaterialTheme.typography.labelLarge, color = palette.primaryAccent)
                }
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

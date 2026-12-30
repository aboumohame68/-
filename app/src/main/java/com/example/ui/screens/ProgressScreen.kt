package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.WorkoutGenerator
import com.example.model.CompletedWorkoutRecord
import com.example.ui.ContiplineUiState
import com.example.ui.components.MatteCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalContiplinePalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class DayChartPoint(
    val dateKey: String,
    val dayLabel: String,
    val minutes: Int,
    val sets: Int,
)

/**
 * Pure training progress & real analytics screen (Zero food/water/calories/supplements, zero fake data).
 * Organized into 3 main cards per user choice:
 * 1) Monthly Commitment Calendar
 * 2) Lightweight Weekly Activity Canvas Chart (last 7 real days)
 * 3) Muscle Balance & Recovery Map
 * Followed by real Personal Records & History Log.
 */
@Composable
fun ProgressScreen(
    uiState: ContiplineUiState,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val progress = uiState.snapshot.progress
    val history = uiState.snapshot.history
    val totalMinutes = remember(history) { history.sumOf { it.durationMinutes } }
    val trainedDateSet = remember(history) { history.map { it.dateKey }.toSet() }
    val weeklyPoints = remember(history) { buildLast7DaysChart(history) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("التقدم والتحليلات", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)

        // Summary 2x2 Strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("السلسلة الحالية", "${progress.currentStreakDays} يوم", palette.signalOrange, Modifier.weight(1f))
            StatTile("الجلسات المكتملة", "${history.size}", palette.limeAccent, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("دقائق النشاط", "$totalMinutes د", palette.textPrimary, Modifier.weight(1f))
            StatTile("المستوى", "المستوى ${progress.level}", palette.limeAccent, Modifier.weight(1f))
        }

        // Card 1: Monthly Commitment Calendar
        SectionHeader("1. تقويم الالتزام الشهري")
        MonthlyCommitmentCard(trainedDates = trainedDateSet)

        // Card 2: Lightweight Weekly Canvas Bar Chart
        SectionHeader("2. النشاط الأسبوعي (آخر 7 أيام)")
        WeeklyActivityChartCard(points = weeklyPoints, hasAnyHistory = history.isNotEmpty())

        // Card 3: Muscle Balance & Recovery Map
        SectionHeader("3. توازن واستشفاء العضلات")
        MatteCard(padding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val maxVol = (uiState.snapshot.muscleRecovery.values.maxOfOrNull { it.weeklyVolumeReps } ?: 0).coerceAtLeast(1)
                WorkoutGenerator.allMuscleIds.forEach { id ->
                    val state = uiState.snapshot.muscleRecovery[id]
                    val pct = state?.recoveryPercent ?: 100
                    val vol = state?.weeklyVolumeReps ?: 0
                    val barColor = when {
                        pct >= 80 -> palette.success
                        pct >= 50 -> palette.warning
                        else -> palette.signalOrange
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(WorkoutGenerator.muscleNameAr(id), style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            Text(
                                text = "استشفاء $pct% • $vol وحدة",
                                style = MaterialTheme.typography.labelSmall,
                                color = ContiplineThemes.muscleColor(id),
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                            color = barColor,
                            trackColor = palette.groupedRowSurface,
                        )
                        if (vol > 0) {
                            LinearProgressIndicator(
                                progress = { (vol.toFloat() / maxVol).coerceIn(0.05f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(999.dp)),
                                color = palette.limeAccent.copy(alpha = 0.65f),
                                trackColor = Color.Transparent,
                            )
                        }
                    }
                }
            }
        }

        // Personal Records
        SectionHeader("الأرقام القياسية")
        if (uiState.snapshot.prs.isEmpty()) {
            EmptyAnalyticsCard(
                icon = Icons.Rounded.EmojiEvents,
                message = "لا توجد أرقام قياسية مسجّلة بعد. أكمل أول جلسة تدريب لتبدأ بتسجيل أرقامك الحقيقية تلقائياً.",
            )
        } else {
            MatteCard(padding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.snapshot.prs.forEach { pr ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pr.labelAr, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                                Text(pr.dateKey, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                            Text(pr.valueText, style = MaterialTheme.typography.titleMedium, color = palette.signalOrange)
                        }
                    }
                }
            }
        }

        // Workout History Log
        SectionHeader("سجل التمارين الفعلي")
        if (history.isEmpty()) {
            EmptyAnalyticsCard(
                icon = Icons.Rounded.CalendarMonth,
                message = "سجلك فارغ حالياً — ابدأ تمرين اليوم من الصفحة الرئيسية ليظهر هنا مع المدة والمجموعات وتقييم الأداء.",
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                history.take(30).forEach { rec ->
                    MatteCard(padding = 14.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.titleAr, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text(
                                    text = "${rec.dateKey} • ${rec.totalSets} مجموعات • ${rec.durationMinutes} د",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                )
                            }
                            Surface(color = palette.limeAccent.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                                Text(
                                    rec.rpe.labelAr,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.limeAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MonthlyCommitmentCard(trainedDates: Set<String>) {
    val palette = LocalContiplinePalette.current
    val calData = remember(trainedDates) { buildCurrentMonthGrid(trainedDates) }

    MatteCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(calData.monthLabelAr, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text("${calData.trainedCountInMonth} يوم تدريب", style = MaterialTheme.typography.labelMedium, color = palette.limeAccent)
        }
        Spacer(modifier = Modifier.height(10.dp))

        // Weekday header (Sat -> Fri Arabic compact)
        val headers = listOf("س", "ح", "ن", "ث", "ر", "خ", "ج")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            headers.forEach { h ->
                Text(
                    text = h,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        // Weeks grid
        calData.weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { cell ->
                    if (cell == null) {
                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        val bg = when {
                            cell.trained -> palette.limeAccent
                            else -> palette.groupedRowSurface
                        }
                        val borderColor = if (cell.isToday && !cell.trained) palette.limeAccent else Color.Transparent
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(width = if (cell.isToday) 1.5.dp else 0.dp, color = borderColor, shape = RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${cell.dayOfMonth}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (cell.trained || cell.isToday) FontWeight.Bold else FontWeight.Normal,
                                ),
                                color = if (cell.trained) palette.textOnAccent else palette.textPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyActivityChartCard(points: List<DayChartPoint>, hasAnyHistory: Boolean) {
    val palette = LocalContiplinePalette.current
    val maxMinutes = remember(points) { (points.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(10) }
    val weekTotalMin = remember(points) { points.sumOf { it.minutes } }
    val weekTotalSets = remember(points) { points.sumOf { it.sets } }

    MatteCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("إجمالي آخر 7 أيام", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text("$weekTotalMin د • $weekTotalSets مجموعة", style = MaterialTheme.typography.labelMedium, color = palette.limeAccent)
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (!hasAnyHistory) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = palette.textSecondary)
                Spacer(modifier = Modifier.padding(4.dp))
                Text(
                    text = "لا توجد جلسات خلال آخر 7 أيام — ستظهر أعمدتك الحقيقية بعد أول تمرين.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            val barColor = palette.limeAccent
            val trackColor = palette.groupedRowSurface
            val gridColor = palette.divider

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp),
            ) {
                val count = points.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.48f).coerceIn(10f, 36f)
                val usableHeight = size.height - 12f

                // Subtle horizontal reference gridlines
                listOf(0.25f, 0.5f, 0.75f, 1.0f).forEach { frac ->
                    val y = size.height - usableHeight * frac
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                }

                points.forEachIndexed { idx, pt ->
                    val centerX = slotWidth * idx + slotWidth * 0.5f
                    // Track pill
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(centerX - barWidth / 2f, size.height - usableHeight),
                        size = Size(barWidth, usableHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                    )
                    if (pt.minutes > 0) {
                        val frac = (pt.minutes.toFloat() / maxMinutes).coerceIn(0.08f, 1f)
                        val barH = usableHeight * frac
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(centerX - barWidth / 2f, size.height - barH),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { pt ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(pt.dayLabel, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        Text(if (pt.minutes > 0) "${pt.minutes}د" else "—", style = MaterialTheme.typography.labelSmall, color = if (pt.minutes > 0) palette.limeAccent else palette.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAnalyticsCard(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String) {
    val palette = LocalContiplinePalette.current
    MatteCard(padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = palette.textSecondary)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    MatteCard(modifier = modifier, padding = 14.dp) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = valueColor)
    }
}

private data class MonthCell(val dayOfMonth: Int, val trained: Boolean, val isToday: Boolean)
private data class MonthGridData(val monthLabelAr: String, val trainedCountInMonth: Int, val weeks: List<List<MonthCell?>>)

private fun buildCurrentMonthGrid(trainedDates: Set<String>): MonthGridData {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val todayCal = Calendar.getInstance()
    val todayKey = fmt.format(todayCal.time)
    val monthNamesAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر",
    )
    val monthLabel = "${monthNamesAr[todayCal.get(Calendar.MONTH)]} ${todayCal.get(Calendar.YEAR)}"

    val cal = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Shift so Saturday = index 0
    val firstDayOffset = (cal.get(Calendar.DAY_OF_WEEK) % 7) // Sat=0, Sun=1, Mon=2..Fri=6

    val cells = mutableListOf<MonthCell?>()
    repeat(firstDayOffset) { cells.add(null) }
    var trainedCount = 0
    for (d in 1..daysInMonth) {
        cal.set(Calendar.DAY_OF_MONTH, d)
        val key = fmt.format(cal.time)
        val trained = key in trainedDates
        if (trained) trainedCount++
        cells.add(MonthCell(d, trained, key == todayKey))
    }
    while (cells.size % 7 != 0) cells.add(null)

    return MonthGridData(monthLabel, trainedCount, cells.chunked(7))
}

private fun buildLast7DaysChart(history: List<CompletedWorkoutRecord>): List<DayChartPoint> {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val shortDays = mapOf(
        Calendar.SATURDAY to "سبت",
        Calendar.SUNDAY to "أحد",
        Calendar.MONDAY to "اثن",
        Calendar.TUESDAY to "ثلا",
        Calendar.WEDNESDAY to "أرب",
        Calendar.THURSDAY to "خمي",
        Calendar.FRIDAY to "جمع",
    )
    val byDate = history.groupBy { it.dateKey }
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -6)
    return (0..6).map {
        val key = fmt.format(cal.time)
        val recs = byDate[key].orEmpty()
        val label = shortDays[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        cal.add(Calendar.DAY_OF_YEAR, 1)
        DayChartPoint(
            dateKey = key,
            dayLabel = label,
            minutes = recs.sumOf { it.durationMinutes },
            sets = recs.sumOf { it.totalSets },
        )
    }
}

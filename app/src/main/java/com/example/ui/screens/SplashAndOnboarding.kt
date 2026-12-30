package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.model.AppPreferences
import com.example.model.AuthMode
import com.example.model.FitnessLevel
import com.example.model.FocusArea
import com.example.model.Gender
import com.example.model.GraphicsQuality
import com.example.model.InjuryArea
import com.example.model.StrengthCalibration
import com.example.model.TrainingGoal
import com.example.model.UserProfile
import com.example.ui.components.ContiplineLogoMark
import com.example.ui.components.MatteCard
import com.example.ui.components.PillChip
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryMatteButton
import com.example.ui.theme.LocalContiplinePalette
import kotlin.math.roundToInt

/**
 * Clean native Welcome screen with honest Google Sign-In + instant offline Guest access.
 */
@Composable
fun WelcomeScreen(
    authNotice: String?,
    onContinueGoogle: () -> Unit,
    onContinueLocal: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ContiplineLogoMark(modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Contipline",
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "تدريب منزلي بوزن الجسم فقط.\nبلا معدات. بلا تعقيد. نتائج حقيقية.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetricPill("46+ تمريناً")
                MetricPill("بدون معدات")
                MetricPill("يعمل دون إنترنت")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!authNotice.isNullOrBlank()) {
                Surface(
                    color = palette.warning.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.warning.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = authNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.warning,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            PrimaryLimeButton(
                text = "المتابعة مباشرة (حفظ محلي)",
                icon = Icons.Rounded.FitnessCenter,
                onClick = onContinueLocal,
                modifier = Modifier.testTag("welcome_local_button"),
            )
            SecondaryMatteButton(
                text = "المتابعة بحساب Google",
                icon = Icons.Rounded.AccountCircle,
                onClick = onContinueGoogle,
                modifier = Modifier.fillMaxWidth().testTag("welcome_google_button"),
            )
        }
    }
}

@Composable
private fun MetricPill(label: String) {
    val palette = LocalContiplinePalette.current
    Surface(
        color = palette.cardSurface,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, palette.divider),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/**
 * Deep 8-step one-question-per-step personalization wizard (full Arabic RTL).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialProfile: UserProfile,
    initialPrefs: AppPreferences,
    isEditingExisting: Boolean = false,
    onCancel: (() -> Unit)? = null,
    onComplete: (UserProfile, GraphicsQuality, Boolean) -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val totalSteps = 8
    var step by remember { mutableIntStateOf(0) }

    // Collected personalization state
    var name by remember { mutableStateOf(initialProfile.name) }
    var gender by remember { mutableStateOf(initialProfile.gender) }
    var age by remember { mutableFloatStateOf(initialProfile.age.toFloat()) }
    var heightCm by remember { mutableFloatStateOf(initialProfile.heightCm) }
    var weightKg by remember { mutableFloatStateOf(initialProfile.weightKg) }
    var goal by remember { mutableStateOf(initialProfile.primaryGoal) }
    var level by remember { mutableStateOf(initialProfile.fitnessLevel) }
    var pushUps by remember { mutableFloatStateOf(initialProfile.calibration.maxPushUps.toFloat()) }
    var squats by remember { mutableFloatStateOf(initialProfile.calibration.maxSquats.toFloat()) }
    var crunches by remember { mutableFloatStateOf(initialProfile.calibration.maxCrunches.toFloat()) }
    var plankSec by remember { mutableFloatStateOf(initialProfile.calibration.maxPlankSeconds.toFloat()) }
    var focusAreas by remember { mutableStateOf(initialProfile.focusAreas) }
    var daysPerWeek by remember { mutableIntStateOf(initialProfile.trainingDaysPerWeek) }
    var durationMin by remember { mutableIntStateOf(initialProfile.sessionDurationMin) }
    var preferredTime by remember { mutableStateOf(initialProfile.preferredWorkoutTime) }
    var injuries by remember { mutableStateOf(initialProfile.injuries) }
    var graphics by remember { mutableStateOf(initialPrefs.graphicsQuality) }
    var soundEnabled by remember { mutableStateOf(initialPrefs.soundSfxEnabled) }

    val progress by animateFloatAsState(
        targetValue = (step + 1).toFloat() / totalSteps.toFloat(),
        animationSpec = tween(220),
        label = "onboarding_progress",
    )

    fun finishWizard() {
        val cleanedInjuries = if (injuries.isEmpty()) setOf(InjuryArea.NONE) else injuries
        val finalFocus = focusAreas.ifEmpty { setOf(FocusArea.FULL_BODY) }
        onComplete(
            initialProfile.copy(
                name = name.trim(),
                gender = gender,
                age = age.roundToInt(),
                heightCm = heightCm,
                weightKg = weightKg,
                primaryGoal = goal,
                fitnessLevel = level,
                calibration = StrengthCalibration(
                    maxPushUps = pushUps.roundToInt(),
                    maxSquats = squats.roundToInt(),
                    maxCrunches = crunches.roundToInt(),
                    maxPlankSeconds = plankSec.roundToInt(),
                ),
                focusAreas = finalFocus,
                trainingDaysPerWeek = daysPerWeek,
                sessionDurationMin = durationMin,
                preferredWorkoutTime = preferredTime,
                injuries = cleanedInjuries,
                authMode = if (initialProfile.authMode == AuthMode.NONE) AuthMode.GUEST else initialProfile.authMode,
                onboardingCompleted = true,
            ),
            graphics,
            soundEnabled,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        // Top navigation & progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (step > 0) {
                IconButton(onClick = { step -= 1 }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "رجوع", tint = palette.textPrimary)
                }
            } else if (isEditingExisting && onCancel != null) {
                TextButton(onClick = onCancel) {
                    Text("إلغاء", color = palette.textSecondary)
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }

            Text(
                text = "خطوة ${step + 1} من $totalSteps",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary,
            )

            if (step == 3) {
                TextButton(onClick = { step += 1 }) {
                    Text("تخطّي", color = palette.limeAccent)
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = palette.limeAccent,
            trackColor = palette.groupedRowSurface,
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Step content
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            modifier = Modifier.weight(1f),
            label = "onboarding_step_content",
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (currentStep) {
                    0 -> {
                        StepTitle("تعرّف عليك", "نستخدم بياناتك لضبط أبعاد جسمك ومستوى الشدة المناسب.")
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("الاسم المعروض") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.limeAccent,
                                unfocusedBorderColor = palette.divider,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary,
                                focusedContainerColor = palette.cardSurface,
                                unfocusedContainerColor = palette.cardSurface,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Gender.entries.forEach { g ->
                                PillChip(g.labelAr, gender == g, modifier = Modifier.weight(1f)) { gender = g }
                            }
                        }
                        SliderBlock("العمر", "${age.roundToInt()} سنة", age, 14f..75f) { age = it }
                        SliderBlock("الطول", "${heightCm.roundToInt()} سم", heightCm, 140f..215f) { heightCm = it }
                        SliderBlock("الوزن", "${weightKg.roundToInt()} كجم", weightKg, 40f..160f) { weightKg = it }
                    }

                    1 -> {
                        StepTitle("ما هو هدفك الرئيسي؟", "يتكيّف مولّد التمارين اليومية وفواصل الراحة مع هدفك.")
                        TrainingGoal.entries.forEach { g ->
                            OptionCard(
                                title = g.labelAr,
                                subtitle = g.subtitleAr,
                                selected = goal == g,
                                onClick = { goal = g },
                            )
                        }
                    }

                    2 -> {
                        StepTitle("ما هو مستواك الحالي؟", "كن صريحاً لنبدأ بحمل واقعي وآمن يزيد تدريجياً.")
                        FitnessLevel.entries.forEach { lv ->
                            OptionCard(
                                title = lv.labelAr,
                                subtitle = lv.subtitleAr,
                                selected = level == lv,
                                onClick = { level = lv },
                            )
                        }
                    }

                    3 -> {
                        StepTitle("معايرة القوة الأولية", "أقصى تكرارات متتالية تستطيع عملها الآن (اختياري).")
                        SliderBlock("الضغط (أو الركبتين/الحائط)", "${pushUps.roundToInt()} تكرار", pushUps, 0f..50f) { pushUps = it }
                        SliderBlock("السكوات بوزن الجسم", "${squats.roundToInt()} تكرار", squats, 0f..80f) { squats = it }
                        SliderBlock("تمارين البطن (كرنش)", "${crunches.roundToInt()} تكرار", crunches, 0f..80f) { crunches = it }
                        SliderBlock("ثبات البلانك", "${plankSec.roundToInt()} ثانية", plankSec, 10f..180f) { plankSec = it }
                    }

                    4 -> {
                        StepTitle("ما المناطق التي تريد التركيز عليها؟", "يمكنك اختيار أكثر من منطقة لتكرارها بذكاء.")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FocusArea.entries.forEach { fa ->
                                val selected = fa in focusAreas
                                PillChip(fa.labelAr, selected) {
                                    focusAreas = if (selected && focusAreas.size > 1) focusAreas - fa else focusAreas + fa
                                }
                            }
                        }
                    }

                    5 -> {
                        StepTitle("الجدول الأسبوعي ومدة الجلسة", "نبني لك جلسات يومية تناسب وقتك تماماً.")
                        Text("أيام التدريب أسبوعياً", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 4, 5, 6, 7).forEach { d ->
                                PillChip("$d أيام", daysPerWeek == d) { daysPerWeek = d }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("مدة الجلسة المستهدفة", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 15, 20, 30, 45).forEach { m ->
                                PillChip("$m د", durationMin == m) { durationMin = m }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("الوقت المفضل للتمرين", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("07:00" to "صباحاً 07:00", "13:00" to "ظهراً 13:00", "18:00" to "مساءً 18:00", "21:00" to "ليلاً 21:00").forEach { (code, label) ->
                                PillChip(label, preferredTime == code) { preferredTime = code }
                            }
                        }
                    }

                    6 -> {
                        StepTitle("الإصابات والقيود الصحية", "نستبدل تلقائياً أي تمرين مجهد للمفصل ببديل آمن تماماً.")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InjuryArea.entries.forEach { inj ->
                                val selected = inj in injuries
                                PillChip(
                                    label = inj.labelAr,
                                    selected = selected,
                                    accentColor = if (inj != InjuryArea.NONE && selected) palette.danger else null,
                                ) {
                                    injuries = when {
                                        inj == InjuryArea.NONE -> setOf(InjuryArea.NONE)
                                        selected -> (injuries - inj).ifEmpty { setOf(InjuryArea.NONE) }
                                        else -> (injuries - InjuryArea.NONE) + inj
                                    }
                                }
                            }
                        }
                    }

                    7 -> {
                        StepTitle("أداء الجهاز والصوت", "اضبط سرعة الرسوميات ثلاثية الأبعاد وتجهيز الصوت.")
                        GraphicsQuality.entries.forEach { q ->
                            OptionCard(
                                title = "رسوميات: ${q.labelAr}",
                                subtitle = q.subtitleAr,
                                selected = graphics == q,
                                onClick = { graphics = q },
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        MatteCard(onClick = { soundEnabled = !soundEnabled }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = palette.limeAccent)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("تفعيل المؤثرات الصوتية الخفيفة", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                        Text("يمكنك إضافة ملفات MP3 الخاصة بك لاحقاً من الإعدادات", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                    }
                                }
                                if (soundEnabled) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.limeAccent)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        PrimaryLimeButton(
            text = if (step < totalSteps - 1) "التالي" else "ابدأ خطتي الآن",
            onClick = {
                if (step < totalSteps - 1) step += 1 else finishWizard()
            },
            modifier = Modifier.testTag("onboarding_next_button"),
        )
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    val palette = LocalContiplinePalette.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = palette.textSecondary)
    }
}

@Composable
private fun OptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    MatteCard(highlightBorder = selected, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.limeAccent, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun SliderBlock(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    val palette = LocalContiplinePalette.current
    MatteCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
            Text(valueText, style = MaterialTheme.typography.titleMedium, color = palette.limeAccent)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.limeAccent,
                activeTrackColor = palette.limeAccent,
                inactiveTrackColor = palette.groupedRowSurface,
            ),
        )
    }
}

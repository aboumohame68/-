package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.locales.AppLanguage
import com.example.model.EquipmentType
import com.example.model.FitnessLevel
import com.example.model.Gender
import com.example.model.MotionIntensity
import com.example.model.TrainingGoal
import com.example.model.UserProfile
import com.example.ui.components.ContiplineCard
import com.example.ui.components.ContiplineEmblem
import com.example.ui.components.GymPhotoBackdrop
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette
import kotlin.math.roundToInt

@Composable
fun SplashScreen(
    motionIntensity: MotionIntensity,
    onContinue: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val emblemScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.72f,
        animationSpec = tween(700),
        label = "splash_scale",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(800),
        label = "splash_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onContinue() }
            .testTag("splash_screen"),
    ) {
        GymPhotoBackdrop(useHeroPhoto = true, motionIntensity = motionIntensity)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp)
                .alpha(contentAlpha),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ContiplineEmblem(
                modifier = Modifier
                    .size(124.dp)
                    .scale(emblemScale),
                accent = palette.primaryAccent,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "CONTIPLINE",
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings["tagline"],
                style = MaterialTheme.typography.titleMedium,
                color = palette.primaryAccent,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(36.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth(0.42f)
                    .height(4.dp),
                color = palette.primaryAccent,
                trackColor = palette.metallicBorder.copy(alpha = 0.4f),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialProfile: UserProfile,
    language: AppLanguage,
    motionIntensity: MotionIntensity,
    isEditingExisting: Boolean = false,
    onCancel: (() -> Unit)? = null,
    onSwitchLanguage: (AppLanguage) -> Unit,
    onComplete: (UserProfile, useGoogleStub: Boolean) -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val isAr = language == AppLanguage.AR

    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(initialProfile.name) }
    var age by remember { mutableFloatStateOf(initialProfile.age.toFloat()) }
    var gender by remember { mutableStateOf(initialProfile.gender) }
    var heightCm by remember { mutableFloatStateOf(initialProfile.heightCm) }
    var weightKg by remember { mutableFloatStateOf(initialProfile.weightKg) }
    var targetWeightKg by remember { mutableFloatStateOf(initialProfile.targetWeightKg) }
    var level by remember { mutableStateOf(initialProfile.fitnessLevel) }
    var goal by remember { mutableStateOf(initialProfile.primaryGoal) }
    var daysPerWeek by remember { mutableIntStateOf(initialProfile.trainingDaysPerWeek) }
    var equipment by remember { mutableStateOf(initialProfile.equipmentAccess) }
    var injuries by remember { mutableStateOf(initialProfile.injuries) }
    var prefTime by remember { mutableStateOf(initialProfile.preferredWorkoutTime) }

    fun buildProfile(): UserProfile = initialProfile.copy(
        name = name.trim().ifBlank { if (isAr) "رياضي Contipline" else "Athlete" },
        age = age.roundToInt(),
        gender = gender,
        heightCm = heightCm,
        weightKg = weightKg,
        targetWeightKg = targetWeightKg,
        fitnessLevel = level,
        primaryGoal = goal,
        trainingDaysPerWeek = daysPerWeek,
        equipmentAccess = equipment.ifEmpty { setOf(EquipmentType.BODYWEIGHT) },
        injuries = injuries.trim(),
        preferredWorkoutTime = prefTime.trim().ifBlank { "18:00" },
        onboardingCompleted = true,
    )

    Box(modifier = Modifier.fillMaxSize()) {
        GymPhotoBackdrop(useHeroPhoto = true, motionIntensity = motionIntensity)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar with instant language switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContiplineEmblem(modifier = Modifier.size(38.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CONTIPLINE", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val active = lang == language
                        Surface(
                            color = if (active) palette.primaryAccent else palette.surfaceGlass,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (active) palette.primaryAccent else palette.metallicBorder),
                            modifier = Modifier
                                .clickable { onSwitchLanguage(lang) }
                                .testTag("onboard_lang_${lang.code}"),
                        ) {
                            Text(
                                text = lang.code.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) (if (palette.isLight) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(0xFF1A1410)) else palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Column {
                Text(strings["onboarding_title"], style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Text(strings["onboarding_sub"], style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (step + 1) / 3f },
                    modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = palette.primaryAccent,
                    trackColor = palette.metallicBorder.copy(alpha = 0.4f),
                )
            }

            when (step) {
                0 -> {
                    ContiplineCard {
                        Text(
                            if (isAr) "الاسم والحساب" else "Identity & Account",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(if (isAr) "الاسم" else "Your Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("onboard_name_input"),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(if (isAr) "الجنس" else "Gender", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Gender.entries.forEach { g ->
                                SelectChip(
                                    label = if (isAr) g.labelAr else g.labelEn,
                                    selected = gender == g,
                                    onClick = { gender = g },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        if (!isEditingExisting) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { onComplete(buildProfile(), true) },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                                modifier = Modifier.fillMaxWidth().testTag("btn_continue_google"),
                            ) {
                                Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings["btn_continue_google"])
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                if (isAr) "ملاحظة: تسجيل Google جاهز كقالب (authService) ويعمل محلياً الآن دون حظر الوصول."
                                else "Google Auth uses a clean local stub ready for your OAuth client ID later.",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }

                1 -> {
                    ContiplineCard {
                        Text(
                            if (isAr) "القياسات الحيوية" else "Biometrics",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        MetricSlider(if (isAr) "العمر" else "Age", "${age.roundToInt()} yr", age, 14f..75f) { age = it }
                        MetricSlider(if (isAr) "الطول" else "Height", "${heightCm.roundToInt()} cm", heightCm, 140f..215f) { heightCm = it }
                        MetricSlider(if (isAr) "الوزن الحالي" else "Current Weight", "${weightKg.roundToInt()} kg", weightKg, 40f..160f) { weightKg = it }
                        MetricSlider(if (isAr) "الوزن المستهدف" else "Target Weight", "${targetWeightKg.roundToInt()} kg", targetWeightKg, 40f..160f) { targetWeightKg = it }
                    }
                }

                else -> {
                    ContiplineCard {
                        Text(if (isAr) "المستوى والهدف" else "Level & Primary Goal", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FitnessLevel.entries.forEach { lvl ->
                                SelectChip(if (isAr) lvl.labelAr else lvl.labelEn, level == lvl) { level = lvl }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TrainingGoal.entries.forEach { g ->
                                SelectChip(if (isAr) g.labelAr else g.labelEn, goal == g) { goal = g }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        MetricSlider(if (isAr) "أيام التدريب أسبوعياً" else "Training Days / Week", "$daysPerWeek days", daysPerWeek.toFloat(), 2f..6f) { daysPerWeek = it.roundToInt() }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(if (isAr) "المعدات المتوفرة" else "Equipment Access", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            EquipmentType.entries.forEach { eq ->
                                val active = eq in equipment
                                SelectChip(if (isAr) eq.labelAr else eq.labelEn, active) {
                                    equipment = if (active && equipment.size > 1) equipment - eq else equipment + eq
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = injuries,
                            onValueChange = { injuries = it },
                            label = { Text(if (isAr) "إصابات أو ملاحظات (اختياري)" else "Injuries / limitations (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = prefTime,
                            onValueChange = { prefTime = it },
                            label = { Text(if (isAr) "وقت التمرين المفضّل" else "Preferred workout time") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (step > 0 || onCancel != null) {
                    OutlinedButton(
                        onClick = { if (step > 0) step-- else onCancel?.invoke() },
                        border = BorderStroke(1.dp, palette.metallicBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(strings["btn_back"], color = palette.textPrimary)
                    }
                }
                Button(
                    onClick = {
                        if (step < 2) step++ else onComplete(buildProfile(), false)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                    modifier = Modifier.weight(1.4f).testTag("onboarding_next_finish_button"),
                ) {
                    if (step == 2 && !isEditingExisting) {
                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings["btn_continue_guest"])
                    } else {
                        Text(if (step < 2) strings["btn_next"] else strings["btn_finish"])
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetricSlider(label: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    val palette = LocalContiplinePalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Text(valueText, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primaryAccent)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent),
        )
    }
}

@Composable
fun SelectChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    Surface(
        modifier = modifier.clickable { onClick() },
        color = if (selected) palette.primaryAccent.copy(alpha = 0.28f) else palette.surfaceElevated.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) palette.primaryAccent else palette.metallicBorder),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
            color = if (selected) palette.textPrimary else palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

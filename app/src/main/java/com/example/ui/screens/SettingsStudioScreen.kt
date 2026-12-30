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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.ModelRepository
import com.example.locales.AppLanguage
import com.example.model.CardStylePreset
import com.example.model.MotionIntensity
import com.example.model.ThemePresetId
import com.example.model.UiDensity
import com.example.model.UnitSystem
import com.example.services.PaymentMethodOption
import com.example.ui.ContiplineUiState
import com.example.ui.components.ContiplineCard
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsStudioScreen(
    uiState: ContiplineUiState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemePresetId) -> Unit,
    onSetCustomAccent: (Long?) -> Unit,
    onSetCardStyle: (CardStylePreset) -> Unit,
    onSetDensity: (UiDensity) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetMotion: (MotionIntensity) -> Unit,
    onSetUnits: (UnitSystem) -> Unit,
    onSetHighlightIntensity: (Float) -> Unit,
    onSetReminder: (String, Boolean) -> Unit,
    onOpenProfileEditor: () -> Unit,
    onOpenUpgrade: () -> Unit,
    onOpenAbout: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: (String) -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val prefs = uiState.snapshot.prefs
    val isAr = prefs.language == AppLanguage.AR
    var importText by remember { mutableStateOf("") }
    var showImportBox by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(strings["settings_title"], style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)

        // $2 Remove Ads Upgrade Banner
        ContiplineCard(elevated = true, accentBorder = true) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = palette.primaryAccent, modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(if (prefs.isAdFree) "Ad-Free Active" else strings["upgrade_title"], style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        Text(if (prefs.isAdFree) "Thank you for supporting Contipline" else strings["upgrade_price"], style = MaterialTheme.typography.labelSmall, color = palette.primaryAccent)
                    }
                }
                Button(onClick = onOpenUpgrade, colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent), modifier = Modifier.testTag("settings_open_upgrade_button")) {
                    Text(if (prefs.isAdFree) "Manage" else "$2.00")
                }
            }
        }

        // Instant Multi-Language Switcher (AR RTL / EN / FR / ES)
        ContiplineCard {
            Text(strings["settings_language"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    SelectChip("${lang.nativeLabel} (${lang.code.uppercase()})", prefs.language == lang, modifier = Modifier.testTag("lang_chip_${lang.code}")) {
                        onSetLanguage(lang)
                    }
                }
            }
        }

        // 6 Theme Presets + Custom Accent Picker
        ContiplineCard {
            Text(strings["settings_theme"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemePresetId.entries.forEach { preset ->
                    val pPalette = ContiplineThemes.resolve(preset, null)
                    val selected = prefs.themePreset == preset
                    Surface(
                        color = if (selected) pPalette.primaryAccent.copy(alpha = 0.25f) else palette.surfaceElevated.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) pPalette.primaryAccent else palette.metallicBorder),
                        modifier = Modifier.clickable { onSetTheme(preset) }.testTag("theme_${preset.name.lowercase()}"),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(pPalette.primaryAccent))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) preset.labelAr else preset.labelEn, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(if (isAr) "لون إبراز مخصّص" else "Custom Accent Color", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(0xFFE59A3C, 0xFFDF414A, 0xFF63C5F2, 0xFF3EC48E, 0xFFAB47BC, 0xFFD4AF37).forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .clickable { onSetCustomAccent(hex) },
                    )
                }
            }
        }

        // Card Style, Density, Font Scale & Motion
        ContiplineCard {
            Text(strings["settings_card_style"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardStylePreset.entries.forEach { st ->
                    SelectChip(if (isAr) st.labelAr else st.labelEn, prefs.cardStyle == st) { onSetCardStyle(st) }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip("Compact", prefs.density == UiDensity.COMPACT) { onSetDensity(UiDensity.COMPACT) }
                SelectChip("Spacious", prefs.density == UiDensity.SPACIOUS) { onSetDensity(UiDensity.SPACIOUS) }
                SelectChip(if (prefs.unitSystem == UnitSystem.METRIC) "KG / CM" else "LB / FT", true) {
                    onSetUnits(if (prefs.unitSystem == UnitSystem.METRIC) UnitSystem.IMPERIAL else UnitSystem.METRIC)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("${strings["settings_motion"]}: ${prefs.motionIntensity.name}", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MotionIntensity.entries.forEach { m ->
                    SelectChip(m.name, prefs.motionIntensity == m) { onSetMotion(m) }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Font Scale: ${String.format(java.util.Locale.US, "%.2f", prefs.fontScale)}x", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            Slider(value = prefs.fontScale, onValueChange = onSetFontScale, valueRange = 0.88f..1.18f, colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent))
        }

        // 3D Muscle Highlight Intensity (Original GitHub 3D model preserves natural colors)
        ContiplineCard {
            Text(strings["settings_body"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings["anatomy_original_3d_badge"],
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${strings["settings_glow_intensity"]}: ${(prefs.muscleHighlightIntensity * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            Slider(
                value = prefs.muscleHighlightIntensity,
                onValueChange = onSetHighlightIntensity,
                valueRange = 0.25f..1.0f,
                colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent),
            )
        }

        // Smart Reminders
        ContiplineCard {
            Text(strings["settings_reminders"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            ReminderRow(if (isAr) "تذكير التمرين اليومي" else "Workout Time Alert", prefs.workoutReminderEnabled) { onSetReminder("workout", it) }
            ReminderRow(if (isAr) "تذكير شرب الماء" else "Hydration Reminder", prefs.waterReminderEnabled) { onSetReminder("water", it) }
            ReminderRow(if (isAr) "تذكير يوم الراحة" else "Rest Day Alert", prefs.restDayReminderEnabled) { onSetReminder("rest", it) }
            ReminderRow(if (isAr) "تذكير الفحص اليومي" else "Coach Check-In", prefs.coachCheckInEnabled) { onSetReminder("checkin", it) }
        }

        // Profile, Backup JSON, About & Reset
        ContiplineCard {
            Text(strings["settings_data"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenProfileEditor, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, palette.metallicBorder)) {
                Text(strings["settings_profile"])
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, palette.metallicBorder)) {
                    Text(strings["settings_export"], style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = { showImportBox = !showImportBox }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, palette.metallicBorder)) {
                    Text(strings["settings_import"], style = MaterialTheme.typography.labelSmall)
                }
            }
            if (showImportBox) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = importText, onValueChange = { importText = it }, label = { Text("Paste JSON backup") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Button(onClick = { onImportBackup(importText); showImportBox = false }, colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent)) {
                    Text(strings["btn_save"])
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, palette.metallicBorder)) {
                Text(strings["settings_about"])
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = onResetData, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, palette.danger)) {
                Text(strings["btn_reset"], color = palette.danger)
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
private fun ReminderRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalContiplinePalette.current
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = palette.primaryAccent))
    }
}

@Composable
fun UpgradeCheckoutDialog(
    isAdFree: Boolean,
    isAr: Boolean,
    onPurchase: (PaymentMethodOption) -> Unit,
    onToggleDevAdFree: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    var selected by remember { mutableStateOf(PaymentMethodOption.GOOGLE_PAY) }

    Dialog(onDismissRequest = onClose) {
        ContiplineCard(elevated = true, accentBorder = true, contentPadding = 18.dp) {
            Text(strings["upgrade_title"], style = MaterialTheme.typography.headlineSmall, color = palette.primaryAccent)
            Text(strings["upgrade_price"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                if (isAr) "• إزالة إعلانات التمارين نهائياً\n• دعم تطوير Contipline\n• قالب دفع آمن جاهز لربط Stripe / Play Billing"
                else "• Zero simulated exercise ads forever\n• Support Contipline development\n• Clean billingService ready for Stripe / Play Billing",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            PaymentMethodOption.entries.forEach { method ->
                val active = method == selected
                Surface(
                    color = if (active) palette.primaryAccent.copy(alpha = 0.22f) else palette.background.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(if (active) 1.4.dp else 1.dp, if (active) palette.primaryAccent else palette.metallicBorder),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { selected = method },
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (active) Icons.Rounded.CheckCircle else Icons.Rounded.CreditCard, contentDescription = null, tint = if (active) palette.primaryAccent else palette.textSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(if (isAr) method.labelAr else method.labelEn, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                            Text(method.subtitleEn, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings["upgrade_dev_toggle"], style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, modifier = Modifier.weight(1f))
                Switch(checked = isAdFree, onCheckedChange = onToggleDevAdFree, colors = SwitchDefaults.colors(checkedTrackColor = palette.primaryAccent))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text(strings["btn_cancel"]) }
                Button(onClick = { onPurchase(selected) }, colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent), modifier = Modifier.weight(1.3f).testTag("confirm_upgrade_stub_button")) {
                    Text("Pay $2.00 (Stub)")
                }
            }
        }
    }
}

@Composable
fun AboutLicensesDialog(onClose: () -> Unit) {
    val palette = LocalContiplinePalette.current
    Dialog(onDismissRequest = onClose) {
        ContiplineCard(elevated = true, accentBorder = true, contentPadding = 18.dp) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("About Contipline", style = MaterialTheme.typography.headlineSmall, color = palette.primaryAccent)
                Text("Forged by Consistency — Native Kotlin + Jetpack Compose + SceneView offline-first fitness architecture.", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                Text("3D Model Attribution (CC BY 4.0):\n• Robin Neubauer (human-muscle-rig)\n• BodyParts3D anatomical source data\n• Release: ${ModelRepository.MODEL_DOWNLOAD_URL}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text("Privacy & Play Compliance:\nAll profile, workout, nutrition, and backup data stay locally on your device. No live advertising SDKs or AD_ID permissions are bundled.", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onClose, colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent), modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            }
        }
    }
}

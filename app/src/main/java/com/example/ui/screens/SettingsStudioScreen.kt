package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import com.example.config.AppConfig
import com.example.model.AppThemeMode
import com.example.model.AuthMode
import com.example.model.CameraPreset
import com.example.model.CustomMusicTrack
import com.example.model.GraphicsQuality
import com.example.services.MusicPlayerState
import com.example.ui.ContiplineUiState
import com.example.ui.components.GroupedInsetCard
import com.example.ui.components.GroupedNavRow
import com.example.ui.components.GroupedRowDivider
import com.example.ui.components.GroupedSwitchRow
import com.example.ui.components.PillChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalContiplinePalette

/**
 * Native iOS / Material 3 grouped inset Settings screen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsStudioScreen(
    uiState: ContiplineUiState,
    onEditProfile: () -> Unit,
    onLinkGoogle: () -> Unit,
    onSetDefaultRest: (Int) -> Unit,
    onToggleAutoAdvance: (Boolean) -> Unit,
    onToggleMuscleTensionDefault: (Boolean) -> Unit,
    onSetDefaultCamera: (CameraPreset) -> Unit,
    onSetMusicVolume: (Float) -> Unit,
    onToggleMute: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleMetronome: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onImportMusicUris: (List<Uri>) -> Unit,
    onPlayTrack: (String) -> Unit,
    onDeleteTrack: (CustomMusicTrack) -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSetGraphicsQuality: (GraphicsQuality) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: (String) -> Unit,
    onResetProgress: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val profile = uiState.snapshot.profile
    val prefs = uiState.snapshot.prefs
    val musicState = uiState.musicPlayerState
    val tracks = uiState.snapshot.customTracks

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImportMusicUris(uris)
        }
    }

    var showRestPicker by remember { mutableStateOf(false) }
    var showCameraPicker by remember { mutableStateOf(false) }
    var showGraphicsPicker by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var resetConfirmStage by remember { mutableStateOf(0) } // 0=closed, 1=first confirm, 2=final confirm

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("الإعدادات", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)

        // 1. الحساب والملف الشخصي
        SectionHeader("الحساب والملف الشخصي")
        GroupedInsetCard {
            GroupedNavRow(
                icon = Icons.Rounded.Edit,
                title = "تعديل البيانات والأهداف والإصابات",
                subtitle = "${profile.name.ifBlank { "متدرب" }} • ${profile.fitnessLevel.labelAr}",
                onClick = onEditProfile,
            )
            GroupedRowDivider()
            GroupedNavRow(
                icon = Icons.Rounded.AccountCircle,
                title = "حالة حساب Google",
                valueText = if (profile.authMode == AuthMode.GOOGLE_STUB) "مرتبط" else "حفظ محلي",
                onClick = onLinkGoogle,
            )
        }

        // 2. التدريب
        SectionHeader("التدريب")
        GroupedInsetCard {
            GroupedNavRow(
                icon = Icons.Rounded.Timer,
                title = "الراحة الافتراضية بين المجموعات",
                valueText = "${prefs.defaultRestSeconds} ث",
                onClick = { showRestPicker = true },
            )
            GroupedRowDivider()
            GroupedSwitchRow(
                icon = Icons.Rounded.PlayArrow,
                title = "الانتقال التلقائي للمجموعة التالية",
                checked = prefs.autoAdvanceSets,
                onCheckedChange = onToggleAutoAdvance,
            )
            GroupedRowDivider()
            GroupedSwitchRow(
                icon = Icons.Rounded.Visibility,
                title = "إظهار توتر العضلات افتراضياً",
                checked = prefs.showMuscleTensionOverlay,
                onCheckedChange = onToggleMuscleTensionDefault,
            )
            GroupedRowDivider()
            GroupedNavRow(
                icon = Icons.Rounded.Videocam,
                title = "زاوية الكاميرا الافتراضية",
                valueText = prefs.defaultCameraAngle.labelAr,
                onClick = { showCameraPicker = true },
            )
        }

        // 3. الصوت والموسيقى
        SectionHeader("الصوت والموسيقى")
        GroupedInsetCard {
            GroupedNavRow(
                icon = Icons.Rounded.LibraryMusic,
                title = "إضافة مقاطع موسيقى خاصة",
                subtitle = "نسخ دائم بصيغ MP3 / M4A / WAV / OGG بدون إنترنت",
                valueText = "${tracks.size}",
                onClick = {
                    audioPicker.launch(arrayOf("audio/mpeg", "audio/mp4", "audio/wav", "audio/x-wav", "audio/ogg", "audio/*"))
                },
            )
            if (tracks.isNotEmpty()) {
                tracks.forEach { track ->
                    val isCurrentPlaying = musicState.currentTrackId == track.id && musicState.isPlaying
                    GroupedRowDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (musicState.currentTrackId == track.id) palette.limeAccent else palette.textPrimary,
                                maxLines = 1,
                            )
                            val durText = if (track.durationSec > 0) {
                                String.format(java.util.Locale.US, "%d:%02d", track.durationSec / 60, track.durationSec % 60)
                            } else "محفوظ محلياً"
                            Text(durText, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        IconButton(onClick = { onPlayTrack(track.id) }) {
                            Icon(
                                imageVector = if (isCurrentPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isCurrentPlaying) "إيقاف مؤقت" else "تشغيل",
                                tint = palette.limeAccent,
                            )
                        }
                        IconButton(onClick = { onDeleteTrack(track) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "حذف المقطع",
                                tint = palette.danger,
                            )
                        }
                    }
                }
                GroupedRowDivider()
                GroupedSwitchRow(
                    icon = Icons.Rounded.Repeat,
                    title = "تكرار المقطع الحالي",
                    checked = musicState.repeatEnabled,
                    onCheckedChange = { onToggleRepeat() },
                )
                GroupedRowDivider()
                GroupedSwitchRow(
                    icon = Icons.Rounded.Shuffle,
                    title = "تشغيل عشوائي للقائمة",
                    checked = musicState.shuffleEnabled,
                    onCheckedChange = { onToggleShuffle() },
                )
            }
            GroupedRowDivider()
            GroupedSwitchRow(
                icon = Icons.Rounded.VolumeOff,
                title = "كتم سريع للصوت والموسيقى",
                checked = prefs.isMuted,
                onCheckedChange = onToggleMute,
            )
            GroupedRowDivider()
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("مستوى صوت الموسيقى", style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                    Text("${if (prefs.isMuted) 0 else (prefs.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = palette.limeAccent)
                }
                Slider(
                    value = prefs.musicVolume,
                    onValueChange = onSetMusicVolume,
                    colors = SliderDefaults.colors(thumbColor = palette.limeAccent, activeTrackColor = palette.limeAccent, inactiveTrackColor = palette.groupedRowSurface),
                )
            }
            GroupedRowDivider()
            GroupedSwitchRow(
                icon = Icons.Rounded.VolumeUp,
                title = "المؤثرات الصوتية للتمرين",
                checked = prefs.soundSfxEnabled,
                onCheckedChange = onToggleSfx,
            )
            GroupedRowDivider()
            GroupedSwitchRow(
                icon = Icons.Rounded.FitnessCenter,
                title = "إيقاع الحركة (مترونوم هادئ)",
                checked = prefs.tempoMetronomeEnabled,
                onCheckedChange = onToggleMetronome,
            )
            GroupedRowDivider()
            GroupedSwitchRow(
                icon = Icons.Rounded.Vibration,
                title = "الاهتزاز التفاعلي",
                checked = prefs.hapticsEnabled,
                onCheckedChange = onToggleHaptics,
            )
        }

        // 4. الأداء والرسوميات (3D)
        SectionHeader("الأداء والرسوميات (3D)")
        GroupedInsetCard {
            GroupedNavRow(
                icon = Icons.Rounded.Speed,
                title = "جودة الرسوميات ثلاثية الأبعاد",
                valueText = prefs.graphicsQuality.labelAr,
                onClick = { showGraphicsPicker = true },
            )
            GroupedRowDivider()
            GroupedSwitchRow(
                icon = Icons.Rounded.DarkMode,
                title = "وضع الاستوديو الفاتح",
                subtitle = if (prefs.themeMode == AppThemeMode.LIGHT_STUDIO) "فاتح نظيف" else "داكن مطفي (الافتراضي)",
                checked = prefs.themeMode == AppThemeMode.LIGHT_STUDIO,
                onCheckedChange = { isLight ->
                    onSetThemeMode(if (isLight) AppThemeMode.LIGHT_STUDIO else AppThemeMode.DARK_MATTE)
                },
            )
        }

        // 5. البيانات
        SectionHeader("البيانات والنسخ الاحتياطي")
        GroupedInsetCard {
            GroupedNavRow(
                icon = Icons.Rounded.Download,
                title = "تصدير نسخة احتياطية (JSON)",
                onClick = onExportBackup,
            )
            GroupedRowDivider()
            GroupedNavRow(
                icon = Icons.Rounded.Upload,
                title = "استيراد نسخة احتياطية",
                onClick = { showImportDialog = true },
            )
            GroupedRowDivider()
            GroupedNavRow(
                icon = Icons.Rounded.DeleteForever,
                title = "إعادة ضبط التقدم والسجل",
                danger = true,
                onClick = { resetConfirmStage = 1 },
            )
        }

        // 6. حول التطبيق
        SectionHeader("حول التطبيق")
        GroupedInsetCard {
            GroupedNavRow(
                icon = Icons.Rounded.Info,
                title = "Contipline — الإصدار والتراخيص",
                valueText = AppConfig.APP_VERSION,
                onClick = onOpenAbout,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
    }

    if (showRestPicker) {
        AlertDialog(
            onDismissRequest = { showRestPicker = false },
            containerColor = palette.cardSurface,
            title = { Text("الراحة الافتراضية", color = palette.textPrimary) },
            text = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 45, 60, 90).forEach { sec ->
                        PillChip("$sec ثانية", prefs.defaultRestSeconds == sec) {
                            onSetDefaultRest(sec)
                            showRestPicker = false
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRestPicker = false }) { Text("إغلاق", color = palette.limeAccent) } },
        )
    }

    if (showCameraPicker) {
        AlertDialog(
            onDismissRequest = { showCameraPicker = false },
            containerColor = palette.cardSurface,
            title = { Text("زاوية الكاميرا الافتراضية", color = palette.textPrimary) },
            text = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CameraPreset.entries.forEach { preset ->
                        PillChip(preset.labelAr, prefs.defaultCameraAngle == preset) {
                            onSetDefaultCamera(preset)
                            showCameraPicker = false
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCameraPicker = false }) { Text("إغلاق", color = palette.limeAccent) } },
        )
    }

    if (showGraphicsPicker) {
        AlertDialog(
            onDismissRequest = { showGraphicsPicker = false },
            containerColor = palette.cardSurface,
            title = { Text("جودة الرسوميات 3D", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GraphicsQuality.entries.forEach { q ->
                        PillChip("${q.labelAr} — ${q.subtitleAr}", prefs.graphicsQuality == q, modifier = Modifier.fillMaxWidth()) {
                            onSetGraphicsQuality(q)
                            showGraphicsPicker = false
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showGraphicsPicker = false }) { Text("إغلاق", color = palette.limeAccent) } },
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = palette.cardSurface,
            title = { Text("استيراد نسخة JSON", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("الصق نص JSON هنا") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackup(importText)
                        importText = ""
                        showImportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.limeAccent, contentColor = palette.textOnAccent),
                ) { Text("استيراد") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("إلغاء", color = palette.textSecondary) } },
        )
    }

    if (resetConfirmStage == 1) {
        AlertDialog(
            onDismissRequest = { resetConfirmStage = 0 },
            containerColor = palette.cardSurface,
            title = { Text("هل تريد إعادة ضبط التقدم؟", color = palette.textPrimary) },
            text = { Text("سيتم مسح سجل التمارين والأرقام القياسية والسلسلة الحالية مع بقاء ملفك الشخصي.", color = palette.textSecondary) },
            confirmButton = {
                Button(
                    onClick = { resetConfirmStage = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.danger),
                ) { Text("متابعة") }
            },
            dismissButton = { TextButton(onClick = { resetConfirmStage = 0 }) { Text("إلغاء", color = palette.textSecondary) } },
        )
    } else if (resetConfirmStage == 2) {
        AlertDialog(
            onDismissRequest = { resetConfirmStage = 0 },
            containerColor = palette.cardSurface,
            title = { Text("تأكيد نهائي", color = palette.danger) },
            text = { Text("لا يمكن التراجع عن هذه العملية بعد تنفيذها.", color = palette.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        resetConfirmStage = 0
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.danger),
                    modifier = Modifier.testTag("settings_confirm_reset_final"),
                ) { Text("نعم، امسح التقدم") }
            },
            dismissButton = { TextButton(onClick = { resetConfirmStage = 0 }) { Text("تراجع", color = palette.textSecondary) } },
        )
    }
}

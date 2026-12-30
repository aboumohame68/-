package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ExerciseDatabase
import com.example.locales.AppLanguage
import com.example.model.MainTab
import com.example.ui.ContiplineViewModel
import com.example.ui.components.AudioPlayerDrawerSheet
import com.example.ui.components.ContiplineCard
import com.example.ui.components.GymPhotoBackdrop
import com.example.ui.components.PersistentAudioMiniPlayer
import com.example.ui.screens.AboutLicensesDialog
import com.example.ui.screens.AnatomyScreen
import com.example.ui.screens.ExerciseDetailDialog
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LiveWorkoutSessionDialog
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RoutineBuilderDialog
import com.example.ui.screens.SettingsStudioScreen
import com.example.ui.screens.SimulatedAdDialog
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TrainLibraryScreen
import com.example.ui.screens.UpgradeCheckoutDialog
import com.example.ui.theme.ContiplineTheme
import com.example.ui.theme.LocalContiplinePalette

class MainActivity : ComponentActivity() {

    private val viewModel: ContiplineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(uiState.toastMessage) {
                val message = uiState.toastMessage ?: return@LaunchedEffect
                snackbarHostState.showSnackbar(message)
                viewModel.consumeToast()
            }

            ContiplineTheme(prefs = uiState.snapshot.prefs, strings = uiState.strings) {
                val palette = LocalContiplinePalette.current
                val strings = uiState.strings
                val prefs = uiState.snapshot.prefs
                val isAr = prefs.language == AppLanguage.AR

                when {
                    uiState.showSplash -> SplashScreen(
                        motionIntensity = prefs.motionIntensity,
                        onContinue = viewModel::dismissSplash,
                    )

                    !uiState.snapshot.profile.onboardingCompleted -> OnboardingWizardScreen(
                        initialProfile = uiState.snapshot.profile,
                        language = prefs.language,
                        motionIntensity = prefs.motionIntensity,
                        onSwitchLanguage = viewModel::setLanguage,
                        onComplete = viewModel::completeOnboarding,
                    )

                    else -> Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = palette.background,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = palette.surfaceElevated.copy(alpha = 0.96f),
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                val navItems = listOf(
                                    Triple(MainTab.HOME, Icons.Rounded.Home, strings["nav_home"]),
                                    Triple(MainTab.TRAIN, Icons.Rounded.FitnessCenter, strings["nav_train"]),
                                    Triple(MainTab.ANATOMY, Icons.Rounded.AccessibilityNew, strings["nav_anatomy"]),
                                    Triple(MainTab.PROGRESS, Icons.Rounded.ShowChart, strings["nav_progress"]),
                                    Triple(MainTab.SETTINGS, Icons.Rounded.Tune, strings["nav_settings"]),
                                )
                                navItems.forEach { (tab, icon, label) ->
                                    NavigationBarItem(
                                        selected = uiState.activeTab == tab,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = palette.primaryAccent,
                                            selectedTextColor = palette.primaryAccent,
                                            indicatorColor = palette.primaryAccent.copy(alpha = 0.20f),
                                            unselectedIconColor = palette.textSecondary,
                                            unselectedTextColor = palette.textSecondary,
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Imposing cinematic gym photography backdrop across entire app
                            GymPhotoBackdrop(
                                useHeroPhoto = false,
                                motionIntensity = prefs.motionIntensity,
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(bottom = innerPadding.calculateBottomPadding()),
                            ) {
                                when (uiState.activeTab) {
                                    MainTab.HOME -> HomeDashboardScreen(
                                        uiState = uiState,
                                        onStartTodayWorkout = { viewModel.startWorkoutFromProgramDay(uiState.todayProgramDay) },
                                        onSelectProgramLength = viewModel::selectProgramLength,
                                        onSubmitCheckIn = viewModel::submitDailyCheckIn,
                                        onRescheduleMissed = viewModel::rescheduleMissedSession,
                                        onToggleMissedPreview = viewModel::triggerMissedSessionPreview,
                                        onAddWater = viewModel::addWaterCup,
                                        onOpenExercise = viewModel::openExerciseDetail,
                                        onOpenUpgrade = { viewModel.setShowUpgradeSheet(true) },
                                    )

                                    MainTab.TRAIN -> TrainLibraryScreen(
                                        uiState = uiState,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectDiscipline = viewModel::setDisciplineFilter,
                                        onSelectMuscle = viewModel::setMuscleFilter,
                                        onSelectEquipment = viewModel::setEquipmentFilter,
                                        onSelectDifficulty = viewModel::setDifficultyFilter,
                                        onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onOpenExercise = viewModel::openExerciseDetail,
                                        onOpenRoutineBuilder = { viewModel.setShowRoutineBuilder(true) },
                                        onStartRoutine = { rt -> viewModel.startWorkoutSession(rt.name, rt.exerciseIds) },
                                        onDuplicateRoutine = viewModel::duplicateRoutine,
                                    )

                                    MainTab.ANATOMY -> AnatomyScreen(
                                        uiState = uiState,
                                        onSelectMuscle = viewModel::selectAnatomyMuscle,
                                        onToggleSlowMotion = viewModel::toggleSlowMotion,
                                        onResetCamera = viewModel::resetCamera,
                                        onRetryDownload = viewModel::retryDownload,
                                        onSceneViewError = viewModel::reportSceneViewFailure,
                                        onJumpToExercises = viewModel::openExerciseFromAnatomy,
                                    )

                                    MainTab.PROGRESS -> ProgressScreen(
                                        uiState = uiState,
                                        onAddWater = viewModel::addWaterCup,
                                        onLogQuickMeal = viewModel::logQuickMeal,
                                        onUpdateSleep = viewModel::updateSleepHours,
                                        onToggleSupplement = viewModel::toggleSupplement,
                                        onLogWeight = viewModel::logBodyWeight,
                                        onAddPhotoStub = viewModel::addProgressPhotoStub,
                                    )

                                    MainTab.SETTINGS -> SettingsStudioScreen(
                                        uiState = uiState,
                                        onSetLanguage = viewModel::setLanguage,
                                        onSetTheme = viewModel::setThemePreset,
                                        onSetCustomAccent = viewModel::setCustomAccent,
                                        onSetCardStyle = viewModel::setCardStyle,
                                        onSetDensity = viewModel::setDensity,
                                        onSetFontScale = viewModel::setFontScale,
                                        onSetMotion = viewModel::setMotionIntensity,
                                        onSetUnits = viewModel::setUnitSystem,
                                        onSetHighlightIntensity = viewModel::setMuscleHighlightIntensity,
                                        onSetReminder = viewModel::setReminderToggle,
                                        onOpenProfileEditor = { viewModel.setShowProfileEditor(true) },
                                        onOpenUpgrade = { viewModel.setShowUpgradeSheet(true) },
                                        onOpenAbout = { viewModel.setShowAboutSheet(true) },
                                        onExportBackup = viewModel::exportBackup,
                                        onImportBackup = viewModel::importBackup,
                                        onResetData = viewModel::resetAllData,
                                    )
                                }

                                // Persistent Motivational Audio Mini-Player docked above BottomNav
                                PersistentAudioMiniPlayer(
                                    channel = viewModel.currentAudioChannel(),
                                    language = prefs.language,
                                    isPlaying = uiState.isAudioPlaying,
                                    isMuted = prefs.isMuted,
                                    progress = uiState.audioTrackProgress,
                                    onTogglePlay = viewModel::toggleAudioPlayPause,
                                    onPrev = viewModel::prevTrack,
                                    onNext = viewModel::nextTrack,
                                    onToggleMute = viewModel::toggleMute,
                                    onOpenDrawer = { viewModel.setShowAudioDrawer(true) },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 8.dp),
                                )
                            }
                        }
                    }
                }

                // --- Modals & Overlays ---

                if (uiState.showAudioDrawer) {
                    AudioPlayerDrawerSheet(
                        channels = viewModel.audioService.channels,
                        currentIndex = uiState.currentChannelIndex,
                        language = prefs.language,
                        isPlaying = uiState.isAudioPlaying,
                        volume = prefs.audioVolume,
                        loop = prefs.audioLoop,
                        autoDuck = prefs.autoDuckAudio,
                        onSelectChannel = viewModel::selectAudioChannel,
                        onTogglePlay = viewModel::toggleAudioPlayPause,
                        onVolumeChange = viewModel::setAudioVolume,
                        onToggleLoop = viewModel::toggleAudioLoop,
                        onToggleAutoDuck = viewModel::toggleAutoDuck,
                        onDismiss = { viewModel.setShowAudioDrawer(false) },
                    )
                }

                uiState.pendingAdExerciseId?.let {
                    SimulatedAdDialog(
                        countdownSeconds = uiState.adCountdownSeconds,
                        onSkip = viewModel::skipSimulatedAd,
                        onUpgrade = viewModel::closeSimulatedAdAndUpgrade,
                    )
                }

                uiState.detailExerciseId?.let { id ->
                    ExerciseDatabase.findById(id)?.let { ex ->
                        ExerciseDetailDialog(
                            exercise = ex,
                            prefs = prefs,
                            isFavorite = id in uiState.snapshot.favorites,
                            modelState = uiState.modelState,
                            parsedCatalog = uiState.parsedCatalog,
                            sceneViewFailedReason = uiState.sceneViewFailedReason,
                            onRetryDownload = viewModel::retryDownload,
                            onSceneViewError = viewModel::reportSceneViewFailure,
                            onToggleFavorite = { viewModel.toggleFavorite(id) },
                            onStartSingle = { viewModel.startSingleExercise(id) },
                            onOpenAlternative = viewModel::openExerciseDetail,
                            onClose = viewModel::closeExerciseDetail,
                        )
                    }
                }

                uiState.activeSession?.let { session ->
                    LiveWorkoutSessionDialog(
                        session = session,
                        prefs = prefs,
                        onTogglePause = viewModel::toggleWorkoutPause,
                        onSelectExercise = viewModel::selectSessionExercise,
                        onUpdateSet = viewModel::updateSet,
                        onToggleSetCompleted = viewModel::toggleSetCompleted,
                        onAddSet = viewModel::addSetToExercise,
                        onSkipRest = viewModel::skipRestTimer,
                        onFinish = viewModel::finishWorkoutSession,
                        onCancel = viewModel::cancelWorkoutSession,
                    )
                }

                if (uiState.showRoutineBuilder) {
                    RoutineBuilderDialog(
                        lang = prefs.language,
                        onSave = viewModel::saveCustomRoutine,
                        onClose = { viewModel.setShowRoutineBuilder(false) },
                    )
                }

                if (uiState.showProfileEditor) {
                    Dialog(onDismissRequest = { viewModel.setShowProfileEditor(false) }) {
                        OnboardingWizardScreen(
                            initialProfile = uiState.snapshot.profile,
                            language = prefs.language,
                            motionIntensity = prefs.motionIntensity,
                            isEditingExisting = true,
                            onCancel = { viewModel.setShowProfileEditor(false) },
                            onSwitchLanguage = viewModel::setLanguage,
                            onComplete = { profile, _ -> viewModel.updateProfile(profile) },
                        )
                    }
                }

                if (uiState.showUpgradeSheet) {
                    UpgradeCheckoutDialog(
                        isAdFree = prefs.isAdFree,
                        isAr = isAr,
                        onPurchase = viewModel::purchaseRemoveAdsStub,
                        onToggleDevAdFree = viewModel::toggleDevAdFree,
                        onClose = { viewModel.setShowUpgradeSheet(false) },
                    )
                }

                if (uiState.showAboutSheet) {
                    AboutLicensesDialog(onClose = { viewModel.setShowAboutSheet(false) })
                }

                uiState.lastWorkoutFeedback?.let { msg ->
                    SimpleFeedbackDialog(
                        title = strings["home_coach_title"],
                        body = msg,
                        onClose = viewModel::dismissWorkoutFeedback,
                    )
                }

                uiState.exportedBackupJson?.let { json ->
                    Dialog(onDismissRequest = viewModel::dismissBackupPreview) {
                        ContiplineCard(elevated = true, accentBorder = true, contentPadding = 16.dp) {
                            Text("JSON Backup Ready", style = MaterialTheme.typography.titleLarge, color = palette.primaryAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(modifier = Modifier.height(200.dp).verticalScroll(rememberScrollState())) {
                                Text(json.take(1800), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = viewModel::dismissBackupPreview, colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent), modifier = Modifier.fillMaxWidth()) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleFeedbackDialog(title: String, body: String, onClose: () -> Unit) {
    val palette = LocalContiplinePalette.current
    Dialog(onDismissRequest = onClose) {
        ContiplineCard(elevated = true, accentBorder = true, contentPadding = 18.dp) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = palette.primaryAccent)
            Spacer(modifier = Modifier.height(8.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(14.dp))
            Button(onClick = onClose, colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent), modifier = Modifier.fillMaxWidth()) {
                Text("Locked In")
            }
        }
    }
}

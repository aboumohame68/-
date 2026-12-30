package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ExerciseDatabase
import com.example.model.MainTab
import com.example.ui.ContiplineViewModel
import com.example.ui.components.MatteCard
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.screens.AboutContiplineDialog
import com.example.ui.screens.ActiveWorkoutDialog
import com.example.ui.screens.ExerciseDetailDialog
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnDemandGeneratorDialog
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.PreWorkoutAdDialog
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsStudioScreen
import com.example.ui.screens.TrainLibraryScreen
import com.example.ui.screens.WelcomeScreen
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
                val msg = uiState.toastMessage ?: return@LaunchedEffect
                snackbarHostState.showSnackbar(msg)
                viewModel.consumeToast()
            }

            ContiplineTheme(themeMode = uiState.snapshot.prefs.themeMode) {
                val palette = LocalContiplinePalette.current
                val prefs = uiState.snapshot.prefs

                when {
                    uiState.isLoading -> Box(modifier = Modifier.fillMaxSize().background(palette.background))

                    uiState.showWelcome -> WelcomeScreen(
                        authNotice = uiState.authNotice,
                        onContinueGoogle = viewModel::continueWithGoogle,
                        onContinueLocal = viewModel::continueAsLocalGuest,
                    )

                    !uiState.snapshot.profile.onboardingCompleted -> OnboardingWizardScreen(
                        initialProfile = uiState.snapshot.profile,
                        initialPrefs = prefs,
                        onComplete = viewModel::completeOnboarding,
                    )

                    else -> Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = palette.background,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            Column {
                                HorizontalDivider(color = palette.divider, thickness = 1.dp)
                                // Strictly 4 clean native tabs — Anatomy tab completely removed.
                                NavigationBar(
                                    containerColor = palette.cardSurface,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars,
                                ) {
                                    val tabs = listOf(
                                        Triple(MainTab.HOME, Icons.Rounded.Home, "الرئيسية"),
                                        Triple(MainTab.TRAIN, Icons.Rounded.FitnessCenter, "التمارين"),
                                        Triple(MainTab.PROGRESS, Icons.Rounded.ShowChart, "التقدم"),
                                        Triple(MainTab.SETTINGS, Icons.Rounded.Settings, "الإعدادات"),
                                    )
                                    tabs.forEach { (tab, icon, label) ->
                                        NavigationBarItem(
                                            selected = uiState.activeTab == tab,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = palette.textOnAccent,
                                                selectedTextColor = palette.limeAccent,
                                                indicatorColor = palette.limeAccent,
                                                unselectedIconColor = palette.textSecondary,
                                                unselectedTextColor = palette.textSecondary,
                                            ),
                                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.background)
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .padding(bottom = innerPadding.calculateBottomPadding()),
                        ) {
                            when (uiState.activeTab) {
                                MainTab.HOME -> HomeDashboardScreen(
                                    uiState = uiState,
                                    onStartTodayWorkout = viewModel::startTodayWorkout,
                                    onRegenerateToday = viewModel::regenerateTodayWorkout,
                                    onOpenOnDemandGenerator = { cat -> viewModel.openOnDemandGenerator(cat) },
                                    onOpenExercise = viewModel::openExerciseDetail,
                                )

                                MainTab.TRAIN -> TrainLibraryScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onOpenExercise = viewModel::openExerciseDetail,
                                )

                                MainTab.PROGRESS -> ProgressScreen(uiState = uiState)

                                MainTab.SETTINGS -> SettingsStudioScreen(
                                    uiState = uiState,
                                    onEditProfile = { viewModel.setShowProfileEditor(true) },
                                    onLinkGoogle = viewModel::linkGoogleFromSettings,
                                    onSetDefaultRest = viewModel::setDefaultRest,
                                    onToggleAutoAdvance = viewModel::toggleAutoAdvance,
                                    onToggleMuscleTensionDefault = viewModel::toggleMuscleTensionDefault,
                                    onSetDefaultCamera = viewModel::setDefaultCamera,
                                    onSetMusicVolume = viewModel::setMusicVolume,
                                    onToggleMute = viewModel::setMuted,
                                    onToggleSfx = viewModel::toggleSfx,
                                    onToggleMetronome = viewModel::toggleMetronome,
                                    onToggleHaptics = viewModel::toggleHaptics,
                                    onImportMusicUris = viewModel::importMusicUris,
                                    onPlayTrack = viewModel::playOrToggleTrack,
                                    onDeleteTrack = viewModel::deleteMusicTrack,
                                    onToggleRepeat = viewModel::toggleMusicRepeat,
                                    onToggleShuffle = viewModel::toggleMusicShuffle,
                                    onSetGraphicsQuality = viewModel::setGraphicsQuality,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onExportBackup = viewModel::exportBackup,
                                    onImportBackup = viewModel::importBackup,
                                    onResetProgress = viewModel::resetProgressOnly,
                                    onOpenAbout = { viewModel.setShowAboutDialog(true) },
                                )
                            }
                        }
                    }
                }

                // --- Modals ---

                uiState.onDemandInitialCategory?.let { initCat ->
                    OnDemandGeneratorDialog(
                        initialCategory = initCat,
                        onGenerateAndStart = viewModel::generateAndStartOnDemand,
                        onDismiss = { viewModel.openOnDemandGenerator(null) },
                    )
                }

                uiState.detailExerciseId?.let { id ->
                    ExerciseDatabase.findById(id)?.let { ex ->
                        ExerciseDetailDialog(
                            exercise = ex,
                            isFavorite = id in uiState.snapshot.favorites,
                            modelState = uiState.modelState,
                            parsedCatalog = uiState.parsedCatalog,
                            sceneViewFailedReason = uiState.sceneViewFailedReason,
                            graphicsQuality = prefs.graphicsQuality,
                            defaultTempo = prefs.defaultTempo,
                            showMuscleTensionDefault = prefs.showMuscleTensionOverlay,
                            onToggleMuscleTensionDefault = {
                                viewModel.toggleMuscleTensionDefault(!prefs.showMuscleTensionOverlay)
                            },
                            onRetryDownload = viewModel::retryDownload,
                            onSceneViewError = viewModel::reportSceneViewFailure,
                            onToggleFavorite = { viewModel.toggleFavorite(id) },
                            onStartSingle = { viewModel.startSingleExercise(id) },
                            onOpenSubstitute = viewModel::openExerciseDetail,
                            onClose = viewModel::closeExerciseDetail,
                        )
                    }
                }

                uiState.pendingAdSession?.let {
                    PreWorkoutAdDialog(
                        countdownSeconds = uiState.adCountdownSeconds,
                        onSkip = viewModel::skipPreWorkoutAdAndStart,
                    )
                }

                uiState.activeWorkout?.let { sessionState ->
                    ActiveWorkoutDialog(
                        state = sessionState,
                        modelState = uiState.modelState,
                        parsedCatalog = uiState.parsedCatalog,
                        sceneViewFailedReason = uiState.sceneViewFailedReason,
                        graphicsQuality = prefs.graphicsQuality,
                        musicTracks = uiState.snapshot.customTracks,
                        musicPlayerState = uiState.musicPlayerState,
                        musicVolume = prefs.musicVolume,
                        isMuted = prefs.isMuted,
                        sfxEnabled = prefs.soundSfxEnabled,
                        hapticsEnabled = prefs.hapticsEnabled,
                        onRetryDownload = viewModel::retryDownload,
                        onSceneViewError = viewModel::reportSceneViewFailure,
                        onTogglePause = viewModel::toggleWorkoutPause,
                        onSelectTempo = viewModel::selectWorkoutTempo,
                        onToggleMuscleTension = viewModel::toggleWorkoutMuscleTension,
                        onCompleteCurrentSet = viewModel::completeCurrentSet,
                        onSkipRest = viewModel::skipRestTimer,
                        onSwapEasier = viewModel::swapCurrentExerciseEasier,
                        onFinishWithRpe = viewModel::finishWorkoutWithRpe,
                        onCancel = viewModel::cancelActiveWorkout,
                        onMusicPlayPause = viewModel::toggleMusicPlayPause,
                        onMusicNext = viewModel::playNextTrack,
                        onMusicPrevious = viewModel::playPreviousTrack,
                        onMusicToggleRepeat = viewModel::toggleMusicRepeat,
                        onMusicToggleShuffle = viewModel::toggleMusicShuffle,
                        onToggleMute = viewModel::toggleMute,
                        onMusicVolumeChange = viewModel::setMusicVolume,
                        onToggleSfx = { viewModel.toggleSfx(!prefs.soundSfxEnabled) },
                        onToggleHaptics = { viewModel.toggleHaptics(!prefs.hapticsEnabled) },
                    )
                }

                if (uiState.showProfileEditor) {
                    Dialog(
                        onDismissRequest = { viewModel.setShowProfileEditor(false) },
                        properties = DialogProperties(usePlatformDefaultWidth = false),
                    ) {
                        OnboardingWizardScreen(
                            initialProfile = uiState.snapshot.profile,
                            initialPrefs = prefs,
                            isEditingExisting = true,
                            onCancel = { viewModel.setShowProfileEditor(false) },
                            onComplete = viewModel::completeOnboarding,
                        )
                    }
                }

                if (uiState.showAboutDialog) {
                    AboutContiplineDialog(onClose = { viewModel.setShowAboutDialog(false) })
                }

                uiState.exportedBackupJson?.let { json ->
                    Dialog(onDismissRequest = viewModel::dismissBackupPreview) {
                        MatteCard(highlightBorder = true, padding = 18.dp) {
                            Text("نسخة JSON الاحتياطية جاهزة", style = MaterialTheme.typography.titleLarge, color = palette.limeAccent)
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(modifier = Modifier.height(200.dp).verticalScroll(rememberScrollState())) {
                                Text(json.take(1800), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            PrimaryLimeButton(text = "إغلاق", onClick = viewModel::dismissBackupPreview)
                        }
                    }
                }
            }
        }
    }
}

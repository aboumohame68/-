package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.AppConfig
import com.example.data.ExerciseDatabase
import com.example.data.ModelRepository
import com.example.data.WorkoutGenerator
import com.example.model.ActiveExerciseLog
import com.example.model.ActiveWorkoutState
import com.example.model.AppPreferences
import com.example.model.AppThemeMode
import com.example.model.AuthMode
import com.example.model.BodyPartCategory
import com.example.model.CameraPreset
import com.example.model.CompletedWorkoutRecord
import com.example.model.ContiplineSnapshot
import com.example.model.GeneratedWorkoutSession
import com.example.model.GraphicsQuality
import com.example.model.LoggedSet
import com.example.model.MainTab
import com.example.model.ModelAssetState
import com.example.model.ParsedMuscleCatalog
import com.example.model.PersonalRecord
import com.example.model.RpeRating
import com.example.model.TempoPreset
import com.example.model.UserProfile
import android.net.Uri
import com.example.model.CustomMusicTrack
import com.example.services.AuthResult
import com.example.services.ContiplineAdService
import com.example.services.ContiplineAuthService
import com.example.services.ContiplineStorageService
import com.example.services.LocalMusicAndFeedbackService
import com.example.services.MusicPlayerState
import com.example.ui.threeD.ExercisePoseLibrary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

data class ContiplineUiState(
    val isLoading: Boolean = true,
    val showWelcome: Boolean = true,
    val authNotice: String? = null,
    val activeTab: MainTab = MainTab.HOME,
    val snapshot: ContiplineSnapshot = ContiplineSnapshot(),
    val todayWorkout: GeneratedWorkoutSession = WorkoutGenerator.generateDailyWorkout(
        UserProfile(),
        ContiplineSnapshot().progress,
        WorkoutGenerator.initialRecoveryMap(),
    ),
    // Library filters
    val searchQuery: String = "",
    val selectedCategory: BodyPartCategory? = null,
    val showFavoritesOnly: Boolean = false,
    // Modals
    val detailExerciseId: String? = null,
    val onDemandInitialCategory: BodyPartCategory? = null,
    val activeWorkout: ActiveWorkoutState? = null,
    val pendingAdSession: GeneratedWorkoutSession? = null,
    val adCountdownSeconds: Int = 0,
    val showProfileEditor: Boolean = false,
    val showAboutDialog: Boolean = false,
    val exportedBackupJson: String? = null,
    // Preserved GitHub 3D model state
    val modelState: ModelAssetState = ModelAssetState.Checking,
    val parsedCatalog: ParsedMuscleCatalog? = null,
    val sceneViewFailedReason: String? = null,
    // Music player state
    val musicPlayerState: MusicPlayerState = MusicPlayerState(),
    // Feedback
    val toastMessage: String? = null,
)

class ContiplineViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = ContiplineStorageService(application)
    private val authService = ContiplineAuthService()
    private val adService = ContiplineAdService()
    private val audioService = LocalMusicAndFeedbackService(application)
    private val modelRepository = ModelRepository(application)

    private val _uiState = MutableStateFlow(ContiplineUiState())
    val uiState: StateFlow<ContiplineUiState> = _uiState.asStateFlow()

    private var downloadJob: Job? = null
    private var workoutTimerJob: Job? = null
    private var adTimerJob: Job? = null
    private var regenerateCounter = 0

    init {
        // Startup assertion: verifies 1:1 ID <-> animationKey integrity AND 53 explicit 3D poses (zero Squat fallbacks).
        val allExercises = ExerciseDatabase.all
        ExercisePoseLibrary.verifyAllExercisesMapped(allExercises)

        viewModelScope.launch {
            val loaded = storage.loadSnapshot()
            val todayKey = WorkoutGenerator.todayDateKey()
            val recoveredMap = WorkoutGenerator.recoverDaily(loaded.muscleRecovery, todayKey)
            val daily = loaded.todayWorkout?.takeIf { it.dateKey == todayKey }
                ?: WorkoutGenerator.generateDailyWorkout(loaded.profile, loaded.progress, recoveredMap, todayKey)

            val updatedSnap = loaded.copy(muscleRecovery = recoveredMap, todayWorkout = daily)
            storage.saveSnapshot(updatedSnap)

            audioService.syncTracks(updatedSnap.customTracks)
            audioService.applyVolume(updatedSnap.prefs.musicVolume, updatedSnap.prefs.isMuted)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    showWelcome = !loaded.profile.onboardingCompleted,
                    snapshot = updatedSnap,
                    todayWorkout = daily,
                )
            }
        }
        viewModelScope.launch {
            audioService.playerState.collect { pState ->
                _uiState.update { it.copy(musicPlayerState = pState) }
            }
        }
        startModelCheckAndDownload(forceRedownload = false)
    }

    // --- Welcome & Onboarding ---

    fun continueAsLocalGuest() {
        val account = authService.signInAsGuest(_uiState.value.snapshot.profile.name)
        updateSnapshot { it.copy(profile = it.profile.copy(authMode = account.mode, name = it.profile.name.ifBlank { account.displayName })) }
        _uiState.update { it.copy(showWelcome = false, authNotice = null) }
    }

    fun continueWithGoogle() {
        when (val result = authService.signInWithGoogle()) {
            is AuthResult.Success -> {
                updateSnapshot {
                    it.copy(
                        profile = it.profile.copy(
                            authMode = result.account.mode,
                            email = result.account.email,
                            name = it.profile.name.ifBlank { result.account.displayName },
                        ),
                    )
                }
                _uiState.update { it.copy(showWelcome = false, authNotice = null) }
            }
            is AuthResult.NotConfigured -> {
                _uiState.update { it.copy(authNotice = result.messageAr) }
            }
        }
    }

    fun completeOnboarding(profile: UserProfile, graphicsQuality: GraphicsQuality, soundEnabled: Boolean) {
        val todayKey = WorkoutGenerator.todayDateKey()
        val current = _uiState.value.snapshot
        val newDaily = WorkoutGenerator.generateDailyWorkout(profile, current.progress, current.muscleRecovery, todayKey)
        val nextSnap = current.copy(
            profile = profile,
            prefs = current.prefs.copy(graphicsQuality = graphicsQuality, soundSfxEnabled = soundEnabled),
            todayWorkout = newDaily,
        )
        _uiState.update {
            it.copy(
                snapshot = nextSnap,
                todayWorkout = newDaily,
                showWelcome = false,
                showProfileEditor = false,
                toastMessage = "تم حفظ خطتك المخصّصة بنجاح",
            )
        }
        viewModelScope.launch { storage.saveSnapshot(nextSnap) }
    }

    // --- Navigation ---

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    // --- Endless Daily & On-Demand Generator ---

    fun regenerateTodayWorkout() {
        regenerateCounter += 1
        val snap = _uiState.value.snapshot
        val fresh = WorkoutGenerator.generateDailyWorkout(
            profile = snap.profile,
            progress = snap.progress,
            recoveryMap = snap.muscleRecovery,
            seedSalt = regenerateCounter,
        )
        updateSnapshot { it.copy(todayWorkout = fresh) }
        _uiState.update { it.copy(todayWorkout = fresh, toastMessage = "تم توليد جلسة جديدة لليوم") }
    }

    fun openOnDemandGenerator(category: BodyPartCategory?) {
        _uiState.update { it.copy(onDemandInitialCategory = category) }
    }

    fun generateAndStartOnDemand(category: BodyPartCategory, durationMin: Int) {
        regenerateCounter += 1
        val snap = _uiState.value.snapshot
        val session = WorkoutGenerator.generateOnDemandWorkout(
            profile = snap.profile,
            progress = snap.progress,
            targetCategory = category,
            durationMin = durationMin,
            nonce = regenerateCounter,
        )
        _uiState.update { it.copy(onDemandInitialCategory = null) }
        launchSessionWithAdGate(session)
    }

    fun startTodayWorkout() = launchSessionWithAdGate(_uiState.value.todayWorkout)

    fun startSingleExercise(exerciseId: String) {
        val ex = ExerciseDatabase.findById(exerciseId) ?: return
        val session = GeneratedWorkoutSession(
            id = "single_${ex.id}_${System.currentTimeMillis()}",
            titleAr = ex.nameAr,
            subtitleAr = "جلسة فردية • ${ex.defaultSets} مجموعات",
            focusLabelAr = ex.bodyPart.labelAr,
            targetMuscleIds = listOf(ex.primaryMuscleId),
            estimatedMinutes = 5,
            dateKey = WorkoutGenerator.todayDateKey(),
            items = listOf(
                com.example.model.GeneratedExerciseItem(
                    exerciseId = ex.id,
                    sets = ex.defaultSets,
                    targetValue = ex.defaultRepsOrSeconds,
                    restSeconds = _uiState.value.snapshot.prefs.defaultRestSeconds,
                    tempo = _uiState.value.snapshot.prefs.defaultTempo,
                ),
            ),
            isOnDemand = true,
        )
        _uiState.update { it.copy(detailExerciseId = null) }
        launchSessionWithAdGate(session)
    }

    private fun launchSessionWithAdGate(session: GeneratedWorkoutSession) {
        if (adService.shouldShowPreWorkoutAd()) {
            adService.markAdShown()
            _uiState.update { it.copy(pendingAdSession = session, adCountdownSeconds = AppConfig.testAdCountdownSeconds) }
            adTimerJob?.cancel()
            adTimerJob = viewModelScope.launch {
                while (_uiState.value.adCountdownSeconds > 0) {
                    delay(1000L)
                    _uiState.update { it.copy(adCountdownSeconds = (it.adCountdownSeconds - 1).coerceAtLeast(0)) }
                }
            }
        } else {
            beginActiveSession(session)
        }
    }

    fun skipPreWorkoutAdAndStart() {
        val pending = _uiState.value.pendingAdSession ?: return
        adTimerJob?.cancel()
        _uiState.update { it.copy(pendingAdSession = null, adCountdownSeconds = 0) }
        beginActiveSession(pending)
    }

    private fun beginActiveSession(session: GeneratedWorkoutSession) {
        val prefs = _uiState.value.snapshot.prefs
        val logs = session.items.map { item ->
            ActiveExerciseLog(
                item = item,
                sets = (1..item.sets).map { n -> LoggedSet(n, item.targetValue, item.targetValue, completed = false) },
            )
        }
        _uiState.update {
            it.copy(
                activeWorkout = ActiveWorkoutState(
                    session = session,
                    exercises = logs,
                    currentExerciseIndex = 0,
                    tempo = prefs.defaultTempo,
                    cameraPreset = prefs.defaultCameraAngle,
                    showMuscleTension = prefs.showMuscleTensionOverlay,
                ),
            )
        }
        startWorkoutTimer()
    }

    private fun startWorkoutTimer() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            var tickCounter = 0
            while (true) {
                delay(1000L)
                val snapBefore = _uiState.value
                val wBefore = snapBefore.activeWorkout ?: continue
                if (wBefore.isPaused) continue
                val prevRest = wBefore.restSecondsRemaining
                val nextRest = (prevRest - 1).coerceAtLeast(0)
                val prefs = snapBefore.snapshot.prefs

                if (prevRest > 0 && nextRest == 0) {
                    audioService.playRestFinishedFeedback(prefs.soundSfxEnabled, prefs.hapticsEnabled, prefs.isMuted)
                } else if (nextRest == 0 && prefs.tempoMetronomeEnabled) {
                    tickCounter++
                    if (tickCounter % wBefore.tempo.secondsPerRep.roundToInt().coerceAtLeast(2) == 0) {
                        audioService.playMetronomeTick(true, prefs.isMuted)
                    }
                }

                _uiState.update { state ->
                    val w = state.activeWorkout ?: return@update state
                    if (w.isPaused) return@update state
                    state.copy(
                        activeWorkout = w.copy(
                            elapsedSeconds = w.elapsedSeconds + 1,
                            restSecondsRemaining = nextRest,
                        ),
                    )
                }
            }
        }
    }

    fun toggleWorkoutPause() {
        _uiState.update { s -> s.copy(activeWorkout = s.activeWorkout?.copy(isPaused = !s.activeWorkout.isPaused)) }
    }

    fun selectWorkoutTempo(tempo: TempoPreset) {
        _uiState.update { s -> s.copy(activeWorkout = s.activeWorkout?.copy(tempo = tempo)) }
    }

    fun toggleWorkoutMuscleTension() {
        _uiState.update { s ->
            s.copy(activeWorkout = s.activeWorkout?.copy(showMuscleTension = !s.activeWorkout.showMuscleTension))
        }
    }

    fun skipRestTimer() {
        _uiState.update { s -> s.copy(activeWorkout = s.activeWorkout?.copy(restSecondsRemaining = 0)) }
    }

    fun completeCurrentSet() {
        val state = _uiState.value
        val w = state.activeWorkout ?: return
        val curEx = w.exercises.getOrNull(w.currentExerciseIndex) ?: return
        val nextSetIdx = curEx.sets.indexOfFirst { !it.completed }
        if (nextSetIdx == -1) return

        val updatedSets = curEx.sets.mapIndexed { idx, set -> if (idx == nextSetIdx) set.copy(completed = true) else set }
        val updatedExercises = w.exercises.mapIndexed { idx, log -> if (idx == w.currentExerciseIndex) log.copy(sets = updatedSets) else log }
        val finishedThisExercise = updatedSets.all { it.completed }
        val nextExIndex = if (finishedThisExercise && state.snapshot.prefs.autoAdvanceSets && w.currentExerciseIndex < updatedExercises.lastIndex) {
            w.currentExerciseIndex + 1
        } else w.currentExerciseIndex
        val hasMoreRemaining = updatedExercises.any { log -> log.sets.any { !it.completed } }

        val prefs = state.snapshot.prefs
        audioService.playSetCompleteFeedback(prefs.soundSfxEnabled, prefs.hapticsEnabled, prefs.isMuted)

        _uiState.update {
            it.copy(
                activeWorkout = w.copy(
                    exercises = updatedExercises,
                    currentExerciseIndex = nextExIndex,
                    restSecondsRemaining = if (hasMoreRemaining) curEx.item.restSeconds else 0,
                    restSecondsTotal = curEx.item.restSeconds,
                ),
            )
        }
    }

    fun swapCurrentExerciseEasier() {
        val w = _uiState.value.activeWorkout ?: return
        val cur = w.exercises.getOrNull(w.currentExerciseIndex) ?: return
        val ex = ExerciseDatabase.findById(cur.item.exerciseId) ?: return
        val easierId = ex.easierSubstituteId ?: return
        val easier = ExerciseDatabase.findById(easierId) ?: return
        val replaced = cur.copy(item = cur.item.copy(exerciseId = easier.id, substitutedForInjury = true, originalExerciseName = ex.nameAr))
        val updated = w.exercises.mapIndexed { idx, log -> if (idx == w.currentExerciseIndex) replaced else log }
        _uiState.update { it.copy(activeWorkout = w.copy(exercises = updated), toastMessage = "تم التبديل إلى: ${easier.nameAr}") }
    }

    fun finishWorkoutWithRpe(rpe: RpeRating) {
        val w = _uiState.value.activeWorkout ?: return
        workoutTimerJob?.cancel()
        val todayKey = WorkoutGenerator.todayDateKey()
        val completedSets = w.exercises.sumOf { log -> log.sets.count { it.completed } }.coerceAtLeast(1)
        val totalVolume = w.exercises.sumOf { log -> log.sets.filter { it.completed }.sumOf { it.actualValue } }
        val durationMin = max(1, (w.elapsedSeconds / 60f).roundToInt())
        val muscles = w.session.targetMuscleIds.distinct()

        val record = CompletedWorkoutRecord(
            id = "rec_${System.currentTimeMillis()}",
            titleAr = w.session.titleAr,
            dateKey = todayKey,
            durationMinutes = durationMin,
            totalSets = completedSets,
            totalRepsOrSeconds = totalVolume,
            muscleIds = muscles,
            rpe = rpe,
        )

        val snap = _uiState.value.snapshot
        val newStreak = if (snap.progress.lastWorkoutDateKey == todayKey) snap.progress.currentStreakDays else snap.progress.currentStreakDays + 1
        val newProgress = snap.progress.copy(
            currentStreakDays = max(1, newStreak),
            longestStreakDays = max(snap.progress.longestStreakDays, max(1, newStreak)),
            totalXp = snap.progress.totalXp + 60 + (completedSets * 10),
            lastWorkoutDateKey = todayKey,
            progressiveMultiplier = (snap.progress.progressiveMultiplier + rpe.overloadDelta).coerceIn(0.65f, 2.2f),
            dayRotationIndex = snap.progress.dayRotationIndex + 1,
        )
        val updatedRecovery = WorkoutGenerator.applyWorkoutFatigue(snap.muscleRecovery, muscles, totalVolume, todayKey)
        val updatedPrs = updatePersonalRecords(snap.prs, max(1, newStreak), totalVolume, todayKey)
        val nextToday = WorkoutGenerator.generateDailyWorkout(snap.profile, newProgress, updatedRecovery, todayKey)

        val nextSnap = snap.copy(
            progress = newProgress,
            muscleRecovery = updatedRecovery,
            history = listOf(record) + snap.history,
            prs = updatedPrs,
            todayWorkout = nextToday,
        )
        audioService.playWorkoutCompleteFeedback(snap.prefs.soundSfxEnabled, snap.prefs.hapticsEnabled, snap.prefs.isMuted)
        viewModelScope.launch { storage.saveSnapshot(nextSnap) }
        _uiState.update {
            it.copy(
                activeWorkout = null,
                snapshot = nextSnap,
                todayWorkout = nextToday,
                toastMessage = "عمل ممتاز! تم تحديث تقدمك وخطة اليوم القادم (+${60 + completedSets * 10} XP)",
            )
        }
    }

    private fun updatePersonalRecords(existing: List<PersonalRecord>, streak: Int, volume: Int, dateKey: String): List<PersonalRecord> {
        val byKey = existing.associateBy { it.key }.toMutableMap()
        val prevStreak = byKey["streak"]?.bestNumeric ?: 0
        if (streak > prevStreak) {
            byKey["streak"] = PersonalRecord("streak", "أطول سلسلة التزام", "$streak أيام", streak, dateKey)
        }
        val prevVol = byKey["volume"]?.bestNumeric ?: 0
        if (volume > prevVol) {
            byKey["volume"] = PersonalRecord("volume", "أعلى حجم في جلسة", "$volume وحدة", volume, dateKey)
        }
        return byKey.values.toList()
    }

    fun cancelActiveWorkout() {
        workoutTimerJob?.cancel()
        _uiState.update { it.copy(activeWorkout = null) }
    }

    // --- Library & Favorites ---

    fun updateSearchQuery(q: String) = _uiState.update { it.copy(searchQuery = q) }
    fun selectCategory(cat: BodyPartCategory?) = _uiState.update { it.copy(selectedCategory = cat) }
    fun toggleFavoritesOnly() = _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
    fun openExerciseDetail(id: String) = _uiState.update { it.copy(detailExerciseId = id) }
    fun closeExerciseDetail() = _uiState.update { it.copy(detailExerciseId = null) }

    fun toggleFavorite(id: String) {
        updateSnapshot { s ->
            val set = s.favorites
            s.copy(favorites = if (id in set) set - id else set + id)
        }
    }

    // --- Settings ---

    fun setShowProfileEditor(show: Boolean) = _uiState.update { it.copy(showProfileEditor = show) }
    fun setShowAboutDialog(show: Boolean) = _uiState.update { it.copy(showAboutDialog = show) }
    fun linkGoogleFromSettings() {
        when (val result = authService.signInWithGoogle()) {
            is AuthResult.Success -> {
                updateSnapshot { it.copy(profile = it.profile.copy(authMode = AuthMode.GOOGLE_STUB, email = result.account.email)) }
                showToast("تم ربط حساب Google")
            }
            is AuthResult.NotConfigured -> showToast(result.messageAr)
        }
    }
    fun setDefaultRest(sec: Int) = updatePrefs { it.copy(defaultRestSeconds = sec) }
    fun toggleAutoAdvance(v: Boolean) = updatePrefs { it.copy(autoAdvanceSets = v) }
    fun toggleMuscleTensionDefault(v: Boolean) = updatePrefs { it.copy(showMuscleTensionOverlay = v) }
    fun setDefaultCamera(preset: CameraPreset) = updatePrefs { it.copy(defaultCameraAngle = preset) }
    fun setMusicVolume(v: Float) {
        val clamped = v.coerceIn(0f, 1f)
        val mutedNow = if (clamped > 0.01f) false else _uiState.value.snapshot.prefs.isMuted
        updatePrefs { it.copy(musicVolume = clamped, isMuted = mutedNow) }
        audioService.applyVolume(clamped, mutedNow)
    }

    fun setMuted(muted: Boolean) {
        updatePrefs { it.copy(isMuted = muted) }
        audioService.applyVolume(_uiState.value.snapshot.prefs.musicVolume, muted)
    }

    fun toggleMute() = setMuted(!_uiState.value.snapshot.prefs.isMuted)
    fun toggleSfx(v: Boolean) = updatePrefs { it.copy(soundSfxEnabled = v) }
    fun toggleMetronome(v: Boolean) = updatePrefs { it.copy(tempoMetronomeEnabled = v) }
    fun toggleHaptics(v: Boolean) = updatePrefs { it.copy(hapticsEnabled = v) }

    fun importMusicUris(uris: List<Uri>) {
        viewModelScope.launch {
            val added = audioService.importAudioUris(uris)
            if (added.isEmpty()) {
                showToast("لم يتم العثور على ملفات صوتية صالحة (MP3/M4A/WAV/OGG)")
                return@launch
            }
            updateSnapshot { s ->
                val merged = s.customTracks + added
                audioService.syncTracks(merged)
                s.copy(customTracks = merged)
            }
            showToast("تمت إضافة ${added.size} مقطع موسيقي بنجاح")
        }
    }

    fun playOrToggleTrack(trackId: String) {
        val cur = audioService.playerState.value
        if (cur.currentTrackId == trackId) {
            audioService.togglePlayPause()
        } else {
            audioService.playTrack(trackId)
        }
    }

    fun deleteMusicTrack(track: CustomMusicTrack) {
        audioService.deleteTrackFile(track)
        updateSnapshot { s ->
            val filtered = s.customTracks.filterNot { it.id == track.id }
            audioService.syncTracks(filtered)
            s.copy(customTracks = filtered)
        }
        showToast("تم حذف المقطع")
    }

    fun toggleMusicPlayPause() = audioService.togglePlayPause()
    fun playNextTrack() = audioService.playNext()
    fun playPreviousTrack() = audioService.playPrevious()
    fun toggleMusicRepeat() = audioService.toggleRepeat()
    fun toggleMusicShuffle() = audioService.toggleShuffle()

    fun setGraphicsQuality(q: GraphicsQuality) = updatePrefs { it.copy(graphicsQuality = q) }
    fun setThemeMode(mode: AppThemeMode) = updatePrefs { it.copy(themeMode = mode) }

    fun exportBackup() {
        viewModelScope.launch {
            val json = storage.exportJson(_uiState.value.snapshot)
            _uiState.update { it.copy(exportedBackupJson = json) }
        }
    }

    fun dismissBackupPreview() = _uiState.update { it.copy(exportedBackupJson = null) }

    fun importBackup(rawJson: String) {
        viewModelScope.launch {
            storage.importJson(rawJson)
                .onSuccess { restored ->
                    val today = restored.todayWorkout ?: WorkoutGenerator.generateDailyWorkout(restored.profile, restored.progress, restored.muscleRecovery)
                    _uiState.update { it.copy(snapshot = restored, todayWorkout = today, toastMessage = "تم استيراد النسخة الاحتياطية بنجاح") }
                }
                .onFailure { showToast("صيغة JSON غير صالحة") }
        }
    }

    fun resetProgressOnly() {
        viewModelScope.launch {
            val next = storage.resetProgressOnly(_uiState.value.snapshot)
            val daily = WorkoutGenerator.generateDailyWorkout(next.profile, next.progress, next.muscleRecovery)
            _uiState.update { it.copy(snapshot = next.copy(todayWorkout = daily), todayWorkout = daily, toastMessage = "تمت إعادة ضبط التقدم والسجل") }
        }
    }

    // --- Preserved GitHub 3D Model Downloader ---

    fun startModelCheckAndDownload(forceRedownload: Boolean = false) {
        downloadJob?.cancel()
        _uiState.update { it.copy(sceneViewFailedReason = null) }
        downloadJob = viewModelScope.launch {
            modelRepository.ensureModelAvailable(forceRedownload).collect { state ->
                if (state is ModelAssetState.Ready) {
                    val catalog = modelRepository.loadParsedCatalog(state.assets.jsonFilePaths)
                    _uiState.update { it.copy(modelState = state, parsedCatalog = catalog) }
                } else {
                    _uiState.update { it.copy(modelState = state) }
                }
            }
        }
    }

    fun retryDownload() = startModelCheckAndDownload(forceRedownload = false)
    fun reportSceneViewFailure(reason: String) = _uiState.update { it.copy(sceneViewFailedReason = reason) }

    fun consumeToast() = _uiState.update { it.copy(toastMessage = null) }
    private fun showToast(msg: String) = _uiState.update { it.copy(toastMessage = msg) }

    private fun updatePrefs(transform: (AppPreferences) -> AppPreferences) =
        updateSnapshot { it.copy(prefs = transform(it.prefs)) }

    private fun updateSnapshot(transform: (ContiplineSnapshot) -> ContiplineSnapshot) {
        val next = transform(_uiState.value.snapshot)
        _uiState.update { it.copy(snapshot = next) }
        viewModelScope.launch { storage.saveSnapshot(next) }
    }

    override fun onCleared() {
        super.onCleared()
        workoutTimerJob?.cancel()
        adTimerJob?.cancel()
        audioService.releaseAll()
    }
}

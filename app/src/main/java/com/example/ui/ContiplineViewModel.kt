package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExerciseDatabase
import com.example.data.ModelRepository
import com.example.data.ProgramCatalog
import com.example.locales.AppLanguage
import com.example.locales.LocalizationManager
import com.example.locales.LocalizedStrings
import com.example.model.ActiveExerciseLog
import com.example.model.ActiveWorkoutSession
import com.example.model.AppPreferences
import com.example.model.AudioChannel
import com.example.model.CardStylePreset
import com.example.model.CompletedWorkoutRecord
import com.example.model.ContiplineSnapshot
import com.example.model.CustomRoutine
import com.example.model.DailyCheckIn
import com.example.model.EquipmentType
import com.example.model.ExerciseDiscipline
import com.example.model.FitnessLevel
import com.example.model.Gender
import com.example.model.LoggedSet
import com.example.model.MainTab
import com.example.model.ModelAssetState
import com.example.model.MotionIntensity
import com.example.model.MuscleRecoveryState
import com.example.model.ParsedMuscleCatalog
import com.example.model.PersonalRecord
import com.example.model.ProgramDay
import com.example.model.ProgressPhotoStub
import com.example.model.SetType
import com.example.model.SkinTonePreset
import com.example.model.ThemePresetId
import com.example.model.TrainingGoal
import com.example.model.UiDensity
import com.example.model.UnitSystem
import com.example.model.UserProfile
import com.example.model.WeightEntry
import com.example.services.AdService
import com.example.services.BillingService
import com.example.services.ContiplineAudioService
import com.example.services.ContiplineStorageService
import com.example.services.LocalAuthServiceStub
import com.example.services.LocalBillingServiceStub
import com.example.services.PaymentMethodOption
import com.example.services.SimulatedAdService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

data class ContiplineUiState(
    val isLoading: Boolean = true,
    val showSplash: Boolean = true,
    val activeTab: MainTab = MainTab.HOME,
    val snapshot: ContiplineSnapshot = ContiplineSnapshot(),
    val strings: LocalizedStrings = LocalizedStrings(AppLanguage.AR, emptyMap(), emptyMap()),
    // Library Filters
    val searchQuery: String = "",
    val selectedDiscipline: ExerciseDiscipline? = null,
    val selectedMuscleFilter: String? = null,
    val selectedEquipmentFilter: EquipmentType? = null,
    val selectedDifficultyFilter: FitnessLevel? = null,
    val showFavoritesOnly: Boolean = false,
    // Modals & Overlays
    val detailExerciseId: String? = null,
    val pendingAdExerciseId: String? = null,
    val adCountdownSeconds: Int = 0,
    val showUpgradeSheet: Boolean = false,
    val showAboutSheet: Boolean = false,
    val showRoutineBuilder: Boolean = false,
    val showProfileEditor: Boolean = false,
    val showAudioDrawer: Boolean = false,
    val lastWorkoutFeedback: String? = null,
    // Anatomy (Original GitHub 3D model only)
    val selectedAnatomyMuscleId: String? = "chest",
    // Active Live Workout Session
    val activeSession: ActiveWorkoutSession? = null,
    // Audio Player
    val currentChannelIndex: Int = 0,
    val isAudioPlaying: Boolean = false,
    val audioTrackProgress: Float = 0f,
    // SceneView 3D Model State (preserved working downloader!)
    val modelState: ModelAssetState = ModelAssetState.Checking,
    val sceneViewFailedReason: String? = null,
    val parsedCatalog: ParsedMuscleCatalog? = null,
    val cameraResetToken: Int = 0,
    val slowMotionEnabled: Boolean = false,
    // Export preview
    val exportedBackupJson: String? = null,
    val toastMessage: String? = null,
) {
    val activeProgram get() = ProgramCatalog.buildProgram(snapshot.coach.selectedProgramLength)
    val todayProgramDay: ProgramDay
        get() = activeProgram.days.firstOrNull { it.dayNumber == snapshot.coach.currentDayNumber }
            ?: activeProgram.days.first()
    val nutritionTargets get() = ProgramCatalog.calculateNutritionTargets(snapshot.profile)
    val isUsingRealGlb: Boolean
        get() = modelState is ModelAssetState.Ready && sceneViewFailedReason == null
}

class ContiplineViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = ContiplineStorageService(application)
    private val authService = LocalAuthServiceStub()
    private val adService: AdService = SimulatedAdService(frequencyCapSeconds = 0L)
    private val billingService: BillingService = LocalBillingServiceStub()
    private val modelRepository = ModelRepository(application)
    val audioService = ContiplineAudioService(application)

    private val _uiState = MutableStateFlow(
        ContiplineUiState(strings = LocalizationManager.load(application, AppLanguage.AR)),
    )
    val uiState: StateFlow<ContiplineUiState> = _uiState.asStateFlow()

    private var downloadJob: Job? = null
    private var workoutTimerJob: Job? = null
    private var adTimerJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = storage.loadSnapshot()
            audioService.isMuted = loaded.prefs.isMuted
            audioService.masterVolume = loaded.prefs.audioVolume
            audioService.autoDuck = loaded.prefs.autoDuckAudio
            val strings = LocalizationManager.load(getApplication(), loaded.prefs.language)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    snapshot = loaded,
                    strings = strings,
                )
            }
            // Brief smooth splash display
            delay(1300L)
            _uiState.update { it.copy(showSplash = false) }
        }
        startModelCheckAndDownload(forceRedownload = false)
    }

    // --- Navigation & Onboarding ---

    fun dismissSplash() {
        audioService.playClick()
        _uiState.update { it.copy(showSplash = false) }
    }

    fun selectTab(tab: MainTab) {
        audioService.playClick()
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun completeOnboarding(profile: UserProfile, useGoogleStub: Boolean) {
        audioService.playCoachCueDucking()
        viewModelScope.launch {
            val finalizedProfile = if (useGoogleStub) {
                val acc = authService.signInWithGoogle().getOrNull()
                profile.copy(
                    name = profile.name.ifBlank { acc?.displayName ?: "Athlete" },
                    email = acc?.email.orEmpty(),
                    authMode = acc?.mode ?: com.example.model.AuthMode.GOOGLE_STUB,
                    onboardingCompleted = true,
                )
            } else {
                val acc = authService.signInAsGuest(profile.name)
                profile.copy(
                    name = acc.displayName,
                    authMode = acc.mode,
                    onboardingCompleted = true,
                )
            }
            updateSnapshot {
                it.copy(
                    profile = finalizedProfile,
                    prefs = it.prefs.copy(bodyGender = finalizedProfile.gender),
                )
            }
            showToast(if (isArabic()) "تم تثبيت خطتك في Contipline" else "Your Contipline plan is locked in")
        }
    }

    fun updateProfile(profile: UserProfile) {
        audioService.playClick()
        updateSnapshot { it.copy(profile = profile.copy(onboardingCompleted = true)) }
        _uiState.update { it.copy(showProfileEditor = false) }
        showToast(if (isArabic()) "تم تحديث الملف الشخصي" else "Profile updated")
    }

    fun setShowProfileEditor(show: Boolean) = _uiState.update { it.copy(showProfileEditor = show) }

    // --- Strict Coach / Program / Daily Check-In ---

    fun selectProgramLength(length: Int) {
        audioService.playClick()
        updateSnapshot {
            it.copy(
                coach = it.coach.copy(
                    selectedProgramLength = length,
                    currentDayNumber = it.coach.currentDayNumber.coerceIn(1, length),
                ),
            )
        }
    }

    fun submitDailyCheckIn(checkIn: DailyCheckIn) {
        audioService.playCoachCueDucking()
        val adjustment = when {
            checkIn.energy <= 2 || checkIn.soreness >= 4 || checkIn.sleepQuality <= 2 -> -2
            checkIn.energy >= 4 && checkIn.sleepQuality >= 4 -> 2
            else -> 0
        }
        updateSnapshot {
            val newScore = (it.coach.disciplineScore + adjustment).coerceIn(50, 100)
            it.copy(coach = it.coach.copy(dailyCheckIn = checkIn, disciplineScore = newScore))
        }
        val msg = when {
            checkIn.soreness >= 4 ->
                if (isArabic()) "معلّم Contipline: ألم عضلي مرتفع — خفّض الحمل 15% وأعطِ الأولوية للاستشفاء."
                else "Contipline Master: High soreness detected — trim volume 15% and focus on clean form."
            else ->
                if (isArabic()) "معلّم Contipline: الفحص مسجّل. نفّذ حصة اليوم بكامل التركيز."
                else "Contipline Master: Check-in logged. Execute today's session with sharp focus."
        }
        showToast(msg)
    }

    fun rescheduleMissedSession() {
        audioService.playCoachCueDucking()
        updateSnapshot {
            it.copy(
                coach = it.coach.copy(
                    missedYesterday = false,
                    missedRescheduled = true,
                    disciplineScore = (it.coach.disciplineScore + 3).coerceAtMost(100),
                ),
            )
        }
        showToast(if (isArabic()) "أُعيدت جدولة الحصة بنجاح — حافظ على السلسلة!" else "Missed session rescheduled — hold the line.")
    }

    fun triggerMissedSessionPreview() {
        audioService.playClick()
        updateSnapshot {
            it.copy(coach = it.coach.copy(missedYesterday = !it.coach.missedYesterday, missedRescheduled = false))
        }
    }

    // --- Exercise Library & Centralized Ad Hook ---

    fun updateSearchQuery(q: String) = _uiState.update { it.copy(searchQuery = q) }
    fun setDisciplineFilter(d: ExerciseDiscipline?) = _uiState.update { it.copy(selectedDiscipline = d) }
    fun setMuscleFilter(m: String?) = _uiState.update { it.copy(selectedMuscleFilter = m) }
    fun setEquipmentFilter(eq: EquipmentType?) = _uiState.update { it.copy(selectedEquipmentFilter = eq) }
    fun setDifficultyFilter(f: FitnessLevel?) = _uiState.update { it.copy(selectedDifficultyFilter = f) }
    fun toggleFavoritesOnly() = _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }

    fun openExerciseFromAnatomy(muscleId: String) {
        audioService.playClick()
        _uiState.update {
            it.copy(
                activeTab = MainTab.TRAIN,
                selectedMuscleFilter = muscleId,
                selectedDiscipline = null,
                showFavoritesOnly = false,
            )
        }
    }

    /** Centralized exercise open hook routing through `adService.showExerciseAd`. */
    fun openExerciseDetail(exerciseId: String) {
        audioService.playClick()
        val isAdFree = _uiState.value.snapshot.prefs.isAdFree
        if (adService.shouldShowExerciseAd(exerciseId, isAdFree)) {
            adService.markAdShown(exerciseId)
            adTimerJob?.cancel()
            _uiState.update {
                it.copy(
                    pendingAdExerciseId = exerciseId,
                    adCountdownSeconds = 3,
                )
            }
            adTimerJob = viewModelScope.launch {
                for (sec in 3 downTo 1) {
                    _uiState.update { it.copy(adCountdownSeconds = sec) }
                    delay(1000L)
                }
                _uiState.update { it.copy(adCountdownSeconds = 0) }
            }
        } else {
            _uiState.update { it.copy(detailExerciseId = exerciseId) }
        }
    }

    fun skipSimulatedAd() {
        adTimerJob?.cancel()
        val targetId = _uiState.value.pendingAdExerciseId
        _uiState.update {
            it.copy(
                pendingAdExerciseId = null,
                adCountdownSeconds = 0,
                detailExerciseId = targetId,
            )
        }
    }

    fun closeSimulatedAdAndUpgrade() {
        adTimerJob?.cancel()
        _uiState.update {
            it.copy(
                pendingAdExerciseId = null,
                adCountdownSeconds = 0,
                showUpgradeSheet = true,
            )
        }
    }

    fun closeExerciseDetail() = _uiState.update { it.copy(detailExerciseId = null) }

    fun toggleFavorite(exerciseId: String) {
        audioService.playClick()
        updateSnapshot {
            val next = if (exerciseId in it.favorites) it.favorites - exerciseId else it.favorites + exerciseId
            it.copy(favorites = next)
        }
    }

    // --- Custom Routines ---

    fun setShowRoutineBuilder(show: Boolean) = _uiState.update { it.copy(showRoutineBuilder = show) }

    fun saveCustomRoutine(name: String, exerciseIds: List<String>) {
        if (name.isBlank() || exerciseIds.isEmpty()) return
        audioService.playCoachCueDucking()
        val routine = CustomRoutine(
            id = "rt_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            exerciseIds = exerciseIds,
            focusLabel = "${exerciseIds.size} exercises",
        )
        updateSnapshot { it.copy(customRoutines = listOf(routine) + it.customRoutines) }
        _uiState.update { it.copy(showRoutineBuilder = false) }
        showToast(if (isArabic()) "تم حفظ الروتين المخصص" else "Custom routine saved")
    }

    fun duplicateRoutine(routine: CustomRoutine) {
        audioService.playClick()
        val copy = routine.copy(
            id = "rt_${UUID.randomUUID().toString().take(8)}",
            name = "${routine.name} (Copy)",
        )
        updateSnapshot { it.copy(customRoutines = listOf(copy) + it.customRoutines) }
    }

    // --- Live Workout Session Player ---

    fun startWorkoutFromProgramDay(day: ProgramDay) {
        if (day.exerciseIds.isEmpty()) {
            showToast(if (isArabic()) "اليوم راحة واستشفاء إلزامي!" else "Today is mandatory recovery.")
            return
        }
        startWorkoutSession(
            title = if (isArabic()) day.titleAr else day.titleEn,
            exerciseIds = day.exerciseIds,
            programDayNumber = day.dayNumber,
        )
    }

    fun startWorkoutSession(title: String, exerciseIds: List<String>, programDayNumber: Int? = null) {
        if (exerciseIds.isEmpty()) return
        audioService.playCoachCueDucking()
        val logs = exerciseIds.mapNotNull { id ->
            val ex = ExerciseDatabase.findById(id) ?: return@mapNotNull null
            val prevWeight = _uiState.value.snapshot.prs.firstOrNull { it.exerciseId == id }?.bestWeightKg ?: 40f
            ActiveExerciseLog(
                exerciseId = id,
                sets = (1..ex.defaultSets).map { idx ->
                    LoggedSet(
                        id = "${id}_$idx",
                        reps = 10,
                        weightKg = if (ex.equipment == EquipmentType.BODYWEIGHT) 0f else prevWeight,
                        rpe = 8f,
                        setType = SetType.WORKING,
                        completed = false,
                    )
                },
            )
        }
        _uiState.update {
            it.copy(
                activeSession = ActiveWorkoutSession(
                    title = title,
                    programDayNumber = programDayNumber,
                    startedAtMs = System.currentTimeMillis(),
                    exercises = logs,
                ),
                detailExerciseId = null,
            )
        }
        startWorkoutTimerLoop()
    }

    fun startSingleExercise(exerciseId: String) {
        val ex = ExerciseDatabase.findById(exerciseId) ?: return
        startWorkoutSession(title = ex.localizedName(_uiState.value.snapshot.prefs.language), exerciseIds = listOf(exerciseId))
    }

    private fun startWorkoutTimerLoop() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeSession ?: break
                if (session.isPaused) continue
                val nextRest = (session.restSecondsRemaining - 1).coerceAtLeast(0)
                if (session.restSecondsRemaining == 1 && nextRest == 0) {
                    audioService.playRestBeepDucking()
                }
                _uiState.update {
                    it.copy(
                        activeSession = session.copy(
                            elapsedSeconds = session.elapsedSeconds + 1,
                            restSecondsRemaining = nextRest,
                        ),
                    )
                }
            }
        }
    }

    fun toggleWorkoutPause() {
        audioService.playClick()
        _uiState.update { st ->
            st.copy(activeSession = st.activeSession?.let { it.copy(isPaused = !it.isPaused) })
        }
    }

    fun selectSessionExercise(index: Int) {
        audioService.playClick()
        _uiState.update { st ->
            st.copy(activeSession = st.activeSession?.copy(currentExerciseIndex = index))
        }
    }

    fun updateSet(exerciseIndex: Int, setIndex: Int, reps: Int? = null, weightKg: Float? = null, rpe: Float? = null, setType: SetType? = null) {
        _uiState.update { st ->
            val session = st.activeSession ?: return@update st
            val updatedExercises = session.exercises.mapIndexed { ei, exLog ->
                if (ei != exerciseIndex) exLog else exLog.copy(
                    sets = exLog.sets.mapIndexed { si, s ->
                        if (si != setIndex) s else s.copy(
                            reps = reps ?: s.reps,
                            weightKg = weightKg ?: s.weightKg,
                            rpe = rpe ?: s.rpe,
                            setType = setType ?: s.setType,
                        )
                    },
                )
            }
            st.copy(activeSession = session.copy(exercises = updatedExercises))
        }
    }

    fun toggleSetCompleted(exerciseIndex: Int, setIndex: Int) {
        audioService.playClick()
        _uiState.update { st ->
            val session = st.activeSession ?: return@update st
            val exLog = session.exercises.getOrNull(exerciseIndex) ?: return@update st
            val exMeta = ExerciseDatabase.findById(exLog.exerciseId)
            val nowDone = !(exLog.sets.getOrNull(setIndex)?.completed ?: false)
            val updatedExercises = session.exercises.mapIndexed { ei, log ->
                if (ei != exerciseIndex) log else log.copy(
                    sets = log.sets.mapIndexed { si, s ->
                        if (si != setIndex) s else s.copy(completed = nowDone)
                    },
                )
            }
            val restSecs = if (nowDone) (exMeta?.restSeconds ?: 90) else session.restSecondsRemaining
            if (nowDone) audioService.playRestBeepDucking()
            st.copy(
                activeSession = session.copy(
                    exercises = updatedExercises,
                    restSecondsRemaining = restSecs,
                    restSecondsTotal = exMeta?.restSeconds ?: 90,
                ),
            )
        }
    }

    fun addSetToExercise(exerciseIndex: Int) {
        audioService.playClick()
        _uiState.update { st ->
            val session = st.activeSession ?: return@update st
            val updated = session.exercises.mapIndexed { ei, log ->
                if (ei != exerciseIndex) log else {
                    val last = log.sets.lastOrNull()
                    log.copy(
                        sets = log.sets + LoggedSet(
                            id = "${log.exerciseId}_${log.sets.size + 1}_${System.currentTimeMillis()}",
                            reps = last?.reps ?: 10,
                            weightKg = last?.weightKg ?: 40f,
                            rpe = last?.rpe ?: 8f,
                            setType = SetType.WORKING,
                        ),
                    )
                }
            }
            st.copy(activeSession = session.copy(exercises = updated))
        }
    }

    fun skipRestTimer() {
        audioService.playClick()
        _uiState.update { st ->
            st.copy(activeSession = st.activeSession?.copy(restSecondsRemaining = 0))
        }
    }

    fun cancelWorkoutSession() {
        workoutTimerJob?.cancel()
        audioService.playClick()
        _uiState.update { it.copy(activeSession = null) }
    }

    fun finishWorkoutSession() {
        val session = _uiState.value.activeSession ?: return
        workoutTimerJob?.cancel()
        audioService.playCoachCueDucking()

        var totalCompletedSets = 0
        var totalVolume = 0f
        val trainedMuscles = mutableSetOf<String>()
        val newPrs = _uiState.value.snapshot.prs.toMutableList()

        session.exercises.forEach { log ->
            val ex = ExerciseDatabase.findById(log.exerciseId) ?: return@forEach
            val doneSets = log.sets.filter { it.completed }
            if (doneSets.isNotEmpty()) {
                trainedMuscles.add(ex.primaryMuscleId)
                trainedMuscles.addAll(ex.secondaryMuscleIds)
            }
            doneSets.forEach { set ->
                totalCompletedSets++
                val effectiveWeight = if (set.weightKg > 0f) set.weightKg else 1f
                totalVolume += effectiveWeight * set.reps
                val est1rm = set.weightKg * (1f + set.reps / 30f)
                val existingIdx = newPrs.indexOfFirst { it.exerciseId == ex.id }
                if (set.weightKg > 0f && (existingIdx == -1 || est1rm > newPrs[existingIdx].estimated1RmKg)) {
                    val pr = PersonalRecord(ex.id, ex.nameEn, set.weightKg, set.reps, est1rm, "Today")
                    if (existingIdx == -1) newPrs.add(0, pr) else newPrs[existingIdx] = pr
                }
            }
        }

        val durationMin = (session.elapsedSeconds / 60).coerceAtLeast(1)
        val feedback = if (isArabic()) {
            "عمل منضبط! أنجزت $totalCompletedSets مجموعة بحجم ${totalVolume.roundToInt()} كجم. ركّز على البروتين والنوم 8 ساعات."
        } else {
            "Disciplined work. $totalCompletedSets sets logged (${totalVolume.roundToInt()} kg volume). Lock in protein and 8h sleep."
        }

        val record = CompletedWorkoutRecord(
            id = "wk_${System.currentTimeMillis()}",
            title = session.title,
            dateKey = "Today",
            durationMinutes = durationMin,
            totalSets = totalCompletedSets,
            totalVolumeKg = totalVolume,
            muscleIds = trainedMuscles.toList(),
            coachFeedback = feedback,
        )

        updateSnapshot { snap ->
            val updatedRecovery = snap.muscleRecovery.toMutableMap()
            trainedMuscles.forEach { mId ->
                updatedRecovery[mId] = MuscleRecoveryState(mId, recoveryPercent = 48, lastTrainedLabel = "Today", sorenessLevel = 2)
            }
            val nextDay = if (session.programDayNumber != null) {
                (session.programDayNumber + 1).coerceAtMost(snap.coach.selectedProgramLength)
            } else snap.coach.currentDayNumber
            snap.copy(
                coach = snap.coach.copy(
                    currentDayNumber = nextDay,
                    streakDays = snap.coach.streakDays + 1,
                    disciplineScore = (snap.coach.disciplineScore + 2).coerceAtMost(100),
                    missedYesterday = false,
                    completedDayNumbers = if (session.programDayNumber != null) snap.coach.completedDayNumbers + session.programDayNumber else snap.coach.completedDayNumbers,
                ),
                history = listOf(record) + snap.history,
                prs = newPrs,
                muscleRecovery = updatedRecovery,
            )
        }
        _uiState.update { it.copy(activeSession = null, lastWorkoutFeedback = feedback) }
    }

    fun dismissWorkoutFeedback() = _uiState.update { it.copy(lastWorkoutFeedback = null) }

    // --- Anatomy Lab (Original GitHub 3D SceneView only) ---

    fun selectAnatomyMuscle(muscleId: String) {
        audioService.playClick()
        _uiState.update { it.copy(selectedAnatomyMuscleId = muscleId) }
    }

    fun toggleSlowMotion() {
        audioService.playClick()
        _uiState.update { it.copy(slowMotionEnabled = !it.slowMotionEnabled) }
    }

    fun resetCamera() {
        audioService.playClick()
        _uiState.update { it.copy(cameraResetToken = it.cameraResetToken + 1) }
    }

    // --- Wellness, Nutrition & Weight ---

    fun addWaterCup(delta: Int) {
        audioService.playClick()
        updateSnapshot {
            it.copy(wellness = it.wellness.copy(waterCups = (it.wellness.waterCups + delta).coerceIn(0, 20)))
        }
    }

    fun logQuickMeal(calories: Int, proteinG: Int) {
        audioService.playClick()
        updateSnapshot {
            it.copy(
                wellness = it.wellness.copy(
                    caloriesLogged = (it.wellness.caloriesLogged + calories).coerceAtLeast(0),
                    proteinLoggedG = (it.wellness.proteinLoggedG + proteinG).coerceAtLeast(0),
                ),
            )
        }
    }

    fun updateSleepHours(hours: Float) {
        updateSnapshot { it.copy(wellness = it.wellness.copy(sleepHours = hours.coerceIn(3f, 12f))) }
    }

    fun toggleSupplement(name: String) {
        audioService.playClick()
        updateSnapshot {
            val set = it.wellness.supplementsTaken
            it.copy(wellness = it.wellness.copy(supplementsTaken = if (name in set) set - name else set + name))
        }
    }

    fun logBodyWeight(weightKg: Float) {
        audioService.playClick()
        updateSnapshot {
            val updatedTrend = (it.weightTrend.takeLast(7) + WeightEntry("Log", weightKg))
            it.copy(profile = it.profile.copy(weightKg = weightKg), weightTrend = updatedTrend)
        }
        showToast(if (isArabic()) "تم تسجيل الوزن الجديد" else "Body weight logged")
    }

    fun addProgressPhotoStub() {
        audioService.playClick()
        updateSnapshot {
            val stub = ProgressPhotoStub("ph_${System.currentTimeMillis()}", "Today", "Front / Check-In")
            it.copy(progressPhotos = listOf(stub) + it.progressPhotos)
        }
        showToast(if (isArabic()) "خزنة الصور المحلية (قالب جاهز)" else "Local photo vault slot added")
    }

    // --- Customization Studio & i18n ---

    fun setLanguage(language: AppLanguage) {
        audioService.playClick()
        val strings = LocalizationManager.load(getApplication(), language)
        _uiState.update { it.copy(strings = strings) }
        updatePrefs { it.copy(language = language) }
    }

    fun setThemePreset(preset: ThemePresetId) {
        audioService.playClick()
        updatePrefs { it.copy(themePreset = preset, customAccentHex = null) }
    }

    fun setCustomAccent(hex: Long?) {
        audioService.playClick()
        updatePrefs { it.copy(customAccentHex = hex) }
    }

    fun setCardStyle(style: CardStylePreset) {
        audioService.playClick()
        updatePrefs { it.copy(cardStyle = style) }
    }

    fun setDensity(density: UiDensity) {
        audioService.playClick()
        updatePrefs { it.copy(density = density) }
    }

    fun setFontScale(scale: Float) = updatePrefs { it.copy(fontScale = scale.coerceIn(0.88f, 1.18f)) }
    fun setMotionIntensity(motion: MotionIntensity) = updatePrefs { it.copy(motionIntensity = motion) }
    fun setUnitSystem(unit: UnitSystem) = updatePrefs { it.copy(unitSystem = unit) }
    fun setMuscleHighlightIntensity(v: Float) = updatePrefs { it.copy(muscleHighlightIntensity = v.coerceIn(0.25f, 1f)) }
    fun setReminderToggle(type: String, enabled: Boolean) = updatePrefs {
        when (type) {
            "workout" -> it.copy(workoutReminderEnabled = enabled)
            "water" -> it.copy(waterReminderEnabled = enabled)
            "rest" -> it.copy(restDayReminderEnabled = enabled)
            else -> it.copy(coachCheckInEnabled = enabled)
        }
    }

    // --- Billing / $2 Remove Ads ---

    fun setShowUpgradeSheet(show: Boolean) = _uiState.update { it.copy(showUpgradeSheet = show) }
    fun setShowAboutSheet(show: Boolean) = _uiState.update { it.copy(showAboutSheet = show) }

    fun purchaseRemoveAdsStub(method: PaymentMethodOption) {
        audioService.playCoachCueDucking()
        viewModelScope.launch {
            val result = billingService.purchaseRemoveAds(method)
            if (result.success) {
                updatePrefs { it.copy(isAdFree = true) }
                _uiState.update { it.copy(showUpgradeSheet = false) }
                showToast(result.message)
            }
        }
    }

    fun toggleDevAdFree(enabled: Boolean) {
        audioService.playClick()
        updatePrefs { it.copy(isAdFree = enabled) }
    }

    // --- Persistent Motivational Audio Player ---

    fun setShowAudioDrawer(show: Boolean) = _uiState.update { it.copy(showAudioDrawer = show) }

    fun currentAudioChannel(): AudioChannel =
        audioService.channels.getOrElse(_uiState.value.currentChannelIndex) { audioService.channels.first() }

    fun toggleAudioPlayPause() {
        val st = _uiState.value
        val nextPlay = !st.isAudioPlaying
        _uiState.update { it.copy(isAudioPlaying = nextPlay) }
        if (nextPlay) {
            audioService.startChannel(currentAudioChannel(), st.snapshot.prefs.audioLoop) { progress ->
                _uiState.update { it.copy(audioTrackProgress = progress) }
            }
        } else {
            audioService.stopMusic()
        }
    }

    fun selectAudioChannel(index: Int) {
        val safeIdx = index.coerceIn(0, audioService.channels.lastIndex)
        _uiState.update { it.copy(currentChannelIndex = safeIdx, isAudioPlaying = true) }
        audioService.startChannel(audioService.channels[safeIdx], _uiState.value.snapshot.prefs.audioLoop) { progress ->
            _uiState.update { it.copy(audioTrackProgress = progress) }
        }
    }

    fun nextTrack() = selectAudioChannel((_uiState.value.currentChannelIndex + 1) % audioService.channels.size)
    fun prevTrack() = selectAudioChannel((_uiState.value.currentChannelIndex - 1 + audioService.channels.size) % audioService.channels.size)

    fun setAudioVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        audioService.masterVolume = v
        updatePrefs { it.copy(audioVolume = v) }
    }

    fun toggleMute() {
        val next = !_uiState.value.snapshot.prefs.isMuted
        audioService.isMuted = next
        updatePrefs { it.copy(isMuted = next) }
    }

    fun toggleAudioLoop() = updatePrefs { it.copy(audioLoop = !it.audioLoop) }
    fun toggleAutoDuck() {
        val next = !_uiState.value.snapshot.prefs.autoDuckAudio
        audioService.autoDuck = next
        updatePrefs { it.copy(autoDuckAudio = next) }
    }

    // --- Backup / Export / Reset ---

    fun exportBackup() {
        viewModelScope.launch {
            val json = storage.exportJson(_uiState.value.snapshot)
            _uiState.update { it.copy(exportedBackupJson = json) }
            showToast(if (isArabic()) "تم تجهيز نسخة JSON الاحتياطية" else "JSON backup ready")
        }
    }

    fun dismissBackupPreview() = _uiState.update { it.copy(exportedBackupJson = null) }

    fun importBackup(rawJson: String) {
        viewModelScope.launch {
            storage.importJson(rawJson)
                .onSuccess { restored ->
                    val strings = LocalizationManager.load(getApplication(), restored.prefs.language)
                    _uiState.update { it.copy(snapshot = restored, strings = strings, exportedBackupJson = null) }
                    showToast(if (isArabic()) "تم استيراد البيانات بنجاح" else "Backup imported successfully")
                }
                .onFailure {
                    showToast(if (isArabic()) "صيغة JSON غير صالحة" else "Invalid backup JSON format")
                }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            audioService.stopMusic()
            val fresh = storage.resetAllData()
            val strings = LocalizationManager.load(getApplication(), fresh.prefs.language)
            _uiState.update {
                it.copy(
                    snapshot = fresh,
                    strings = strings,
                    activeTab = MainTab.HOME,
                    activeSession = null,
                    isAudioPlaying = false,
                    showSplash = true,
                )
            }
        }
    }

    // --- Preserved SceneView 3D GLB Downloader & Offline Cache ---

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
    fun redownloadModel() {
        viewModelScope.launch {
            modelRepository.clearLocalModel()
            startModelCheckAndDownload(forceRedownload = true)
        }
    }
    fun reportSceneViewFailure(reason: String) = _uiState.update { it.copy(sceneViewFailedReason = reason) }

    // --- Utilities ---

    fun consumeToast() = _uiState.update { it.copy(toastMessage = null) }
    private fun showToast(msg: String) = _uiState.update { it.copy(toastMessage = msg) }
    private fun isArabic(): Boolean = _uiState.value.snapshot.prefs.language == AppLanguage.AR

    private fun updatePrefs(transform: (AppPreferences) -> AppPreferences) {
        updateSnapshot { it.copy(prefs = transform(it.prefs)) }
    }

    private fun updateSnapshot(transform: (ContiplineSnapshot) -> ContiplineSnapshot) {
        val next = transform(_uiState.value.snapshot)
        _uiState.update { it.copy(snapshot = next) }
        viewModelScope.launch { storage.saveSnapshot(next) }
    }

    override fun onCleared() {
        super.onCleared()
        audioService.stopMusic()
        workoutTimerJob?.cancel()
        adTimerJob?.cancel()
    }
}

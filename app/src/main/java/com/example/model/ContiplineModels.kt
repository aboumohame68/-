package com.example.model

/**
 * Clean 4-tab navigation structure — Anatomy tab and ALL nutrition/food features removed completely.
 */
enum class MainTab { HOME, TRAIN, PROGRESS, SETTINGS }

enum class AuthMode { NONE, GUEST, GOOGLE_STUB }

enum class Gender(val labelAr: String) {
    MALE("ذكر"),
    FEMALE("أنثى"),
}

enum class FitnessLevel(val labelAr: String, val subtitleAr: String, val multiplier: Float) {
    ABSOLUTE_BEGINNER("مبتدئ كلياً", "لا أستطيع عمل ضغط كامل بعد", 0.65f),
    BEGINNER("مبتدئ", "أتمرن أحياناً أو أبدأ من جديد", 0.85f),
    INTERMEDIATE("متوسط", "أتحكم بتمارين وزن الجسم بثبات", 1.15f),
    ADVANCED("متقدم", "قادر على التنويعات الصعبة والتحمل العالي", 1.45f),
}

enum class TrainingGoal(val labelAr: String, val subtitleAr: String, val restModifierSec: Int, val repBias: Float) {
    MUSCLE_GAIN("بناء العضلات", "تحفيز التضخيم بوزن الجسم والإيقاع المتحكم", 0, 1.0f),
    FAT_LOSS("حرق الدهون وشد الجسم", "كثافة عالية وفواصل راحة قصيرة", -15, 1.2f),
    STRENGTH("زيادة القوة", "تركيز على الحركات المركّبة والتحكم الكامل", 15, 0.8f),
    ENDURANCE("التحمل واللياقة", "تكرارات أعلى واستمرارية ممتازة", -10, 1.3f),
    POSTURE("تحسين القوام", "تقوية الظهر والبطن وفتح المفاصل", 0, 1.0f),
}

enum class FocusArea(val labelAr: String, val muscleIds: List<String>) {
    CHEST("الصدر", listOf("chest")),
    CORE("البطن", listOf("core")),
    SHOULDERS("الأكتاف", listOf("shoulders")),
    BACK("الظهر", listOf("back")),
    ARMS("الأذرع", listOf("arms")),
    LEGS("الأرجل", listOf("quads", "glutes", "hamstrings", "calves")),
    FULL_BODY("كامل الجسم", listOf("chest", "back", "shoulders", "arms", "core", "quads", "glutes", "hamstrings", "calves")),
}

enum class BodyPartCategory(val labelAr: String, val subtitleAr: String) {
    CHEST("الصدر", "تمارين الدفع بوزن الجسم"),
    BACK_SHOULDERS("الأكتاف والظهر", "استقامة القوام والقوة العلوية"),
    ARMS("الأذرع", "البايسبس والترايسبس بدون معدات"),
    CORE("البطن", "الثبات والقوة المركزية"),
    LEGS("الأرجل", "القوة والتوازن والانفجار"),
    FULL_BODY("كامل الجسم", "إحماء ولياقة واستشفاء"),
}

enum class InjuryArea(val labelAr: String) {
    NONE("لا يوجد"),
    KNEES("الركبتين"),
    LOWER_BACK("أسفل الظهر"),
    WRISTS("المعصمين"),
    SHOULDERS("الكتفين"),
    NECK("الرقبة"),
}

enum class SupportSurface(val labelAr: String) {
    NONE("بدون مساند"),
    FLOOR("بساط / أرضية"),
    WALL("حائط"),
    ELEVATED("حافة ثابتة"),
}

enum class ExercisePhaseRole(val labelAr: String) {
    WARMUP("إحماء"),
    MAIN_COMPOUND("أساسي"),
    ISOLATION("عزل وإنهاك"),
    COOLDOWN("تهدئة وإطالة"),
}

enum class CameraPreset(val labelAr: String) {
    FRONT("أمامي"),
    SIDE("جانبي"),
    THREE_QUARTER("ثلاثي الأبعاد"),
    LOW_FLOOR("منخفض أرضي"),
    TOP_ANGLED("علوي"),
}

enum class TempoPreset(val labelAr: String, val secondsPerRep: Float) {
    SLOW("بطيء", 4.0f),
    NORMAL("عادي", 2.8f),
    FAST("سريع", 1.9f),
}

enum class GraphicsQuality(val labelAr: String, val subtitleAr: String) {
    LOW("خفيف", "أسرع أداء للهواتف الاقتصادية"),
    BALANCED("متوازن", "توازن ممتاز بين الجودة والسرعة"),
    HIGH("عالي", "إضاءة وتفاصيل كاملة"),
}

enum class AppThemeMode(val labelAr: String, val isLight: Boolean) {
    DARK_MATTE("داكن مطفي", false),
    LIGHT_STUDIO("استوديو فاتح", true),
}

enum class RpeRating(val labelAr: String, val overloadDelta: Float) {
    EASY("سهل", 0.12f),
    MODERATE("مناسب", 0.05f),
    HARD("صعب", -0.06f),
}

data class StrengthCalibration(
    val maxPushUps: Int = 8,
    val maxSquats: Int = 15,
    val maxCrunches: Int = 12,
    val maxPlankSeconds: Int = 30,
)

data class UserProfile(
    val name: String = "",
    val gender: Gender = Gender.MALE,
    val age: Int = 25,
    val heightCm: Float = 175f,
    val weightKg: Float = 72f,
    val primaryGoal: TrainingGoal = TrainingGoal.MUSCLE_GAIN,
    val fitnessLevel: FitnessLevel = FitnessLevel.BEGINNER,
    val calibration: StrengthCalibration = StrengthCalibration(),
    val focusAreas: Set<FocusArea> = setOf(FocusArea.CHEST, FocusArea.CORE, FocusArea.LEGS),
    val trainingDaysPerWeek: Int = 4,
    val sessionDurationMin: Int = 20,
    val preferredWorkoutTime: String = "18:00",
    val injuries: Set<InjuryArea> = setOf(InjuryArea.NONE),
    val authMode: AuthMode = AuthMode.NONE,
    val email: String = "",
    val onboardingCompleted: Boolean = false,
)

data class AppPreferences(
    val themeMode: AppThemeMode = AppThemeMode.DARK_MATTE,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.BALANCED,
    val defaultRestSeconds: Int = 45,
    val autoAdvanceSets: Boolean = true,
    val showMuscleTensionOverlay: Boolean = true,
    val defaultCameraAngle: CameraPreset = CameraPreset.THREE_QUARTER,
    val defaultTempo: TempoPreset = TempoPreset.NORMAL,
    val soundSfxEnabled: Boolean = true,
    val tempoMetronomeEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val musicVolume: Float = 0.55f,
    val isMuted: Boolean = false,
    val workoutReminderEnabled: Boolean = true,
    val reminderTime: String = "18:00",
)

/**
 * Strictly mapped 1-to-1 zero-equipment bodyweight exercise definition.
 * Every exercise MUST have a unique [id] AND unique [animationKey] — validated at startup.
 */
data class RichExercise(
    val id: String,
    val nameAr: String,
    val bodyPart: BodyPartCategory,
    val phaseRole: ExercisePhaseRole,
    val animationKey: String,
    val cameraPreset: CameraPreset,
    val primaryMuscleId: String,
    val secondaryMuscleIds: List<String> = emptyList(),
    val supportSurface: SupportSurface = SupportSurface.FLOOR,
    val difficulty: FitnessLevel,
    val isTimed: Boolean = false,
    val defaultSets: Int = 3,
    val defaultRepsOrSeconds: Int = 10,
    val restSeconds: Int = 45,
    val formCueAr: String,
    val breathingAr: String,
    val mistakesAr: List<String>,
    val safetyNoteAr: String,
    val contraindicatedInjuries: Set<InjuryArea> = emptySet(),
    val easierSubstituteId: String? = null,
)

data class MuscleRecoveryState(
    val muscleId: String,
    val muscleNameAr: String,
    val recoveryPercent: Int, // 0..100
    val weeklyVolumeReps: Int,
    val lastTrainedDateKey: String,
)

data class GeneratedExerciseItem(
    val exerciseId: String,
    val sets: Int,
    val targetValue: Int, // reps or seconds depending on exercise.isTimed
    val restSeconds: Int,
    val tempo: TempoPreset,
    val substitutedForInjury: Boolean = false,
    val originalExerciseName: String? = null,
)

data class GeneratedWorkoutSession(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val focusLabelAr: String,
    val targetMuscleIds: List<String>,
    val estimatedMinutes: Int,
    val dateKey: String,
    val items: List<GeneratedExerciseItem>,
    val isOnDemand: Boolean = false,
)

data class LoggedSet(
    val setNumber: Int,
    val targetValue: Int,
    val actualValue: Int,
    val completed: Boolean = false,
)

data class ActiveExerciseLog(
    val item: GeneratedExerciseItem,
    val sets: List<LoggedSet>,
)

data class ActiveWorkoutState(
    val session: GeneratedWorkoutSession,
    val exercises: List<ActiveExerciseLog>,
    val currentExerciseIndex: Int = 0,
    val elapsedSeconds: Int = 0,
    val isPaused: Boolean = false,
    val restSecondsRemaining: Int = 0,
    val restSecondsTotal: Int = 45,
    val tempo: TempoPreset = TempoPreset.NORMAL,
    val cameraPreset: CameraPreset = CameraPreset.THREE_QUARTER,
    val showMuscleTension: Boolean = true,
)

data class CompletedWorkoutRecord(
    val id: String,
    val titleAr: String,
    val dateKey: String,
    val durationMinutes: Int,
    val totalSets: Int,
    val totalRepsOrSeconds: Int,
    val muscleIds: List<String>,
    val rpe: RpeRating,
)

data class PersonalRecord(
    val key: String,
    val labelAr: String,
    val valueText: String,
    val bestNumeric: Int,
    val dateKey: String,
)

/** Persistent user-imported track metadata (fully wired in Phase 3). */
data class CustomMusicTrack(
    val id: String,
    val title: String,
    val filePath: String,
    val durationSec: Int = 0,
)

data class AppProgressState(
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val totalXp: Int = 0,
    val lastWorkoutDateKey: String = "",
    val progressiveMultiplier: Float = 1.0f,
    val dayRotationIndex: Int = 0,
) {
    val level: Int get() = 1 + (totalXp / 250)
    val xpIntoCurrentLevel: Int get() = totalXp % 250
    val xpPerLevel: Int get() = 250
}

data class ContiplineSnapshot(
    val profile: UserProfile = UserProfile(),
    val prefs: AppPreferences = AppPreferences(),
    val progress: AppProgressState = AppProgressState(),
    val todayWorkout: GeneratedWorkoutSession? = null,
    val favorites: Set<String> = emptySet(),
    val history: List<CompletedWorkoutRecord> = emptyList(),
    val prs: List<PersonalRecord> = emptyList(),
    val muscleRecovery: Map<String, MuscleRecoveryState> = emptyMap(),
    val customTracks: List<CustomMusicTrack> = emptyList(),
)

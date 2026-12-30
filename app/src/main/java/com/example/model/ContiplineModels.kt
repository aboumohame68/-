package com.example.model

import com.example.locales.AppLanguage

enum class MainTab { HOME, TRAIN, ANATOMY, PROGRESS, SETTINGS }

enum class AuthMode { NONE, GUEST, GOOGLE_STUB }

enum class Gender(val labelEn: String, val labelAr: String) {
    MALE("Male", "ذكر"),
    FEMALE("Female", "أنثى"),
}

enum class FitnessLevel(val labelEn: String, val labelAr: String) {
    BEGINNER("Beginner", "مبتدئ"),
    INTERMEDIATE("Intermediate", "متوسط"),
    ADVANCED("Advanced", "متقدم"),
    ELITE("Elite", "نخبة"),
}

enum class TrainingGoal(val labelEn: String, val labelAr: String, val calorieOffset: Int) {
    MUSCLE_GAIN("Muscle Gain", "بناء عضلي", 280),
    FAT_LOSS("Fat Loss", "خسارة دهون", -420),
    STRENGTH("Pure Strength", "قوة قصوى", 180),
    RECOMPOSITION("Recomposition", "تنشيف وبناء", -80),
    CONDITIONING("Athletic Conditioning", "لياقة رياضية", 0),
}

enum class ExerciseDiscipline(val labelEn: String, val labelAr: String) {
    HYPERTROPHY("Hypertrophy & Bodybuilding", "تضخيم وبناء عضلي"),
    STRENGTH("Strength & Powerlifting", "قوة ورفع أثقال"),
    CALISTHENICS("Calisthenics & Bodyweight", "كاليستنكس ووزن الجسم"),
    HIIT_CARDIO("HIIT, Cardio & Conditioning", "كارديو ولياقة عالية"),
    CORE_GRIP("Core, Abs & Grip", "بطن ولب وقبضة"),
    MOBILITY("Mobility & Recovery", "مرونة واستشفاء"),
}

enum class EquipmentType(val labelEn: String, val labelAr: String) {
    BODYWEIGHT("Bodyweight", "وزن الجسم"),
    BARBELL("Barbell", "بار"),
    DUMBBELL("Dumbbell", "دمبل"),
    CABLES("Cables", "كيبل"),
    MACHINES("Machines", "أجهزة"),
    KETTLEBELL("Kettlebell", "كيتل بيل"),
    BANDS("Bands", "أربطة مقاومة"),
}

enum class SkinTonePreset(val labelEn: String, val labelAr: String, val baseHex: Long, val shadeHex: Long, val highlightHex: Long) {
    FAIR("Ivory", "فاتحة", 0xFFE8BEA0, 0xFFC89878, 0xFFF5D5BD),
    LIGHT_MEDIUM("Warm Sand", "حنطية فاتحة", 0xFFD9A67E, 0xFFB58059, 0xFFEBC09C),
    MEDIUM("Olive Bronze", "برونزية", 0xFFBC8558, 0xFF93613B, 0xFFD49E72),
    DEEP("Rich Espresso", "سمراء داكنة", 0xFF7F5134, 0xFF5D3822, 0xFF9C6947),
}

enum class CardStylePreset(val labelEn: String, val labelAr: String) {
    FROSTED_GLASS("Frosted Glass", "زجاج مصقول"),
    SHARP_TACTICAL("Sharp Tactical", "تكتيكي حاد"),
    ROUNDED_MODERN("Rounded Modern", "عصري مستدير"),
}

enum class ThemePresetId(val labelEn: String, val labelAr: String, val isLight: Boolean = false) {
    WARM_STEEL_AMBER("Warm Steel & Amber", "الفولاذ الدافئ والعنبر"),
    OLYMPIC_BRONZE("Olympic Bronze & Slate", "البرونز الأولمبي والصخر"),
    TITANIUM_NAVY("Titanium Navy & Ice", "التيتانيوم والجليد"),
    CRIMSON_CONCRETE("Crimson Concrete", "الخرسانة القرمزية"),
    EMERALD_IRON("Emerald Iron", "الحديد الزمردي"),
    LIGHT_ATHLETIC("Light Athletic Studio", "الاستوديو الرياضي المضيء", isLight = true),
}

enum class UiDensity { COMPACT, SPACIOUS }
enum class UnitSystem { METRIC, IMPERIAL }
enum class MotionIntensity { FULL, BALANCED, REDUCED }
enum class SetType(val shortLabel: String) { WORKING("W"), WARMUP("WU"), DROP("D"), SUPERSET("SS") }
enum class DayType { TRAINING, ACTIVE_RECOVERY, REST, DELOAD }

data class UserProfile(
    val name: String = "",
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 176f,
    val weightKg: Float = 75f,
    val targetWeightKg: Float = 78f,
    val fitnessLevel: FitnessLevel = FitnessLevel.INTERMEDIATE,
    val primaryGoal: TrainingGoal = TrainingGoal.MUSCLE_GAIN,
    val trainingDaysPerWeek: Int = 4,
    val equipmentAccess: Set<EquipmentType> = setOf(EquipmentType.BODYWEIGHT, EquipmentType.DUMBBELL, EquipmentType.BARBELL),
    val injuries: String = "",
    val preferredWorkoutTime: String = "18:00",
    val authMode: AuthMode = AuthMode.NONE,
    val email: String = "",
    val onboardingCompleted: Boolean = false,
)

data class AppPreferences(
    val language: AppLanguage = AppLanguage.AR,
    val themePreset: ThemePresetId = ThemePresetId.WARM_STEEL_AMBER,
    val customAccentHex: Long? = null,
    val cardStyle: CardStylePreset = CardStylePreset.FROSTED_GLASS,
    val density: UiDensity = UiDensity.SPACIOUS,
    val fontScale: Float = 1.0f,
    val motionIntensity: MotionIntensity = MotionIntensity.FULL,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val bodyGender: Gender = Gender.MALE,
    val skinTone: SkinTonePreset = SkinTonePreset.LIGHT_MEDIUM,
    val muscleHighlightIntensity: Float = 0.85f,
    val isAdFree: Boolean = false,
    val isMuted: Boolean = false,
    val audioVolume: Float = 0.55f,
    val audioLoop: Boolean = true,
    val autoDuckAudio: Boolean = true,
    val workoutReminderEnabled: Boolean = true,
    val waterReminderEnabled: Boolean = true,
    val restDayReminderEnabled: Boolean = true,
    val coachCheckInEnabled: Boolean = true,
    val reminderTime: String = "18:00",
)

data class RichExercise(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val discipline: ExerciseDiscipline,
    val primaryMuscleId: String,
    val secondaryMuscleIds: List<String> = emptyList(),
    val equipment: EquipmentType,
    val difficulty: FitnessLevel,
    val goalTags: List<TrainingGoal>,
    val durationMin: Int,
    val defaultSets: Int = 3,
    val defaultReps: String = "8-12",
    val restSeconds: Int = 90,
    val tempo: String = "3-1-1-0",
    val breathingEn: String,
    val breathingAr: String,
    val instructionsEn: List<String>,
    val instructionsAr: List<String>,
    val mistakesEn: List<String>,
    val mistakesAr: List<String>,
    val safetyTipEn: String,
    val safetyTipAr: String,
    val progressionEn: String,
    val progressionAr: String,
    val alternativeIds: List<String> = emptyList(),
    val mediaSlotKey: String = "",
) {
    fun localizedName(lang: AppLanguage): String = if (lang == AppLanguage.AR) nameAr else nameEn
    fun localizedBreathing(lang: AppLanguage): String = if (lang == AppLanguage.AR) breathingAr else breathingEn
    fun localizedInstructions(lang: AppLanguage): List<String> = if (lang == AppLanguage.AR) instructionsAr else instructionsEn
    fun localizedMistakes(lang: AppLanguage): List<String> = if (lang == AppLanguage.AR) mistakesAr else mistakesEn
    fun localizedSafety(lang: AppLanguage): String = if (lang == AppLanguage.AR) safetyTipAr else safetyTipEn
    fun localizedProgression(lang: AppLanguage): String = if (lang == AppLanguage.AR) progressionAr else progressionEn
}

data class ProgramDay(
    val dayNumber: Int,
    val titleEn: String,
    val titleAr: String,
    val dayType: DayType,
    val focusMuscleIds: List<String>,
    val exerciseIds: List<String>,
    val commandEn: String,
    val commandAr: String,
)

data class TrainingProgram(
    val id: String,
    val lengthDays: Int,
    val nameEn: String,
    val nameAr: String,
    val splitLabel: String,
    val days: List<ProgramDay>,
)

data class DailyCheckIn(
    val energy: Int = 4, // 1..5
    val soreness: Int = 2, // 1..5
    val sleepQuality: Int = 4, // 1..5
    val dateKey: String = "",
)

data class MuscleRecoveryState(
    val muscleId: String,
    val recoveryPercent: Int, // 0..100
    val lastTrainedLabel: String,
    val sorenessLevel: Int, // 0..3
)

data class LoggedSet(
    val id: String,
    val reps: Int,
    val weightKg: Float,
    val rpe: Float = 8f,
    val setType: SetType = SetType.WORKING,
    val completed: Boolean = false,
)

data class ActiveExerciseLog(
    val exerciseId: String,
    val sets: List<LoggedSet>,
)

data class ActiveWorkoutSession(
    val title: String,
    val programDayNumber: Int? = null,
    val startedAtMs: Long,
    val elapsedSeconds: Int = 0,
    val isPaused: Boolean = false,
    val exercises: List<ActiveExerciseLog>,
    val currentExerciseIndex: Int = 0,
    val restSecondsRemaining: Int = 0,
    val restSecondsTotal: Int = 90,
)

data class CompletedWorkoutRecord(
    val id: String,
    val title: String,
    val dateKey: String,
    val durationMinutes: Int,
    val totalSets: Int,
    val totalVolumeKg: Float,
    val muscleIds: List<String>,
    val coachFeedback: String,
)

data class PersonalRecord(
    val exerciseId: String,
    val exerciseName: String,
    val bestWeightKg: Float,
    val bestReps: Int,
    val estimated1RmKg: Float,
    val dateKey: String,
)

data class CustomRoutine(
    val id: String,
    val name: String,
    val exerciseIds: List<String>,
    val focusLabel: String = "Custom",
)

data class WeightEntry(
    val dateLabel: String,
    val weightKg: Float,
)

data class NutritionTargets(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int,
    val waterGoalCups: Int = 10,
)

data class DailyWellnessLog(
    val waterCups: Int = 4,
    val caloriesLogged: Int = 0,
    val proteinLoggedG: Int = 0,
    val sleepHours: Float = 7.5f,
    val supplementsTaken: Set<String> = emptySet(),
)

data class AudioChannel(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val bpm: Int,
    val isSfxOnly: Boolean = false,
    /** Drop-in royalty-free MP3 URL slot (used when streaming real tracks later). */
    val streamUrlPlaceholder: String = "",
)

data class CoachState(
    val selectedProgramLength: Int = 30,
    val currentDayNumber: Int = 1,
    val disciplineScore: Int = 88,
    val streakDays: Int = 4,
    val missedYesterday: Boolean = false,
    val missedRescheduled: Boolean = false,
    val completedDayNumbers: Set<Int> = setOf(1, 2, 3),
    val dailyCheckIn: DailyCheckIn = DailyCheckIn(),
)

data class ProgressPhotoStub(
    val id: String,
    val dateLabel: String,
    val note: String,
)

data class ContiplineSnapshot(
    val profile: UserProfile = UserProfile(),
    val prefs: AppPreferences = AppPreferences(),
    val coach: CoachState = CoachState(),
    val favorites: Set<String> = setOf("barbell_squat", "bench_press", "pull_up"),
    val customRoutines: List<CustomRoutine> = emptyList(),
    val history: List<CompletedWorkoutRecord> = emptyList(),
    val prs: List<PersonalRecord> = emptyList(),
    val weightTrend: List<WeightEntry> = emptyList(),
    val wellness: DailyWellnessLog = DailyWellnessLog(),
    val muscleRecovery: Map<String, MuscleRecoveryState> = emptyMap(),
    val progressPhotos: List<ProgressPhotoStub> = emptyList(),
)

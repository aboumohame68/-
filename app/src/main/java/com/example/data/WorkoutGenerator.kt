package com.example.data

import com.example.model.AppProgressState
import com.example.model.BodyPartCategory
import com.example.model.ExercisePhaseRole
import com.example.model.FitnessLevel
import com.example.model.FocusArea
import com.example.model.GeneratedExerciseItem
import com.example.model.GeneratedWorkoutSession
import com.example.model.MuscleRecoveryState
import com.example.model.RichExercise
import com.example.model.TempoPreset
import com.example.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Deterministic endless daily bodyweight workout generator.
 * - Uses onboarding profile, strength calibration, muscle recovery split (0..100%),
 *   progressive overload multiplier (from RPE history), and joint-injury safety filter.
 * - Zero hardcoded workout arrays; zero equipment; zero nutrition.
 */
object WorkoutGenerator {

    private val muscleNamesAr = mapOf(
        "chest" to "الصدر",
        "back" to "الظهر",
        "shoulders" to "الأكتاف",
        "arms" to "الأذرع",
        "core" to "البطن",
        "quads" to "الأفخاذ الأمامية",
        "glutes" to "الأرداف",
        "hamstrings" to "الأفخاذ الخلفية",
        "calves" to "البطات",
    )

    val allMuscleIds: List<String> = muscleNamesAr.keys.toList()

    fun muscleNameAr(muscleId: String): String = muscleNamesAr[muscleId] ?: muscleId

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun initialRecoveryMap(): Map<String, MuscleRecoveryState> = allMuscleIds.associateWith { id ->
        MuscleRecoveryState(
            muscleId = id,
            muscleNameAr = muscleNameAr(id),
            recoveryPercent = 100,
            weeklyVolumeReps = 0,
            lastTrainedDateKey = "",
        )
    }

    /**
     * Generates today's personalized workout rotating intelligently based on muscle recovery
     * and user priority focus areas.
     */
    fun generateDailyWorkout(
        profile: UserProfile,
        progress: AppProgressState,
        recoveryMap: Map<String, MuscleRecoveryState>,
        dateKey: String = todayDateKey(),
        seedSalt: Int = 0,
    ): GeneratedWorkoutSession {
        val splitCycle = listOf(
            BodyPartCategory.CHEST to "دفع علوي وتركيز الصدر",
            BodyPartCategory.LEGS to "قوة الأرجل والأرداف",
            BodyPartCategory.CORE to "ثبات البطن والمركز",
            BodyPartCategory.BACK_SHOULDERS to "الظهر والأكتاف والقوام",
            BodyPartCategory.ARMS to "نحت وتقوية الأذرع",
            BodyPartCategory.FULL_BODY to "لياقة كامل الجسم",
        )

        // Pick the split whose primary muscles are most recovered (weighted by user focus areas).
        val focusMuscles = profile.focusAreas.flatMap { it.muscleIds }.toSet()
        val chosenIndex = (progress.dayRotationIndex + seedSalt) % splitCycle.size
        val bestCandidate = splitCycle
            .mapIndexed { idx, pair ->
                val catMuscles = ExerciseDatabase.byCategory(pair.first).map { it.primaryMuscleId }.toSet()
                val avgRecovery = if (catMuscles.isEmpty()) 85.0 else catMuscles.map {
                    recoveryMap[it]?.recoveryPercent ?: 100
                }.average()
                val focusBonus = if (catMuscles.any { it in focusMuscles }) 12.0 else 0.0
                val rotationBonus = if (idx == chosenIndex) 18.0 else 0.0
                Triple(pair.first, pair.second, avgRecovery + focusBonus + rotationBonus)
            }
            .maxByOrNull { it.third } ?: Triple(splitCycle.first().first, splitCycle.first().second, 100.0)

        return buildSession(
            profile = profile,
            progress = progress,
            targetCategory = bestCandidate.first,
            durationMin = profile.sessionDurationMin,
            titleAr = bestCandidate.second,
            dateKey = dateKey,
            seed = (dateKey.hashCode() + progress.dayRotationIndex * 31 + seedSalt * 97),
            isOnDemand = seedSalt > 0,
        )
    }

    /**
     * Endless On-Demand mode: user picks any target body part + duration (5..40 min).
     */
    fun generateOnDemandWorkout(
        profile: UserProfile,
        progress: AppProgressState,
        targetCategory: BodyPartCategory,
        durationMin: Int,
        nonce: Int,
    ): GeneratedWorkoutSession = buildSession(
        profile = profile,
        progress = progress,
        targetCategory = targetCategory,
        durationMin = durationMin.coerceIn(5, 45),
        titleAr = "جلسة ${targetCategory.labelAr} مخصّصة",
        dateKey = todayDateKey(),
        seed = (System.currentTimeMillis().toInt() xor (nonce * 131)),
        isOnDemand = true,
    )

    private fun buildSession(
        profile: UserProfile,
        progress: AppProgressState,
        targetCategory: BodyPartCategory,
        durationMin: Int,
        titleAr: String,
        dateKey: String,
        seed: Int,
        isOnDemand: Boolean,
    ): GeneratedWorkoutSession {
        val rng = Random(seed)
        val mainPool = ExerciseDatabase.byCategory(targetCategory)
            .filter { it.phaseRole == ExercisePhaseRole.MAIN_COMPOUND || it.phaseRole == ExercisePhaseRole.ISOLATION }
            .sortedBy { difficultyRank(it.difficulty, profile.fitnessLevel) }

        val warmupPool = ExerciseDatabase.all.filter { it.phaseRole == ExercisePhaseRole.WARMUP }.shuffled(rng)
        val cooldownPool = ExerciseDatabase.all.filter { it.phaseRole == ExercisePhaseRole.COOLDOWN }.shuffled(rng)

        val mainCount = when {
            durationMin <= 8 -> 2
            durationMin <= 15 -> 3
            durationMin <= 22 -> 4
            durationMin <= 32 -> 5
            else -> 6
        }

        val compounds = mainPool.filter { it.phaseRole == ExercisePhaseRole.MAIN_COMPOUND }.shuffled(rng)
        val isolations = mainPool.filter { it.phaseRole == ExercisePhaseRole.ISOLATION }.shuffled(rng)
        val chosenMain = mutableListOf<RichExercise>()
        chosenMain.addAll(compounds.take(max(1, (mainCount + 1) / 2)))
        chosenMain.addAll(isolations.take(max(0, mainCount - chosenMain.size)))
        if (chosenMain.size < mainCount) {
            chosenMain.addAll(mainPool.filter { it !in chosenMain }.shuffled(rng).take(mainCount - chosenMain.size))
        }

        val rawOrder = buildList {
            add(warmupPool.first())
            addAll(chosenMain)
            if (durationMin >= 15) add(cooldownPool.first())
        }

        val usedIds = mutableSetOf<String>()
        val items = rawOrder.mapNotNull { raw ->
            val safe = ExerciseDatabase.substituteForInjury(raw, profile.injuries)
            if (!usedIds.add(safe.id)) return@mapNotNull null
            val substituted = safe.id != raw.id
            val baseTarget = calibratedTarget(safe, profile, progress)
            val sets = when {
                safe.phaseRole == ExercisePhaseRole.WARMUP || safe.phaseRole == ExercisePhaseRole.COOLDOWN -> 1
                durationMin <= 10 -> 2
                durationMin >= 30 && progress.progressiveMultiplier >= 1.15f -> 4
                else -> safe.defaultSets.coerceIn(2, 4)
            }
            val rest = (safe.restSeconds + profile.primaryGoal.restModifierSec).coerceIn(20, 90)
            GeneratedExerciseItem(
                exerciseId = safe.id,
                sets = sets,
                targetValue = baseTarget,
                restSeconds = if (safe.phaseRole == ExercisePhaseRole.COOLDOWN) 10 else rest,
                tempo = if (progress.progressiveMultiplier >= 1.25f) TempoPreset.SLOW else TempoPreset.NORMAL,
                substitutedForInjury = substituted,
                originalExerciseName = if (substituted) raw.nameAr else null,
            )
        }

        val targetMuscles = items
            .mapNotNull { ExerciseDatabase.findById(it.exerciseId)?.primaryMuscleId }
            .distinct()

        return GeneratedWorkoutSession(
            id = "wk_${dateKey}_${kotlin.math.abs(seed)}",
            titleAr = titleAr,
            subtitleAr = "${items.size} تمارين • ~$durationMin دقيقة • وزن الجسم فقط",
            focusLabelAr = targetCategory.labelAr,
            targetMuscleIds = targetMuscles,
            estimatedMinutes = durationMin,
            dateKey = dateKey,
            items = items,
            isOnDemand = isOnDemand,
        )
    }

    private fun calibratedTarget(
        ex: RichExercise,
        profile: UserProfile,
        progress: AppProgressState,
    ): Int {
        if (ex.phaseRole == ExercisePhaseRole.WARMUP || ex.phaseRole == ExercisePhaseRole.COOLDOWN) {
            return ex.defaultRepsOrSeconds
        }
        val cal = profile.calibration
        val baseFromCalibration = when {
            ex.isTimed && ex.primaryMuscleId == "core" -> max(15, (cal.maxPlankSeconds * 0.72f).roundToInt())
            ex.primaryMuscleId == "chest" || ex.primaryMuscleId == "arms" -> max(6, (cal.maxPushUps * 0.65f).roundToInt())
            ex.primaryMuscleId == "quads" || ex.primaryMuscleId == "glutes" -> max(8, (cal.maxSquats * 0.65f).roundToInt())
            ex.primaryMuscleId == "core" -> max(8, (cal.maxCrunches * 0.65f).roundToInt())
            else -> ex.defaultRepsOrSeconds
        }
        val combinedMult = profile.primaryGoal.repBias * progress.progressiveMultiplier
        val scaled = (baseFromCalibration * combinedMult).roundToInt()
        return if (ex.isTimed) scaled.coerceIn(15, 90) else scaled.coerceIn(6, 40)
    }

    private fun difficultyRank(exDiff: FitnessLevel, userDiff: FitnessLevel): Int =
        kotlin.math.abs(exDiff.ordinal - userDiff.ordinal)

    /** Recover muscles by +28% per day elapsed since last workout (capped at 100%). */
    fun recoverDaily(
        current: Map<String, MuscleRecoveryState>,
        todayKey: String,
    ): Map<String, MuscleRecoveryState> = allMuscleIds.associateWith { id ->
        val old = current[id] ?: return@associateWith MuscleRecoveryState(id, muscleNameAr(id), 100, 0, "")
        val recovered = if (old.lastTrainedDateKey != todayKey && old.recoveryPercent < 100) {
            (old.recoveryPercent + 28).coerceAtMost(100)
        } else {
            old.recoveryPercent
        }
        old.copy(recoveryPercent = recovered)
    }

    fun applyWorkoutFatigue(
        current: Map<String, MuscleRecoveryState>,
        muscleIds: List<String>,
        totalRepsOrSec: Int,
        todayKey: String,
    ): Map<String, MuscleRecoveryState> {
        val next = current.toMutableMap()
        val distinct = muscleIds.distinct()
        val share = if (distinct.isNotEmpty()) totalRepsOrSec / distinct.size else 0
        distinct.forEach { id ->
            val old = next[id] ?: MuscleRecoveryState(id, muscleNameAr(id), 100, 0, "")
            next[id] = old.copy(
                recoveryPercent = (old.recoveryPercent - 38).coerceIn(18, 100),
                weeklyVolumeReps = old.weeklyVolumeReps + share,
                lastTrainedDateKey = todayKey,
            )
        }
        return next
    }
}

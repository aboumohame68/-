package com.example.services

import android.content.Context
import com.example.locales.AppLanguage
import com.example.model.AppPreferences
import com.example.model.AuthMode
import com.example.model.CardStylePreset
import com.example.model.CoachState
import com.example.model.CompletedWorkoutRecord
import com.example.model.ContiplineSnapshot
import com.example.model.CustomRoutine
import com.example.model.DailyCheckIn
import com.example.model.DailyWellnessLog
import com.example.model.EquipmentType
import com.example.model.FitnessLevel
import com.example.model.Gender
import com.example.model.MotionIntensity
import com.example.model.MuscleRecoveryState
import com.example.model.PersonalRecord
import com.example.model.ProgressPhotoStub
import com.example.model.SkinTonePreset
import com.example.model.ThemePresetId
import com.example.model.TrainingGoal
import com.example.model.UiDensity
import com.example.model.UnitSystem
import com.example.model.UserProfile
import com.example.model.WeightEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Offline-first local JSON persistence service for Contipline.
 * Stores all user profile, coaching progress, workouts, PRs, nutrition, and customization locally.
 * Export/Import produces a portable JSON backup string.
 */
class ContiplineStorageService(private val context: Context) {

    private val storageFile: File get() = File(context.filesDir, "contipline_state_v1.json")

    suspend fun loadSnapshot(): ContiplineSnapshot = withContext(Dispatchers.IO) {
        if (!storageFile.exists()) return@withContext defaultSnapshot()
        runCatching { decodeSnapshot(storageFile.readText(Charsets.UTF_8)) }
            .getOrElse { defaultSnapshot() }
    }

    suspend fun saveSnapshot(snapshot: ContiplineSnapshot) = withContext(Dispatchers.IO) {
        runCatching {
            val json = encodeSnapshot(snapshot)
            val tmp = File(context.filesDir, "contipline_state_v1.tmp")
            tmp.writeText(json, Charsets.UTF_8)
            tmp.renameTo(storageFile)
        }
    }

    suspend fun exportJson(snapshot: ContiplineSnapshot): String = withContext(Dispatchers.IO) {
        encodeSnapshot(snapshot)
    }

    suspend fun importJson(rawJson: String): Result<ContiplineSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val decoded = decodeSnapshot(rawJson)
            saveSnapshot(decoded)
            decoded
        }
    }

    suspend fun resetAllData(): ContiplineSnapshot = withContext(Dispatchers.IO) {
        storageFile.delete()
        defaultSnapshot()
    }

    private fun defaultSnapshot(): ContiplineSnapshot = ContiplineSnapshot(
        profile = UserProfile(),
        prefs = AppPreferences(),
        coach = CoachState(
            selectedProgramLength = 30,
            currentDayNumber = 4,
            disciplineScore = 88,
            streakDays = 4,
            missedYesterday = false,
            completedDayNumbers = setOf(1, 2, 3),
            dailyCheckIn = DailyCheckIn(energy = 4, soreness = 2, sleepQuality = 4, dateKey = "today"),
        ),
        favorites = setOf("barbell_squat", "bench_press", "pull_up", "deadlift"),
        customRoutines = listOf(
            CustomRoutine(
                id = "iron_upper_foundation",
                name = "Iron Upper Foundation",
                exerciseIds = listOf("bench_press", "barbell_row", "overhead_press", "pull_up", "barbell_curl", "rope_pushdown"),
                focusLabel = "Upper Body",
            ),
        ),
        history = listOf(
            CompletedWorkoutRecord("h1", "Day 1 • Push Power", "3d ago", 54, 16, 4820f, listOf("chest", "shoulders", "arms"), "Strong tempo control. Keep shoulders packed."),
            CompletedWorkoutRecord("h2", "Day 2 • Pull Back", "2d ago", 52, 16, 5140f, listOf("back", "arms"), "Solid lat engagement. Progress top row by +2.5 kg next cycle."),
            CompletedWorkoutRecord("h3", "Day 3 • Lower Iron", "1d ago", 58, 18, 6950f, listOf("quads", "glutes", "hamstrings", "calves"), "Elite grit on the final squat set. Hydrate and rest legs 48h."),
        ),
        prs = listOf(
            PersonalRecord("barbell_squat", "Barbell Back Squat", 100f, 5, 116.7f, "1d ago"),
            PersonalRecord("bench_press", "Barbell Bench Press", 80f, 6, 96.0f, "3d ago"),
            PersonalRecord("deadlift", "Conventional Deadlift", 130f, 5, 151.7f, "Last wk"),
        ),
        weightTrend = listOf(
            WeightEntry("W1", 76.2f),
            WeightEntry("W2", 75.9f),
            WeightEntry("W3", 75.4f),
            WeightEntry("W4", 75.1f),
            WeightEntry("Now", 75.0f),
        ),
        wellness = DailyWellnessLog(waterCups = 6, caloriesLogged = 1480, proteinLoggedG = 112, sleepHours = 7.5f, supplementsTaken = setOf("Creatine")),
        muscleRecovery = mapOf(
            "chest" to MuscleRecoveryState("chest", 94, "3d ago", 0),
            "back" to MuscleRecoveryState("back", 86, "2d ago", 1),
            "shoulders" to MuscleRecoveryState("shoulders", 91, "3d ago", 0),
            "arms" to MuscleRecoveryState("arms", 82, "2d ago", 1),
            "core" to MuscleRecoveryState("core", 96, "3d ago", 0),
            "glutes" to MuscleRecoveryState("glutes", 62, "1d ago", 2),
            "quads" to MuscleRecoveryState("quads", 54, "1d ago", 3),
            "hamstrings" to MuscleRecoveryState("hamstrings", 66, "1d ago", 2),
            "calves" to MuscleRecoveryState("calves", 78, "1d ago", 1),
        ),
        progressPhotos = emptyList(),
    )

    private fun encodeSnapshot(s: ContiplineSnapshot): String {
        val root = JSONObject()
        root.put("profile", JSONObject().apply {
            put("name", s.profile.name)
            put("age", s.profile.age)
            put("gender", s.profile.gender.name)
            put("heightCm", s.profile.heightCm.toDouble())
            put("weightKg", s.profile.weightKg.toDouble())
            put("targetWeightKg", s.profile.targetWeightKg.toDouble())
            put("fitnessLevel", s.profile.fitnessLevel.name)
            put("primaryGoal", s.profile.primaryGoal.name)
            put("trainingDaysPerWeek", s.profile.trainingDaysPerWeek)
            put("equipment", JSONArray(s.profile.equipmentAccess.map { it.name }))
            put("injuries", s.profile.injuries)
            put("preferredWorkoutTime", s.profile.preferredWorkoutTime)
            put("authMode", s.profile.authMode.name)
            put("email", s.profile.email)
            put("onboardingCompleted", s.profile.onboardingCompleted)
        })
        root.put("prefs", JSONObject().apply {
            put("language", s.prefs.language.name)
            put("themePreset", s.prefs.themePreset.name)
            put("customAccentHex", s.prefs.customAccentHex ?: JSONObject.NULL)
            put("cardStyle", s.prefs.cardStyle.name)
            put("density", s.prefs.density.name)
            put("fontScale", s.prefs.fontScale.toDouble())
            put("motionIntensity", s.prefs.motionIntensity.name)
            put("unitSystem", s.prefs.unitSystem.name)
            put("bodyGender", s.prefs.bodyGender.name)
            put("skinTone", s.prefs.skinTone.name)
            put("muscleHighlightIntensity", s.prefs.muscleHighlightIntensity.toDouble())
            put("isAdFree", s.prefs.isAdFree)
            put("isMuted", s.prefs.isMuted)
            put("audioVolume", s.prefs.audioVolume.toDouble())
            put("audioLoop", s.prefs.audioLoop)
            put("autoDuckAudio", s.prefs.autoDuckAudio)
            put("workoutReminderEnabled", s.prefs.workoutReminderEnabled)
            put("waterReminderEnabled", s.prefs.waterReminderEnabled)
            put("restDayReminderEnabled", s.prefs.restDayReminderEnabled)
            put("coachCheckInEnabled", s.prefs.coachCheckInEnabled)
            put("reminderTime", s.prefs.reminderTime)
        })
        root.put("coach", JSONObject().apply {
            put("selectedProgramLength", s.coach.selectedProgramLength)
            put("currentDayNumber", s.coach.currentDayNumber)
            put("disciplineScore", s.coach.disciplineScore)
            put("streakDays", s.coach.streakDays)
            put("missedYesterday", s.coach.missedYesterday)
            put("missedRescheduled", s.coach.missedRescheduled)
            put("completedDayNumbers", JSONArray(s.coach.completedDayNumbers.toList()))
            put("checkInEnergy", s.coach.dailyCheckIn.energy)
            put("checkInSoreness", s.coach.dailyCheckIn.soreness)
            put("checkInSleep", s.coach.dailyCheckIn.sleepQuality)
        })
        root.put("favorites", JSONArray(s.favorites.toList()))
        root.put("wellness", JSONObject().apply {
            put("waterCups", s.wellness.waterCups)
            put("caloriesLogged", s.wellness.caloriesLogged)
            put("proteinLoggedG", s.wellness.proteinLoggedG)
            put("sleepHours", s.wellness.sleepHours.toDouble())
            put("supplements", JSONArray(s.wellness.supplementsTaken.toList()))
        })
        root.put("routines", JSONArray().apply {
            s.customRoutines.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("name", r.name)
                    put("focusLabel", r.focusLabel)
                    put("exerciseIds", JSONArray(r.exerciseIds))
                })
            }
        })
        root.put("history", JSONArray().apply {
            s.history.forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id)
                    put("title", h.title)
                    put("dateKey", h.dateKey)
                    put("durationMinutes", h.durationMinutes)
                    put("totalSets", h.totalSets)
                    put("totalVolumeKg", h.totalVolumeKg.toDouble())
                    put("muscleIds", JSONArray(h.muscleIds))
                    put("coachFeedback", h.coachFeedback)
                })
            }
        })
        root.put("prs", JSONArray().apply {
            s.prs.forEach { p ->
                put(JSONObject().apply {
                    put("exerciseId", p.exerciseId)
                    put("exerciseName", p.exerciseName)
                    put("bestWeightKg", p.bestWeightKg.toDouble())
                    put("bestReps", p.bestReps)
                    put("estimated1RmKg", p.estimated1RmKg.toDouble())
                    put("dateKey", p.dateKey)
                })
            }
        })
        root.put("weightTrend", JSONArray().apply {
            s.weightTrend.forEach { w ->
                put(JSONObject().apply {
                    put("dateLabel", w.dateLabel)
                    put("weightKg", w.weightKg.toDouble())
                })
            }
        })
        root.put("recovery", JSONObject().apply {
            s.muscleRecovery.forEach { (id, r) ->
                put(id, JSONObject().apply {
                    put("pct", r.recoveryPercent)
                    put("last", r.lastTrainedLabel)
                    put("sore", r.sorenessLevel)
                })
            }
        })
        return root.toString(2)
    }

    private fun decodeSnapshot(raw: String): ContiplineSnapshot {
        val def = defaultSnapshot()
        val root = JSONObject(raw)
        val p = root.optJSONObject("profile")
        val profile = if (p == null) def.profile else UserProfile(
            name = p.optString("name", ""),
            age = p.optInt("age", 25),
            gender = enumOrDefault(p.optString("gender"), Gender.MALE),
            heightCm = p.optDouble("heightCm", 176.0).toFloat(),
            weightKg = p.optDouble("weightKg", 75.0).toFloat(),
            targetWeightKg = p.optDouble("targetWeightKg", 78.0).toFloat(),
            fitnessLevel = enumOrDefault(p.optString("fitnessLevel"), FitnessLevel.INTERMEDIATE),
            primaryGoal = enumOrDefault(p.optString("primaryGoal"), TrainingGoal.MUSCLE_GAIN),
            trainingDaysPerWeek = p.optInt("trainingDaysPerWeek", 4),
            equipmentAccess = parseStringSet(p.optJSONArray("equipment")).mapNotNull { runCatching { EquipmentType.valueOf(it) }.getOrNull() }.toSet().ifEmpty { def.profile.equipmentAccess },
            injuries = p.optString("injuries", ""),
            preferredWorkoutTime = p.optString("preferredWorkoutTime", "18:00"),
            authMode = enumOrDefault(p.optString("authMode"), AuthMode.NONE),
            email = p.optString("email", ""),
            onboardingCompleted = p.optBoolean("onboardingCompleted", false),
        )
        val pr = root.optJSONObject("prefs")
        val prefs = if (pr == null) def.prefs else AppPreferences(
            language = enumOrDefault(pr.optString("language"), AppLanguage.AR),
            themePreset = enumOrDefault(pr.optString("themePreset"), ThemePresetId.WARM_STEEL_AMBER),
            customAccentHex = if (pr.isNull("customAccentHex")) null else pr.optLong("customAccentHex"),
            cardStyle = enumOrDefault(pr.optString("cardStyle"), CardStylePreset.FROSTED_GLASS),
            density = enumOrDefault(pr.optString("density"), UiDensity.SPACIOUS),
            fontScale = pr.optDouble("fontScale", 1.0).toFloat(),
            motionIntensity = enumOrDefault(pr.optString("motionIntensity"), MotionIntensity.FULL),
            unitSystem = enumOrDefault(pr.optString("unitSystem"), UnitSystem.METRIC),
            bodyGender = enumOrDefault(pr.optString("bodyGender"), Gender.MALE),
            skinTone = enumOrDefault(pr.optString("skinTone"), SkinTonePreset.LIGHT_MEDIUM),
            muscleHighlightIntensity = pr.optDouble("muscleHighlightIntensity", 0.85).toFloat(),
            isAdFree = pr.optBoolean("isAdFree", false),
            isMuted = pr.optBoolean("isMuted", false),
            audioVolume = pr.optDouble("audioVolume", 0.55).toFloat(),
            audioLoop = pr.optBoolean("audioLoop", true),
            autoDuckAudio = pr.optBoolean("autoDuckAudio", true),
            workoutReminderEnabled = pr.optBoolean("workoutReminderEnabled", true),
            waterReminderEnabled = pr.optBoolean("waterReminderEnabled", true),
            restDayReminderEnabled = pr.optBoolean("restDayReminderEnabled", true),
            coachCheckInEnabled = pr.optBoolean("coachCheckInEnabled", true),
            reminderTime = pr.optString("reminderTime", "18:00"),
        )
        val c = root.optJSONObject("coach")
        val coach = if (c == null) def.coach else CoachState(
            selectedProgramLength = c.optInt("selectedProgramLength", 30),
            currentDayNumber = c.optInt("currentDayNumber", 4),
            disciplineScore = c.optInt("disciplineScore", 88),
            streakDays = c.optInt("streakDays", 4),
            missedYesterday = c.optBoolean("missedYesterday", false),
            missedRescheduled = c.optBoolean("missedRescheduled", false),
            completedDayNumbers = c.optJSONArray("completedDayNumbers")?.let { arr ->
                (0 until arr.length()).map { arr.optInt(it) }.toSet()
            } ?: def.coach.completedDayNumbers,
            dailyCheckIn = DailyCheckIn(
                energy = c.optInt("checkInEnergy", 4),
                soreness = c.optInt("checkInSoreness", 2),
                sleepQuality = c.optInt("checkInSleep", 4),
                dateKey = "today",
            ),
        )
        val favs = root.optJSONArray("favorites")?.let { parseStringSet(it) } ?: def.favorites
        val w = root.optJSONObject("wellness")
        val wellness = if (w == null) def.wellness else DailyWellnessLog(
            waterCups = w.optInt("waterCups", 6),
            caloriesLogged = w.optInt("caloriesLogged", 0),
            proteinLoggedG = w.optInt("proteinLoggedG", 0),
            sleepHours = w.optDouble("sleepHours", 7.5).toFloat(),
            supplementsTaken = parseStringSet(w.optJSONArray("supplements")),
        )
        val routines = root.optJSONArray("routines")?.let { arr ->
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CustomRoutine(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    exerciseIds = parseStringList(o.optJSONArray("exerciseIds")),
                    focusLabel = o.optString("focusLabel", "Custom"),
                )
            }
        } ?: def.customRoutines
        val history = root.optJSONArray("history")?.let { arr ->
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CompletedWorkoutRecord(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    dateKey = o.optString("dateKey"),
                    durationMinutes = o.optInt("durationMinutes"),
                    totalSets = o.optInt("totalSets"),
                    totalVolumeKg = o.optDouble("totalVolumeKg").toFloat(),
                    muscleIds = parseStringList(o.optJSONArray("muscleIds")),
                    coachFeedback = o.optString("coachFeedback"),
                )
            }
        } ?: def.history
        val prs = root.optJSONArray("prs")?.let { arr ->
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                PersonalRecord(
                    exerciseId = o.optString("exerciseId"),
                    exerciseName = o.optString("exerciseName"),
                    bestWeightKg = o.optDouble("bestWeightKg").toFloat(),
                    bestReps = o.optInt("bestReps"),
                    estimated1RmKg = o.optDouble("estimated1RmKg").toFloat(),
                    dateKey = o.optString("dateKey"),
                )
            }
        } ?: def.prs
        val weights = root.optJSONArray("weightTrend")?.let { arr ->
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                WeightEntry(o.optString("dateLabel"), o.optDouble("weightKg").toFloat())
            }
        } ?: def.weightTrend
        val recObj = root.optJSONObject("recovery")
        val recovery = if (recObj == null) def.muscleRecovery else buildMap {
            val keys = recObj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val o = recObj.optJSONObject(id) ?: continue
                put(id, MuscleRecoveryState(id, o.optInt("pct", 90), o.optString("last", "—"), o.optInt("sore", 0)))
            }
        }

        return ContiplineSnapshot(
            profile = profile,
            prefs = prefs,
            coach = coach,
            favorites = favs,
            customRoutines = routines,
            history = history,
            prs = prs,
            weightTrend = weights,
            wellness = wellness,
            muscleRecovery = recovery,
            progressPhotos = emptyList(),
        )
    }

    private fun parseStringSet(arr: JSONArray?): Set<String> =
        if (arr == null) emptySet() else (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }.toSet()

    private fun parseStringList(arr: JSONArray?): List<String> =
        if (arr == null) emptyList() else (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T =
        runCatching { enumValueOf<T>(name) }.getOrDefault(default)
}

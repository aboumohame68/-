package com.example.services

import android.content.Context
import com.example.data.WorkoutGenerator
import com.example.model.AppPreferences
import com.example.model.AppProgressState
import com.example.model.AppThemeMode
import com.example.model.AuthMode
import com.example.model.CameraPreset
import com.example.model.CompletedWorkoutRecord
import com.example.model.ContiplineSnapshot
import com.example.model.CustomMusicTrack
import com.example.model.FitnessLevel
import com.example.model.FocusArea
import com.example.model.Gender
import com.example.model.GeneratedExerciseItem
import com.example.model.GeneratedWorkoutSession
import com.example.model.GraphicsQuality
import com.example.model.InjuryArea
import com.example.model.MuscleRecoveryState
import com.example.model.PersonalRecord
import com.example.model.RpeRating
import com.example.model.StrengthCalibration
import com.example.model.TempoPreset
import com.example.model.TrainingGoal
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Pure offline JSON persistence for Contipline (Zero food/nutrition/water data).
 * Supports full export/import backups and safe reset.
 */
class ContiplineStorageService(private val context: Context) {

    private val storeFile: File
        get() = File(context.filesDir, "contipline_state_v2.json")

    suspend fun loadSnapshot(): ContiplineSnapshot = withContext(Dispatchers.IO) {
        if (!storeFile.exists()) return@withContext defaultSnapshot()
        runCatching {
            val raw = storeFile.readText(Charsets.UTF_8)
            decode(JSONObject(raw))
        }.getOrElse { defaultSnapshot() }
    }

    suspend fun saveSnapshot(snapshot: ContiplineSnapshot) = withContext(Dispatchers.IO) {
        runCatching {
            val tmp = File(context.filesDir, "contipline_state_v2.tmp")
            tmp.writeText(encode(snapshot).toString(2), Charsets.UTF_8)
            if (storeFile.exists()) storeFile.delete()
            tmp.renameTo(storeFile)
        }
    }

    suspend fun exportJson(snapshot: ContiplineSnapshot): String = withContext(Dispatchers.IO) {
        encode(snapshot).toString(2)
    }

    suspend fun importJson(rawJson: String): Result<ContiplineSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val parsed = decode(JSONObject(rawJson))
            saveSnapshot(parsed)
            parsed
        }
    }

    suspend fun resetProgressOnly(current: ContiplineSnapshot): ContiplineSnapshot = withContext(Dispatchers.IO) {
        val next = current.copy(
            progress = AppProgressState(),
            todayWorkout = null,
            history = emptyList(),
            prs = emptyList(),
            muscleRecovery = WorkoutGenerator.initialRecoveryMap(),
        )
        saveSnapshot(next)
        next
    }

    suspend fun resetAll(): ContiplineSnapshot = withContext(Dispatchers.IO) {
        if (storeFile.exists()) storeFile.delete()
        defaultSnapshot()
    }

    private fun defaultSnapshot(): ContiplineSnapshot = ContiplineSnapshot(
        muscleRecovery = WorkoutGenerator.initialRecoveryMap(),
    )

    private fun encode(s: ContiplineSnapshot): JSONObject = JSONObject().apply {
        put("version", 2)
        put("profile", JSONObject().apply {
            val p = s.profile
            put("name", p.name)
            put("gender", p.gender.name)
            put("age", p.age)
            put("heightCm", p.heightCm.toDouble())
            put("weightKg", p.weightKg.toDouble())
            put("primaryGoal", p.primaryGoal.name)
            put("fitnessLevel", p.fitnessLevel.name)
            put("calibration", JSONObject().apply {
                put("maxPushUps", p.calibration.maxPushUps)
                put("maxSquats", p.calibration.maxSquats)
                put("maxCrunches", p.calibration.maxCrunches)
                put("maxPlankSeconds", p.calibration.maxPlankSeconds)
            })
            put("focusAreas", JSONArray(p.focusAreas.map { it.name }))
            put("trainingDaysPerWeek", p.trainingDaysPerWeek)
            put("sessionDurationMin", p.sessionDurationMin)
            put("preferredWorkoutTime", p.preferredWorkoutTime)
            put("injuries", JSONArray(p.injuries.map { it.name }))
            put("authMode", p.authMode.name)
            put("email", p.email)
            put("onboardingCompleted", p.onboardingCompleted)
        })
        put("prefs", JSONObject().apply {
            val pr = s.prefs
            put("themeMode", pr.themeMode.name)
            put("graphicsQuality", pr.graphicsQuality.name)
            put("defaultRestSeconds", pr.defaultRestSeconds)
            put("autoAdvanceSets", pr.autoAdvanceSets)
            put("showMuscleTensionOverlay", pr.showMuscleTensionOverlay)
            put("defaultCameraAngle", pr.defaultCameraAngle.name)
            put("defaultTempo", pr.defaultTempo.name)
            put("soundSfxEnabled", pr.soundSfxEnabled)
            put("tempoMetronomeEnabled", pr.tempoMetronomeEnabled)
            put("hapticsEnabled", pr.hapticsEnabled)
            put("musicVolume", pr.musicVolume.toDouble())
            put("isMuted", pr.isMuted)
            put("workoutReminderEnabled", pr.workoutReminderEnabled)
            put("reminderTime", pr.reminderTime)
        })
        put("progress", JSONObject().apply {
            val pg = s.progress
            put("currentStreakDays", pg.currentStreakDays)
            put("longestStreakDays", pg.longestStreakDays)
            put("totalXp", pg.totalXp)
            put("lastWorkoutDateKey", pg.lastWorkoutDateKey)
            put("progressiveMultiplier", pg.progressiveMultiplier.toDouble())
            put("dayRotationIndex", pg.dayRotationIndex)
        })
        s.todayWorkout?.let { w ->
            put("todayWorkout", JSONObject().apply {
                put("id", w.id)
                put("titleAr", w.titleAr)
                put("subtitleAr", w.subtitleAr)
                put("focusLabelAr", w.focusLabelAr)
                put("targetMuscleIds", JSONArray(w.targetMuscleIds))
                put("estimatedMinutes", w.estimatedMinutes)
                put("dateKey", w.dateKey)
                put("isOnDemand", w.isOnDemand)
                put("items", JSONArray().apply {
                    w.items.forEach { itObj ->
                        put(JSONObject().apply {
                            put("exerciseId", itObj.exerciseId)
                            put("sets", itObj.sets)
                            put("targetValue", itObj.targetValue)
                            put("restSeconds", itObj.restSeconds)
                            put("tempo", itObj.tempo.name)
                            put("substitutedForInjury", itObj.substitutedForInjury)
                            put("originalExerciseName", itObj.originalExerciseName ?: "")
                        })
                    }
                })
            })
        }
        put("favorites", JSONArray(s.favorites.toList()))
        put("history", JSONArray().apply {
            s.history.take(120).forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id)
                    put("titleAr", h.titleAr)
                    put("dateKey", h.dateKey)
                    put("durationMinutes", h.durationMinutes)
                    put("totalSets", h.totalSets)
                    put("totalRepsOrSeconds", h.totalRepsOrSeconds)
                    put("muscleIds", JSONArray(h.muscleIds))
                    put("rpe", h.rpe.name)
                })
            }
        })
        put("prs", JSONArray().apply {
            s.prs.forEach { p ->
                put(JSONObject().apply {
                    put("key", p.key)
                    put("labelAr", p.labelAr)
                    put("valueText", p.valueText)
                    put("bestNumeric", p.bestNumeric)
                    put("dateKey", p.dateKey)
                })
            }
        })
        put("muscleRecovery", JSONObject().apply {
            s.muscleRecovery.forEach { (id, m) ->
                put(id, JSONObject().apply {
                    put("muscleNameAr", m.muscleNameAr)
                    put("recoveryPercent", m.recoveryPercent)
                    put("weeklyVolumeReps", m.weeklyVolumeReps)
                    put("lastTrainedDateKey", m.lastTrainedDateKey)
                })
            }
        })
        put("customTracks", JSONArray().apply {
            s.customTracks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("filePath", t.filePath)
                    put("durationSec", t.durationSec)
                })
            }
        })
    }

    private fun decode(root: JSONObject): ContiplineSnapshot {
        val pObj = root.optJSONObject("profile") ?: JSONObject()
        val calObj = pObj.optJSONObject("calibration") ?: JSONObject()
        val focusSet = pObj.optJSONArray("focusAreas")?.let { arr ->
            (0 until arr.length()).mapNotNull { enumOrNull<FocusArea>(arr.optString(it)) }.toSet()
        }.orEmpty().ifEmpty { setOf(FocusArea.CHEST, FocusArea.CORE, FocusArea.LEGS) }
        val injurySet = pObj.optJSONArray("injuries")?.let { arr ->
            (0 until arr.length()).mapNotNull { enumOrNull<InjuryArea>(arr.optString(it)) }.toSet()
        }.orEmpty().ifEmpty { setOf(InjuryArea.NONE) }

        val profile = UserProfile(
            name = pObj.optString("name", ""),
            gender = enumOrDefault(pObj.optString("gender"), Gender.MALE),
            age = pObj.optInt("age", 25),
            heightCm = pObj.optDouble("heightCm", 175.0).toFloat(),
            weightKg = pObj.optDouble("weightKg", 72.0).toFloat(),
            primaryGoal = enumOrDefault(pObj.optString("primaryGoal"), TrainingGoal.MUSCLE_GAIN),
            fitnessLevel = enumOrDefault(pObj.optString("fitnessLevel"), FitnessLevel.BEGINNER),
            calibration = StrengthCalibration(
                maxPushUps = calObj.optInt("maxPushUps", 8),
                maxSquats = calObj.optInt("maxSquats", 15),
                maxCrunches = calObj.optInt("maxCrunches", 12),
                maxPlankSeconds = calObj.optInt("maxPlankSeconds", 30),
            ),
            focusAreas = focusSet,
            trainingDaysPerWeek = pObj.optInt("trainingDaysPerWeek", 4),
            sessionDurationMin = pObj.optInt("sessionDurationMin", 20),
            preferredWorkoutTime = pObj.optString("preferredWorkoutTime", "18:00"),
            injuries = injurySet,
            authMode = enumOrDefault(pObj.optString("authMode"), AuthMode.NONE),
            email = pObj.optString("email", ""),
            onboardingCompleted = pObj.optBoolean("onboardingCompleted", false),
        )

        val pr = root.optJSONObject("prefs") ?: JSONObject()
        val prefs = AppPreferences(
            themeMode = enumOrDefault(pr.optString("themeMode"), AppThemeMode.DARK_MATTE),
            graphicsQuality = enumOrDefault(pr.optString("graphicsQuality"), GraphicsQuality.BALANCED),
            defaultRestSeconds = pr.optInt("defaultRestSeconds", 45),
            autoAdvanceSets = pr.optBoolean("autoAdvanceSets", true),
            showMuscleTensionOverlay = pr.optBoolean("showMuscleTensionOverlay", true),
            defaultCameraAngle = enumOrDefault(pr.optString("defaultCameraAngle"), CameraPreset.THREE_QUARTER),
            defaultTempo = enumOrDefault(pr.optString("defaultTempo"), TempoPreset.NORMAL),
            soundSfxEnabled = pr.optBoolean("soundSfxEnabled", true),
            tempoMetronomeEnabled = pr.optBoolean("tempoMetronomeEnabled", false),
            hapticsEnabled = pr.optBoolean("hapticsEnabled", true),
            musicVolume = pr.optDouble("musicVolume", 0.55).toFloat(),
            isMuted = pr.optBoolean("isMuted", false),
            workoutReminderEnabled = pr.optBoolean("workoutReminderEnabled", true),
            reminderTime = pr.optString("reminderTime", "18:00"),
        )

        val pg = root.optJSONObject("progress") ?: JSONObject()
        val progress = AppProgressState(
            currentStreakDays = pg.optInt("currentStreakDays", 0),
            longestStreakDays = pg.optInt("longestStreakDays", 0),
            totalXp = pg.optInt("totalXp", 0),
            lastWorkoutDateKey = pg.optString("lastWorkoutDateKey", ""),
            progressiveMultiplier = pg.optDouble("progressiveMultiplier", 1.0).toFloat().coerceIn(0.6f, 2.5f),
            dayRotationIndex = pg.optInt("dayRotationIndex", 0),
        )

        val todayWorkout = root.optJSONObject("todayWorkout")?.let { w ->
            val itemsArr = w.optJSONArray("items") ?: JSONArray()
            val items = (0 until itemsArr.length()).map { i ->
                val obj = itemsArr.getJSONObject(i)
                GeneratedExerciseItem(
                    exerciseId = obj.optString("exerciseId"),
                    sets = obj.optInt("sets", 3),
                    targetValue = obj.optInt("targetValue", 10),
                    restSeconds = obj.optInt("restSeconds", 45),
                    tempo = enumOrDefault(obj.optString("tempo"), TempoPreset.NORMAL),
                    substitutedForInjury = obj.optBoolean("substitutedForInjury", false),
                    originalExerciseName = obj.optString("originalExerciseName").takeIf { it.isNotBlank() },
                )
            }
            val musclesArr = w.optJSONArray("targetMuscleIds") ?: JSONArray()
            GeneratedWorkoutSession(
                id = w.optString("id"),
                titleAr = w.optString("titleAr"),
                subtitleAr = w.optString("subtitleAr"),
                focusLabelAr = w.optString("focusLabelAr"),
                targetMuscleIds = (0 until musclesArr.length()).map { musclesArr.optString(it) },
                estimatedMinutes = w.optInt("estimatedMinutes", 20),
                dateKey = w.optString("dateKey"),
                items = items,
                isOnDemand = w.optBoolean("isOnDemand", false),
            )
        }

        val favorites = root.optJSONArray("favorites")?.let { arr ->
            (0 until arr.length()).map { arr.optString(it) }.toSet()
        }.orEmpty()

        val historyArr = root.optJSONArray("history") ?: JSONArray()
        val history = (0 until historyArr.length()).map { i ->
            val h = historyArr.getJSONObject(i)
            val mArr = h.optJSONArray("muscleIds") ?: JSONArray()
            CompletedWorkoutRecord(
                id = h.optString("id"),
                titleAr = h.optString("titleAr"),
                dateKey = h.optString("dateKey"),
                durationMinutes = h.optInt("durationMinutes", 0),
                totalSets = h.optInt("totalSets", 0),
                totalRepsOrSeconds = h.optInt("totalRepsOrSeconds", 0),
                muscleIds = (0 until mArr.length()).map { mArr.optString(it) },
                rpe = enumOrDefault(h.optString("rpe"), RpeRating.MODERATE),
            )
        }

        val prsArr = root.optJSONArray("prs") ?: JSONArray()
        val prs = (0 until prsArr.length()).map { i ->
            val p = prsArr.getJSONObject(i)
            PersonalRecord(
                key = p.optString("key"),
                labelAr = p.optString("labelAr"),
                valueText = p.optString("valueText"),
                bestNumeric = p.optInt("bestNumeric", 0),
                dateKey = p.optString("dateKey"),
            )
        }

        val recoveryObj = root.optJSONObject("muscleRecovery")
        val recovery = if (recoveryObj != null) {
            val map = mutableMapOf<String, MuscleRecoveryState>()
            val keys = recoveryObj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val m = recoveryObj.getJSONObject(id)
                map[id] = MuscleRecoveryState(
                    muscleId = id,
                    muscleNameAr = m.optString("muscleNameAr", WorkoutGenerator.muscleNameAr(id)),
                    recoveryPercent = m.optInt("recoveryPercent", 100),
                    weeklyVolumeReps = m.optInt("weeklyVolumeReps", 0),
                    lastTrainedDateKey = m.optString("lastTrainedDateKey", ""),
                )
            }
            WorkoutGenerator.initialRecoveryMap() + map
        } else WorkoutGenerator.initialRecoveryMap()

        val tracksArr = root.optJSONArray("customTracks") ?: JSONArray()
        val tracks = (0 until tracksArr.length()).map { i ->
            val t = tracksArr.getJSONObject(i)
            CustomMusicTrack(
                id = t.optString("id"),
                title = t.optString("title"),
                filePath = t.optString("filePath"),
                durationSec = t.optInt("durationSec", 0),
            )
        }

        return ContiplineSnapshot(
            profile = profile,
            prefs = prefs,
            progress = progress,
            todayWorkout = todayWorkout,
            favorites = favorites,
            history = history,
            prs = prs,
            muscleRecovery = recovery,
            customTracks = tracks,
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String, default: T): T =
        enumOrNull<T>(value) ?: default

    private inline fun <reified T : Enum<T>> enumOrNull(value: String): T? =
        runCatching { enumValueOf<T>(value) }.getOrNull()
}

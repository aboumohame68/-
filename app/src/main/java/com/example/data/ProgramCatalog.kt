package com.example.data

import com.example.model.DayType
import com.example.model.NutritionTargets
import com.example.model.ProgramDay
import com.example.model.TrainingGoal
import com.example.model.TrainingProgram
import com.example.model.UserProfile
import kotlin.math.roundToInt

/**
 * Generates structured 30 / 60 / 90-day discipline programs with mandatory rest days,
 * active recovery mobility days, and scheduled deload weeks so muscle groups are never
 * blindly overtrained back-to-back.
 */
object ProgramCatalog {

    fun buildProgram(lengthDays: Int): TrainingProgram {
        val clampedLen = when (lengthDays) {
            60 -> 60
            90 -> 90
            else -> 30
        }
        val days = (1..clampedLen).map { day ->
            val weekIndex = (day - 1) / 7
            val isDeloadWeek = weekIndex == 3 || weekIndex == 7 || weekIndex == 11
            when (day % 7) {
                1 -> ProgramDay(
                    dayNumber = day,
                    titleEn = if (isDeloadWeek) "Deload Push Control" else "Push • Chest & Shoulders",
                    titleAr = if (isDeloadWeek) "تخفيف حمل • دفع وتحكم" else "يوم الدفع • صدر وأكتاف",
                    dayType = if (isDeloadWeek) DayType.DELOAD else DayType.TRAINING,
                    focusMuscleIds = listOf("chest", "shoulders", "arms"),
                    exerciseIds = listOf("bench_press", "incline_db_press", "overhead_press", "lateral_raise", "rope_pushdown"),
                    commandEn = if (isDeloadWeek) "Reduce load 25% today. Perfect every rep." else "Command the eccentric. Drive crisp lockouts with zero ego.",
                    commandAr = if (isDeloadWeek) "خفّض الوزن 25% اليوم. أتقن كل تكرار." else "تحكّم بالنزول وأتمّ كل مجموعة بلا تسرّع.",
                )
                2 -> ProgramDay(
                    dayNumber = day,
                    titleEn = if (isDeloadWeek) "Deload Pull Control" else "Pull • Back & Arms",
                    titleAr = if (isDeloadWeek) "تخفيف حمل • سحب وتحكم" else "يوم السحب • ظهر وذراعين",
                    dayType = if (isDeloadWeek) DayType.DELOAD else DayType.TRAINING,
                    focusMuscleIds = listOf("back", "arms"),
                    exerciseIds = listOf("barbell_row", "pull_up", "lat_pulldown", "face_pull", "barbell_curl"),
                    commandEn = "Pull with your elbows, hold the peak squeeze for a full count.",
                    commandAr = "اسحب بالمرفقين وثبّت الانقباض ثانية كاملة.",
                )
                3 -> ProgramDay(
                    dayNumber = day,
                    titleEn = if (isDeloadWeek) "Deload Lower Precision" else "Lower Iron • Quads & Glutes",
                    titleAr = if (isDeloadWeek) "تخفيف حمل • أرجل بدقة" else "الحديد السفلي • أرجل وأرداف",
                    dayType = if (isDeloadWeek) DayType.DELOAD else DayType.TRAINING,
                    focusMuscleIds = listOf("quads", "glutes", "hamstrings", "calves"),
                    exerciseIds = listOf("barbell_squat", "rdl", "walking_lunge", "leg_curl", "standing_calf_raise"),
                    commandEn = "Legs forge character. Hit full depth on every squat set.",
                    commandAr = "الأرجل تصنع الصلابة. التزم بالعمق الكامل في كل مجموعة.",
                )
                4 -> ProgramDay(
                    dayNumber = day,
                    titleEn = "Active Recovery & Mobility",
                    titleAr = "استشفاء نشط ومرونة",
                    dayType = DayType.ACTIVE_RECOVERY,
                    focusMuscleIds = listOf("back", "glutes", "hamstrings"),
                    exerciseIds = listOf("world_greatest_stretch", "thoracic_opener", "hip_90_90", "band_pull_apart"),
                    commandEn = "No heavy iron today. Restore joints, walk 30 min, hydrate aggressively.",
                    commandAr = "لا أوزان ثقيلة اليوم. أعد مرونة المفاصل وامشِ 30 دقيقة واشرب ماءً كافياً.",
                )
                5 -> ProgramDay(
                    dayNumber = day,
                    titleEn = "Conditioning • Core & Grip",
                    titleAr = "لياقة عالية • بطن وقبضة",
                    dayType = DayType.TRAINING,
                    focusMuscleIds = listOf("core", "arms", "glutes"),
                    exerciseIds = listOf("kb_swing", "burpee", "plank", "farmer_carry", "mountain_climber"),
                    commandEn = "Keep breathing sharp. Dominate the rest clock.",
                    commandAr = "حافظ على نفسك حاداً وسيطر على ساعة الراحة.",
                )
                6 -> ProgramDay(
                    dayNumber = day,
                    titleEn = "Upper Hypertrophy & Pump",
                    titleAr = "تضخيم علوي وتركيز",
                    dayType = DayType.TRAINING,
                    focusMuscleIds = listOf("chest", "back", "shoulders", "arms"),
                    exerciseIds = listOf("db_bench_press", "seated_cable_row", "cable_fly", "cable_lateral_raise", "hammer_curl"),
                    commandEn = "Focus on mind-to-muscle tension. Chase the clean pump.",
                    commandAr = "ركّز على الاتصال العصبي بين الدماغ والعضلة.",
                )
                else -> ProgramDay(
                    dayNumber = day,
                    titleEn = "Mandatory Full Rest Day",
                    titleAr = "يوم راحة كامل إلزامي",
                    dayType = DayType.REST,
                    focusMuscleIds = emptyList(),
                    exerciseIds = emptyList(),
                    commandEn = "Muscle grows while you recover. Hit your protein, sleep 8 hours, prepare for tomorrow.",
                    commandAr = "العضلات تنمو أثناء الراحة. حقّق هدف البروتين ونم 8 ساعات استعداداً للغد.",
                )
            }
        }
        return TrainingProgram(
            id = "contipline_${clampedLen}d",
            lengthDays = clampedLen,
            nameEn = "Contipline $clampedLen-Day Iron Discipline",
            nameAr = "برنامج Contipline — $clampedLen يوماً من الانضباط",
            splitLabel = "Upper/Lower • Conditioning • Recovery",
            days = days,
        )
    }

    /** Auto-calculates daily calories and macro targets from onboarding biometrics. */
    fun calculateNutritionTargets(profile: UserProfile): NutritionTargets {
        val base = if (profile.gender == com.example.model.Gender.MALE) {
            10f * profile.weightKg + 6.25f * profile.heightCm - 5f * profile.age + 5f
        } else {
            10f * profile.weightKg + 6.25f * profile.heightCm - 5f * profile.age - 161f
        }
        val activityMult = when (profile.trainingDaysPerWeek) {
            in 0..2 -> 1.35f
            3, 4 -> 1.52f
            5 -> 1.65f
            else -> 1.75f
        }
        val calories = (base * activityMult + profile.primaryGoal.calorieOffset).roundToInt().coerceIn(1350, 4200)
        val proteinG = (profile.weightKg * if (profile.primaryGoal == TrainingGoal.FAT_LOSS) 2.1f else 1.9f).roundToInt().coerceAtLeast(80)
        val fatsG = ((calories * 0.25f) / 9f).roundToInt().coerceAtLeast(45)
        val carbsG = ((calories - proteinG * 4 - fatsG * 9) / 4f).roundToInt().coerceAtLeast(90)
        val waterCups = (profile.weightKg / 7.5f).roundToInt().coerceIn(8, 16)
        return NutritionTargets(
            calories = calories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatsG = fatsG,
            waterGoalCups = waterCups,
        )
    }
}

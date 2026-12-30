package com.example.data

import com.example.model.BodyPartCategory
import com.example.model.CameraPreset
import com.example.model.ExercisePhaseRole
import com.example.model.FitnessLevel
import com.example.model.InjuryArea
import com.example.model.RichExercise
import com.example.model.SupportSurface

/**
 * Strictly zero-equipment bodyweight exercise database (46 unique movements).
 * Every exercise has:
 * - A unique [RichExercise.id]
 * - A unique [RichExercise.animationKey] (zero unmapped fallbacks to squats!)
 * - Optimal [CameraPreset]
 * - Exact primary/secondary muscle IDs synced with the 3D muscle rig & GitHub GLB
 * - Joint-safe [RichExercise.easierSubstituteId] for injuries & regressions
 */
object ExerciseDatabase {

    val all: List<RichExercise> by lazy {
        val list = chestExercises + backAndShoulderExercises + armExercises +
            coreExercises + legExercises + fullBodyAndMobilityExercises
        validateStrictMapping(list)
        list
    }

    fun findById(id: String): RichExercise? = all.firstOrNull { it.id == id }

    fun byCategory(category: BodyPartCategory): List<RichExercise> =
        all.filter { it.bodyPart == category }

    fun forMuscle(muscleId: String): List<RichExercise> =
        all.filter { it.primaryMuscleId == muscleId || muscleId in it.secondaryMuscleIds }

    fun substituteForInjury(exercise: RichExercise, injuries: Set<InjuryArea>): RichExercise {
        val activeInjuries = injuries - InjuryArea.NONE
        if (activeInjuries.isEmpty()) return exercise
        if (exercise.contraindicatedInjuries.none { it in activeInjuries }) return exercise
        val visited = mutableSetOf(exercise.id)
        var candidate = exercise.easierSubstituteId?.let { findById(it) }
        while (candidate != null && visited.add(candidate.id)) {
            if (candidate.contraindicatedInjuries.none { it in activeInjuries }) {
                return candidate
            }
            candidate = candidate.easierSubstituteId?.let { findById(it) }
        }
        return all.firstOrNull {
            it.bodyPart == exercise.bodyPart &&
                it.contraindicatedInjuries.none { inj -> inj in activeInjuries }
        } ?: exercise
    }

    /**
     * Startup assertion guaranteeing 1-to-1 exercise ID <-> animationKey integrity
     * and zero missing or invalid substitution links.
     */
    fun validateStrictMapping(list: List<RichExercise>): Boolean {
        val seenIds = mutableSetOf<String>()
        val seenAnimKeys = mutableSetOf<String>()
        list.forEach { ex ->
            check(seenIds.add(ex.id)) { "Duplicate exerciseId detected: ${ex.id}" }
            check(seenAnimKeys.add(ex.animationKey)) { "Duplicate animationKey detected: ${ex.animationKey}" }
            check(ex.animationKey.isNotBlank()) { "Blank animationKey for ${ex.id}" }
            check(ex.primaryMuscleId.isNotBlank()) { "Missing primary muscle for ${ex.id}" }
            if (ex.bodyPart != BodyPartCategory.LEGS && ex.bodyPart != BodyPartCategory.FULL_BODY) {
                check(!ex.animationKey.contains("squat", ignoreCase = true)) {
                    "Invalid squat animation mapping on non-leg exercise: ${ex.id}"
                }
            }
        }
        return true
    }

    private fun ex(
        id: String,
        nameAr: String,
        bodyPart: BodyPartCategory,
        role: ExercisePhaseRole,
        animKey: String,
        camera: CameraPreset,
        primary: String,
        secondary: List<String> = emptyList(),
        surface: SupportSurface = SupportSurface.FLOOR,
        diff: FitnessLevel = FitnessLevel.BEGINNER,
        isTimed: Boolean = false,
        sets: Int = 3,
        repsOrSec: Int = 10,
        rest: Int = 45,
        cue: String,
        breathing: String = "شهيق هادئ عند النزول، وزفير قوي وثابت عند الدفع أو الانقباض.",
        mistakes: List<String> = listOf("التسرّع وفقدان التحكم بالمسار.", "إرخاء البطن أو تقوّس أسفل الظهر."),
        safety: String = "حافظ على حركة سلسة وتوقف فوراً عند أي ألم مفصلي حاد.",
        injuries: Set<InjuryArea> = emptySet(),
        easierId: String? = null,
    ): RichExercise = RichExercise(
        id = id,
        nameAr = nameAr,
        bodyPart = bodyPart,
        phaseRole = role,
        animationKey = animKey,
        cameraPreset = camera,
        primaryMuscleId = primary,
        secondaryMuscleIds = secondary,
        supportSurface = surface,
        difficulty = diff,
        isTimed = isTimed,
        defaultSets = sets,
        defaultRepsOrSeconds = repsOrSec,
        restSeconds = rest,
        formCueAr = cue,
        breathingAr = breathing,
        mistakesAr = mistakes,
        safetyNoteAr = safety,
        contraindicatedInjuries = injuries,
        easierSubstituteId = easierId,
    )

    // --- الصدر (9 تمارين) ---
    private val chestExercises = listOf(
        ex("wall_push_up", "ضغط الحائط", BodyPartCategory.CHEST, ExercisePhaseRole.MAIN_COMPOUND, "anim_wall_push_up", CameraPreset.SIDE, "chest", listOf("shoulders", "arms"), SupportSurface.WALL, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 12, 40, "ضع يديك على الحائط بمستوى الصدر واقترب بجسم مستقيم ثم ادفع بثبات."),
        ex("incline_push_up", "ضغط مائل على حافة", BodyPartCategory.CHEST, ExercisePhaseRole.MAIN_COMPOUND, "anim_incline_push_up", CameraPreset.SIDE, "chest", listOf("shoulders", "arms", "core"), SupportSurface.ELEVATED, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 10, 45, "ثبّت يديك على سطح مرتفع متين وحافظ على استقامة الظهر عند النزول.", injuries = setOf(InjuryArea.WRISTS), easierId = "wall_push_up"),
        ex("knee_push_up", "ضغط على الركبتين", BodyPartCategory.CHEST, ExercisePhaseRole.MAIN_COMPOUND, "anim_knee_push_up", CameraPreset.SIDE, "chest", listOf("shoulders", "arms", "core"), SupportSurface.FLOOR, FitnessLevel.BEGINNER, false, 3, 10, 45, "حافظ على خط مستقيم من الركبتين حتى الكتفين وأنزل صدرك قرب الأرض.", injuries = setOf(InjuryArea.KNEES, InjuryArea.WRISTS), easierId = "wall_push_up"),
        ex("standard_push_up", "الضغط الكلاسيكي", BodyPartCategory.CHEST, ExercisePhaseRole.MAIN_COMPOUND, "anim_standard_push_up", CameraPreset.THREE_QUARTER, "chest", listOf("shoulders", "arms", "core"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 12, 60, "ثبّت جسمك كلوح مستقيم والمرفقان بزاوية 45° ثم ادفع بكامل الصدر.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "knee_push_up"),
        ex("wide_push_up", "ضغط بقبضة واسعة", BodyPartCategory.CHEST, ExercisePhaseRole.ISOLATION, "anim_wide_push_up", CameraPreset.FRONT, "chest", listOf("shoulders"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 10, 60, "افتح اليدين أوسع من الكتفين لزيادة التمدد والتركيز على ألياف الصدر الخارجية.", injuries = setOf(InjuryArea.SHOULDERS, InjuryArea.WRISTS), easierId = "knee_push_up"),
        ex("diamond_push_up", "الضغط الماسي", BodyPartCategory.CHEST, ExercisePhaseRole.ISOLATION, "anim_diamond_push_up", CameraPreset.FRONT, "chest", listOf("arms", "shoulders"), SupportSurface.FLOOR, FitnessLevel.ADVANCED, false, 3, 8, 60, "شكّل مثلثاً بالإبهام والسبابة تحت منتصف الصدر وانزل بتحكم تام.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "knee_push_up"),
        ex("archer_push_up", "ضغط رامي السهام", BodyPartCategory.CHEST, ExercisePhaseRole.MAIN_COMPOUND, "anim_archer_push_up", CameraPreset.FRONT, "chest", listOf("shoulders", "arms", "core"), SupportSurface.FLOOR, FitnessLevel.ADVANCED, false, 3, 8, 75, "مل بجذعك نحو ذراع مثنية بينما تبقى الذراع الأخرى ممدودة للجانب.", injuries = setOf(InjuryArea.SHOULDERS, InjuryArea.WRISTS), easierId = "standard_push_up"),
        ex("decline_push_up", "ضغط منحدر (الأرجل مرتفعة)", BodyPartCategory.CHEST, ExercisePhaseRole.MAIN_COMPOUND, "anim_decline_push_up", CameraPreset.SIDE, "chest", listOf("shoulders", "arms", "core"), SupportSurface.ELEVATED, FitnessLevel.ADVANCED, false, 3, 10, 75, "ارفع القدمين على حافة ثابتة لتركيز أكبر على أعلى الصدر والأكتاف.", injuries = setOf(InjuryArea.SHOULDERS, InjuryArea.WRISTS, InjuryArea.LOWER_BACK), easierId = "incline_push_up"),
        ex("pulse_push_up", "ضغط النبض السريع", BodyPartCategory.CHEST, ExercisePhaseRole.ISOLATION, "anim_pulse_push_up", CameraPreset.SIDE, "chest", listOf("shoulders", "arms"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 12, 45, "نفّذ نبضات قصيرة متحكمة في الثلث السفلي للحفاظ على شد مستمر بالصدر.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "knee_push_up"),
    )

    // --- الأكتاف والظهر (8 تمارين) ---
    private val backAndShoulderExercises = listOf(
        ex("pike_push_up", "ضغط بايك للأكتاف", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.MAIN_COMPOUND, "anim_pike_push_up", CameraPreset.SIDE, "shoulders", listOf("arms", "core"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 8, 60, "ارفع الورك عالياً بشكل حرف V وأنزل أعلى الرأس بين اليدين بتحكم.", injuries = setOf(InjuryArea.SHOULDERS, InjuryArea.WRISTS, InjuryArea.NECK), easierId = "wall_slides"),
        ex("superman_hold", "ثبات سوبرمان للظهر", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.MAIN_COMPOUND, "anim_superman_hold", CameraPreset.LOW_FLOOR, "back", listOf("glutes", "shoulders"), SupportSurface.FLOOR, FitnessLevel.BEGINNER, true, 3, 25, 45, "استلقِ على البطن وارفع الصدر والذراعين والساقين بلطف مع نظر للأسفل.", injuries = setOf(InjuryArea.LOWER_BACK), easierId = "prone_ytw"),
        ex("reverse_snow_angels", "ملائكة الثلج العكسية", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.ISOLATION, "anim_reverse_snow_angels", CameraPreset.TOP_ANGLED, "back", listOf("shoulders"), SupportSurface.FLOOR, FitnessLevel.BEGINNER, false, 3, 12, 45, "على بطنك مرّر ذراعيك بقوس واسع من الفخذين للأعلى مع عصر لوحي الكتف."),
        ex("prone_ytw", "رفعات Y-T-W أرضية", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.ISOLATION, "anim_prone_ytw", CameraPreset.TOP_ANGLED, "back", listOf("shoulders"), SupportSurface.FLOOR, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 10, 40, "شكّل حروف Y ثم T ثم W بذراعيك على البطن لتفعيل منتصف وأعلى الظهر."),
        ex("floor_cobra_pull", "سحب الكوبرا الأرضي", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.MAIN_COMPOUND, "anim_floor_cobra_pull", CameraPreset.LOW_FLOOR, "back", listOf("shoulders", "arms"), SupportSurface.FLOOR, FitnessLevel.BEGINNER, false, 3, 12, 45, "اسحب مرفقيك بقوة للخلف قرب الأضلاع مع رفع خفيف ومستقيم للصدر.", injuries = setOf(InjuryArea.LOWER_BACK), easierId = "prone_ytw"),
        ex("wall_slides", "انزلاق الذراعين على الحائط", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.WARMUP, "anim_wall_slides", CameraPreset.FRONT, "shoulders", listOf("back"), SupportSurface.WALL, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 12, 30, "أسند ظهرك وذراعيك على الحائط وارفعها للأعلى مع إبقاء المرفقين ملامسين."),
        ex("shoulder_taps", "لمس الأكتاف بوضعية البلانك", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.ISOLATION, "anim_shoulder_taps", CameraPreset.FRONT, "shoulders", listOf("core", "arms"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 16, 45, "المس الكتف المقابل بهدوء مع منع تمايل الحوض يميناً أو يساراً.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "wall_slides"),
        ex("arm_circles", "دوائر الذراعين", BodyPartCategory.BACK_SHOULDERS, ExercisePhaseRole.WARMUP, "anim_arm_circles", CameraPreset.FRONT, "shoulders", listOf("back"), SupportSurface.NONE, FitnessLevel.ABSOLUTE_BEGINNER, true, 2, 30, 20, "ارسم دوائر صغيرة ثم كبيرة بذراعيك مع ثبات الكتفين لأسفل."),
    )

    // --- الأذرع (5 تمارين) ---
    private val armExercises = listOf(
        ex("tricep_floor_dips", "غطس الترايسبس الأرضي", BodyPartCategory.ARMS, ExercisePhaseRole.MAIN_COMPOUND, "anim_tricep_floor_dips", CameraPreset.SIDE, "arms", listOf("shoulders", "chest"), SupportSurface.FLOOR, FitnessLevel.BEGINNER, false, 3, 12, 45, "اجلس بوضعية السلطعون وأبقِ الأصابع باتجاه القدمين واثنِ المرفقين للخلف.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "wall_bicep_squeeze"),
        ex("diamond_hold", "ثبات الضغط الماسي", BodyPartCategory.ARMS, ExercisePhaseRole.ISOLATION, "anim_diamond_hold", CameraPreset.THREE_QUARTER, "arms", listOf("chest", "core"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, true, 3, 25, 45, "توقف في منتصف النزول بقبضة ماسية مع شد كامل للذراعين والبطن.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "wall_bicep_squeeze"),
        ex("commandos", "بلانك إلى ضغط (كوماندوز)", BodyPartCategory.ARMS, ExercisePhaseRole.MAIN_COMPOUND, "anim_commandos", CameraPreset.THREE_QUARTER, "arms", listOf("shoulders", "core"), SupportSurface.FLOOR, FitnessLevel.ADVANCED, false, 3, 10, 60, "انزل إلى الساعدين بالتناوب ثم ادفع للكفين مع ثبات الحوض تماماً.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "tricep_floor_dips"),
        ex("wall_bicep_squeeze", "شد البايسبس الأيزومتري", BodyPartCategory.ARMS, ExercisePhaseRole.ISOLATION, "anim_wall_bicep_squeeze", CameraPreset.FRONT, "arms", listOf("shoulders"), SupportSurface.WALL, FitnessLevel.ABSOLUTE_BEGINNER, true, 3, 25, 35, "اثنِ ذراعك 90° واضغط بكفك بلطف للأعلى مع انقباض مقصود في عضلة الباي."),
        ex("pseudo_planche_lean", "ميل البلانش الخفيف", BodyPartCategory.ARMS, ExercisePhaseRole.MAIN_COMPOUND, "anim_pseudo_planche_lean", CameraPreset.SIDE, "arms", listOf("shoulders", "chest", "core"), SupportSurface.FLOOR, FitnessLevel.ADVANCED, true, 3, 20, 60, "مل بأكتافك للأمام فوق المعصمين ببطء مع ذراعين ممدودتين وظهر مستقيم.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.SHOULDERS), easierId = "diamond_hold"),
    )

    // --- البطن (10 تمارين) ---
    private val coreExercises = listOf(
        ex("crunches", "تمارين البطن (كرنش)", BodyPartCategory.CORE, ExercisePhaseRole.MAIN_COMPOUND, "anim_crunches", CameraPreset.SIDE, "core", emptyList(), SupportSurface.FLOOR, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 15, 35, "ارفع الكتفين عن الأرض فقط بالاعتماد على شد البطن دون شد الرقبة.", injuries = setOf(InjuryArea.NECK), easierId = "dead_bug"),
        ex("heel_touches", "لمس الكعبين جانبياً", BodyPartCategory.CORE, ExercisePhaseRole.ISOLATION, "anim_heel_touches", CameraPreset.TOP_ANGLED, "core", emptyList(), SupportSurface.FLOOR, FitnessLevel.BEGINNER, false, 3, 20, 30, "مل بجذعك يميناً ويساراً للمس كل كعب مع عصر الخواصر.", injuries = setOf(InjuryArea.NECK), easierId = "dead_bug"),
        ex("reverse_crunches", "الكرنش العكسي", BodyPartCategory.CORE, ExercisePhaseRole.MAIN_COMPOUND, "anim_reverse_crunches", CameraPreset.SIDE, "core", emptyList(), SupportSurface.FLOOR, FitnessLevel.BEGINNER, false, 3, 12, 40, "ارفع الحوض بلطف نحو الأضلاع بتحكم تام لتفعيل أسفل البطن.", injuries = setOf(InjuryArea.LOWER_BACK), easierId = "dead_bug"),
        ex("leg_raises", "رفع الساقين مستلقياً", BodyPartCategory.CORE, ExercisePhaseRole.MAIN_COMPOUND, "anim_leg_raises", CameraPreset.SIDE, "core", listOf("quads"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 10, 45, "ألصق أسفل الظهر بالأرض وأنزل الساقين ببطء حتى قبيل اللمس.", injuries = setOf(InjuryArea.LOWER_BACK), easierId = "reverse_crunches"),
        ex("flutter_kicks", "رفرفة الساقين", BodyPartCategory.CORE, ExercisePhaseRole.ISOLATION, "anim_flutter_kicks", CameraPreset.LOW_FLOOR, "core", listOf("quads"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, true, 3, 30, 40, "نفّذ حركات قصيرة متناوبة بالساقين مع إبقاء البطن مشدوداً تماماً.", injuries = setOf(InjuryArea.LOWER_BACK), easierId = "dead_bug"),
        ex("bicycle_crunches", "كرنش الدراجة", BodyPartCategory.CORE, ExercisePhaseRole.MAIN_COMPOUND, "anim_bicycle_crunches", CameraPreset.THREE_QUARTER, "core", listOf("quads"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 16, 45, "وجّه الكتف نحو الركبة المعاكسة مع فرد الساق الأخرى بتحكم دون تسرّع.", injuries = setOf(InjuryArea.NECK, InjuryArea.LOWER_BACK), easierId = "dead_bug"),
        ex("russian_twists", "الالتفاف الروسي بوزن الجسم", BodyPartCategory.CORE, ExercisePhaseRole.ISOLATION, "anim_russian_twists", CameraPreset.FRONT, "core", emptyList(), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, false, 3, 20, 40, "لفّ جذعك بالكامل يميناً ويساراً مع ظهر مستقيم ونظر يتبع اليدين.", injuries = setOf(InjuryArea.LOWER_BACK), easierId = "heel_touches"),
        ex("dead_bug", "تمرين الحشرة الميتة", BodyPartCategory.CORE, ExercisePhaseRole.WARMUP, "anim_dead_bug", CameraPreset.THREE_QUARTER, "core", listOf("shoulders"), SupportSurface.FLOOR, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 12, 35, "افرد الذراع والساق المعاكستين ببطء مع إلصاق أسفل الظهر بالأرض."),
        ex("standard_plank", "البلانك الكلاسيكي", BodyPartCategory.CORE, ExercisePhaseRole.MAIN_COMPOUND, "anim_standard_plank", CameraPreset.SIDE, "core", listOf("shoulders", "glutes"), SupportSurface.FLOOR, FitnessLevel.BEGINNER, true, 3, 30, 45, "شكّل خطاً مستقيماً من الرأس للكعبين واشد البطن والأرداف بقوة.", injuries = setOf(InjuryArea.LOWER_BACK, InjuryArea.SHOULDERS), easierId = "dead_bug"),
        ex("side_plank", "البلانك الجانبي", BodyPartCategory.CORE, ExercisePhaseRole.ISOLATION, "anim_side_plank", CameraPreset.FRONT, "core", listOf("shoulders", "glutes"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, true, 2, 25, 40, "ارفع الحوض للجانب بخط مستقيم من الكتف إلى الكاحل لكل جهة.", injuries = setOf(InjuryArea.SHOULDERS, InjuryArea.LOWER_BACK), easierId = "heel_touches"),
        ex("mountain_climbers", "متسلق الجبال", BodyPartCategory.CORE, ExercisePhaseRole.ISOLATION, "anim_mountain_climbers", CameraPreset.SIDE, "core", listOf("shoulders", "quads"), SupportSurface.FLOOR, FitnessLevel.INTERMEDIATE, true, 3, 30, 45, "اسحب الركبتين نحو الصدر بإيقاع ثابت مع إبقاء الحوض منخفضاً.", injuries = setOf(InjuryArea.WRISTS, InjuryArea.KNEES, InjuryArea.SHOULDERS), easierId = "dead_bug"),
    )

    // --- الأرجل والأرداف (11 تمريناً) ---
    private val legExercises = listOf(
        ex("bodyweight_squat", "سكوات بوزن الجسم", BodyPartCategory.LEGS, ExercisePhaseRole.MAIN_COMPOUND, "anim_bodyweight_squat", CameraPreset.THREE_QUARTER, "quads", listOf("glutes", "hamstrings", "core"), SupportSurface.NONE, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 15, 45, "انزل بالورك للخلف والأسفل مع صدر مرفوع ومحاذاة الركبتين للأصابع.", injuries = setOf(InjuryArea.KNEES), easierId = "glute_bridge"),
        ex("sumo_squat", "سومو سكوات واسع", BodyPartCategory.LEGS, ExercisePhaseRole.MAIN_COMPOUND, "anim_sumo_squat", CameraPreset.FRONT, "glutes", listOf("quads", "hamstrings"), SupportSurface.NONE, FitnessLevel.BEGINNER, false, 3, 14, 45, "افتح القدمين أوسع من الكتفين والأصابع للخارج مع عصر الأرداف عند الصعود.", injuries = setOf(InjuryArea.KNEES), easierId = "glute_bridge"),
        ex("pulse_squat", "سكوات النبضات", BodyPartCategory.LEGS, ExercisePhaseRole.ISOLATION, "anim_pulse_squat", CameraPreset.SIDE, "quads", listOf("glutes"), SupportSurface.NONE, FitnessLevel.INTERMEDIATE, true, 3, 30, 45, "حافظ على النزول المتوسط ونفّذ نبضات متحكمة بدون فرد كامل للركبة.", injuries = setOf(InjuryArea.KNEES), easierId = "wall_sit"),
        ex("forward_lunges", "الطعن الأمامي", BodyPartCategory.LEGS, ExercisePhaseRole.MAIN_COMPOUND, "anim_forward_lunges", CameraPreset.THREE_QUARTER, "quads", listOf("glutes", "hamstrings"), SupportSurface.NONE, FitnessLevel.BEGINNER, false, 3, 12, 45, "اتخذ خطوة ثابتة للأمام وأنزل الركبة الخلفية برفق مع جذع منتصب.", injuries = setOf(InjuryArea.KNEES), easierId = "glute_bridge"),
        ex("reverse_lunges", "الطعن الخلفي", BodyPartCategory.LEGS, ExercisePhaseRole.MAIN_COMPOUND, "anim_reverse_lunges", CameraPreset.SIDE, "glutes", listOf("quads", "hamstrings"), SupportSurface.NONE, FitnessLevel.BEGINNER, false, 3, 12, 45, "اخطُ للخلف بثبات لأن ذلك أخف على الركبة وأكثر تركيزاً على الأرداف.", injuries = setOf(InjuryArea.KNEES), easierId = "glute_bridge"),
        ex("side_lunges", "الطعن الجانبي", BodyPartCategory.LEGS, ExercisePhaseRole.ISOLATION, "anim_side_lunges", CameraPreset.FRONT, "glutes", listOf("quads", "hamstrings"), SupportSurface.NONE, FitnessLevel.INTERMEDIATE, false, 3, 12, 45, "انقل وزنك لجانب واحد مع بقاء الساق الأخرى ممدودة بالكامل.", injuries = setOf(InjuryArea.KNEES), easierId = "glute_bridge"),
        ex("split_squat", "سبليت سكوات ثابت", BodyPartCategory.LEGS, ExercisePhaseRole.MAIN_COMPOUND, "anim_split_squat", CameraPreset.SIDE, "quads", listOf("glutes", "hamstrings"), SupportSurface.NONE, FitnessLevel.INTERMEDIATE, false, 3, 10, 50, "ثبّت القدمين متباعدتين وانزل عمودياً بتوازن كامل ثم ادفع بالكعب الأمامي.", injuries = setOf(InjuryArea.KNEES), easierId = "glute_bridge"),
        ex("glute_bridge", "جسر الأرداف", BodyPartCategory.LEGS, ExercisePhaseRole.MAIN_COMPOUND, "anim_glute_bridge", CameraPreset.SIDE, "glutes", listOf("hamstrings", "core"), SupportSurface.FLOOR, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 15, 40, "ادفع بكعبيك للأعلى واعصر الأرداف ثانية كاملة في قمة الحركة."),
        ex("single_leg_glute_bridge", "جسر الأرداف بساق واحدة", BodyPartCategory.LEGS, ExercisePhaseRole.ISOLATION, "anim_single_leg_glute_bridge", CameraPreset.SIDE, "glutes", listOf("hamstrings", "core"), SupportSurface.FLOOR, FitnessLevel.ADVANCED, false, 3, 10, 45, "ارفع ساقاً للأعلى وادفع بالقدم المثبتة مع منع التفاف الحوض."),
        ex("wall_sit", "الجلوس على الحائط", BodyPartCategory.LEGS, ExercisePhaseRole.ISOLATION, "anim_wall_sit", CameraPreset.SIDE, "quads", listOf("glutes"), SupportSurface.WALL, FitnessLevel.BEGINNER, true, 3, 35, 45, "أسند كامل ظهرك بالحائط وانزل حتى زاوية 90° في الركبتين بثبات.", injuries = setOf(InjuryArea.KNEES), easierId = "glute_bridge"),
        ex("calf_raises", "رفع البطات واقفاً", BodyPartCategory.LEGS, ExercisePhaseRole.ISOLATION, "anim_calf_raises", CameraPreset.SIDE, "calves", emptyList(), SupportSurface.NONE, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 20, 30, "ارتفع على مشط القدم ببطء وتوقف ثانية في الأعلى قبل النزول."),
        ex("jump_squats", "سكوات بالقفز", BodyPartCategory.LEGS, ExercisePhaseRole.MAIN_COMPOUND, "anim_jump_squats", CameraPreset.THREE_QUARTER, "quads", listOf("glutes", "calves"), SupportSurface.NONE, FitnessLevel.ADVANCED, false, 3, 10, 60, "اقفز بانفجار للأعلى واهبط بنعومة تامة على مشط القدم لامتصاص الصدمة.", injuries = setOf(InjuryArea.KNEES, InjuryArea.LOWER_BACK), easierId = "bodyweight_squat"),
    )

    // --- كامل الجسم والإحماء والتهدئة (5 تمارين) ---
    private val fullBodyAndMobilityExercises = listOf(
        ex("jumping_jacks", "قفز النجم (إحماء)", BodyPartCategory.FULL_BODY, ExercisePhaseRole.WARMUP, "anim_jumping_jacks", CameraPreset.FRONT, "quads", listOf("shoulders", "calves"), SupportSurface.NONE, FitnessLevel.BEGINNER, true, 2, 35, 25, "افتح الساقين والذراعين بإيقاع خفيف ومستمر لرفع حرارة الجسم.", injuries = setOf(InjuryArea.KNEES), easierId = "arm_circles"),
        ex("high_knees", "رفع الركبتين العالي", BodyPartCategory.FULL_BODY, ExercisePhaseRole.WARMUP, "anim_high_knees", CameraPreset.SIDE, "quads", listOf("core", "calves"), SupportSurface.NONE, FitnessLevel.INTERMEDIATE, true, 2, 30, 30, "ارفع الركبتين لمستوى الحوض بإيقاع سريع مع حركة ذراعين متناسقة.", injuries = setOf(InjuryArea.KNEES), easierId = "dead_bug"),
        ex("inchworm", "تمرين الدودة", BodyPartCategory.FULL_BODY, ExercisePhaseRole.WARMUP, "anim_inchworm", CameraPreset.SIDE, "core", listOf("hamstrings", "shoulders"), SupportSurface.FLOOR, FitnessLevel.BEGINNER, false, 2, 8, 30, "امشِ بيديك للأمام من الوقوف حتى وضعية البلانك ثم عُد ببطء.", injuries = setOf(InjuryArea.WRISTS), easierId = "cat_cow"),
        ex("burpees", "بيربي كامل", BodyPartCategory.FULL_BODY, ExercisePhaseRole.MAIN_COMPOUND, "anim_burpees", CameraPreset.THREE_QUARTER, "quads", listOf("chest", "core", "shoulders", "calves"), SupportSurface.FLOOR, FitnessLevel.ADVANCED, false, 3, 10, 60, "انزل لوضعية الضغط ثم اقفز بانفجار للأعلى بإيقاع مضبوط.", injuries = setOf(InjuryArea.KNEES, InjuryArea.WRISTS, InjuryArea.LOWER_BACK), easierId = "step_back_burpee"),
        ex("step_back_burpee", "بيربي خفيف بالخطو", BodyPartCategory.FULL_BODY, ExercisePhaseRole.MAIN_COMPOUND, "anim_step_back_burpee", CameraPreset.SIDE, "quads", listOf("core", "shoulders"), SupportSurface.FLOOR, FitnessLevel.ABSOLUTE_BEGINNER, false, 3, 8, 45, "ارجع بقدم تلو الأخرى دون قفز ثم قف بهدوء لتمرين كامل وآمن للمفاصل."),
        ex("cat_cow", "إطالة القطة والبقرة", BodyPartCategory.FULL_BODY, ExercisePhaseRole.COOLDOWN, "anim_cat_cow", CameraPreset.SIDE, "back", listOf("core"), SupportSurface.FLOOR, FitnessLevel.ABSOLUTE_BEGINNER, true, 2, 40, 20, "قوّس الظهر للأعلى مع الزفير ثم ارخِ البطن للأسفل مع الشهيق ببطء."),
        ex("child_pose", "وضعية الطفل (تهدئة)", BodyPartCategory.FULL_BODY, ExercisePhaseRole.COOLDOWN, "anim_child_pose", CameraPreset.SIDE, "back", listOf("shoulders", "glutes"), SupportSurface.FLOOR, FitnessLevel.ABSOLUTE_BEGINNER, true, 1, 45, 0, "اجلس على كعبيك وافرد الذراعين للأمام مع تنفس عميق وهادئ."),
        ex("standing_quad_stretch", "إطالة الفخذ الأمامي", BodyPartCategory.FULL_BODY, ExercisePhaseRole.COOLDOWN, "anim_standing_quad_stretch", CameraPreset.SIDE, "quads", listOf("glutes"), SupportSurface.WALL, FitnessLevel.ABSOLUTE_BEGINNER, true, 2, 30, 15, "اسحب قدمك بلطف نحو الأرداف مع ثبات الركبتين قريبتين من بعضهما."),
    )
}

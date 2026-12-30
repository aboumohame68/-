package com.example.data

import com.example.model.EquipmentType
import com.example.model.ExerciseDiscipline
import com.example.model.FitnessLevel
import com.example.model.RichExercise
import com.example.model.TrainingGoal

/**
 * Rich, scalable multi-discipline exercise database for Contipline.
 * Covers all 6 major training disciplines with primary/secondary muscle IDs synced
 * directly to the skin-tone neural body map AND the SceneView 3D GLB viewer.
 * Easily expandable to 500+ entries via external JSON modules following the same schema.
 */
object ExerciseDatabase {

    val all: List<RichExercise> by lazy {
        hypertrophyAndStrength + calisthenics + hiitCardio + coreGrip + mobility
    }

    fun findById(id: String): RichExercise? = all.firstOrNull { it.id == id }

    fun forMuscle(muscleId: String): List<RichExercise> =
        all.filter { it.primaryMuscleId == muscleId || muscleId in it.secondaryMuscleIds }

    private fun ex(
        id: String,
        en: String,
        ar: String,
        disc: ExerciseDiscipline,
        primary: String,
        secondary: List<String>,
        eq: EquipmentType,
        diff: FitnessLevel,
        goals: List<TrainingGoal>,
        dur: Int,
        sets: Int = 3,
        reps: String = "8-12",
        rest: Int = 90,
        tempo: String = "3-1-1-0",
        cueEn: String,
        cueAr: String,
        alt: List<String> = emptyList(),
    ): RichExercise = RichExercise(
        id = id,
        nameEn = en,
        nameAr = ar,
        discipline = disc,
        primaryMuscleId = primary,
        secondaryMuscleIds = secondary,
        equipment = eq,
        difficulty = diff,
        goalTags = goals,
        durationMin = dur,
        defaultSets = sets,
        defaultReps = reps,
        restSeconds = rest,
        tempo = tempo,
        breathingEn = "Inhale controlled on the eccentric lowering phase; exhale firmly through the concentric drive.",
        breathingAr = "شهيق هادئ عند النزول والتحكم؛ زفير قوي وثابت عند الدفع أو السحب.",
        instructionsEn = listOf(
            "Brace your core, pack the shoulders, and establish a stable base before moving.",
            cueEn,
            "Pause briefly at peak tension, then return smoothly along the exact same path.",
        ),
        instructionsAr = listOf(
            "ثبّت جذعك وشد البطن واسحب لوحي الكتف للخلف قبل بدء الحركة.",
            cueAr,
            "توقف لحظة عند أقصى انقباض عضلي ثم عُد ببطء وتحكم على نفس المسار.",
        ),
        mistakesEn = listOf(
            "Rushing the lowering phase and relying on momentum instead of muscle tension.",
            "Losing spinal neutrality or flaring joints outside safe alignment.",
        ),
        mistakesAr = listOf(
            "التسرّع في النزول والاعتماد على الزخم بدلاً من التركيز العضلي.",
            "فقدان استقامة العمود الفقري أو فتح المفاصل خارج المسار الآمن.",
        ),
        safetyTipEn = "Leave 1–2 crisp reps in reserve on early sets and stop immediately on sharp joint pain.",
        safetyTipAr = "اترك تكراراً أو اثنين بجودة نظيفة في المجموعات الأولى وتوقف فوراً عند أي ألم مفصلي حاد.",
        progressionEn = "When you hit the top of the rep range cleanly across all sets, add +2.5 kg or slow tempo by 1s.",
        progressionAr = "عند إتقان أعلى عدد تكرارات بجميع المجموعات أضف +2.5 كجم أو أبطئ النزول ثانية.",
        alternativeIds = alt,
        mediaSlotKey = "media_$id",
    )

    private val hypertrophyAndStrength = listOf(
        // CHEST
        ex("bench_press", "Barbell Bench Press", "ضغط الصدر بالبار", ExerciseDiscipline.STRENGTH, "chest", listOf("shoulders", "arms"), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 12, 4, "6-8", 120, "3-1-1-0", "Lower the bar smoothly to mid-chest with elbows ~45°, then press up and slightly back.", "أنزل البار بثبات لمنتصف الصدر مع زاوية مرفق 45° ثم ادفع للأعلى بثبات.", listOf("db_bench_press", "push_up")),
        ex("incline_db_press", "Incline Dumbbell Press", "ضغط صدر علوي بالدمبل", ExerciseDiscipline.HYPERTROPHY, "chest", listOf("shoulders", "arms"), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.RECOMPOSITION), 10, 3, "8-12", 90, "3-1-1-0", "Press dumbbells up on a 30° bench, squeezing the upper chest without clanking weights.", "ادفع الدمبل على مقعد مائل 30° مع عصر الصدر العلوي دون اصطدام الأوزان.", listOf("bench_press", "cable_fly")),
        ex("db_bench_press", "Flat Dumbbell Press", "ضغط صدر مستوٍ بالدمبل", ExerciseDiscipline.HYPERTROPHY, "chest", listOf("shoulders", "arms"), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.RECOMPOSITION), 10, 3, "8-12", 90, "3-1-1-0", "Lower deep for a full chest stretch, keeping wrists stacked directly over elbows.", "انزل بعمق لتمدد كامل في الصدر مع محاذاة الرسغ فوق المرفق.", listOf("bench_press", "push_up")),
        ex("cable_fly", "Cable Chest Fly", "تفتيح الصدر بالكيبل", ExerciseDiscipline.HYPERTROPHY, "chest", listOf("shoulders"), EquipmentType.CABLES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.FAT_LOSS), 8, 3, "12-15", 60, "2-1-2-1", "Arc wide with soft elbows and hug inward until wrists cross gently under peak tension.", "افتح ذراعيك بقوس واسع ثم اضغطهما للداخل مع عصر الصدر ثانية في الذروة.", listOf("pec_deck", "push_up")),
        ex("pec_deck", "Machine Chest Fly (Pec Deck)", "جهاز الفراشة للصدر", ExerciseDiscipline.HYPERTROPHY, "chest", listOf("shoulders"), EquipmentType.MACHINES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 8, 3, "12-15", 60, "2-1-1-1", "Keep shoulders glued back against the pad and squeeze elbows together smoothly.", "أبقِ الكتفين ملاصقين للمقعد واضغط الذراعين للداخل بتحكم تام.", listOf("cable_fly")),
        ex("incline_barbell_press", "Incline Barbell Press", "ضغط صدر علوي بالبار", ExerciseDiscipline.STRENGTH, "chest", listOf("shoulders", "arms"), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 12, 4, "6-10", 120, "3-1-1-0", "Touch just below the collarbone and drive sharply upward without lifting hips.", "المس البار أسفل الترقوة برفق وادفع للأعلى دون رفع الحوض.", listOf("incline_db_press")),
        ex("chest_press_machine", "Converging Chest Press Machine", "جهاز ضغط الصدر", ExerciseDiscipline.HYPERTROPHY, "chest", listOf("shoulders", "arms"), EquipmentType.MACHINES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.RECOMPOSITION), 9, 3, "10-12", 75, "3-1-1-0", "Set handles at nipple line and press cleanly with full scapular stability.", "اضبط المقابض على مستوى الصدر وادفع بثبات كامل للكتفين.", listOf("db_bench_press")),
        // BACK
        ex("deadlift", "Conventional Deadlift", "الرفعة الميتة الكلاسيكية", ExerciseDiscipline.STRENGTH, "back", listOf("glutes", "hamstrings", "core", "arms"), EquipmentType.BARBELL, FitnessLevel.ADVANCED, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 14, 4, "4-6", 150, "2-1-1-0", "Pull slack from the bar, push the floor away with your legs, and lock hips upright.", "اسحب شد البار أولاً وادفع الأرض بساقيك مع ظهر مستقيم تماماً.", listOf("rdl", "barbell_row")),
        ex("barbell_row", "Bent-Over Barbell Row", "التجديف بالبار", ExerciseDiscipline.HYPERTROPHY, "back", listOf("arms", "core", "hamstrings"), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 10, 4, "8-10", 90, "2-1-1-1", "Hinge at 45° and drive elbows back toward your pockets, squeezing mid-back hard.", "انحنِ بزاوية 45° واسحب المرفقين نحو الخصر مع عصر منتصف الظهر.", listOf("db_row", "seated_cable_row")),
        ex("lat_pulldown", "Wide-Grip Lat Pulldown", "السحب العلوي للظهر", ExerciseDiscipline.HYPERTROPHY, "back", listOf("arms", "shoulders"), EquipmentType.CABLES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.RECOMPOSITION), 9, 3, "10-12", 75, "3-1-1-1", "Pull the bar to your upper chest by driving elbows down into your sides.", "اسحب البار نحو أعلى الصدر بتوجيه المرفقين للأسفل قرب الجذع.", listOf("pull_up", "band_pulldown")),
        ex("seated_cable_row", "Seated Cable Row", "التجديف جالساً بالكيبل", ExerciseDiscipline.HYPERTROPHY, "back", listOf("arms", "shoulders"), EquipmentType.CABLES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 9, 3, "10-12", 75, "2-1-1-1", "Sit tall, pull handle to lower ribs, pause, then allow controlled scapular stretch.", "اجلس منتصباً واسحب المقبض لأسفل الأضلاع وتوقف ثانية ثم افرد بتحكم.", listOf("barbell_row", "db_row")),
        ex("db_row", "Single-Arm Dumbbell Row", "التجديف الفردي بالدمبل", ExerciseDiscipline.HYPERTROPHY, "back", listOf("arms", "core"), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.FAT_LOSS), 10, 3, "10-12/side", 60, "2-1-1-1", "Support the torso and sweep the dumbbell toward your hip crease without twisting.", "اسحب الدمبل بقوس نحو الورك مع منع دوران الجذع.", listOf("barbell_row", "inverted_row")),
        ex("face_pull", "Cable Face Pull", "سحب الوجه بالكيبل", ExerciseDiscipline.MOBILITY, "back", listOf("shoulders"), EquipmentType.CABLES, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING, TrainingGoal.MUSCLE_GAIN), 7, 3, "15-20", 60, "2-1-2-1", "Pull the rope toward your forehead while externally rotating thumbs behind ears.", "اسحب الحبل نحو الجبهة مع تدوير الكتف للخارج وثبات أعلى الظهر.", listOf("band_pull_apart")),
        ex("chest_supported_row", "Chest-Supported Row Machine", "تجديف الصدر المسنود", ExerciseDiscipline.HYPERTROPHY, "back", listOf("arms"), EquipmentType.MACHINES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 9, 3, "10-12", 75, "2-1-1-1", "Keep sternum pressed on the pad and drive elbows back for zero lower-back strain.", "أبقِ الصدر ملتصقاً بالوسادة واسحب المرفقين للخلف لعزل الظهر.", listOf("seated_cable_row")),
        // SHOULDERS
        ex("overhead_press", "Barbell Overhead Press", "الضغط العلوي بالبار", ExerciseDiscipline.STRENGTH, "shoulders", listOf("arms", "core"), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 11, 4, "6-8", 120, "2-1-1-0", "Squeeze glutes and abs, drive bar vertically past your face, and lock overhead.", "اشد البطن والأرداف وادفع البار عمودياً للأعلى حتى يمتد الذراعان بثبات.", listOf("db_shoulder_press", "pike_push_up")),
        ex("db_shoulder_press", "Seated Dumbbell Press", "ضغط الأكتاف بالدمبل", ExerciseDiscipline.HYPERTROPHY, "shoulders", listOf("arms"), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 9, 3, "8-12", 90, "3-1-1-0", "Press dumbbells upward in a slight scapular plane without arching the lower back.", "ادفع الدمبل للأعلى دون تقوّس أسفل الظهر وتوقف عند الكتفين.", listOf("overhead_press")),
        ex("lateral_raise", "Dumbbell Lateral Raise", "الرفرفة الجانبية بالدمبل", ExerciseDiscipline.HYPERTROPHY, "shoulders", listOf("back"), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.RECOMPOSITION), 8, 4, "12-15", 60, "2-1-2-0", "Sweep elbows out slightly forward of the torso to shoulder height without shrugging.", "ارفع المرفقين للجانب مع ميل خفيف للأمام حتى مستوى الكتف.", listOf("cable_lateral_raise")),
        ex("cable_lateral_raise", "Cable Lateral Raise", "الرفرفة الجانبية بالكيبل", ExerciseDiscipline.HYPERTROPHY, "shoulders", listOf("back"), EquipmentType.CABLES, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.MUSCLE_GAIN), 8, 3, "12-15/side", 60, "2-1-2-0", "Use continuous cable tension across the bottom half for sculpted side delts.", "استفد من الشد المستمر للكيبل في أسفل الحركة لعضلة كتف جانبية مكتملة.", listOf("lateral_raise")),
        ex("rear_delt_fly", "Bent-Over Rear Delt Fly", "تفتيح الكتف الخلفي", ExerciseDiscipline.HYPERTROPHY, "shoulders", listOf("back"), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 7, 3, "15-20", 60, "2-1-2-1", "Lift light weights wide with soft elbows focusing purely on posterior shoulder tension.", "افتح الذراعين بوزن خفيف وتركيز تام على الكتف الخلفي دون تحريك الظهر.", listOf("face_pull")),
        // ARMS
        ex("barbell_curl", "Barbell Biceps Curl", "ثني الذراع بالبار", ExerciseDiscipline.HYPERTROPHY, "arms", listOf("shoulders"), EquipmentType.BARBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 8, 3, "8-12", 75, "2-1-2-1", "Pin elbows to ribs and curl smoothly without swinging your hips forward.", "ثبّت المرفقين جانب الجذع واثنِ البار بثبات دون أرجحة الجسم.", listOf("hammer_curl", "cable_curl")),
        ex("hammer_curl", "Dumbbell Hammer Curl", "كيرل المطرقة بالدمبل", ExerciseDiscipline.HYPERTROPHY, "arms", listOf("core"), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.STRENGTH), 8, 3, "10-12", 60, "2-1-2-0", "Maintain neutral palms facing each other to load brachialis and forearms.", "أبقِ راحتي اليدين متقابلتين لتقوية العضلة العضدية والساعدين.", listOf("barbell_curl")),
        ex("cable_curl", "Cable Straight-Bar Curl", "كيرل البايسبس بالكيبل", ExerciseDiscipline.HYPERTROPHY, "arms", listOf(), EquipmentType.CABLES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 7, 3, "12-15", 60, "2-1-2-1", "Keep constant resistance at the top squeeze for dense arm pump.", "حافظ على الشد المستمر للكيبل مع عصر الذراع في أعلى نقطة.", listOf("barbell_curl")),
        ex("rope_pushdown", "Cable Rope Triceps Pushdown", "دفع الترايسبس بالحبل", ExerciseDiscipline.HYPERTROPHY, "arms", listOf("shoulders"), EquipmentType.CABLES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.RECOMPOSITION), 8, 3, "12-15", 60, "2-1-1-1", "Lock elbows at your sides and spread the rope outward at full extension.", "ثبّت المرفقين وافتح طرفي الحبل للخارج عند تمام الامتداد.", listOf("overhead_tricep_ext", "diamond_push_up")),
        ex("overhead_tricep_ext", "Overhead Dumbbell Triceps Extension", "مدّ الترايسبس العلوي", ExerciseDiscipline.HYPERTROPHY, "arms", listOf("core"), EquipmentType.DUMBBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.MUSCLE_GAIN), 8, 3, "10-12", 75, "3-1-1-0", "Lower behind the head for a deep long-head stretch, then extend cleanly upward.", "أنزل الوزن خلف الرأس لتمدد الرأس الطويل ثم مدّ الذراعين للأعلى.", listOf("rope_pushdown")),
        ex("skull_crusher", "EZ-Bar Skull Crusher", "تمديد الترايسبس مستلقياً", ExerciseDiscipline.HYPERTROPHY, "arms", listOf(), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.MUSCLE_GAIN), 9, 3, "8-12", 75, "3-1-1-0", "Lower strictly behind your crown with controlled elbows and drive smoothly back up.", "أنزل البار خلف الجبهة بتحكم كامل في المرفقين ثم ادفعه للأعلى.", listOf("rope_pushdown")),
        // LEGS (QUADS / GLUTES / HAMSTRINGS / CALVES)
        ex("barbell_squat", "Barbell Back Squat", "السكوات بالبار", ExerciseDiscipline.STRENGTH, "quads", listOf("glutes", "hamstrings", "core"), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 14, 4, "6-8", 120, "3-1-1-0", "Sit between your hips with chest tall, tracking knees over toes below parallel.", "انزل بالورك بعمق مع صدر مرفوع ومحاذاة الركبتين فوق أصابع القدمين.", listOf("goblet_squat", "leg_press")),
        ex("goblet_squat", "Goblet Squat", "سكوات الكأس", ExerciseDiscipline.HYPERTROPHY, "quads", listOf("glutes", "core"), EquipmentType.KETTLEBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.FAT_LOSS), 9, 3, "10-15", 75, "3-1-1-0", "Hold weight tight to sternum and drop smoothly between your knees.", "احمل الوزن ملاصقاً للصدر وانزل بهدوء مع ظهر مستوٍ.", listOf("barbell_squat", "bw_squat")),
        ex("leg_press", "45° Leg Press", "مكبس الأرجل", ExerciseDiscipline.HYPERTROPHY, "quads", listOf("glutes", "hamstrings"), EquipmentType.MACHINES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 10, 4, "10-12", 90, "3-1-1-0", "Lower until knees hit ~90° without letting tailbone peel off the seat.", "أنزل المنصة بتحكم دون ارتفاع أسفل الظهر عن المقعد.", listOf("barbell_squat")),
        ex("leg_extension", "Leg Extension Machine", "جهاز مدّ الركبة", ExerciseDiscipline.HYPERTROPHY, "quads", listOf(), EquipmentType.MACHINES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 7, 3, "12-15", 60, "2-1-2-1", "Pause a full second at peak knee extension to ignite quad fibers.", "توقف ثانية كاملة عند الامتداد لتعزيز الانقباض في الفخذ الأمامي.", listOf("goblet_squat")),
        ex("walking_lunge", "Dumbbell Walking Lunge", "الطعنات المتقدمة بالدمبل", ExerciseDiscipline.HYPERTROPHY, "quads", listOf("glutes", "hamstrings", "calves"), EquipmentType.DUMBBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.CONDITIONING), 10, 3, "10/leg", 75, "2-1-1-0", "Stride forward, kiss the back knee softly toward the floor, and drive through front heel.", "تقدم بخطوة ثابتة والمس بالركبة الخلفية الأرض تقريباً ثم ادفع بالكعب الأمامي.", listOf("bulgarian_split_squat", "reverse_lunge")),
        ex("bulgarian_split_squat", "Bulgarian Split Squat", "السكوات البلغاري", ExerciseDiscipline.HYPERTROPHY, "glutes", listOf("quads", "hamstrings", "core"), EquipmentType.DUMBBELL, FitnessLevel.ADVANCED, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.STRENGTH), 12, 3, "8-10/leg", 90, "3-1-1-0", "Elevate rear foot, hinge slightly for glutes, and descend vertically with control.", "ارفع القدم الخلفية وانزل عمودياً بثبات تام لتركيز الأرداف والفخذ.", listOf("walking_lunge")),
        ex("hip_thrust", "Barbell Hip Thrust", "دفع الحوض بالبار", ExerciseDiscipline.HYPERTROPHY, "glutes", listOf("hamstrings", "core"), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.STRENGTH), 11, 4, "8-12", 90, "2-1-2-1", "Drive heels down, tuck chin slightly, and squeeze glutes hard at full hip extension.", "ادفع بالكعبين واعصر الأرداف بقوة لمدة ثانية في أعلى نقطة.", listOf("glute_bridge")),
        ex("rdl", "Romanian Deadlift (RDL)", "الرفعة الرومانية", ExerciseDiscipline.STRENGTH, "hamstrings", listOf("glutes", "back"), EquipmentType.BARBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 11, 3, "8-10", 90, "3-1-1-0", "Slide bar close along thighs by hinging hips straight back until deep hamstring stretch.", "ادفع الورك للخلف مع ظهر مستوٍ ومرور البار قرب الفخذين لتمدد الفخذ الخلفي.", listOf("deadlift", "leg_curl")),
        ex("leg_curl", "Seated / Lying Leg Curl", "جهاز ثني الفخذ الخلفي", ExerciseDiscipline.HYPERTROPHY, "hamstrings", listOf("calves"), EquipmentType.MACHINES, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 8, 3, "10-15", 60, "2-1-2-1", "Keep hips anchored flat and curl heels smoothly under full squeeze.", "ثبّت الحوض واسحب الكعبين للخلف بانقباض كامل وبطيء.", listOf("rdl")),
        ex("standing_calf_raise", "Standing Calf Raise", "رفع السمانة واقفاً", ExerciseDiscipline.HYPERTROPHY, "calves", listOf(), EquipmentType.DUMBBELL, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN), 7, 4, "12-20", 45, "2-2-2-1", "Sink heels into a full stretch for 2s before driving high onto the big toes.", "اخفض الكعبين لتمدد ثانيتين ثم اصعد بأقصى ارتفاع على أمشاط القدمين.", listOf("bw_calf_raise")),
    )

    private val calisthenics = listOf(
        ex("push_up", "Standard Push-Up", "الضغط الكلاسيكي", ExerciseDiscipline.CALISTHENICS, "chest", listOf("shoulders", "arms", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.CONDITIONING), 8, 4, "10-20", 60, "3-1-1-0", "Maintain a rigid plank line and lower chest near floor before locking out elbows.", "حافظ على جسم مستقيم كاللوح وانزل بالصدر قرب الأرض ثم ادفع للأعلى.", listOf("diamond_push_up", "bench_press")),
        ex("diamond_push_up", "Diamond Push-Up", "الضغط الضيق", ExerciseDiscipline.CALISTHENICS, "arms", listOf("chest", "shoulders", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.STRENGTH), 8, 3, "8-15", 60, "3-1-1-0", "Form a tight triangle under sternum and keep elbows tracking smoothly backward.", "اصنع مثلثاً باليدين أسفل الصدر واثنِ المرفقين نحو الخلف.", listOf("rope_pushdown", "push_up")),
        ex("pull_up", "Strict Pull-Up", "العقلة الصارمة", ExerciseDiscipline.CALISTHENICS, "back", listOf("arms", "shoulders", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 10, 4, "6-12", 90, "2-1-2-0", "Begin from a dead hang, drive chest to the bar, and lower fully with zero kip.", "ابدأ من تعلق كامل وارفع صدرك نحو البار ثم انزل بهدوء دون أرجحة.", listOf("lat_pulldown", "inverted_row")),
        ex("dips", "Parallel Bar Dip", "المتوازي (ديبس)", ExerciseDiscipline.CALISTHENICS, "chest", listOf("arms", "shoulders"), EquipmentType.BODYWEIGHT, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.STRENGTH), 9, 3, "8-12", 90, "3-1-1-0", "Lean slightly forward for chest bias and descend until upper arms hit parallel.", "مل قليلاً للأمام وانزل حتى يصبح العضد موازياً للأرض.", listOf("push_up", "bench_press")),
        ex("inverted_row", "Inverted Bodyweight Row", "التجديف العكسي", ExerciseDiscipline.CALISTHENICS, "back", listOf("arms", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.RECOMPOSITION), 8, 3, "10-15", 60, "2-1-1-1", "Hold body straight beneath the bar and pull sternum squarely to your hands.", "أبقِ الجسم مستقيماً واسحب الصدر نحو البار بثبات.", listOf("pull_up", "db_row")),
        ex("pike_push_up", "Pike Push-Up", "ضغط الكتف المائل", ExerciseDiscipline.CALISTHENICS, "shoulders", listOf("arms", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.MUSCLE_GAIN), 8, 3, "8-12", 75, "3-1-1-0", "Hike hips high, lower crown gently in front of hands, and drive back up.", "ارفع الورك عالياً وأنزل الرأس للأمام ثم ادفع للخلف نحو الأعلى.", listOf("overhead_press")),
        ex("bw_squat", "Tempo Bodyweight Squat", "السكوات بوزن الجسم", ExerciseDiscipline.CALISTHENICS, "quads", listOf("glutes", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.FAT_LOSS, TrainingGoal.CONDITIONING), 7, 4, "15-25", 45, "3-1-1-0", "Control down 3 seconds below parallel and stand strong squeezing glutes.", "انزل ببطء لمدة 3 ثوانٍ واصعد بثبات مع شد الأرداف.", listOf("goblet_squat")),
        ex("reverse_lunge", "Alternating Reverse Lunge", "الطعنة الخلفية المتبادلة", ExerciseDiscipline.CALISTHENICS, "quads", listOf("glutes", "hamstrings"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.FAT_LOSS, TrainingGoal.CONDITIONING), 8, 3, "12/leg", 60, "2-1-1-0", "Step backward smoothly keeping front shin vertical and torso tall.", "تراجع بخطوة خلفية سلسة مع إبقاء الجذع منتصباً.", listOf("walking_lunge")),
        ex("glute_bridge", "Bodyweight Glute Bridge", "جسر الأرداف", ExerciseDiscipline.CALISTHENICS, "glutes", listOf("hamstrings", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.RECOMPOSITION, TrainingGoal.MUSCLE_GAIN), 7, 3, "15-20", 45, "2-2-1-0", "Drive heels through the floor and hold glute peak contraction for 2 full seconds.", "اضغط بالكعبين وارفع الحوض مع ثبات ثانيتين في الأعلى.", listOf("hip_thrust")),
        ex("bw_calf_raise", "Single-Leg Calf Raise", "رفع السمانة بساق واحدة", ExerciseDiscipline.CALISTHENICS, "calves", listOf(), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING, TrainingGoal.MUSCLE_GAIN), 6, 3, "15/leg", 45, "2-1-2-0", "Balance lightly on a wall and press through full ankle range.", "اتكئ بخفة على الحائط وارفع الكعب بأقصى مدى حركي.", listOf("standing_calf_raise")),
    )

    private val hiitCardio = listOf(
        ex("burpee", "Athletic Burpee", "البيربي الرياضي", ExerciseDiscipline.HIIT_CARDIO, "core", listOf("quads", "chest", "shoulders"), EquipmentType.BODYWEIGHT, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.FAT_LOSS, TrainingGoal.CONDITIONING), 8, 4, "40s work", 40, "FAST", "Drop hands cleanly, hit chest to deck, pop hips, and leap vertically.", "اهبط بالصدر للأرض ثم اقفز برشاقة مع شد البطن طوال الدورة.", listOf("mountain_climber")),
        ex("mountain_climber", "High-Pace Mountain Climbers", "متسلق الجبال السريع", ExerciseDiscipline.HIIT_CARDIO, "core", listOf("shoulders", "quads"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.FAT_LOSS, TrainingGoal.CONDITIONING), 6, 4, "45s work", 30, "FAST", "Drive knees rapidly toward chest while keeping hips level and hands planted.", "اسحب الركبتين بالتبادل نحو الصدر مع ثبات الكتفين والورك.", listOf("burpee")),
        ex("kb_swing", "Kettlebell Swing", "أرجحة الكيتل بيل", ExerciseDiscipline.HIIT_CARDIO, "glutes", listOf("hamstrings", "back", "core", "shoulders"), EquipmentType.KETTLEBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.FAT_LOSS, TrainingGoal.CONDITIONING, TrainingGoal.STRENGTH), 9, 4, "20 reps", 60, "EXPLOSIVE", "Hinge sharp at the hips and snap forcefully so the bell floats to chest height.", "ادفع الورك بانفجار للأمام لتطير الكرة لمستوى الصدر بوزن الزخم.", listOf("rdl")),
        ex("jump_squat", "Explosive Jump Squat", "السكوات القفزي", ExerciseDiscipline.HIIT_CARDIO, "quads", listOf("glutes", "calves"), EquipmentType.BODYWEIGHT, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.FAT_LOSS, TrainingGoal.CONDITIONING), 7, 4, "12 reps", 60, "EXPLOSIVE", "Drop smoothly then drive vertically, landing softly mid-foot into next rep.", "اهبط بنعومة ثم اقفز للأعلى وامتص الصدمة بثني الركبتين.", listOf("bw_squat")),
        ex("high_knees", "Sprint High Knees", "رفع الركبتين السريع", ExerciseDiscipline.HIIT_CARDIO, "quads", listOf("core", "calves"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.FAT_LOSS, TrainingGoal.CONDITIONING), 6, 4, "30s sprint", 30, "FAST", "Pump arms energetically and drive knees to hip height on balls of feet.", "ارفع الركبتين لمستوى الورك مع حركة نشطة للذراعين.", listOf("mountain_climber")),
    )

    private val coreGrip = listOf(
        ex("plank", "Forearm Discipline Plank", "البلانك على الساعدين", ExerciseDiscipline.CORE_GRIP, "core", listOf("shoulders", "glutes"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING, TrainingGoal.RECOMPOSITION), 6, 3, "45-60s", 45, "ISO", "Tuck pelvis slightly, squeeze glutes & quads, and breathe tightly behind the brace.", "ثبّت الحوض واشد البطن والأرداف مع تنفس هادئ ومنتظم.", listOf("dead_bug")),
        ex("hanging_leg_raise", "Hanging Leg Raise", "رفع الأرجل معلقاً", ExerciseDiscipline.CORE_GRIP, "core", listOf("arms", "back"), EquipmentType.BODYWEIGHT, FitnessLevel.ADVANCED, listOf(TrainingGoal.MUSCLE_GAIN, TrainingGoal.CONDITIONING), 8, 3, "10-15", 60, "2-1-2-0", "Curl your pelvis up toward your ribs instead of simply swinging straight legs.", "ارفع الحوض نحو الأضلاع بانقباض بطني دون أرجحة الجسم.", listOf("dead_bug")),
        ex("dead_bug", "Core Dead Bug", "تمرين التوازن للبطن", ExerciseDiscipline.CORE_GRIP, "core", listOf("quads"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING, TrainingGoal.RECOMPOSITION), 6, 3, "10/side", 45, "3-1-2-0", "Glue lower back flat into the floor as opposite arm and leg extend slow.", "أبقِ أسفل الظهر ملتصقاً بالأرض أثناء مدّ الذراع والساق المتعاكسين.", listOf("plank")),
        ex("farmer_carry", "Heavy Farmer's Carry", "مشية الفلاح للقبضة واللب", ExerciseDiscipline.CORE_GRIP, "arms", listOf("core", "back", "shoulders"), EquipmentType.DUMBBELL, FitnessLevel.INTERMEDIATE, listOf(TrainingGoal.STRENGTH, TrainingGoal.CONDITIONING), 8, 3, "35m walk", 60, "STEADY", "Walk briskly with tall posture, crushed grip, and zero lateral torso sway.", "امشِ بقامة منتصبة وقبضة مشدودة دون ميلان الجذع يميناً أو يساراً.", listOf("dead_hang")),
        ex("dead_hang", "Iron Dead Hang", "التعلق الحر لتقوية القبضة", ExerciseDiscipline.CORE_GRIP, "arms", listOf("back", "shoulders"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.STRENGTH, TrainingGoal.CONDITIONING), 5, 3, "40-60s", 60, "ISO", "Grip full bar securely and decompress shoulders and spine cleanly.", "تعلق بقبضة محكمة لتقوية الساعدين وإرخاء العمود الفقري.", listOf("farmer_carry")),
    )

    private val mobility = listOf(
        ex("thoracic_opener", "Thoracic Spine Opener", "فتح القفص الصدري والظهر", ExerciseDiscipline.MOBILITY, "back", listOf("chest", "shoulders"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING), 6, 2, "8/side", 30, "SLOW", "Rotate upper torso open slowly following your hand with deep nasal exhales.", "لف أعلى الجذع ببطء مع تتبع اليد بالنظر وزفير عميق.", listOf("band_pull_apart")),
        ex("band_pull_apart", "Band Pull-Apart", "شد الرباط للكتف والظهر", ExerciseDiscipline.MOBILITY, "back", listOf("shoulders"), EquipmentType.BANDS, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING), 6, 3, "15-20", 30, "2-1-2-1", "Pull resistance band across sternum squeezing shoulder blades flat.", "افتح الرباط أمام الصدر مع تقريب لوحي الكتف للخلف.", listOf("face_pull")),
        ex("hip_90_90", "90/90 Hip Mobility Flow", "مرونة الورك 90/90", ExerciseDiscipline.MOBILITY, "glutes", listOf("hamstrings", "quads"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING), 7, 2, "6/side", 30, "SLOW", "Transition hips calmly side to side while staying tall through the chest.", "بدّل زاوية الوركين بهدوء بين الجانبين مع ظهر مستقيم.", listOf("thoracic_opener")),
        ex("world_greatest_stretch", "World's Greatest Stretch", "الإطالة الشاملة للجسم", ExerciseDiscipline.MOBILITY, "hamstrings", listOf("glutes", "chest", "shoulders", "core"), EquipmentType.BODYWEIGHT, FitnessLevel.BEGINNER, listOf(TrainingGoal.CONDITIONING), 7, 2, "6/side", 30, "SLOW", "Sink into a deep lunge, drop elbow inside foot, then rotate chest skyward.", "انزل في طعنة عميقة ثم افتح صدرك للأعلى مع تنفس مريح.", listOf("hip_90_90")),
    )
}

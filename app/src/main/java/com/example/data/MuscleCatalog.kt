package com.example.data

import com.example.model.ExerciseItem
import com.example.model.MuscleGroupInfo

/**
 * كتالوج العضلات المنزلية باللغة العربية مع ربط الكلمات المفتاحية بملفات human-muscle-rig.
 */
object MuscleCatalog {

    val allGroups: List<MuscleGroupInfo> = listOf(
        MuscleGroupInfo(
            id = "chest",
            nameAr = "الصدر",
            englishHint = "Pectoralis",
            descriptionAr = "عضلات الدفع الأمامية الأساسية، تمنح الجذع قوة وثباتاً في تمارين وزن الجسم.",
            nodeKeywords = listOf("pectoral", "pectoralis", "chest", "pec"),
            jsonKeys = listOf("pectoralis", "pectoral", "chest", "thorax"),
            regionLabelAr = "أمام • علوي",
            isFrontDefault = true,
            exercises = listOf(
                ExerciseItem(
                    id = "pushup",
                    nameAr = "تمرين الضغط",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "10 - 15 عدّة",
                    primaryMuscleId = "chest",
                    secondaryMuscleIds = listOf("arms", "shoulders", "core"),
                    cuesAr = "حافظ على استقامة الجذع وانزل بالصدر حتى يقترب من الأرض ثم ادفع بثبات.",
                ),
                ExerciseItem(
                    id = "incline_pushup",
                    nameAr = "الضغط المائل للمبتدئين",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "12 عدّة",
                    primaryMuscleId = "chest",
                    secondaryMuscleIds = listOf("arms", "shoulders"),
                    cuesAr = "ضع اليدين على حافة مرتفعة ثابتة لتخفيف الحمل وبناء التحكم.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "shoulders",
            nameAr = "الأكتاف",
            englishHint = "Deltoid",
            descriptionAr = "مفصل الحركة الأوسع في الجزء العلوي؛ يثبت الذراعين أثناء الضغط والبلانك.",
            nodeKeywords = listOf("deltoid", "shoulder", "supraspinatus", "infraspinatus", "subscapular", "teres"),
            jsonKeys = listOf("deltoid", "shoulder", "rotator"),
            regionLabelAr = "علوي",
            isFrontDefault = true,
            exercises = listOf(
                ExerciseItem(
                    id = "pike_hold",
                    nameAr = "ثبات الكتف المنحني",
                    phaseBadgeAr = "تمهيد متقدم",
                    targetLabelAr = "25 ثانية",
                    primaryMuscleId = "shoulders",
                    secondaryMuscleIds = listOf("arms", "core"),
                    cuesAr = "ادفع الأرض بقوة وابعد كتفيك عن أذنيك مع تنفس منتظم.",
                ),
                ExerciseItem(
                    id = "plank_shoulders",
                    nameAr = "البلانك العالي",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "30 - 45 ثانية",
                    primaryMuscleId = "shoulders",
                    secondaryMuscleIds = listOf("core", "arms"),
                    cuesAr = "تأكد أن الرسغين أسفل الكتفين مباشرة ولا تسمح للورك بالهبوط.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "arms",
            nameAr = "الذراعين",
            englishHint = "Biceps & Triceps",
            descriptionAr = "العضد الأمامي والخلفي والساعدان؛ تتحكم في ثني ومدّ المرفقين وثبات القبضة.",
            nodeKeywords = listOf("biceps_brachii", "triceps", "brachialis", "brachioradialis", "forearm", "flexor_carpi", "extensor_carpi", "pronator", "supinator", "coracobrachialis", "anconeus"),
            jsonKeys = listOf("biceps", "triceps", "brachii", "forearm", "arm"),
            regionLabelAr = "جانبي • علوي",
            isFrontDefault = true,
            exercises = listOf(
                ExerciseItem(
                    id = "diamond_pushup",
                    nameAr = "الضغط الضيق للذراعين",
                    phaseBadgeAr = "يُفتح بالإتقان",
                    targetLabelAr = "8 - 12 عدّة",
                    primaryMuscleId = "arms",
                    secondaryMuscleIds = listOf("chest", "shoulders"),
                    cuesAr = "قرّب المرفقين من الجذع أثناء النزول لتركيز الجهد على خلفية الذراع.",
                ),
                ExerciseItem(
                    id = "isometric_pushup_hold",
                    nameAr = "ثبات منتصف الضغط",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "20 ثانية",
                    primaryMuscleId = "arms",
                    secondaryMuscleIds = listOf("chest", "core"),
                    cuesAr = "توقف بزاوية مرفق 90 درجة مع شد البطن والتنفس بهدوء.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "core",
            nameAr = "البطن واللب",
            englishHint = "Abdominis & Obliques",
            descriptionAr = "درع العمود الفقري؛ ينقل القوة بين الجزء العلوي والسفلي ويحمي أسفل الظهر.",
            nodeKeywords = listOf("rectus_abdominis", "oblique", "transversus_abdominis", "abdominal", "abdom", "pyramidalis", "serratus"),
            jsonKeys = listOf("abdom", "oblique", "core", "trunk"),
            regionLabelAr = "أمام • وسط",
            isFrontDefault = true,
            exercises = listOf(
                ExerciseItem(
                    id = "plank",
                    nameAr = "البلانك",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "30 - 60 ثانية",
                    primaryMuscleId = "core",
                    secondaryMuscleIds = listOf("shoulders", "glutes"),
                    cuesAr = "اشد البطن والأرداف مع خط مستقيم من الرأس حتى الكعبين.",
                ),
                ExerciseItem(
                    id = "dead_bug",
                    nameAr = "حركة التوازن الأرضية",
                    phaseBadgeAr = "إحماء وتثبيت",
                    targetLabelAr = "10 لكل جانب",
                    primaryMuscleId = "core",
                    secondaryMuscleIds = listOf("quads"),
                    cuesAr = "أبقِ أسفل الظهر ملتصقاً بالأرض طوال الحركة دون تقوّس.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "back",
            nameAr = "الظهر",
            englishHint = "Latissimus & Trapezius",
            descriptionAr = "العضلة العريضة والمنحرفة ومقوّمات العمود الفقري؛ تضمن قواماً متوازناً وآمناً.",
            nodeKeywords = listOf("latissimus", "trapezius", "rhomboid", "erector", "iliocostalis", "longissimus", "spinalis", "multifidus", "quadratus_lumborum", "levator_scapulae", "splenius", "dorsi"),
            jsonKeys = listOf("latissimus", "trapezius", "rhomboid", "back", "spine", "erector"),
            regionLabelAr = "خلف • علوي",
            isFrontDefault = false,
            exercises = listOf(
                ExerciseItem(
                    id = "superman_hold",
                    nameAr = "تمديد الظهر الأرضي",
                    phaseBadgeAr = "تقوية آمنة",
                    targetLabelAr = "20 - 30 ثانية",
                    primaryMuscleId = "back",
                    secondaryMuscleIds = listOf("glutes", "hamstrings"),
                    cuesAr = "ارفع الصدر والفخذين برفق دون شد الرقبة للخلف، وانظر للأرض.",
                ),
                ExerciseItem(
                    id = "wall_angels",
                    nameAr = "انزلاق الجدار للظهر",
                    phaseBadgeAr = "إحماء وتهدئة",
                    targetLabelAr = "12 عدّة بطيئة",
                    primaryMuscleId = "back",
                    secondaryMuscleIds = listOf("shoulders"),
                    cuesAr = "مرر المرفقين ببطء على الجدار مع إبقاء لوحي الكتف للأسفل.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "glutes",
            nameAr = "الأرداف",
            englishHint = "Gluteus",
            descriptionAr = "أقوى مولّد طاقة في الجسم؛ يدعم الحوض والركبتين في السكوات والطعنات والمشي.",
            nodeKeywords = listOf("gluteus", "gluteal", "piriformis", "gemellus", "obturator", "tensor_fasciae"),
            jsonKeys = listOf("glute", "hip", "pelvis"),
            regionLabelAr = "خلف • وسط",
            isFrontDefault = false,
            exercises = listOf(
                ExerciseItem(
                    id = "glute_bridge",
                    nameAr = "جسر الأرداف",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "15 عدّة",
                    primaryMuscleId = "glutes",
                    secondaryMuscleIds = listOf("hamstrings", "core"),
                    cuesAr = "اضغط بالكعبين وارفع الحوض حتى يشكل الجذع والفخذ خطاً مستقيماً.",
                ),
                ExerciseItem(
                    id = "single_leg_bridge",
                    nameAr = "جسر الأرداف بساق واحدة",
                    phaseBadgeAr = "يُفتح بالإتقان",
                    targetLabelAr = "10 لكل جانب",
                    primaryMuscleId = "glutes",
                    secondaryMuscleIds = listOf("hamstrings", "core"),
                    cuesAr = "حافظ على توازن الحوض دون ميلان أثناء الرفع والثبات.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "quads",
            nameAr = "الفخذ الأمامي",
            englishHint = "Quadriceps",
            descriptionAr = "محرك الركبة الأساسي أثناء النزول والصعود في السكوات والطعنات اليومية.",
            nodeKeywords = listOf("quadriceps", "rectus_femoris", "vastus", "sartorius", "pectineus", "adductor", "gracilis", "iliopsoas", "psoas"),
            jsonKeys = listOf("quadriceps", "vastus", "femoris", "thigh", "adductor"),
            regionLabelAr = "أمام • سفلي",
            isFrontDefault = true,
            exercises = listOf(
                ExerciseItem(
                    id = "squat",
                    nameAr = "السكوات",
                    phaseBadgeAr = "المرحلة 2",
                    targetLabelAr = "15 - 20 عدّة",
                    primaryMuscleId = "quads",
                    secondaryMuscleIds = listOf("glutes", "hamstrings", "core"),
                    cuesAr = "انزل بالورك للخلف والأسفل مع بقاء الركبتين بمحاذاة أصابع القدمين.",
                ),
                ExerciseItem(
                    id = "lunge",
                    nameAr = "الطعنات",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "10 لكل ساق",
                    primaryMuscleId = "quads",
                    secondaryMuscleIds = listOf("glutes", "hamstrings", "calves"),
                    cuesAr = "خطوة ثابتة وجذع منتصب؛ انزل حتى تقترب الركبة الخلفية من الأرض.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "hamstrings",
            nameAr = "الفخذ الخلفي",
            englishHint = "Hamstrings",
            descriptionAr = "يحمي الركبة ويكمّل عمل الأرداف في مدّ الورك والتوازن الخلفي.",
            nodeKeywords = listOf("biceps_femoris", "semitendinosus", "semimembranosus", "hamstring", "popliteus"),
            jsonKeys = listOf("hamstring", "semitendinosus", "semimembranosus", "biceps_femoris"),
            regionLabelAr = "خلف • سفلي",
            isFrontDefault = false,
            exercises = listOf(
                ExerciseItem(
                    id = "glute_bridge_ham",
                    nameAr = "جسر الأرداف بكعبين بعيدين",
                    phaseBadgeAr = "المرحلة 3",
                    targetLabelAr = "12 عدّة",
                    primaryMuscleId = "hamstrings",
                    secondaryMuscleIds = listOf("glutes"),
                    cuesAr = "حرّك القدمين قليلاً للأمام واشعر بالشد الخلفي المتوازن دون تشنّج.",
                ),
                ExerciseItem(
                    id = "rdl_hinge",
                    nameAr = "انحناء الحوض بوزن الجسم",
                    phaseBadgeAr = "إحماء وتحكم",
                    targetLabelAr = "12 عدّة",
                    primaryMuscleId = "hamstrings",
                    secondaryMuscleIds = listOf("glutes", "back"),
                    cuesAr = "ادفع الورك للخلف مع ظهر مستوٍ وثني بسيط في الركبتين.",
                ),
            ),
        ),
        MuscleGroupInfo(
            id = "calves",
            nameAr = "الساق السفلية",
            englishHint = "Gastrocnemius & Soleus",
            descriptionAr = "توفر الدفع والثبات في الكاحل وتخفف الصدمات أثناء الحركة والهبوط.",
            nodeKeywords = listOf("gastrocnemius", "soleus", "tibialis", "fibularis", "peroneus", "plantaris", "calf", "flexor_digitorum_longus", "extensor_digitorum_longus"),
            jsonKeys = listOf("gastrocnemius", "soleus", "tibialis", "calf", "leg_lower"),
            regionLabelAr = "سفلي",
            isFrontDefault = false,
            exercises = listOf(
                ExerciseItem(
                    id = "calf_raise",
                    nameAr = "رفع الكعبين",
                    phaseBadgeAr = "أساسي يومي",
                    targetLabelAr = "20 عدّة",
                    primaryMuscleId = "calves",
                    secondaryMuscleIds = emptyList(),
                    cuesAr = "اصعد على أمشاط القدمين بثبات وتوقف ثانية في الأعلى قبل النزول البطيء.",
                ),
            ),
        ),
    )

    fun findById(id: String?): MuscleGroupInfo? = allGroups.firstOrNull { it.id == id }

    /**
     * مطابقة أي اسم عقدة أو سجل تشريحي في ملف GLB/JSON مع مجموعة العضلات المقابلة له.
     */
    fun matchGroupIdForText(raw: String): String? {
        val normalized = raw.lowercase().replace('-', '_').replace(' ', '_')
        // الأولوية لمطابقة biceps_femoris قبل biceps العامة لتمييز الفخذ الخلفي عن الذراع
        if (normalized.contains("biceps_femoris") ||
            normalized.contains("semitendinosus") ||
            normalized.contains("semimembranosus") ||
            normalized.contains("hamstring")
        ) {
            return "hamstrings"
        }
        return allGroups.firstOrNull { group ->
            group.nodeKeywords.any { keyword -> normalized.contains(keyword) } ||
                group.jsonKeys.any { key -> normalized.contains(key) }
        }?.id
    }
}

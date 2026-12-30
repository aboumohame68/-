package com.example.model

/**
 * حالة تنزيل وتجهيز ملف المجسم ثلاثي الأبعاد (human-muscle-rig).
 */
sealed class ModelAssetState {
    data object Checking : ModelAssetState()

    data class Downloading(
        val progress: Float,
        val bytesRead: Long,
        val totalBytes: Long,
    ) : ModelAssetState()

    data class Extracting(
        val currentEntry: String = "",
    ) : ModelAssetState()

    data class Ready(
        val assets: LocalModelAssets,
    ) : ModelAssetState()

    data class Error(
        val reasonArabic: String,
        val technicalDetail: String,
    ) : ModelAssetState()
}

data class LocalModelAssets(
    val modelDirPath: String,
    val glbFilePath: String,
    val jsonFilePaths: List<String>,
    val modelSizeBytes: Long,
    val parsedMuscleCount: Int,
)

enum class GraphicsQuality(val labelAr: String, val descriptionAr: String) {
    HIGH(
        labelAr = "عالية الدقة",
        descriptionAr = "ضباب أحمر ديناميكي وإضاءة كاملة وحلقة التزام متوهجة",
    ),
    LIGHT(
        labelAr = "خفيفة للأداء",
        descriptionAr = "تعطيل المؤثرات الثقيلة لسلاسة أفضل على الهواتف الضعيفة",
    ),
}

data class ExerciseItem(
    val id: String,
    val nameAr: String,
    val phaseBadgeAr: String,
    val targetLabelAr: String,
    val primaryMuscleId: String,
    val secondaryMuscleIds: List<String> = emptyList(),
    val cuesAr: String,
)

data class MuscleGroupInfo(
    val id: String,
    val nameAr: String,
    val englishHint: String,
    val descriptionAr: String,
    val nodeKeywords: List<String>,
    val jsonKeys: List<String>,
    val regionLabelAr: String,
    val exercises: List<ExerciseItem>,
    val isFrontDefault: Boolean = true,
)

/**
 * سجل تشريحي مستخرج من ملف JSON المرفق مع حزمة human-muscle-rig.
 */
data class ParsedMuscleRecord(
    val id: String,
    val displayName: String,
    val groupName: String,
    val meshNames: List<String>,
)

data class ParsedMuscleCatalog(
    val sourceFileName: String,
    val records: List<ParsedMuscleRecord>,
    /** خريطة لربط معرّف المجموعة في التطبيق بأسماء العُقد/المجسمات الفعلية داخل ملف GLB. */
    val nodeNamesByMuscleGroup: Map<String, Set<String>>,
    /** جميع أسماء المجسمات/العُقد المعروفة كعضلات في JSON لتمييزها في وضع العضلات. */
    val allMuscleMeshNames: Set<String>,
) {
    val totalRecords: Int get() = records.size
}

package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.data.MuscleCatalog
import com.example.model.GraphicsQuality
import com.example.model.ParsedMuscleCatalog
import com.example.ui.theme.ContiplineThemes
import com.google.android.filament.MaterialInstance
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

/**
 * عارض المجسم ثلاثي الأبعاد الأصلي من GitHub (human-muscle-rig.glb) عبر SceneView + Filament.
 * يحافظ بالكامل على الشكل والألوان والمواد الأصلية للمجسم، ولا يغيّر `baseColorFactor` أبداً؛
 * يقتصر التأثير على إضاءة انبعاثية (emissive) للعضلة المستهدفة بلونها المميز فقط.
 */
@Composable
fun SceneViewMuscleViewport(
    glbFilePath: String,
    parsedCatalog: ParsedMuscleCatalog?,
    slowMotionEnabled: Boolean,
    primaryMuscleId: String?,
    secondaryMuscleIds: Set<String>,
    quality: GraphicsQuality,
    cameraResetToken: Int,
    onMuscleTapped: (String) -> Unit,
    onLoadError: (String) -> Unit,
    modifier: Modifier = Modifier,
    highlightIntensity: Float = 1.0f,
    orbitDistance: Float = 3.2f,
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val cameraNode = rememberCameraNode(engine)
    val cameraManipulator = key(cameraResetToken, orbitDistance) {
        rememberCameraManipulator(
            orbitHomePosition = Position(x = 0f, y = 1.0f, z = orbitDistance),
            targetPosition = Position(x = 0f, y = 0.9f, z = 0f),
        )
    }

    var modelInstance by remember(glbFilePath) { mutableStateOf<ModelInstance?>(null) }
    var slowYawDeg by remember(cameraResetToken) { mutableFloatStateOf(0f) }

    // تحميل ملف GLB من الذاكرة الداخلية إلى ByteBuffer بأمان في خيط خلفي
    LaunchedEffect(glbFilePath, modelLoader) {
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(glbFilePath)
                if (!file.exists() || file.length() < 12L) {
                    error("ملف المجسم غير موجود أو تالف في الذاكرة المحلية.")
                }
                val bytes = file.readBytes()
                ByteBuffer.wrap(bytes)
            }
        }
        val buffer = loaded.getOrElse { err ->
            onLoadError(err.message ?: "تعذّر قراءة ملف GLB من ذاكرة الهاتف.")
            return@LaunchedEffect
        }
        runCatching {
            modelLoader.createModelInstance(buffer)
        }.onSuccess { instance ->
            modelInstance = instance
        }.onFailure { err ->
            onLoadError("تعذّر تحميل المجسم عبر SceneView: ${err.message ?: "خطأ في Filament"}")
        }
    }

    // تطبيق العرض البطيء عبر تدوير هادئ للمجسم عندما يكون الخيار مفعّلاً
    LaunchedEffect(slowMotionEnabled) {
        while (slowMotionEnabled) {
            slowYawDeg = (slowYawDeg + if (quality == GraphicsQuality.HIGH) 0.45f else 0.75f) % 360f
            delay(if (quality == GraphicsQuality.HIGH) 16L else 32L)
        }
    }

    // الحفاظ على ألوان المجسم الأصلية وإضاءة العضلة المستهدفة بلونها المميز فقط
    LaunchedEffect(
        modelInstance,
        parsedCatalog,
        primaryMuscleId,
        secondaryMuscleIds,
        highlightIntensity,
    ) {
        val instance = modelInstance ?: return@LaunchedEffect
        applyOriginalPreservingHighlights(
            instance = instance,
            parsedCatalog = parsedCatalog,
            primaryMuscleId = primaryMuscleId,
            secondaryMuscleIds = secondaryMuscleIds,
            highlightIntensity = highlightIntensity.coerceIn(0.2f, 1.0f),
        )
    }

    val gestureListener = rememberOnGestureListener(
        onSingleTapConfirmed = { _, node ->
            val tappedName = node?.name ?: return@rememberOnGestureListener
            val matchedGroup = matchGroupUsingCatalog(tappedName, parsedCatalog)
            if (matchedGroup != null) {
                onMuscleTapped(matchedGroup)
            }
        },
    )

    SceneView(
        modifier = modifier.fillMaxSize(),
        engine = engine,
        modelLoader = modelLoader,
        cameraNode = cameraNode,
        cameraManipulator = cameraManipulator,
        onGestureListener = gestureListener,
    ) {
        modelInstance?.let { instance ->
            ModelNode(
                modelInstance = instance,
                scaleToUnits = 1.85f,
                centerOrigin = Position(x = 0f, y = -0.92f, z = 0f),
                rotation = Rotation(x = 0f, y = slowYawDeg, z = 0f),
            )
        }
    }
}

private fun matchGroupUsingCatalog(
    nodeName: String,
    catalog: ParsedMuscleCatalog?,
): String? {
    val clean = nodeName.lowercase().replace('-', '_').replace(' ', '_')
    if (catalog != null) {
        catalog.nodeNamesByMuscleGroup.forEach { (groupId, names) ->
            val hit = names.any { candidate ->
                val c = candidate.lowercase().replace('-', '_').replace(' ', '_')
                c.isNotBlank() && (clean == c || clean.contains(c) || c.contains(clean))
            }
            if (hit) return groupId
        }
    }
    return MuscleCatalog.matchGroupIdForText(nodeName)
}

/**
 * Keep every material's original GitHub baseColorFactor/texture untouched.
 * Apply only a clean signature-color emissive glow on targeted primary/secondary muscles.
 */
private fun applyOriginalPreservingHighlights(
    instance: ModelInstance,
    parsedCatalog: ParsedMuscleCatalog?,
    primaryMuscleId: String?,
    secondaryMuscleIds: Set<String>,
    highlightIntensity: Float,
) {
    val primaryTargets = primaryMuscleId?.let { id ->
        parsedCatalog?.nodeNamesByMuscleGroup?.get(id).orEmpty()
    }.orEmpty()
    val secondaryTargetsByGroup = secondaryMuscleIds.associateWith { id ->
        parsedCatalog?.nodeNamesByMuscleGroup?.get(id).orEmpty()
    }

    instance.materialInstances.forEach { mat ->
        val matName = runCatching { mat.name }.getOrDefault("")
        val normalized = matName.lowercase().replace('-', '_').replace(' ', '_')

        val matchedGroup = matchGroupUsingCatalog(matName, parsedCatalog)
        val isPrimary = primaryMuscleId != null && (
            matchedGroup == primaryMuscleId ||
                primaryTargets.any { normalized.contains(it.lowercase()) }
            )
        val secondaryGroup = if (!isPrimary) {
            when {
                matchedGroup != null && matchedGroup in secondaryMuscleIds -> matchedGroup
                else -> secondaryTargetsByGroup.entries.firstOrNull { (_, names) ->
                    names.any { normalized.contains(it.lowercase()) }
                }?.key
            }
        } else null

        when {
            isPrimary -> {
                val c = ContiplineThemes.muscleColor(primaryMuscleId)
                setEmissiveSafe(mat, c.red, c.green, c.blue, 0.78f * highlightIntensity)
            }
            secondaryGroup != null -> {
                val c = ContiplineThemes.muscleColor(secondaryGroup)
                setEmissiveSafe(mat, c.red, c.green, c.blue, 0.36f * highlightIntensity)
            }
            else -> {
                // Keep original GitHub colors untouched; simply clear any emissive glow.
                setEmissiveSafe(mat, 0f, 0f, 0f, 0f)
            }
        }
    }
}

private fun setEmissiveSafe(mat: MaterialInstance, r: Float, g: Float, b: Float, strength: Float) {
    runCatching {
        mat.setParameter("emissiveFactor", r * strength, g * strength, b * strength)
    }
}

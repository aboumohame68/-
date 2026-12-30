package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.MuscleCatalog
import com.example.model.GraphicsQuality
import com.example.model.ParsedMuscleCatalog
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
import kotlin.math.PI
import kotlin.math.sin

/**
 * عارض المجسم ثلاثي الأبعاد الأصلي من GitHub (human-muscle-rig.glb) عبر SceneView + Filament
 * داخل خلفية استوديو مضيئة رمادية-بيضاء مع نبض انبعاثي أحمر-برتقالي للعضلات المستهدفة.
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
    showMuscleTension: Boolean = true,
    orbitDistance: Float = 3.15f,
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
    var tensionPulse by remember { mutableFloatStateOf(0.8f) }

    // تحميل ملف GLB من الذاكرة الداخلية بأمان في خيط خلفي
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

    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isLifecycleResumed = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> false
                else -> lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // نبض توتر ديناميكي وتدوير اختياري بطيء (يتوقف تماماً في الخلفية)
    LaunchedEffect(slowMotionEnabled, showMuscleTension, quality, isLifecycleResumed) {
        if (!isLifecycleResumed) return@LaunchedEffect
        var tick = 0f
        val delayMs = when (quality) {
            GraphicsQuality.HIGH -> 24L
            GraphicsQuality.BALANCED -> 36L
            GraphicsQuality.LOW -> 56L
        }
        while (true) {
            if (slowMotionEnabled) {
                slowYawDeg = (slowYawDeg + 0.55f) % 360f
            }
            if (showMuscleTension) {
                tick += 0.14f
                tensionPulse = 0.62f + 0.38f * (0.5f + 0.5f * sin(tick * PI.toFloat() * 0.5f))
            } else {
                tensionPulse = 0f
            }
            delay(delayMs)
        }
    }

    // الحفاظ على ألوان المجسم الأصلية وإضافة توهّج انبعاثي أحمر-برتقالي نابض على العضلة المستهدفة
    LaunchedEffect(
        modelInstance,
        parsedCatalog,
        primaryMuscleId,
        secondaryMuscleIds,
        highlightIntensity,
        showMuscleTension,
        tensionPulse,
    ) {
        val instance = modelInstance ?: return@LaunchedEffect
        applyStudioTensionHighlights(
            instance = instance,
            parsedCatalog = parsedCatalog,
            primaryMuscleId = primaryMuscleId,
            secondaryMuscleIds = secondaryMuscleIds,
            highlightIntensity = if (showMuscleTension) (highlightIntensity * tensionPulse).coerceIn(0f, 1.0f) else 0f,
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF5F7FB), Color(0xFFE5ECF4), Color(0xFFD7E0EC)),
                ),
            ),
    ) {
        SceneView(
            modifier = Modifier.fillMaxSize(),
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
 * Preserves original GitHub baseColorFactor/texture untouched while adding a pulsing
 * red-orange emissive tension glow on primary muscles and soft amber on secondary muscles.
 */
private fun applyStudioTensionHighlights(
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
            isPrimary && highlightIntensity > 0.02f -> {
                // Vivid signal-orange / crimson tension pulse
                setEmissiveSafe(mat, 1.0f, 0.24f, 0.12f, 0.92f * highlightIntensity)
            }
            secondaryGroup != null && highlightIntensity > 0.02f -> {
                // Softer warm amber secondary heat tint
                setEmissiveSafe(mat, 0.96f, 0.62f, 0.05f, 0.42f * highlightIntensity)
            }
            else -> {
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

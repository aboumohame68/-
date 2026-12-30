package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.CameraPreset
import com.example.model.GraphicsQuality
import com.example.ui.threeD.BoxProp
import com.example.ui.threeD.ExercisePoseLibrary
import com.example.ui.threeD.RigPose
import com.example.ui.threeD.StudioCamera
import com.example.ui.threeD.Vec3
import com.example.ui.threeD.cameraAnglesForPreset
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private enum class MuscleZone {
    CHEST, BACK, SHOULDERS, ARMS, CORE, GLUTES, QUADS, HAMSTRINGS, CALVES, NONE
}

private data class DrawSegment(
    val start: Vec3,
    val end: Vec3,
    val radiusStart: Float,
    val radiusEnd: Float,
    val zone: MuscleZone,
    val isJointDark: Boolean = false,
    val isHead: Boolean = false,
    val isTorsoCore: Boolean = false,
    val isPelvisShorts: Boolean = false,
    val midDepth: Float = 0f,
)

/**
 * Bright light-gray-white 3D studio renderer for the sculpted articulated exercise coach.
 * Renders real perspective projection, depth sorting, 3-point lighting, surface props,
 * and dynamic pulsing muscle tension + animated micro-tear fiber striations.
 */
@Composable
fun ProceduralStudioCanvas(
    animationKey: String,
    primaryMuscleId: String,
    secondaryMuscleIds: Set<String>,
    cameraPreset: CameraPreset,
    cameraResetToken: Int,
    isPlaying: Boolean,
    slowMotion: Boolean,
    tempoSecondsPerRep: Float,
    showMuscleTension: Boolean,
    quality: GraphicsQuality,
    onPhaseChanged: (phaseLabelAr: String, tension: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFloorExercise = remember(animationKey) { ExercisePoseLibrary.isFloorAnimation(animationKey) }
    val presetTarget = remember(cameraPreset, isFloorExercise) {
        cameraAnglesForPreset(cameraPreset, isFloorExercise)
    }

    // Smooth camera state with drag-to-orbit offsets
    var yawDeg by remember(cameraResetToken) { mutableFloatStateOf(presetTarget.yawDeg) }
    var pitchDeg by remember(cameraResetToken) { mutableFloatStateOf(presetTarget.pitchDeg) }
    var distance by remember(cameraResetToken) { mutableFloatStateOf(presetTarget.distance) }
    var targetY by remember(cameraResetToken) { mutableFloatStateOf(presetTarget.targetY) }
    var userYawOffset by remember(cameraResetToken, cameraPreset) { mutableFloatStateOf(0f) }
    var userPitchOffset by remember(cameraResetToken, cameraPreset) { mutableFloatStateOf(0f) }
    var animPhase by remember(animationKey) { mutableFloatStateOf(0.08f) }

    // Lifecycle guard: stop 3D animation loop completely when app is backgrounded or screen leaves focus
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

    // Animation loop synced with tempo, slow motion (0.5x), lifecycle state, and GraphicsQuality
    LaunchedEffect(animationKey, isPlaying, slowMotion, tempoSecondsPerRep, quality, isLifecycleResumed) {
        if (!isLifecycleResumed) return@LaunchedEffect
        val frameDelayMs = when (quality) {
            GraphicsQuality.HIGH -> 16L
            GraphicsQuality.BALANCED -> 24L
            GraphicsQuality.LOW -> 40L
        }
        val effectiveDuration = tempoSecondsPerRep.coerceIn(1.6f, 6.0f) * if (slowMotion) 2.0f else 1.0f
        while (true) {
            // Smoothly ease camera toward selected preset + user orbit
            val goalYaw = presetTarget.yawDeg + userYawOffset
            val goalPitch = (presetTarget.pitchDeg + userPitchOffset).coerceIn(2f, 70f)
            yawDeg += (goalYaw - yawDeg) * 0.16f
            pitchDeg += (goalPitch - pitchDeg) * 0.16f
            distance += (presetTarget.distance - distance) * 0.14f
            targetY += (presetTarget.targetY - targetY) * 0.14f

            if (isPlaying) {
                animPhase = (animPhase + (frameDelayMs / 1000f) / effectiveDuration) % 1f
            }
            val pose = ExercisePoseLibrary.samplePose(animationKey, animPhase)
            onPhaseChanged(pose.phaseLabelAr, pose.tensionFactor)
            delay(frameDelayMs)
        }
    }

    val pose = remember(animationKey, animPhase) {
        ExercisePoseLibrary.samplePose(animationKey, animPhase)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(cameraResetToken, cameraPreset) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    userYawOffset -= dragAmount.x * 0.48f
                    userPitchOffset = (userPitchOffset + dragAmount.y * 0.30f).coerceIn(-18f, 45f)
                }
            },
    ) {
        val cam = StudioCamera(
            yawDeg = yawDeg,
            pitchDeg = pitchDeg,
            distance = distance,
            target = Vec3(0f, targetY, 0f),
            viewportWidth = size.width,
            viewportHeight = size.height,
        )

        // 1. Bright Gray-White Studio Cyclorama Backdrop
        drawStudioBackdrop()

        // 2. Perspective Studio Grid Floor
        drawStudioGrid(cam, quality)

        // 3. Context Props: Exercise Mat, Elevated Box, or Back Wall
        if (pose.showMat) drawExerciseMat(cam)
        pose.wallZ?.let { wz -> if (wz < 0f) drawStudioWall(cam, wz) }
        pose.elevatedBox?.let { box -> drawElevatedBox(cam, box) }

        // 4. Soft Ground Contact Shadow beneath Athlete
        drawContactShadow(cam, pose, quality)

        // 5. Sculpted Depth-Sorted 3D Athletic Figure + Tension & Micro-Tear Overlay
        drawSculptedAthlete(
            cam = cam,
            pose = pose,
            primaryMuscleId = primaryMuscleId,
            secondaryMuscleIds = secondaryMuscleIds,
            showMuscleTension = showMuscleTension,
            quality = quality,
            animPhase = animPhase,
        )

        // Draw front wall subtly translucent AFTER athlete when facing wall (+Z)
        pose.wallZ?.let { wz -> if (wz >= 0f) drawStudioWall(cam, wz, translucent = true) }
    }
}

private fun DrawScope.drawStudioBackdrop() {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF6F8FC),
                Color(0xFFEBEFF5),
                Color(0xFFDFE6F0),
                Color(0xFFD5DEE9),
            ),
        ),
    )
    // Soft overhead studio softbox glow
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x99FFFFFF), Color(0x00FFFFFF)),
            center = Offset(size.width * 0.5f, size.height * 0.22f),
            radius = max(size.width, size.height) * 0.65f,
        ),
    )
}

private fun DrawScope.drawStudioGrid(cam: StudioCamera, quality: GraphicsQuality) {
    val extent = if (quality == GraphicsQuality.LOW) 1.4f else 1.8f
    val step = if (quality == GraphicsQuality.LOW) 0.46f else 0.36f
    val count = (extent / step).toInt()

    for (i in -count..count) {
        val pos = i * step
        val isMajor = i == 0
        val alpha = if (isMajor) 0.34f else if (quality == GraphicsQuality.HIGH) 0.20f else 0.14f
        val color = if (isMajor) Color(0xFF7B8CA3).copy(alpha = alpha) else Color(0xFF8EA0B8).copy(alpha = alpha)
        val stroke = if (isMajor) 1.8f else 1.1f

        val x0 = cam.project(Vec3(pos, 0f, -extent))
        val x1 = cam.project(Vec3(pos, 0f, extent))
        drawLine(color, x0.offset, x1.offset, strokeWidth = stroke)

        val z0 = cam.project(Vec3(-extent, 0f, pos))
        val z1 = cam.project(Vec3(extent, 0f, pos))
        drawLine(color, z0.offset, z1.offset, strokeWidth = stroke)
    }

    // Subtle circular studio floor ring around athlete
    val ringPts = if (quality == GraphicsQuality.LOW) 24 else 40
    val r = 0.88f
    for (i in 0 until ringPts) {
        val a0 = (i.toFloat() / ringPts) * 2f * PI.toFloat()
        val a1 = ((i + 1).toFloat() / ringPts) * 2f * PI.toFloat()
        val p0 = cam.project(Vec3(cos(a0) * r, 0.002f, sin(a0) * r)).offset
        val p1 = cam.project(Vec3(cos(a1) * r, 0.002f, sin(a1) * r)).offset
        drawLine(Color(0xFF7D8FA7).copy(alpha = 0.26f), p0, p1, strokeWidth = 1.6f)
    }
}

private fun DrawScope.drawExerciseMat(cam: StudioCamera) {
    val corners = listOf(
        cam.project(Vec3(-0.44f, 0.008f, -0.96f)).offset,
        cam.project(Vec3(0.44f, 0.008f, -0.96f)).offset,
        cam.project(Vec3(0.44f, 0.008f, 0.96f)).offset,
        cam.project(Vec3(-0.44f, 0.008f, 0.96f)).offset,
    )
    val path = Path().apply {
        moveTo(corners[0].x, corners[0].y)
        corners.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(path, color = Color(0xFF2B3340).copy(alpha = 0.90f))
    drawPath(path, color = Color(0xFFC8F135).copy(alpha = 0.52f), style = Stroke(width = 2.0f))
}

private fun DrawScope.drawStudioWall(cam: StudioCamera, wallZ: Float, translucent: Boolean = false) {
    val w = 0.92f
    val h = 1.85f
    val pts = listOf(
        cam.project(Vec3(-w, 0f, wallZ)).offset,
        cam.project(Vec3(w, 0f, wallZ)).offset,
        cam.project(Vec3(w, h, wallZ)).offset,
        cam.project(Vec3(-w, h, wallZ)).offset,
    )
    val path = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        pts.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    val fillAlpha = if (translucent) 0.14f else 0.42f
    drawPath(path, color = Color(0xFFB6C5D8).copy(alpha = fillAlpha))
    drawPath(path, color = Color(0xFF6B7C93).copy(alpha = if (translucent) 0.30f else 0.55f), style = Stroke(width = 2.0f))
}

private fun DrawScope.drawElevatedBox(cam: StudioCamera, box: BoxProp) {
    val cx = box.center.x
    val cy = box.center.y
    val cz = box.center.z
    val hx = box.halfX
    val hy = box.halfY
    val hz = box.halfZ

    val p0 = Vec3(cx - hx, cy - hy, cz - hz)
    val p1 = Vec3(cx + hx, cy - hy, cz - hz)
    val p2 = Vec3(cx + hx, cy - hy, cz + hz)
    val p3 = Vec3(cx - hx, cy - hy, cz + hz)
    val t0 = Vec3(cx - hx, cy + hy, cz - hz)
    val t1 = Vec3(cx + hx, cy + hy, cz - hz)
    val t2 = Vec3(cx + hx, cy + hy, cz + hz)
    val t3 = Vec3(cx - hx, cy + hy, cz + hz)

    fun quad(a: Vec3, b: Vec3, c: Vec3, d: Vec3, fill: Color) {
        val pa = cam.project(a).offset
        val pb = cam.project(b).offset
        val pc = cam.project(c).offset
        val pd = cam.project(d).offset
        val path = Path().apply {
            moveTo(pa.x, pa.y)
            lineTo(pb.x, pb.y)
            lineTo(pc.x, pc.y)
            lineTo(pd.x, pd.y)
            close()
        }
        drawPath(path, color = fill)
        drawPath(path, color = Color(0xFF28303D).copy(alpha = 0.25f), style = Stroke(width = 1.2f))
    }

    quad(p0, p1, t1, t0, Color(0xFF475365))
    quad(p2, p3, t3, t2, Color(0xFF566479))
    quad(p1, p2, t2, t1, Color(0xFF4E5B6E))
    quad(p3, p0, t0, t3, Color(0xFF414C5C))
    quad(t0, t1, t2, t3, Color(0xFF707F96))
}

private fun DrawScope.drawContactShadow(cam: StudioCamera, pose: RigPose, quality: GraphicsQuality) {
    val com = Vec3(
        x = (pose.pelvis.x + pose.chest.x) * 0.5f,
        y = 0.01f,
        z = (pose.pelvis.z + pose.ankleL.z + pose.ankleR.z) / 3f,
    )
    val heightFactor = (1f - (pose.pelvis.y - 0.15f) * 0.26f).coerceIn(0.45f, 1.0f)
    val spreadX = if (pose.isFloorExercise) 0.58f else 0.44f
    val spreadZ = if (pose.isFloorExercise) 0.72f else 0.44f
    val centerProj = cam.project(com)
    val rx = centerProj.scale * spreadX * heightFactor
    val ry = centerProj.scale * spreadZ * heightFactor * 0.36f
    val topLeft = Offset(centerProj.offset.x - rx, centerProj.offset.y - ry)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF26303D).copy(alpha = if (quality == GraphicsQuality.LOW) 0.18f else 0.28f * heightFactor),
                Color.Transparent,
            ),
            center = centerProj.offset,
            radius = max(rx, ry).coerceAtLeast(1f),
        ),
        topLeft = topLeft,
        size = Size(rx * 2f, ry * 2f),
    )
}

private fun DrawScope.drawSculptedAthlete(
    cam: StudioCamera,
    pose: RigPose,
    primaryMuscleId: String,
    secondaryMuscleIds: Set<String>,
    showMuscleTension: Boolean,
    quality: GraphicsQuality,
    animPhase: Float,
) {
    val segments = buildList {
        // Legs (thighs, calves, feet)
        add(DrawSegment(pose.hipL, pose.kneeL, 0.088f, 0.068f, MuscleZone.QUADS))
        add(DrawSegment(pose.hipR, pose.kneeR, 0.088f, 0.068f, MuscleZone.QUADS))
        // Subtle hamstring companion strip slightly back for rear visibility
        val hamOff = Vec3(0f, 0f, -0.025f)
        add(DrawSegment(pose.hipL + hamOff, pose.kneeL + hamOff * 0.7f, 0.066f, 0.052f, MuscleZone.HAMSTRINGS))
        add(DrawSegment(pose.hipR + hamOff, pose.kneeR + hamOff * 0.7f, 0.066f, 0.052f, MuscleZone.HAMSTRINGS))

        add(DrawSegment(pose.kneeL, pose.ankleL, 0.064f, 0.044f, MuscleZone.CALVES))
        add(DrawSegment(pose.kneeR, pose.ankleR, 0.064f, 0.044f, MuscleZone.CALVES))
        add(DrawSegment(pose.ankleL, pose.toeL, 0.044f, 0.036f, MuscleZone.NONE, isJointDark = true))
        add(DrawSegment(pose.ankleR, pose.toeR, 0.044f, 0.036f, MuscleZone.NONE, isJointDark = true))

        // Pelvis / Glutes / Athletic shorts block
        add(DrawSegment(pose.hipL, pose.hipR, 0.095f, 0.095f, MuscleZone.GLUTES, isPelvisShorts = true))
        add(DrawSegment(pose.pelvis, Vec3.lerp(pose.pelvis, pose.chest, 0.50f), 0.132f, 0.125f, MuscleZone.CORE, isTorsoCore = true))

        // Ribcage / Chest / Back
        add(DrawSegment(Vec3.lerp(pose.pelvis, pose.chest, 0.48f), pose.chest, 0.132f, 0.158f, MuscleZone.CHEST, isTorsoCore = true))
        // Back highlight anchor
        add(DrawSegment(Vec3.lerp(pose.pelvis, pose.chest, 0.52f) - pose.facingHint * 0.045f, pose.chest - pose.facingHint * 0.050f, 0.115f, 0.145f, MuscleZone.BACK))

        // Clavicle / Upper shoulder bar
        add(DrawSegment(pose.shoulderL, pose.shoulderR, 0.082f, 0.082f, MuscleZone.SHOULDERS))

        // Arms (delts -> upper arms -> forearms -> hands)
        add(DrawSegment(pose.shoulderL, pose.elbowL, 0.058f, 0.048f, MuscleZone.ARMS))
        add(DrawSegment(pose.shoulderR, pose.elbowR, 0.058f, 0.048f, MuscleZone.ARMS))
        add(DrawSegment(pose.elbowL, pose.wristL, 0.046f, 0.034f, MuscleZone.ARMS))
        add(DrawSegment(pose.elbowR, pose.wristR, 0.046f, 0.034f, MuscleZone.ARMS))

        // Neck & Head
        add(DrawSegment(pose.chest, pose.neck, 0.058f, 0.050f, MuscleZone.NONE))
        add(DrawSegment(pose.neck, pose.head, 0.095f, 0.102f, MuscleZone.NONE, isHead = true))
    }.map { seg ->
        val mid = (seg.start + seg.end) * 0.5f
        seg.copy(midDepth = cam.project(mid).depth)
    }.sortedByDescending { it.midDepth } // Painter's algorithm: farthest first!

    val primaryZone = muscleIdToZone(primaryMuscleId)
    val secondaryZones = secondaryMuscleIds.map { muscleIdToZone(it) }.toSet()
    val pulse = (0.5f + 0.5f * sin(animPhase * 4f * PI.toFloat()))
    val effectiveTension = (pose.tensionFactor * (0.78f + 0.22f * pulse)).coerceIn(0f, 1f)

    segments.forEach { seg ->
        val pA = cam.project(seg.start)
        val pB = cam.project(seg.end)
        val strokeAvg = ((seg.radiusStart + seg.radiusEnd) * 0.5f) * ((pA.scale + pB.scale) * 0.5f) * 1.92f
        val isPrimary = showMuscleTension && seg.zone == primaryZone && seg.zone != MuscleZone.NONE
        val isSecondary = showMuscleTension && !isPrimary && seg.zone in secondaryZones && seg.zone != MuscleZone.NONE

        if (seg.isHead) {
            drawHead(cam, seg, pB)
            return@forEach
        }

        // Base sculpted athletic color
        val baseColor = when {
            seg.isPelvisShorts -> Color(0xFF2B3444)
            seg.isJointDark -> Color(0xFF394252)
            isPrimary -> lerp(Color(0xFFFF7849), Color(0xFFE01E24), effectiveTension)
            isSecondary -> lerp(Color(0xFFD5A96A), Color(0xFFF59E0B), effectiveTension * 0.85f)
            else -> Color(0xFFC2CCD9)
        }
        val shadeColor = when {
            seg.isPelvisShorts || seg.isJointDark -> Color(0xFF1B222D)
            isPrimary -> lerp(Color(0xFFAD2815), Color(0xFF7D0D14), effectiveTension)
            isSecondary -> Color(0xFFB46B0E)
            else -> Color(0xFF7D8C9F)
        }
        val highlightColor = when {
            seg.isPelvisShorts || seg.isJointDark -> Color(0xFF566275)
            isPrimary -> Color(0xFFFFCEB0)
            isSecondary -> Color(0xFFFFE5B4)
            else -> Color(0xFFF5F8FC)
        }

        // Outer tension glow aura for primary muscle
        if (isPrimary) {
            drawLine(
                color = Color(0xFFFF3D1F).copy(alpha = (0.16f + 0.24f * effectiveTension)),
                start = pA.offset,
                end = pB.offset,
                strokeWidth = strokeAvg * 1.52f,
                cap = StrokeCap.Round,
            )
        } else if (isSecondary) {
            drawLine(
                color = Color(0xFFF59E0B).copy(alpha = 0.14f * effectiveTension),
                start = pA.offset,
                end = pB.offset,
                strokeWidth = strokeAvg * 1.32f,
                cap = StrokeCap.Round,
            )
        }

        // Soft ambient drop rim behind limb for depth separation on light studio
        drawLine(
            color = shadeColor.copy(alpha = 0.96f),
            start = pA.offset + Offset(strokeAvg * 0.06f, strokeAvg * 0.08f),
            end = pB.offset + Offset(strokeAvg * 0.06f, strokeAvg * 0.08f),
            strokeWidth = strokeAvg * 1.03f,
            cap = StrokeCap.Round,
        )

        // Core sculpted limb fill
        drawLine(
            color = baseColor,
            start = pA.offset,
            end = pB.offset,
            strokeWidth = strokeAvg,
            cap = StrokeCap.Round,
        )

        // Key specular highlight offset toward top-left softbox light
        val specWidth = (strokeAvg * 0.34f).coerceAtLeast(1.5f)
        drawLine(
            color = highlightColor.copy(alpha = if (isPrimary) 0.50f else 0.62f),
            start = pA.offset - Offset(strokeAvg * 0.16f, strokeAvg * 0.16f),
            end = pB.offset - Offset(strokeAvg * 0.16f, strokeAvg * 0.16f),
            strokeWidth = specWidth,
            cap = StrokeCap.Round,
        )

        // Animated Muscle Fibers & Micro-Tear Striation Lines on Primary Muscle
        if (isPrimary && quality != GraphicsQuality.LOW) {
            drawMuscleTensionFibersAndTears(
                pA = pA.offset,
                pB = pB.offset,
                width = strokeAvg,
                tension = effectiveTension,
                animPhase = animPhase,
                highDetail = quality == GraphicsQuality.HIGH,
            )
        }
    }

    // Crisp metallic studio joint spheres on shoulders/elbows/knees for clean silhouette readability
    listOf(pose.shoulderL, pose.shoulderR, pose.elbowL, pose.elbowR, pose.kneeL, pose.kneeR).forEach { j ->
        val p = cam.project(j)
        val r = (p.scale * 0.044f).coerceAtLeast(3f)
        val isActive = showMuscleTension && (
            (primaryZone == MuscleZone.SHOULDERS && (j == pose.shoulderL || j == pose.shoulderR)) ||
                (primaryZone == MuscleZone.ARMS && (j == pose.elbowL || j == pose.elbowR)) ||
                ((primaryZone == MuscleZone.QUADS || primaryZone == MuscleZone.HAMSTRINGS) && (j == pose.kneeL || j == pose.kneeR))
            )
        drawCircle(
            color = if (isActive) Color(0xFFFF5A26) else Color(0xFF475366),
            radius = r,
            center = p.offset,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = r * 0.42f,
            center = p.offset - Offset(r * 0.25f, r * 0.25f),
        )
    }
}

private fun DrawScope.drawHead(cam: StudioCamera, seg: DrawSegment, pHead: com.example.ui.threeD.ProjectedPoint) {
    val radius = (pHead.scale * seg.radiusEnd * 1.05f).coerceAtLeast(8f)
    // Drop shade
    drawCircle(
        color = Color(0xFF6B7B90),
        radius = radius * 1.02f,
        center = pHead.offset + Offset(radius * 0.08f, radius * 0.10f),
    )
    // Main sculpted matte head sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF3F6FB), Color(0xFFBCC7D6), Color(0xFF7D8C9F)),
            center = pHead.offset - Offset(radius * 0.30f, radius * 0.32f),
            radius = radius * 1.45f,
        ),
        radius = radius,
        center = pHead.offset,
    )
    // Sleek dark athletic visor band indicating forward gaze direction
    val faceTip = cam.project(seg.end + Vec3(0f, 0.01f, 0.095f)).offset
    val gazeOffset = (faceTip - pHead.offset)
    val visorCenter = pHead.offset + gazeOffset * 0.65f
    if (gazeOffset.getDistance() > 1f) {
        drawCircle(
            color = Color(0xFF1F2733),
            radius = radius * 0.28f,
            center = visorCenter,
        )
        drawCircle(
            color = Color(0xFFC8F135),
            radius = radius * 0.10f,
            center = visorCenter,
        )
    }
}

/**
 * Draws striated muscle fiber bundles + pulsing branching micro-tear crack lines
 * across the active primary muscle belly, intensifying with real exercise tension.
 */
private fun DrawScope.drawMuscleTensionFibersAndTears(
    pA: Offset,
    pB: Offset,
    width: Float,
    tension: Float,
    animPhase: Float,
    highDetail: Boolean,
) {
    val dx = pB.x - pA.x
    val dy = pB.y - pA.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy)
    if (len < 10f) return
    val ux = dx / len
    val uy = dy / len
    val nx = -uy
    val ny = ux

    val fiberCount = if (highDetail) 4 else 2
    val fiberAlpha = (0.28f + 0.52f * tension).coerceIn(0f, 0.85f)
    for (i in 0 until fiberCount) {
        val ratio = if (fiberCount == 1) 0f else (i.toFloat() / (fiberCount - 1) - 0.5f)
        val lat = ratio * width * 0.52f
        val start = Offset(pA.x + ux * len * 0.14f + nx * lat, pA.y + uy * len * 0.14f + ny * lat)
        val end = Offset(pA.x + ux * len * 0.86f + nx * lat, pA.y + uy * len * 0.86f + ny * lat)
        drawLine(
            color = Color(0xFFFFE5D4).copy(alpha = fiberAlpha * 0.65f),
            start = start,
            end = end,
            strokeWidth = (width * 0.045f).coerceIn(1.0f, 2.2f),
            cap = StrokeCap.Round,
        )
    }

    // Branching micro-tear fracture lines peaking during high contraction / eccentric load
    if (tension > 0.34f) {
        val tearIntensity = ((tension - 0.34f) / 0.66f).coerceIn(0f, 1f)
        val tearCount = if (highDetail) 3 else 2
        val shimmer = 0.72f + 0.28f * sin(animPhase * 6f * PI.toFloat())
        for (t in 0 until tearCount) {
            val anchorRatio = 0.28f + t * 0.22f
            val anchor = Offset(pA.x + ux * len * anchorRatio, pA.y + uy * len * anchorRatio)
            val zig = Path().apply {
                val span = width * (0.28f + 0.18f * tearIntensity)
                moveTo(anchor.x - nx * span, anchor.y - ny * span)
                lineTo(anchor.x + ux * 4f - nx * span * 0.3f, anchor.y + uy * 4f - ny * span * 0.3f)
                lineTo(anchor.x - ux * 3f + nx * span * 0.25f, anchor.y - uy * 3f + ny * span * 0.25f)
                lineTo(anchor.x + nx * span, anchor.y + ny * span)
            }
            // Glow halo
            drawPath(
                path = zig,
                color = Color(0xFFFF401A).copy(alpha = tearIntensity * 0.65f * shimmer),
                style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            // Crisp hot core tear line
            drawPath(
                path = zig,
                color = Color(0xFFFFF4E6).copy(alpha = tearIntensity * 0.92f * shimmer),
                style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

private fun muscleIdToZone(id: String): MuscleZone = when (id.lowercase()) {
    "chest" -> MuscleZone.CHEST
    "back" -> MuscleZone.BACK
    "shoulders" -> MuscleZone.SHOULDERS
    "arms" -> MuscleZone.ARMS
    "core", "abs" -> MuscleZone.CORE
    "glutes" -> MuscleZone.GLUTES
    "quads", "legs" -> MuscleZone.QUADS
    "hamstrings" -> MuscleZone.HAMSTRINGS
    "calves" -> MuscleZone.CALVES
    else -> MuscleZone.NONE
}

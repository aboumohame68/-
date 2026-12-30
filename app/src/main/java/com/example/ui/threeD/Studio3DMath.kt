package com.example.ui.threeD

import androidx.compose.ui.geometry.Offset
import com.example.model.CameraPreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    operator fun unaryMinus() = Vec3(-x, -y, -z)

    fun dot(o: Vec3): Float = x * o.x + y * o.y + z * o.z

    fun cross(o: Vec3): Vec3 = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x,
    )

    fun length(): Float = sqrt(x * x + y * y + z * z)

    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-5f) Vec3(x / len, y / len, z / len) else Vec3(0f, 1f, 0f)
    }

    companion object {
        val ZERO = Vec3(0f, 0f, 0f)
        val UP = Vec3(0f, 1f, 0f)

        fun lerp(a: Vec3, b: Vec3, t: Float): Vec3 = Vec3(
            a.x + (b.x - a.x) * t,
            a.y + (b.y - a.y) * t,
            a.z + (b.z - a.z) * t,
        )
    }
}

data class CameraAngles(
    val yawDeg: Float,
    val pitchDeg: Float,
    val distance: Float,
    val targetY: Float,
)

fun cameraAnglesForPreset(preset: CameraPreset, isFloorPose: Boolean): CameraAngles = when (preset) {
    CameraPreset.FRONT -> CameraAngles(yawDeg = 0f, pitchDeg = if (isFloorPose) 16f else 10f, distance = 3.25f, targetY = if (isFloorPose) 0.42f else 0.90f)
    CameraPreset.SIDE -> CameraAngles(yawDeg = 88f, pitchDeg = if (isFloorPose) 12f else 8f, distance = 3.15f, targetY = if (isFloorPose) 0.38f else 0.88f)
    CameraPreset.THREE_QUARTER -> CameraAngles(yawDeg = 38f, pitchDeg = if (isFloorPose) 22f else 14f, distance = 3.30f, targetY = if (isFloorPose) 0.42f else 0.90f)
    CameraPreset.LOW_FLOOR -> CameraAngles(yawDeg = 62f, pitchDeg = 6f, distance = 2.85f, targetY = 0.28f)
    CameraPreset.TOP_ANGLED -> CameraAngles(yawDeg = 32f, pitchDeg = 52f, distance = 3.35f, targetY = if (isFloorPose) 0.26f else 0.72f)
}

data class ProjectedPoint(
    val offset: Offset,
    val depth: Float, // positive = in front of camera
    val scale: Float, // screen px per world meter
)

class StudioCamera(
    yawDeg: Float,
    pitchDeg: Float,
    val distance: Float,
    val target: Vec3,
    val viewportWidth: Float,
    val viewportHeight: Float,
) {
    private val yawRad = yawDeg * (PI.toFloat() / 180f)
    private val pitchRad = pitchDeg.coerceIn(-8f, 76f) * (PI.toFloat() / 180f)

    val eye: Vec3 = Vec3(
        x = target.x + distance * cos(pitchRad) * sin(yawRad),
        y = target.y + distance * sin(pitchRad),
        z = target.z + distance * cos(pitchRad) * cos(yawRad),
    )

    private val forward: Vec3 = (target - eye).normalized()
    private val right: Vec3 = forward.cross(Vec3.UP).normalized()
    private val up: Vec3 = right.cross(forward).normalized()
    private val focalPx: Float = min(viewportWidth, viewportHeight) * 1.18f
    private val cx = viewportWidth * 0.5f
    private val cy = viewportHeight * 0.53f

    fun project(world: Vec3): ProjectedPoint {
        val rel = world - eye
        val camX = rel.dot(right)
        val camY = rel.dot(up)
        val camZ = rel.dot(forward).coerceAtLeast(0.15f)
        val scale = focalPx / camZ
        return ProjectedPoint(
            offset = Offset(cx + camX * scale, cy - camY * scale),
            depth = camZ,
            scale = scale,
        )
    }

    fun directionToEye(world: Vec3): Vec3 = (eye - world).normalized()
}

data class BoxProp(
    val center: Vec3,
    val halfX: Float,
    val halfY: Float,
    val halfZ: Float,
)

/**
 * Full articulated 3D skeleton frame produced by every exercise animation.
 * Coordinate system: +Y up, +Z toward front camera, +X figure's left when facing +Z.
 * Ground floor is y = 0.0f.
 */
data class RigPose(
    val pelvis: Vec3,
    val chest: Vec3,
    val neck: Vec3,
    val head: Vec3,
    val shoulderL: Vec3,
    val shoulderR: Vec3,
    val elbowL: Vec3,
    val elbowR: Vec3,
    val wristL: Vec3,
    val wristR: Vec3,
    val hipL: Vec3,
    val hipR: Vec3,
    val kneeL: Vec3,
    val kneeR: Vec3,
    val ankleL: Vec3,
    val ankleR: Vec3,
    val toeL: Vec3,
    val toeR: Vec3,
    val tensionFactor: Float,
    val phaseLabelAr: String,
    val isFloorExercise: Boolean = false,
    val showMat: Boolean = false,
    val wallZ: Float? = null,
    val elevatedBox: BoxProp? = null,
    val facingHint: Vec3 = Vec3(0f, 0f, 1f),
    val bodyYawHintRad: Float = 0f,
)

/**
 * Smooth cosine cycle 0 -> 1 -> 0 over normalized phase p in [0, 1).
 */
fun smoothPulse(phase: Float): Float {
    val p = phase - kotlin.math.floor(phase)
    return 0.5f - 0.5f * cos(p * 2f * PI.toFloat())
}

/**
 * Asymmetric rep curve with slight hold at peak contraction for realistic coaching cadence.
 */
fun repWave(phase: Float): Float {
    val p = phase - kotlin.math.floor(phase)
    return when {
        p < 0.42f -> {
            val t = p / 0.42f
            t * t * (3f - 2f * t)
        }
        p < 0.56f -> 1f
        else -> {
            val t = (p - 0.56f) / 0.44f
            1f - t * t * (3f - 2f * t)
        }
    }
}

fun repPhaseLabel(phase: Float, downLabel: String = "نزول متحكم", holdLabel: String = "ثبات وانقباض", upLabel: String = "دفع وصعود"): String {
    val p = phase - kotlin.math.floor(phase)
    return when {
        p < 0.42f -> downLabel
        p < 0.56f -> holdLabel
        else -> upLabel
    }
}

/**
 * Analytical two-bone inverse kinematics solver so knees and elbows stay naturally bent
 * and never stretch/dislocate during push-ups, squats, lunges, or floor work.
 */
fun solveTwoBoneIK(
    root: Vec3,
    target: Vec3,
    lenA: Float,
    lenB: Float,
    poleDir: Vec3,
): Vec3 {
    val diff = target - root
    val maxReach = (lenA + lenB) * 0.992f
    val minReach = kotlin.math.abs(lenA - lenB) + 0.02f
    val dist = diff.length().coerceIn(minReach, maxReach)
    val dir = diff.normalized()

    // Orthogonalize pole direction relative to limb axis
    val poleOrtho = (poleDir - dir * poleDir.dot(dir)).normalized()
    val cosA = ((lenA * lenA + dist * dist - lenB * lenB) / (2f * lenA * dist)).coerceIn(-1f, 1f)
    val sinA = sqrt(max(0f, 1f - cosA * cosA))
    return root + dir * (lenA * cosA) + poleOrtho * (lenA * sinA)
}

fun rotateAroundY(v: Vec3, angleRad: Float): Vec3 {
    val c = cos(angleRad)
    val s = sin(angleRad)
    return Vec3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c)
}

fun rotateAroundX(v: Vec3, angleRad: Float): Vec3 {
    val c = cos(angleRad)
    val s = sin(angleRad)
    return Vec3(v.x, v.y * c - v.z * s, v.y * s + v.z * c)
}

fun rotateAroundZ(v: Vec3, angleRad: Float): Vec3 {
    val c = cos(angleRad)
    val s = sin(angleRad)
    return Vec3(v.x * c - v.y * s, v.x * s + v.y * c, v.z)
}

/**
 * Helper to construct a symmetric standing rig from pelvis/torso bend and explicit hand/foot targets.
 */
fun buildStandingRig(
    pelvis: Vec3,
    torsoTiltForwardRad: Float = 0f,
    torsoTwistRad: Float = 0f,
    torsoSideBendRad: Float = 0f,
    handL: Vec3,
    handR: Vec3,
    footL: Vec3,
    footR: Vec3,
    elbowPoleL: Vec3 = Vec3(0.7f, -0.4f, -0.5f),
    elbowPoleR: Vec3 = Vec3(-0.7f, -0.4f, -0.5f),
    kneePoleL: Vec3 = Vec3(0.18f, 0.0f, 1.0f),
    kneePoleR: Vec3 = Vec3(-0.18f, 0.0f, 1.0f),
    toeOffsetL: Vec3 = Vec3(0f, -0.02f, 0.14f),
    toeOffsetR: Vec3 = Vec3(0f, -0.02f, 0.14f),
    tensionFactor: Float,
    phaseLabelAr: String,
    wallZ: Float? = null,
    elevatedBox: BoxProp? = null,
    showMat: Boolean = false,
    isFloorExercise: Boolean = false,
): RigPose {
    fun orientTorso(local: Vec3): Vec3 {
        var r = rotateAroundY(local, torsoTwistRad)
        r = rotateAroundZ(r, torsoSideBendRad)
        r = rotateAroundX(r, torsoTiltForwardRad)
        return r
    }

    val chest = pelvis + orientTorso(Vec3(0f, 0.42f, 0f))
    val neck = pelvis + orientTorso(Vec3(0f, 0.54f, 0f))
    val head = pelvis + orientTorso(Vec3(0f, 0.72f, 0.01f))
    val shoulderL = pelvis + orientTorso(Vec3(0.20f, 0.47f, 0f))
    val shoulderR = pelvis + orientTorso(Vec3(-0.20f, 0.47f, 0f))
    val hipL = pelvis + Vec3(0.10f, -0.02f, 0f)
    val hipR = pelvis + Vec3(-0.10f, -0.02f, 0f)

    val elbowL = solveTwoBoneIK(shoulderL, handL, 0.28f, 0.27f, elbowPoleL)
    val elbowR = solveTwoBoneIK(shoulderR, handR, 0.28f, 0.27f, elbowPoleR)
    val kneeL = solveTwoBoneIK(hipL, footL, 0.42f, 0.41f, kneePoleL)
    val kneeR = solveTwoBoneIK(hipR, footR, 0.42f, 0.41f, kneePoleR)

    return RigPose(
        pelvis = pelvis,
        chest = chest,
        neck = neck,
        head = head,
        shoulderL = shoulderL,
        shoulderR = shoulderR,
        elbowL = elbowL,
        elbowR = elbowR,
        wristL = handL,
        wristR = handR,
        hipL = hipL,
        hipR = hipR,
        kneeL = kneeL,
        kneeR = kneeR,
        ankleL = footL,
        ankleR = footR,
        toeL = footL + toeOffsetL,
        toeR = footR + toeOffsetR,
        tensionFactor = tensionFactor.coerceIn(0f, 1f),
        phaseLabelAr = phaseLabelAr,
        isFloorExercise = isFloorExercise,
        showMat = showMat,
        wallZ = wallZ,
        elevatedBox = elevatedBox,
        facingHint = orientTorso(Vec3(0f, 0f, 1f)).normalized(),
    )
}

/**
 * Helper to construct prone/plank poses facing +Z (head toward +Z, feet toward -Z) with floor at y=0.
 */
fun buildProneLineRig(
    shoulderCenter: Vec3,
    hipCenter: Vec3,
    handL: Vec3,
    handR: Vec3,
    footL: Vec3,
    footR: Vec3,
    elbowPoleL: Vec3 = Vec3(0.75f, 0.5f, -0.45f),
    elbowPoleR: Vec3 = Vec3(-0.75f, 0.5f, -0.45f),
    kneeLOverride: Vec3? = null,
    kneeROverride: Vec3? = null,
    kneePoleL: Vec3 = Vec3(0.1f, -0.9f, 0.1f),
    kneePoleR: Vec3 = Vec3(-0.1f, -0.9f, 0.1f),
    headLiftY: Float = 0.0f,
    tensionFactor: Float,
    phaseLabelAr: String,
    elevatedBox: BoxProp? = null,
    showMat: Boolean = true,
): RigPose {
    val spineDir = (shoulderCenter - hipCenter).normalized()
    val sideAxis = Vec3(1f, 0f, 0f)
    val upAxis = spineDir.cross(sideAxis).normalized().let { if (it.y < 0f) -it else it }

    val chest = Vec3.lerp(hipCenter, shoulderCenter, 0.80f)
    val neck = shoulderCenter + spineDir * 0.11f + Vec3(0f, headLiftY * 0.5f, 0f)
    val head = shoulderCenter + spineDir * 0.28f + Vec3(0f, headLiftY, 0f)
    val shoulderL = shoulderCenter + sideAxis * 0.20f
    val shoulderR = shoulderCenter - sideAxis * 0.20f
    val hipL = hipCenter + sideAxis * 0.105f
    val hipR = hipCenter - sideAxis * 0.105f

    val elbowL = solveTwoBoneIK(shoulderL, handL, 0.28f, 0.27f, elbowPoleL)
    val elbowR = solveTwoBoneIK(shoulderR, handR, 0.28f, 0.27f, elbowPoleR)
    val kneeL = kneeLOverride ?: solveTwoBoneIK(hipL, footL, 0.42f, 0.41f, kneePoleL)
    val kneeR = kneeROverride ?: solveTwoBoneIK(hipR, footR, 0.42f, 0.41f, kneePoleR)

    return RigPose(
        pelvis = hipCenter,
        chest = chest,
        neck = neck,
        head = head,
        shoulderL = shoulderL,
        shoulderR = shoulderR,
        elbowL = elbowL,
        elbowR = elbowR,
        wristL = handL,
        wristR = handR,
        hipL = hipL,
        hipR = hipR,
        kneeL = kneeL,
        kneeR = kneeR,
        ankleL = footL,
        ankleR = footR,
        toeL = footL + Vec3(0f, -0.04f, -0.08f),
        toeR = footR + Vec3(0f, -0.04f, -0.08f),
        tensionFactor = tensionFactor.coerceIn(0f, 1f),
        phaseLabelAr = phaseLabelAr,
        isFloorExercise = true,
        showMat = showMat,
        elevatedBox = elevatedBox,
        facingHint = -upAxis,
    )
}

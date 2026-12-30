package com.example.ui.threeD

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Explicit 1-to-1 animated poses for all 31 core, leg, and full-body/mobility exercises:
 * - Core (11)
 * - Legs (12)
 * - Full Body & Mobility (8)
 * Zero fallback to squats for any other movement!
 */
object ExercisePoseLowerAndCore {

    fun poseFor(animKey: String, phase: Float): RigPose? {
        val w = repWave(phase)
        val p = phase - kotlin.math.floor(phase)
        val ang = p * 2f * PI.toFloat()

        return when (animKey) {
            // ======================== CORE (11) ========================
            "anim_crunches" -> {
                val curl = w
                val pelvis = Vec3(0f, 0.10f, -0.05f)
                val chest = Vec3(0f, 0.14f + curl * 0.24f, 0.31f - curl * 0.08f)
                val neck = Vec3(0f, 0.18f + curl * 0.30f, 0.42f - curl * 0.11f)
                val head = Vec3(0f, 0.22f + curl * 0.36f, 0.56f - curl * 0.14f)
                val sL = chest + Vec3(0.19f, 0.02f, 0.03f)
                val sR = chest + Vec3(-0.19f, 0.02f, 0.03f)
                val hL = head + Vec3(0.14f, 0.02f, -0.04f)
                val hR = head + Vec3(-0.14f, 0.02f, -0.04f)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = sL + Vec3(0.14f, 0.12f, 0.06f),
                    elbowR = sR + Vec3(-0.14f, 0.12f, 0.06f),
                    wristL = hL, wristR = hR,
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = Vec3(0.12f, 0.42f, -0.34f), kneeR = Vec3(-0.12f, 0.42f, -0.34f),
                    ankleL = Vec3(0.12f, 0.04f, -0.56f), ankleR = Vec3(-0.12f, 0.04f, -0.56f),
                    toeL = Vec3(0.12f, 0.04f, -0.69f), toeR = Vec3(-0.12f, 0.04f, -0.69f),
                    tensionFactor = 0.25f + curl * 0.75f,
                    phaseLabelAr = repPhaseLabel(phase, "رفع الكتفين", "عصر البطن", "نزول هادئ"),
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_heel_touches" -> {
                val sway = sin(ang) // -1 right, +1 left
                val mag = abs(sway)
                val pelvis = Vec3(0f, 0.10f, -0.04f)
                val chest = Vec3(sway * 0.13f, 0.22f, 0.26f)
                val neck = Vec3(sway * 0.16f, 0.26f, 0.36f)
                val head = Vec3(sway * 0.18f, 0.30f, 0.50f)
                val sL = chest + Vec3(0.19f, 0f, 0.02f)
                val sR = chest + Vec3(-0.19f, 0f, 0.02f)
                val hL = Vec3(0.24f - (if (sway > 0) sway * 0.06f else 0f), 0.14f, if (sway > 0) -0.44f * sway + 0.05f else 0.08f)
                val hR = Vec3(-0.24f - (if (sway < 0) sway * 0.06f else 0f), 0.14f, if (sway < 0) 0.44f * sway + 0.05f else 0.08f)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = Vec3.lerp(sL, hL, 0.5f) + Vec3(0.05f, 0.02f, 0f),
                    elbowR = Vec3.lerp(sR, hR, 0.5f) + Vec3(-0.05f, 0.02f, 0f),
                    wristL = hL, wristR = hR,
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = Vec3(0.14f, 0.42f, -0.34f), kneeR = Vec3(-0.14f, 0.42f, -0.34f),
                    ankleL = Vec3(0.16f, 0.04f, -0.56f), ankleR = Vec3(-0.16f, 0.04f, -0.56f),
                    toeL = Vec3(0.16f, 0.04f, -0.69f), toeR = Vec3(-0.16f, 0.04f, -0.69f),
                    tensionFactor = 0.30f + mag * 0.65f,
                    phaseLabelAr = if (sway >= 0) "لمس الكعب الأيسر" else "لمس الكعب الأيمن",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_reverse_crunches" -> {
                val lift = w
                val pelvis = Vec3(0f, 0.10f + lift * 0.22f, -0.06f + lift * 0.10f)
                val chest = Vec3(0f, 0.12f, 0.32f)
                val neck = Vec3(0f, 0.14f, 0.45f)
                val head = Vec3(0f, 0.17f, 0.60f)
                val sL = chest + Vec3(0.19f, 0f, 0f)
                val sR = chest + Vec3(-0.19f, 0f, 0f)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = Vec3(0.28f, 0.06f, 0.14f), elbowR = Vec3(-0.28f, 0.06f, 0.14f),
                    wristL = Vec3(0.30f, 0.03f, -0.10f), wristR = Vec3(-0.30f, 0.03f, -0.10f),
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = Vec3(0.12f, 0.44f + lift * 0.18f, -0.26f + lift * 0.36f),
                    kneeR = Vec3(-0.12f, 0.44f + lift * 0.18f, -0.26f + lift * 0.36f),
                    ankleL = Vec3(0.12f, 0.36f + lift * 0.22f, -0.58f + lift * 0.38f),
                    ankleR = Vec3(-0.12f, 0.36f + lift * 0.22f, -0.58f + lift * 0.38f),
                    toeL = Vec3(0.12f, 0.40f + lift * 0.24f, -0.68f + lift * 0.40f),
                    toeR = Vec3(-0.12f, 0.40f + lift * 0.24f, -0.68f + lift * 0.40f),
                    tensionFactor = 0.28f + lift * 0.72f,
                    phaseLabelAr = repPhaseLabel(phase, "رفع الحوض", "شد أسفل البطن", "إنزال بطيء"),
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_leg_raises" -> {
                val up = w
                val legAngle = 0.14f + up * 1.32f
                val pelvis = Vec3(0f, 0.10f, -0.04f)
                val hipL = pelvis + Vec3(0.10f, 0f, 0f)
                val hipR = pelvis + Vec3(-0.10f, 0f, 0f)
                val kZ = -cos(legAngle) * 0.41f
                val kY = sin(legAngle) * 0.41f
                val aZ = -cos(legAngle) * 0.80f
                val aY = sin(legAngle) * 0.80f
                RigPose(
                    pelvis = pelvis,
                    chest = Vec3(0f, 0.12f, 0.34f), neck = Vec3(0f, 0.14f, 0.46f), head = Vec3(0f, 0.16f, 0.62f),
                    shoulderL = Vec3(0.19f, 0.12f, 0.36f), shoulderR = Vec3(-0.19f, 0.12f, 0.36f),
                    elbowL = Vec3(0.28f, 0.06f, 0.16f), elbowR = Vec3(-0.28f, 0.06f, 0.16f),
                    wristL = Vec3(0.26f, 0.03f, -0.08f), wristR = Vec3(-0.26f, 0.03f, -0.08f),
                    hipL = hipL, hipR = hipR,
                    kneeL = hipL + Vec3(0f, kY, kZ), kneeR = hipR + Vec3(0f, kY, kZ),
                    ankleL = hipL + Vec3(0f, aY, aZ), ankleR = hipR + Vec3(0f, aY, aZ),
                    toeL = hipL + Vec3(0f, aY + 0.05f, aZ - 0.10f), toeR = hipR + Vec3(0f, aY + 0.05f, aZ - 0.10f),
                    tensionFactor = 0.36f + (1f - up * 0.25f) * 0.64f,
                    phaseLabelAr = repPhaseLabel(phase, "رفع الساقين", "ثبات عمودي", "نزول متحكم"),
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_flutter_kicks" -> {
                val kickL = sin(ang * 2f) * 0.18f
                val kickR = -kickL
                val pelvis = Vec3(0f, 0.10f, -0.04f)
                val hipL = pelvis + Vec3(0.10f, 0f, 0f)
                val hipR = pelvis + Vec3(-0.10f, 0f, 0f)
                RigPose(
                    pelvis = pelvis,
                    chest = Vec3(0f, 0.18f, 0.33f), neck = Vec3(0f, 0.22f, 0.44f), head = Vec3(0f, 0.28f, 0.56f),
                    shoulderL = Vec3(0.19f, 0.18f, 0.34f), shoulderR = Vec3(-0.19f, 0.18f, 0.34f),
                    elbowL = Vec3(0.26f, 0.08f, 0.16f), elbowR = Vec3(-0.26f, 0.08f, 0.16f),
                    wristL = Vec3(0.22f, 0.04f, -0.08f), wristR = Vec3(-0.22f, 0.04f, -0.08f),
                    hipL = hipL, hipR = hipR,
                    kneeL = hipL + Vec3(0f, 0.16f + kickL * 0.5f, -0.40f),
                    kneeR = hipR + Vec3(0f, 0.16f + kickR * 0.5f, -0.40f),
                    ankleL = hipL + Vec3(0f, 0.28f + kickL, -0.78f),
                    ankleR = hipR + Vec3(0f, 0.28f + kickR, -0.78f),
                    toeL = hipL + Vec3(0f, 0.32f + kickL, -0.88f),
                    toeR = hipR + Vec3(0f, 0.32f + kickR, -0.88f),
                    tensionFactor = 0.65f + abs(sin(ang * 2f)) * 0.35f,
                    phaseLabelAr = "رفرفة متناوبة سريعة",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_bicycle_crunches" -> {
                val side = sin(ang) // +1 left knee in, right elbow toward it
                val inL = (side * 0.5f + 0.5f)
                val inR = 1f - inL
                val pelvis = Vec3(0f, 0.10f, -0.04f)
                val chest = Vec3(-side * 0.10f, 0.28f, 0.24f)
                val neck = Vec3(-side * 0.13f, 0.35f, 0.34f)
                val head = Vec3(-side * 0.15f, 0.42f, 0.45f)
                val sL = chest + Vec3(0.18f, 0f, -side * 0.08f)
                val sR = chest + Vec3(-0.18f, 0f, side * 0.08f)
                val kneeL = Vec3(0.12f, 0.28f + inL * 0.22f, -0.40f + inL * 0.44f)
                val kneeR = Vec3(-0.12f, 0.28f + inR * 0.22f, -0.40f + inR * 0.44f)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = sL + Vec3(0.08f, 0.10f, 0.10f), elbowR = sR + Vec3(-0.08f, 0.10f, 0.10f),
                    wristL = head + Vec3(0.14f, 0.02f, -0.02f), wristR = head + Vec3(-0.14f, 0.02f, -0.02f),
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = kneeL, kneeR = kneeR,
                    ankleL = kneeL + Vec3(0f, -0.10f, -0.34f + inL * 0.16f),
                    ankleR = kneeR + Vec3(0f, -0.10f, -0.34f + inR * 0.16f),
                    toeL = kneeL + Vec3(0f, -0.06f, -0.44f + inL * 0.16f),
                    toeR = kneeR + Vec3(0f, -0.06f, -0.44f + inR * 0.16f),
                    tensionFactor = 0.48f + abs(side) * 0.52f,
                    phaseLabelAr = if (side >= 0) "التفاف نحو الركبة اليسرى" else "التفاف نحو الركبة اليمنى",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_russian_twists" -> {
                val twist = sin(ang) * 0.78f
                val pelvis = Vec3(0f, 0.12f, 0f)
                val up = Vec3(0f, 0.38f, -0.22f)
                val chest = pelvis + up
                val neck = chest + Vec3(0f, 0.12f, -0.06f)
                val head = neck + Vec3(0f, 0.15f, -0.03f)
                val sL = chest + rotateAroundY(Vec3(0.19f, 0.02f, 0f), twist)
                val sR = chest + rotateAroundY(Vec3(-0.19f, 0.02f, 0f), twist)
                val hands = chest + rotateAroundY(Vec3(0f, -0.08f, 0.38f), twist)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = Vec3.lerp(sL, hands, 0.52f) + Vec3(0.10f, -0.04f, 0f),
                    elbowR = Vec3.lerp(sR, hands, 0.52f) + Vec3(-0.10f, -0.04f, 0f),
                    wristL = hands + Vec3(0.04f, 0f, 0f), wristR = hands + Vec3(-0.04f, 0f, 0f),
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = Vec3(0.11f, 0.36f, 0.32f), kneeR = Vec3(-0.11f, 0.36f, 0.32f),
                    ankleL = Vec3(0.11f, 0.18f, 0.64f), ankleR = Vec3(-0.11f, 0.18f, 0.64f),
                    toeL = Vec3(0.11f, 0.25f, 0.72f), toeR = Vec3(-0.11f, 0.25f, 0.72f),
                    tensionFactor = 0.45f + abs(sin(ang)) * 0.52f,
                    phaseLabelAr = if (twist >= 0) "التفاف لليسار" else "التفاف لليمين",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_dead_bug" -> {
                val side = sin(ang)
                val extA = (side * 0.5f + 0.5f)
                val extB = 1f - extA
                val pelvis = Vec3(0f, 0.10f, -0.04f)
                val chest = Vec3(0f, 0.12f, 0.32f)
                val sL = Vec3(0.19f, 0.12f, 0.34f)
                val sR = Vec3(-0.19f, 0.12f, 0.34f)
                val handL = Vec3.lerp(sL + Vec3(0f, 0.48f, 0f), sL + Vec3(0f, 0.14f, 0.48f), extA)
                val handR = Vec3.lerp(sR + Vec3(0f, 0.48f, 0f), sR + Vec3(0f, 0.14f, 0.48f), extB)
                val kneeL = Vec3.lerp(Vec3(0.11f, 0.46f, -0.08f), Vec3(0.11f, 0.22f, -0.44f), extB)
                val kneeR = Vec3.lerp(Vec3(-0.11f, 0.46f, -0.08f), Vec3(-0.11f, 0.22f, -0.44f), extA)
                val footL = Vec3.lerp(Vec3(0.11f, 0.48f, -0.44f), Vec3(0.11f, 0.16f, -0.82f), extB)
                val footR = Vec3.lerp(Vec3(-0.11f, 0.48f, -0.44f), Vec3(-0.11f, 0.16f, -0.82f), extA)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = Vec3(0f, 0.14f, 0.45f), head = Vec3(0f, 0.17f, 0.60f),
                    shoulderL = sL, shoulderR = sR,
                    elbowL = Vec3.lerp(sL, handL, 0.5f), elbowR = Vec3.lerp(sR, handR, 0.5f),
                    wristL = handL, wristR = handR,
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = kneeL, kneeR = kneeR, ankleL = footL, ankleR = footR,
                    toeL = footL + Vec3(0f, 0.08f, -0.06f), toeR = footR + Vec3(0f, 0.08f, -0.06f),
                    tensionFactor = 0.40f + abs(side) * 0.48f,
                    phaseLabelAr = "ثبات أسفل الظهر وتبادل الأطراف",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_standard_plank" -> {
                val breath = smoothPulse(phase) * 0.02f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.34f + breath, 0.42f),
                    hipCenter = Vec3(0f, 0.30f + breath * 0.8f, -0.08f),
                    handL = Vec3(0.19f, 0.03f, 0.64f),
                    handR = Vec3(-0.19f, 0.03f, 0.64f),
                    footL = Vec3(0.11f, 0.05f, -0.78f),
                    footR = Vec3(-0.11f, 0.05f, -0.78f),
                    elbowPoleL = Vec3(0.15f, -1f, -0.35f),
                    elbowPoleR = Vec3(-0.15f, -1f, -0.35f),
                    tensionFactor = 0.72f + smoothPulse(phase) * 0.25f,
                    phaseLabelAr = "ثبات خط مستقيم للبطن",
                )
            }

            "anim_side_plank" -> {
                val pulse = smoothPulse(phase)
                val hipY = 0.28f + pulse * 0.07f
                val pelvis = Vec3(0f, hipY, -0.02f)
                val chest = Vec3(0f, hipY + 0.16f, 0.30f)
                val neck = Vec3(0f, hipY + 0.20f, 0.42f)
                val head = Vec3(0f, hipY + 0.24f, 0.56f)
                val sR = Vec3(0f, hipY + 0.02f, 0.32f) // bottom supporting shoulder
                val sL = Vec3(0f, hipY + 0.36f, 0.32f) // top shoulder
                val hR = Vec3(0.12f, 0.03f, 0.34f)
                val hL = Vec3(0f, hipY + 0.78f, 0.32f)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = Vec3(0f, hipY + 0.58f, 0.32f),
                    elbowR = Vec3(0f, 0.03f, 0.32f),
                    wristL = hL, wristR = hR,
                    hipL = pelvis + Vec3(0f, 0.11f, 0f), hipR = pelvis + Vec3(0f, -0.11f, 0f),
                    kneeL = Vec3(0f, 0.22f, -0.36f), kneeR = Vec3(0f, 0.10f, -0.36f),
                    ankleL = Vec3(0f, 0.15f, -0.74f), ankleR = Vec3(0f, 0.04f, -0.74f),
                    toeL = Vec3(0.10f, 0.15f, -0.74f), toeR = Vec3(0.10f, 0.04f, -0.74f),
                    tensionFactor = 0.68f + pulse * 0.30f,
                    phaseLabelAr = "ثبات البلانك الجانبي",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_mountain_climbers" -> {
                val drive = sin(ang * 2f)
                val driveL = (drive * 0.5f + 0.5f)
                val driveR = 1f - driveL
                val kneeL = Vec3.lerp(Vec3(0.12f, 0.22f, -0.44f), Vec3(0.13f, 0.30f, 0.16f), driveL)
                val kneeR = Vec3.lerp(Vec3(-0.12f, 0.22f, -0.44f), Vec3(-0.13f, 0.30f, 0.16f), driveR)
                val footL = Vec3.lerp(Vec3(0.12f, 0.05f, -0.78f), Vec3(0.13f, 0.14f, -0.12f), driveL)
                val footR = Vec3.lerp(Vec3(-0.12f, 0.05f, -0.78f), Vec3(-0.13f, 0.14f, -0.12f), driveR)
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.55f, 0.42f),
                    hipCenter = Vec3(0f, 0.36f, -0.06f),
                    handL = Vec3(0.24f, 0.03f, 0.44f),
                    handR = Vec3(-0.24f, 0.03f, 0.44f),
                    footL = footL, footR = footR,
                    kneeLOverride = kneeL, kneeROverride = kneeR,
                    tensionFactor = 0.58f + abs(drive) * 0.42f,
                    phaseLabelAr = "سحب الركبتين بإيقاع سريع",
                )
            }

            // ======================== LEGS (12) ========================
            "anim_bodyweight_squat" -> {
                val depth = w
                val hipY = 0.88f - depth * 0.42f
                val hipZ = -depth * 0.24f
                buildStandingRig(
                    pelvis = Vec3(0f, hipY, hipZ),
                    torsoTiltForwardRad = depth * 0.46f,
                    handL = Vec3(0.20f, hipY + 0.42f - depth * 0.02f, hipZ + 0.22f + depth * 0.30f),
                    handR = Vec3(-0.20f, hipY + 0.42f - depth * 0.02f, hipZ + 0.22f + depth * 0.30f),
                    footL = Vec3(0.18f, 0.04f, 0f),
                    footR = Vec3(-0.18f, 0.04f, 0f),
                    tensionFactor = 0.25f + depth * 0.75f,
                    phaseLabelAr = repPhaseLabel(phase, "نزول بالورك", "ثبات سفلي", "دفع بالكعبين"),
                )
            }

            "anim_sumo_squat" -> {
                val depth = w
                val hipY = 0.86f - depth * 0.42f
                buildStandingRig(
                    pelvis = Vec3(0f, hipY, -depth * 0.14f),
                    torsoTiltForwardRad = depth * 0.26f,
                    handL = Vec3(0.08f, hipY + 0.10f, 0.24f),
                    handR = Vec3(-0.08f, hipY + 0.10f, 0.24f),
                    footL = Vec3(0.36f, 0.04f, 0f),
                    footR = Vec3(-0.36f, 0.04f, 0f),
                    kneePoleL = Vec3(0.85f, 0f, 0.6f),
                    kneePoleR = Vec3(-0.85f, 0f, 0.6f),
                    toeOffsetL = Vec3(0.09f, -0.02f, 0.11f),
                    toeOffsetR = Vec3(-0.09f, -0.02f, 0.11f),
                    tensionFactor = 0.30f + depth * 0.70f,
                    phaseLabelAr = repPhaseLabel(phase, "نزول واسع", "عصر الأرداف", "صعود قوي"),
                )
            }

            "anim_pulse_squat" -> {
                val pulse = 0.5f - 0.5f * cos(ang * 2f)
                val depth = 0.65f + pulse * 0.28f
                val hipY = 0.88f - depth * 0.40f
                val hipZ = -depth * 0.22f
                buildStandingRig(
                    pelvis = Vec3(0f, hipY, hipZ),
                    torsoTiltForwardRad = 0.40f + pulse * 0.08f,
                    handL = Vec3(0.14f, hipY + 0.36f, hipZ + 0.42f),
                    handR = Vec3(-0.14f, hipY + 0.36f, hipZ + 0.42f),
                    footL = Vec3(0.18f, 0.04f, 0f),
                    footR = Vec3(-0.18f, 0.04f, 0f),
                    tensionFactor = 0.65f + pulse * 0.35f,
                    phaseLabelAr = "نبض سفلي بشد متواصل",
                )
            }

            "anim_forward_lunges" -> {
                val leftStep = p < 0.5f
                val sub = if (leftStep) repWave(p * 2f) else repWave((p - 0.5f) * 2f)
                val hipY = 0.88f - sub * 0.34f
                val fL = if (leftStep) Vec3(0.13f, 0.04f, sub * 0.46f) else Vec3(0.13f, 0.04f, -sub * 0.24f)
                val fR = if (!leftStep) Vec3(-0.13f, 0.04f, sub * 0.46f) else Vec3(-0.13f, 0.04f, -sub * 0.24f)
                buildStandingRig(
                    pelvis = Vec3(0f, hipY, sub * 0.12f),
                    torsoTiltForwardRad = sub * 0.10f,
                    handL = Vec3(0.24f, hipY + 0.02f, sub * 0.12f),
                    handR = Vec3(-0.24f, hipY + 0.02f, sub * 0.12f),
                    footL = fL, footR = fR,
                    tensionFactor = 0.28f + sub * 0.72f,
                    phaseLabelAr = if (leftStep) "طعن أمامي باليسار" else "طعن أمامي باليمين",
                )
            }

            "anim_reverse_lunges" -> {
                val leftBack = p < 0.5f
                val sub = if (leftBack) repWave(p * 2f) else repWave((p - 0.5f) * 2f)
                val hipY = 0.88f - sub * 0.34f
                val fL = if (leftBack) Vec3(0.13f, 0.04f, -sub * 0.54f) else Vec3(0.13f, 0.04f, 0.04f)
                val fR = if (!leftBack) Vec3(-0.13f, 0.04f, -sub * 0.54f) else Vec3(-0.13f, 0.04f, 0.04f)
                buildStandingRig(
                    pelvis = Vec3(0f, hipY, -sub * 0.18f),
                    torsoTiltForwardRad = sub * 0.12f,
                    handL = Vec3(0.22f, hipY + 0.18f, 0.08f),
                    handR = Vec3(-0.22f, hipY + 0.18f, 0.08f),
                    footL = fL, footR = fR,
                    tensionFactor = 0.30f + sub * 0.70f,
                    phaseLabelAr = if (leftBack) "خطوة خلفية باليسار" else "خطوة خلفية باليمين",
                )
            }

            "anim_side_lunges" -> {
                val side = sin(ang)
                val mag = abs(side)
                val hipX = side * 0.34f
                val hipY = 0.88f - mag * 0.30f
                buildStandingRig(
                    pelvis = Vec3(hipX, hipY, -mag * 0.12f),
                    torsoTiltForwardRad = mag * 0.34f,
                    handL = Vec3(hipX + 0.12f, hipY + 0.28f, 0.24f),
                    handR = Vec3(hipX - 0.12f, hipY + 0.28f, 0.24f),
                    footL = Vec3(0.42f, 0.04f, 0f),
                    footR = Vec3(-0.42f, 0.04f, 0f),
                    tensionFactor = 0.30f + mag * 0.70f,
                    phaseLabelAr = if (side >= 0) "اندفاع جانبي لليسار" else "اندفاع جانبي لليمين",
                )
            }

            "anim_split_squat" -> {
                val depth = w
                val hipY = 0.86f - depth * 0.36f
                buildStandingRig(
                    pelvis = Vec3(0f, hipY, 0.0f),
                    torsoTiltForwardRad = 0.10f + depth * 0.08f,
                    handL = Vec3(0.22f, hipY + 0.06f, 0f),
                    handR = Vec3(-0.22f, hipY + 0.06f, 0f),
                    footL = Vec3(0.13f, 0.04f, 0.38f),
                    footR = Vec3(-0.13f, 0.04f, -0.44f),
                    tensionFactor = 0.38f + depth * 0.62f,
                    phaseLabelAr = repPhaseLabel(phase, "نزول عمودي", "ثبات سفلي", "دفع بالكعب الأمامي"),
                )
            }

            "anim_glute_bridge" -> {
                val lift = w
                val pelvis = Vec3(0f, 0.10f + lift * 0.34f, -0.02f)
                RigPose(
                    pelvis = pelvis,
                    chest = Vec3(0f, 0.14f, 0.34f), neck = Vec3(0f, 0.15f, 0.46f), head = Vec3(0f, 0.17f, 0.60f),
                    shoulderL = Vec3(0.19f, 0.12f, 0.35f), shoulderR = Vec3(-0.19f, 0.12f, 0.35f),
                    elbowL = Vec3(0.28f, 0.05f, 0.12f), elbowR = Vec3(-0.28f, 0.05f, 0.12f),
                    wristL = Vec3(0.29f, 0.03f, -0.14f), wristR = Vec3(-0.29f, 0.03f, -0.14f),
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = Vec3(0.12f, 0.44f + lift * 0.04f, -0.38f), kneeR = Vec3(-0.12f, 0.44f + lift * 0.04f, -0.38f),
                    ankleL = Vec3(0.12f, 0.04f, -0.54f), ankleR = Vec3(-0.12f, 0.04f, -0.54f),
                    toeL = Vec3(0.12f, 0.04f, -0.66f), toeR = Vec3(-0.12f, 0.04f, -0.66f),
                    tensionFactor = 0.25f + lift * 0.75f,
                    phaseLabelAr = repPhaseLabel(phase, "رفع الأرداف", "عصر القمة", "نزول هادئ"),
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_single_leg_glute_bridge" -> {
                val lift = w
                val pelvis = Vec3(0f, 0.10f + lift * 0.34f, -0.02f)
                RigPose(
                    pelvis = pelvis,
                    chest = Vec3(0f, 0.14f, 0.34f), neck = Vec3(0f, 0.15f, 0.46f), head = Vec3(0f, 0.17f, 0.60f),
                    shoulderL = Vec3(0.19f, 0.12f, 0.35f), shoulderR = Vec3(-0.19f, 0.12f, 0.35f),
                    elbowL = Vec3(0.28f, 0.05f, 0.12f), elbowR = Vec3(-0.28f, 0.05f, 0.12f),
                    wristL = Vec3(0.29f, 0.03f, -0.14f), wristR = Vec3(-0.29f, 0.03f, -0.14f),
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = Vec3(0.12f, 0.44f, -0.38f),
                    kneeR = Vec3(-0.12f, 0.44f + lift * 0.28f, -0.34f),
                    ankleL = Vec3(0.12f, 0.04f, -0.54f),
                    ankleR = Vec3(-0.12f, 0.68f + lift * 0.36f, -0.56f),
                    toeL = Vec3(0.12f, 0.04f, -0.66f),
                    toeR = Vec3(-0.12f, 0.74f + lift * 0.38f, -0.64f),
                    tensionFactor = 0.36f + lift * 0.64f,
                    phaseLabelAr = "جسر الأرداف بساق واحدة",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_wall_sit" -> {
                val wallZ = -0.22f
                val pulse = smoothPulse(phase)
                buildStandingRig(
                    pelvis = Vec3(0f, 0.48f, -0.06f),
                    torsoTiltForwardRad = 0f,
                    handL = Vec3(0.22f, 0.60f, 0.10f),
                    handR = Vec3(-0.22f, 0.60f, 0.10f),
                    footL = Vec3(0.15f, 0.04f, 0.38f),
                    footR = Vec3(-0.15f, 0.04f, 0.38f),
                    tensionFactor = 0.72f + pulse * 0.28f,
                    phaseLabelAr = "ثبات 90° على الحائط",
                    wallZ = wallZ,
                )
            }

            "anim_calf_raises" -> {
                val rise = w * 0.13f
                buildStandingRig(
                    pelvis = Vec3(0f, 0.88f + rise, 0f),
                    handL = Vec3(0.24f, 0.90f + rise, 0f),
                    handR = Vec3(-0.24f, 0.90f + rise, 0f),
                    footL = Vec3(0.12f, 0.04f + rise, -0.02f),
                    footR = Vec3(-0.12f, 0.04f + rise, -0.02f),
                    toeOffsetL = Vec3(0f, -0.04f - rise, 0.12f),
                    toeOffsetR = Vec3(0f, -0.04f - rise, 0.12f),
                    tensionFactor = 0.22f + w * 0.78f,
                    phaseLabelAr = repPhaseLabel(phase, "ارتقاء للأعلى", "ثبات بالبطات", "نزول بطيء"),
                )
            }

            "anim_jump_squats" -> {
                // First half squat down, second half explode up airborne
                val airborne = if (p > 0.52f && p < 0.88f) sin(((p - 0.52f) / 0.36f) * PI.toFloat()) else 0f
                val depth = if (p <= 0.52f) sin((p / 0.52f) * PI.toFloat()) else 0f
                val jumpY = airborne * 0.36f
                val hipY = 0.88f - depth * 0.40f + jumpY
                buildStandingRig(
                    pelvis = Vec3(0f, hipY, -depth * 0.20f),
                    torsoTiltForwardRad = depth * 0.44f,
                    handL = Vec3(0.22f, hipY + 0.38f + airborne * 0.26f, if (depth > 0.2f) -0.18f else 0.12f),
                    handR = Vec3(-0.22f, hipY + 0.38f + airborne * 0.26f, if (depth > 0.2f) -0.18f else 0.12f),
                    footL = Vec3(0.18f, 0.04f + jumpY, 0f),
                    footR = Vec3(-0.18f, 0.04f + jumpY, 0f),
                    tensionFactor = 0.35f + maxOf(depth, airborne) * 0.65f,
                    phaseLabelAr = if (airborne > 0.1f) "قفزة انفجارية!" else "هبوط وامتصاص الصدمة",
                )
            }

            // ======================== FULL BODY & MOBILITY (8) ========================
            "anim_jumping_jacks" -> {
                val open = smoothPulse(phase)
                val hop = sin(open * PI.toFloat()) * 0.09f
                buildStandingRig(
                    pelvis = Vec3(0f, 0.88f + hop, 0f),
                    handL = Vec3.lerp(Vec3(0.24f, 0.88f + hop, 0f), Vec3(0.28f, 1.84f + hop, 0f), open),
                    handR = Vec3.lerp(Vec3(-0.24f, 0.88f + hop, 0f), Vec3(-0.28f, 1.84f + hop, 0f), open),
                    footL = Vec3(0.10f + open * 0.28f, 0.04f + hop, 0f),
                    footR = Vec3(-0.10f - open * 0.28f, 0.04f + hop, 0f),
                    elbowPoleL = Vec3(0.8f, 0.2f, 0f),
                    elbowPoleR = Vec3(-0.8f, 0.2f, 0f),
                    tensionFactor = 0.30f + open * 0.55f,
                    phaseLabelAr = if (open > 0.5f) "فتح الذراعين والساقين" else "ضمّ بإيقاع خفيف",
                )
            }

            "anim_high_knees" -> {
                val run = sin(ang * 2f)
                val liftL = (run * 0.5f + 0.5f)
                val liftR = 1f - liftL
                val pelvis = Vec3(0f, 0.88f + abs(run) * 0.04f, 0f)
                RigPose(
                    pelvis = pelvis,
                    chest = pelvis + Vec3(0f, 0.42f, 0.03f), neck = pelvis + Vec3(0f, 0.54f, 0.04f), head = pelvis + Vec3(0f, 0.72f, 0.05f),
                    shoulderL = pelvis + Vec3(0.20f, 0.47f, 0.02f), shoulderR = pelvis + Vec3(-0.20f, 0.47f, 0.02f),
                    elbowL = pelvis + Vec3(0.24f, 0.26f, -0.06f + liftR * 0.14f),
                    elbowR = pelvis + Vec3(-0.24f, 0.26f, -0.06f + liftL * 0.14f),
                    wristL = pelvis + Vec3(0.22f, 0.34f + liftR * 0.12f, 0.16f + liftR * 0.12f),
                    wristR = pelvis + Vec3(-0.22f, 0.34f + liftL * 0.12f, 0.16f + liftL * 0.12f),
                    hipL = pelvis + Vec3(0.10f, 0f, 0f), hipR = pelvis + Vec3(-0.10f, 0f, 0f),
                    kneeL = Vec3(0.12f, 0.48f + liftL * 0.38f, 0.06f + liftL * 0.32f),
                    kneeR = Vec3(-0.12f, 0.48f + liftR * 0.38f, 0.06f + liftR * 0.32f),
                    ankleL = Vec3(0.12f, 0.04f + liftL * 0.42f, 0.04f + liftL * 0.22f),
                    ankleR = Vec3(-0.12f, 0.04f + liftR * 0.42f, 0.04f + liftR * 0.22f),
                    toeL = Vec3(0.12f, 0.04f + liftL * 0.38f, 0.16f + liftL * 0.22f),
                    toeR = Vec3(-0.12f, 0.04f + liftR * 0.38f, 0.16f + liftR * 0.22f),
                    tensionFactor = 0.45f + abs(run) * 0.45f,
                    phaseLabelAr = "رفع الركبتين لمستوى الحوض",
                )
            }

            "anim_inchworm" -> {
                val walk = w // 0 = folded touch toes, 1 = plank
                val handZ = 0.18f + walk * 0.62f
                val shoulderY = 0.62f - walk * 0.06f
                val hipY = 0.84f - walk * 0.44f
                val hipZ = -0.14f - walk * 0.10f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, shoulderY, handZ - 0.04f),
                    hipCenter = Vec3(0f, hipY, hipZ),
                    handL = Vec3(0.24f, 0.03f, handZ),
                    handR = Vec3(-0.24f, 0.03f, handZ),
                    footL = Vec3(0.14f, 0.04f, -0.44f),
                    footR = Vec3(-0.14f, 0.04f, -0.44f),
                    tensionFactor = 0.32f + walk * 0.62f,
                    phaseLabelAr = repPhaseLabel(phase, "المشي باليدين", "ثبات بلانك", "العودة للأقدام"),
                )
            }

            "anim_burpees" -> {
                when {
                    p < 0.28f -> {
                        val t = p / 0.28f
                        val hipY = 0.88f - t * 0.56f
                        buildStandingRig(
                            pelvis = Vec3(0f, hipY, -t * 0.12f),
                            torsoTiltForwardRad = t * 0.85f,
                            handL = Vec3(0.24f, 0.88f - t * 0.84f, 0.20f + t * 0.22f),
                            handR = Vec3(-0.24f, 0.88f - t * 0.84f, 0.20f + t * 0.22f),
                            footL = Vec3(0.14f, 0.04f, 0f), footR = Vec3(-0.14f, 0.04f, 0f),
                            tensionFactor = 0.45f + t * 0.40f,
                            phaseLabelAr = "نزول لوضع اليدين",
                            showMat = true,
                        )
                    }
                    p < 0.62f -> {
                        val sub = sin(((p - 0.28f) / 0.34f) * PI.toFloat())
                        buildProneLineRig(
                            shoulderCenter = Vec3(0f, 0.54f - sub * 0.26f, 0.42f),
                            hipCenter = Vec3(0f, 0.35f - sub * 0.16f, -0.06f),
                            handL = Vec3(0.26f, 0.03f, 0.44f), handR = Vec3(-0.26f, 0.03f, 0.44f),
                            footL = Vec3(0.13f, 0.05f, -0.78f), footR = Vec3(-0.13f, 0.05f, -0.78f),
                            tensionFactor = 0.72f + sub * 0.28f,
                            phaseLabelAr = "ضغط في الأسفل",
                        )
                    }
                    else -> {
                        val t = (p - 0.62f) / 0.38f
                        val hop = sin(t * PI.toFloat()) * 0.32f
                        buildStandingRig(
                            pelvis = Vec3(0f, 0.88f + hop, 0f),
                            handL = Vec3(0.24f, 1.82f + hop, 0f),
                            handR = Vec3(-0.24f, 1.82f + hop, 0f),
                            footL = Vec3(0.14f, 0.04f + hop, 0f), footR = Vec3(-0.14f, 0.04f + hop, 0f),
                            tensionFactor = 0.62f + sin(t * PI.toFloat()) * 0.38f,
                            phaseLabelAr = "قفزة كاملة للأعلى!",
                        )
                    }
                }
            }

            "anim_step_back_burpee" -> {
                if (p < 0.5f) {
                    val t = sin(p * 2f * PI.toFloat())
                    buildProneLineRig(
                        shoulderCenter = Vec3(0f, 0.56f, 0.42f),
                        hipCenter = Vec3(0f, 0.37f, -0.06f),
                        handL = Vec3(0.25f, 0.03f, 0.44f), handR = Vec3(-0.25f, 0.03f, 0.44f),
                        footL = Vec3(0.13f, 0.05f, -0.25f - t * 0.52f),
                        footR = Vec3(-0.13f, 0.05f, -0.74f + (1f - t) * 0.48f),
                        tensionFactor = 0.45f + t * 0.35f,
                        phaseLabelAr = "خطوة للخلف بدون قفز",
                    )
                } else {
                    val t = sin((p - 0.5f) * 2f * PI.toFloat())
                    buildStandingRig(
                        pelvis = Vec3(0f, 0.88f, 0f),
                        handL = Vec3(0.22f, 1.18f + t * 0.62f, 0f),
                        handR = Vec3(-0.22f, 1.18f + t * 0.62f, 0f),
                        footL = Vec3(0.14f, 0.04f, 0f), footR = Vec3(-0.14f, 0.04f, 0f),
                        tensionFactor = 0.25f + t * 0.40f,
                        phaseLabelAr = "وقوف هادئ وآمن للمفاصل",
                        showMat = true,
                    )
                }
            }

            "anim_cat_cow" -> {
                val arch = sin(ang) // +1 cat (round up), -1 cow (dip down)
                val pelvis = Vec3(0f, 0.44f, -0.26f)
                val chest = Vec3(0f, 0.46f + arch * 0.14f, 0.26f)
                val neck = Vec3(0f, 0.50f + arch * 0.06f, 0.40f)
                val head = Vec3(0f, 0.44f - arch * 0.10f, 0.52f)
                val sL = Vec3(0.19f, 0.48f + arch * 0.08f, 0.26f)
                val sR = Vec3(-0.19f, 0.48f + arch * 0.08f, 0.26f)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = Vec3(0.19f, 0.26f, 0.26f), elbowR = Vec3(-0.19f, 0.26f, 0.26f),
                    wristL = Vec3(0.19f, 0.03f, 0.26f), wristR = Vec3(-0.19f, 0.03f, 0.26f),
                    hipL = pelvis + Vec3(0.11f, 0f, 0f), hipR = pelvis + Vec3(-0.11f, 0f, 0f),
                    kneeL = Vec3(0.11f, 0.05f, -0.26f), kneeR = Vec3(-0.11f, 0.05f, -0.26f),
                    ankleL = Vec3(0.11f, 0.05f, -0.62f), ankleR = Vec3(-0.11f, 0.05f, -0.62f),
                    toeL = Vec3(0.11f, 0.05f, -0.72f), toeR = Vec3(-0.11f, 0.05f, -0.72f),
                    tensionFactor = 0.22f + abs(arch) * 0.45f,
                    phaseLabelAr = if (arch >= 0f) "تقويس الظهر للأعلى (قطة)" else "إرخاء البطن للأسفل (بقرة)",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_child_pose" -> {
                val breath = smoothPulse(phase) * 0.03f
                val pelvis = Vec3(0f, 0.20f, -0.34f)
                val chest = Vec3(0f, 0.14f + breath, 0.12f)
                RigPose(
                    pelvis = pelvis, chest = chest,
                    neck = Vec3(0f, 0.13f + breath, 0.26f), head = Vec3(0f, 0.12f + breath, 0.42f),
                    shoulderL = Vec3(0.19f, 0.14f + breath, 0.16f), shoulderR = Vec3(-0.19f, 0.14f + breath, 0.16f),
                    elbowL = Vec3(0.20f, 0.06f, 0.46f), elbowR = Vec3(-0.20f, 0.06f, 0.46f),
                    wristL = Vec3(0.18f, 0.03f, 0.72f), wristR = Vec3(-0.18f, 0.03f, 0.72f),
                    hipL = pelvis + Vec3(0.12f, 0f, 0f), hipR = pelvis + Vec3(-0.12f, 0f, 0f),
                    kneeL = Vec3(0.19f, 0.06f, -0.02f), kneeR = Vec3(-0.19f, 0.06f, -0.02f),
                    ankleL = Vec3(0.10f, 0.05f, -0.58f), ankleR = Vec3(-0.10f, 0.05f, -0.58f),
                    toeL = Vec3(0.08f, 0.04f, -0.68f), toeR = Vec3(-0.08f, 0.04f, -0.68f),
                    tensionFactor = 0.20f + smoothPulse(phase) * 0.28f,
                    phaseLabelAr = "استرخاء وتنفس عميق للظهر",
                    isFloorExercise = true, showMat = true,
                )
            }

            "anim_standing_quad_stretch" -> {
                val pull = smoothPulse(phase) * 0.05f
                buildStandingRig(
                    pelvis = Vec3(0f, 0.88f, 0f),
                    handL = Vec3(0.26f, 1.32f, 0.42f), // steadies on wall
                    handR = Vec3(-0.14f, 0.62f + pull, -0.24f), // holds right ankle
                    footL = Vec3(0.11f, 0.04f, 0f),
                    footR = Vec3(-0.12f, 0.62f + pull, -0.28f),
                    kneePoleL = Vec3(0.08f, 0f, 1f),
                    kneePoleR = Vec3(-0.06f, -1f, 0.1f),
                    tensionFactor = 0.30f + smoothPulse(phase) * 0.42f,
                    phaseLabelAr = "إطالة لطيفة للفخذ الأمامي",
                    wallZ = 0.46f,
                )
            }

            else -> null
        }
    }
}

package com.example.ui.threeD

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Explicit 1-to-1 animated poses for all 22 upper-body exercises:
 * - Chest (9)
 * - Back & Shoulders (8)
 * - Arms (5)
 * Zero fallback to squats!
 */
object ExercisePoseUpper {

    fun poseFor(animKey: String, phase: Float): RigPose? {
        val w = repWave(phase)
        val p = phase - kotlin.math.floor(phase)
        val ang = p * 2f * PI.toFloat()

        return when (animKey) {
            // ======================== CHEST (9) ========================
            "anim_wall_push_up" -> {
                val wallZ = 0.54f
                val lean = 0.24f + w * 0.22f
                val shoulderZ = wallZ - (0.46f - w * 0.24f)
                val pelvis = Vec3(0f, 0.90f, shoulderZ - sin(lean) * 0.42f)
                buildStandingRig(
                    pelvis = pelvis,
                    torsoTiltForwardRad = lean,
                    handL = Vec3(0.24f, 1.28f, wallZ - 0.02f),
                    handR = Vec3(-0.24f, 1.28f, wallZ - 0.02f),
                    footL = Vec3(0.12f, 0.04f, -0.34f),
                    footR = Vec3(-0.12f, 0.04f, -0.34f),
                    elbowPoleL = Vec3(0.9f, -0.3f, -0.4f),
                    elbowPoleR = Vec3(-0.9f, -0.3f, -0.4f),
                    tensionFactor = 0.25f + w * 0.72f,
                    phaseLabelAr = repPhaseLabel(phase, "اقتراب للحائط", "شد الصدر", "دفع للخلف"),
                    wallZ = wallZ,
                )
            }

            "anim_incline_push_up" -> {
                val box = BoxProp(center = Vec3(0f, 0.24f, 0.56f), halfX = 0.42f, halfY = 0.24f, halfZ = 0.22f)
                val topY = 0.48f
                val drop = w * 0.28f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, topY + 0.44f - drop, 0.45f),
                    hipCenter = Vec3(0f, topY + 0.14f - drop * 0.52f, -0.05f),
                    handL = Vec3(0.26f, topY + 0.02f, 0.46f),
                    handR = Vec3(-0.26f, topY + 0.02f, 0.46f),
                    footL = Vec3(0.12f, 0.05f, -0.68f),
                    footR = Vec3(-0.12f, 0.05f, -0.68f),
                    tensionFactor = 0.30f + w * 0.68f,
                    phaseLabelAr = repPhaseLabel(phase),
                    elevatedBox = box,
                )
            }

            "anim_knee_push_up" -> {
                val drop = w * 0.31f
                val kneeL = Vec3(0.12f, 0.05f, -0.35f)
                val kneeR = Vec3(-0.12f, 0.05f, -0.35f)
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.52f - drop, 0.35f),
                    hipCenter = Vec3(0f, 0.33f - drop * 0.55f, -0.11f),
                    handL = Vec3(0.26f, 0.03f, 0.36f),
                    handR = Vec3(-0.26f, 0.03f, 0.36f),
                    footL = Vec3(0.12f, 0.24f, -0.68f),
                    footR = Vec3(-0.12f, 0.24f, -0.68f),
                    kneeLOverride = kneeL,
                    kneeROverride = kneeR,
                    tensionFactor = 0.30f + w * 0.68f,
                    phaseLabelAr = repPhaseLabel(phase),
                )
            }

            "anim_standard_push_up" -> {
                val drop = w * 0.35f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.56f - drop, 0.42f),
                    hipCenter = Vec3(0f, 0.36f - drop * 0.52f, -0.06f),
                    handL = Vec3(0.27f, 0.03f, 0.44f),
                    handR = Vec3(-0.27f, 0.03f, 0.44f),
                    footL = Vec3(0.12f, 0.05f, -0.78f),
                    footR = Vec3(-0.12f, 0.05f, -0.78f),
                    tensionFactor = 0.34f + w * 0.66f,
                    phaseLabelAr = repPhaseLabel(phase),
                )
            }

            "anim_wide_push_up" -> {
                val drop = w * 0.33f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.52f - drop, 0.42f),
                    hipCenter = Vec3(0f, 0.34f - drop * 0.52f, -0.06f),
                    handL = Vec3(0.42f, 0.03f, 0.43f),
                    handR = Vec3(-0.42f, 0.03f, 0.43f),
                    footL = Vec3(0.12f, 0.05f, -0.78f),
                    footR = Vec3(-0.12f, 0.05f, -0.78f),
                    elbowPoleL = Vec3(1f, 0.4f, -0.1f),
                    elbowPoleR = Vec3(-1f, 0.4f, -0.1f),
                    tensionFactor = 0.36f + w * 0.64f,
                    phaseLabelAr = repPhaseLabel(phase, "تمديد الصدر", "ثبات سفلي", "عصر الصدر"),
                )
            }

            "anim_diamond_push_up" -> {
                val drop = w * 0.31f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.57f - drop, 0.42f),
                    hipCenter = Vec3(0f, 0.36f - drop * 0.52f, -0.06f),
                    handL = Vec3(0.065f, 0.03f, 0.42f),
                    handR = Vec3(-0.065f, 0.03f, 0.42f),
                    footL = Vec3(0.12f, 0.05f, -0.78f),
                    footR = Vec3(-0.12f, 0.05f, -0.78f),
                    elbowPoleL = Vec3(0.45f, 0.5f, -0.8f),
                    elbowPoleR = Vec3(-0.45f, 0.5f, -0.8f),
                    tensionFactor = 0.42f + w * 0.58f,
                    phaseLabelAr = repPhaseLabel(phase),
                )
            }

            "anim_archer_push_up" -> {
                val shift = sin(ang) // -1 right side, +1 left side
                val mag = kotlin.math.abs(shift)
                val drop = mag * 0.30f
                val bodyX = shift * 0.24f
                buildProneLineRig(
                    shoulderCenter = Vec3(bodyX, 0.54f - drop, 0.42f),
                    hipCenter = Vec3(bodyX * 0.6f, 0.35f - drop * 0.50f, -0.06f),
                    handL = Vec3(0.48f, 0.03f, 0.42f),
                    handR = Vec3(-0.48f, 0.03f, 0.42f),
                    footL = Vec3(0.18f, 0.05f, -0.78f),
                    footR = Vec3(-0.18f, 0.05f, -0.78f),
                    tensionFactor = 0.35f + mag * 0.65f,
                    phaseLabelAr = if (shift >= 0f) "تحويل للذراع اليسرى" else "تحويل للذراع اليمنى",
                )
            }

            "anim_decline_push_up" -> {
                val box = BoxProp(center = Vec3(0f, 0.18f, -0.72f), halfX = 0.38f, halfY = 0.18f, halfZ = 0.22f)
                val drop = w * 0.30f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.52f - drop, 0.45f),
                    hipCenter = Vec3(0f, 0.49f - drop * 0.42f, -0.02f),
                    handL = Vec3(0.28f, 0.03f, 0.46f),
                    handR = Vec3(-0.28f, 0.03f, 0.46f),
                    footL = Vec3(0.12f, 0.40f, -0.72f),
                    footR = Vec3(-0.12f, 0.40f, -0.72f),
                    tensionFactor = 0.40f + w * 0.60f,
                    phaseLabelAr = repPhaseLabel(phase),
                    elevatedBox = box,
                )
            }

            "anim_pulse_push_up" -> {
                val pulse = 0.5f - 0.5f * cos(ang * 2f)
                val drop = 0.24f + pulse * 0.14f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.54f - drop, 0.42f),
                    hipCenter = Vec3(0f, 0.34f - drop * 0.52f, -0.06f),
                    handL = Vec3(0.28f, 0.03f, 0.43f),
                    handR = Vec3(-0.28f, 0.03f, 0.43f),
                    footL = Vec3(0.12f, 0.05f, -0.78f),
                    footR = Vec3(-0.12f, 0.05f, -0.78f),
                    tensionFactor = 0.58f + pulse * 0.42f,
                    phaseLabelAr = "نبض سريع بشد مستمر",
                )
            }

            // ======================== BACK & SHOULDERS (8) ========================
            "anim_pike_push_up" -> {
                val drop = w * 0.28f
                val hip = Vec3(0f, 0.88f, -0.02f)
                val shoulder = Vec3(0f, 0.56f - drop, 0.34f)
                buildProneLineRig(
                    shoulderCenter = shoulder,
                    hipCenter = hip,
                    handL = Vec3(0.25f, 0.03f, 0.48f),
                    handR = Vec3(-0.25f, 0.03f, 0.48f),
                    footL = Vec3(0.13f, 0.04f, -0.52f),
                    footR = Vec3(-0.13f, 0.04f, -0.52f),
                    elbowPoleL = Vec3(0.7f, 0.4f, -0.4f),
                    elbowPoleR = Vec3(-0.7f, 0.4f, -0.4f),
                    headLiftY = -0.10f,
                    tensionFactor = 0.40f + w * 0.60f,
                    phaseLabelAr = repPhaseLabel(phase, "نزول الرأس", "شد الأكتاف", "دفع للأعلى"),
                )
            }

            "anim_superman_hold" -> {
                val lift = 0.35f + 0.65f * smoothPulse(phase)
                val shoulder = Vec3(0f, 0.13f + lift * 0.19f, 0.32f)
                val hip = Vec3(0f, 0.09f, -0.14f)
                buildProneLineRig(
                    shoulderCenter = shoulder,
                    hipCenter = hip,
                    handL = Vec3(0.22f, 0.14f + lift * 0.26f, 0.84f),
                    handR = Vec3(-0.22f, 0.14f + lift * 0.26f, 0.84f),
                    footL = Vec3(0.12f, 0.08f + lift * 0.22f, -0.82f),
                    footR = Vec3(-0.12f, 0.08f + lift * 0.22f, -0.82f),
                    kneePoleL = Vec3(0f, 1f, 0f),
                    kneePoleR = Vec3(0f, 1f, 0f),
                    headLiftY = lift * 0.08f,
                    tensionFactor = 0.48f + lift * 0.50f,
                    phaseLabelAr = "ثبات سوبرمان للظهر",
                )
            }

            "anim_reverse_snow_angels" -> {
                val sweep = w // 0 = arms by hips, 1 = overhead
                val zArm = -0.05f + sweep * 0.85f
                val xArm = 0.24f + sin(sweep * PI.toFloat()) * 0.44f
                val yArm = 0.16f + sweep * 0.11f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.17f, 0.30f),
                    hipCenter = Vec3(0f, 0.09f, -0.14f),
                    handL = Vec3(xArm, yArm, zArm),
                    handR = Vec3(-xArm, yArm, zArm),
                    footL = Vec3(0.12f, 0.05f, -0.84f),
                    footR = Vec3(-0.12f, 0.05f, -0.84f),
                    elbowPoleL = Vec3(0.8f, 0.6f, 0f),
                    elbowPoleR = Vec3(-0.8f, 0.6f, 0f),
                    tensionFactor = 0.32f + sin(sweep * PI.toFloat()) * 0.64f,
                    phaseLabelAr = repPhaseLabel(phase, "قوس للأمام", "عصر اللوحين", "عودة للفخذين"),
                )
            }

            "anim_prone_ytw" -> {
                val stage = (p * 3f)
                val (hx, hz) = when {
                    stage < 1f -> 0.42f to 0.78f // Y
                    stage < 2f -> 0.62f to 0.36f // T
                    else -> 0.38f to 0.12f       // W
                }
                val pulse = smoothPulse(stage)
                val label = when {
                    stage < 1f -> "وضعية Y"
                    stage < 2f -> "وضعية T"
                    else -> "وضعية W"
                }
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.18f + pulse * 0.05f, 0.30f),
                    hipCenter = Vec3(0f, 0.09f, -0.14f),
                    handL = Vec3(hx, 0.22f + pulse * 0.11f, hz),
                    handR = Vec3(-hx, 0.22f + pulse * 0.11f, hz),
                    footL = Vec3(0.12f, 0.05f, -0.84f),
                    footR = Vec3(-0.12f, 0.05f, -0.84f),
                    elbowPoleL = Vec3(0.9f, 0.7f, -0.4f),
                    elbowPoleR = Vec3(-0.9f, 0.7f, -0.4f),
                    tensionFactor = 0.38f + pulse * 0.56f,
                    phaseLabelAr = label,
                )
            }

            "anim_floor_cobra_pull" -> {
                val pull = w
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.14f + pull * 0.18f, 0.30f),
                    hipCenter = Vec3(0f, 0.09f, -0.14f),
                    handL = Vec3(0.28f, 0.16f + pull * 0.18f, 0.78f - pull * 0.56f),
                    handR = Vec3(-0.28f, 0.16f + pull * 0.18f, 0.78f - pull * 0.56f),
                    footL = Vec3(0.12f, 0.05f, -0.84f),
                    footR = Vec3(-0.12f, 0.05f, -0.84f),
                    elbowPoleL = Vec3(0.6f, 0.6f, -0.8f),
                    elbowPoleR = Vec3(-0.6f, 0.6f, -0.8f),
                    headLiftY = pull * 0.09f,
                    tensionFactor = 0.28f + pull * 0.70f,
                    phaseLabelAr = repPhaseLabel(phase, "مدّ للأمام", "عصر الظهر", "سحب المرفقين"),
                )
            }

            "anim_wall_slides" -> {
                val wallZ = -0.18f
                val slide = w
                val handY = 1.38f + slide * 0.36f
                buildStandingRig(
                    pelvis = Vec3(0f, 0.88f, -0.02f),
                    handL = Vec3(0.32f - slide * 0.08f, handY, wallZ + 0.05f),
                    handR = Vec3(-0.32f + slide * 0.08f, handY, wallZ + 0.05f),
                    footL = Vec3(0.13f, 0.04f, 0.08f),
                    footR = Vec3(-0.13f, 0.04f, 0.08f),
                    elbowPoleL = Vec3(0.95f, -0.25f, -0.1f),
                    elbowPoleR = Vec3(-0.95f, -0.25f, -0.1f),
                    tensionFactor = 0.28f + slide * 0.56f,
                    phaseLabelAr = repPhaseLabel(phase, "رفع الذراعين", "فتح الكتفين", "نزول للـ W"),
                    wallZ = wallZ,
                )
            }

            "anim_shoulder_taps" -> {
                val tapLeft = p < 0.5f
                val sub = if (tapLeft) smoothPulse(p * 2f) else smoothPulse((p - 0.5f) * 2f)
                val handL = if (tapLeft) {
                    Vec3.lerp(Vec3(0.24f, 0.03f, 0.44f), Vec3(-0.16f, 0.52f, 0.41f), sub)
                } else {
                    Vec3(0.24f, 0.03f, 0.44f)
                }
                val handR = if (!tapLeft) {
                    Vec3.lerp(Vec3(-0.24f, 0.03f, 0.44f), Vec3(0.16f, 0.52f, 0.41f), sub)
                } else {
                    Vec3(-0.24f, 0.03f, 0.44f)
                }
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.56f, 0.42f),
                    hipCenter = Vec3(0f, 0.37f, -0.06f),
                    handL = handL,
                    handR = handR,
                    footL = Vec3(0.18f, 0.05f, -0.78f),
                    footR = Vec3(-0.18f, 0.05f, -0.78f),
                    tensionFactor = 0.42f + sub * 0.45f,
                    phaseLabelAr = if (tapLeft) "لمس الكتف الأيمن" else "لمس الكتف الأيسر",
                )
            }

            "anim_arm_circles" -> {
                val r = 0.16f
                val cy = sin(ang) * r
                val cz = cos(ang) * r
                buildStandingRig(
                    pelvis = Vec3(0f, 0.88f, 0f),
                    handL = Vec3(0.68f, 1.32f + cy, cz),
                    handR = Vec3(-0.68f, 1.32f + cy, -cz),
                    footL = Vec3(0.13f, 0.04f, 0f),
                    footR = Vec3(-0.13f, 0.04f, 0f),
                    elbowPoleL = Vec3(0.4f, -0.6f, -0.3f),
                    elbowPoleR = Vec3(-0.4f, -0.6f, -0.3f),
                    tensionFactor = 0.30f + smoothPulse(phase) * 0.42f,
                    phaseLabelAr = "دوائر إحماء للأكتاف",
                )
            }

            // ======================== ARMS (5) ========================
            "anim_tricep_floor_dips" -> {
                val dip = w * 0.16f
                val pelvis = Vec3(0f, 0.28f - dip, 0.0f)
                val chest = Vec3(0f, 0.62f - dip, -0.14f)
                val neck = Vec3(0f, 0.72f - dip, -0.18f)
                val head = Vec3(0f, 0.88f - dip, -0.16f)
                val sL = Vec3(0.20f, 0.64f - dip, -0.15f)
                val sR = Vec3(-0.20f, 0.64f - dip, -0.15f)
                val hL = Vec3(0.24f, 0.04f, -0.36f)
                val hR = Vec3(-0.24f, 0.04f, -0.36f)
                val hipL = pelvis + Vec3(0.11f, 0f, 0f)
                val hipR = pelvis + Vec3(-0.11f, 0f, 0f)
                val fL = Vec3(0.13f, 0.04f, 0.56f)
                val fR = Vec3(-0.13f, 0.04f, 0.56f)
                RigPose(
                    pelvis = pelvis, chest = chest, neck = neck, head = head,
                    shoulderL = sL, shoulderR = sR,
                    elbowL = solveTwoBoneIK(sL, hL, 0.28f, 0.27f, Vec3(0.25f, 0.3f, -1f)),
                    elbowR = solveTwoBoneIK(sR, hR, 0.28f, 0.27f, Vec3(-0.25f, 0.3f, -1f)),
                    wristL = hL, wristR = hR,
                    hipL = hipL, hipR = hipR,
                    kneeL = Vec3(0.13f, 0.36f - dip * 0.25f, 0.38f),
                    kneeR = Vec3(-0.13f, 0.36f - dip * 0.25f, 0.38f),
                    ankleL = fL, ankleR = fR,
                    toeL = fL + Vec3(0f, -0.02f, 0.12f),
                    toeR = fR + Vec3(0f, -0.02f, 0.12f),
                    tensionFactor = 0.35f + w * 0.65f,
                    phaseLabelAr = repPhaseLabel(phase, "ثني المرفقين", "شد الترايسبس", "دفع للأعلى"),
                    isFloorExercise = true,
                    showMat = true,
                )
            }

            "anim_diamond_hold" -> {
                val breath = smoothPulse(phase) * 0.025f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.30f + breath, 0.42f),
                    hipCenter = Vec3(0f, 0.20f + breath * 0.5f, -0.06f),
                    handL = Vec3(0.065f, 0.03f, 0.42f),
                    handR = Vec3(-0.065f, 0.03f, 0.42f),
                    footL = Vec3(0.12f, 0.05f, -0.78f),
                    footR = Vec3(-0.12f, 0.05f, -0.78f),
                    elbowPoleL = Vec3(0.45f, 0.5f, -0.8f),
                    elbowPoleR = Vec3(-0.45f, 0.5f, -0.8f),
                    tensionFactor = 0.78f + smoothPulse(phase) * 0.22f,
                    phaseLabelAr = "ثبات ماسي مشدود",
                )
            }

            "anim_commandos" -> {
                val down = w
                val shoulderY = 0.56f - down * 0.24f
                val hipY = 0.36f - down * 0.12f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, shoulderY, 0.42f),
                    hipCenter = Vec3(0f, hipY, -0.06f),
                    handL = Vec3(0.22f, 0.03f, 0.44f + down * 0.14f),
                    handR = Vec3(-0.22f, 0.03f, 0.44f + down * 0.14f),
                    footL = Vec3(0.13f, 0.05f, -0.78f),
                    footR = Vec3(-0.13f, 0.05f, -0.78f),
                    elbowPoleL = Vec3(0.18f, -0.9f, -0.35f),
                    elbowPoleR = Vec3(-0.18f, -0.9f, -0.35f),
                    tensionFactor = 0.42f + down * 0.58f,
                    phaseLabelAr = repPhaseLabel(phase, "نزول للساعدين", "ثبات سفلي", "دفع للكفين"),
                )
            }

            "anim_wall_bicep_squeeze" -> {
                val squeeze = smoothPulse(phase)
                val curlY = 1.24f + squeeze * 0.14f
                buildStandingRig(
                    pelvis = Vec3(0f, 0.88f, 0f),
                    handL = Vec3(0.26f, curlY, 0.34f - squeeze * 0.08f),
                    handR = Vec3(-0.26f, curlY, 0.34f - squeeze * 0.08f),
                    footL = Vec3(0.13f, 0.04f, 0f),
                    footR = Vec3(-0.13f, 0.04f, 0f),
                    elbowPoleL = Vec3(0.22f, -1f, 0.15f),
                    elbowPoleR = Vec3(-0.22f, -1f, 0.15f),
                    tensionFactor = 0.55f + squeeze * 0.45f,
                    phaseLabelAr = "انقباض البايسبس الأيزومتري",
                    wallZ = 0.46f,
                )
            }

            "anim_pseudo_planche_lean" -> {
                val lean = w
                val zShift = lean * 0.22f
                buildProneLineRig(
                    shoulderCenter = Vec3(0f, 0.54f - lean * 0.04f, 0.44f + zShift),
                    hipCenter = Vec3(0f, 0.36f, -0.04f + zShift * 0.85f),
                    handL = Vec3(0.25f, 0.03f, 0.38f),
                    handR = Vec3(-0.25f, 0.03f, 0.38f),
                    footL = Vec3(0.11f, 0.05f, -0.78f + zShift * 0.65f),
                    footR = Vec3(-0.11f, 0.05f, -0.78f + zShift * 0.65f),
                    tensionFactor = 0.50f + lean * 0.50f,
                    phaseLabelAr = repPhaseLabel(phase, "ميل للأمام", "ذروة الضغط", "رجوع هادئ"),
                )
            }

            else -> null
        }
    }
}

package com.example.ui.threeD

import com.example.model.RichExercise

/**
 * Strict 1-to-1 exercise animation registry across all 53 zero-equipment bodyweight exercises.
 * Zero fallback to squats: missing keys throw immediately during startup validation.
 */
object ExercisePoseLibrary {

    fun samplePose(animationKey: String, phase: Float): RigPose {
        ExercisePoseUpper.poseFor(animationKey, phase)?.let { return it }
        ExercisePoseLowerAndCore.poseFor(animationKey, phase)?.let { return it }
        throw IllegalArgumentException("Unmapped 3D animationKey (no fallback allowed): $animationKey")
    }

    /**
     * Startup check asserting every exercise in [ExerciseDatabase] has its own working 3D pose.
     */
    fun verifyAllExercisesMapped(exercises: List<RichExercise>): Boolean {
        exercises.forEach { ex ->
            val pose = samplePose(ex.animationKey, 0.35f)
            check(pose.phaseLabelAr.isNotBlank()) {
                "Empty phase label for ${ex.id} (${ex.animationKey})"
            }
        }
        return true
    }

    /**
     * Quick check so initial camera framing adapts cleanly for floor vs standing movements.
     */
    fun isFloorAnimation(animationKey: String): Boolean = samplePose(animationKey, 0f).isFloorExercise
}

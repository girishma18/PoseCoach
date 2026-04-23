package com.posecoach.pose

import com.posecoach.utils.AppConfig

class PoseStabilityTracker(
    private val threshold: Float = AppConfig.POSE_STABLE_THRESHOLD,
    private val requiredStableMs: Long = AppConfig.POSE_STABLE_DURATION_MS
) {
    private var stableStartedAt: Long? = null

    fun reset() {
        stableStartedAt = null
    }

    fun update(score: Float, timestampMs: Long): Boolean {
        if (score < threshold) {
            stableStartedAt = null
            return false
        }

        if (stableStartedAt == null) {
            stableStartedAt = timestampMs
            return false
        }

        return (timestampMs - (stableStartedAt ?: timestampMs)) >= requiredStableMs
    }
}

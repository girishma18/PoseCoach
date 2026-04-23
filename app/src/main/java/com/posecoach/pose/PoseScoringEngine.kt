package com.posecoach.pose

import com.posecoach.domain.model.LandmarkPoint
import com.posecoach.domain.model.PoseScoreResult
import kotlin.math.sqrt

class PoseScoringEngine(
    private val normalizer: LandmarkNormalizer = LandmarkNormalizer(),
    private val feedbackRuleEngine: FeedbackRuleEngine = FeedbackRuleEngine(),
    private val stabilityTracker: PoseStabilityTracker = PoseStabilityTracker()
) {
    private var smoothedScore: Float = 0f

    fun score(
        liveRaw: List<LandmarkPoint>,
        targetRaw: List<LandmarkPoint>,
        keyJoints: List<String>,
        nowMs: Long
    ): PoseScoreResult {
        if (liveRaw.isEmpty() || targetRaw.isEmpty()) {
            return PoseScoreResult(0f, emptyList(), emptyList(), false)
        }

        val live = normalizer.normalize(liveRaw)
        val target = normalizer.normalize(targetRaw)

        val weightedJointIndices = listOf(
            11 to 1.4f,
            12 to 1.4f,
            13 to 1.2f,
            14 to 1.2f,
            23 to 1.3f,
            24 to 1.3f,
            25 to 1.1f,
            26 to 1.1f,
            0 to 1.0f
        )

        var totalWeight = 0f
        var weightedDistance = 0f
        val incorrect = mutableListOf<String>()

        for ((index, weight) in weightedJointIndices) {
            if (index >= live.size || index >= target.size) continue
            val dx = live[index].x - target[index].x
            val dy = live[index].y - target[index].y
            val d = sqrt(dx * dx + dy * dy)
            weightedDistance += d * weight
            totalWeight += weight

            if (d > 0.1f) {
                incorrect.add(indexToJointName(index))
            }
        }

        val avgDistance = if (totalWeight == 0f) 1f else weightedDistance / totalWeight
        val rawScore = ((1f - avgDistance.coerceIn(0f, 1f)) * 100f).coerceIn(0f, 100f)

        smoothedScore = if (smoothedScore == 0f) rawScore else (0.75f * smoothedScore + 0.25f * rawScore)
        val stable = stabilityTracker.update(smoothedScore, nowMs)

        val suggestions = feedbackRuleEngine.suggestions(live, target, keyJoints)

        return PoseScoreResult(
            score = smoothedScore,
            incorrectJoints = incorrect.distinct().take(4),
            suggestedCorrections = suggestions,
            stablePoseDetected = stable
        )
    }

    private fun indexToJointName(index: Int): String {
        return when (index) {
            0 -> "head"
            11 -> "leftShoulder"
            12 -> "rightShoulder"
            13 -> "leftElbow"
            14 -> "rightElbow"
            23 -> "leftHip"
            24 -> "rightHip"
            25 -> "leftKnee"
            26 -> "rightKnee"
            else -> "joint_$index"
        }
    }
}

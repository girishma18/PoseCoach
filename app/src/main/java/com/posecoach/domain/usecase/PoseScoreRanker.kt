package com.posecoach.domain.usecase

import com.posecoach.domain.model.Pose
import javax.inject.Inject

/**
 * Context provided by the user (or inferred from camera) to rank poses.
 * Null means "any" — the dimension is treated as a wildcard and does not penalise a pose.
 */
data class SuggestionContext(
    val peopleType: String? = null,
    val outfit: String? = null,
    val location: String? = null,
    val style: String? = null,
    val occasion: String? = null,
    val complexity: String? = null,
    val genderFocus: String? = null,
)

/**
 * Ranks pose candidates using a weighted multi-dimension scoring model.
 *
 * Weights:
 *  peopleType  0.30
 *  outfit      0.25
 *  location    0.20
 *  style       0.10
 *  occasion    0.08
 *  complexity  0.05
 *  trending    0.02  (normalised 0–1 within the candidate set)
 *
 * A null context value for any dimension contributes its full weight automatically
 * (wildcard — the missing information should not penalise a pose).
 */
class PoseScoreRanker @Inject constructor() {

    fun rank(
        candidates: List<Pose>,
        context: SuggestionContext,
        topN: Int = 5,
    ): List<Pose> {
        if (candidates.isEmpty()) return emptyList()

        val maxTrending = candidates.maxOf { it.trendingScore }.takeIf { it > 0.0 } ?: 1.0

        return candidates
            .map { pose -> pose to computeScore(pose, context, maxTrending) }
            .sortedByDescending { (_, score) -> score }
            .take(topN)
            .map { (pose, _) -> pose }
    }

    // -------------------------------------------------------------------------

    private fun computeScore(pose: Pose, ctx: SuggestionContext, maxTrending: Double): Double {
        var total = 0.0
        total += listMatch(ctx.peopleType, pose.peopleType, weight = 0.30)
        total += listMatch(ctx.outfit, pose.outfit, weight = 0.25)
        total += listMatch(ctx.location, pose.location, weight = 0.20)
        total += listMatch(ctx.style, pose.style, weight = 0.10)
        total += scalarMatch(ctx.occasion, pose.occasion, weight = 0.08)
        total += scalarMatch(ctx.complexity, pose.complexity, weight = 0.05)
        total += (pose.trendingScore / maxTrending) * 0.02
        return total
    }

    /**
     * Scores a list-type dimension.
     * null context → full weight (wildcard).
     * Non-null → full weight if pose list contains the value (case-insensitive), 0 otherwise.
     */
    private fun listMatch(contextValue: String?, poseList: List<String>, weight: Double): Double {
        if (contextValue == null) return weight
        return if (poseList.any { it.equals(contextValue, ignoreCase = true) }) weight else 0.0
    }

    /**
     * Scores a scalar-type dimension (String?).
     * null context → full weight.
     * Non-null → full weight on exact match (case-insensitive), 0 otherwise.
     */
    private fun scalarMatch(contextValue: String?, poseValue: String?, weight: Double): Double {
        if (contextValue == null) return weight
        if (poseValue == null) return 0.0
        return if (poseValue.equals(contextValue, ignoreCase = true)) weight else 0.0
    }
}

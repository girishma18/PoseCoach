package com.posecoach.pose

import com.posecoach.domain.model.LandmarkPoint

class FeedbackRuleEngine {
    fun suggestions(
        live: List<LandmarkPoint>,
        target: List<LandmarkPoint>,
        keyJoints: List<String>
    ): List<String> {
        if (live.size != target.size || live.isEmpty()) return emptyList()

        val messages = mutableListOf<String>()
        val jointIndex = mapOf(
            "leftShoulder" to 11,
            "rightShoulder" to 12,
            "leftElbow" to 13,
            "rightElbow" to 14,
            "leftHip" to 23,
            "rightHip" to 24,
            "head" to 0
        )

        keyJoints.take(5).forEach { joint ->
            val idx = jointIndex[joint] ?: return@forEach
            if (idx >= live.size || idx >= target.size) return@forEach
            val dx = target[idx].x - live[idx].x
            val dy = target[idx].y - live[idx].y
            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
            if (distance > 0.08f) {
                val hint = when (joint) {
                    "rightElbow" -> "Raise your right arm"
                    "leftElbow" -> "Raise your left arm"
                    "head" -> if (dx > 0) "Tilt head slightly right" else "Tilt head slightly left"
                    "leftShoulder", "rightShoulder" -> "Turn a bit left"
                    else -> "Adjust your $joint"
                }
                messages.add(hint)
            }
        }

        return messages.distinct().take(2)
    }
}

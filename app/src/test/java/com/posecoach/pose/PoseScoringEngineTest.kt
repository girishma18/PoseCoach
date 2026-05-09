package com.posecoach.pose

import com.posecoach.domain.model.LandmarkPoint
import org.junit.Assert.assertTrue
import org.junit.Test

class PoseScoringEngineTest {
    @Test
    fun identical_landmarks_produce_high_score() {
        val engine = PoseScoringEngine()
        val points = List(30) { i -> LandmarkPoint(x = i / 100f, y = i / 120f) }

        val result = engine.score(
            liveRaw = points,
            targetRaw = points,
            keyJoints = listOf("leftShoulder", "rightShoulder"),
            nowMs = 1_000L
        )

        assertTrue(result.score >= 95f)
    }

    @Test
    fun very_different_landmarks_produce_lower_score() {
        val engine = PoseScoringEngine()
        // Live landmarks: joints spread in a clearly different spatial arrangement to target.
        // Must have variation within each set so normalization does not collapse them to zero.
        val live = List(30) { i ->
            LandmarkPoint(x = (i % 5) * 0.05f, y = (i / 5) * 0.05f)
        }
        val target = List(30) { i ->
            LandmarkPoint(x = 0.9f - (i % 5) * 0.05f, y = 0.9f - (i / 5) * 0.05f)
        }

        val result = engine.score(
            liveRaw = live,
            targetRaw = target,
            keyJoints = listOf("leftShoulder", "rightShoulder"),
            nowMs = 1_000L
        )

        assertTrue("Expected score < 70 but was ${result.score}", result.score < 70f)
    }
}

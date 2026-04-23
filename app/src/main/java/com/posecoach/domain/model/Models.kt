package com.posecoach.domain.model

data class LandmarkPoint(
    val x: Float,
    val y: Float,
    val z: Float = 0f,
    val visibility: Float = 1f
)

data class HintRule(
    val joint: String,
    val operator: String,
    val threshold: Float,
    val message: String
)

data class PoseTemplate(
    val id: String,
    val name: String,
    val category: String,
    val difficulty: String,
    val previewImage: String,
    val targetLandmarks: List<LandmarkPoint>,
    val keyJoints: List<String>,
    val hintRules: List<HintRule>,
    val tags: List<String>
)

data class PoseSession(
    val sessionId: String,
    val poseId: String,
    val startedAt: Long,
    val endedAt: Long?,
    val bestScore: Float,
    val autoCaptured: Boolean,
    val success: Boolean,
    val feedbackCount: Int
)

data class CapturedPhoto(
    val photoId: String,
    val sessionId: String,
    val poseId: String,
    val filePath: String,
    val createdAt: Long,
    val bestScoreAtCapture: Float
)

data class PoseScoreResult(
    val score: Float,
    val incorrectJoints: List<String>,
    val suggestedCorrections: List<String>,
    val stablePoseDetected: Boolean
)

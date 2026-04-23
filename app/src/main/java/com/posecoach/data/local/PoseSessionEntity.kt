package com.posecoach.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pose_sessions")
data class PoseSessionEntity(
    @PrimaryKey val sessionId: String,
    val poseId: String,
    val startedAt: Long,
    val endedAt: Long?,
    val bestScore: Float,
    val autoCaptured: Boolean,
    val success: Boolean,
    val feedbackCount: Int
)

package com.posecoach.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pose_templates")
data class PoseTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val difficulty: String,
    val previewImage: String,
    val targetLandmarksJson: String,
    val keyJointsJson: String,
    val hintRulesJson: String,
    val tagsJson: String
)

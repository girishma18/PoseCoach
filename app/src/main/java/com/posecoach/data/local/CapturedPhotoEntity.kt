package com.posecoach.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "captured_photos")
data class CapturedPhotoEntity(
    @PrimaryKey val photoId: String,
    val sessionId: String,
    val poseId: String,
    val filePath: String,
    val createdAt: Long,
    val bestScoreAtCapture: Float
)

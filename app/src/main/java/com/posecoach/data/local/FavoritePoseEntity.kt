package com.posecoach.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_poses")
data class FavoritePoseEntity(
    @PrimaryKey val poseId: String,
    val createdAt: Long
)

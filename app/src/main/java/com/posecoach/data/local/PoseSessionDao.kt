package com.posecoach.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PoseSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: PoseSessionEntity)

    @Query("SELECT * FROM pose_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<PoseSessionEntity>>
}

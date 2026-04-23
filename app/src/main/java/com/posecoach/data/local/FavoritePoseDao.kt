package com.posecoach.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritePoseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoritePoseEntity)

    @Query("DELETE FROM favorite_poses WHERE poseId = :poseId")
    suspend fun deleteByPoseId(poseId: String)

    @Query("SELECT * FROM favorite_poses")
    fun observeAll(): Flow<List<FavoritePoseEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_poses WHERE poseId = :poseId)")
    suspend fun isFavorite(poseId: String): Boolean
}

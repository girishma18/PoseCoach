package com.posecoach.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PoseTemplateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(poses: List<PoseTemplateEntity>)

    @Query("SELECT * FROM pose_templates")
    fun observeAll(): Flow<List<PoseTemplateEntity>>

    @Query("SELECT DISTINCT category FROM pose_templates ORDER BY category")
    fun observeCategories(): Flow<List<String>>

    @Query("SELECT * FROM pose_templates WHERE category = :category ORDER BY name")
    fun observeByCategory(category: String): Flow<List<PoseTemplateEntity>>

    @Query("SELECT * FROM pose_templates WHERE id = :poseId LIMIT 1")
    fun observeById(poseId: String): Flow<PoseTemplateEntity?>

    @Query("SELECT COUNT(*) FROM pose_templates")
    suspend fun count(): Int
}

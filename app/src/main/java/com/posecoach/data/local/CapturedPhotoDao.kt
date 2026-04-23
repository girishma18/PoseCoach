package com.posecoach.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CapturedPhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(photo: CapturedPhotoEntity)

    @Query("SELECT * FROM captured_photos WHERE sessionId = :sessionId")
    fun observeBySession(sessionId: String): Flow<List<CapturedPhotoEntity>>
}

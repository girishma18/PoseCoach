package com.posecoach.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PoseTemplateEntity::class,
        PoseSessionEntity::class,
        FavoritePoseEntity::class,
        CapturedPhotoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PoseCoachDatabase : RoomDatabase() {
    abstract fun poseTemplateDao(): PoseTemplateDao
    abstract fun poseSessionDao(): PoseSessionDao
    abstract fun favoritePoseDao(): FavoritePoseDao
    abstract fun capturedPhotoDao(): CapturedPhotoDao

    companion object {
        @Volatile
        private var INSTANCE: PoseCoachDatabase? = null

        fun getInstance(context: Context): PoseCoachDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PoseCoachDatabase::class.java,
                    "posecoach.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

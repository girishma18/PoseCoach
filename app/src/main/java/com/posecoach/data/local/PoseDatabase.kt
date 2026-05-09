package com.posecoach.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context

@Database(
    entities = [CachedPoseEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PoseDatabase : RoomDatabase() {
    abstract fun cachedPoseDao(): CachedPoseDao

    companion object {
        @Volatile private var INSTANCE: PoseDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cached_poses ADD COLUMN localImagePath TEXT")
                db.execSQL("ALTER TABLE cached_poses ADD COLUMN searchQuery TEXT")
            }
        }

        fun getInstance(context: Context): PoseDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PoseDatabase::class.java,
                    "pose_coach.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

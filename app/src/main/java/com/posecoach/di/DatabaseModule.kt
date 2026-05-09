package com.posecoach.di

import android.content.Context
import com.posecoach.data.local.CachedPoseDao
import com.posecoach.data.local.FavoritePoseDao
import com.posecoach.data.local.PoseCoachDatabase
import com.posecoach.data.local.PoseDatabase
import com.posecoach.data.local.PoseSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePoseDatabase(@ApplicationContext context: Context): PoseDatabase =
        PoseDatabase.getInstance(context)

    @Provides
    fun provideCachedPoseDao(db: PoseDatabase): CachedPoseDao = db.cachedPoseDao()

    @Provides
    @Singleton
    fun providePoseCoachDatabase(@ApplicationContext context: Context): PoseCoachDatabase =
        PoseCoachDatabase.getInstance(context)

    @Provides
    fun provideFavoritePoseDao(db: PoseCoachDatabase): FavoritePoseDao = db.favoritePoseDao()

    @Provides
    fun providePoseSessionDao(db: PoseCoachDatabase): PoseSessionDao = db.poseSessionDao()
}

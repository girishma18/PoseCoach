package com.posecoach.data.repository

import com.posecoach.domain.model.CapturedPhoto
import com.posecoach.domain.model.PoseSession
import com.posecoach.domain.model.PoseTemplate
import kotlinx.coroutines.flow.Flow

interface PoseRepository {
    fun categories(): Flow<List<String>>
    fun posesByCategory(category: String): Flow<List<PoseTemplate>>
    fun poseById(poseId: String): Flow<PoseTemplate?>
    fun favorites(): Flow<Set<String>>
    fun favoritePoses(): Flow<List<PoseTemplate>>
    fun history(): Flow<List<PoseSession>>

    suspend fun toggleFavorite(poseId: String)
    suspend fun upsertSession(session: PoseSession)
    suspend fun savePhoto(photo: CapturedPhoto)
}

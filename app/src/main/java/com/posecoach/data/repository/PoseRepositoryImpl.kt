package com.posecoach.data.repository

import android.content.Context
import com.posecoach.data.local.FavoritePoseEntity
import com.posecoach.data.local.PoseCoachDatabase
import com.posecoach.domain.model.CapturedPhoto
import com.posecoach.domain.model.PoseSession
import com.posecoach.domain.model.PoseTemplate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class PoseRepositoryImpl(
    private val context: Context,
    private val db: PoseCoachDatabase
) : PoseRepository {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        ioScope.launch { seedIfNeeded() }
    }

    override fun categories(): Flow<List<String>> = db.poseTemplateDao().observeCategories()

    override fun posesByCategory(category: String): Flow<List<PoseTemplate>> {
        return db.poseTemplateDao().observeByCategory(category).map { list -> list.map { it.toDomain() } }
    }

    override fun poseById(poseId: String): Flow<PoseTemplate?> {
        return db.poseTemplateDao().observeById(poseId).map { it?.toDomain() }
    }

    override fun favorites(): Flow<Set<String>> {
        return db.favoritePoseDao().observeAll().map { favorites -> favorites.map { it.poseId }.toSet() }
    }

    override fun favoritePoses(): Flow<List<PoseTemplate>> {
        return combine(
            db.poseTemplateDao().observeAll(),
            db.favoritePoseDao().observeAll()
        ) { poses, favorites ->
            val favoriteIds = favorites.map { it.poseId }.toSet()
            poses.filter { it.id in favoriteIds }.map { it.toDomain() }
        }
    }

    override fun history(): Flow<List<PoseSession>> {
        return db.poseSessionDao().observeAll().map { sessions -> sessions.map { it.toDomain() } }
    }

    override suspend fun toggleFavorite(poseId: String) {
        val isFavorite = db.favoritePoseDao().isFavorite(poseId)
        if (isFavorite) {
            db.favoritePoseDao().deleteByPoseId(poseId)
        } else {
            db.favoritePoseDao().upsert(FavoritePoseEntity(poseId = poseId, createdAt = System.currentTimeMillis()))
        }
    }

    override suspend fun upsertSession(session: PoseSession) {
        db.poseSessionDao().upsert(session.toEntity())
    }

    override suspend fun savePhoto(photo: CapturedPhoto) {
        db.capturedPhotoDao().upsert(photo.toEntity())
    }

    private suspend fun seedIfNeeded() {
        if (db.poseTemplateDao().count() > 0) return
        val seedData = PoseAssetSeeder(context).loadFromAssets()
        db.poseTemplateDao().upsertAll(seedData)
        db.poseTemplateDao().observeAll().first()
    }
}

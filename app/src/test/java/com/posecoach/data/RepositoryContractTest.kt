package com.posecoach.data

import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.CapturedPhoto
import com.posecoach.domain.model.HintRule
import com.posecoach.domain.model.LandmarkPoint
import com.posecoach.domain.model.PoseSession
import com.posecoach.domain.model.PoseTemplate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryContractTest {
    @Test
    fun toggle_favorite_updates_flow() = runBlocking {
        val repository = FakePoseRepository()
        repository.toggleFavorite("p1")

        val values = repository.favorites().first()
        assertTrue("p1" in values)
    }
}

private class FakePoseRepository : PoseRepository {
    private val categoriesFlow = MutableStateFlow(listOf("Casual"))
    private val templates = MutableStateFlow(
        listOf(
            PoseTemplate(
                id = "p1",
                name = "Test",
                category = "Casual",
                difficulty = "Easy",
                previewImage = "",
                targetLandmarks = listOf(LandmarkPoint(0f, 0f)),
                keyJoints = listOf("head"),
                hintRules = listOf(HintRule("head", "gt", 0f, "Raise your chin")),
                tags = emptyList()
            )
        )
    )
    private val favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    private val historyFlow = MutableStateFlow<List<PoseSession>>(emptyList())

    override fun categories(): Flow<List<String>> = categoriesFlow

    override fun posesByCategory(category: String): Flow<List<PoseTemplate>> {
        return templates.map { list -> list.filter { it.category == category } }
    }

    override fun poseById(poseId: String): Flow<PoseTemplate?> {
        return templates.map { list -> list.firstOrNull { it.id == poseId } }
    }

    override fun favorites(): Flow<Set<String>> = favoriteIds

    override fun favoritePoses(): Flow<List<PoseTemplate>> {
        return templates.map { list -> list.filter { it.id in favoriteIds.value } }
    }

    override fun history(): Flow<List<PoseSession>> = historyFlow

    override suspend fun toggleFavorite(poseId: String) {
        favoriteIds.value = if (poseId in favoriteIds.value) {
            favoriteIds.value - poseId
        } else {
            favoriteIds.value + poseId
        }
    }

    override suspend fun upsertSession(session: PoseSession) {
        historyFlow.value = historyFlow.value + session
    }

    override suspend fun savePhoto(photo: CapturedPhoto) = Unit
}

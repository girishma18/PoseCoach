package com.posecoach.data.repository

import com.posecoach.data.local.CachedPoseDao
import com.posecoach.data.local.CachedPoseEntity
import com.posecoach.network.PoseApiService
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PoseRepositoryLocationFilterTest {

    @Test
    fun indoorFilter_excludesDefinitiveOutdoorTags() = runTest {
        val dao = mockk<CachedPoseDao>()
        val api = mockk<PoseApiService>(relaxed = true)

        val entities = listOf(
            entity(id = "indoor_ok", location = "indoor|home"),
            entity(id = "outdoor_bleed", location = "outdoor|urban|cafe"),
            entity(id = "indoor_stage_ok", location = "stage|studio")
        )

        every {
            dao.getFilteredFlow(
                outfit = any(),
                location = null,
                peopleType = any(),
                style = any(),
                occasion = any(),
                complexity = any(),
                genderFocus = any(),
                limit = any()
            )
        } returns flowOf(entities)

        val repository = PoseRepository(api, dao)

        val result = repository
            .getFilteredLocal(location = "indoor", limit = 10)
            .first()

        val ids = result.map { it.id }
        assertEquals(listOf("indoor_ok", "indoor_stage_ok"), ids)
        assertTrue("outdoor-tagged pose must be excluded from indoor", "outdoor_bleed" !in ids)
    }

    @Test
    fun outdoorFilter_excludesDefinitiveIndoorTags() = runTest {
        val dao = mockk<CachedPoseDao>()
        val api = mockk<PoseApiService>(relaxed = true)

        val entities = listOf(
            entity(id = "outdoor_ok", location = "outdoor|urban"),
            entity(id = "indoor_bleed", location = "indoor|home|garden"),
            entity(id = "beach_ok", location = "beach|nature")
        )

        every {
            dao.getFilteredFlow(
                outfit = any(),
                location = null,
                peopleType = any(),
                style = any(),
                occasion = any(),
                complexity = any(),
                genderFocus = any(),
                limit = any()
            )
        } returns flowOf(entities)

        val repository = PoseRepository(api, dao)

        val result = repository
            .getFilteredLocal(location = "outdoor", limit = 10)
            .first()

        val ids = result.map { it.id }
        assertEquals(listOf("outdoor_ok", "beach_ok"), ids)
        assertTrue("indoor-tagged pose must be excluded from outdoor", "indoor_bleed" !in ids)
    }

    private fun entity(id: String, location: String): CachedPoseEntity = CachedPoseEntity(
        id = id,
        name = "Pose $id",
        imageUrl = "https://example.com/$id.jpg",
        sourcePhotographer = null,
        isAutoIngested = true,
        peopleType = "solo_female",
        outfit = "casual",
        location = location,
        style = "portrait",
        cameraAngle = "front",
        complexity = "easy",
        mood = null,
        genderFocus = "unisex",
        occasion = null,
        steps = "step1",
        microTips = "tip1",
        commonMistakes = "",
        cameraDistance = null,
        cameraHeight = null,
        cameraTilt = null,
        framing = null,
        lightingType = null,
        lightingTip = null,
        viewsCount = 0,
        savesCount = 0,
        usageCount = 0,
        trendingScore = 10.0,
        bucket = "library"
    )
}

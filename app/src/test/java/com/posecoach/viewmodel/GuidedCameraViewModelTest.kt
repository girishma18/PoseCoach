package com.posecoach.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.posecoach.camera.SceneContextAnalyzer
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.Pose
import com.posecoach.domain.usecase.PoseScoreRanker
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GuidedCameraViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: PoseRepository
    private lateinit var ranker: PoseScoreRanker
    private lateinit var analyzer: SceneContextAnalyzer

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        ranker = mockk(relaxed = true)
        analyzer = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun blankPoseId_startsCameraContextMode() = runTest {
        val vm = GuidedCameraViewModel(
            savedStateHandle = SavedStateHandle(mapOf("poseId" to "")),
            repository = repository,
            ranker = ranker,
            sceneContextAnalyzer = analyzer
        )

        advanceUntilIdle()

        assertNull(vm.guidedPose.value)
        assertEquals(true, vm.isInferenceRunning.value)
        coVerify(exactly = 0) { repository.getPoseById(any()) }
    }

    @Test
    fun validPoseId_guidedPoseEmitted() = runTest {
        val pose = testPose(id = "pose_1")
        coEvery { repository.getPoseById("pose_1") } returns pose

        val vm = GuidedCameraViewModel(
            savedStateHandle = SavedStateHandle(mapOf("poseId" to "pose_1")),
            repository = repository,
            ranker = ranker,
            sceneContextAnalyzer = analyzer
        )

        advanceUntilIdle()

        assertEquals(pose, vm.guidedPose.value)
        assertEquals(false, vm.isLoading.value)
        assertEquals(false, vm.isInferenceRunning.value)
    }

    @Test
    fun repositoryError_guidedPoseNull_nocrash() = runTest {
        coEvery { repository.getPoseById("pose_broken") } throws IllegalStateException("boom")

        val vm = GuidedCameraViewModel(
            savedStateHandle = SavedStateHandle(mapOf("poseId" to "pose_broken")),
            repository = repository,
            ranker = ranker,
            sceneContextAnalyzer = analyzer
        )

        advanceUntilIdle()

        assertNull(vm.guidedPose.value)
        assertEquals(false, vm.isLoading.value)
        assertEquals(false, vm.isInferenceRunning.value)
    }

    private fun testPose(id: String): Pose {
        return Pose(
            id = id,
            name = "Test Pose",
            imageUrl = "https://example.com/test.jpg",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual"),
            location = listOf("indoor"),
            style = listOf("portrait"),
            cameraAngle = listOf("eye_level"),
            complexity = "easy",
            mood = null,
            genderFocus = "unisex",
            occasion = null,
            steps = listOf("Stand centered"),
            microTips = listOf("Relax shoulders"),
            commonMistakes = emptyList(),
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = null,
            lightingTip = "Face a window",
            viewsCount = 0,
            savesCount = 0,
            usageCount = 0,
            trendingScore = 0.0,
            sourcePhotographer = null,
            isAutoIngested = false
        )
    }
}

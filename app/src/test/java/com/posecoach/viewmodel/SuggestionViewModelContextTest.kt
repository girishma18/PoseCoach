package com.posecoach.viewmodel

import com.posecoach.data.LocalPoseSeeder
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.Pose
import com.posecoach.domain.usecase.PoseScoreRanker
import com.posecoach.domain.usecase.SuggestionContext
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SuggestionViewModelContextTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun setters_updateManualFilters() {
        val repository = mockk<PoseRepository>(relaxed = true)
        val ranker = mockk<PoseScoreRanker>(relaxed = true)
        val seeder = mockk<LocalPoseSeeder>(relaxed = true)
        val vm = SuggestionViewModel(repository, ranker, seeder)

        vm.onOutfitChange("lehenga")
        vm.onLocationChange("outdoor")
        vm.onPeopleTypeChange("couple")

        assertEquals("lehenga", vm.outfit)
        assertEquals("outdoor", vm.location)
        assertEquals("couple", vm.peopleType)
    }

    @Test
    fun suggest_ranksAndPublishesResults() = runTest {
        val repository = mockk<PoseRepository>()
        val ranker = mockk<PoseScoreRanker>()
        val seeder = mockk<LocalPoseSeeder>(relaxed = true)
        val candidates = listOf(testPoseWith(1), testPoseWith(2))

        coEvery { repository.countAllPoses() } returns 10
        every {
            repository.getFilteredLocal(
                outfit = any(), location = any(), peopleType = any(),
                style = any(), occasion = any(), complexity = any(),
                genderFocus = any(), limit = any()
            )
        } returns flowOf(candidates)

        every { ranker.rank(any(), any<SuggestionContext>(), topN = 5) } returns listOf(candidates.first())

        val vm = SuggestionViewModel(repository, ranker, seeder)
        vm.suggest()
        advanceUntilIdle()

        assertTrue(vm.hasSearched)
        assertEquals(1, vm.results.size)
        assertEquals("pose_1", vm.results.first().id)
    }

    @Test
    fun suggest_returnsAtLeastFive_whenDbHasFiveOrMorePoses() = runTest {
        val repository = mockk<PoseRepository>()
        val ranker = PoseScoreRanker()
        val seeder = mockk<LocalPoseSeeder>(relaxed = true)

        val dbPoses = (1..10).map { testPoseWith(it) }
        coEvery { repository.countAllPoses() } returns dbPoses.size
        every {
            repository.getFilteredLocal(
                outfit = any(), location = any(), peopleType = any(),
                style = any(), occasion = any(), complexity = any(),
                genderFocus = any(), limit = any()
            )
        } returns flowOf(dbPoses)

        val vm = SuggestionViewModel(repository, ranker, seeder)
    vm.onOutfitChange("casual")
    vm.onLocationChange("outdoor")
        vm.onPeopleTypeChange("group")
        vm.suggest()
        advanceUntilIdle()

        assertTrue("hasSearched must be true", vm.hasSearched)
        assertEquals("Must return exactly 5 suggestions", 5, vm.results.size)
    }

    @Test
    fun suggest_triggersSeeding_whenDbHasFewPoses() = runTest {
        val repository = mockk<PoseRepository>()
        val ranker = PoseScoreRanker()
        val seeder = mockk<LocalPoseSeeder>(relaxed = true)

        coEvery { repository.countAllPoses() } returns 2
        coEvery { seeder.seedIfEmpty(any()) } returns Unit
        val dbPoses = (1..10).map { testPoseWith(it) }
        every {
            repository.getFilteredLocal(
                outfit = any(), location = any(), peopleType = any(),
                style = any(), occasion = any(), complexity = any(),
                genderFocus = any(), limit = any()
            )
        } returns flowOf(dbPoses)

        val vm = SuggestionViewModel(repository, ranker, seeder)
        vm.suggest()
        advanceUntilIdle()

        coVerify(exactly = 1) { seeder.seedIfEmpty(any()) }
        assertEquals(5, vm.results.size)
    }

    @Test
    fun suggest_preventsDoubleTap_whileLoading() = runTest {
        val repository = mockk<PoseRepository>()
        val ranker = mockk<PoseScoreRanker>(relaxed = true)
        val seeder = mockk<LocalPoseSeeder>(relaxed = true)

        coEvery { repository.countAllPoses() } returns 10
        every {
            repository.getFilteredLocal(any(), any(), any(), any(), any(), any(), any(), any())
        } returns flowOf(emptyList())

        val vm = SuggestionViewModel(repository, ranker, seeder)
        vm.suggest()
        val loadingAfterFirstCall = vm.isLoading
        vm.suggest()

        assertTrue("isLoading must be true after first suggest()", loadingAfterFirstCall)
        advanceUntilIdle()
        assertFalse("isLoading must be false after completion", vm.isLoading)
    }

    @Test
    fun suggest_returnsEmpty_forUnsupportedCombination_withoutQueryingRepository() = runTest {
        val repository = mockk<PoseRepository>()
        val ranker = mockk<PoseScoreRanker>(relaxed = true)
        val seeder = mockk<LocalPoseSeeder>(relaxed = true)

        val vm = SuggestionViewModel(repository, ranker, seeder)
        // saree + solo_male is still an unsupported combination (no curated config covers it)
        vm.onOutfitChange("saree")
        vm.onLocationChange("")
        vm.onPeopleTypeChange("solo_male")
        vm.suggest()

        advanceUntilIdle()

        assertTrue("hasSearched must be true", vm.hasSearched)
        assertTrue("Unsupported combo must return no suggestions", vm.results.isEmpty())
        assertFalse("isLoading must be false after completion", vm.isLoading)

        coVerify(exactly = 0) { repository.countAllPoses() }
        verify(exactly = 0) {
            repository.getFilteredLocal(any(), any(), any(), any(), any(), any(), any(), any())
        }
    }

    @Test
    fun suggest_relaxesOutfitBeforeLocation_inFallback() = runTest {
        // Regression: for a still-supported combination, outfit must be relaxed
        // while keeping the location and peopleType before location is dropped.
        val repository = mockk<PoseRepository>()
        val ranker = mockk<PoseScoreRanker>()
        val seeder = mockk<LocalPoseSeeder>(relaxed = true)

        val outdoorMalePoses = (1..10).map {
            testPoseWith(
                it,
                location = listOf("outdoor", "urban"),
                outfit = listOf("western")
            )
        }

        coEvery { repository.countAllPoses() } returns 10

        // Supported combo: kurta + outdoor + solo_male.
        // Strict tier returns no data, but relaxing outfit while keeping location should work.
        every {
            repository.getFilteredLocal(
                outfit = "kurta", location = "outdoor",
                peopleType = "solo_male", style = any(), occasion = any(),
                complexity = any(), genderFocus = any(), limit = any()
            )
        } returns flowOf(emptyList())

        // Tier 2: drop outfit, keep location + peopleType.
        every {
            repository.getFilteredLocal(
                outfit = null, location = "outdoor",
                peopleType = "solo_male", style = any(), occasion = any(),
                complexity = any(), genderFocus = any(), limit = any()
            )
        } returns flowOf(outdoorMalePoses)

        every {
            repository.getFilteredLocal(
                outfit = null, location = "outdoor",
                peopleType = null, style = any(), occasion = any(),
                complexity = any(), genderFocus = any(), limit = any()
            )
        } returns flowOf(outdoorMalePoses)

        // Any location-dropped tier → empty (so results MUST come from the outfit-relaxed tier)
        every {
            repository.getFilteredLocal(
                outfit = any(), location = null,
                peopleType = any(), style = any(), occasion = any(),
                complexity = any(), genderFocus = any(), limit = any()
            )
        } returns flowOf(emptyList())

        // Ranker returns first 5 from whatever candidates accumulate
        every { ranker.rank(any(), any(), topN = any()) } answers {
            firstArg<List<Pose>>().take(5)
        }

        val vm = SuggestionViewModel(repository, ranker, seeder)
        vm.onOutfitChange("kurta")
        vm.onLocationChange("outdoor")
        vm.onPeopleTypeChange("solo_male")
        vm.suggest()
        advanceUntilIdle()

        assertTrue("hasSearched must be true", vm.hasSearched)
        assertEquals("Must return 5 suggestions", 5, vm.results.size)

        // Verify that the outfit-relaxed + location-kept tier was called.
        verify(atLeast = 1) {
            repository.getFilteredLocal(
                outfit = null, location = "outdoor",
                peopleType = "solo_male", style = any(), occasion = any(),
                complexity = any(), genderFocus = any(), limit = any()
            )
        }

        // All 5 results must be from the location-preserving tier.
        vm.results.forEach { pose ->
            assertTrue(
                "Expected outdoor pose but got location=${pose.location}",
                pose.location.contains("outdoor")
            )
        }
    }

    // ---- Helpers --------------------------------------------------------

    private fun testPoseWith(
        num: Int,
        location: List<String> = listOf("indoor"),
        outfit: List<String> = listOf("casual"),
    ): Pose = Pose(
        id = "pose_$num",
        name = "Test Pose $num",
        imageUrl = "https://example.com/pose_$num.jpg",
        peopleType = listOf("solo_female"),
        outfit = outfit,
        location = location,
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
        trendingScore = num * 1.0,
        sourcePhotographer = null,
        isAutoIngested = false
    )
}

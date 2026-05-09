package com.posecoach.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posecoach.data.LocalPoseSeeder
import com.posecoach.data.SuggestionCombinationMatrix
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.Pose
import com.posecoach.domain.usecase.PoseScoreRanker
import com.posecoach.domain.usecase.SuggestionContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the manual "Suggest a Pose" screen.
 *
 * This flow intentionally stays camera-free. Camera-led context inference
 * lives in CameraScreen + GuidedCameraViewModel.
 */
@HiltViewModel
class SuggestionViewModel @Inject constructor(
    private val repository: PoseRepository,
    private val ranker: PoseScoreRanker,
    private val seeder: LocalPoseSeeder,
) : ViewModel() {

    private data class FilterQuery(
        val outfit: String?,
        val location: String?,
        val peopleType: String?,
        val genderFocus: String?,
    )

    private companion object {
        private const val TARGET_CANDIDATES = 25
        private const val QUERY_LIMIT = 100
    }

    // Empty string means "any" (wildcard). Null is not used for UI state.
    var outfit by mutableStateOf("casual");        private set
    var location by mutableStateOf("indoor");      private set
    var peopleType by mutableStateOf("");          private set
    var genderFocus by mutableStateOf("");         private set

    var results by mutableStateOf<List<Pose>>(emptyList()); private set
    var isLoading by mutableStateOf(false);           private set
    var hasSearched by mutableStateOf(false);         private set

    init {
        // Top up any new/missing categories in the background so that newly-added
        // CategoryConfig entries get their Pexels photos even when the user goes
        // straight to the Suggest screen (skipping the Pose Library that normally
        // triggers PoseViewModel.seedIfEmpty).
        viewModelScope.launch {
            runCatching { seeder.seedIfEmpty() }
        }
    }

    fun onOutfitChange(v: String)      { outfit = v }
    fun onLocationChange(v: String)    { location = v }
    fun onPeopleTypeChange(v: String)  { peopleType = v }
    fun onGenderFocusChange(v: String) { genderFocus = v }

    fun suggest() {
        if (isLoading) return
        isLoading = true
        viewModelScope.launch {

            val selectedOutfit = outfit.ifBlank { null }
            val selectedLocation = location.ifBlank { null }
            val selectedPeopleType = peopleType.ifBlank { null }

            if (!SuggestionCombinationMatrix.isSupported(
                    outfit = selectedOutfit,
                    location = selectedLocation,
                    peopleType = selectedPeopleType,
                )
            ) {
                results = emptyList()
                hasSearched = true
                isLoading = false
                return@launch
            }

            // Always apply tag corrections for already-ingested libraries.
            seeder.applyDataCorrections()

            val baseContext = SuggestionContext(
                peopleType = selectedPeopleType,
                outfit = selectedOutfit,
                location = selectedLocation,
                style = null,
                occasion = null,
                complexity = null,
                genderFocus = genderFocus.ifBlank { null },
            )

            val candidates = linkedMapOf<String, Pose>()
            val tiers = buildQueryTiers(baseContext)

            for (query in tiers) {
                val batch = repository.getFilteredLocal(
                    outfit = query.outfit,
                    location = query.location,
                    peopleType = query.peopleType,
                    style = null,
                    occasion = null,
                    complexity = null,
                    genderFocus = query.genderFocus,
                    limit = QUERY_LIMIT,
                ).first()

                for (pose in batch) {
                    candidates.putIfAbsent(pose.imageUrl.ifBlank { pose.id }, pose)
                }

                if (candidates.size >= TARGET_CANDIDATES) break
            }

            results = ranker.rank(candidates.values.toList(), baseContext, topN = 5)
            hasSearched = true
            isLoading = false
        }
    }

    private fun buildQueryTiers(base: SuggestionContext): List<FilterQuery> {
        val strict = FilterQuery(
            outfit = base.outfit,
            location = base.location,
            peopleType = base.peopleType,
            genderFocus = base.genderFocus,
        )

        return listOf(
            // Tier 1: all strict
            strict,
            // Tier 2: relax outfit — KEEP location so specific locations (wedding_stage, beach…)
            //         still return location-correct poses before any location relaxation.
            strict.copy(outfit = null, genderFocus = null),
            // Tier 3: relax outfit + peopleType — still keep location
            strict.copy(outfit = null, peopleType = null, genderFocus = null),
            // Tier 4: drop location (keep outfit + peopleType for a last outfit-specific pass)
            strict.copy(location = null, genderFocus = null),
            // Tier 5: drop outfit + location — peopleType only
            strict.copy(outfit = null, location = null, genderFocus = null),
            // Tier 6: universal fallback — no filters at all
            strict.copy(outfit = null, location = null, peopleType = null, genderFocus = null),
        )
    }
}

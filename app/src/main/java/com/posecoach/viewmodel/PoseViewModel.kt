package com.posecoach.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posecoach.data.LocalPoseSeeder
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.Pose
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class IngestState { IDLE, RUNNING, DONE, ERROR }

/**
 * Drives the Pose Library screen (Trending + Latest sections).
 *
 * On first launch it triggers [LocalPoseSeeder.seedIfEmpty] which either:
 *  - fetches ~400 Pexels photos (if PEXELS_API_KEY is configured), or
 *  - falls back to the 12 poses bundled in assets/poses.json.
 *
 * [ingestState] and [ingestProgress] expose progress to the UI.
 */
@HiltViewModel
class PoseViewModel @Inject constructor(
    private val repository: PoseRepository,
    private val seeder: LocalPoseSeeder
) : ViewModel() {

    val trending: StateFlow<List<Pose>> = repository.getTrending()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val latest: StateFlow<List<Pose>> = repository.getLatest()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _ingestState = MutableStateFlow(IngestState.IDLE)
    val ingestState: StateFlow<IngestState> = _ingestState.asStateFlow()

    /** (categoriesFinished, totalCategories) during a Pexels bulk fetch. */
    private val _ingestProgress = MutableStateFlow(0 to 0)
    val ingestProgress: StateFlow<Pair<Int, Int>> = _ingestProgress.asStateFlow()

    init {
        viewModelScope.launch {
            _ingestState.value = IngestState.RUNNING
            runCatching {
                seeder.seedIfEmpty { done, total ->
                    _ingestProgress.value = done to total
                }
            }.onFailure {
                _errorMessage.value = "Photo fetch failed: ${it.message}"
                _ingestState.value = IngestState.ERROR
            }
            _ingestState.value = IngestState.DONE
            // Attempt network refresh in the background (silently fails without credentials)
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            runCatching { repository.refreshTrending() }
                .onFailure { _errorMessage.value = "Failed to load trending poses: ${it.message}" }
        }
        viewModelScope.launch {
            runCatching { repository.refreshLatest() }
                .onFailure { _errorMessage.value = "Failed to load latest poses: ${it.message}" }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}


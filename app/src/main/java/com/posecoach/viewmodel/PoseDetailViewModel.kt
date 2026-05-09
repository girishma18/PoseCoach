package com.posecoach.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.Pose
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the Pose Detail screen.
 *
 * Reads pose id from SavedStateHandle (injected by Hilt Navigation Compose).
 * Increments views_count when the pose is loaded.
 */
@HiltViewModel
class PoseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PoseRepository
) : ViewModel() {

    private val poseId: String = checkNotNull(savedStateHandle["id"])

    private val _pose = MutableStateFlow<Pose?>(null)
    val pose: StateFlow<Pose?> = _pose

    init {
        viewModelScope.launch {
            _pose.value = repository.getPoseById(poseId)
            // Fire-and-forget view increment
            repository.incrementViews(poseId)
        }
    }

    fun onTryThisPose() {
        viewModelScope.launch { repository.incrementUsage(poseId) }
    }
}

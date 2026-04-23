package com.posecoach.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.PoseTemplate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PoseDetailViewModel(
    repository: PoseRepository,
    poseId: String
) : ViewModel() {
    private val _pose = MutableStateFlow<PoseTemplate?>(null)
    val pose: StateFlow<PoseTemplate?> = _pose.asStateFlow()

    init {
        viewModelScope.launch {
            repository.poseById(poseId).collectLatest { _pose.value = it }
        }
    }

    companion object {
        fun factory(repository: PoseRepository, poseId: String): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PoseDetailViewModel(repository, poseId) as T
                }
            }
        }
    }
}

package com.posecoach.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.PoseSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HistoryViewModel(repository: PoseRepository) : ViewModel() {
    private val _sessions = MutableStateFlow<List<PoseSession>>(emptyList())
    val sessions: StateFlow<List<PoseSession>> = _sessions.asStateFlow()

    init {
        viewModelScope.launch {
            repository.history().collectLatest { _sessions.value = it }
        }
    }

    companion object {
        fun factory(repository: PoseRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HistoryViewModel(repository) as T
                }
            }
        }
    }
}

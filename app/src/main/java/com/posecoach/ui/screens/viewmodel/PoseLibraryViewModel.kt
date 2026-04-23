package com.posecoach.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.PoseTemplate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PoseLibraryViewModel(private val repository: PoseRepository) : ViewModel() {
    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    private val _favoritePoseIds = MutableStateFlow<Set<String>>(emptySet())
    val favoritePoseIds: StateFlow<Set<String>> = _favoritePoseIds.asStateFlow()

    init {
        viewModelScope.launch {
            repository.categories().collectLatest { _categories.value = it }
        }
        viewModelScope.launch {
            repository.favorites().collectLatest { _favoritePoseIds.value = it }
        }
    }

    private val categoryFlows = mutableMapOf<String, StateFlow<List<PoseTemplate>>>()
    private val categoryJobs = mutableMapOf<String, Job>()

    fun posesByCategory(category: String): StateFlow<List<PoseTemplate>> {
        categoryFlows[category]?.let { return it }
        val flow = MutableStateFlow<List<PoseTemplate>>(emptyList())
        val job = viewModelScope.launch {
            repository.posesByCategory(category).collectLatest { flow.value = it }
        }
        categoryFlows[category] = flow.asStateFlow()
        categoryJobs[category] = job
        return flow.asStateFlow()
    }

    fun toggleFavorite(poseId: String) {
        viewModelScope.launch { repository.toggleFavorite(poseId) }
    }

    companion object {
        fun factory(repository: PoseRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PoseLibraryViewModel(repository) as T
                }
            }
        }
    }
}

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

class FavoritesViewModel(repository: PoseRepository) : ViewModel() {
    private val _favoritePoses = MutableStateFlow<List<PoseTemplate>>(emptyList())
    val favoritePoses: StateFlow<List<PoseTemplate>> = _favoritePoses.asStateFlow()

    init {
        viewModelScope.launch {
            repository.favoritePoses().collectLatest { _favoritePoses.value = it }
        }
    }

    companion object {
        fun factory(repository: PoseRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FavoritesViewModel(repository) as T
                }
            }
        }
    }
}

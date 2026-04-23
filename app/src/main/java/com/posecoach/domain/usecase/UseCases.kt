package com.posecoach.domain.usecase

import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.PoseTemplate
import kotlinx.coroutines.flow.Flow

class ObserveCategoriesUseCase(private val repository: PoseRepository) {
    operator fun invoke(): Flow<List<String>> = repository.categories()
}

class ObservePosesByCategoryUseCase(private val repository: PoseRepository) {
    operator fun invoke(category: String): Flow<List<PoseTemplate>> = repository.posesByCategory(category)
}

class ToggleFavoriteUseCase(private val repository: PoseRepository) {
    suspend operator fun invoke(poseId: String) = repository.toggleFavorite(poseId)
}

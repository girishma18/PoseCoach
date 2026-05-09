package com.posecoach.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posecoach.data.local.CachedPoseDao
import com.posecoach.data.local.FavoritePoseDao
import com.posecoach.domain.model.Pose
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val favoritePoseDao: FavoritePoseDao,
    private val cachedPoseDao: CachedPoseDao
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val favoritePoses: StateFlow<List<Pose>> = favoritePoseDao.observeAll()
        .flatMapLatest { favorites ->
            val ids = favorites.map { it.poseId }
            cachedPoseDao.getByIds(ids).map { entities ->
                entities.map { e ->
                    Pose(
                        id = e.id, name = e.name, imageUrl = e.imageUrl,
                        sourcePhotographer = e.sourcePhotographer, isAutoIngested = e.isAutoIngested,
                        peopleType = e.peopleType.sp(), outfit = e.outfit.sp(),
                        location = e.location.sp(), style = e.style.sp(), cameraAngle = e.cameraAngle.sp(),
                        complexity = e.complexity, mood = e.mood, genderFocus = e.genderFocus, occasion = e.occasion,
                        steps = e.steps.sp(), microTips = e.microTips.sp(), commonMistakes = e.commonMistakes.sp(),
                        cameraDistance = e.cameraDistance, cameraHeight = e.cameraHeight,
                        cameraTilt = e.cameraTilt, framing = e.framing,
                        lightingType = e.lightingType, lightingTip = e.lightingTip,
                        viewsCount = e.viewsCount, savesCount = e.savesCount,
                        usageCount = e.usageCount, trendingScore = e.trendingScore
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun String.sp() = if (isBlank()) emptyList() else split("|").filter { it.isNotBlank() }
}

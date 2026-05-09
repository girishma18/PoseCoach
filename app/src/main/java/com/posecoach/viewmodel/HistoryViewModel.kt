package com.posecoach.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posecoach.data.local.PoseSessionDao
import com.posecoach.domain.model.PoseSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val poseSessionDao: PoseSessionDao
) : ViewModel() {

    val sessions: StateFlow<List<PoseSession>> = poseSessionDao.observeAll()
        .map { entities ->
            entities.map { e ->
                PoseSession(
                    sessionId    = e.sessionId,
                    poseId       = e.poseId,
                    startedAt    = e.startedAt,
                    endedAt      = e.endedAt,
                    bestScore    = e.bestScore,
                    autoCaptured = e.autoCaptured,
                    success      = e.success,
                    feedbackCount = e.feedbackCount
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

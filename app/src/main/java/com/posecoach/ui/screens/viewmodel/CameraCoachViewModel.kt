package com.posecoach.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.PoseScoreResult
import com.posecoach.domain.model.PoseSession
import com.posecoach.domain.model.PoseTemplate
import com.posecoach.pose.PoseScoringEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class CameraCoachViewModel(
    private val repository: PoseRepository,
    private val poseId: String,
    private val scoringEngine: PoseScoringEngine = PoseScoringEngine()
) : ViewModel() {
    private val _pose = MutableStateFlow<PoseTemplate?>(null)
    val pose: StateFlow<PoseTemplate?> = _pose.asStateFlow()

    private val _score = MutableStateFlow(0f)
    val score: StateFlow<Float> = _score.asStateFlow()

    private val _hints = MutableStateFlow<List<String>>(emptyList())
    val hints: StateFlow<List<String>> = _hints.asStateFlow()

    private val _voiceEnabled = MutableStateFlow(true)
    val voiceEnabled: StateFlow<Boolean> = _voiceEnabled.asStateFlow()

    private val _autoCaptureEnabled = MutableStateFlow(true)
    val autoCaptureEnabled: StateFlow<Boolean> = _autoCaptureEnabled.asStateFlow()

    private val sessionId = UUID.randomUUID().toString()
    private val startedAt = System.currentTimeMillis()
    private var bestScore = 0f
    private var autoCaptured = false

    init {
        viewModelScope.launch {
            repository.poseById(poseId).collectLatest { _pose.value = it }
        }
    }

    fun onLiveLandmarks(liveLandmarks: List<com.posecoach.domain.model.LandmarkPoint>, timestampMs: Long = System.currentTimeMillis()) {
        val target = _pose.value ?: return
        val result: PoseScoreResult = scoringEngine.score(
            liveRaw = liveLandmarks,
            targetRaw = target.targetLandmarks,
            keyJoints = target.keyJoints,
            nowMs = timestampMs
        )

        _score.value = result.score
        _hints.value = result.suggestedCorrections
        bestScore = maxOf(bestScore, result.score)

        if (_autoCaptureEnabled.value && result.stablePoseDetected && !autoCaptured) {
            autoCaptured = true
            saveSession(success = true, autoCaptured = true)
        }
    }

    fun toggleVoice(enabled: Boolean) {
        _voiceEnabled.value = enabled
    }

    fun toggleAutoCapture(enabled: Boolean) {
        _autoCaptureEnabled.value = enabled
    }

    fun saveSession(success: Boolean, autoCaptured: Boolean) {
        viewModelScope.launch {
            repository.upsertSession(
                PoseSession(
                    sessionId = sessionId,
                    poseId = poseId,
                    startedAt = startedAt,
                    endedAt = System.currentTimeMillis(),
                    bestScore = bestScore,
                    autoCaptured = autoCaptured,
                    success = success,
                    feedbackCount = _hints.value.size
                )
            )
        }
    }

    companion object {
        fun factory(repository: PoseRepository, poseId: String): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CameraCoachViewModel(repository, poseId) as T
                }
            }
        }
    }
}

package com.posecoach.viewmodel

import android.os.SystemClock
import androidx.camera.core.ImageProxy
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posecoach.camera.SceneContextAnalyzer
import com.posecoach.data.repository.PoseRepository
import com.posecoach.domain.model.ContextSignal
import com.posecoach.domain.model.Pose
import com.posecoach.domain.usecase.PoseScoreRanker
import com.posecoach.domain.usecase.SuggestionContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GuidedCameraViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PoseRepository,
    private val ranker: PoseScoreRanker,
    private val sceneContextAnalyzer: SceneContextAnalyzer,
) : ViewModel() {

    private val poseId: String? = savedStateHandle["poseId"]
    private val isGuidedMode: Boolean = !poseId.isNullOrBlank()

    private val _guidedPose = MutableStateFlow<Pose?>(null)
    val guidedPose: StateFlow<Pose?> = _guidedPose.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _inferredContext = MutableStateFlow<ContextSignal?>(null)
    val inferredContext: StateFlow<ContextSignal?> = _inferredContext.asStateFlow()

    private val _isInferenceRunning = MutableStateFlow(false)
    val isInferenceRunning: StateFlow<Boolean> = _isInferenceRunning.asStateFlow()

    private val _showInferenceWarmup = MutableStateFlow(false)
    val showInferenceWarmup: StateFlow<Boolean> = _showInferenceWarmup.asStateFlow()

    var peopleType by mutableStateOf("")
        private set
    var location by mutableStateOf("")
        private set
    var outfit by mutableStateOf("")
        private set
    var useDetectedContext by mutableStateOf(true)
        private set

    private val _suggestedPoses = MutableStateFlow<List<Pose>>(emptyList())
    val suggestedPoses: StateFlow<List<Pose>> = _suggestedPoses.asStateFlow()

    private val _isSuggesting = MutableStateFlow(false)
    val isSuggesting: StateFlow<Boolean> = _isSuggesting.asStateFlow()

    private val _hasSuggested = MutableStateFlow(false)
    val hasSuggested: StateFlow<Boolean> = _hasSuggested.asStateFlow()

    private val userHasEdited = mutableSetOf<String>()
    private val stableReadings = ArrayDeque<ContextSignal>(STABILITY_WINDOW_SIZE)
    private var lastAnalyzedAt = 0L
    private var lastEmittedContext: ContextSignal? = null

    init {
        val id = poseId?.takeIf { it.isNotBlank() }
        if (id == null) {
            _guidedPose.value = null
            if (!isGuidedMode) {
                startContextInference()
            }
        } else {
            viewModelScope.launch {
                _isLoading.value = true
                _guidedPose.value = try {
                    repository.getPoseById(id)
                } catch (_: Exception) {
                    null
                }
                _isLoading.value = false
            }
        }
    }

    fun onPeopleTypeChange(value: String) {
        peopleType = value
        userHasEdited += FIELD_PEOPLE_TYPE
    }

    fun onLocationChange(value: String) {
        location = value
        userHasEdited += FIELD_LOCATION
    }

    fun onOutfitChange(value: String) {
        outfit = value
        userHasEdited += FIELD_OUTFIT
    }

    fun onUseDetectedContextChange(enabled: Boolean) {
        useDetectedContext = enabled
        if (enabled) {
            _inferredContext.value?.let(::applyInferredContext)
        }
    }

    fun startContextInference() {
        if (isGuidedMode || _isInferenceRunning.value) return

        _isInferenceRunning.value = true
        _showInferenceWarmup.value = true
        stableReadings.clear()
        lastAnalyzedAt = 0L
        lastEmittedContext = null

        viewModelScope.launch {
            delay(3_000)
            _showInferenceWarmup.value = false
        }
    }

    fun stopContextInference() {
        _isInferenceRunning.value = false
        _showInferenceWarmup.value = false
        stableReadings.clear()
        lastEmittedContext = null
    }

    suspend fun processFrame(frame: ImageProxy) {
        if (isGuidedMode || !_isInferenceRunning.value) {
            frame.close()
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastAnalyzedAt < FRAME_THROTTLE_MS) {
            frame.close()
            return
        }
        lastAnalyzedAt = now

        val signal = sceneContextAnalyzer.analyze(frame)
        stableReadings.addLast(signal)
        if (stableReadings.size > STABILITY_WINDOW_SIZE) {
            stableReadings.removeFirst()
        }

        val stableContext = deriveStableContext() ?: return
        val stabilizedContext = mergeWithPreviousStableContext(stableContext)
        if (stabilizedContext != lastEmittedContext) {
            lastEmittedContext = stabilizedContext
            onStableInferredContext(stabilizedContext)
        }
    }

    fun suggestFromCurrentContext() {
        if (isGuidedMode) return

        viewModelScope.launch {
            _isSuggesting.value = true

            val context = SuggestionContext(
                peopleType = peopleType.ifBlank { null },
                outfit = outfit.ifBlank { null },
                location = location.ifBlank { null },
                style = null,
                occasion = null,
                complexity = null,
                genderFocus = null,
            )

            val candidates = repository.getFilteredLocal(
                outfit = context.outfit,
                location = context.location,
                peopleType = context.peopleType,
                style = context.style,
                occasion = context.occasion,
                complexity = context.complexity,
                genderFocus = context.genderFocus,
                limit = 80,
            ).first()

            _suggestedPoses.value = ranker.rank(candidates, context, topN = 5)
            _hasSuggested.value = true
            _isSuggesting.value = false
        }
    }

    private fun onStableInferredContext(signal: ContextSignal) {
        _inferredContext.value = signal
        if (useDetectedContext) {
            applyInferredContext(signal)
        }

        if (_suggestedPoses.value.isEmpty()) {
            suggestFromCurrentContext()
        }
    }

    private fun applyInferredContext(signal: ContextSignal) {
        if (!userHasEdited.contains(FIELD_PEOPLE_TYPE) && !signal.peopleType.isNullOrBlank()) {
            peopleType = signal.peopleType
        }
        if (!userHasEdited.contains(FIELD_LOCATION) && !signal.location.isNullOrBlank()) {
            location = signal.location
        }
        if (!userHasEdited.contains(FIELD_OUTFIT) && !signal.outfit.isNullOrBlank()) {
            outfit = signal.outfit
        }
    }

    private fun deriveStableContext(): ContextSignal? {
        return aggregateStableContext(
            readings = stableReadings.toList(),
            minReadings = STABILITY_WINDOW_SIZE,
            minConsensus = STABILITY_MIN_CONSENSUS
        )
    }

    private fun mergeWithPreviousStableContext(current: ContextSignal): ContextSignal {
        val previous = lastEmittedContext ?: return current
        val keepPreviousLocation =
            !current.location.isNullOrBlank() &&
                !previous.location.isNullOrBlank() &&
                current.location != previous.location &&
                (current.locationConfidence - previous.locationConfidence) < LOCATION_SWITCH_MARGIN

        if (!keepPreviousLocation) return current

        return current.copy(
            location = previous.location,
            locationConfidence = previous.locationConfidence
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopContextInference()
    }

    companion object {
        private const val FRAME_THROTTLE_MS = 1_000L
        private const val STABILITY_WINDOW_SIZE = 3
        private const val STABILITY_MIN_CONSENSUS = 2
        private const val LOCATION_SWITCH_MARGIN = 0.12f

        private const val FIELD_PEOPLE_TYPE = "peopleType"
        private const val FIELD_LOCATION = "location"
        private const val FIELD_OUTFIT = "outfit"
    }
}

internal fun aggregateStableContext(
    readings: List<ContextSignal>,
    minReadings: Int,
    minConsensus: Int = 1
): ContextSignal? {
    if (readings.size < minReadings) return null

    val peopleTypeStable = mostFrequentNonBlank(readings.map { it.peopleType }, minConsensus)
    val locationStable = mostFrequentNonBlank(readings.map { it.location }, minConsensus)
    val outfitStable = mostFrequentNonBlank(readings.map { it.outfit }, minConsensus)

    if (peopleTypeStable == null && locationStable == null && outfitStable == null) return null

    return ContextSignal(
        peopleType = peopleTypeStable,
        location = locationStable,
        outfit = outfitStable,
        peopleConfidence = averageConfidence(readings, peopleTypeStable) { signal ->
            signal.peopleType to signal.peopleConfidence
        },
        locationConfidence = averageConfidence(readings, locationStable) { signal ->
            signal.location to signal.locationConfidence
        },
        outfitConfidence = averageConfidence(readings, outfitStable) { signal ->
            signal.outfit to signal.outfitConfidence
        }
    )
}

internal fun mostFrequentNonBlank(values: List<String?>, minConsensus: Int = 1): String? {
    val counts = values
        .filterNotNull()
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()

    val best = counts.maxWithOrNull(compareBy<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
    return if (best != null && best.value >= minConsensus) best.key else null
}

internal fun averageConfidence(
    readings: List<ContextSignal>,
    selectedValue: String?,
    extractor: (ContextSignal) -> Pair<String?, Float>
): Float {
    if (selectedValue.isNullOrBlank()) return 0f
    val confidences = readings
        .map(extractor)
        .filter { (value, _) -> value == selectedValue }
        .map { (_, confidence) -> confidence }

    return if (confidences.isEmpty()) 0f else confidences.average().toFloat()
}

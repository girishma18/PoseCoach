package com.posecoach.domain.model

data class ContextSignal(
    val peopleType: String?,
    val location: String?,
    val outfit: String?,
    val peopleConfidence: Float,
    val locationConfidence: Float,
    val outfitConfidence: Float
)

package com.posecoach.pose

import com.posecoach.domain.model.LandmarkPoint

data class LivePoseFrame(
    val landmarks: List<LandmarkPoint>,
    val timestampMs: Long
)

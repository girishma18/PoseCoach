package com.posecoach.pose

import com.posecoach.domain.model.LandmarkPoint
import kotlin.math.hypot

class LandmarkNormalizer {
    fun normalize(input: List<LandmarkPoint>): List<LandmarkPoint> {
        if (input.isEmpty()) return emptyList()

        val centerX = input.map { it.x }.average().toFloat()
        val centerY = input.map { it.y }.average().toFloat()

        val spanX = (input.maxOf { it.x } - input.minOf { it.x }).coerceAtLeast(1e-3f)
        val spanY = (input.maxOf { it.y } - input.minOf { it.y }).coerceAtLeast(1e-3f)
        val scale = hypot(spanX, spanY).coerceAtLeast(1e-3f)

        return input.map {
            LandmarkPoint(
                x = (it.x - centerX) / scale,
                y = (it.y - centerY) / scale,
                z = it.z / scale,
                visibility = it.visibility
            )
        }
    }
}

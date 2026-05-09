package com.posecoach.data

/**
 * Simple data class representing a single pose in the library.
 * Loaded from assets/poses.json — no database required for MVP.
 */
data class Pose(
    val id: String,
    val name: String,
    val imageUrl: String,
    val instructions: String,
    val tags: List<String>          // e.g. ["casual", "indoor", "easy"]
)

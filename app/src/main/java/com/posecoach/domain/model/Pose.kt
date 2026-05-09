package com.posecoach.domain.model

/**
 * Domain model for a Pose.
 *
 * This is what the UI and ViewModels see — completely decoupled from
 * the network DTO or Room entity. Mapping happens in the repository.
 */
data class Pose(
    val id: String,
    val name: String,
    val imageUrl: String,
    /** Absolute path to the locally downloaded image; null if not downloaded yet. */
    val localImagePath: String? = null,

    // Categories
    val peopleType: List<String>,
    val outfit: List<String>,
    val location: List<String>,
    val style: List<String>,
    val cameraAngle: List<String>,

    // Scalar metadata
    val complexity: String,     // easy | medium | hard
    val mood: String?,
    val genderFocus: String,    // female | male | unisex
    val occasion: String?,

    // Instructions
    val steps: List<String>,
    val microTips: List<String>,
    val commonMistakes: List<String>,

    // Camera guidance
    val cameraDistance: String?,
    val cameraHeight: String?,
    val cameraTilt: String?,
    val framing: String?,
    val lightingType: String?,
    val lightingTip: String?,

    // Metrics (display only — increments go via repository)
    val viewsCount: Long,
    val savesCount: Long,
    val usageCount: Long,
    val trendingScore: Double,

    // Source info (shown in credits / debug)
    val sourcePhotographer: String?,
    val isAutoIngested: Boolean
) {
    /** Convenience: all tags flattened for a filter chip display. */
    val allTags: List<String>
        get() = outfit + location + style + (occasion?.let { listOf(it) } ?: emptyList())
}

package com.posecoach.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO that mirrors the Supabase `poses` table.
 *
 * Supabase PostgREST returns JSON with snake_case keys — we use @SerialName
 * so our domain model can use camelCase without a manual mapper.
 *
 * Nullable fields: optional metadata that may not exist on auto-ingested poses.
 */
@Serializable
data class PoseDto(
    val id: String,
    val name: String,
    @SerialName("image_url") val imageUrl: String,

    val source: String,
    @SerialName("source_photo_id") val sourcePhotoId: String? = null,
    @SerialName("source_photographer") val sourcePhotographer: String? = null,
    @SerialName("is_auto_ingested") val isAutoIngested: Boolean = false,

    // Category arrays
    @SerialName("people_type") val peopleType: List<String> = emptyList(),
    val outfit: List<String> = emptyList(),
    val location: List<String> = emptyList(),
    val style: List<String> = emptyList(),
    @SerialName("camera_angle") val cameraAngle: List<String> = emptyList(),

    // Scalar metadata
    val complexity: String = "medium",
    val mood: String? = null,
    @SerialName("gender_focus") val genderFocus: String = "unisex",
    val occasion: String? = null,

    // Instructions
    val steps: List<String> = emptyList(),
    @SerialName("micro_tips") val microTips: List<String> = emptyList(),
    @SerialName("common_mistakes") val commonMistakes: List<String> = emptyList(),

    // Camera guidance
    @SerialName("camera_distance") val cameraDistance: String? = null,
    @SerialName("camera_height") val cameraHeight: String? = null,
    @SerialName("camera_tilt") val cameraTilt: String? = null,
    val framing: String? = null,
    @SerialName("lighting_type") val lightingType: String? = null,
    @SerialName("lighting_tip") val lightingTip: String? = null,

    // Metrics
    @SerialName("views_count") val viewsCount: Long = 0,
    @SerialName("saves_count") val savesCount: Long = 0,
    @SerialName("usage_count") val usageCount: Long = 0,
    @SerialName("trending_score") val trendingScore: Double = 0.0,

    @SerialName("created_at") val createdAt: String = ""
)

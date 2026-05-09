package com.posecoach.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PexelsSearchResponse(
    @SerialName("total_results") val totalResults: Int = 0,
    val page: Int = 1,
    @SerialName("per_page") val perPage: Int = 20,
    val photos: List<PexelsPhoto> = emptyList(),
    @SerialName("next_page") val nextPage: String? = null
)

@Serializable
data class PexelsPhoto(
    val id: Long,
    val width: Int = 0,
    val height: Int = 0,
    val url: String = "",
    val photographer: String = "",
    @SerialName("photographer_url") val photographerUrl: String = "",
    @SerialName("photographer_id") val photographerId: Long = 0,
    @SerialName("avg_color") val avgColor: String? = null,
    val src: PexelsPhotoSrc,
    val alt: String? = null
)

@Serializable
data class PexelsPhotoSrc(
    val original: String = "",
    val large2x: String = "",
    val large: String = "",
    val medium: String = "",
    val small: String = "",
    val portrait: String = "",
    val landscape: String = "",
    val tiny: String = ""
)

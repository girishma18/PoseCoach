package com.posecoach.network

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Pexels Photo API v1.
 * Base URL: https://api.pexels.com/v1/
 * Auth: Authorization header injected by PexelsOkHttpClient.
 */
interface PexelsApiService {

    @GET("search")
    suspend fun searchPhotos(
        @Query("query") query: String,
        @Query("per_page") perPage: Int = 20,
        @Query("page") page: Int = 1,
        @Query("orientation") orientation: String = "portrait"
    ): PexelsSearchResponse
}

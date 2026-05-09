package com.posecoach.network

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Supabase PostgREST API surface consumed by the Android app.
 *
 * Base URL = your Supabase project URL + "/rest/v1/"
 *
 * All requests include:
 *   apikey: <SUPABASE_ANON_KEY>   (set in OkHttp interceptor)
 *   Authorization: Bearer <ANON_KEY>
 *
 * Filter syntax uses PostgREST operators:
 *   ?trending_score=gt.0  ->  trending_score > 0
 *   ?outfit=cs.{saree}    ->  outfit array contains 'saree'
 */
interface PoseApiService {

    /**
     * Trending poses — ordered by trending_score descending.
     * [limit] defaults to 20.
     */
    @GET("poses")
    suspend fun getTrending(
        @Query("order") order: String = "trending_score.desc",
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): List<PoseDto>

    /**
     * Latest poses — ordered by created_at descending.
     * Used for the "New" / "Recommended" section in v1.
     */
    @GET("poses")
    suspend fun getLatest(
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): List<PoseDto>

    /**
     * Filter poses by one or more array tags.
     *
     * PostgREST array-contains syntax: outfit=cs.{saree,western}
     *
     * Example call:
     *   getFiltered(outfit = "cs.{saree}", location = "cs.{outdoor}")
     */
    @GET("poses")
    suspend fun getFiltered(
        @Query("outfit")      outfit: String? = null,
        @Query("location")    location: String? = null,
        @Query("people_type") peopleType: String? = null,
        @Query("style")       style: String? = null,
        @Query("occasion")    occasion: String? = null,
        @Query("complexity")  complexity: String? = null,    // eq.easy
        @Query("order")       order: String = "trending_score.desc",
        @Query("limit")       limit: Int = 20,
        @Query("offset")      offset: Int = 0
    ): List<PoseDto>

    /**
     * Single pose by id.
     * PostgREST: ?id=eq.{uuid}&limit=1
     */
    @GET("poses")
    suspend fun getPoseById(
        @Query("id") id: String,        // pass as "eq.{uuid}"
        @Query("limit") limit: Int = 1
    ): List<PoseDto>

    /**
     * Increment a metric column via the Postgres RPC functions.
     * Endpoint: /rest/v1/rpc/increment_views  (or saves / usage)
     *
     * Body must be {"pose_id": "<uuid>"} — sent as JSON body by Retrofit.
     */
    @PATCH("rpc/increment_views")
    suspend fun incrementViews(@retrofit2.http.Body body: MetricBody)

    @PATCH("rpc/increment_saves")
    suspend fun incrementSaves(@retrofit2.http.Body body: MetricBody)

    @PATCH("rpc/increment_usage")
    suspend fun incrementUsage(@retrofit2.http.Body body: MetricBody)
}

/** Request body for RPC metric calls. */
@kotlinx.serialization.Serializable
data class MetricBody(@kotlinx.serialization.SerialName("pose_id") val poseId: String)

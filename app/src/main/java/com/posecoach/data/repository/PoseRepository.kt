package com.posecoach.data.repository

import com.posecoach.data.local.CachedPoseDao
import com.posecoach.data.local.CachedPoseEntity
import com.posecoach.domain.model.Pose
import com.posecoach.network.MetricBody
import com.posecoach.network.PoseApiService
import com.posecoach.network.PoseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Cache TTL: re-fetch from network after 15 minutes. */
private const val CACHE_TTL_MS = 15 * 60 * 1000L

@Singleton
class PoseRepository @Inject constructor(
    private val api: PoseApiService,
    private val dao: CachedPoseDao
) {

    // ---- Trending -------------------------------------------------------

    fun getTrending(): Flow<List<Pose>> =
        dao.getAllByTrending(limit = 100).map { entities ->
            entities.distinctBy { it.imageUrl }.map(::entityToDomain)
        }

    suspend fun refreshTrending() {
        try {
            val dtos = api.getTrending(limit = 20)
            dao.evictStale("trending", System.currentTimeMillis() - CACHE_TTL_MS)
            dao.upsertAll(dtos.map { dtoToEntity(it, "trending") })
        } catch (e: Exception) { e.printStackTrace() }
    }

    // ---- Latest / Recommended -------------------------------------------

    fun getLatest(): Flow<List<Pose>> =
        dao.getAllByRecent(limit = 100).map { entities ->
            entities.distinctBy { it.imageUrl }.map(::entityToDomain)
        }

    suspend fun refreshLatest() {
        try {
            val dtos = api.getLatest(limit = 20)
            dao.evictStale("latest", System.currentTimeMillis() - CACHE_TTL_MS)
            dao.upsertAll(dtos.map { dtoToEntity(it, "latest") })
        } catch (e: Exception) { e.printStackTrace() }
    }

    // ---- Filtered search ------------------------------------------------

    fun getFiltered(): Flow<List<Pose>> =
        dao.getByBucket("search").map { it.map(::entityToDomain) }

    /** Local filter using Room queries — no network call needed.
     *
     * Location is resolved generically: selecting "outdoor" also matches poses tagged
     * garden, nature, beach, mountains, rooftop, park. Selecting "indoor" also matches
     * studio, cafe, home, office. This lets a lehenga+outdoor search surface garden/
     * wedding-stage poses that are physically outdoors.
     */
    fun getFilteredLocal(
        outfit: String? = null,
        location: String? = null,
        peopleType: String? = null,
        style: String? = null,
        occasion: String? = null,
        complexity: String? = null,
        genderFocus: String? = null,
        limit: Int = 50
    ): Flow<List<Pose>> {
        // Resolve broad location terms to their synonym sets.
        // When a group match is needed we skip the DAO location filter and post-filter in Kotlin.
        val locationGroup = location?.let { LOCATION_GROUPS[it] }
        val daoLocation = if (locationGroup != null) null else location

        return dao.getFilteredFlow(
            outfit = outfit,
            location = daoLocation,
            peopleType = peopleType,
            style = style,
            occasion = occasion,
            complexity = complexity,
            genderFocus = genderFocus,
            limit = if (locationGroup != null) limit * 4 else limit  // fetch more to account for post-filter
        ).map { entities ->
            val filtered = if (locationGroup != null) {
                entities.filter { entity ->
                    val entityLocs = entity.location.split("|").map { it.trim() }.toSet()
                    val hasGroupMatch = entityLocs.intersect(locationGroup).isNotEmpty()
                    // Mutual exclusion: reject poses that carry a definitive tag for the
                    // opposing environment, even if they also carry a matching synonym.
                    val exclusionSet = when (location) {
                        "indoor"  -> OUTDOOR_DEFINITIVE
                        "outdoor" -> INDOOR_DEFINITIVE
                        else      -> emptySet()
                    }
                    hasGroupMatch && entityLocs.intersect(exclusionSet).isEmpty()
                }.take(limit)
            } else {
                entities
            }
            filtered
                .distinctBy { it.imageUrl }
                .take(limit)
                .map(::entityToDomain)
        }
    }

    companion object {
        /**
         * Broad location groups. When user selects a key, any pose whose location
         * field contains at least one of the associated values is included.
         */
        private val LOCATION_GROUPS = mapOf(
            "outdoor" to setOf("outdoor", "garden", "nature", "beach", "mountains", "rooftop", "park", "urban", "street"),
            "indoor"  to setOf("indoor", "studio", "cafe", "home", "office", "stage")
        )

        /**
         * Tags that definitively mark a pose as outdoor — used to exclude poses from the
         * indoor filter even if they carry an indoor synonym (e.g. outdoor cafe scene).
         */
        private val OUTDOOR_DEFINITIVE = setOf("outdoor", "beach", "nature", "mountains", "park")

        /**
         * Tags that definitively mark a pose as indoor — used to exclude poses from the
         * outdoor filter even if they carry an outdoor synonym (e.g. indoor home+garden tag).
         */
        private val INDOOR_DEFINITIVE = setOf("indoor", "studio", "home", "office")
    }

    suspend fun refreshFiltered(
        outfit: String? = null,
        location: String? = null,
        peopleType: String? = null,
        style: String? = null,
        occasion: String? = null,
        complexity: String? = null
    ) {
        try {
            val dtos = api.getFiltered(
                outfit      = outfit?.let { "cs.{$it}" },
                location    = location?.let { "cs.{$it}" },
                peopleType  = peopleType?.let { "cs.{$it}" },
                style       = style?.let { "cs.{$it}" },
                occasion    = occasion?.let { "eq.$it" },
                complexity  = complexity?.let { "eq.$it" }
            )
            dao.clearBucket("search")
            dao.upsertAll(dtos.map { dtoToEntity(it, "search") })
        } catch (e: Exception) { e.printStackTrace() }
    }

    // ---- Library readiness ----------------------------------------------

    /** Returns the total number of poses currently stored in the local cache. */
    suspend fun countAllPoses(): Int = dao.countAll()

    // ---- Single pose ----------------------------------------------------

    suspend fun getPoseById(id: String): Pose? {
        dao.getById(id)?.let { return entityToDomain(it) }
        return try {
            api.getPoseById("eq.$id").firstOrNull()?.let { dto ->
                dao.upsertAll(listOf(dtoToEntity(dto, "trending")))
                entityToDomain(dtoToEntity(dto, "trending"))
            }
        } catch (e: Exception) { null }
    }

    // ---- Metric increments ----------------------------------------------

    suspend fun incrementViews(poseId: String)  = runCatching { api.incrementViews(MetricBody(poseId)) }
    suspend fun incrementSaves(poseId: String)  = runCatching { api.incrementSaves(MetricBody(poseId)) }
    suspend fun incrementUsage(poseId: String)  = runCatching { api.incrementUsage(MetricBody(poseId)) }

    // ---- DTO → Entity ---------------------------------------------------

    private fun dtoToEntity(dto: PoseDto, bucket: String) = CachedPoseEntity(
        id = dto.id, name = dto.name, imageUrl = dto.imageUrl,
        sourcePhotographer = dto.sourcePhotographer, isAutoIngested = dto.isAutoIngested,
        peopleType = dto.peopleType.joinToString("|"),
        outfit = dto.outfit.joinToString("|"),
        location = dto.location.joinToString("|"),
        style = dto.style.joinToString("|"),
        cameraAngle = dto.cameraAngle.joinToString("|"),
        complexity = dto.complexity, mood = dto.mood, genderFocus = dto.genderFocus, occasion = dto.occasion,
        steps = dto.steps.joinToString("|"), microTips = dto.microTips.joinToString("|"),
        commonMistakes = dto.commonMistakes.joinToString("|"),
        cameraDistance = dto.cameraDistance, cameraHeight = dto.cameraHeight,
        cameraTilt = dto.cameraTilt, framing = dto.framing,
        lightingType = dto.lightingType, lightingTip = dto.lightingTip,
        viewsCount = dto.viewsCount, savesCount = dto.savesCount,
        usageCount = dto.usageCount, trendingScore = dto.trendingScore,
        bucket = bucket
    )

    // ---- Entity → Domain ------------------------------------------------

    private fun entityToDomain(e: CachedPoseEntity) = Pose(
        id = e.id, name = e.name, imageUrl = e.imageUrl,
        localImagePath = e.localImagePath,
        sourcePhotographer = e.sourcePhotographer, isAutoIngested = e.isAutoIngested,
        peopleType = e.peopleType.sp(), outfit = e.outfit.sp(),
        location = e.location.sp(), style = e.style.sp(), cameraAngle = e.cameraAngle.sp(),
        complexity = e.complexity, mood = e.mood, genderFocus = e.genderFocus, occasion = e.occasion,
        steps = e.steps.sp(), microTips = e.microTips.sp(), commonMistakes = e.commonMistakes.sp(),
        cameraDistance = e.cameraDistance, cameraHeight = e.cameraHeight,
        cameraTilt = e.cameraTilt, framing = e.framing,
        lightingType = e.lightingType, lightingTip = e.lightingTip,
        viewsCount = e.viewsCount, savesCount = e.savesCount,
        usageCount = e.usageCount, trendingScore = e.trendingScore
    )

    private fun String.sp() = if (isBlank()) emptyList() else split("|").filter { it.isNotBlank() }
}

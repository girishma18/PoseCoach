package com.posecoach.data

import android.util.Log
import com.posecoach.data.local.CachedPoseDao
import com.posecoach.data.local.CachedPoseEntity
import com.posecoach.network.PexelsApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fetches pose photos from the Pexels API and stores them in Room + local storage.
 *
 * Two entry points:
 *  - [fetchAll]                 : bulk first-run fetch — iterates all [PexelsCategoryConfig.ALL] categories
 *  - [fetchIncremental]         : scheduled top-up — prioritizes under-covered categories
 *  - [topUpMinimumPerCategory]  : ensures each configured category has a minimum pose count
 *
 * Each Pexels photo is mapped to a [CachedPoseEntity] with rich metadata derived
 * from the [CategoryConfig] that produced it. Images are downloaded to device storage
 * via [LocalImageDownloader].
 */
@Singleton
class PexelsPoseFetcher @Inject constructor(
    private val pexelsApi: PexelsApiService,
    private val dao: CachedPoseDao,
    private val imageDownloader: LocalImageDownloader
) {

    /**
     * First-run bulk fetch: fetches up to [perPage] photos per category for all
    * all categories in [PexelsCategoryConfig.ALL].
     *
    * Default perPage=80 (Pexels max).
     * In practice expect 200-400 after Pexels-side dedup and query relevance filtering.
     * [onProgress] is called after each category with (fetched, total).
     */
    suspend fun fetchAll(
        perPage: Int = 80,
        onProgress: (fetched: Int, total: Int) -> Unit = { _, _ -> }
    ) = withContext(Dispatchers.IO) {
        val configs = PexelsCategoryConfig.ALL
        val total = configs.size
        Log.d(TAG, "fetchAll: starting $total categories, perPage=$perPage")
        configs.forEachIndexed { index, config ->
            Log.d(TAG, "fetchAll: category ${index+1}/$total '${config.searchQuery}'")
            fetchCategory(config, perPage = perPage)
            onProgress(index + 1, total)
        }
        Log.d(TAG, "fetchAll: complete")
    }

    /**
     * Incremental fetch: picks the next category based on total pose count and
     * fetches [count] new photos from that category.
     */
    suspend fun fetchIncremental(count: Int = 5) = withContext(Dispatchers.IO) {
        val configs = PexelsCategoryConfig.ALL
        val countsByConfig = configs.associateWith { dao.countForQuery(it.searchQuery) }

        val underfilled = countsByConfig
            .filterValues { it < 5 }
            .toList()
            .sortedBy { it.second }

        if (underfilled.isNotEmpty()) {
            // Fill sparse categories first so every filter family has usable coverage.
            underfilled.forEach { (config, existing) ->
                val needed = (5 - existing).coerceAtLeast(1).coerceAtMost(80)
                fetchCategory(config, perPage = needed)
            }
            return@withContext
        }

        val target = countsByConfig.minByOrNull { it.value } ?: return@withContext
        fetchCategory(target.key, perPage = count.coerceAtLeast(1).coerceAtMost(80))
    }

    suspend fun topUpMinimumPerCategory(minPerCategory: Int = 5) = withContext(Dispatchers.IO) {
        val minimum = minPerCategory.coerceAtLeast(1)
        PexelsCategoryConfig.ALL.forEach { config ->
            val existing = dao.countForQuery(config.searchQuery)
            if (existing < minimum) {
                fetchCategory(config, perPage = (minimum - existing).coerceAtLeast(1).coerceAtMost(80))
            }
        }
    }

    // -------------------------------------------------------------------------

    private suspend fun fetchCategory(config: CategoryConfig, perPage: Int) {
        try {
            // Use the current count for this query to determine which page to fetch
            val existingCount = dao.countForQuery(config.searchQuery)
            val page = (existingCount / perPage) + 1
            Log.d(TAG, "fetchCategory: query='${config.searchQuery}' page=$page perPage=$perPage existing=$existingCount")

            val response = pexelsApi.searchPhotos(
                query = config.searchQuery,
                perPage = perPage,
                page = page
            )

            val entities = response.photos.mapNotNull { photo ->
                val poseId = "pexels_${photo.id}"
                // Skip duplicates
                if (dao.getById(poseId) != null) return@mapNotNull null

                // Download the medium-size image (940px wide, ~200-400 KB)
                val remoteUrl = photo.src.medium.ifBlank { photo.src.large }
                if (remoteUrl.isBlank()) return@mapNotNull null
                if (dao.existsByImageUrl(remoteUrl)) return@mapNotNull null
                val localPath = imageDownloader.download(remoteUrl, "$poseId.jpg")

                CachedPoseEntity(
                    id = poseId,
                    name = buildName(config, photo.id),
                    imageUrl = remoteUrl,
                    localImagePath = localPath,
                    sourcePhotographer = photo.photographer,
                    isAutoIngested = true,
                    peopleType = config.peopleType.joinToString("|"),
                    outfit = config.outfit.joinToString("|"),
                    location = config.location.joinToString("|"),
                    style = config.style.joinToString("|"),
                    cameraAngle = config.cameraAngle.joinToString("|"),
                    complexity = config.complexity,
                    mood = config.mood,
                    genderFocus = config.genderFocus,
                    occasion = config.occasion,
                    steps = config.steps.joinToString("|"),
                    microTips = config.microTips.joinToString("|"),
                    commonMistakes = config.commonMistakes.joinToString("|"),
                    cameraDistance = config.cameraDistance,
                    cameraHeight = config.cameraHeight,
                    cameraTilt = config.cameraTilt,
                    framing = config.framing,
                    lightingType = config.lightingType,
                    lightingTip = config.lightingTip,
                    viewsCount = 0,
                    savesCount = 0,
                    usageCount = 0,
                    // Spread initial trending score across categories so the library
                    // shows visual variety rather than all one category on top.
                    trendingScore = 50.0 + (photo.id % 50),
                    bucket = "library",
                    searchQuery = config.searchQuery
                )
            }

            if (entities.isNotEmpty()) {
                Log.d(TAG, "fetchCategory: upserting ${entities.size} poses for '${config.searchQuery}'")
                dao.upsertAll(entities)
            } else {
                Log.d(TAG, "fetchCategory: no new poses for '${config.searchQuery}' (all duplicates or 0 results)")
            }
        } catch (e: Exception) {
            // Log but do not propagate — partial failure should not abort the whole fetch.
            Log.e(TAG, "fetchCategory: FAILED for '${config.searchQuery}'", e)
            e.printStackTrace()
        }
    }

    companion object { private const val TAG = "PexelsPoseFetcher" }

    private fun buildName(config: CategoryConfig, photoId: Long): String {
        // e.g. "Saree Bridal Pose #42"
        return "${config.displayName} #${photoId % 1000}"
    }
}

package com.posecoach.data

import android.content.Context
import android.util.Log
import com.posecoach.BuildConfig
import com.posecoach.data.local.CachedPoseDao
import com.posecoach.data.local.CachedPoseEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Seeds the local pose library on first launch.
 *
 * Strategy:
 *  1. If a Pexels API key is configured AND we have < [MIN_PEXELS_SIZE] auto-ingested
 *     poses → run [PexelsPoseFetcher.fetchAll] (~400 photos across 20 categories).
 *  2. If the library is completely empty after step 1 → fall back to the 12 bundled
 *     poses in assets/poses.json so the app is never empty.
 *
 * Guard uses `countAutoIngested()` (not `countAll()`) so old asset-seeded rows
 * don't block the Pexels fetch from triggering.
 */
@Singleton
class LocalPoseSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: CachedPoseDao,
    private val pexelsFetcher: PexelsPoseFetcher
) {
    /**
     * Minimum number of auto-ingested (Pexels) poses before we consider the
     * library fully seeded. Kept low so partial fetches still trigger a top-up.
     */
    private val MIN_PEXELS_SIZE = 50

    /**
     * Seeds the library.
     * [onProgress] receives (categoriesFinished, totalCategories) during Pexels fetch.
     */
    suspend fun applyDataCorrections() {
        // Fix any poses that were ingested with incorrect location tags before this patch.
        dao.correctLocationTags()
        Log.d(TAG, "applyDataCorrections: location tags corrected")
    }

    suspend fun seedIfEmpty(onProgress: (Int, Int) -> Unit = { _, _ -> }) {
        val hasKey = BuildConfig.PEXELS_API_KEY.isNotBlank() &&
                BuildConfig.PEXELS_API_KEY != "your-pexels-api-key-here"
        Log.d(TAG, "seedIfEmpty: hasKey=$hasKey key='${BuildConfig.PEXELS_API_KEY.take(8)}...'")

        applyDataCorrections()

        if (hasKey) {
            val autoingestedCount = dao.countAutoIngested()
            Log.d(TAG, "seedIfEmpty: autoingestedCount=$autoingestedCount MIN=$MIN_PEXELS_SIZE")
            if (autoingestedCount < MIN_PEXELS_SIZE) {
                Log.d(TAG, "seedIfEmpty: triggering Pexels fetchAll")
                pexelsFetcher.fetchAll(onProgress = onProgress)
                Log.d(TAG, "seedIfEmpty: Pexels fetchAll complete")
            } else {
                Log.d(TAG, "seedIfEmpty: already have $autoingestedCount poses, skipping Pexels fetch")
            }

            // Keep category coverage healthy so strict filter combinations do not go empty.
            pexelsFetcher.topUpMinimumPerCategory(minPerCategory = 5)
        }

        // Always ensure at least some photos exist (offline fallback)
        val total = dao.countAll()
        Log.d(TAG, "seedIfEmpty: total poses after fetch = $total")
        if (total == 0) {
            Log.d(TAG, "seedIfEmpty: DB empty, seeding from assets")
            seedFromAssets()
        }
    }

    // ---- Asset fallback --------------------------------------------------

    private suspend fun seedFromAssets() {
        val json = context.assets.open("poses.json")
            .bufferedReader()
            .use { it.readText() }

        val array = JSONArray(json)
        val entities = mutableListOf<CachedPoseEntity>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val id = obj.optString("id", "local_$i")
            val name = obj.optString("name", "Pose ${i + 1}")
            val imageUrl = obj.optString("imageUrl", "")
            val instructions = obj.optString("instructions", "")
            val tagsArray = obj.optJSONArray("tags")
            val tags = buildList {
                if (tagsArray != null) {
                    for (t in 0 until tagsArray.length()) add(tagsArray.getString(t))
                }
            }

            val outfit = tags.filter { it in OUTFIT_TAGS }.joinToString("|")
            val location = tags.filter { it in LOCATION_TAGS }.joinToString("|")
            val complexity = tags.firstOrNull { it in COMPLEXITY_TAGS } ?: "easy"
            val occasion = tags.firstOrNull { it in OCCASION_TAGS }

            entities.add(
                CachedPoseEntity(
                    id = id,
                    name = name,
                    imageUrl = imageUrl,
                    sourcePhotographer = null,
                    isAutoIngested = false,
                    peopleType = "solo_female|solo_male",
                    outfit = outfit.ifBlank { "casual" },
                    location = location.ifBlank { "indoor" },
                    style = "candid",
                    cameraAngle = "front",
                    complexity = complexity,
                    mood = "confident",
                    genderFocus = "unisex",
                    occasion = occasion,
                    steps = instructions,
                    microTips = "",
                    commonMistakes = "",
                    cameraDistance = "full_body",
                    cameraHeight = "eye_level",
                    cameraTilt = "straight",
                    framing = "center",
                    lightingType = "natural_light",
                    lightingTip = null,
                    viewsCount = 0L,
                    savesCount = 0L,
                    usageCount = 0L,
                    trendingScore = (i + 1) * 5.0,
                    bucket = "library"
                )
            )
        }

        dao.upsertAll(entities)
    }

    companion object {
        private const val TAG = "LocalPoseSeeder"
        private val OUTFIT_TAGS = setOf("saree", "lehenga", "kurta", "western", "casual", "formal", "ethnic_fusion")
        private val LOCATION_TAGS = setOf("indoor", "outdoor", "nature", "urban", "beach", "wedding_stage", "studio")
        private val COMPLEXITY_TAGS = setOf("easy", "medium", "hard")
        private val OCCASION_TAGS = setOf("wedding", "casual", "travel", "festival", "party")
    }
}

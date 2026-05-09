package com.posecoach.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

// ---- Room entity --------------------------------------------------------

/**
 * Cached pose row in the local Room database.
 *
 * Arrays are stored as pipe-separated strings (e.g. "saree|western") because
 * Room does not support List<String> natively without a TypeConverter.
 *
 * bucket: "trending" | "latest" | "search" — used to invalidate sections independently.
 */
@Entity(tableName = "cached_poses")
data class CachedPoseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String,
    val sourcePhotographer: String?,
    val isAutoIngested: Boolean,

    // Arrays stored as pipe-delimited strings
    val peopleType: String,     // "solo_female|couple"
    val outfit: String,
    val location: String,
    val style: String,
    val cameraAngle: String,

    val complexity: String,
    val mood: String?,
    val genderFocus: String,
    val occasion: String?,

    val steps: String,           // pipe-delimited
    val microTips: String,
    val commonMistakes: String,

    val cameraDistance: String?,
    val cameraHeight: String?,
    val cameraTilt: String?,
    val framing: String?,
    val lightingType: String?,
    val lightingTip: String?,

    val viewsCount: Long,
    val savesCount: Long,
    val usageCount: Long,
    val trendingScore: Double,

    val bucket: String,          // "trending" | "latest" | "search" | "library"
    val localImagePath: String? = null,   // absolute path to downloaded image on device
    val searchQuery: String? = null,      // Pexels search query that produced this pose
    val cachedAt: Long = System.currentTimeMillis()
)

// ---- DAO ----------------------------------------------------------------

@Dao
interface CachedPoseDao {

    @Query("SELECT * FROM cached_poses WHERE bucket = :bucket ORDER BY trendingScore DESC")
    fun getByBucket(bucket: String): Flow<List<CachedPoseEntity>>

    @Query("SELECT * FROM cached_poses WHERE bucket = :bucket ORDER BY trendingScore DESC")
    suspend fun getByBucketOnce(bucket: String): List<CachedPoseEntity>

    @Query("SELECT * FROM cached_poses WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CachedPoseEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM cached_poses WHERE imageUrl = :imageUrl LIMIT 1)")
    suspend fun existsByImageUrl(imageUrl: String): Boolean

    @Query("SELECT * FROM cached_poses WHERE id IN (:ids)")
    fun getByIds(ids: List<String>): Flow<List<CachedPoseEntity>>

    @Query("SELECT * FROM cached_poses")
    suspend fun getAll(): List<CachedPoseEntity>

    @Query("SELECT COUNT(*) FROM cached_poses")
    suspend fun countAll(): Int

    @Query("SELECT COUNT(*) FROM cached_poses WHERE isAutoIngested = 1")
    suspend fun countAutoIngested(): Int

    @Query("SELECT COUNT(*) FROM cached_poses WHERE searchQuery = :query")
    suspend fun countForQuery(query: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(poses: List<CachedPoseEntity>)

    /** Remove stale entries older than [maxAgeMs] for a given bucket. */
    @Query("DELETE FROM cached_poses WHERE bucket = :bucket AND cachedAt < :cutoffMs")
    suspend fun evictStale(bucket: String, cutoffMs: Long)

    @Query("DELETE FROM cached_poses WHERE bucket = :bucket")
    suspend fun clearBucket(bucket: String)

    /** Full library — all poses ordered by trending score, no bucket filter. */
    @Query("SELECT * FROM cached_poses ORDER BY trendingScore DESC LIMIT :limit")
    fun getAllByTrending(limit: Int = 100): Flow<List<CachedPoseEntity>>

    /** Full library — all poses ordered by insert time, no bucket filter. */
    @Query("SELECT * FROM cached_poses ORDER BY cachedAt DESC LIMIT :limit")
    fun getAllByRecent(limit: Int = 100): Flow<List<CachedPoseEntity>>

    /**
     * Filter poses by metadata. Pass null to skip a filter dimension.
     * Uses pipe-delimited string matching: '|saree|' in '|saree|western|'.
     */
    @Query("""
        SELECT * FROM cached_poses
        WHERE (:outfit IS NULL OR ('|' || outfit || '|') LIKE '%|' || :outfit || '|%')
          AND (:location IS NULL OR ('|' || location || '|') LIKE '%|' || :location || '|%')
          AND (:peopleType IS NULL OR ('|' || peopleType || '|') LIKE '%|' || :peopleType || '|%')
          AND (:style IS NULL OR ('|' || style || '|') LIKE '%|' || :style || '|%')
          AND (:occasion IS NULL OR occasion = :occasion)
          AND (:complexity IS NULL OR complexity = :complexity)
          AND (:genderFocus IS NULL OR genderFocus = :genderFocus)
        ORDER BY trendingScore DESC
        LIMIT :limit
    """)
    fun getFilteredFlow(
        outfit: String? = null,
        location: String? = null,
        peopleType: String? = null,
        style: String? = null,
        occasion: String? = null,
        complexity: String? = null,
        genderFocus: String? = null,
        limit: Int = 50
    ): Flow<List<CachedPoseEntity>>

    @Query("""
        SELECT * FROM cached_poses
        WHERE (:outfit IS NULL OR ('|' || outfit || '|') LIKE '%|' || :outfit || '|%')
          AND (:location IS NULL OR ('|' || location || '|') LIKE '%|' || :location || '|%')
          AND (:peopleType IS NULL OR ('|' || peopleType || '|') LIKE '%|' || :peopleType || '|%')
          AND (:style IS NULL OR ('|' || style || '|') LIKE '%|' || :style || '|%')
          AND (:occasion IS NULL OR occasion = :occasion)
          AND (:complexity IS NULL OR complexity = :complexity)
          AND (:genderFocus IS NULL OR genderFocus = :genderFocus)
        ORDER BY trendingScore DESC
        LIMIT :limit
    """)
    suspend fun getFiltered(
        outfit: String? = null,
        location: String? = null,
        peopleType: String? = null,
        style: String? = null,
        occasion: String? = null,
        complexity: String? = null,
        genderFocus: String? = null,
        limit: Int = 50
    ): List<CachedPoseEntity>

    // ---- Location-tag corrections (run once at startup) -----------------

    /** Fixes: Friends Group Candid had "cafe" added (outdoor outdoor urban pose). */
    @Query("UPDATE cached_poses SET location = 'outdoor|urban' WHERE searchQuery = 'Indian women friends group laughing portrait'")
    suspend fun fixFriendsGroupCandidLocation()

    /** Fixes: Urban Street Style was missing explicit "outdoor" tag. */
    @Query("UPDATE cached_poses SET location = 'outdoor|urban|street' WHERE searchQuery = 'man urban street fashion portrait full body'")
    suspend fun fixUrbanStreetLocation()

    /** Fixes: Family Formal Portrait had "garden" causing it to appear in outdoor filter. */
    @Query("UPDATE cached_poses SET location = 'indoor|home' WHERE searchQuery = 'Indian family portrait people formal photo'")
    suspend fun fixFamilyFormalLocation()

    /** Fixes: Classical Dance Pose had "stage" which was ambiguous with wedding_stage. */
    @Query("UPDATE cached_poses SET location = 'indoor|studio' WHERE searchQuery = 'Indian classical dance bharatanatyam woman performer portrait'")
    suspend fun fixClassicalDanceLocation()

    /** Fixes: Party Friends Group had "rooftop" causing it to appear in outdoor filter. */
    @Query("UPDATE cached_poses SET location = 'indoor|home' WHERE searchQuery = 'friends party celebration group people portrait indoor'")
    suspend fun fixPartyGroupLocation()

    /**
     * Runs all location-tag corrections in a single transaction.
     * Safe to call on every launch — UPDATE is a no-op when the value is already correct.
     */
    @Transaction
    suspend fun correctLocationTags() {
        fixFriendsGroupCandidLocation()
        fixUrbanStreetLocation()
        fixFamilyFormalLocation()
        fixClassicalDanceLocation()
        fixPartyGroupLocation()
    }
}

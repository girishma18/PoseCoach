package com.posecoach.data

import android.content.Context
import org.json.JSONArray

/**
 * Loads poses from assets/poses.json and provides simple filter logic.
 * No database, no coroutines — synchronous reads are fast enough for a small JSON file.
 */
class PoseLoader(private val context: Context) {

    /** Parse and return all poses from the bundled JSON asset. */
    fun loadAll(): List<Pose> {
        val json = context.assets.open("poses.json")
            .bufferedReader()
            .use { it.readText() }

        val array = JSONArray(json)

        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            val tagsJson = obj.getJSONArray("tags")
            val tags = (0 until tagsJson.length()).map { tagsJson.getString(it) }

            Pose(
                id = obj.getString("id"),
                name = obj.getString("name"),
                imageUrl = obj.getString("imageUrl"),
                instructions = obj.getString("instructions"),
                tags = tags
            )
        }
    }

    /**
     * Return the top 3 poses matching the given outfit type and location.
     *
     * Both [outfit] and [location] are matched against pose tags (case-insensitive).
     * Falls back to outfit-only matches if no combined match is found.
     */
    fun suggest(outfit: String, location: String): List<Pose> {
        val all = loadAll()

        // First try: must match both outfit AND location tags
        val exact = all.filter { pose ->
            pose.tags.any { it.equals(outfit, ignoreCase = true) } &&
            pose.tags.any { it.equals(location, ignoreCase = true) }
        }

        // Fallback: outfit match only (so the list is never empty)
        val result = if (exact.isNotEmpty()) exact else all.filter { pose ->
            pose.tags.any { it.equals(outfit, ignoreCase = true) }
        }

        return result.take(3)
    }
}

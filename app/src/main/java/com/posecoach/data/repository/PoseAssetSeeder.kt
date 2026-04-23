package com.posecoach.data.repository

import android.content.Context
import com.posecoach.data.local.PoseTemplateEntity
import org.json.JSONArray

internal class PoseAssetSeeder(private val context: Context) {
    fun loadFromAssets(fileName: String = "poses/pose_templates.json"): List<PoseTemplateEntity> {
        val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
        val array = JSONArray(json)

        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    PoseTemplateEntity(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        category = obj.getString("category"),
                        difficulty = obj.getString("difficulty"),
                        previewImage = obj.getString("previewImage"),
                        targetLandmarksJson = obj.getJSONArray("targetLandmarks").toString(),
                        keyJointsJson = obj.getJSONArray("keyJoints").toString(),
                        hintRulesJson = obj.getJSONArray("hintRules").toString(),
                        tagsJson = obj.getJSONArray("tags").toString()
                    )
                )
            }
        }
    }
}

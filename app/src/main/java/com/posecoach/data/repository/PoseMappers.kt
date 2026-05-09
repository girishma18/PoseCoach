package com.posecoach.data.repository

import com.posecoach.data.local.CachedPoseEntity
import com.posecoach.data.local.CapturedPhotoEntity
import com.posecoach.data.local.PoseSessionEntity
import com.posecoach.data.local.PoseTemplateEntity
import com.posecoach.domain.model.CapturedPhoto
import com.posecoach.domain.model.HintRule
import com.posecoach.domain.model.LandmarkPoint
import com.posecoach.domain.model.Pose
import com.posecoach.domain.model.PoseSession
import com.posecoach.domain.model.PoseTemplate
import org.json.JSONArray
import org.json.JSONObject

internal fun CachedPoseEntity.toDomain(): Pose = Pose(
    id = id, name = name, imageUrl = imageUrl,
    localImagePath = localImagePath,
    sourcePhotographer = sourcePhotographer, isAutoIngested = isAutoIngested,
    peopleType = peopleType.splitPipe(), outfit = outfit.splitPipe(),
    location = location.splitPipe(), style = style.splitPipe(), cameraAngle = cameraAngle.splitPipe(),
    complexity = complexity, mood = mood, genderFocus = genderFocus, occasion = occasion,
    steps = steps.splitPipe(), microTips = microTips.splitPipe(), commonMistakes = commonMistakes.splitPipe(),
    cameraDistance = cameraDistance, cameraHeight = cameraHeight,
    cameraTilt = cameraTilt, framing = framing,
    lightingType = lightingType, lightingTip = lightingTip,
    viewsCount = viewsCount, savesCount = savesCount,
    usageCount = usageCount, trendingScore = trendingScore
)

private fun String.splitPipe() = if (isBlank()) emptyList() else split("|").filter { it.isNotBlank() }

internal fun PoseTemplateEntity.toDomain(): PoseTemplate {    return PoseTemplate(
        id = id,
        name = name,
        category = category,
        difficulty = difficulty,
        previewImage = previewImage,
        targetLandmarks = parseLandmarks(targetLandmarksJson),
        keyJoints = parseStrings(keyJointsJson),
        hintRules = parseHintRules(hintRulesJson),
        tags = parseStrings(tagsJson)
    )
}

internal fun PoseSession.toEntity(): PoseSessionEntity = PoseSessionEntity(
    sessionId = sessionId,
    poseId = poseId,
    startedAt = startedAt,
    endedAt = endedAt,
    bestScore = bestScore,
    autoCaptured = autoCaptured,
    success = success,
    feedbackCount = feedbackCount
)

internal fun PoseSessionEntity.toDomain(): PoseSession = PoseSession(
    sessionId = sessionId,
    poseId = poseId,
    startedAt = startedAt,
    endedAt = endedAt,
    bestScore = bestScore,
    autoCaptured = autoCaptured,
    success = success,
    feedbackCount = feedbackCount
)

internal fun CapturedPhoto.toEntity(): CapturedPhotoEntity = CapturedPhotoEntity(
    photoId = photoId,
    sessionId = sessionId,
    poseId = poseId,
    filePath = filePath,
    createdAt = createdAt,
    bestScoreAtCapture = bestScoreAtCapture
)

private fun parseLandmarks(raw: String): List<LandmarkPoint> {
    val json = JSONArray(raw)
    return buildList {
        for (i in 0 until json.length()) {
            val item = json.getJSONObject(i)
            add(
                LandmarkPoint(
                    x = item.optDouble("x", 0.0).toFloat(),
                    y = item.optDouble("y", 0.0).toFloat(),
                    z = item.optDouble("z", 0.0).toFloat(),
                    visibility = item.optDouble("visibility", 1.0).toFloat()
                )
            )
        }
    }
}

private fun parseStrings(raw: String): List<String> {
    val json = JSONArray(raw)
    return buildList {
        for (i in 0 until json.length()) {
            add(json.getString(i))
        }
    }
}

private fun parseHintRules(raw: String): List<HintRule> {
    val json = JSONArray(raw)
    return buildList {
        for (i in 0 until json.length()) {
            val obj: JSONObject = json.getJSONObject(i)
            add(
                HintRule(
                    joint = obj.optString("joint"),
                    operator = obj.optString("operator"),
                    threshold = obj.optDouble("threshold", 0.0).toFloat(),
                    message = obj.optString("message")
                )
            )
        }
    }
}

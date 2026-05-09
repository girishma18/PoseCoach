package com.posecoach.camera

import com.posecoach.domain.model.Pose
import org.junit.Assert.assertEquals
import org.junit.Ignore
import org.junit.Test

/**
 * Tests for the former procedural skeleton template resolver.
 * The skeleton approach was replaced by a per-pose ghost image overlay in FramingGuideOverlay.
 * These tests are @Ignored as the referenced function no longer exists.
 */
class FramingGuideOverlayTemplateTest {

    @Ignore("Skeleton template approach replaced by ghost image overlay (AC-1)")
    @Test
    fun profileCameraAngle_mapsToSideProfileTemplate() {
        val pose = pose(
            cameraAngle = listOf("profile"),
            style = listOf("portrait"),
            complexity = "easy",
            cameraTilt = "straight"
        )

        val template = resolvePoseOutlineTemplate(pose)

        assertEquals("SIDE_PROFILE", template)
    }

    @Ignore("Skeleton template approach replaced by ghost image overlay (AC-1)")
    @Test
    fun dynamicStyle_mapsToOpenArmsTemplate() {
        val pose = pose(
            cameraAngle = listOf("eye_level"),
            style = listOf("dynamic"),
            complexity = "medium",
            cameraTilt = "straight"
        )

        val template = resolvePoseOutlineTemplate(pose)

        assertEquals("OPEN_ARMS", template)
    }

    @Ignore("Skeleton template approach replaced by ghost image overlay (AC-1)")
    @Test
    fun hardComplexity_mapsToPowerStanceTemplate() {
        val pose = pose(
            cameraAngle = listOf("eye_level"),
            style = listOf("portrait"),
            complexity = "hard",
            cameraTilt = "straight"
        )

        val template = resolvePoseOutlineTemplate(pose)

        assertEquals("POWER_STANCE", template)
    }

    @Ignore("Skeleton template approach replaced by ghost image overlay (AC-1)")
    @Test
    fun slightTilt_mapsToLeaningTemplate() {
        val pose = pose(
            cameraAngle = listOf("eye_level"),
            style = listOf("portrait"),
            complexity = "easy",
            cameraTilt = "slight_left"
        )

        val template = resolvePoseOutlineTemplate(pose)

        assertEquals("LEANING", template)
    }

    @Ignore("Skeleton template approach replaced by ghost image overlay (AC-1)")
    @Test
    fun defaultMetadata_mapsToCenteredTemplate() {
        val pose = pose(
            cameraAngle = listOf("eye_level"),
            style = listOf("portrait"),
            complexity = "easy",
            cameraTilt = "straight"
        )

        val template = resolvePoseOutlineTemplate(pose)

        assertEquals("CENTERED", template)
    }

    @Ignore("Skeleton template approach replaced by ghost image overlay (AC-1)")
    @Test
    fun seatedKeyword_mapsToSittingTemplate() {
        val pose = pose(
            cameraAngle = listOf("eye_level"),
            style = listOf("portrait"),
            complexity = "easy",
            cameraTilt = "straight",
            name = "Seated Portrait",
            steps = listOf("Sit on a chair and relax shoulders")
        )

        val template = resolvePoseOutlineTemplate(pose)

        assertEquals("SITTING", template)
    }

    @Ignore("Skeleton template approach replaced by ghost image overlay (AC-1)")
    @Test
    fun walkingKeyword_mapsToStrideTemplate() {
        val pose = pose(
            cameraAngle = listOf("eye_level"),
            style = listOf("portrait"),
            complexity = "easy",
            cameraTilt = "straight",
            name = "Street Walk",
            steps = listOf("Walk naturally toward camera")
        )

        val template = resolvePoseOutlineTemplate(pose)

        assertEquals("STRIDE", template)
    }

    private fun resolvePoseOutlineTemplate(@Suppress("UNUSED_PARAMETER") pose: Pose): String = ""

    private fun pose(
        cameraAngle: List<String>,
        style: List<String>,
        complexity: String,
        cameraTilt: String,
        name: String = "Template Test",
        steps: List<String> = listOf("Step")
    ): Pose {
        return Pose(
            id = "pose_template_test",
            name = name,
            imageUrl = "",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual"),
            location = listOf("indoor"),
            style = style,
            cameraAngle = cameraAngle,
            complexity = complexity,
            mood = null,
            genderFocus = "unisex",
            occasion = null,
            steps = steps,
            microTips = listOf("Tip"),
            commonMistakes = emptyList(),
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = cameraTilt,
            framing = "center",
            lightingType = null,
            lightingTip = null,
            viewsCount = 0,
            savesCount = 0,
            usageCount = 0,
            trendingScore = 0.0,
            sourcePhotographer = null,
            isAutoIngested = false
        )
    }
}

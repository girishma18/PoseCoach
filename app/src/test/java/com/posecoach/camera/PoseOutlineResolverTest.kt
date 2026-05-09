package com.posecoach.camera

import com.posecoach.domain.model.Pose
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PoseOutlineResolverTest {

    @Test
    fun samePoseFingerprint_resolvesDeterministically() {
        val pose = pose(
            id = "pose_alpha",
            name = "Front Portrait",
            cameraAngle = listOf("eye_level"),
            steps = listOf("Stand tall", "Relax shoulders")
        )

        val first = resolvePoseOutlineSpec(pose)
        val second = resolvePoseOutlineSpec(pose)

        assertEquals(first, second)
    }

    @Test
    fun sameArchetypeDifferentPoseId_generatesDistinctSpec() {
        val poseOne = pose(
            id = "pose_front_1",
            name = "Classic Front",
            cameraAngle = listOf("eye_level"),
            steps = listOf("Face camera", "Keep chin neutral")
        )
        val poseTwo = pose(
            id = "pose_front_2",
            name = "Classic Front",
            cameraAngle = listOf("eye_level"),
            steps = listOf("Face camera", "Keep chin neutral")
        )

        val specOne = resolvePoseOutlineSpec(poseOne)
        val specTwo = resolvePoseOutlineSpec(poseTwo)

        assertEquals(PoseOutlineArchetype.FRONT_STANDING, specOne.archetype)
        assertEquals(PoseOutlineArchetype.FRONT_STANDING, specTwo.archetype)

        val changedAxes = listOf(
            specOne.leftHand.x != specTwo.leftHand.x,
            specOne.rightHand.y != specTwo.rightHand.y,
            specOne.leftFoot.x != specTwo.leftFoot.x,
            specOne.rightShoulder.y != specTwo.rightShoulder.y,
            specOne.torsoLean != specTwo.torsoLean
        ).count { it }

        assertTrue("Expected at least two axes to differ for unique overlays", changedAxes >= 2)
        assertNotEquals(specOne, specTwo)
    }

    @Test
    fun seatedKeywords_mapsToSeatedArchetype() {
        val pose = pose(
            id = "pose_seated",
            name = "Seated Window Portrait",
            cameraAngle = listOf("eye_level"),
            steps = listOf("Sit on a chair", "Keep back straight")
        )

        assertEquals(PoseOutlineArchetype.SEATED, inferArchetype(pose))
    }

    @Test
    fun profileAngle_mapsToSideProfileArchetype() {
        val pose = pose(
            id = "pose_side",
            name = "Side Portrait",
            cameraAngle = listOf("profile"),
            steps = listOf("Turn shoulder away")
        )

        assertEquals(PoseOutlineArchetype.SIDE_PROFILE, inferArchetype(pose))
    }

    @Test
    fun walkingKeywords_mapToStrideArchetype() {
        val pose = pose(
            id = "pose_stride",
            name = "Street Walk",
            cameraAngle = listOf("eye_level"),
            steps = listOf("Walk naturally toward camera")
        )

        assertEquals(PoseOutlineArchetype.STRIDE, inferArchetype(pose))
    }

    private fun pose(
        id: String,
        name: String,
        cameraAngle: List<String>,
        steps: List<String>,
    ): Pose {
        return Pose(
            id = id,
            name = name,
            imageUrl = "",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual"),
            location = listOf("indoor"),
            style = listOf("portrait"),
            cameraAngle = cameraAngle,
            complexity = "easy",
            mood = null,
            genderFocus = "unisex",
            occasion = null,
            steps = steps,
            microTips = listOf("Keep shoulders relaxed"),
            commonMistakes = emptyList(),
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = null,
            lightingTip = null,
            viewsCount = 0L,
            savesCount = 0L,
            usageCount = 0L,
            trendingScore = 0.0,
            sourcePhotographer = null,
            isAutoIngested = false
        )
    }
}
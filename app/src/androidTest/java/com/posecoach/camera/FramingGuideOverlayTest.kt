package com.posecoach.camera

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.posecoach.domain.model.Pose
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test

class FramingGuideOverlayTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    @Ignore("Skipped on current emulator image due Espresso InputManager reflection incompatibility")
    fun fullBodyFraming_dashBorderRendered() {
        composeTestRule.setContent {
            FramingGuideOverlay(
                pose = testPose(
                    cameraDistance = "full_body",
                    lightingTip = "Face the window"
                )
            )
        }

        composeTestRule.onAllNodesWithTag(FramingGuideOverlayTags.FULL_BODY_GUIDE).assertCountEquals(1)
    }

    @Test
    @Ignore("Skipped on current emulator image due Espresso InputManager reflection incompatibility")
    fun noLightingTip_pillNotShown() {
        composeTestRule.setContent {
            FramingGuideOverlay(
                pose = testPose(
                    cameraDistance = "half_body",
                    lightingTip = null
                )
            )
        }

        composeTestRule.onAllNodesWithTag(FramingGuideOverlayTags.LIGHTING_PILL).assertCountEquals(0)
    }

    @Test
    @Ignore("Skipped on current emulator image due Espresso InputManager reflection incompatibility")
    fun lightingTipPresent_pillShown() {
        composeTestRule.setContent {
            FramingGuideOverlay(
                pose = testPose(
                    cameraDistance = "half_body",
                    lightingTip = "Face the window"
                )
            )
        }

        composeTestRule.onAllNodesWithText("Face the window").assertCountEquals(1)
    }

    @Test
    @Ignore("Skipped on current emulator image due Espresso InputManager reflection incompatibility")
    fun overlayDismissButton_hidesOverlay() {
        composeTestRule.setContent {
            FramingGuideOverlay(
                pose = testPose(
                    cameraDistance = "full_body",
                    lightingTip = "Face the window"
                )
            )
        }

        composeTestRule.onNodeWithTag(FramingGuideOverlayTags.HIDE_BUTTON).performClick()
        composeTestRule.onAllNodesWithTag(FramingGuideOverlayTags.GUIDANCE_CONTENT).assertCountEquals(0)
    }

    private fun testPose(
        cameraDistance: String,
        lightingTip: String?
    ): Pose {
        return Pose(
            id = "pose_1",
            name = "Overlay Test",
            imageUrl = "",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual"),
            location = listOf("indoor"),
            style = listOf("portrait"),
            cameraAngle = listOf("eye_level"),
            complexity = "easy",
            mood = null,
            genderFocus = "unisex",
            occasion = null,
            steps = listOf("Center your body"),
            microTips = listOf("Keep shoulders relaxed"),
            commonMistakes = emptyList(),
            cameraDistance = cameraDistance,
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = null,
            lightingTip = lightingTip,
            viewsCount = 0L,
            savesCount = 0L,
            usageCount = 0L,
            trendingScore = 0.0,
            sourcePhotographer = null,
            isAutoIngested = false
        )
    }
}

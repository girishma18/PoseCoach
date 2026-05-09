package com.posecoach.camera

import com.google.mlkit.vision.label.ImageLabel
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SceneContextAnalyzerTest {

    private val analyzer = SceneContextAnalyzer()

    @Test
    fun zeroFaces_peopleTypeNull() {
        val signal = analyzer.buildSignal(faceCount = 0, averageLuma = 120)

        assertNull(signal.peopleType)
        assertEquals(0.4f, signal.peopleConfidence)
    }

    @Test
    fun oneFace_soloPeopleType() {
        val signal = analyzer.buildSignal(faceCount = 1, averageLuma = 120)

        assertNull(signal.peopleType)
        assertEquals(0.45f, signal.peopleConfidence)
    }

    @Test
    fun oneFace_maleHint_mapsToSoloMale() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 1,
            labels = listOf(label("Man", 0.93f))
        )

        assertEquals("solo_male", result.first)
        assertEquals(true, result.second >= 0.90f)
    }

    @Test
    fun oneFace_femaleHint_mapsToSoloFemale() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 1,
            labels = listOf(label("Woman", 0.89f))
        )

        assertEquals("solo_female", result.first)
        assertEquals(true, result.second >= 0.86f)
    }

    @Test
    fun oneFace_maleSoftHints_mapToSoloMale() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 1,
            labels = listOf(label("Beard", 0.45f), label("Suit", 0.52f))
        )

        assertEquals("solo_male", result.first)
        assertEquals(true, result.second >= 0.42f)
    }

    @Test
    fun oneFace_femaleSoftHints_mapToSoloFemale() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 1,
            labels = listOf(label("Lipstick", 0.44f), label("Dress", 0.55f))
        )

        assertEquals("solo_female", result.first)
        assertEquals(true, result.second >= 0.42f)
    }

    @Test
    fun oneFace_outfitFallback_mapsSherwaniToSoloMale() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 1,
            labels = listOf(label("Sherwani", 0.86f))
        )

        assertEquals("solo_male", result.first)
    }

    @Test
    fun oneFace_outfitFallback_mapsSareeToSoloFemale() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 1,
            labels = listOf(label("Saree", 0.88f))
        )

        assertEquals("solo_female", result.first)
    }

    @Test
    fun twoFaces_malePlusFemale_mapsToCouple() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 2,
            labels = listOf(label("Man", 0.8f), label("Woman", 0.9f))
        )

        assertEquals("couple", result.first)
    }

    @Test
    fun twoFaces_sameGender_isNotCouple() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 2,
            labels = listOf(label("Girl", 0.87f), label("Woman", 0.84f))
        )

        assertEquals("group", result.first)
    }

    @Test
    fun oneFace_noGenderCues_remainsUnknown() {
        val result = analyzer.peopleFromFaceCountAndLabels(
            faceCount = 1,
            labels = listOf(label("Person", 0.9f), label("Photography", 0.7f))
        )

        assertNull(result.first)
    }

    @Test
    fun threePlusFaces_groupPeopleType() {
        val signal = analyzer.buildSignal(faceCount = 3, averageLuma = 120)

        assertEquals("group", signal.peopleType)
        assertEquals(0.85f, signal.peopleConfidence)
    }

    @Test
    fun highBrightness_outdoorLocation() {
        val signal = analyzer.buildSignal(faceCount = 1, averageLuma = 180)

        assertEquals("outdoor", signal.location)
        assertEquals(0.72f, signal.locationConfidence)
    }

    @Test
    fun locationBeach_hintBeatsBrightness() {
        val result = analyzer.locationFromLabelsAndBrightness(
            labels = listOf(label("Beach", 0.92f)),
            averageLuma = 70
        )

        assertEquals("beach", result.first)
    }

    @Test
    fun locationUrban_hintMapsToUrban() {
        val result = analyzer.locationFromLabelsAndBrightness(
            labels = listOf(label("City street", 0.8f)),
            averageLuma = 90
        )

        assertEquals("urban", result.first)
    }

    @Test
    fun locationStudio_hintMapsToStudio() {
        val result = analyzer.locationFromLabelsAndBrightness(
            labels = listOf(label("Studio portrait", 0.85f)),
            averageLuma = 180
        )

        assertEquals("studio", result.first)
    }

    @Test
    fun locationWeddingStage_hintMapsToWeddingStage() {
        val result = analyzer.locationFromLabelsAndBrightness(
            labels = listOf(label("Wedding ceremony", 0.88f)),
            averageLuma = 180
        )

        assertEquals("wedding_stage", result.first)
    }

    @Test
    fun lowBrightness_indoorLocation() {
        val signal = analyzer.buildSignal(faceCount = 1, averageLuma = 50)

        assertEquals("indoor", signal.location)
        assertEquals(0.76f, signal.locationConfidence)
    }

    @Test
    fun midBrightness_locationFallsBackToIndoor() {
        val signal = analyzer.buildSignal(faceCount = 1, averageLuma = 120)

        assertEquals("indoor", signal.location)
        assertEquals(0.60f, signal.locationConfidence)
    }

    @Test
    fun mediumBright_locationFallsBackToOutdoor() {
        val signal = analyzer.buildSignal(faceCount = 1, averageLuma = 130)

        assertEquals("outdoor", signal.location)
        assertEquals(0.58f, signal.locationConfidence)
    }

    @Test
    fun alwaysNullOutfit() {
        val low = analyzer.buildSignal(faceCount = 0, averageLuma = 50)
        val high = analyzer.buildSignal(faceCount = 4, averageLuma = 180)

        assertNull(low.outfit)
        assertEquals(0f, low.outfitConfidence)
        assertNull(high.outfit)
        assertEquals(0f, high.outfitConfidence)
    }

    @Test
    fun detectedOutfit_isPropagatedToSignal() {
        val signal = analyzer.buildSignal(
            faceCount = 1,
            averageLuma = 140,
            detectedOutfit = "casual",
            detectedOutfitConfidence = 0.78f
        )

        assertEquals("casual", signal.outfit)
        assertEquals(0.78f, signal.outfitConfidence)
    }

    @Test
    fun outfit_sherwaniDetected() {
        val result = analyzer.outfitFromLabels(listOf(label("Sherwani", 0.86f)))

        assertEquals("sherwani", result.first)
    }

    @Test
    fun outfit_ethnicFusion_requiresEthnicAndWesternHints() {
        val result = analyzer.outfitFromLabels(
            listOf(
                label("Indian traditional outfit", 0.8f),
                label("Western fashion jacket", 0.82f)
            )
        )

        assertEquals("ethnic_fusion", result.first)
    }

    private fun label(text: String, confidence: Float): ImageLabel {
        return mockk {
            every { this@mockk.text } returns text
            every { this@mockk.confidence } returns confidence
        }
    }
}

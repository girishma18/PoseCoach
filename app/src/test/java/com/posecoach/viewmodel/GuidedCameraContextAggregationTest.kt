package com.posecoach.viewmodel

import com.posecoach.domain.model.ContextSignal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GuidedCameraContextAggregationTest {

    @Test
    fun aggregateStableContext_returnsNull_whenReadingsBelowWindow() {
        val readings = listOf(
            signal(peopleType = "solo_female", location = "indoor", peopleConfidence = 0.8f, locationConfidence = 0.7f),
            signal(peopleType = "solo_female", location = "indoor", peopleConfidence = 0.82f, locationConfidence = 0.68f)
        )

        val result = aggregateStableContext(readings, minReadings = 3)

        assertNull(result)
    }

    @Test
    fun aggregateStableContext_usesMajorityForPeopleAndLocation() {
        val readings = listOf(
            signal(peopleType = "solo_female", location = "indoor", outfit = "casual", peopleConfidence = 0.80f, locationConfidence = 0.65f, outfitConfidence = 0.68f),
            signal(peopleType = "solo_female", location = "outdoor", outfit = "casual", peopleConfidence = 0.82f, locationConfidence = 0.60f, outfitConfidence = 0.62f),
            signal(peopleType = "couple", location = "indoor", outfit = "formal", peopleConfidence = 0.55f, locationConfidence = 0.75f, outfitConfidence = 0.52f)
        )

        val result = aggregateStableContext(readings, minReadings = 3)

        requireNotNull(result)
        assertEquals("solo_female", result.peopleType)
        assertEquals("indoor", result.location)
        assertEquals("casual", result.outfit)
        assertEquals((0.80f + 0.82f) / 2f, result.peopleConfidence)
        assertEquals((0.65f + 0.75f) / 2f, result.locationConfidence)
        assertEquals((0.68f + 0.62f) / 2f, result.outfitConfidence)
    }

    @Test
    fun aggregateStableContext_handlesBlankOrNullValues() {
        val readings = listOf(
            signal(peopleType = null, location = "", outfit = "", peopleConfidence = 0.4f, locationConfidence = 0.4f, outfitConfidence = 0.4f),
            signal(peopleType = "", location = null, outfit = null, peopleConfidence = 0.4f, locationConfidence = 0.4f, outfitConfidence = 0.4f),
            signal(peopleType = null, location = "", outfit = "", peopleConfidence = 0.4f, locationConfidence = 0.4f, outfitConfidence = 0.4f)
        )

        val result = aggregateStableContext(readings, minReadings = 3)

        assertNull(result)
    }

    private fun signal(
        peopleType: String?,
        location: String?,
        outfit: String? = null,
        peopleConfidence: Float,
        locationConfidence: Float,
        outfitConfidence: Float = 0f
    ) = ContextSignal(
        peopleType = peopleType,
        location = location,
        outfit = outfit,
        peopleConfidence = peopleConfidence,
        locationConfidence = locationConfidence,
        outfitConfidence = outfitConfidence
    )
}

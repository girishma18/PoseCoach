package com.posecoach.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionCombinationMatrixTest {

    /**
     * Combinations that have no curated category and must remain blocked.
     * saree + solo_male: no female-only outfit on a male subject.
     * casual + wedding_stage + solo_male/female: no casual outfit on a wedding stage — only ethnic/formal is curated.
     */
    @Test
    fun unsupportedRegressionCombos_areRejected() {
        assertFalse(SuggestionCombinationMatrix.isSupported(outfit = "saree", location = null, peopleType = "solo_male"))
        assertFalse(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "wedding_stage", peopleType = "solo_male"))
        assertFalse(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "wedding_stage", peopleType = "solo_female"))
    }

    /**
     * Combinations that were previously blocked but are now backed by new curated
     * CategoryConfig entries. Each must now return true.
     */
    @Test
    fun newlySupportedCombos_areAllowed() {
        // casual indoor male — Config 23
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "indoor", peopleType = "solo_male"))
        // casual indoor couple — Config 24
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "indoor", peopleType = "couple"))
        // casual indoor group — Config 25
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "indoor", peopleType = "group"))
        // casual beach solo male — Config 26
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "beach", peopleType = "solo_male"))
        // casual beach group — Config 27
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "beach", peopleType = "group"))
        // casual nature solo male — Config 28
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "nature", peopleType = "solo_male"))
        // casual nature group — Config 29
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "nature", peopleType = "group"))
        // casual urban solo female — Config 30
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "urban", peopleType = "solo_female"))
        // urban couple — Config 31
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = null, location = "urban", peopleType = "couple"))
        // urban group — Config 32
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = null, location = "urban", peopleType = "group"))
        // studio couple — Config 33
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = null, location = "studio", peopleType = "couple"))
        // studio group — Config 34
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = null, location = "studio", peopleType = "group"))
        // wedding stage group — Config 35
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = null, location = "wedding_stage", peopleType = "group"))
    }

    @Test
    fun supportedCombos_areAllowed() {
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "sherwani", location = "wedding_stage", peopleType = "solo_male"))
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "beach", peopleType = "solo_female"))
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = "casual", location = "outdoor", peopleType = "couple"))
        assertTrue(SuggestionCombinationMatrix.isSupported(outfit = null, location = "indoor", peopleType = "solo_female"))
    }
}

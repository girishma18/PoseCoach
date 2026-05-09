package com.posecoach.data

/**
 * Semantic support matrix for the manual Suggest flow.
 *
 * The user can only choose outfit / location / peopleType. A combination is
 * considered supported when at least one curated category config can satisfy all
 * selected dimensions. Unsupported combinations must return no poses instead of
 * widening through fallback tiers into unrelated photos.
 */
object SuggestionCombinationMatrix {

    private val LOCATION_GROUPS = mapOf(
        "indoor" to setOf("indoor", "studio", "home", "office", "cafe", "stage"),
        "outdoor" to setOf("outdoor", "urban", "street", "nature", "beach", "garden", "mountains", "park", "rooftop")
    )

    private val PEOPLE_GROUPS = mapOf(
        "group" to setOf("group", "friends", "family")
    )

    fun isSupported(
        outfit: String?,
        location: String?,
        peopleType: String?,
    ): Boolean {
        return PexelsCategoryConfig.ALL.any { config ->
            matchesOutfit(config, outfit) &&
                matchesLocation(config, location) &&
                matchesPeopleType(config, peopleType)
        }
    }

    private fun matchesOutfit(config: CategoryConfig, outfit: String?): Boolean {
        return outfit == null || config.outfit.contains(outfit)
    }

    private fun matchesLocation(config: CategoryConfig, location: String?): Boolean {
        if (location == null) return true
        val allowedLocations = LOCATION_GROUPS[location] ?: setOf(location)
        return config.location.any { it in allowedLocations }
    }

    private fun matchesPeopleType(config: CategoryConfig, peopleType: String?): Boolean {
        if (peopleType == null) return true
        val allowedPeopleTypes = PEOPLE_GROUPS[peopleType] ?: setOf(peopleType)
        return config.peopleType.any { it in allowedPeopleTypes }
    }
}
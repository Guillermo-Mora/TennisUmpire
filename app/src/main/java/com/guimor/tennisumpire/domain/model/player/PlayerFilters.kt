package com.guimor.tennisumpire.domain.model.player

import com.guimor.tennisumpire.domain.model.Country

/**
 * Restriction applied to the Players list. An empty set means "no restriction" for that
 * attribute; a non-empty set matches any of its values. The favourites toggle is off by default.
 *
 * Selecting every known value of an attribute is intentionally different from leaving it empty:
 * players with a missing value are only included when the attribute has no selection.
 */
data class PlayerFilters(
    val countries: Set<Country> = emptySet(),
    val genders: Set<PlayerGender> = emptySet(),
    val dominantHands: Set<PlayerDominantHand> = emptySet(),
    val backhands: Set<PlayerBackhand> = emptySet(),
    val onlyFavourites: Boolean = false,
) {
    val isActive: Boolean
        get() = activeCount > 0

    val activeCount: Int
        get() = countries.size +
                genders.size +
                dominantHands.size +
                backhands.size +
                if (onlyFavourites) 1 else 0
}

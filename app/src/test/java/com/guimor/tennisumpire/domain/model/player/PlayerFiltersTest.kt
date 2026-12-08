package com.guimor.tennisumpire.domain.model.player

import com.guimor.tennisumpire.domain.model.Country
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerFiltersTest {
    @Test
    fun `empty filters are inactive with no active count`() {
        val filters = PlayerFilters()

        assertFalse(filters.isActive)
        assertEquals(0, filters.activeCount)
    }

    @Test
    fun `a single filter is active and counted`() {
        val filters = PlayerFilters(countries = setOf(Country.COLOMBIA))

        assertTrue(filters.isActive)
        assertEquals(1, filters.activeCount)
    }

    @Test
    fun `multiple filters are all counted`() {
        val filters = PlayerFilters(
            countries = setOf(Country.COLOMBIA),
            genders = setOf(PlayerGender.FEMALE),
            dominantHands = setOf(PlayerDominantHand.LEFT),
            backhands = setOf(PlayerBackhand.ONE_HANDED),
            onlyFavourites = true,
        )

        assertTrue(filters.isActive)
        assertEquals(5, filters.activeCount)
    }

    @Test
    fun `several values of one attribute are counted individually`() {
        val filters = PlayerFilters(
            countries = setOf(Country.COLOMBIA, Country.SPAIN, Country.FRANCE),
            genders = setOf(PlayerGender.MALE, PlayerGender.FEMALE),
        )

        assertTrue(filters.isActive)
        assertEquals(5, filters.activeCount)
    }

    @Test
    fun `favourites only is an active filter`() {
        val filters = PlayerFilters(onlyFavourites = true)

        assertTrue(filters.isActive)
        assertEquals(1, filters.activeCount)
    }
}

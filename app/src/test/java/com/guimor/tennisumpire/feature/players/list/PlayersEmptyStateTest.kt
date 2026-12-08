package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayersEmptyStateTest {
    @Test
    fun `a non empty list has no empty state`() {
        assertEquals(
            PlayersEmptyState.None,
            playersEmptyState(itemCount = 1, query = "", filters = PlayerFilters())
        )
    }

    @Test
    fun `an empty store with no query and no filters offers the call to action`() {
        assertEquals(
            PlayersEmptyState.EmptyStore,
            playersEmptyState(itemCount = 0, query = "", filters = PlayerFilters())
        )
    }

    @Test
    fun `an empty query result shows the no results message`() {
        assertEquals(
            PlayersEmptyState.NoResults,
            playersEmptyState(itemCount = 0, query = "nina", filters = PlayerFilters())
        )
    }

    @Test
    fun `active filters with no query show the no results message`() {
        assertEquals(
            PlayersEmptyState.NoResults,
            playersEmptyState(
                itemCount = 0,
                query = "",
                filters = PlayerFilters(countries = setOf(Country.COLOMBIA)),
            )
        )
    }

    @Test
    fun `favourites only with no query shows the no results message`() {
        assertEquals(
            PlayersEmptyState.NoResults,
            playersEmptyState(
                itemCount = 0,
                query = "",
                filters = PlayerFilters(onlyFavourites = true),
            )
        )
    }

    @Test
    fun `favourites only with a query shows the no results message`() {
        assertEquals(
            PlayersEmptyState.NoResults,
            playersEmptyState(
                itemCount = 0,
                query = "nina",
                filters = PlayerFilters(onlyFavourites = true),
            )
        )
    }

    @Test
    fun `favourites with another filter shows the no results message`() {
        assertEquals(
            PlayersEmptyState.NoResults,
            playersEmptyState(
                itemCount = 0,
                query = "",
                filters = PlayerFilters(countries = setOf(Country.COLOMBIA), onlyFavourites = true),
            )
        )
    }
}

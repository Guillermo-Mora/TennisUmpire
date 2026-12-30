package com.guimor.tennisumpire.feature.results.form

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ResultFormSelectorStateTest {
    @Test
    fun `opening a selector resets the search query`() {
        val state = ResultFormSelectorState(
            openSelector = ResultFormSelector.Rule,
            searchQuery = "nina",
        )

        val opened = state.opened(
            ResultFormSelector.Player(ResultPlayerSlot.PLAYER_1)
        )

        assertEquals(
            ResultFormSelector.Player(ResultPlayerSlot.PLAYER_1),
            opened.openSelector,
        )
        assertEquals("", opened.searchQuery)
    }

    @Test
    fun `opening another selector replaces the active one`() {
        val state = ResultFormSelectorState()
            .opened(ResultFormSelector.Player(ResultPlayerSlot.PLAYER_1))
            .withSearchQuery("ana")

        val opened = state.opened(ResultFormSelector.Rule)

        assertEquals(ResultFormSelector.Rule, opened.openSelector)
        assertEquals("", opened.searchQuery)
    }

    @Test
    fun `dismissing closes the selector and resets the search query`() {
        val state = ResultFormSelectorState()
            .opened(ResultFormSelector.Player(ResultPlayerSlot.PLAYER_2))
            .withSearchQuery("ruiz")

        val dismissed = state.dismissed()

        assertNull(dismissed.openSelector)
        assertEquals("", dismissed.searchQuery)
    }

    @Test
    fun `selecting invokes the callback and closes while resetting the search`() {
        val state = ResultFormSelectorState(
            openSelector = ResultFormSelector.Rule,
            searchQuery = "first",
        )
        var selectedRule: Int? = null

        val selected = state.selected { selectedRule = 7 }

        assertEquals(7, selectedRule)
        assertNull(selected.openSelector)
        assertEquals("", selected.searchQuery)
    }

    @Test
    fun `clearing invokes the callback and closes while resetting the search`() {
        val state = ResultFormSelectorState(
            openSelector = ResultFormSelector.Player(ResultPlayerSlot.PLAYER_1),
            searchQuery = "ana",
        )
        var cleared = false

        val next = state.cleared { cleared = true }

        assertEquals(true, cleared)
        assertNull(next.openSelector)
        assertEquals("", next.searchQuery)
    }
}

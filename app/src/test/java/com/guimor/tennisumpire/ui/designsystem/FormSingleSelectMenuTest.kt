package com.guimor.tennisumpire.ui.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormSingleSelectMenuTest {
    @Test
    fun `opening the menu resets the previous search query`() {
        val state = SingleSelectMenuState(expanded = false, searchQuery = "nina")

        val opened = state.opened()

        assertTrue(opened.expanded)
        assertEquals("", opened.searchQuery)
    }

    @Test
    fun `dismissing the menu closes it and resets the search query`() {
        val state = SingleSelectMenuState(expanded = true, searchQuery = "ana")

        val dismissed = state.dismissed()

        assertFalse(dismissed.expanded)
        assertEquals("", dismissed.searchQuery)
    }

    @Test
    fun `clearing invokes the callback and closes while resetting the search`() {
        val state = SingleSelectMenuState(expanded = true, searchQuery = "nina")
        var clearCalls = 0

        val cleared = state.cleared { clearCalls++ }

        assertEquals(1, clearCalls)
        assertFalse(cleared.expanded)
        assertEquals("", cleared.searchQuery)
    }

    @Test
    fun `selecting invokes the callback and closes while resetting the search`() {
        val state = SingleSelectMenuState(expanded = true, searchQuery = "nina")
        var selectedValue: String? = null

        val selected = state.selected { selectedValue = "Nina Larsson" }

        assertEquals("Nina Larsson", selectedValue)
        assertFalse(selected.expanded)
        assertEquals("", selected.searchQuery)
    }

    @Test
    fun `search query updates keep the menu open`() {
        val state = SingleSelectMenuState(expanded = true, searchQuery = "")

        val searched = state.withSearchQuery("ana")

        assertTrue(searched.expanded)
        assertEquals("ana", searched.searchQuery)
    }
}

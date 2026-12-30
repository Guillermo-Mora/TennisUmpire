package com.guimor.tennisumpire.ui.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormSingleSelectMenuTest {
    @Test
    fun `opening the menu expands it`() {
        val state = SingleSelectMenuState(expanded = false)

        val opened = state.opened()

        assertTrue(opened.expanded)
    }

    @Test
    fun `dismissing the menu closes it`() {
        val state = SingleSelectMenuState(expanded = true)

        val dismissed = state.dismissed()

        assertFalse(dismissed.expanded)
    }

    @Test
    fun `clearing invokes the callback and closes`() {
        val state = SingleSelectMenuState(expanded = true)
        var clearCalls = 0

        val cleared = state.cleared { clearCalls++ }

        assertEquals(1, clearCalls)
        assertFalse(cleared.expanded)
    }

    @Test
    fun `selecting invokes the callback and closes`() {
        val state = SingleSelectMenuState(expanded = true)
        var selectedValue: String? = null

        val selected = state.selected { selectedValue = "Nina Larsson" }

        assertEquals("Nina Larsson", selectedValue)
        assertFalse(selected.expanded)
    }
}

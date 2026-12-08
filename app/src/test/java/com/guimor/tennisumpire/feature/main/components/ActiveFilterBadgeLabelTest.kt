package com.guimor.tennisumpire.feature.main.components

import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveFilterBadgeLabelTest {
    @Test
    fun `no filters show a zero badge label`() {
        assertEquals("0", activeFilterBadgeLabel(0))
    }

    @Test
    fun `four filters show their exact count`() {
        assertEquals("4", activeFilterBadgeLabel(4))
    }

    @Test
    fun `nine filters still show the exact count`() {
        assertEquals("9", activeFilterBadgeLabel(9))
    }

    @Test
    fun `ten filters are capped at nine plus`() {
        assertEquals("9+", activeFilterBadgeLabel(10))
    }
}

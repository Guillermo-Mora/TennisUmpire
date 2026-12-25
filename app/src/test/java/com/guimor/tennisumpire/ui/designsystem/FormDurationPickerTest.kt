package com.guimor.tennisumpire.ui.designsystem

import org.junit.Assert.assertEquals
import org.junit.Test

class FormDurationPickerTest {
    @Test
    fun `durations format as padded minutes and seconds`() {
        assertEquals("00:25", formatDurationMmSs(25))
        assertEquals("01:30", formatDurationMmSs(90))
        assertEquals("02:00", formatDurationMmSs(120))
        assertEquals("59:59", formatDurationMmSs(3599))
    }

    @Test
    fun `steps move by minutes and seconds`() {
        assertEquals(150, stepDurationSeconds(90, 60, 1, 3599))
        assertEquals(30, stepDurationSeconds(90, -60, 1, 3599))
        assertEquals(91, stepDurationSeconds(90, 1, 1, 3599))
        assertEquals(89, stepDurationSeconds(90, -1, 1, 3599))
    }

    @Test
    fun `steps cannot escape the minimum or maximum`() {
        assertEquals(1, stepDurationSeconds(1, -60, 1, 3599))
        assertEquals(1, stepDurationSeconds(1, -1, 1, 3599))
        assertEquals(3599, stepDurationSeconds(3599, 60, 1, 3599))
        assertEquals(3599, stepDurationSeconds(3599, 1, 1, 3599))
    }

    @Test
    fun `zero seconds is unreachable from valid values`() {
        var seconds = 60
        repeat(61) {
            seconds = stepDurationSeconds(seconds, -60, 1, 3599)
            seconds = stepDurationSeconds(seconds, -1, 1, 3599)
        }
        assertEquals(1, seconds)
    }
}

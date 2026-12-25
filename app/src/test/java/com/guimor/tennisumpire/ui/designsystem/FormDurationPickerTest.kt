package com.guimor.tennisumpire.ui.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
    fun `seconds split into minutes and seconds wheel values`() {
        assertEquals(DurationWheelValues(0, 1), splitDurationSeconds(1))
        assertEquals(DurationWheelValues(0, 25), splitDurationSeconds(25))
        assertEquals(DurationWheelValues(1, 30), splitDurationSeconds(90))
        assertEquals(DurationWheelValues(2, 0), splitDurationSeconds(120))
        assertEquals(DurationWheelValues(59, 59), splitDurationSeconds(3599))
    }

    @Test
    fun `minutes and seconds wheel values combine into total seconds`() {
        assertEquals(1, combineDurationWheelValues(0, 1))
        assertEquals(25, combineDurationWheelValues(0, 25))
        assertEquals(90, combineDurationWheelValues(1, 30))
        assertEquals(120, combineDurationWheelValues(2, 0))
        assertEquals(3599, combineDurationWheelValues(59, 59))
    }

    @Test
    fun `wheel conversions clamp out of range values`() {
        assertEquals(DurationWheelValues(59, 59), splitDurationSeconds(3600))
        assertEquals(DurationWheelValues(0, 0), splitDurationSeconds(-1))
        assertEquals(3599, combineDurationWheelValues(60, 0))
        assertEquals(0, combineDurationWheelValues(-1, -1))
    }

    @Test
    fun `zero seconds cannot be confirmed but valid bounds can`() {
        assertFalse(isDurationConfirmable(0, 1, 3599))
        assertTrue(isDurationConfirmable(1, 1, 3599))
        assertTrue(isDurationConfirmable(3599, 1, 3599))
        assertFalse(isDurationConfirmable(3600, 1, 3599))
    }
}

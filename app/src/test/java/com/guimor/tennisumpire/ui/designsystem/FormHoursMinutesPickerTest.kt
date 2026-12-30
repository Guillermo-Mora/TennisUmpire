package com.guimor.tennisumpire.ui.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormHoursMinutesPickerTest {
    @Test
    fun `durations format as padded hours and minutes`() {
        assertEquals("00:00", formatHoursMinutes(0))
        assertEquals("00:15", formatHoursMinutes(15))
        assertEquals("02:15", formatHoursMinutes(135))
        assertEquals("23:59", formatHoursMinutes(1439))
    }

    @Test
    fun `minutes split into hours and minutes wheel values`() {
        assertEquals(HoursMinutesValues(0, 0), splitDurationMinutes(0))
        assertEquals(HoursMinutesValues(0, 15), splitDurationMinutes(15))
        assertEquals(HoursMinutesValues(2, 15), splitDurationMinutes(135))
        assertEquals(HoursMinutesValues(23, 59), splitDurationMinutes(1439))
    }

    @Test
    fun `hours and minutes wheel values combine into total minutes`() {
        assertEquals(0, combineDurationMinutes(0, 0))
        assertEquals(135, combineDurationMinutes(2, 15))
        assertEquals(1439, combineDurationMinutes(23, 59))
    }

    @Test
    fun `wheel conversions clamp out of range values`() {
        assertEquals(HoursMinutesValues(23, 59), splitDurationMinutes(1440))
        assertEquals(HoursMinutesValues(0, 0), splitDurationMinutes(-1))
        assertEquals(1439, combineDurationMinutes(24, 0))
        assertEquals(0, combineDurationMinutes(-1, -1))
        assertEquals("23:59", formatHoursMinutes(2000))
    }

    @Test
    fun `only durations within match bounds are confirmable`() {
        assertTrue(isHoursMinutesConfirmable(0))
        assertTrue(isHoursMinutesConfirmable(1439))
        assertFalse(isHoursMinutesConfirmable(-1))
        assertFalse(isHoursMinutesConfirmable(1440))
    }
}

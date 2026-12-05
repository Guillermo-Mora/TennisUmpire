package com.guimor.tennisumpire.domain.model.measurement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class MeasurementFormatterTest {
    private val spanish = Locale.forLanguageTag("es-ES")
    private val english = Locale.US

    @Test
    fun `at most two decimals are kept`() {
        assertEquals("1,85", MeasurementFormatter.format(1.8500, spanish))
        assertEquals("6.01", MeasurementFormatter.format(6.01234, english))
    }

    @Test
    fun `trailing zeros are removed`() {
        assertEquals("75", MeasurementFormatter.format(75.00, spanish))
        assertEquals("1.8", MeasurementFormatter.format(1.8000, english))
    }

    @Test
    fun `rounding uses half up`() {
        assertEquals("1.24", MeasurementFormatter.format(1.239, english))
        assertEquals("6,02", MeasurementFormatter.format(6.0151, spanish))
    }

    @Test
    fun `decimal separator follows the locale`() {
        assertEquals("1,83", MeasurementFormatter.format(1.83, spanish))
        assertEquals("1.83", MeasurementFormatter.format(1.83, english))
    }

    @Test
    fun `parse accepts both separators`() {
        assertEquals(1.85, MeasurementFormatter.parse("1.85")!!, 0.000001)
        assertEquals(1.85, MeasurementFormatter.parse("1,85")!!, 0.000001)
        assertEquals(6.01, MeasurementFormatter.parse(" 6,01 ")!!, 0.000001)
    }

    @Test
    fun `parse returns null for invalid input`() {
        assertNull(MeasurementFormatter.parse("abc"))
        assertNull(MeasurementFormatter.parse(""))
    }
}

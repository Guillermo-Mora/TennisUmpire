package com.guimor.tennisumpire.domain.model.measurement

import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import org.junit.Assert.assertEquals
import org.junit.Test

class MeasurementConversionTest {
    private val tolerance = 0.000001

    @Test
    fun `feet convert to meters with the exact factor`() {
        assertEquals(1.8288, MeasurementConversion.feetToMeters(6.0), tolerance)
        assertEquals(0.3048, MeasurementConversion.feetToMeters(1.0), tolerance)
    }

    @Test
    fun `meters convert to feet with the exact factor`() {
        assertEquals(6.0, MeasurementConversion.metersToFeet(1.8288), tolerance)
        assertEquals(1.0, MeasurementConversion.metersToFeet(0.3048), tolerance)
    }

    @Test
    fun `pounds convert to kilograms with the exact factor`() {
        assertEquals(0.45359237, MeasurementConversion.poundsToKilograms(1.0), tolerance)
        assertEquals(45.359237, MeasurementConversion.poundsToKilograms(100.0), tolerance)
    }

    @Test
    fun `kilograms convert to pounds with the exact factor`() {
        assertEquals(1.0, MeasurementConversion.kilogramsToPounds(0.45359237), tolerance)
        assertEquals(100.0, MeasurementConversion.kilogramsToPounds(45.359237), tolerance)
    }

    @Test
    fun `height format converts to and from meters`() {
        assertEquals(1.83, Height.METERS.toCanonical(1.83), tolerance)
        assertEquals(1.83, Height.METERS.fromCanonical(1.83), tolerance)
        assertEquals(1.8288, Height.FEET.toCanonical(6.0), tolerance)
        assertEquals(6.0, Height.FEET.fromCanonical(1.8288), tolerance)
    }

    @Test
    fun `weight format converts to and from kilograms`() {
        assertEquals(75.0, Weight.KILOGRAMS.toCanonical(75.0), tolerance)
        assertEquals(0.45359237, Weight.KILOGRAMS.fromCanonical(0.45359237), tolerance)
        assertEquals(0.45359237, Weight.POUNDS.toCanonical(1.0), tolerance)
        assertEquals(165.3466966386582, Weight.POUNDS.fromCanonical(75.0), tolerance)
    }
}

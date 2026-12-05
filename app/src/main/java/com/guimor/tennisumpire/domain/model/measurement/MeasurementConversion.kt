package com.guimor.tennisumpire.domain.model.measurement

/**
 * Exact conversion factors between the canonical units stored in the database (meters and
 * kilograms) and the imperial units offered as preferences (feet and pounds).
 *
 * Conversions use [Double] so rounding error is not accumulated before the value is persisted.
 */
object MeasurementConversion {
    const val METERS_PER_FOOT = 0.3048
    const val KILOGRAMS_PER_POUND = 0.45359237

    fun feetToMeters(feet: Double): Double = feet * METERS_PER_FOOT

    fun metersToFeet(meters: Double): Double = meters / METERS_PER_FOOT

    fun poundsToKilograms(pounds: Double): Double = pounds * KILOGRAMS_PER_POUND

    fun kilogramsToPounds(kilograms: Double): Double = kilograms / KILOGRAMS_PER_POUND
}

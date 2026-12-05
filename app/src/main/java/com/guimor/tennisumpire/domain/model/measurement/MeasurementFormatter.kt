package com.guimor.tennisumpire.domain.model.measurement

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Formats and parses player measurements for display and for the form.
 *
 * Display values are limited to two decimals, trailing zeros are removed and the decimal
 * separator comes from the active locale. Parsing accepts both `.` and `,` whatever the locale.
 */
object MeasurementFormatter {
    private const val PATTERN = "#0.##"

    fun format(value: Double, locale: Locale): String {
        val symbols = DecimalFormatSymbols(locale)
        val format = DecimalFormat(PATTERN, symbols).apply {
            roundingMode = RoundingMode.HALF_UP
        }
        return format.format(value)
    }

    fun parse(input: String): Double? = input.trim().replace(',', '.').toDoubleOrNull()
}

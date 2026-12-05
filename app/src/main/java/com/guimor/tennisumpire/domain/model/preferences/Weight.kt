package com.guimor.tennisumpire.domain.model.preferences

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.measurement.MeasurementConversion

enum class Weight(
    @param:StringRes val displayName: Int,
    @param:StringRes val symbol: Int,
) {
    KILOGRAMS(R.string.weight_kilograms, R.string.unit_kilograms),
    POUNDS(R.string.weight_pounds, R.string.unit_pounds);

    fun toCanonical(value: Double): Double = when (this) {
        KILOGRAMS -> value
        POUNDS -> MeasurementConversion.poundsToKilograms(value)
    }

    fun fromCanonical(value: Double): Double = when (this) {
        KILOGRAMS -> value
        POUNDS -> MeasurementConversion.kilogramsToPounds(value)
    }
}

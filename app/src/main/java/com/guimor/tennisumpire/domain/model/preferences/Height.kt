package com.guimor.tennisumpire.domain.model.preferences

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.measurement.MeasurementConversion

enum class Height(
    @param:StringRes val displayName: Int,
    @param:StringRes val symbol: Int,
) {
    METERS(R.string.height_meters, R.string.unit_meters),
    FEET(R.string.height_feet, R.string.unit_feet);

    fun toCanonical(value: Double): Double = when (this) {
        METERS -> value
        FEET -> MeasurementConversion.feetToMeters(value)
    }

    fun fromCanonical(value: Double): Double = when (this) {
        METERS -> value
        FEET -> MeasurementConversion.metersToFeet(value)
    }
}

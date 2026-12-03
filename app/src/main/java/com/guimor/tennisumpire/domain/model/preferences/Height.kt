package com.guimor.tennisumpire.domain.model.preferences

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class Height(@param:StringRes val displayName: Int) {
    CENTIMETERS(R.string.height_centimeters),
    INCHES(R.string.height_inches)
}

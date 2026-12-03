package com.guimor.tennisumpire.domain.model.preferences

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class Weight(@param:StringRes val displayName: Int) {
    KILOGRAMS(R.string.weight_kilograms),
    POUNDS(R.string.weight_pounds)
}

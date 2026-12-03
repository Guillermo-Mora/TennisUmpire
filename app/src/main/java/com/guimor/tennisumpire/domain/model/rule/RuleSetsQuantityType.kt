package com.guimor.tennisumpire.domain.model.rule

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class RuleSetsQuantityType(@param:StringRes val displayName: Int) {
    BEST_OF(R.string.best_of),
    FIXED_QUANTITY(R.string.fixed_quantity)
}

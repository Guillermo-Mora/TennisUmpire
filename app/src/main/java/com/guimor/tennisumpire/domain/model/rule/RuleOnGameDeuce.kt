package com.guimor.tennisumpire.domain.model.rule

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class RuleOnGameDeuce(@param:StringRes val displayName: Int) {
    ADVANTAGE(R.string.advantage),
    GOLDEN_POINT(R.string.golden_point),
    STAR_POINT(R.string.star_point)
}

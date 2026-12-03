package com.guimor.tennisumpire.domain.model.rule

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class RuleTiebreakDecider(@param:StringRes val displayName: Int) {
    TWO_POINTS_DIFFERENCE(R.string.rule_tiebreak_decider_two_points_difference),
    GOLDEN_POINT(R.string.golden_point)
}

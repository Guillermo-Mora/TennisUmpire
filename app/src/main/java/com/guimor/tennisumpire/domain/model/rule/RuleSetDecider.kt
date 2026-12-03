package com.guimor.tennisumpire.domain.model.rule

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class RuleSetDecider(@param:StringRes val displayName: Int) {
    TIEBREAK(R.string.tiebreak),
    TWO_GAMES_DIFFERENCE(R.string.rule_set_decider_two_games_difference)
}

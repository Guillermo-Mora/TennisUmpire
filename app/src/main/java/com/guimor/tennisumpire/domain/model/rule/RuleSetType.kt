package com.guimor.tennisumpire.domain.model.rule

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class RuleSetType(@param:StringRes val displayName: Int) {
    GAMES(R.string.games),
    TIEBREAK(R.string.tiebreak)
}

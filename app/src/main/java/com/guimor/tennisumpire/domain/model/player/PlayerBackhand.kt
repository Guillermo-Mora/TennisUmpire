package com.guimor.tennisumpire.domain.model.player

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class PlayerBackhand(@param:StringRes val displayName: Int) {
    ONE_HANDED(R.string.player_backhand_one_handed),
    TWO_HANDED(R.string.player_backhand_two_handed)
}

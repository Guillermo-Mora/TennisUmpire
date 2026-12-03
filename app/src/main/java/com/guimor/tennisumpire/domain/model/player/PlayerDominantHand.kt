package com.guimor.tennisumpire.domain.model.player

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class PlayerDominantHand(@param:StringRes val displayName: Int) {
    LEFT(R.string.player_dominant_hand_left),
    RIGHT(R.string.player_dominant_hand_right)
}

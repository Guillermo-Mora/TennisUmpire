package com.guimor.tennisumpire.domain.model.player

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class PlayerGender(@param:StringRes val displayName: Int) {
    MALE(R.string.player_gender_male),
    FEMALE(R.string.player_gender_female)
}

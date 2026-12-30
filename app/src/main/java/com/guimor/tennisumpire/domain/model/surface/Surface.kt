package com.guimor.tennisumpire.domain.model.surface

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class Surface(@param:StringRes val displayName: Int) {
    HARD_COURT(R.string.hard_court),
    GRASS(R.string.grass),
    CLAY(R.string.clay),
    CARPET(R.string.carpet),
}

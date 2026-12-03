package com.guimor.tennisumpire.domain.model.preferences

import androidx.annotation.StringRes
import com.guimor.tennisumpire.R

enum class Theme(@param:StringRes val displayName: Int) {
    LIGHT(R.string.light),
    DARK(R.string.dark),
    SYSTEM(R.string.system)
}

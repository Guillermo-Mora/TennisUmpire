package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.ui.effects.UiEffect

sealed interface ResultFormEffect : UiEffect {
    data object NavigateBack : ResultFormEffect
}

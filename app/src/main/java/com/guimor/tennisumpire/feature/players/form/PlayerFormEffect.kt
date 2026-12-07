package com.guimor.tennisumpire.feature.players.form

import com.guimor.tennisumpire.ui.effects.UiEffect

sealed interface PlayerFormEffect : UiEffect {
    data object NavigateBack : PlayerFormEffect
}

package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.ui.effects.UiEffect

sealed interface PlayersEffect : UiEffect {
    data object NavigateBack : PlayersEffect
}

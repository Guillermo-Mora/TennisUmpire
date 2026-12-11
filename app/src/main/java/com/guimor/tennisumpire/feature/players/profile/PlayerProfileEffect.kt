package com.guimor.tennisumpire.feature.players.profile

import com.guimor.tennisumpire.ui.effects.UiEffect

sealed interface PlayerProfileEffect : UiEffect {
    data object NavigateBack : PlayerProfileEffect
    data class NavigateToEditPlayer(val playerUid: Int) : PlayerProfileEffect
    data class NavigateToDuplicatePlayer(val playerUid: Int) : PlayerProfileEffect
}

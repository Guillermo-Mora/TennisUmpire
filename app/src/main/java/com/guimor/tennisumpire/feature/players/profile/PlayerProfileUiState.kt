package com.guimor.tennisumpire.feature.players.profile

import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight

data class PlayerProfileUiState(
    val playerUid: Int,
    val player: Player? = null,
    val heightFormat: Height = Height.METERS,
    val weightFormat: Weight = Weight.KILOGRAMS,
)

package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.domain.model.player.PlayerFilters

sealed interface PlayersEvent {
    data class OnToggleFavourite(val playerUid: Int) : PlayersEvent
    data class OnDeletePlayer(val playerUid: Int) : PlayersEvent
    data class OnSearchQueryChange(val query: String) : PlayersEvent
    data class OnFiltersChange(val filters: PlayerFilters) : PlayersEvent
    data object OnBackPressed : PlayersEvent
}

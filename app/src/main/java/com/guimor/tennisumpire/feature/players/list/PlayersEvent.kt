package com.guimor.tennisumpire.feature.players.list

sealed interface PlayersEvent {
    data class OnToggleFavourite(val playerUid: Int) : PlayersEvent
    data class OnDeletePlayer(val playerUid: Int) : PlayersEvent
    data class OnSearchQueryChange(val query: String) : PlayersEvent
    data object OnBackPressed : PlayersEvent
}

package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.domain.model.player.PlayerFilters

/**
 * Players are an unbounded collection, so the list itself keeps the paging stream. The query and
 * the applied filters live here so the screen can tell "no players yet" apart from "no results
 * for this query or these filters".
 */
data class PlayersUiState(
    val query: String = "",
    val filters: PlayerFilters = PlayerFilters(),
)

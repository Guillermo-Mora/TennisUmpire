package com.guimor.tennisumpire.feature.players.list

/**
 * Players are an unbounded collection, so the list itself keeps the paging stream. The query
 * lives here so the screen can tell "no players yet" apart from "no results for this query".
 */
data class PlayersUiState(
    val query: String = "",
)

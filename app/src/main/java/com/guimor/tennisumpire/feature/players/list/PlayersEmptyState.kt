package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.domain.model.player.PlayerFilters

/**
 * What the Players list should say when it has no items. "Empty store" is only chosen when
 * neither the query nor the filters are active, so a filtered empty list never offers the
 * add-player action.
 */
enum class PlayersEmptyState {
    None,
    EmptyStore,
    NoResults,
}

fun playersEmptyState(
    itemCount: Int,
    query: String,
    filters: PlayerFilters,
): PlayersEmptyState = when {
    itemCount > 0 -> PlayersEmptyState.None
    query.isNotBlank() -> PlayersEmptyState.NoResults
    !filters.isActive -> PlayersEmptyState.EmptyStore
    else -> PlayersEmptyState.NoResults
}

package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.search.SearchText

/**
 * Players match against their full name, so a token can span the first and the last name.
 */
fun Player.matchesSearch(query: String): Boolean =
    SearchText.matches(query = query, target = "$firstName $lastName")

/**
 * An empty filter set matches every player, including players with a missing value. Values within
 * one attribute combine with OR; attributes combine with AND. Selecting every known value is not
 * the same as no selection, because a player with a missing value is only matched by no selection.
 */
fun Player.matchesFilters(filters: PlayerFilters): Boolean =
    (filters.countries.isEmpty() || country in filters.countries) &&
            (filters.genders.isEmpty() || gender in filters.genders) &&
            (filters.dominantHands.isEmpty() || dominantHand in filters.dominantHands) &&
            (filters.backhands.isEmpty() || backhand in filters.backhands) &&
            (!filters.onlyFavourites || favourite)

/**
 * The search query and the filters combine with AND.
 */
fun Player.matchesQueryAndFilters(query: String, filters: PlayerFilters): Boolean =
    matchesSearch(query) && matchesFilters(filters)

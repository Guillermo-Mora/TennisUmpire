package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.search.SearchText

/**
 * Players match against their full name, so a token can span the first and the last name.
 */
fun Player.matchesSearch(query: String): Boolean =
    SearchText.matches(query = query, target = "$firstName $lastName")

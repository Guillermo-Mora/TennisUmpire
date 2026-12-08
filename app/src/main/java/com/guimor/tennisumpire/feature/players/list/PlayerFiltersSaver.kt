package com.guimor.tennisumpire.feature.players.list

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.model.player.PlayerGender

private const val NO_VALUE = ""
private const val VALUE_SEPARATOR = "|"

/**
 * Stores enum names so the applied filters survive process death. Each attribute holds its
 * selected names joined by `|`, and an empty slot means "no restriction". A single-value payload
 * written by the previous build (`"ES"`) is a one-element join, so it still decodes. Unknown
 * names are dropped, so a renamed or removed enum value can never crash the restore.
 */
fun encodePlayerFilters(filters: PlayerFilters): List<String> = listOf(
    filters.countries.joinToString(VALUE_SEPARATOR) { country -> country.name },
    filters.genders.joinToString(VALUE_SEPARATOR) { gender -> gender.name },
    filters.dominantHands.joinToString(VALUE_SEPARATOR) { hand -> hand.name },
    filters.backhands.joinToString(VALUE_SEPARATOR) { backhand -> backhand.name },
    filters.onlyFavourites.toString(),
)

fun decodePlayerFilters(values: List<String>): PlayerFilters = PlayerFilters(
    countries = values.getOrNull(0).toEnumSet(),
    genders = values.getOrNull(1).toEnumSet(),
    dominantHands = values.getOrNull(2).toEnumSet(),
    backhands = values.getOrNull(3).toEnumSet(),
    onlyFavourites = values.getOrNull(4)?.toBooleanStrictOrNull() ?: false,
)

val PlayerFiltersSaver: Saver<PlayerFilters, Any> = listSaver(
    save = { filters -> encodePlayerFilters(filters) },
    restore = { values -> decodePlayerFilters(values) },
)

private inline fun <reified T : Enum<T>> String?.toEnumSet(): Set<T> =
    this
        ?.split(VALUE_SEPARATOR)
        ?.mapNotNull { name -> enumValues<T>().firstOrNull { value -> value.name == name } }
        ?.toSet()
        ?: emptySet()

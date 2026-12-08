package com.guimor.tennisumpire.feature.rules.list

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.guimor.tennisumpire.domain.model.rule.DecidingSetMode
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider

private const val VALUE_SEPARATOR = "|"

/**
 * Stores enum names so the applied filters survive process death. Each attribute holds its
 * selected names joined by `|`, the deciding mode is an enum name (empty when unset), and the
 * favourites toggle is a boolean string. An empty slot means "no restriction". Unknown names are
 * dropped, so a renamed or removed enum value can never crash the restore.
 */
fun encodeRuleFilters(filters: RuleFilters): List<String> = listOf(
    filters.setsQuantityTypes.joinToString(VALUE_SEPARATOR) { value -> value.name },
    filters.setTypes.joinToString(VALUE_SEPARATOR) { value -> value.name },
    filters.setDeciders.joinToString(VALUE_SEPARATOR) { value -> value.name },
    filters.onGameDeuces.joinToString(VALUE_SEPARATOR) { value -> value.name },
    filters.tiebreakDeciders.joinToString(VALUE_SEPARATOR) { value -> value.name },
    filters.decidingSetMode?.name ?: "",
    filters.onlyFavourites.toString(),
)

fun decodeRuleFilters(values: List<String>): RuleFilters = RuleFilters(
    setsQuantityTypes = values.getOrNull(0).toEnumSet<RuleSetsQuantityType>(),
    setTypes = values.getOrNull(1).toEnumSet<RuleSetType>(),
    setDeciders = values.getOrNull(2).toEnumSet<RuleSetDecider>(),
    onGameDeuces = values.getOrNull(3).toEnumSet<RuleOnGameDeuce>(),
    tiebreakDeciders = values.getOrNull(4).toEnumSet<RuleTiebreakDecider>(),
    decidingSetMode = values.getOrNull(5).toEnumOrNull<DecidingSetMode>(),
    onlyFavourites = values.getOrNull(6)?.toBooleanStrictOrNull() ?: false,
)

val RuleFiltersSaver: Saver<RuleFilters, Any> = listSaver(
    save = { filters -> encodeRuleFilters(filters) },
    restore = { values -> decodeRuleFilters(values) },
)

private inline fun <reified T : Enum<T>> String?.toEnumSet(): Set<T> =
    this
        ?.split(VALUE_SEPARATOR)
        ?.mapNotNull { name -> enumValues<T>().firstOrNull { value -> value.name == name } }
        ?.toSet()
        ?: emptySet()

private inline fun <reified T : Enum<T>> String?.toEnumOrNull(): T? =
    this?.let { name -> enumValues<T>().firstOrNull { value -> value.name == name } }

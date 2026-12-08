package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.SetRules
import com.guimor.tennisumpire.domain.model.rule.DecidingSetMode
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.search.SearchText

/**
 * Rules match against their name.
 */
fun Rule.matchesSearch(query: String): Boolean =
    SearchText.matches(query = query, target = name)

/**
 * A rule matches when at least one in-scope set-rules block satisfies every selected attribute.
 * Values within one attribute combine with OR, attributes combine with AND, and an empty
 * attribute selection imposes no restriction. The deciding-set mode gates which blocks are in
 * scope: without it only the normal block is evaluated.
 */
fun Rule.matchesFilters(filters: RuleFilters): Boolean =
    decidingSetAllows(filters.decidingSetMode) &&
            (filters.setsQuantityTypes.isEmpty() || setsQuantityType in filters.setsQuantityTypes) &&
            (!filters.onlyFavourites || favourite) &&
            blocksInScope(filters.decidingSetMode).any { block ->
                block.matchesFilters(filters)
            }

/**
 * The search query and the filters combine with AND.
 */
fun Rule.matchesQueryAndFilters(query: String, filters: RuleFilters): Boolean =
    matchesSearch(query) && matchesFilters(filters)

private fun SetRules.matchesFilters(filters: RuleFilters): Boolean =
    setType.matchesSelection(filters.setTypes) &&
            setDecider.matchesSelection(filters.setDeciders) &&
            onGameDeuce.matchesSelection(filters.onGameDeuces) &&
            tiebreakDecider.matchesSelection(filters.tiebreakDeciders)

/**
 * A missing (null) value never matches a selection; only an empty selection accepts it.
 */
private fun <T> T?.matchesSelection(selected: Set<T>): Boolean =
    selected.isEmpty() || (this != null && this in selected)

private fun Rule.decidingSetAllows(mode: DecidingSetMode?): Boolean = when (mode) {
    null -> true
    DecidingSetMode.SAME -> decidingSetRules == null
    DecidingSetMode.DIFFERENT -> decidingSetRules != null
}

private fun Rule.blocksInScope(mode: DecidingSetMode?): List<SetRules> =
    when (mode) {
        DecidingSetMode.DIFFERENT -> listOfNotNull(setRules, decidingSetRules)
        DecidingSetMode.SAME, null -> listOf(setRules)
    }

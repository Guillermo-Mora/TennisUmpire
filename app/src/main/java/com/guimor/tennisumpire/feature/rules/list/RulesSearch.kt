package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.SetRules
import com.guimor.tennisumpire.domain.model.rule.DecidingSetMode
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.search.SearchText
import kotlin.collections.emptySet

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

private fun Rule.decidingSetAllows(mode: Set<DecidingSetMode>): Boolean =
    when(mode) {
        setOf(DecidingSetMode.DIFFERENT) -> decidingSetRules != null
        setOf(DecidingSetMode.SAME) -> decidingSetRules == null
        emptySet<DecidingSetMode>() -> true
        else -> true
    }

private fun Rule.blocksInScope(mode: Set<DecidingSetMode>): List<SetRules> =
    when (mode) {
        setOf(DecidingSetMode.DIFFERENT) -> listOfNotNull(decidingSetRules)
        setOf(DecidingSetMode.SAME) -> listOfNotNull(setRules)
        setOf(DecidingSetMode.DIFFERENT, DecidingSetMode.SAME) ->
            listOfNotNull(setRules, decidingSetRules)

        emptySet<DecidingSetMode>() -> listOfNotNull(setRules, decidingSetRules)
        else -> listOfNotNull(setRules, decidingSetRules)
    }
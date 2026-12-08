package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.domain.model.rule.RuleFilters

/**
 * What the Rules list should say when it has no items. "Empty store" is only chosen when
 * neither the query nor the filters are active, so a filtered empty list never offers the
 * add-rule action.
 */
enum class RulesEmptyState {
    None,
    EmptyStore,
    NoResults,
}

fun rulesEmptyState(
    itemCount: Int,
    query: String,
    filters: RuleFilters,
): RulesEmptyState = when {
    itemCount > 0 -> RulesEmptyState.None
    query.isNotBlank() -> RulesEmptyState.NoResults
    !filters.isActive -> RulesEmptyState.EmptyStore
    else -> RulesEmptyState.NoResults
}

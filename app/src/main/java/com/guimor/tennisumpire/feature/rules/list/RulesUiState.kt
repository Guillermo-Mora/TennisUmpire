package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.domain.model.rule.RuleFilters

/**
 * Rules are a bounded catalog, so the whole (filtered) list lives inside the single state.
 * The query and the filters are kept so the screen can tell "no rules yet" apart from
 * "no results".
 */
data class RulesUiState(
    val query: String = "",
    val filters: RuleFilters = RuleFilters(),
    val rules: List<Rule> = emptyList(),
)

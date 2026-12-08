package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.Rule

/**
 * Rules are a bounded catalog, so the whole (filtered) list lives inside the single state.
 * The query is kept so the screen can tell "no rules yet" apart from "no results".
 */
data class RulesUiState(
    val query: String = "",
    val rules: List<Rule> = emptyList(),
)

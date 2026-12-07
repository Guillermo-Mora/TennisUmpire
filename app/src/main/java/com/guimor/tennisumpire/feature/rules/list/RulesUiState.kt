package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.Rule

/**
 * Rules are a bounded catalog, so the whole list lives inside the single state.
 */
data class RulesUiState(
    val rules: List<Rule> = emptyList(),
)

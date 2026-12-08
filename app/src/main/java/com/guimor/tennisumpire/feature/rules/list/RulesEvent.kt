package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.domain.model.rule.RuleFilters

sealed interface RulesEvent {
    data class OnToggleFavourite(val ruleUid: Int) : RulesEvent
    data class OnDeleteRule(val ruleUid: Int) : RulesEvent
    data class OnSearchQueryChange(val query: String) : RulesEvent
    data class OnFiltersChange(val filters: RuleFilters) : RulesEvent
    data object OnBackPressed : RulesEvent
}

package com.guimor.tennisumpire.feature.rules.list

sealed interface RulesEvent {
    data class OnToggleFavourite(val ruleUid: Int) : RulesEvent
    data class OnDeleteRule(val ruleUid: Int) : RulesEvent
    data class OnSearchQueryChange(val query: String) : RulesEvent
    data object OnBackPressed : RulesEvent
}

package com.guimor.tennisumpire.feature.rules.list

sealed interface RulesEvent {
    data class OnToggleFavourite(val ruleUid: Int) : RulesEvent
    data class OnDeleteRule(val ruleUid: Int) : RulesEvent
    data object OnBackPressed : RulesEvent
}

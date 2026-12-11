package com.guimor.tennisumpire.feature.rules.details

sealed interface RuleDetailsEvent {
    data object OnToggleFavourite : RuleDetailsEvent
    data object OnDeleteRule : RuleDetailsEvent
    data object OnEditRule : RuleDetailsEvent
    data object OnDuplicateRule : RuleDetailsEvent
    data object OnBackPressed : RuleDetailsEvent
}

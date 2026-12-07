package com.guimor.tennisumpire.feature.rules.details

import com.guimor.tennisumpire.ui.effects.UiEffect

sealed interface RuleDetailsEffect : UiEffect {
    data object NavigateBack : RuleDetailsEffect
    data class NavigateToEditRule(val ruleUid: Int) : RuleDetailsEffect
}

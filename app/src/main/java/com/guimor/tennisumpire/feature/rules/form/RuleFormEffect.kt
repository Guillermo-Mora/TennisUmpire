package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.ui.effects.UiEffect

sealed interface RuleFormEffect : UiEffect {
    data object NavigateBack : RuleFormEffect
}

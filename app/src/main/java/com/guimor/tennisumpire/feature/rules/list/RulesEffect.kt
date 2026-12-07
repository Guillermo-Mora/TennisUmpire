package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.ui.effects.UiEffect

sealed interface RulesEffect : UiEffect {
    data object NavigateBack : RulesEffect
}

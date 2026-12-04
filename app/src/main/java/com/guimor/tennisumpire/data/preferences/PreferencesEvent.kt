package com.guimor.tennisumpire.data.preferences

import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight

sealed interface PreferencesEvent {
    data object OnFinishOnboarding : PreferencesEvent
    data class OnChangeWeightFormat(val weight: Weight) : PreferencesEvent
    data class OnChangeHeightFormat(val height: Height) : PreferencesEvent
    data class OnChangeTheme(val theme: Theme) : PreferencesEvent
    data class OnChangeLanguage(val language: String) : PreferencesEvent
}
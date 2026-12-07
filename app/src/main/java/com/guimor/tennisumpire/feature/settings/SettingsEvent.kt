package com.guimor.tennisumpire.feature.settings

import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight

/**
 * Everything the settings screen can ask the ViewModel to do. The onboarding settings step
 * dispatches [OnFinishOnboarding] through the same event type.
 */
sealed interface SettingsEvent {
    data object OnFinishOnboarding : SettingsEvent
    data class OnChangeWeightFormat(val weight: Weight) : SettingsEvent
    data class OnChangeHeightFormat(val height: Height) : SettingsEvent
    data class OnChangeTheme(val theme: Theme) : SettingsEvent
    data class OnChangeLanguage(val language: String) : SettingsEvent
}

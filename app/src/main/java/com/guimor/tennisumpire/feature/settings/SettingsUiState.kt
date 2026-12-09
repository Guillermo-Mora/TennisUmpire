package com.guimor.tennisumpire.feature.settings

import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.domain.model.preferences.Theme

/**
 * The single presentation state of the settings feature. It always carries loaded preferences,
 * because the app-wide source is loaded before any screen composes.
 */
data class SettingsUiState(
    val preferences: UserPreferences.LoadedUserPreferences =
        UserPreferences.LoadedUserPreferences(),
) {
    val theme: Theme
        get() = preferences.theme
}

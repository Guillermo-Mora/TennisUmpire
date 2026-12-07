package com.guimor.tennisumpire.feature.settings

import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.data.preferences.value
import com.guimor.tennisumpire.domain.model.preferences.Theme

/**
 * The single presentation state of the settings feature. The theme is derived from the
 * loading-aware [preferences] so the app still renders a theme before the first read finishes.
 */
data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences.LoadingUserPreferences,
) {
    val theme: Theme
        get() = preferences.value { it.theme } ?: Theme.SYSTEM
}

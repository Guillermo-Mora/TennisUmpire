package com.guimor.tennisumpire.feature.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.feature.settings.SettingsEvent

@Composable
fun PreferencesForm(
    uiState: UserPreferences.LoadedUserPreferences,
    onEvent: (SettingsEvent) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UserInterfacePreferencesForm(
            uiState = uiState,
            onEvent = onEvent,
        )
        UnitsPreferencesForm(
            uiState = uiState,
            onEvent = onEvent,
        )
    }
}

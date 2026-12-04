package com.guimor.tennisumpire.feature.onboarding.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.data.preferences.PreferencesEvent
import com.guimor.tennisumpire.feature.settings.SettingsViewModel

@Composable
fun OnboardingSettingsRoot(
    onNextPage: () -> Unit,
    preferencesDataStoreViewModel: SettingsViewModel =
        viewModel(factory = SettingsViewModel.Factory)
) {
    val uiState by preferencesDataStoreViewModel.userUserPreferences.collectAsStateWithLifecycle()
    OnboardingSettingsScreen(
        onNextPage = {
            onNextPage()
            preferencesDataStoreViewModel.onEvent(PreferencesEvent.OnFinishOnboarding)
        },
        uiState = uiState,
        viewModel = preferencesDataStoreViewModel,
    )
}
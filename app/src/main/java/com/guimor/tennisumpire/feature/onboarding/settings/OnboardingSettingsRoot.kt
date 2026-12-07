package com.guimor.tennisumpire.feature.onboarding.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guimor.tennisumpire.data.preferences.PreferencesEvent
import com.guimor.tennisumpire.feature.settings.SettingsViewModel

@Composable
fun OnboardingSettingsRoot(
    onNextPage: () -> Unit,
    preferencesDataStoreViewModel: SettingsViewModel =
        hiltViewModel()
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
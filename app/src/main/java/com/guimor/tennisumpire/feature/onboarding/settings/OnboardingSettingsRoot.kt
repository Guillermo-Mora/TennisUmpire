package com.guimor.tennisumpire.feature.onboarding.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guimor.tennisumpire.data.preferences.value
import com.guimor.tennisumpire.feature.settings.SettingsViewModel

@Composable
fun OnboardingSettingsRoot(
    onNavigateToMainScreen: () -> Unit,
    preferencesDataStoreViewModel: SettingsViewModel =
        hiltViewModel()
) {
    val uiState by preferencesDataStoreViewModel.uiState.collectAsStateWithLifecycle()
    val isOnboardingFinished =
        uiState.preferences.value { it.isOnboardingFinished } ?: false
    //Navigation waits for the preferences write so the next start reads the stored value.
    LaunchedEffect(isOnboardingFinished) {
        if (isOnboardingFinished) onNavigateToMainScreen()
    }
    OnboardingSettingsScreen(
        uiState = uiState,
        onEvent = preferencesDataStoreViewModel::onEvent,
    )
}

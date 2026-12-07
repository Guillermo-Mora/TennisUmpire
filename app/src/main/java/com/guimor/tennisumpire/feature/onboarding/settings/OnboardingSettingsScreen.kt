package com.guimor.tennisumpire.feature.onboarding.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.feature.onboarding.components.OnboardingScreenContent
import com.guimor.tennisumpire.feature.settings.SettingsEvent
import com.guimor.tennisumpire.feature.settings.SettingsUiState
import com.guimor.tennisumpire.feature.settings.components.PreferencesForm
import com.guimor.tennisumpire.ui.designsystem.BigSpacer

@Composable
fun OnboardingSettingsScreen(
    uiState: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
) {
    OnboardingScreenContent(
        buttonText = stringResource(R.string.onboarding_ready),
        buttonAction = {
            onEvent(SettingsEvent.OnFinishOnboarding)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.onboarding_preferences_title),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 24.sp
            )
            BigSpacer()
            PreferencesForm(
                uiState = uiState.preferences,
                onEvent = onEvent
            )
        }
    }
}

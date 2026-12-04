package com.guimor.tennisumpire.ui.screen.onboarding.settings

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
import com.guimor.tennisumpire.preferences_data_store.PreferencesDataStore
import com.guimor.tennisumpire.preferences_data_store.PreferencesDataStoreViewModel
import com.guimor.tennisumpire.ui.components.onboarding.OnBoardingScreenContent
import com.guimor.tennisumpire.ui.components.preferences.PreferencesForm
import com.guimor.tennisumpire.ui.components.spacer.BigSpacer

@Composable
fun OnBoardingSettingsScreen(
    onNextPage: () -> Unit,
    uiState: PreferencesDataStore,
    viewModel: PreferencesDataStoreViewModel
) {
    OnBoardingScreenContent(
        buttonText = stringResource(R.string.onboarding_ready),
        buttonAction = {
            onNextPage()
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
                uiState = uiState,
                onEvent = viewModel::onEvent
            )
        }
    }
}

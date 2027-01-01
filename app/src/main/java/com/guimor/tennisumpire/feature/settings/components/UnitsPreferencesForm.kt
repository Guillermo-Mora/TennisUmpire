package com.guimor.tennisumpire.feature.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.feature.settings.SettingsEvent
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.form.SegmentedButtonOption
import com.guimor.tennisumpire.ui.icons.straightenIcon
import com.guimor.tennisumpire.ui.icons.weightIcon

@Composable
fun UnitsPreferencesForm(
    uiState: UserPreferences.LoadedUserPreferences,
    onEvent: (SettingsEvent) -> Unit,
) {
    val heightOptions = Height.entries.map {
        SegmentedButtonOption(
            label = stringResource(it.displayName),
            value = it
        )
    }
    val weightOptions = Weight.entries.map {
        SegmentedButtonOption(
            label = stringResource(it.displayName),
            value = it
        )
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DefaultSpacer()
        FormSingleChoiceSegmentedButtonRow(
            label = stringResource(R.string.player_height),
            icon = straightenIcon,
            selectedOption = uiState.heightFormat,
            options = heightOptions,
            onClick = { onEvent(SettingsEvent.OnChangeHeightFormat(it)) }
        )
        DefaultSpacer()
        FormSingleChoiceSegmentedButtonRow(
            label = stringResource(R.string.player_weight),
            icon = weightIcon,
            selectedOption = uiState.weightFormat,
            options = weightOptions,
            onClick = { onEvent(SettingsEvent.OnChangeWeightFormat(it)) }
        )
    }
}

package com.guimor.tennisumpire.ui.components.preferences

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.AppLanguage
import com.guimor.tennisumpire.domain.SYSTEM_DEFAULT_LANGUAGE
import com.guimor.tennisumpire.domain.getLanguage
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.preferences_data_store.PreferencesDataStore
import com.guimor.tennisumpire.preferences_data_store.PreferencesDataStoreEvent
import com.guimor.tennisumpire.preferences_data_store.value
import com.guimor.tennisumpire.ui.components.form.FormDropDownMenuWithSearch
import com.guimor.tennisumpire.ui.components.form.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.components.spacer.DefaultSpacer
import com.guimor.tennisumpire.ui.icons.dark_modeIcon
import com.guimor.tennisumpire.ui.icons.languageIcon
import com.guimor.tennisumpire.ui.icons.light_modeIcon
import com.guimor.tennisumpire.ui.icons.paletteIcon
import com.guimor.tennisumpire.ui.icons.straightenIcon
import com.guimor.tennisumpire.ui.icons.weightIcon
import com.guimor.tennisumpire.ui.model.SegmentedButtonOption

@Composable
fun PreferencesForm(
    uiState: PreferencesDataStore,
    onEvent: (PreferencesDataStoreEvent) -> Unit,
) {
    val languageOptions = AppLanguage.entries.map {
        SegmentedButtonOption(
            label = stringResource(it.displayName),
            value = it.code
        )
    }
    val themeOptions = listOf(
        SegmentedButtonOption(
            label = stringResource(Theme.SYSTEM.displayName),
            value = Theme.SYSTEM,
        ),
        SegmentedButtonOption(
            label = stringResource(Theme.DARK.displayName),
            value = Theme.DARK,
            icon = dark_modeIcon
        ),
        SegmentedButtonOption(
            label = stringResource(Theme.LIGHT.displayName),
            value = Theme.LIGHT,
            icon = light_modeIcon
        ),
    )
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
        FormDropDownMenuWithSearch(
            labelTitle = stringResource(R.string.settings_language),
            iconTitle = languageIcon,
            value = stringResource(
                AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag()
                    .getLanguage().displayName
            ),
            required = true,
            searchFilter = { searchValue, list ->
                list.filter {
                    it.label?.contains(
                        searchValue.trim(),
                        ignoreCase = true
                    ) == true
                }
            },
            label = stringResource(R.string.settings_language),
            onItemSelected = {
                onEvent(
                    PreferencesDataStoreEvent.OnChangeLanguage(
                        it?.value ?: SYSTEM_DEFAULT_LANGUAGE
                    )
                )
            },
            options = languageOptions,
            getItemValue = { it.value },
        ) { option, _ ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(
                        text = option.label ?: "",
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        DefaultSpacer()
        FormSingleChoiceSegmentedButtonRow(
            label = stringResource(R.string.settings_theme),
            icon = paletteIcon,
            selectedOption = uiState.value { it.theme },
            options = themeOptions,
            onClick = { onEvent(PreferencesDataStoreEvent.OnChangeTheme(it)) }
        )
        DefaultSpacer()
        FormSingleChoiceSegmentedButtonRow(
            label = stringResource(R.string.player_height),
            icon = straightenIcon,
            selectedOption = uiState.value { it.heightFormat },
            options = heightOptions,
            onClick = { onEvent(PreferencesDataStoreEvent.OnChangeHeightFormat(it)) }
        )
        DefaultSpacer()
        FormSingleChoiceSegmentedButtonRow(
            label = stringResource(R.string.player_weight),
            icon = weightIcon,
            selectedOption = uiState.value { it.weightFormat },
            options = weightOptions,
            onClick = { onEvent(PreferencesDataStoreEvent.OnChangeWeightFormat(it)) }
        )
    }
}

package com.guimor.tennisumpire.feature.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.data.preferences.loadedOrDefault
import com.guimor.tennisumpire.domain.SYSTEM_DEFAULT_LANGUAGE
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    //private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> =
        userPreferencesRepository.preferences
            .map { preferences -> SettingsUiState(preferences = preferences.loadedOrDefault()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = SettingsUiState(
                    preferences = userPreferencesRepository.preferences.value.loadedOrDefault()
                )
            )

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OnChangeHeightFormat -> changeHeightFormat(
                height = event.height
            )

            is SettingsEvent.OnChangeTheme -> changeTheme(
                theme = event.theme
            )

            is SettingsEvent.OnChangeWeightFormat -> changeWeightFormat(
                weight = event.weight
            )

            SettingsEvent.OnFinishOnboarding -> finishOnboarding()
            is SettingsEvent.OnChangeLanguage -> changeLanguage(language = event.language)
        }
    }

    /**
     * One-shot read for callers that cannot observe the shared flow. The value comes from the
     * app-scoped state, not a new storage read.
     */
    suspend fun getUserSettingsValue(): UserPreferences.LoadedUserPreferences {
        return userPreferencesRepository.getUserSettingsValue()
    }

    private fun changeLanguage(language: String) {
        val selectedLanguage =
            if (language == SYSTEM_DEFAULT_LANGUAGE) null
            else language
        AppCompatDelegate
            .setApplicationLocales(LocaleListCompat.forLanguageTags(selectedLanguage))
    }

    private fun finishOnboarding() {
        viewModelScope.launch {
            userPreferencesRepository.finishOnboarding()
        }
    }

    private fun changeWeightFormat(weight: Weight) {
        viewModelScope.launch {
            userPreferencesRepository.changeWeightFormat(weight)
        }
    }

    private fun changeHeightFormat(height: Height) {
        viewModelScope.launch {
            userPreferencesRepository.changeHeightFormat(height)
        }
    }

    private fun changeTheme(theme: Theme) {
        viewModelScope.launch {
            userPreferencesRepository.changeTheme(theme)
        }
    }
}

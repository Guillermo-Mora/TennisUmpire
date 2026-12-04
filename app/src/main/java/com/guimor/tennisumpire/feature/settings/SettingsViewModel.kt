package com.guimor.tennisumpire.feature.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.data.preferences.PreferencesEvent
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.di.MyApplication
import com.guimor.tennisumpire.domain.SYSTEM_DEFAULT_LANGUAGE
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    //private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    val userUserPreferences: StateFlow<UserPreferences> =
        userPreferencesRepository.userUserPreferencesFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = UserPreferences.LoadingUserPreferences
            )

    val theme: StateFlow<Theme> =
        userPreferencesRepository.themeFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Theme.SYSTEM
            )

    fun onEvent(event: PreferencesEvent) {
        when (event) {
            is PreferencesEvent.OnChangeHeightFormat -> changeHeightFormat(
                height = event.height
            )

            is PreferencesEvent.OnChangeTheme -> changeTheme(
                theme = event.theme
            )

            is PreferencesEvent.OnChangeWeightFormat -> changeWeightFormat(
                weight = event.weight
            )

            PreferencesEvent.OnFinishOnboarding -> finishOnboarding()
            is PreferencesEvent.OnChangeLanguage -> changeLanguage(language = event.language)
        }
    }

    suspend fun getUserSettingsValue(): UserPreferences.LoadedUserPreferences {
        return userPreferencesRepository.getUserSettingsValue()
    }

    fun changeLanguage(language: String) {
        val selectedLanguage =
            if (language == SYSTEM_DEFAULT_LANGUAGE) null
            else language
        AppCompatDelegate
            .setApplicationLocales(LocaleListCompat.forLanguageTags(selectedLanguage))
    }

    fun finishOnboarding() {
        viewModelScope.launch {
            userPreferencesRepository.finishOnboarding()
        }
    }

    fun changeWeightFormat(weight: Weight) {
        viewModelScope.launch {
            userPreferencesRepository.changeWeightFormat(weight)
        }
    }

    fun changeHeightFormat(height: Height) {
        viewModelScope.launch {
            userPreferencesRepository.changeHeightFormat(height)
        }
    }

    fun changeTheme(theme: Theme) {
        viewModelScope.launch {
            userPreferencesRepository.changeTheme(theme)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                //Used for saving viewModel properties and then get them again when
                //the viewmodel is instantiated in another place
                //val savedStateHandle = createSavedStateHandle()
                val userPreferencesRepository = MyApplication.appModule.userPreferencesRepository
                SettingsViewModel(
                    userPreferencesRepository = userPreferencesRepository,
                    //savedStateHandle = savedStateHandle
                )
            }
        }
    }
}
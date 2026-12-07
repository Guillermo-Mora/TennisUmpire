package com.guimor.tennisumpire.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    val userUserPreferencesFlow: Flow<UserPreferences> =
        dataStore.data.map {
            UserPreferences.LoadedUserPreferences(
                isOnboardingFinished = it[PreferencesDataStoreKeys.IS_ONBOARDING_FINISHED] ?: false,
                heightFormat = it[PreferencesDataStoreKeys.HEIGHT_FORMAT].toHeightFormat(),
                weightFormat = it[PreferencesDataStoreKeys.WEIGHT_FORMAT].toEnum(Weight.KILOGRAMS),
                theme = it[PreferencesDataStoreKeys.THEME].toEnum(Theme.SYSTEM)
            )
        }

    suspend fun getUserSettingsValue(): UserPreferences.LoadedUserPreferences {
        val settings = dataStore.data.first()
        return UserPreferences.LoadedUserPreferences(
            isOnboardingFinished = settings[PreferencesDataStoreKeys.IS_ONBOARDING_FINISHED]
                ?: false,
            heightFormat = settings[PreferencesDataStoreKeys.HEIGHT_FORMAT].toHeightFormat(),
            weightFormat = settings[PreferencesDataStoreKeys.WEIGHT_FORMAT].toEnum(Weight.KILOGRAMS),
            theme = settings[PreferencesDataStoreKeys.THEME].toEnum(Theme.SYSTEM)
        )
    }

    suspend fun finishOnboarding() {
        dataStore.edit {
            it[PreferencesDataStoreKeys.IS_ONBOARDING_FINISHED] = true
        }
    }

    suspend fun changeWeightFormat(weight: Weight) {
        dataStore.edit {
            it[PreferencesDataStoreKeys.WEIGHT_FORMAT] = weight.name
        }
    }

    suspend fun changeHeightFormat(height: Height) {
        dataStore.edit {
            it[PreferencesDataStoreKeys.HEIGHT_FORMAT] = height.name
        }
    }

    suspend fun changeTheme(theme: Theme) {
        dataStore.edit {
            it[PreferencesDataStoreKeys.THEME] = theme.name
        }
    }

    suspend fun areDefaultRulesSeeded(): Boolean =
        dataStore.data.first()[PreferencesDataStoreKeys.DEFAULT_RULES_SEEDED] ?: false

    suspend fun markDefaultRulesSeeded() {
        dataStore.edit {
            it[PreferencesDataStoreKeys.DEFAULT_RULES_SEEDED] = true
        }
    }

    /**
     * Older versions stored `CENTIMETERS` and `INCHES`. They keep the user's choice by mapping
     * to the current formats. Unknown values fall back to the default format.
     */
    private fun String?.toHeightFormat(): Height = when (this) {
        Height.METERS.name, LEGACY_HEIGHT_CENTIMETERS -> Height.METERS
        Height.FEET.name, LEGACY_HEIGHT_INCHES -> Height.FEET
        else -> Height.METERS
    }

    private inline fun <reified T : Enum<T>> String?.toEnum(
        defaultValue: T
    ): T = this?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: defaultValue

    private companion object {
        const val LEGACY_HEIGHT_CENTIMETERS = "CENTIMETERS"
        const val LEGACY_HEIGHT_INCHES = "INCHES"
    }
}

package com.guimor.tennisumpire.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Single source of user preferences for the whole app.
 *
 * [preferences] is collected eagerly in the application scope, so every screen observes the same
 * [StateFlow] and the stored value already exists before the first screen composes. A failed read
 * falls back to the defaults instead of leaving the app waiting on the storage.
 */
class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    appScope: CoroutineScope,
) {
    val preferences: StateFlow<UserPreferences> =
        dataStore.data
            .map { it.toUserPreferences() }
            .catch { emit(UserPreferences.LoadedUserPreferences()) }
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = UserPreferences.LoadingUserPreferences,
            )

    suspend fun getUserSettingsValue(): UserPreferences.LoadedUserPreferences =
        preferences
            .filterIsInstance<UserPreferences.LoadedUserPreferences>()
            .first()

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

    private fun Preferences.toUserPreferences(): UserPreferences.LoadedUserPreferences =
        UserPreferences.LoadedUserPreferences(
            isOnboardingFinished = this[PreferencesDataStoreKeys.IS_ONBOARDING_FINISHED] ?: false,
            heightFormat = this[PreferencesDataStoreKeys.HEIGHT_FORMAT].toHeightFormat(),
            weightFormat = this[PreferencesDataStoreKeys.WEIGHT_FORMAT].toEnum(Weight.KILOGRAMS),
            theme = this[PreferencesDataStoreKeys.THEME].toEnum(Theme.SYSTEM),
        )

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

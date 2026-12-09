package com.guimor.tennisumpire.data.preferences

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.testing.fakes.FakePreferencesDataStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserPreferencesRepositoryTest {
    private fun TestScope.repositoryWith(storedHeight: String?): UserPreferencesRepository {
        val preferences = storedHeight?.let {
            preferencesOf(PreferencesDataStoreKeys.HEIGHT_FORMAT to it)
        } ?: emptyPreferences()
        return UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(preferences),
            appScope = backgroundScope,
        )
    }

    @Test
    fun `legacy centimeters height maps to meters`() = runTest {
        val repository = repositoryWith("CENTIMETERS")

        assertEquals(Height.METERS, repository.getUserSettingsValue().heightFormat)
        assertEquals(
            Height.METERS,
            (repository.preferences.value as UserPreferences.LoadedUserPreferences)
                .heightFormat
        )
    }

    @Test
    fun `legacy inches height maps to feet`() = runTest {
        val repository = repositoryWith("INCHES")

        assertEquals(Height.FEET, repository.getUserSettingsValue().heightFormat)
        assertEquals(
            Height.FEET,
            (repository.preferences.value as UserPreferences.LoadedUserPreferences)
                .heightFormat
        )
    }

    @Test
    fun `current height names are read directly`() = runTest {
        assertEquals(Height.METERS, repositoryWith("METERS").getUserSettingsValue().heightFormat)
        assertEquals(Height.FEET, repositoryWith("FEET").getUserSettingsValue().heightFormat)
    }

    @Test
    fun `unknown or missing height values fall back to meters`() = runTest {
        assertEquals(Height.METERS, repositoryWith("LIGHT_YEARS").getUserSettingsValue().heightFormat)
        assertEquals(Height.METERS, repositoryWith(null).getUserSettingsValue().heightFormat)
    }

    @Test
    fun `unknown preferences keep their defaults`() = runTest {
        val repository = UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(
                preferencesOf(
                    PreferencesDataStoreKeys.HEIGHT_FORMAT to "CENTIMETERS",
                    PreferencesDataStoreKeys.WEIGHT_FORMAT to "STONES",
                    PreferencesDataStoreKeys.THEME to "SEPIA",
                )
            ),
            appScope = backgroundScope,
        )

        val preferences = repository.getUserSettingsValue()

        assertEquals(Height.METERS, preferences.heightFormat)
        assertEquals(Weight.KILOGRAMS, preferences.weightFormat)
        assertEquals(Theme.SYSTEM, preferences.theme)
        assertEquals(false, preferences.isOnboardingFinished)
    }

    @Test
    fun `the shared state emits the stored value without a screen collecting`() = runTest {
        val repository = repositoryWith("FEET")

        runCurrent()

        val preferences = repository.preferences.value
        assertEquals(
            Height.FEET,
            (preferences as UserPreferences.LoadedUserPreferences).heightFormat
        )
    }

    @Test
    fun `default rules are not marked as seeded before an insert`() = runTest {
        val repository = UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(),
            appScope = backgroundScope,
        )

        assertEquals(false, repository.areDefaultRulesSeeded())
    }

    @Test
    fun `marking default rules as seeded persists the flag`() = runTest {
        val repository = UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(),
            appScope = backgroundScope,
        )

        repository.markDefaultRulesSeeded()

        assertEquals(true, repository.areDefaultRulesSeeded())
    }
}

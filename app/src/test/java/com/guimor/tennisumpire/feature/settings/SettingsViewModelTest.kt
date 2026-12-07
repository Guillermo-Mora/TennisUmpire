package com.guimor.tennisumpire.feature.settings

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import com.guimor.tennisumpire.data.preferences.PreferencesDataStoreKeys
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.data.preferences.value
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.testing.fakes.FakePreferencesDataStore
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun preferencesRepository(
        preferences: Preferences = emptyPreferences(),
    ) = UserPreferencesRepository(FakePreferencesDataStore(preferences))

    private fun createViewModel(
        preferences: Preferences = emptyPreferences(),
    ) = SettingsViewModel(preferencesRepository(preferences))

    @Test
    fun `initial state is loading with the system theme`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            assertEquals(UserPreferences.LoadingUserPreferences, viewModel.uiState.value.preferences)
            assertEquals(Theme.SYSTEM, viewModel.uiState.value.theme)
        }

    @Test
    fun `stored preferences populate the single state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel(
                preferencesOf(
                    PreferencesDataStoreKeys.HEIGHT_FORMAT to Height.FEET.name,
                    PreferencesDataStoreKeys.WEIGHT_FORMAT to Weight.POUNDS.name,
                    PreferencesDataStoreKeys.THEME to Theme.DARK.name,
                )
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            val preferences = viewModel.uiState.value.preferences
            assertEquals(Height.FEET, preferences.value { it.heightFormat })
            assertEquals(Weight.POUNDS, preferences.value { it.weightFormat })
            assertEquals(Theme.DARK, viewModel.uiState.value.theme)
        }

    @Test
    fun `theme change persists and updates the derived theme`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(SettingsEvent.OnChangeTheme(Theme.LIGHT))
            advanceUntilIdle()

            assertEquals(Theme.LIGHT, viewModel.uiState.value.theme)
            assertEquals(Theme.LIGHT, viewModel.getUserSettingsValue().theme)
        }

    @Test
    fun `height format change persists and updates the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(SettingsEvent.OnChangeHeightFormat(Height.FEET))
            advanceUntilIdle()

            assertEquals(
                Height.FEET,
                viewModel.uiState.value.preferences.value { it.heightFormat }
            )
            assertEquals(Height.FEET, viewModel.getUserSettingsValue().heightFormat)
        }

    @Test
    fun `weight format change persists and updates the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(SettingsEvent.OnChangeWeightFormat(Weight.POUNDS))
            advanceUntilIdle()

            assertEquals(
                Weight.POUNDS,
                viewModel.uiState.value.preferences.value { it.weightFormat }
            )
            assertEquals(Weight.POUNDS, viewModel.getUserSettingsValue().weightFormat)
        }

    @Test
    fun `finishing onboarding persists the completion`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(SettingsEvent.OnFinishOnboarding)
            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value.preferences.value { it.isOnboardingFinished } ?: false
            )
            assertTrue(viewModel.getUserSettingsValue().isOnboardingFinished)
        }
}

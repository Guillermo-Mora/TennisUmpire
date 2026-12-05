package com.guimor.tennisumpire.feature.players.profile

import androidx.datastore.preferences.core.preferencesOf
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.preferences.PreferencesDataStoreKeys
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.fakes.FakePreferencesDataStore
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.UiMessageManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class PlayerProfileViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun preferencesRepository(
        heightFormat: Height = Height.METERS,
        weightFormat: Weight = Weight.KILOGRAMS,
    ) = UserPreferencesRepository(
        FakePreferencesDataStore(
            preferencesOf(
                PreferencesDataStoreKeys.HEIGHT_FORMAT to heightFormat.name,
                PreferencesDataStoreKeys.WEIGHT_FORMAT to weightFormat.name,
            )
        )
    )

    private fun createViewModel(
        repository: FakePlayerRepository,
        preferencesRepository: UserPreferencesRepository,
        playerUid: Int,
    ) = PlayerProfileViewModel(
        playerRepository = repository,
        uiMessageManager = UiMessageManager(),
        userPreferencesRepository = preferencesRepository,
        playerUid = playerUid,
    )

    @Test
    fun `state combines the player with the configured formats`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(3).build()
            val viewModel = createViewModel(
                repository = FakePlayerRepository(players = listOf(player)),
                preferencesRepository = preferencesRepository(
                    heightFormat = Height.FEET,
                    weightFormat = Weight.POUNDS,
                ),
                playerUid = player.uid,
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            val state = viewModel.uiState.value
            assertEquals(player, state.player)
            assertEquals(Height.FEET, state.heightFormat)
            assertEquals(Weight.POUNDS, state.weightFormat)
        }

    @Test
    fun `preference change updates formats without saving the player`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(3).build()
            val repository = FakePlayerRepository(players = listOf(player))
            val preferencesRepository = preferencesRepository()
            val viewModel = createViewModel(
                repository = repository,
                preferencesRepository = preferencesRepository,
                playerUid = player.uid,
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            assertEquals(Height.METERS, viewModel.uiState.value.heightFormat)
            assertEquals(Weight.KILOGRAMS, viewModel.uiState.value.weightFormat)

            preferencesRepository.changeHeightFormat(Height.FEET)
            preferencesRepository.changeWeightFormat(Weight.POUNDS)
            advanceUntilIdle()
            runCurrent()

            assertEquals(Height.FEET, viewModel.uiState.value.heightFormat)
            assertEquals(Weight.POUNDS, viewModel.uiState.value.weightFormat)
            assertEquals(listOf(player), repository.players)
        }
}

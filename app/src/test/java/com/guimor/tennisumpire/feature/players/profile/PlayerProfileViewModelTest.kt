package com.guimor.tennisumpire.feature.players.profile

import androidx.datastore.preferences.core.preferencesOf
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.preferences.PreferencesDataStoreKeys
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.fakes.FakePreferencesDataStore
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.UiMessageAction
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class PlayerProfileViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun TestScope.preferencesRepository(
        heightFormat: Height = Height.METERS,
        weightFormat: Weight = Weight.KILOGRAMS,
    ) = UserPreferencesRepository(
        dataStore = FakePreferencesDataStore(
            preferencesOf(
                PreferencesDataStoreKeys.HEIGHT_FORMAT to heightFormat.name,
                PreferencesDataStoreKeys.WEIGHT_FORMAT to weightFormat.name,
            )
        ),
        appScope = backgroundScope,
    )

    private fun TestScope.createViewModel(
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

    @Test
    fun `toggle favourite updates the player inside the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(3).withFavourite(false).build()
            val viewModel = createViewModel(
                repository = FakePlayerRepository(players = listOf(player)),
                preferencesRepository = preferencesRepository(),
                playerUid = player.uid,
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(PlayerProfileEvent.OnToggleFavourite)
            advanceUntilIdle()

            assertEquals(true, viewModel.uiState.value.player?.favourite)
        }

    @Test
    fun `delete success emits a message and the navigate back effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(3).build()
            val repository = FakePlayerRepository(players = listOf(player))
            val messageManager = UiMessageManager()
            val viewModel = PlayerProfileViewModel(
                playerRepository = repository,
                uiMessageManager = messageManager,
                userPreferencesRepository = preferencesRepository(),
                playerUid = player.uid,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(PlayerProfileEvent.OnDeletePlayer)
            advanceUntilIdle()
            runCurrent()

            val message = messages.messages.single()
            assertEquals(UiMessageType.SUCCESS, message.type)
            assertEquals(UiMessageAction.UndoDelete(EntityType.PLAYER, player.uid), message.action)
            assertEquals(listOf(PlayerProfileEffect.NavigateBack), effects.effects)
            assertEquals(emptyList<Any>(), repository.players)
            assertTrue(repository.allPlayers.single().isDeleted)
        }

    @Test
    fun `delete failure emits an error and no navigation`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(3).build()
            val repository = FakePlayerRepository(players = listOf(player))
            repository.failNextDelete()
            val messageManager = UiMessageManager()
            val viewModel = PlayerProfileViewModel(
                playerRepository = repository,
                uiMessageManager = messageManager,
                userPreferencesRepository = preferencesRepository(),
                playerUid = player.uid,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(PlayerProfileEvent.OnDeletePlayer)
            advanceUntilIdle()
            runCurrent()

            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(emptyList<PlayerProfileEffect>(), effects.effects)
            assertEquals(listOf(player), repository.players)
        }

    @Test
    fun `edit event emits the navigate to edit effect with the player id`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(3).build()
            val viewModel = createViewModel(
                repository = FakePlayerRepository(players = listOf(player)),
                preferencesRepository = preferencesRepository(),
                playerUid = player.uid,
            )
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerProfileEvent.OnEditPlayer)
            runCurrent()

            assertEquals(
                listOf(PlayerProfileEffect.NavigateToEditPlayer(playerUid = player.uid)),
                effects.effects
            )
        }

    @Test
    fun `duplicate event emits the navigate to duplicate effect with the player id`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(3).build()
            val viewModel = createViewModel(
                repository = FakePlayerRepository(players = listOf(player)),
                preferencesRepository = preferencesRepository(),
                playerUid = player.uid,
            )
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerProfileEvent.OnDuplicatePlayer)
            runCurrent()

            assertEquals(
                listOf(PlayerProfileEffect.NavigateToDuplicatePlayer(playerUid = player.uid)),
                effects.effects
            )
        }
}

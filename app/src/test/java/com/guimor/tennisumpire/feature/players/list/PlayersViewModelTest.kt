package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayersViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val uiMessageManager = UiMessageManager()

    private fun createViewModel(repository: FakePlayerRepository) = PlayersViewModel(
        playerRepository = repository,
        uiMessageManager = uiMessageManager,
    )

    @Test
    fun `favourite event toggles the player in the repository`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(4).withFavourite(false).build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(repository)

            viewModel.onEvent(PlayersEvent.OnToggleFavourite(player.uid))
            advanceUntilIdle()

            assertTrue(repository.players.single().favourite)
        }

    @Test
    fun `delete success publishes a success message and removes the player`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(4).withFirstName("Ana").withLastName("Ruiz").build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(repository)
            val messages = UiMessageRecorder(uiMessageManager, backgroundScope)

            viewModel.onEvent(PlayersEvent.OnDeletePlayer(player.uid))
            advanceUntilIdle()
            runCurrent()

            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertTrue(repository.players.isEmpty())
        }

    @Test
    fun `delete failure publishes an error message and keeps the player`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(4).withFirstName("Ana").withLastName("Ruiz").build()
            val repository = FakePlayerRepository(players = listOf(player))
            repository.failNextDelete(OperationError.NotFound)
            val viewModel = createViewModel(repository)
            val messages = UiMessageRecorder(uiMessageManager, backgroundScope)

            viewModel.onEvent(PlayersEvent.OnDeletePlayer(player.uid))
            advanceUntilIdle()
            runCurrent()

            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(listOf(player), repository.players)
        }

    @Test
    fun `back press emits the navigate back effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel(FakePlayerRepository())
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayersEvent.OnBackPressed)
            runCurrent()

            assertEquals(listOf(PlayersEffect.NavigateBack), effects.effects)
        }
}

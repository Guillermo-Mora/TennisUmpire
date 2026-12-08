package com.guimor.tennisumpire.feature.players.list

import androidx.paging.PagingSource
import androidx.paging.testing.asSnapshot
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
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

    private fun createViewModel(repository: PlayerRepository) = PlayersViewModel(
        playerRepository = repository,
        uiMessageManager = uiMessageManager,
    )

    private fun player(uid: Int, firstName: String, lastName: String) =
        PlayerBuilder()
            .withUid(uid)
            .withFirstName(firstName)
            .withLastName(lastName)
            .build()

    @Test
    fun `initial state is blank and the paged data is unfiltered`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val players = listOf(
                player(1, "Nina", "Larsson"),
                player(2, "Nina", "Ruiz"),
            )
            val viewModel = createViewModel(FakePlayerRepository(players = players))
            backgroundScope.launch { viewModel.uiState.collect {} }
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            assertEquals(PlayersUiState(query = ""), viewModel.uiState.value)
            assertEquals(players, viewModel.players.asSnapshot())
        }

    @Test
    fun `search query updates the state immediately and filters the paged data`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val ninaLarsson = player(1, "Nina", "Larsson")
            val ninaRuiz = player(2, "Nina", "Ruiz")
            val viewModel = createViewModel(
                FakePlayerRepository(players = listOf(ninaLarsson, ninaRuiz))
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnSearchQueryChange("nina lar"))
            runCurrent()

            assertEquals("nina lar", viewModel.uiState.value.query)

            advanceTimeBy(300)
            runCurrent()

            assertEquals(listOf(ninaLarsson), viewModel.players.asSnapshot())
        }

    @Test
    fun `only the latest of several rapid queries reaches the pager`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = RecordingPlayerRepository(FakePlayerRepository())
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()
            assertEquals(1, repository.requests)

            viewModel.onEvent(PlayersEvent.OnSearchQueryChange("n"))
            advanceTimeBy(100)
            viewModel.onEvent(PlayersEvent.OnSearchQueryChange("ni"))
            advanceTimeBy(100)
            viewModel.onEvent(PlayersEvent.OnSearchQueryChange("nin"))
            advanceTimeBy(299)
            runCurrent()
            assertEquals(1, repository.requests)

            advanceTimeBy(2)
            runCurrent()
            assertEquals(2, repository.requests)
        }

    @Test
    fun `clearing the query restores the unfiltered stream`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val players = listOf(
                player(1, "Nina", "Larsson"),
                player(2, "Nina", "Ruiz"),
            )
            val viewModel = createViewModel(FakePlayerRepository(players = players))
            backgroundScope.launch { viewModel.uiState.collect {} }
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnSearchQueryChange("larsson"))
            advanceTimeBy(300)
            runCurrent()
            assertEquals(listOf(players.first()), viewModel.players.asSnapshot())

            viewModel.onEvent(PlayersEvent.OnSearchQueryChange(""))
            runCurrent()

            assertEquals(players, viewModel.players.asSnapshot())
        }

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

    private class RecordingPlayerRepository(
        private val delegate: FakePlayerRepository,
    ) : PlayerRepository by delegate {
        var requests: Int = 0
            private set

        override fun getAllPlayers(): PagingSource<Int, Player> {
            requests++
            return delegate.getAllPlayers()
        }
    }
}

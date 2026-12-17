package com.guimor.tennisumpire.feature.players.list

import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.testing.asSnapshot
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.UiMessageAction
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

    private fun playerWithAttributes(
        uid: Int,
        firstName: String = "Player",
        lastName: String = "Number $uid",
        country: Country? = Country.COLOMBIA,
        gender: PlayerGender? = PlayerGender.FEMALE,
        dominantHand: PlayerDominantHand? = PlayerDominantHand.RIGHT,
        backhand: PlayerBackhand? = PlayerBackhand.TWO_HANDED,
        favourite: Boolean = false,
    ) = PlayerBuilder()
        .withUid(uid)
        .withFirstName(firstName)
        .withLastName(lastName)
        .withCountry(country)
        .withGender(gender)
        .withDominantHand(dominantHand)
        .withBackhand(backhand)
        .withFavourite(favourite)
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

            assertEquals(PlayersUiState(query = "", filters = PlayerFilters()), viewModel.uiState.value)
            assertEquals(players, viewModel.players.asSnapshot())
        }

    @Test
    fun `filters event updates the state immediately`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel(FakePlayerRepository())
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            val filters = PlayerFilters(countries = setOf(Country.COLOMBIA))
            viewModel.onEvent(PlayersEvent.OnFiltersChange(filters))
            runCurrent()

            assertEquals(filters, viewModel.uiState.value.filters)
        }

    @Test
    fun `applying a filter does not wait for the query debounce`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val colombia = playerWithAttributes(uid = 1, country = Country.COLOMBIA)
            val spain = playerWithAttributes(uid = 2, country = Country.SPAIN)
            val viewModel = createViewModel(
                FakePlayerRepository(players = listOf(colombia, spain))
            )
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnFiltersChange(PlayerFilters(countries = setOf(Country.COLOMBIA))))
            runCurrent()

            assertEquals(listOf(colombia), viewModel.players.asSnapshot())
        }

    @Test
    fun `gender filter narrows the paged data`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val woman = playerWithAttributes(uid = 1, gender = PlayerGender.FEMALE)
            val man = playerWithAttributes(uid = 2, gender = PlayerGender.MALE)
            val viewModel = createViewModel(FakePlayerRepository(players = listOf(woman, man)))
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnFiltersChange(PlayerFilters(genders = setOf(PlayerGender.MALE))))
            runCurrent()

            assertEquals(listOf(man), viewModel.players.asSnapshot())
        }

    @Test
    fun `dominant hand filter narrows the paged data`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val leftHanded = playerWithAttributes(uid = 1, dominantHand = PlayerDominantHand.LEFT)
            val rightHanded = playerWithAttributes(uid = 2, dominantHand = PlayerDominantHand.RIGHT)
            val viewModel = createViewModel(
                FakePlayerRepository(players = listOf(leftHanded, rightHanded))
            )
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(
                PlayersEvent.OnFiltersChange(
                    PlayerFilters(dominantHands = setOf(PlayerDominantHand.LEFT))
                )
            )
            runCurrent()

            assertEquals(listOf(leftHanded), viewModel.players.asSnapshot())
        }

    @Test
    fun `backhand filter narrows the paged data`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val oneHanded = playerWithAttributes(uid = 1, backhand = PlayerBackhand.ONE_HANDED)
            val twoHanded = playerWithAttributes(uid = 2, backhand = PlayerBackhand.TWO_HANDED)
            val viewModel = createViewModel(
                FakePlayerRepository(players = listOf(oneHanded, twoHanded))
            )
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(
                PlayersEvent.OnFiltersChange(
                    PlayerFilters(backhands = setOf(PlayerBackhand.ONE_HANDED))
                )
            )
            runCurrent()

            assertEquals(listOf(oneHanded), viewModel.players.asSnapshot())
        }

    @Test
    fun `favourites only narrows the paged data`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val favourite = playerWithAttributes(uid = 1, favourite = true)
            val notFavourite = playerWithAttributes(uid = 2, favourite = false)
            val viewModel = createViewModel(
                FakePlayerRepository(players = listOf(favourite, notFavourite))
            )
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnFiltersChange(PlayerFilters(onlyFavourites = true)))
            runCurrent()

            assertEquals(listOf(favourite), viewModel.players.asSnapshot())
        }

    @Test
    fun `query and filters both restrict the paged data`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val ninaColombia = playerWithAttributes(
                uid = 1,
                firstName = "Nina",
                country = Country.COLOMBIA,
            )
            val ninaSpain = playerWithAttributes(
                uid = 2,
                firstName = "Nina",
                country = Country.SPAIN,
            )
            val anaColombia = playerWithAttributes(
                uid = 3,
                firstName = "Ana",
                country = Country.COLOMBIA,
            )
            val viewModel = createViewModel(
                FakePlayerRepository(players = listOf(ninaColombia, ninaSpain, anaColombia))
            )
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnFiltersChange(PlayerFilters(countries = setOf(Country.COLOMBIA))))
            viewModel.onEvent(PlayersEvent.OnSearchQueryChange("nina"))
            advanceTimeBy(300)
            runCurrent()

            assertEquals(listOf(ninaColombia), viewModel.players.asSnapshot())
        }

    @Test
    fun `clearing the query keeps the filters applied`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val ninaColombia = playerWithAttributes(
                uid = 1,
                firstName = "Nina",
                country = Country.COLOMBIA,
            )
            val anaColombia = playerWithAttributes(
                uid = 2,
                firstName = "Ana",
                country = Country.COLOMBIA,
            )
            val ninaSpain = playerWithAttributes(
                uid = 3,
                firstName = "Nina",
                country = Country.SPAIN,
            )
            val filters = PlayerFilters(countries = setOf(Country.COLOMBIA))
            val viewModel = createViewModel(
                FakePlayerRepository(players = listOf(ninaColombia, anaColombia, ninaSpain))
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnFiltersChange(filters))
            viewModel.onEvent(PlayersEvent.OnSearchQueryChange("nina"))
            advanceTimeBy(300)
            runCurrent()
            assertEquals(listOf(ninaColombia), viewModel.players.asSnapshot())

            viewModel.onEvent(PlayersEvent.OnSearchQueryChange(""))
            runCurrent()

            assertEquals(filters, viewModel.uiState.value.filters)
            assertEquals(listOf(ninaColombia, anaColombia), viewModel.players.asSnapshot())
        }

    @Test
    fun `applying empty filters restores the full paged stream`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val colombia = playerWithAttributes(uid = 1, country = Country.COLOMBIA)
            val spain = playerWithAttributes(uid = 2, country = Country.SPAIN)
            val players = listOf(colombia, spain)
            val viewModel = createViewModel(FakePlayerRepository(players = players))
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnFiltersChange(PlayerFilters(countries = setOf(Country.COLOMBIA))))
            runCurrent()
            assertEquals(listOf(colombia), viewModel.players.asSnapshot())

            viewModel.onEvent(PlayersEvent.OnFiltersChange(PlayerFilters()))
            runCurrent()

            assertEquals(players, viewModel.players.asSnapshot())
        }

    @Test
    fun `a match beyond the first page appears after scrolling`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val players = (1..200).map { uid ->
                playerWithAttributes(
                    uid = uid,
                    country = if (uid == 180) Country.COLOMBIA else Country.SPAIN,
                )
            }
            val matchingPlayer = players[179]
            val viewModel = createViewModel(PagingPlayerRepository(players))
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(PlayersEvent.OnFiltersChange(PlayerFilters(countries = setOf(Country.COLOMBIA))))
            runCurrent()

            val snapshot = viewModel.players.asSnapshot {
                appendScrollWhile { true }
            }

            assertEquals(listOf(matchingPlayer), snapshot)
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

            val message = messages.messages.single()
            assertEquals(UiMessageType.SUCCESS, message.type)
            assertEquals(UiMessageAction.UndoDelete(EntityType.PLAYER, player.uid), message.action)
            assertTrue(repository.players.isEmpty())
            assertTrue(repository.allPlayers.single().isDeleted)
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

    /**
     * The shared fake returns the whole collection in one page. This test repository honours the
     * requested page size so the paging scenario can load a match from a later page.
     */
    private class PagingPlayerRepository(
        private val players: List<Player>,
    ) : PlayerRepository by FakePlayerRepository(players) {
        override fun getAllPlayers(): PagingSource<Int, Player> =
            object : PagingSource<Int, Player>() {
                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Player> {
                    val page = params.key ?: 1
                    val from = (page - 1) * params.loadSize
                    val data = players.drop(from).take(params.loadSize)
                    return LoadResult.Page(
                        data = data,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (from + data.size < players.size) page + 1 else null,
                    )
                }

                override fun getRefreshKey(state: PagingState<Int, Player>): Int? = null
            }
    }
}

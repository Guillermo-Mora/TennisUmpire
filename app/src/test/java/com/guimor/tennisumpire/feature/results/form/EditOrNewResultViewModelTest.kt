package com.guimor.tennisumpire.feature.results.form

import androidx.paging.testing.asSnapshot
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.match.FakeMatchRepository
import com.guimor.tennisumpire.data.local.match.MatchSet
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchSetBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class EditOrNewResultViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        matchRepository: FakeMatchRepository = FakeMatchRepository(matches = emptyList()),
        playerRepository: FakePlayerRepository = FakePlayerRepository(),
        messageManager: UiMessageManager = UiMessageManager(),
        matchUid: Int? = null,
    ) = EditOrNewResultViewModel(
        matchRepository = matchRepository,
        playerRepository = playerRepository,
        uiMessageManager = messageManager,
        matchUid = matchUid,
    )

    private fun player(uid: Int, firstName: String, lastName: String) =
        PlayerBuilder()
            .withUid(uid)
            .withFirstName(firstName)
            .withLastName(lastName)
            .build()

    @Test
    fun `initial state uses the creation defaults`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val state = viewModel.uiState.value

            assertFalse(state.isEditing)
            assertEquals(MatchType.SINGLES, state.matchType)
            assertEquals(LocalDate.now(), state.playedOn.value)
            assertNull(state.surface)
            assertNull(state.durationMinutes)
            assertNull(state.ruleId)
            assertTrue(state.sets.isEmpty())
            assertNull(state.scoreError)
            assertTrue(state.playerSlots.values.none { it.isSelected })
        }

    @Test
    fun `events update the form state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val playedOn = LocalDate.of(2026, 6, 14)
            val player = player(1, "Nina", "Larsson")

            viewModel.onEvent(ResultFormEvent.MatchTypeChanged(MatchType.DOUBLES))
            viewModel.onEvent(ResultFormEvent.PlayedOnChanged(playedOn))
            viewModel.onEvent(ResultFormEvent.SurfaceSelected(Surface.CLAY))
            viewModel.onEvent(ResultFormEvent.DurationChanged(135))
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_3, player))

            val state = viewModel.uiState.value
            assertEquals(MatchType.DOUBLES, state.matchType)
            assertEquals(playedOn, state.playedOn.value)
            assertEquals(Surface.CLAY, state.surface)
            assertEquals(135, state.durationMinutes)
            assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_3))
            assertEquals("Nina Larsson", state.playerSlots.getValue(ResultPlayerSlot.PLAYER_3).displayName)
        }

    @Test
    fun `selecting and clearing the surface uses explicit selected events and duration can be cleared`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(ResultFormEvent.SurfaceSelected(Surface.GRASS))
            viewModel.onEvent(ResultFormEvent.DurationChanged(90))
            assertEquals(Surface.GRASS, viewModel.uiState.value.surface)
            viewModel.onEvent(ResultFormEvent.SurfaceSelected(null))
            viewModel.onEvent(ResultFormEvent.DurationChanged(null))

            assertNull(viewModel.uiState.value.surface)
            assertNull(viewModel.uiState.value.durationMinutes)
        }

    @Test
    fun `switching to singles clears extra slots and duplicates are rejected`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val nina = player(1, "Nina", "Larsson")
            val ned = player(2, "Ned", "Kelly")

            viewModel.onEvent(ResultFormEvent.MatchTypeChanged(MatchType.DOUBLES))
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_1, nina))
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_2, nina))
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_3, ned))
            viewModel.onEvent(ResultFormEvent.MatchTypeChanged(MatchType.SINGLES))

            val state = viewModel.uiState.value
            assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
            assertNull(state.selectedPlayerUid(ResultPlayerSlot.PLAYER_2))
            assertNull(state.selectedPlayerUid(ResultPlayerSlot.PLAYER_3))
            assertNull(state.selectedPlayerUid(ResultPlayerSlot.PLAYER_4))
        }

    @Test
    fun `clearing a slot removes the selected player and resets player search`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val nina = player(1, "Nina", "Larsson")

            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_1, nina))
            viewModel.onEvent(ResultFormEvent.PlayerSearchQueryChanged("nina"))
            assertEquals("nina", viewModel.uiState.value.playerSearchQuery)
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_1, null))

            assertNull(viewModel.uiState.value.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
            assertEquals("", viewModel.uiState.value.playerSearchQuery)
        }

    @Test
    fun `adding games and tiebreak sets appends their types`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.TIEBREAK))

            assertEquals(
                listOf(ResultSetType.GAMES, ResultSetType.TIEBREAK),
                viewModel.uiState.value.sets.map { entry -> entry.type },
            )
        }

    @Test
    fun `adding is capped at nine sets`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            repeat(MAX_RESULT_SETS) { index ->
                viewModel.onEvent(
                    ResultFormEvent.AddSet(
                        if (index % 2 == 0) ResultSetType.GAMES else ResultSetType.TIEBREAK
                    )
                )
            }
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))

            assertEquals(MAX_RESULT_SETS, viewModel.uiState.value.sets.size)
            assertFalse(canAddResultSet(viewModel.uiState.value.sets))
        }

    @Test
    fun `removing the last set removes only it and restores the empty state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.TIEBREAK))

            viewModel.onEvent(ResultFormEvent.RemoveLastSet)
            assertEquals(
                listOf(ResultSetType.GAMES),
                viewModel.uiState.value.sets.map { entry -> entry.type },
            )

            viewModel.onEvent(ResultFormEvent.RemoveLastSet)
            assertTrue(viewModel.uiState.value.sets.isEmpty())

            viewModel.onEvent(ResultFormEvent.RemoveLastSet)
            assertTrue(viewModel.uiState.value.sets.isEmpty())
        }

    @Test
    fun `score updates sanitize input and clear the score error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(ResultFormEvent.OnSave)
            assertEquals(
                R.string.result_score_validation_error_incomplete,
                viewModel.uiState.value.scoreError?.resourceId,
            )

            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(
                    setIndex = 0,
                    teamSide = TeamSide.TEAM_ONE,
                    value = "1a2b",
                )
            )
            val state = viewModel.uiState.value
            assertEquals("12", state.sets.single().teamOne)
            assertEquals("", state.sets.single().teamTwo)
            assertNull(state.scoreError)

            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(
                    setIndex = 0,
                    teamSide = TeamSide.TEAM_TWO,
                    value = "6x",
                )
            )
            assertEquals("6", viewModel.uiState.value.sets.single().teamTwo)

            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(
                    setIndex = 5,
                    teamSide = TeamSide.TEAM_TWO,
                    value = "9",
                )
            )
            assertEquals("6", viewModel.uiState.value.sets.single().teamTwo)
        }

    @Test
    fun `adding a set counts as an unsaved change`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())

            viewModel.onEvent(ResultFormEvent.OnUnsavedChangesDialogDismissed)
            viewModel.onEvent(ResultFormEvent.OnDiscardChanges)
            runCurrent()
            assertEquals(listOf(ResultFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `changing a score counts as an unsaved change`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            viewModel.onEvent(ResultFormEvent.OnUnsavedChangesDialogDismissed)

            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_ONE, "6")
            )
            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
        }

    @Test
    fun `save with no sets reports the score as invalid and stores nothing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                matchRepository = matchRepository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            val state = viewModel.uiState.value
            assertEquals(EditOrNewResultRequestableFieldIDs.SCORE, state.firstInvalidField)
            assertEquals(
                R.string.result_score_validation_error_empty,
                state.scoreError?.resourceId,
            )
            assertEquals(1, state.saveAttempt)
            assertTrue(matchRepository.matches.isEmpty())
            assertTrue(messages.messages.isEmpty())
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `save with an incomplete set reports the score as invalid`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_ONE, "6")
            )

            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(EditOrNewResultRequestableFieldIDs.SCORE, state.firstInvalidField)
            assertEquals(
                R.string.result_score_validation_error_incomplete,
                state.scoreError?.resourceId,
            )
            assertTrue(matchRepository.matches.isEmpty())
        }

    @Test
    fun `save inserts a completed result with participants derived winner and sets`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                matchRepository = matchRepository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()
            val playedOn = LocalDate.of(2026, 6, 14)
            val nina = player(1, "Nina", "Larsson")
            val ana = player(2, "Ana", "Ruiz")

            viewModel.onEvent(ResultFormEvent.MatchTypeChanged(MatchType.DOUBLES))
            viewModel.onEvent(ResultFormEvent.PlayedOnChanged(playedOn))
            viewModel.onEvent(ResultFormEvent.SurfaceSelected(Surface.HARD_COURT))
            viewModel.onEvent(ResultFormEvent.DurationChanged(135))
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_1, nina))
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_4, ana))
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_ONE, "6")
            )
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_TWO, "4")
            )
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.TIEBREAK))
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(1, TeamSide.TEAM_ONE, "10")
            )
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(1, TeamSide.TEAM_TWO, "8")
            )
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, matchRepository.matches.size)
            val saved = matchRepository.matches.single()
            assertEquals(MatchStatus.COMPLETED, saved.match.status)
            assertEquals(MatchType.DOUBLES, saved.match.matchType)
            assertEquals(playedOn, saved.match.playedOn)
            assertEquals(TeamSide.TEAM_ONE, saved.match.winnerSide)
            assertEquals(Surface.HARD_COURT, saved.match.surface)
            assertEquals(135, saved.match.durationMinutes)
            assertNull(saved.match.ruleId)
            assertEquals(
                listOf(
                    MatchSet(
                        matchUid = 1,
                        setNumber = 1,
                        teamOneGames = 6,
                        teamTwoGames = 4,
                    ),
                    MatchSet(
                        matchUid = 1,
                        setNumber = 2,
                        teamOneTiebreakPoints = 10,
                        teamTwoTiebreakPoints = 8,
                    ),
                ),
                saved.sets,
            )
            assertEquals(
                listOf(
                    MatchParticipantBuilder()
                        .withMatchUid(1)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(1)
                        .withPlayerUid(1)
                        .withDisplayName("Nina Larsson")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(1)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(2)
                        .withPlayerUid(null)
                        .withDisplayName(null)
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(1)
                        .withSide(TeamSide.TEAM_TWO)
                        .withSlot(1)
                        .withPlayerUid(null)
                        .withDisplayName(null)
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(1)
                        .withSide(TeamSide.TEAM_TWO)
                        .withSlot(2)
                        .withPlayerUid(2)
                        .withDisplayName("Ana Ruiz")
                        .build(),
                ),
                saved.participants,
            )
            assertNull(viewModel.uiState.value.firstInvalidField)
            assertNull(viewModel.uiState.value.scoreError)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.match_created, messages.messages.single().text.resourceId)
            assertEquals(listOf(ResultFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `save with equal scores is valid and stores a draw with no winner`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_ONE, "6")
            )
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_TWO, "6")
            )

            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()

            assertEquals(1, matchRepository.matches.size)
            val saved = matchRepository.matches.single().match
            assertEquals(MatchStatus.COMPLETED, saved.status)
            assertNull(saved.winnerSide)
            assertNull(saved.ruleId)
        }

    @Test
    fun `save without a date reports the date as first invalid field when the score is valid`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)
            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_ONE, "6")
            )
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_TWO, "4")
            )
            viewModel.onEvent(ResultFormEvent.PlayedOnChanged(null))
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(EditOrNewResultRequestableFieldIDs.PLAYED_ON, state.firstInvalidField)
            assertEquals(ValidationError.IS_REQUIRED, state.playedOn.error)
            assertNull(state.scoreError)
            assertEquals(1, state.saveAttempt)
            assertTrue(matchRepository.matches.isEmpty())
        }

    @Test
    fun `save with both date and score missing reports the date first and flags both`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)

            viewModel.onEvent(ResultFormEvent.PlayedOnChanged(null))
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(EditOrNewResultRequestableFieldIDs.PLAYED_ON, state.firstInvalidField)
            assertEquals(ValidationError.IS_REQUIRED, state.playedOn.error)
            assertEquals(
                R.string.result_score_validation_error_empty,
                state.scoreError?.resourceId,
            )
            assertTrue(matchRepository.matches.isEmpty())
        }

    @Test
    fun `repository failure keeps the form open and shows an error message`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                matchRepository = matchRepository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()
            matchRepository.failNextInsert(OperationError.Unexpected())

            viewModel.onEvent(ResultFormEvent.AddSet(ResultSetType.GAMES))
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_ONE, "6")
            )
            viewModel.onEvent(
                ResultFormEvent.SetScoreChanged(0, TeamSide.TEAM_TWO, "4")
            )
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertTrue(matchRepository.matches.isEmpty())
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(R.string.unexpected_error, messages.messages.single().text.resourceId)
            assertFalse(viewModel.uiState.value.isSaving)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `back without changes navigates back directly`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(ResultFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `back with unsaved changes shows the dialog and discard navigates back`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(ResultFormEvent.DurationChanged(60))
            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            runCurrent()
            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())

            viewModel.onEvent(ResultFormEvent.OnUnsavedChangesDialogDismissed)
            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)

            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            viewModel.onEvent(ResultFormEvent.OnDiscardChanges)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(ResultFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `selecting a player resets the player search query`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val nina = player(1, "Nina", "Larsson")

            viewModel.onEvent(ResultFormEvent.PlayerSearchQueryChanged("nina"))
            viewModel.onEvent(ResultFormEvent.PlayerSelected(ResultPlayerSlot.PLAYER_1, nina))

            assertEquals(1, viewModel.uiState.value.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
            assertEquals("", viewModel.uiState.value.playerSearchQuery)
        }

    @Test
    fun `player search updates state immediately and filters paged players after debounce`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val nina = player(1, "Nina", "Larsson")
            val ana = player(2, "Ana", "Ruiz")
            val viewModel = createViewModel(
                playerRepository = FakePlayerRepository(players = listOf(nina, ana))
            )
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            assertEquals(listOf(nina, ana), viewModel.players.asSnapshot())

            viewModel.onEvent(ResultFormEvent.PlayerSearchQueryChanged("nina"))
            assertEquals("nina", viewModel.uiState.value.playerSearchQuery)
            advanceTimeBy(300)
            runCurrent()

            assertEquals(listOf(nina), viewModel.players.asSnapshot())
        }

    @Test
    fun `clearing the player search restores the paged list`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val nina = player(1, "Nina", "Larsson")
            val ana = player(2, "Ana", "Ruiz")
            val viewModel = createViewModel(
                playerRepository = FakePlayerRepository(players = listOf(nina, ana))
            )
            backgroundScope.launch { viewModel.players.collect {} }
            runCurrent()

            viewModel.onEvent(ResultFormEvent.PlayerSearchQueryChanged("nina"))
            advanceTimeBy(300)
            runCurrent()
            assertEquals(listOf(nina), viewModel.players.asSnapshot())

            viewModel.onEvent(ResultFormEvent.PlayerSearchQueryChanged(""))
            runCurrent()

            assertEquals(listOf(nina, ana), viewModel.players.asSnapshot())
        }

    @Test
    fun `edit mode loads the existing match participants and sets`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val playedOn = LocalDate.of(2026, 6, 14)
            val match = MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(5)
                        .withMatchType(MatchType.DOUBLES)
                        .withPlayedOn(playedOn)
                        .withWinnerSide(TeamSide.TEAM_TWO)
                        .withSurface(Surface.CLAY)
                        .withDurationMinutes(120)
                        .withRuleId(3)
                        .build()
                )
                .withParticipants(
                    listOf(
                        MatchParticipantBuilder()
                            .withMatchUid(5)
                            .withSide(TeamSide.TEAM_ONE)
                            .withSlot(1)
                            .withPlayerUid(1)
                            .withDisplayName("Nina Larsson")
                            .build(),
                        MatchParticipantBuilder()
                            .withMatchUid(5)
                            .withSide(TeamSide.TEAM_TWO)
                            .withSlot(2)
                            .withPlayerUid(2)
                            .withDisplayName("Ana Ruiz")
                            .build(),
                    )
                )
                .withSets(
                    listOf(
                        MatchSetBuilder()
                            .withMatchUid(5)
                            .withSetNumber(1)
                            .withTeamOneGames(4)
                            .withTeamTwoGames(6)
                            .build(),
                        MatchSetBuilder()
                            .withMatchUid(5)
                            .withSetNumber(2)
                            .withTeamOneGames(null)
                            .withTeamTwoGames(null)
                            .withTeamOneTiebreakPoints(8)
                            .withTeamTwoTiebreakPoints(10)
                            .build(),
                    )
                )
                .build()
            val repository = FakeMatchRepository(matches = listOf(match))
            val viewModel = createViewModel(
                matchRepository = repository,
                matchUid = 5,
            )
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            val state = viewModel.uiState.value
            assertTrue(state.isEditing)
            assertEquals(MatchType.DOUBLES, state.matchType)
            assertEquals(playedOn, state.playedOn.value)
            assertEquals(Surface.CLAY, state.surface)
            assertEquals(120, state.durationMinutes)
            assertEquals(3, state.ruleId)
            assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
            assertEquals(2, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_4))
            assertEquals(
                listOf(
                    ResultSetEntry(type = ResultSetType.GAMES, teamOne = "4", teamTwo = "6"),
                    ResultSetEntry(type = ResultSetType.TIEBREAK, teamOne = "8", teamTwo = "10"),
                ),
                state.sets,
            )

            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            runCurrent()
            assertFalse(state.showUnsavedChangesDialog)
            assertEquals(listOf(ResultFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `edit save preserves the stored rule reference and derives the winner`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val match = MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(5)
                        .withWinnerSide(null)
                        .withRuleId(7)
                        .build()
                )
                .withSets(
                    listOf(
                        MatchSetBuilder()
                            .withMatchUid(5)
                            .withSetNumber(1)
                            .withTeamOneGames(6)
                            .withTeamTwoGames(4)
                            .build()
                    )
                )
                .build()
            val repository = FakeMatchRepository(matches = listOf(match))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                matchRepository = repository,
                messageManager = messageManager,
                matchUid = 5,
            )
            advanceUntilIdle()
            val messages = UiMessageRecorder(messageManager, backgroundScope)

            viewModel.onEvent(ResultFormEvent.DurationChanged(75))
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.matches.size)
            val saved = repository.matches.single()
            assertEquals(75, saved.match.durationMinutes)
            assertEquals(7, saved.match.ruleId)
            assertEquals(TeamSide.TEAM_ONE, saved.match.winnerSide)
            assertEquals(1, saved.sets.size)
            assertEquals(
                R.string.match_updated,
                messages.messages.single().text.resourceId,
            )
        }
}

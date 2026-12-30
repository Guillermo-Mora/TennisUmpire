package com.guimor.tennisumpire.feature.results.form

import androidx.paging.testing.asSnapshot
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.match.FakeMatchRepository
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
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
        ruleRepository: FakeRuleRepository = FakeRuleRepository(),
        messageManager: UiMessageManager = UiMessageManager(),
        matchUid: Int? = null,
    ) = EditOrNewResultViewModel(
        matchRepository = matchRepository,
        playerRepository = playerRepository,
        ruleRepository = ruleRepository,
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
            assertNull(state.winnerSide.value)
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
            viewModel.onEvent(ResultFormEvent.WinnerSideChanged(TeamSide.TEAM_TWO))

            val state = viewModel.uiState.value
            assertEquals(MatchType.DOUBLES, state.matchType)
            assertEquals(playedOn, state.playedOn.value)
            assertEquals(Surface.CLAY, state.surface)
            assertEquals(135, state.durationMinutes)
            assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_3))
            assertEquals("Nina Larsson", state.playerSlots.getValue(ResultPlayerSlot.PLAYER_3).displayName)
            assertEquals(TeamSide.TEAM_TWO, state.winnerSide.value)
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
    fun `active rules flow updates the rule options and selection updates the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val firstRule = RuleBuilder().withUid(1).withName("First").build()
            val secondRule = RuleBuilder().withUid(2).withName("Second").build()
            val ruleRepository = FakeRuleRepository(rules = listOf(firstRule))
            val viewModel = createViewModel(ruleRepository = ruleRepository)
            advanceUntilIdle()

            assertEquals(listOf(firstRule), viewModel.uiState.value.rules)

            ruleRepository.insertRule(secondRule)
            viewModel.onEvent(ResultFormEvent.RuleSelected(2))
            advanceUntilIdle()

            assertEquals(listOf(firstRule, secondRule), viewModel.uiState.value.rules)
            assertEquals(2, viewModel.uiState.value.ruleId)
        }

    @Test
    fun `clearing a selected rule unselects it`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(ResultFormEvent.RuleSelected(1))
            assertEquals(1, viewModel.uiState.value.ruleId)
            viewModel.onEvent(ResultFormEvent.RuleSelected(null))

            assertNull(viewModel.uiState.value.ruleId)
            assertTrue(viewModel.uiState.value.isManualWinnerRequired())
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
    fun `save inserts a completed result with participants and shows success`() =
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
            viewModel.onEvent(ResultFormEvent.WinnerSideChanged(TeamSide.TEAM_ONE))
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
            assertTrue(saved.sets.isEmpty())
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
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.match_created, messages.messages.single().text.resourceId)
            assertEquals(listOf(ResultFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `save with a selected rule is blocked and persists nothing`() =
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

            viewModel.onEvent(ResultFormEvent.RuleSelected(1))
            viewModel.onEvent(ResultFormEvent.WinnerSideChanged(TeamSide.TEAM_ONE))
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertTrue(matchRepository.matches.isEmpty())
            assertNull(viewModel.uiState.value.firstInvalidField)
            assertTrue(messages.messages.isEmpty())
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `clearing a selected rule restores the manual winner requirement`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)

            viewModel.onEvent(ResultFormEvent.RuleSelected(1))
            viewModel.onEvent(ResultFormEvent.RuleSelected(null))
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isManualWinnerRequired())
            assertEquals(
                EditOrNewResultRequestableFieldIDs.WINNER_SIDE,
                viewModel.uiState.value.firstInvalidField,
            )
            assertEquals(ValidationError.IS_REQUIRED, viewModel.uiState.value.winnerSide.error)
            assertTrue(matchRepository.matches.isEmpty())
        }

    @Test
    fun `save without a date reports the date as first invalid field`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)

            viewModel.onEvent(ResultFormEvent.PlayedOnChanged(null))
            viewModel.onEvent(ResultFormEvent.WinnerSideChanged(TeamSide.TEAM_ONE))
            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(EditOrNewResultRequestableFieldIDs.PLAYED_ON, state.firstInvalidField)
            assertEquals(ValidationError.IS_REQUIRED, state.playedOn.error)
            assertEquals(1, state.saveAttempt)
            assertTrue(matchRepository.matches.isEmpty())
        }

    @Test
    fun `save without a winner reports the winner as invalid without a rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matchRepository = FakeMatchRepository(matches = emptyList())
            val viewModel = createViewModel(matchRepository = matchRepository)

            viewModel.onEvent(ResultFormEvent.OnSave)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(EditOrNewResultRequestableFieldIDs.WINNER_SIDE, state.firstInvalidField)
            assertEquals(ValidationError.IS_REQUIRED, state.winnerSide.error)
            assertEquals(1, state.saveAttempt)
            assertTrue(matchRepository.matches.isEmpty())
        }

    @Test
    fun `save with both required fields missing reports the date first`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(ResultFormEvent.PlayedOnChanged(null))
            viewModel.onEvent(ResultFormEvent.OnSave)

            val state = viewModel.uiState.value
            assertEquals(EditOrNewResultRequestableFieldIDs.PLAYED_ON, state.firstInvalidField)
            assertEquals(ValidationError.IS_REQUIRED, state.playedOn.error)
            assertEquals(ValidationError.IS_REQUIRED, state.winnerSide.error)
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

            viewModel.onEvent(ResultFormEvent.WinnerSideChanged(TeamSide.TEAM_ONE))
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
    fun `edit mode loads the existing match and participants`() =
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
                        .withRuleId(null)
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
            assertEquals(TeamSide.TEAM_TWO, state.winnerSide.value)
            assertEquals(Surface.CLAY, state.surface)
            assertEquals(120, state.durationMinutes)
            assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
            assertEquals(2, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_4))

            viewModel.onEvent(ResultFormEvent.OnBackPressed)
            runCurrent()
            assertFalse(state.showUnsavedChangesDialog)
            assertEquals(listOf(ResultFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `edit save updates the existing match and shows updated message`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val match = MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(5)
                        .withWinnerSide(TeamSide.TEAM_ONE)
                        .withRuleId(null)
                        .build()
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
            assertEquals(75, repository.matches.single().match.durationMinutes)
            assertEquals(
                R.string.match_updated,
                messages.messages.single().text.resourceId,
            )
        }
}

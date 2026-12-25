package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.data.local.rule.RuleTimingRules
import com.guimor.tennisumpire.data.local.rule.SetRules
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import com.guimor.tennisumpire.testing.builders.SetRulesBuilder
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

@OptIn(ExperimentalCoroutinesApi::class)
class EditOrNewRuleViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        repository: FakeRuleRepository = FakeRuleRepository(),
        messageManager: UiMessageManager = UiMessageManager(),
        ruleUid: Int? = null,
        duplicateFromUid: Int? = null,
        duplicateNameFormat: String = "%1\$s (copy)",
    ) = EditOrNewRuleViewModel(
        ruleRepository = repository,
        uiMessageManager = messageManager,
        ruleUid = ruleUid,
        duplicateFromUid = duplicateFromUid,
        duplicateNameFormat = duplicateNameFormat,
    )

    @Test
    fun `initial state uses the form defaults`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()

        assertEquals(EditOrNewRuleUiState(), viewModel.uiState.value)
        assertEquals(false, viewModel.uiState.value.isEditing)
    }

    @Test
    fun `rule name is validated after the virtual debounce`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged(""))

            advanceTimeBy(1_250)
            runCurrent()

            assertEquals(ValidationError.IS_REQUIRED, viewModel.uiState.value.ruleName.error)
        }

    @Test
    fun `blank rule name is reported as blank after the virtual debounce`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("   "))

            advanceTimeBy(1_250)
            runCurrent()

            assertEquals(ValidationError.IS_BLANK, viewModel.uiState.value.ruleName.error)
        }

    @Test
    fun `changing to best of rounds an even quantity up to the next odd value`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(RuleFormEvent.SetsQuantityChanged(4))
            viewModel.onEvent(RuleFormEvent.SetsQuantityTypeChanged(RuleSetsQuantityType.BEST_OF))

            assertEquals(RuleSetsQuantityType.BEST_OF, viewModel.uiState.value.ruleSetsQuantityType)
            assertEquals(5, viewModel.uiState.value.ruleSetsQuantity)
        }

    @Test
    fun `changing to fixed quantity keeps the quantity and disables deciding rules`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            viewModel.onEvent(RuleFormEvent.SetsQuantityChanged(4))
            viewModel.onEvent(RuleFormEvent.DecidingSetChanged(true))

            viewModel.onEvent(RuleFormEvent.SetsQuantityTypeChanged(RuleSetsQuantityType.FIXED_QUANTITY))

            assertEquals(RuleSetsQuantityType.FIXED_QUANTITY, viewModel.uiState.value.ruleSetsQuantityType)
            assertEquals(4, viewModel.uiState.value.ruleSetsQuantity)
            assertEquals(false, viewModel.uiState.value.areDecidingSetRulesDifferent)
        }

    @Test
    fun `a single set disables deciding rules but two sets keep them`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(RuleFormEvent.DecidingSetChanged(true))
            viewModel.onEvent(RuleFormEvent.SetsQuantityChanged(1))
            assertEquals(false, viewModel.uiState.value.areDecidingSetRulesDifferent)

            viewModel.onEvent(RuleFormEvent.DecidingSetChanged(true))
            viewModel.onEvent(RuleFormEvent.SetsQuantityChanged(2))
            assertEquals(true, viewModel.uiState.value.areDecidingSetRulesDifferent)
        }

    @Test
    fun `save inserts the rule and emits a success message and NavigateBack`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.rules.size)
            assertEquals("Fast four", repository.rules.single().name)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.rule_created, messages.messages.single().text.resourceId)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `creating a rule stores a non-system rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            assertFalse(repository.rules.single().isSystem)
        }

    @Test
    fun `editing a system rule stores a non-system rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder()
                .withUid(9)
                .withName("ATP Rule")
                .withIsSystem(true)
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("My ATP Rule"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            val savedRule = repository.rules.single { it.uid == 9 }
            assertEquals("My ATP Rule", savedRule.name)
            assertFalse(savedRule.isSystem)
        }

    @Test
    fun `saving a duplicate of a system rule stores a non-system copy`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder()
                .withUid(9)
                .withName("ATP Rule")
                .withIsSystem(true)
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()

            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            val copy = repository.rules.single { it.uid != 9 }
            assertFalse(copy.isSystem)
            assertTrue(repository.rules.single { it.uid == 9 }.isSystem)
        }

    @Test
    fun `repository failure shows an error message and does not navigate`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()
            repository.failNextInsert(OperationError.Unexpected())

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertTrue(repository.rules.isEmpty())
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(R.string.unexpected_error, messages.messages.single().text.resourceId)
            assertFalse(viewModel.uiState.value.isSaving)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `a failed save re-enables saving for a later attempt`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            runCurrent()
            repository.failNextInsert(OperationError.Unexpected())

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertFalse(viewModel.uiState.value.isSaving)
            assertTrue(repository.rules.isEmpty())

            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.rules.size)
            assertEquals(2, messages.messages.size)
            assertEquals(UiMessageType.ERROR, messages.messages.first().type)
            assertEquals(UiMessageType.SUCCESS, messages.messages.last().type)
        }

    @Test
    fun `edit loads the rule into the form state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val globalSetRules = SetRulesBuilder()
                .withGamesPerSet(4)
                .withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT)
                .build()
            val decidingSetRules = SetRulesBuilder()
                .withGamesPerSet(4)
                .withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT)
                .withPointsPerTiebreak(10)
                .withTiebreakDecider(RuleTiebreakDecider.GOLDEN_POINT)
                .build()
            val rule = RuleBuilder()
                .withUid(9)
                .withName("My rule")
                .withSetsQuantityType(RuleSetsQuantityType.FIXED_QUANTITY)
                .withSetsQuantity(4)
                .withSetRules(globalSetRules)
                .withDecidingSetRules(decidingSetRules)
                .withFavourite(true)
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))

            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(true, state.isEditing)
            assertEquals("My rule", state.ruleName.value)
            assertEquals(RuleSetsQuantityType.FIXED_QUANTITY, state.ruleSetsQuantityType)
            assertEquals(4, state.ruleSetsQuantity)
            assertEquals(4, state.globalSetRules.gamesPerSet)
            assertEquals(RuleOnGameDeuce.GOLDEN_POINT, state.globalSetRules.onGameDeuce)
            assertEquals(true, state.areDecidingSetRulesDifferent)
            assertEquals(10, state.decidingSetRules.pointsPerTiebreak)
            assertEquals(
                RuleTiebreakDecider.GOLDEN_POINT,
                state.decidingSetRules.tiebreakDecider
            )
            assertEquals(true, state.favourite)
        }

    @Test
    fun `saving preserves the persisted rule and set rules values`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.SetsQuantityTypeChanged(RuleSetsQuantityType.FIXED_QUANTITY))
            viewModel.onEvent(RuleFormEvent.SetsQuantityChanged(4))
            viewModel.onEvent(RuleFormEvent.DecidingSetChanged(true))

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnSetTypeChange(RuleSetType.GAMES)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnGameDeuceChange(RuleOnGameDeuce.GOLDEN_POINT)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnSetDeciderChange(RuleSetDecider.TIEBREAK)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnPointsPerTiebreakChange(7)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakDeciderChange(RuleTiebreakDecider.TWO_POINTS_DIFFERENCE)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnSetsServerChangesOrderChange(ServerChangesOrder.ONE_THEN_EVERY_QUANTITY)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnSetsServerChangesQuantityChange(2)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreaksServerChangesOrderChange(ServerChangesOrder.EVERY_QUANTITY)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreaksServerChangesQuantityChange(3)
                )
            )

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnSetTypeChange(RuleSetType.GAMES)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnGameDeuceChange(RuleOnGameDeuce.GOLDEN_POINT)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnSetDeciderChange(RuleSetDecider.TIEBREAK)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnPointsPerTiebreakChange(10)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnTiebreakDeciderChange(RuleTiebreakDecider.GOLDEN_POINT)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnSetsServerChangesOrderChange(ServerChangesOrder.EVERY_QUANTITY)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnSetsServerChangesQuantityChange(1)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnTiebreaksServerChangesOrderChange(ServerChangesOrder.ONE_THEN_EVERY_QUANTITY)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnTiebreaksServerChangesQuantityChange(2)
                )
            )

            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            val savedRule = repository.rules.single()
            val expectedGlobalSetRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2),
                gamesPerSet = 4,
                onGameDeuce = RuleOnGameDeuce.GOLDEN_POINT,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 4,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.EveryQuantity(3),
            )
            val expectedDecidingSetRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 4,
                onGameDeuce = RuleOnGameDeuce.GOLDEN_POINT,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 4,
                pointsPerTiebreak = 10,
                tiebreakDecider = RuleTiebreakDecider.GOLDEN_POINT,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2),
            )

            assertEquals("Fast four", savedRule.name)
            assertEquals(RuleSetsQuantityType.FIXED_QUANTITY, savedRule.setsQuantityType)
            assertEquals(4, savedRule.setsQuantity)
            assertEquals(expectedGlobalSetRules, savedRule.setRules)
            assertEquals(expectedDecidingSetRules, savedRule.decidingSetRules)
        }

    @Test
    fun `save with a blank name exposes the first invalid field and does not write`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.OnSave)

            val state = viewModel.uiState.value
            assertEquals(EditOrNewRuleRequestableFieldIDs.RULE_NAME, state.firstInvalidField)
            assertEquals(1, state.saveAttempt)
            assertTrue(repository.rules.isEmpty())
        }

    @Test
    fun `repeated invalid save increments the save attempt and keeps the field`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(RuleFormEvent.OnSave)
            viewModel.onEvent(RuleFormEvent.OnSave)

            assertEquals(2, viewModel.uiState.value.saveAttempt)
            assertEquals(
                EditOrNewRuleRequestableFieldIDs.RULE_NAME,
                viewModel.uiState.value.firstInvalidField
            )
        }

    @Test
    fun `global set rule change stays scoped to the global section`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )

            assertEquals(4, viewModel.uiState.value.globalSetRules.gamesPerSet)
            assertEquals(6, viewModel.uiState.value.decidingSetRules.gamesPerSet)
        }

    @Test
    fun `deciding set rule change stays scoped to the deciding section`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )

            assertEquals(6, viewModel.uiState.value.globalSetRules.gamesPerSet)
            assertEquals(4, viewModel.uiState.value.decidingSetRules.gamesPerSet)
        }

    @Test
    fun `initial state has the unsaved changes dialog closed`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
        }

    @Test
    fun `a pristine create navigates back without the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `a loaded rule with no edits navigates back without the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `a dirty edit opens the dialog and suppresses navigation`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Other rule"))
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `editing a global set rule opens the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `editing a deciding set rule opens the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder()
                .withUid(9)
                .withName("My rule")
                .withDecidingSetRules(SetRulesBuilder().build())
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `toggling the deciding set rules opens the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.DecidingSetChanged(true))
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `reverting to the loaded value navigates immediately`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Other rule"))
            viewModel.onEvent(RuleFormEvent.RuleNameChanged("My rule"))
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `a dirty create opens the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `dismissing the dialog keeps the values and emits no effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            viewModel.onEvent(RuleFormEvent.OnUnsavedChangesDialogDismissed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals("Fast four", viewModel.uiState.value.ruleName.value)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `discarding changes navigates back without writing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            viewModel.onEvent(RuleFormEvent.OnDiscardChanges)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(repository.rules.isEmpty())
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `tiebreak start events stay scoped to their section`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnOptionChange(TiebreakStartsOnOption.CUSTOM)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnGamesChange(9)
                )
            )

            assertEquals(
                TiebreakStartsOnOption.CUSTOM,
                viewModel.uiState.value.globalSetRules.tiebreakStartsOnOption
            )
            assertEquals(9, viewModel.uiState.value.globalSetRules.tiebreakStartsOnGames)
            assertEquals(
                TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW,
                viewModel.uiState.value.decidingSetRules.tiebreakStartsOnOption
            )
            assertEquals(6, viewModel.uiState.value.decidingSetRules.tiebreakStartsOnGames)
        }

    @Test
    fun `entering custom seeds the count from the games per set`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.DECIDING,
                    SetRulesEvent.OnTiebreakStartsOnOptionChange(TiebreakStartsOnOption.CUSTOM)
                )
            )

            assertEquals(
                TiebreakStartsOnOption.CUSTOM,
                viewModel.uiState.value.decidingSetRules.tiebreakStartsOnOption
            )
            assertEquals(4, viewModel.uiState.value.decidingSetRules.tiebreakStartsOnGames)
            assertEquals(6, viewModel.uiState.value.globalSetRules.tiebreakStartsOnGames)
        }

    @Test
    fun `changing games per set while in custom keeps the chosen count`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnOptionChange(TiebreakStartsOnOption.CUSTOM)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnGamesChange(8)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )

            assertEquals(4, viewModel.uiState.value.globalSetRules.gamesPerSet)
            assertEquals(8, viewModel.uiState.value.globalSetRules.tiebreakStartsOnGames)
        }

    @Test
    fun `saving with the maximum option persists the games per set`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnGamesPerSetChange(4)
                )
            )
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            assertEquals(4, repository.rules.single().setRules.tiebreakStartsOn)
        }

    @Test
    fun `saving with a custom count persists the chosen number`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.DecidingSetChanged(true))
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnOptionChange(TiebreakStartsOnOption.CUSTOM)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnGamesChange(8)
                )
            )
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            val savedRule = repository.rules.single()
            assertEquals(8, savedRule.setRules.tiebreakStartsOn)
            assertEquals(6, savedRule.decidingSetRules?.tiebreakStartsOn)
        }

    @Test
    fun `saving with a two games difference decider persists no tiebreak start`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnOptionChange(TiebreakStartsOnOption.CUSTOM)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnTiebreakStartsOnGamesChange(8)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnSetRulesChange(
                    SetRulesSection.GLOBAL,
                    SetRulesEvent.OnSetDeciderChange(RuleSetDecider.TWO_GAMES_DIFFERENCE)
                )
            )
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            assertNull(repository.rules.single().setRules.tiebreakStartsOn)
        }

    @Test
    fun `duplicate loads the source rule with a suffixed name and no favourite`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val globalSetRules = SetRulesBuilder()
                .withGamesPerSet(4)
                .withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT)
                .build()
            val decidingSetRules = SetRulesBuilder()
                .withGamesPerSet(4)
                .withPointsPerTiebreak(10)
                .withTiebreakDecider(RuleTiebreakDecider.GOLDEN_POINT)
                .build()
            val rule = RuleBuilder()
                .withUid(9)
                .withName("ATP Rule")
                .withSetsQuantityType(RuleSetsQuantityType.FIXED_QUANTITY)
                .withSetsQuantity(4)
                .withSetRules(globalSetRules)
                .withDecidingSetRules(decidingSetRules)
                .withFavourite(true)
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))

            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isDuplicate)
            assertFalse(state.isEditing)
            assertEquals("ATP Rule (copy)", state.ruleName.value)
            assertEquals(RuleSetsQuantityType.FIXED_QUANTITY, state.ruleSetsQuantityType)
            assertEquals(4, state.ruleSetsQuantity)
            assertEquals(4, state.globalSetRules.gamesPerSet)
            assertEquals(RuleOnGameDeuce.GOLDEN_POINT, state.globalSetRules.onGameDeuce)
            assertTrue(state.areDecidingSetRulesDifferent)
            assertEquals(10, state.decidingSetRules.pointsPerTiebreak)
            assertEquals(RuleTiebreakDecider.GOLDEN_POINT, state.decidingSetRules.tiebreakDecider)
            assertFalse(state.favourite)
        }

    @Test
    fun `duplicating an already suffixed name appends another suffix`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("ATP Rule (copy)").build()
            val repository = FakeRuleRepository(rules = listOf(rule))

            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()

            assertEquals("ATP Rule (copy) (copy)", viewModel.uiState.value.ruleName.value)
        }

    @Test
    fun `saving a duplicate inserts a new rule and keeps the source unchanged`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("ATP Rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
                duplicateFromUid = 9,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.rules.size)
            val copy = repository.rules.first { it.uid != 9 }
            assertEquals("ATP Rule (copy)", copy.name)
            assertFalse(copy.favourite)
            assertEquals("ATP Rule", repository.rules.first { it.uid == 9 }.name)
            assertEquals(R.string.rule_created, messages.messages.single().text.resourceId)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `an untouched duplicate navigates back without the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("ATP Rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `an edited duplicate opens the unsaved changes dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("ATP Rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("ATP Rule copy"))
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `a duplicate rule name opens the dialog and inserts nothing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = RuleBuilder().withUid(1).withName("Club Match").build()
            val repository = FakeRuleRepository(rules = listOf(existing))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("club match"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.rules.size)
            assertTrue(viewModel.uiState.value.showDuplicateNameDialog)
            assertFalse(viewModel.uiState.value.isSaving)
            assertTrue(messages.messages.isEmpty())
        }

    @Test
    fun `cancelling the duplicate dialog saves nothing and keeps editing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = RuleBuilder().withUid(1).withName("Club Match").build()
            val repository = FakeRuleRepository(rules = listOf(existing))
            val viewModel = createViewModel(repository = repository)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Club Match"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()
            viewModel.onEvent(RuleFormEvent.OnDuplicateNameDialogDismissed)
            advanceUntilIdle()
            runCurrent()

            assertFalse(viewModel.uiState.value.showDuplicateNameDialog)
            assertFalse(viewModel.uiState.value.isSaving)
            assertEquals(1, repository.rules.size)
            assertEquals("Club Match", viewModel.uiState.value.ruleName.value)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `confirming the duplicate dialog saves without re-checking and navigates back`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = RuleBuilder().withUid(1).withName("Club Match").build()
            val repository = FakeRuleRepository(rules = listOf(existing))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Club Match"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()
            viewModel.onEvent(RuleFormEvent.OnDuplicateNameDialogConfirmed)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.rules.size)
            assertEquals("Club Match", repository.rules.last().name)
            assertFalse(viewModel.uiState.value.showDuplicateNameDialog)
            assertTrue(viewModel.uiState.value.isSaving)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.rule_created, messages.messages.single().text.resourceId)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `editing a rule excludes itself from the duplicate check`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
                ruleUid = 9,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.rules.size)
            assertFalse(viewModel.uiState.value.showDuplicateNameDialog)
            assertTrue(viewModel.uiState.value.isSaving)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.rule_updated, messages.messages.single().text.resourceId)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `new rule name matches existing names case insensitively`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = RuleBuilder().withUid(1).withName("Club Match").build()
            val repository = FakeRuleRepository(rules = listOf(existing))
            val viewModel = createViewModel(repository = repository)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("CLUB MATCH"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertTrue(viewModel.uiState.value.showDuplicateNameDialog)
            assertEquals(1, repository.rules.size)
        }

    @Test
    fun `rapid double save creates one rule and one navigation`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Fast four"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.rules.size)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `timing events update only their target control`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(TimingEvent.OnSideChangesEnabledChange(false))
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerEnabledChange(RuleTimerKind.POINT_INTERVAL, false)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(RuleTimerKind.CHANGEOVER, 105)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerEnabledChange(RuleTimerKind.SET_BREAK, false)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(RuleTimerKind.SET_BREAK, 180)
                )
            )

            val state = viewModel.uiState.value
            assertFalse(state.sideChangesEnabled)
            assertEquals(false, state.timingRules.pointInterval.enabled)
            assertEquals(25, state.timingRules.pointInterval.seconds)
            assertEquals(true, state.timingRules.changeover.enabled)
            assertEquals(105, state.timingRules.changeover.seconds)
            assertEquals(false, state.timingRules.setBreak.enabled)
            assertEquals(180, state.timingRules.setBreak.seconds)
        }

    @Test
    fun `edit loads custom timing values`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder()
                .withUid(9)
                .withName("My rule")
                .withSideChangesEnabled(false)
                .withTimingRules(
                    RuleTimingRules(
                        pointIntervalEnabled = false,
                        pointIntervalSeconds = 30,
                        changeoverEnabled = true,
                        changeoverSeconds = 105,
                        setBreakEnabled = false,
                        setBreakSeconds = 180,
                    )
                )
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.sideChangesEnabled)
            assertEquals(RuleTimerFormState(enabled = false, seconds = 30), state.timingRules.pointInterval)
            assertEquals(RuleTimerFormState(enabled = true, seconds = 105), state.timingRules.changeover)
            assertEquals(RuleTimerFormState(enabled = false, seconds = 180), state.timingRules.setBreak)
        }

    @Test
    fun `duplicate copies custom timing values`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder()
                .withUid(9)
                .withName("ATP Rule")
                .withSideChangesEnabled(false)
                .withTimingRules(
                    RuleTimingRules(
                        pointIntervalEnabled = false,
                        pointIntervalSeconds = 30,
                        changeoverEnabled = true,
                        changeoverSeconds = 105,
                        setBreakEnabled = false,
                        setBreakSeconds = 180,
                    )
                )
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.sideChangesEnabled)
            assertEquals(30, state.timingRules.pointInterval.seconds)
            assertEquals(105, state.timingRules.changeover.seconds)
            assertEquals(180, state.timingRules.setBreak.seconds)

            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            val copy = repository.rules.first { it.uid != 9 }
            assertFalse(copy.sideChangesEnabled)
            assertEquals(rule.timingRules, copy.timingRules)
        }

    @Test
    fun `saving persists every timing value`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Timed rule"))
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(TimingEvent.OnSideChangesEnabledChange(false))
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerEnabledChange(RuleTimerKind.POINT_INTERVAL, false)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(RuleTimerKind.POINT_INTERVAL, 30)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(RuleTimerKind.CHANGEOVER, 105)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerEnabledChange(RuleTimerKind.SET_BREAK, false)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(RuleTimerKind.SET_BREAK, 180)
                )
            )
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            val savedRule = repository.rules.single()
            assertFalse(savedRule.sideChangesEnabled)
            assertEquals(
                RuleTimingRules(
                    pointIntervalEnabled = false,
                    pointIntervalSeconds = 30,
                    changeoverEnabled = true,
                    changeoverSeconds = 105,
                    setBreakEnabled = false,
                    setBreakSeconds = 180,
                ),
                savedRule.timingRules
            )
            assertFalse(savedRule.isSystem)
        }

    @Test
    fun `saving with side changes off keeps changeover settings`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeRuleRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("No side changes"))
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(RuleTimerKind.CHANGEOVER, 75)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerEnabledChange(RuleTimerKind.CHANGEOVER, false)
                )
            )
            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(TimingEvent.OnSideChangesEnabledChange(false))
            )
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()

            val savedRule = repository.rules.single()
            assertFalse(savedRule.sideChangesEnabled)
            assertFalse(savedRule.timingRules.changeoverEnabled)
            assertEquals(75, savedRule.timingRules.changeoverSeconds)
        }

    @Test
    fun `changing a timing value opens the unsaved changes dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(RuleTimerKind.SET_BREAK, 180)
                )
            )
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `toggling side changes opens the unsaved changes dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(9).withName("My rule").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(
                RuleFormEvent.OnTimingChange(TimingEvent.OnSideChangesEnabledChange(false))
            )
            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `an untouched rule with custom timing navigates back without the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder()
                .withUid(9)
                .withName("My rule")
                .withSideChangesEnabled(false)
                .withTimingRules(
                    RuleTimingRules(
                        pointIntervalEnabled = false,
                        pointIntervalSeconds = 30,
                        changeoverEnabled = false,
                        changeoverSeconds = 75,
                        setBreakEnabled = false,
                        setBreakSeconds = 180,
                    )
                )
                .build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `rapid double confirm creates one rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = RuleBuilder().withUid(1).withName("Club Match").build()
            val repository = FakeRuleRepository(rules = listOf(existing))
            val viewModel = createViewModel(repository = repository)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(RuleFormEvent.RuleNameChanged("Club Match"))
            viewModel.onEvent(RuleFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()
            viewModel.onEvent(RuleFormEvent.OnDuplicateNameDialogConfirmed)
            viewModel.onEvent(RuleFormEvent.OnDuplicateNameDialogConfirmed)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.rules.size)
            assertEquals(listOf(RuleFormEffect.NavigateBack), effects.effects)
        }
}

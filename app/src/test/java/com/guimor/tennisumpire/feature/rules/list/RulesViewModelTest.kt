package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import com.guimor.tennisumpire.testing.builders.SetRulesBuilder
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.UiMessageAction
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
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
class RulesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val uiMessageManager = UiMessageManager()

    private fun createViewModel(repository: FakeRuleRepository) = RulesViewModel(
        ruleRepository = repository,
        uiMessageManager = uiMessageManager,
    )

    @Test
    fun `state emits the complete rules list`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rules = listOf(
                RuleBuilder().withUid(1).withName("First").build(),
                RuleBuilder().withUid(2).withName("Second").build(),
            )
            val viewModel = createViewModel(FakeRuleRepository(rules = rules))
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            assertEquals(rules, viewModel.uiState.value.rules)
        }

    @Test
    fun `search query filters the rules state by name`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val tiebreak = RuleBuilder().withUid(1).withName("Tiebreak rule").build()
            val advantage = RuleBuilder().withUid(2).withName("Advantage rule").build()
            val viewModel = createViewModel(
                FakeRuleRepository(rules = listOf(tiebreak, advantage))
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnSearchQueryChange("tie break"))
            runCurrent()

            assertEquals("tie break", viewModel.uiState.value.query)
            assertEquals(listOf(tiebreak), viewModel.uiState.value.rules)
        }

    @Test
    fun `rule filtering ignores case and accents`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val jose = RuleBuilder().withUid(1).withName("José rule").build()
            val other = RuleBuilder().withUid(2).withName("Other rule").build()
            val viewModel = createViewModel(FakeRuleRepository(rules = listOf(jose, other)))
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnSearchQueryChange("JOSE"))
            runCurrent()

            assertEquals(listOf(jose), viewModel.uiState.value.rules)
        }

    @Test
    fun `blank query restores the complete rules list`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rules = listOf(
                RuleBuilder().withUid(1).withName("Tiebreak rule").build(),
                RuleBuilder().withUid(2).withName("Advantage rule").build(),
            )
            val viewModel = createViewModel(FakeRuleRepository(rules = rules))
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnSearchQueryChange("tiebreak"))
            runCurrent()
            assertEquals(1, viewModel.uiState.value.rules.size)

            viewModel.onEvent(RulesEvent.OnSearchQueryChange(""))
            runCurrent()

            assertEquals(rules, viewModel.uiState.value.rules)
        }

    @Test
    fun `favourite event still targets the filtered rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val tiebreak = RuleBuilder().withUid(1)
                .withName("Tiebreak rule")
                .withFavourite(false)
                .build()
            val advantage = RuleBuilder().withUid(2).withName("Advantage rule").build()
            val repository = FakeRuleRepository(rules = listOf(tiebreak, advantage))
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnSearchQueryChange("tiebreak"))
            runCurrent()
            viewModel.onEvent(RulesEvent.OnToggleFavourite(tiebreak.uid))
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.rules.single().favourite)
            assertEquals(listOf(tiebreak.copy(favourite = true), advantage), repository.rules)
        }

    @Test
    fun `delete event still targets the filtered rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val tiebreak = RuleBuilder().withUid(1).withName("Tiebreak rule").build()
            val advantage = RuleBuilder().withUid(2).withName("Advantage rule").build()
            val repository = FakeRuleRepository(rules = listOf(tiebreak, advantage))
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnSearchQueryChange("tiebreak"))
            runCurrent()
            viewModel.onEvent(RulesEvent.OnDeleteRule(tiebreak.uid))
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.rules.isEmpty())
            assertEquals(listOf(advantage), repository.rules)
        }

    @Test
    fun `filters filter the rules state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val advantage = RuleBuilder().withUid(1)
                .withName("Advantage rule")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
                )
                .build()
            val goldenPoint = RuleBuilder().withUid(2)
                .withName("Golden rule")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
                )
                .build()
            val filters = RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE))
            val viewModel = createViewModel(
                FakeRuleRepository(rules = listOf(advantage, goldenPoint))
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnFiltersChange(filters))
            runCurrent()

            assertEquals(filters, viewModel.uiState.value.filters)
            assertEquals(listOf(advantage), viewModel.uiState.value.rules)
        }

    @Test
    fun `query and filters combine in the rules state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val matching = RuleBuilder().withUid(1)
                .withName("Advantage rule")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
                )
                .build()
            val wrongFilter = RuleBuilder().withUid(2)
                .withName("Advantage rule two")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
                )
                .build()
            val wrongQuery = RuleBuilder().withUid(3)
                .withName("Golden rule")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
                )
                .build()
            val viewModel = createViewModel(
                FakeRuleRepository(rules = listOf(matching, wrongFilter, wrongQuery))
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnSearchQueryChange("advantage rule"))
            viewModel.onEvent(
                RulesEvent.OnFiltersChange(
                    RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE))
                )
            )
            runCurrent()

            assertEquals(listOf(matching), viewModel.uiState.value.rules)
        }

    @Test
    fun `favourite event still targets a rule selected by the filters`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val advantage = RuleBuilder().withUid(1)
                .withName("Advantage rule")
                .withFavourite(false)
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
                )
                .build()
            val goldenPoint = RuleBuilder().withUid(2)
                .withName("Golden rule")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
                )
                .build()
            val repository = FakeRuleRepository(rules = listOf(advantage, goldenPoint))
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(
                RulesEvent.OnFiltersChange(
                    RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE))
                )
            )
            runCurrent()
            viewModel.onEvent(RulesEvent.OnToggleFavourite(advantage.uid))
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.rules.single().favourite)
            assertEquals(
                listOf(advantage.copy(favourite = true), goldenPoint),
                repository.rules,
            )
        }

    @Test
    fun `delete event still targets a rule selected by the filters`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val advantage = RuleBuilder().withUid(1)
                .withName("Advantage rule")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
                )
                .build()
            val goldenPoint = RuleBuilder().withUid(2)
                .withName("Golden rule")
                .withSetRules(
                    SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
                )
                .build()
            val repository = FakeRuleRepository(rules = listOf(advantage, goldenPoint))
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(
                RulesEvent.OnFiltersChange(
                    RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE))
                )
            )
            runCurrent()
            viewModel.onEvent(RulesEvent.OnDeleteRule(advantage.uid))
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.rules.isEmpty())
            assertEquals(listOf(goldenPoint), repository.rules)
        }

    @Test
    fun `favourite event toggles the rule inside the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(7).withFavourite(false).build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RulesEvent.OnToggleFavourite(rule.uid))
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.rules.single().favourite)
        }

    @Test
    fun `delete success publishes a success message and removes the rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(3).withName("Serve").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.uiState.collect {} }
            val messages = UiMessageRecorder(uiMessageManager, backgroundScope)
            runCurrent()

            viewModel.onEvent(RulesEvent.OnDeleteRule(rule.uid))
            advanceUntilIdle()
            runCurrent()

            val message = messages.messages.single()
            assertEquals(UiMessageType.SUCCESS, message.type)
            assertEquals(UiMessageAction.UndoDelete(EntityType.RULE, rule.uid), message.action)
            assertTrue(viewModel.uiState.value.rules.isEmpty())
            assertTrue(repository.allRules.single().isDeleted)
        }

    @Test
    fun `delete failure publishes an error message and keeps the rule`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(3).withName("Serve").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            repository.failNextDelete(OperationError.NotFound)
            val viewModel = createViewModel(repository)
            backgroundScope.launch { viewModel.uiState.collect {} }
            val messages = UiMessageRecorder(uiMessageManager, backgroundScope)
            runCurrent()

            viewModel.onEvent(RulesEvent.OnDeleteRule(rule.uid))
            advanceUntilIdle()
            runCurrent()

            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(listOf(rule), viewModel.uiState.value.rules)
        }

    @Test
    fun `back press emits the navigate back effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel(FakeRuleRepository())
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RulesEvent.OnBackPressed)
            runCurrent()

            assertEquals(listOf(RulesEffect.NavigateBack), effects.effects)
        }
}

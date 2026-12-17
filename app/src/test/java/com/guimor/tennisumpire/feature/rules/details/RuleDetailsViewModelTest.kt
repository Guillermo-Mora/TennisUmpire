package com.guimor.tennisumpire.feature.rules.details

import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.testing.builders.RuleBuilder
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
class RuleDetailsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val uiMessageManager = UiMessageManager()

    private fun createViewModel(repository: FakeRuleRepository, ruleUid: Int = 1) =
        RuleDetailsViewModel(
            ruleRepository = repository,
            uiMessageManager = uiMessageManager,
            ruleUid = ruleUid,
        )

    @Test
    fun `state exposes the rule from the flow and its identity`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(5).withName("Deciding set").build()
            val viewModel = createViewModel(
                repository = FakeRuleRepository(rules = listOf(rule)),
                ruleUid = rule.uid,
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            assertEquals(rule.uid, viewModel.uiState.value.ruleUid)
            assertEquals(rule, viewModel.uiState.value.rule)
        }

    @Test
    fun `favourite event toggles the rule inside the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(5).withFavourite(false).build()
            val viewModel = createViewModel(
                repository = FakeRuleRepository(rules = listOf(rule)),
                ruleUid = rule.uid,
            )
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            viewModel.onEvent(RuleDetailsEvent.OnToggleFavourite)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.rule?.favourite == true)
        }

    @Test
    fun `delete success emits a message and the navigate back effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(5).withName("Serve").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            val viewModel = createViewModel(repository = repository, ruleUid = rule.uid)
            backgroundScope.launch { viewModel.uiState.collect {} }
            val messages = UiMessageRecorder(uiMessageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(RuleDetailsEvent.OnDeleteRule)
            advanceUntilIdle()
            runCurrent()

            val message = messages.messages.single()
            assertEquals(UiMessageType.SUCCESS, message.type)
            assertEquals(UiMessageAction.UndoDelete(EntityType.RULE, rule.uid), message.action)
            assertEquals(listOf(RuleDetailsEffect.NavigateBack), effects.effects)
            assertTrue(repository.rules.isEmpty())
            assertTrue(repository.allRules.single().isDeleted)
        }

    @Test
    fun `delete failure emits an error and no navigation`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(5).withName("Serve").build()
            val repository = FakeRuleRepository(rules = listOf(rule))
            repository.failNextDelete(OperationError.NotFound)
            val viewModel = createViewModel(repository = repository, ruleUid = rule.uid)
            backgroundScope.launch { viewModel.uiState.collect {} }
            val messages = UiMessageRecorder(uiMessageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(RuleDetailsEvent.OnDeleteRule)
            advanceUntilIdle()
            runCurrent()

            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(emptyList<RuleDetailsEffect>(), effects.effects)
            assertEquals(listOf(rule), repository.rules)
        }

    @Test
    fun `edit event emits the navigate to edit effect with the rule id`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(5).build()
            val viewModel = createViewModel(
                repository = FakeRuleRepository(rules = listOf(rule)),
                ruleUid = rule.uid,
            )
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleDetailsEvent.OnEditRule)
            runCurrent()

            assertEquals(
                listOf(RuleDetailsEffect.NavigateToEditRule(ruleUid = rule.uid)),
                effects.effects
            )
        }

    @Test
    fun `duplicate event emits the navigate to duplicate effect with the rule id`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val rule = RuleBuilder().withUid(5).build()
            val viewModel = createViewModel(
                repository = FakeRuleRepository(rules = listOf(rule)),
                ruleUid = rule.uid,
            )
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleDetailsEvent.OnDuplicateRule)
            runCurrent()

            assertEquals(
                listOf(RuleDetailsEffect.NavigateToDuplicateRule(ruleUid = rule.uid)),
                effects.effects
            )
        }

    @Test
    fun `back press emits the navigate back effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel(FakeRuleRepository())
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(RuleDetailsEvent.OnBackPressed)
            runCurrent()

            assertEquals(listOf(RuleDetailsEffect.NavigateBack), effects.effects)
        }
}

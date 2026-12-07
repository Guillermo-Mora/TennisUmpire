package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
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

            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertTrue(viewModel.uiState.value.rules.isEmpty())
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

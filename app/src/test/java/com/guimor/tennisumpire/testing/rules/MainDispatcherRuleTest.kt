package com.guimor.tennisumpire.testing.rules

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRuleTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `main dispatcher is controlled by the rule and runs on virtual time`() =
        runTest(mainDispatcherRule.testDispatcher) {
            var executed = false
            launch(Dispatchers.Main) { executed = true }

            assertFalse(executed)

            advanceUntilIdle()

            assertTrue(executed)
        }
}

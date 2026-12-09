package com.guimor.tennisumpire.data.local.rule

import androidx.datastore.preferences.core.preferencesOf
import com.guimor.tennisumpire.data.preferences.PreferencesDataStoreKeys
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.testing.fakes.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DefaultRulesInitializerTest {
    private fun initializer(
        ruleRepository: FakeRuleRepository,
        userPreferencesRepository: UserPreferencesRepository,
    ) = DefaultRulesInitializer(
        ruleRepository = ruleRepository,
        userPreferencesRepository = userPreferencesRepository,
    )

    @Test
    fun `flag false inserts every default and sets the flag`() = runTest {
        val ruleRepository = FakeRuleRepository()
        val preferences = UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(),
            appScope = backgroundScope,
        )

        initializer(ruleRepository, preferences).ensureDefaults()

        assertEquals(DefaultRules.all.map { it.name }, ruleRepository.rules.map { it.name })
        assertTrue(preferences.areDefaultRulesSeeded())
    }

    @Test
    fun `flag true inserts nothing`() = runTest {
        val ruleRepository = FakeRuleRepository()
        val preferences = UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(
                preferencesOf(PreferencesDataStoreKeys.DEFAULT_RULES_SEEDED to true)
            ),
            appScope = backgroundScope,
        )

        initializer(ruleRepository, preferences).ensureDefaults()

        assertTrue(ruleRepository.rules.isEmpty())
    }

    @Test
    fun `a failed insert leaves the flag false and does not throw`() = runTest {
        val ruleRepository = FakeRuleRepository()
        ruleRepository.failNextInsert()
        val preferences = UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(),
            appScope = backgroundScope,
        )

        initializer(ruleRepository, preferences).ensureDefaults()

        assertTrue(ruleRepository.rules.isEmpty())
        assertFalse(preferences.areDefaultRulesSeeded())
    }
}

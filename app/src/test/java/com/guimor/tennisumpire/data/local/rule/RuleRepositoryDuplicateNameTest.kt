package com.guimor.tennisumpire.data.local.rule

import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RuleRepositoryDuplicateNameTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: RuleRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        )
            .setDriver(AndroidSQLiteDriver())
            .allowMainThreadQueries()
            .build()
        repository = RuleRepositoryImpl(database.ruleDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun insertRule(uid: Int, name: String) {
        repository.insertRule(RuleBuilder().withUid(uid).withName(name).build())
    }

    @Test
    fun `names match case insensitively and ignore surrounding spaces`() = runTest {
        insertRule(uid = 1, name = "Club Match")

        assertTrue(repository.existsRuleWithName("club match", excludeUid = 0))
        assertTrue(repository.existsRuleWithName("  CLUB MATCH ", excludeUid = 0))
    }

    @Test
    fun `accented characters match case insensitively`() = runTest {
        insertRule(uid = 1, name = "Copa Ángel")

        assertTrue(repository.existsRuleWithName("copa ángel", excludeUid = 0))
    }

    @Test
    fun `the edited rule is excluded from the check`() = runTest {
        insertRule(uid = 1, name = "My rule")

        assertFalse(repository.existsRuleWithName("My rule", excludeUid = 1))
        assertTrue(repository.existsRuleWithName("My rule", excludeUid = 0))
        assertTrue(repository.existsRuleWithName("My rule", excludeUid = 2))
    }

    @Test
    fun `a soft-deleted rule is ignored by the check`() = runTest {
        insertRule(uid = 1, name = "My rule")
        repository.deleteRule(1)

        assertFalse(repository.existsRuleWithName("my rule", excludeUid = 0))
        assertFalse(repository.existsRuleWithName("My rule", excludeUid = 2))
    }
}

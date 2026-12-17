package com.guimor.tennisumpire.data.local.rule

import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RuleRepositorySoftDeleteTest {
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
    fun `soft delete hides the rule from the list and flow while the row remains stored`() =
        runTest {
            insertRule(uid = 1, name = "Serve")
            insertRule(uid = 2, name = "Return")

            val result = repository.deleteRule(1)

            assertTrue(result is OperationResult.Success)
            assertEquals(listOf("Return"), repository.getAllRules().first().map { it.name })
            assertNull(repository.getRuleFlow(1).first())
            assertNotNull(repository.getRuleFlow(2).first())
            assertTrue(repository.getRule(1).isDeleted)
            assertFalse(repository.getRule(2).isDeleted)
        }

    @Test
    fun `restore makes a soft-deleted rule visible again`() = runTest {
        insertRule(uid = 1, name = "Serve")
        repository.deleteRule(1)

        val result = repository.restoreRule(1)

        assertTrue(result is OperationResult.Success)
        assertEquals(listOf("Serve"), repository.getAllRules().first().map { it.name })
        assertEquals(1, repository.getRuleFlow(1).first()?.uid)
        assertFalse(repository.getRule(1).isDeleted)
    }

    @Test
    fun `purge removes only soft-deleted rules`() = runTest {
        insertRule(uid = 1, name = "Serve")
        insertRule(uid = 2, name = "Return")
        repository.deleteRule(1)

        val purged = repository.purgeDeletedRules()

        assertEquals(1, purged)
        assertEquals(listOf("Return"), repository.getAllRules().first().map { it.name })
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restoreRule(1)
        )
        assertNotNull(repository.getRuleFlow(2).first())
    }

    @Test
    fun `name checks ignore soft-deleted rules while still detecting active duplicates`() =
        runTest {
            insertRule(uid = 1, name = "Serve")
            insertRule(uid = 2, name = "Return")
            assertTrue(repository.existsRuleWithName("serve", excludeUid = 0))

            repository.deleteRule(1)

            assertFalse(repository.existsRuleWithName("serve", excludeUid = 0))
            insertRule(uid = 3, name = "Serve")
            assertTrue(repository.existsRuleWithName("SERVE", excludeUid = 0))
            assertTrue(repository.existsRuleWithName("Return", excludeUid = 0))
        }

    @Test
    fun `inserting a batch reuses the name of a soft-deleted rule`() = runTest {
        insertRule(uid = 1, name = "Serve")
        repository.deleteRule(1)

        val result = repository.insertRules(
            listOf(RuleBuilder().withUid(0).withName("Serve").build())
        )

        assertTrue(result is OperationResult.Success)
        val active = repository.getAllRules().first()
        assertEquals(listOf("Serve"), active.map { it.name })
        assertFalse(active.single().isDeleted)
        assertEquals(2, active.single().uid)
    }

    @Test
    fun `delete on a missing or already-deleted rule returns not found`() = runTest {
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.deleteRule(999)
        )
        insertRule(uid = 1, name = "Serve")

        assertTrue(repository.deleteRule(1) is OperationResult.Success)
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.deleteRule(1)
        )
        assertTrue(repository.getRule(1).isDeleted)
    }

    @Test
    fun `restore on a missing or active rule returns not found`() = runTest {
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restoreRule(999)
        )
        insertRule(uid = 1, name = "Serve")

        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restoreRule(1)
        )
        assertFalse(repository.getRule(1).isDeleted)

        repository.deleteRule(1)
        assertTrue(repository.restoreRule(1) is OperationResult.Success)
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restoreRule(1)
        )
    }
}

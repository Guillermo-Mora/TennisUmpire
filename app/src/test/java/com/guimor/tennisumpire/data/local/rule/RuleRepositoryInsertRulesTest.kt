package com.guimor.tennisumpire.data.local.rule

import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RuleRepositoryInsertRulesTest {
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

    @Test
    fun `inserting the same batch twice keeps one row per name`() = runTest {
        val batch = listOf(
            RuleBuilder().withUid(0).withName("Default A").build(),
            RuleBuilder().withUid(0).withName("Default B").build(),
        )

        repository.insertRules(batch)
        repository.insertRules(batch)

        val stored = repository.getAllRules().first()

        assertEquals(listOf("Default A", "Default B"), stored.map { it.name })
    }

    @Test
    fun `inserting a batch keeps an existing rule with the same name`() = runTest {
        repository.insertRule(
            RuleBuilder()
                .withUid(0)
                .withName("Default A")
                .withSetsQuantity(5)
                .withFavourite(true)
                .build()
        )
        val storedBefore = repository.getAllRules().first().single()

        repository.insertRules(
            listOf(
                RuleBuilder().withUid(0).withName("Default A").withSetsQuantity(3).build(),
                RuleBuilder().withUid(0).withName("Default B").build(),
            )
        )

        val stored = repository.getAllRules().first()

        assertEquals(2, stored.size)
        assertEquals(storedBefore, stored.first { it.name == "Default A" })
    }
}

package com.guimor.tennisumpire.data.local.player

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlayerRepositorySoftDeleteTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: PlayerRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        )
            .setDriver(AndroidSQLiteDriver())
            .allowMainThreadQueries()
            .build()
        repository = PlayerRepositoryImpl(database.playerDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun insertPlayer(uid: Int, firstName: String, lastName: String) {
        repository.insertPlayer(
            PlayerBuilder()
                .withUid(uid)
                .withFirstName(firstName)
                .withLastName(lastName)
                .build()
        )
    }

    private suspend fun activeUids(): List<Int> {
        val result = repository.getAllPlayers().load(
            PagingSource.LoadParams.Refresh<Int>(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false,
            )
        ) as PagingSource.LoadResult.Page
        return result.data.map { it.uid }
    }

    @Test
    fun `soft delete hides the player from the list and flow while the row remains stored`() =
        runTest {
            insertPlayer(uid = 1, firstName = "Ana", lastName = "Ruiz")
            insertPlayer(uid = 2, firstName = "Luis", lastName = "Paz")

            val result = repository.deletePlayer(1)

            assertTrue(result is OperationResult.Success)
            assertEquals(listOf(2), activeUids())
            assertNull(repository.getPlayerFlow(1).first())
            assertEquals(2, repository.getPlayerFlow(2).first()?.uid)
            assertTrue(repository.getPlayer(1).isDeleted)
            assertFalse(repository.getPlayer(2).isDeleted)
        }

    @Test
    fun `restore makes a soft-deleted player visible again`() = runTest {
        insertPlayer(uid = 1, firstName = "Ana", lastName = "Ruiz")
        repository.deletePlayer(1)

        val result = repository.restorePlayer(1)

        assertTrue(result is OperationResult.Success)
        assertEquals(listOf(1), activeUids())
        assertEquals(1, repository.getPlayerFlow(1).first()?.uid)
        assertFalse(repository.getPlayer(1).isDeleted)
    }

    @Test
    fun `purge removes only soft-deleted players`() = runTest {
        insertPlayer(uid = 1, firstName = "Ana", lastName = "Ruiz")
        insertPlayer(uid = 2, firstName = "Luis", lastName = "Paz")
        repository.deletePlayer(1)

        val purged = repository.purgeDeletedPlayers()

        assertEquals(1, purged)
        assertEquals(listOf(2), activeUids())
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restorePlayer(1)
        )
        assertEquals(2, repository.getPlayerFlow(2).first()?.uid)
    }

    @Test
    fun `name checks ignore soft-deleted players while still detecting active duplicates`() =
        runTest {
            insertPlayer(uid = 1, firstName = "Ana", lastName = "Ruiz")
            insertPlayer(uid = 2, firstName = "Luis", lastName = "Paz")
            assertTrue(repository.existsPlayerWithName("Ana", "Ruiz", excludeUid = 0))

            repository.deletePlayer(1)

            assertFalse(repository.existsPlayerWithName("Ana", "Ruiz", excludeUid = 0))
            insertPlayer(uid = 3, firstName = "Ana", lastName = "Ruiz")
            assertTrue(repository.existsPlayerWithName("Ana", "Ruiz", excludeUid = 0))
            assertTrue(repository.existsPlayerWithName("Luis", "Paz", excludeUid = 0))
        }

    @Test
    fun `delete on a missing or already-deleted player returns not found`() = runTest {
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.deletePlayer(999)
        )
        insertPlayer(uid = 1, firstName = "Ana", lastName = "Ruiz")

        assertTrue(repository.deletePlayer(1) is OperationResult.Success)
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.deletePlayer(1)
        )
        assertTrue(repository.getPlayer(1).isDeleted)
    }

    @Test
    fun `restore on a missing or active player returns not found`() = runTest {
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restorePlayer(999)
        )
        insertPlayer(uid = 1, firstName = "Ana", lastName = "Ruiz")

        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restorePlayer(1)
        )
        assertFalse(repository.getPlayer(1).isDeleted)

        repository.deletePlayer(1)
        assertTrue(repository.restorePlayer(1) is OperationResult.Success)
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restorePlayer(1)
        )
    }
}

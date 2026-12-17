package com.guimor.tennisumpire.data.local.player

import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlayerRepositoryDuplicateNameTest {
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

    @Test
    fun `each field matches case insensitively and ignores surrounding spaces`() = runTest {
        insertPlayer(uid = 1, firstName = "Pablo", lastName = "Mora")

        assertTrue(repository.existsPlayerWithName("pablo", "MORA", excludeUid = 0))
        assertTrue(repository.existsPlayerWithName(" Pablo ", " Mora ", excludeUid = 0))
    }

    @Test
    fun `accented characters match case insensitively`() = runTest {
        insertPlayer(uid = 1, firstName = "Álvaro", lastName = "Núñez")

        assertTrue(repository.existsPlayerWithName("álvaro", "núñez", excludeUid = 0))
    }

    @Test
    fun `names are compared field by field`() = runTest {
        insertPlayer(uid = 1, firstName = "Guillermo Mora", lastName = "Mortes")

        assertFalse(repository.existsPlayerWithName("Guillermo", "Mora Mortes", excludeUid = 0))
    }

    @Test
    fun `the edited player is excluded from the check`() = runTest {
        insertPlayer(uid = 1, firstName = "Ned", lastName = "Kelly")

        assertFalse(repository.existsPlayerWithName("Ned", "Kelly", excludeUid = 1))
        assertTrue(repository.existsPlayerWithName("Ned", "Kelly", excludeUid = 0))
        assertTrue(repository.existsPlayerWithName("Ned", "Kelly", excludeUid = 2))
    }

    @Test
    fun `a soft-deleted player is ignored by the check`() = runTest {
        insertPlayer(uid = 1, firstName = "Ned", lastName = "Kelly")
        repository.deletePlayer(1)

        assertFalse(repository.existsPlayerWithName("Ned", "Kelly", excludeUid = 0))
        assertFalse(repository.existsPlayerWithName("Ned", "Kelly", excludeUid = 2))
    }
}

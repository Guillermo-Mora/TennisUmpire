package com.guimor.tennisumpire.data.local.match

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.room.useWriterConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchSetBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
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
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class MatchRepositoryMutationTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: MatchRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        )
            .setDriver(AndroidSQLiteDriver())
            .allowMainThreadQueries()
            .build()
        repository = MatchRepositoryImpl(database.matchDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `create returns the generated id and assigns it to header and children`() = runTest {
        val details = MatchWithDetailsBuilder()
            .withMatch(
                MatchBuilder()
                    .withUid(0)
                    .withPlayedOn(LocalDate.of(2026, 5, 20))
                    .build()
            )
            .withParticipants(
                listOf(
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(1)
                        .withPlayerUid(null)
                        .withDisplayName("Guest One")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_TWO)
                        .withSlot(1)
                        .withPlayerUid(null)
                        .withDisplayName("Guest Two")
                        .build(),
                )
            )
            .withSets(
                listOf(
                    MatchSetBuilder()
                        .withMatchUid(0)
                        .withSetNumber(1)
                        .withTeamOneGames(6)
                        .withTeamTwoGames(4)
                        .build()
                )
            )
            .build()

        val result = repository.insertMatch(details)

        assertTrue(result is OperationResult.Success)
        val matchId = (result as OperationResult.Success).value
        assertTrue(matchId > 0)
        val stored = repository.getMatch(matchId)
        assertEquals(matchId, stored.match.uid)
        assertTrue(stored.participants.all { it.matchUid == matchId })
        assertTrue(stored.sets.all { it.matchUid == matchId })
        assertEquals(1, countRows("Match"))
        assertEquals(2, countRows("MatchParticipant"))
        assertEquals(1, countRows("MatchSet"))
    }

    @Test
    fun `create rolls back header, participants, and sets when a child fails`() = runTest {
        val failing = MatchWithDetailsBuilder()
            .withMatch(MatchBuilder().withUid(0).build())
            .withParticipants(
                listOf(
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(1)
                        .withPlayerUid(null)
                        .withDisplayName("First")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(1)
                        .withPlayerUid(null)
                        .withDisplayName("Duplicate slot")
                        .build(),
                )
            )
            .withSets(
                listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build())
            )
            .build()
        var thrown: Exception? = null

        try {
            repository.insertMatch(failing)
        } catch (error: Exception) {
            thrown = error
        }

        assertNotNull(thrown)
        assertEquals(0, countRows("Match"))
        assertEquals(0, countRows("MatchParticipant"))
        assertEquals(0, countRows("MatchSet"))
    }

    @Test
    fun `edit replaces the header, participants, and sets`() = runTest {
        database.playerDao().insertPlayer(PlayerBuilder().withUid(1).build())
        database.playerDao().insertPlayer(PlayerBuilder().withUid(2).build())
        database.playerDao().insertPlayer(PlayerBuilder().withUid(3).build())
        val matchId = (repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(0)
                        .withMatchType(MatchType.SINGLES)
                        .withPlayedOn(LocalDate.of(2026, 1, 1))
                        .withWinnerSide(TeamSide.TEAM_ONE)
                        .build()
                )
                .withParticipants(
                    listOf(
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withSide(TeamSide.TEAM_ONE)
                            .withSlot(1)
                            .withPlayerUid(1)
                            .withDisplayName("Nina")
                            .build(),
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withSide(TeamSide.TEAM_TWO)
                            .withSlot(1)
                            .withPlayerUid(2)
                            .withDisplayName("Guillermo")
                            .build(),
                    )
                )
                .withSets(listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build()))
                .build()
        ) as OperationResult.Success).value

        val editedDetails = MatchWithDetailsBuilder()
            .withMatch(
                MatchBuilder()
                    .withUid(matchId)
                    .withMatchType(MatchType.DOUBLES)
                    .withPlayedOn(LocalDate.of(2026, 2, 2))
                    .withWinnerSide(TeamSide.TEAM_TWO)
                    .build()
            )
            .withParticipants(
                listOf(
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(1)
                        .withPlayerUid(1)
                        .withDisplayName("Nina")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(2)
                        .withPlayerUid(null)
                        .withDisplayName("Guest")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_TWO)
                        .withSlot(1)
                        .withPlayerUid(3)
                        .withDisplayName("Lucía")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_TWO)
                        .withSlot(2)
                        .withPlayerUid(null)
                        .withDisplayName(null)
                        .build(),
                )
            )
            .withSets(
                listOf(
                    MatchSetBuilder()
                        .withMatchUid(0)
                        .withSetNumber(1)
                        .withTeamOneGames(6)
                        .withTeamTwoGames(4)
                        .build(),
                    MatchSetBuilder()
                        .withMatchUid(0)
                        .withSetNumber(2)
                        .withTeamOneGames(7)
                        .withTeamTwoGames(6)
                        .withTeamOneTiebreakPoints(7)
                        .withTeamTwoTiebreakPoints(5)
                        .build(),
                )
            )
            .build()

        val result = repository.editMatch(editedDetails)

        assertEquals(OperationResult.Success(Unit), result)
        val stored = repository.getMatch(matchId)
        assertEquals(MatchType.DOUBLES, stored.match.matchType)
        assertEquals(LocalDate.of(2026, 2, 2), stored.match.playedOn)
        assertEquals(TeamSide.TEAM_TWO, stored.match.winnerSide)
        assertEquals(4, stored.participants.size)
        assertEquals(
            listOf(
                TeamSide.TEAM_ONE to 1,
                TeamSide.TEAM_ONE to 2,
                TeamSide.TEAM_TWO to 1,
                TeamSide.TEAM_TWO to 2,
            ),
            stored.participants.map { it.side to it.slot }
        )
        assertTrue(stored.participants.all { it.matchUid == matchId })
        assertEquals(listOf(1, 2), stored.sets.map { it.setNumber })
        assertEquals(7, stored.sets[1].teamOneTiebreakPoints)
        assertEquals(5, stored.sets[1].teamTwoTiebreakPoints)
        assertTrue(stored.sets.all { it.matchUid == matchId })
        assertEquals(4, countRows("MatchParticipant"))
        assertEquals(2, countRows("MatchSet"))
    }

    @Test
    fun `edit rolls back header and children when child replacement fails`() = runTest {
        val matchId = (repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(0)
                        .withPlayedOn(LocalDate.of(2026, 1, 1))
                        .build()
                )
                .withParticipants(
                    listOf(
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withSide(TeamSide.TEAM_ONE)
                            .withSlot(1)
                            .withPlayerUid(null)
                            .withDisplayName("Original one")
                            .build(),
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withSide(TeamSide.TEAM_TWO)
                            .withSlot(1)
                            .withPlayerUid(null)
                            .withDisplayName("Original two")
                            .build(),
                    )
                )
                .withSets(listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build()))
                .build()
        ) as OperationResult.Success).value
        val before = repository.getMatch(matchId)
        val failingEdit = MatchWithDetailsBuilder()
            .withMatch(
                MatchBuilder()
                    .withUid(matchId)
                    .withMatchType(MatchType.DOUBLES)
                    .withPlayedOn(LocalDate.of(2026, 4, 4))
                    .withWinnerSide(TeamSide.TEAM_TWO)
                    .build()
            )
            .withParticipants(
                listOf(
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(2)
                        .withPlayerUid(null)
                        .withDisplayName("First")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(2)
                        .withPlayerUid(null)
                        .withDisplayName("Duplicate slot")
                        .build(),
                )
            )
            .withSets(
                listOf(
                    MatchSetBuilder()
                        .withMatchUid(0)
                        .withSetNumber(2)
                        .withTeamOneTiebreakPoints(10)
                        .withTeamTwoTiebreakPoints(8)
                        .build()
                )
            )
            .build()
        var thrown: Exception? = null

        try {
            repository.editMatch(failingEdit)
        } catch (error: Exception) {
            thrown = error
        }

        assertNotNull(thrown)
        assertEquals(before, repository.getMatch(matchId))
        assertEquals(1, countRows("Match"))
        assertEquals(2, countRows("MatchParticipant"))
        assertEquals(1, countRows("MatchSet"))
    }

    @Test
    fun `edit on a missing or soft-deleted match reports not found without changing rows`() =
        runTest {
            val missingEdit = MatchWithDetailsBuilder()
                .withMatch(MatchBuilder().withUid(999).build())
                .build()
            assertEquals(
                OperationResult.Failure(OperationError.NotFound),
                repository.editMatch(missingEdit)
            )
            assertEquals(0, countRows("Match"))

            val matchId = (repository.insertMatch(
                MatchWithDetailsBuilder()
                    .withMatch(MatchBuilder().withUid(0).build())
                    .withParticipants(
                        listOf(
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withPlayerUid(null)
                                .withDisplayName("Nina")
                                .build()
                        )
                    )
                    .withSets(listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build()))
                    .build()
            ) as OperationResult.Success).value
            assertEquals(OperationResult.Success(Unit), repository.deleteMatch(matchId))
            val deletedBefore = repository.getMatch(matchId)
            val editDeleted = MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(matchId)
                        .withMatchType(MatchType.DOUBLES)
                        .withPlayedOn(LocalDate.of(2026, 8, 8))
                        .withWinnerSide(TeamSide.TEAM_TWO)
                        .build()
                )
                .withParticipants(emptyList())
                .withSets(emptyList())
                .build()

            val result = repository.editMatch(editDeleted)

            assertEquals(OperationResult.Failure(OperationError.NotFound), result)
            assertEquals(deletedBefore, repository.getMatch(matchId))
            assertEquals(1, countRows("Match"))
            assertEquals(1, countRows("MatchParticipant"))
            assertEquals(1, countRows("MatchSet"))
        }

    @Test
    fun `delete and restore map missing and wrong-state rows to not found`() = runTest {
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.deleteMatch(999)
        )
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restoreMatch(999)
        )
        val matchId = (repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(MatchBuilder().withUid(0).build())
                .withParticipants(
                    listOf(
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withPlayerUid(null)
                            .withDisplayName("Nina")
                            .build()
                    )
                )
                .withSets(listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build()))
                .build()
        ) as OperationResult.Success).value
        val active = repository.getMatch(matchId)

        assertEquals(OperationResult.Success(Unit), repository.deleteMatch(matchId))
        val deleted = repository.getMatch(matchId)
        assertTrue(deleted.match.isDeleted)
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.deleteMatch(matchId)
        )
        assertEquals(deleted, repository.getMatch(matchId))

        assertEquals(OperationResult.Success(Unit), repository.restoreMatch(matchId))
        val restored = repository.getMatch(matchId)
        assertFalse(restored.match.isDeleted)
        assertEquals(active, restored)
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restoreMatch(matchId)
        )
        assertEquals(restored, repository.getMatch(matchId))
    }

    @Test
    fun `purge removes only deleted matches and cascades to their children`() = runTest {
        val activeId = (repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(MatchBuilder().withUid(0).build())
                .withParticipants(
                    listOf(
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withSide(TeamSide.TEAM_ONE)
                            .withSlot(1)
                            .withPlayerUid(null)
                            .withDisplayName("Active one")
                            .build(),
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withSide(TeamSide.TEAM_TWO)
                            .withSlot(1)
                            .withPlayerUid(null)
                            .withDisplayName("Active two")
                            .build(),
                    )
                )
                .withSets(listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build()))
                .build()
        ) as OperationResult.Success).value
        val activeBefore = repository.getMatch(activeId)
        val deletedId = (repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(MatchBuilder().withUid(0).build())
                .withParticipants(
                    listOf(
                        MatchParticipantBuilder()
                            .withMatchUid(0)
                            .withPlayerUid(null)
                            .withDisplayName("Deleted player")
                            .build()
                    )
                )
                .withSets(listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build()))
                .build()
        ) as OperationResult.Success).value
        assertEquals(OperationResult.Success(Unit), repository.deleteMatch(deletedId))
        assertEquals(2, countRows("Match"))
        assertEquals(3, countRows("MatchParticipant"))
        assertEquals(2, countRows("MatchSet"))

        val purged = repository.purgeDeletedMatches()

        assertEquals(1, purged)
        assertEquals(1, countRows("Match"))
        assertEquals(2, countRows("MatchParticipant"))
        assertEquals(1, countRows("MatchSet"))
        assertEquals(activeBefore, repository.getMatch(activeId))
        val page = repository.getAllMatches().load(
            PagingSource.LoadParams.Refresh<Int>(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false,
            )
        ) as PagingSource.LoadResult.Page
        assertEquals(listOf(activeId), page.data.map { it.match.uid })
        assertEquals(0, repository.purgeDeletedMatches())
    }

    @Test
    fun `a completed result can omit a winner and default to the current date`() = runTest {
        val matchId = (repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(
                    Match(
                        status = MatchStatus.COMPLETED,
                        matchType = MatchType.SINGLES,
                    )
                )
                .withParticipants(emptyList())
                .withSets(emptyList())
                .build()
        ) as OperationResult.Success).value

        val stored = repository.getMatch(matchId).match

        assertEquals(MatchStatus.COMPLETED, stored.status)
        assertEquals(LocalDate.now(), stored.playedOn)
        assertNull(stored.winnerSide)
    }

    @Test
    fun `duration saves, reads back, and clears on edit`() = runTest {
        val matchId = (repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(0)
                        .withDurationMinutes(135)
                        .build()
                )
                .withParticipants(emptyList())
                .withSets(emptyList())
                .build()
        ) as OperationResult.Success).value

        assertEquals(135, repository.getMatch(matchId).match.durationMinutes)

        val cleared = MatchWithDetailsBuilder()
            .withMatch(
                MatchBuilder()
                    .withUid(matchId)
                    .withDurationMinutes(null)
                    .build()
            )
            .withParticipants(emptyList())
            .withSets(emptyList())
            .build()

        assertEquals(OperationResult.Success(Unit), repository.editMatch(cleared))
        assertNull(repository.getMatch(matchId).match.durationMinutes)
    }

    private suspend fun countRows(table: String): Int =
        database.useWriterConnection { connection ->
            connection.usePrepared("SELECT COUNT(*) FROM `$table`") { statement ->
                if (statement.step()) statement.getInt(0) else 0
            }
        }
}

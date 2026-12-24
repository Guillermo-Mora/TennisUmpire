package com.guimor.tennisumpire.data.local.match

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchSetBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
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
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class MatchRepositoryReadTest {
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
    fun `stored singles and doubles preserve participants including guests and unselected slots`() =
        runTest {
            database.playerDao().insertPlayer(PlayerBuilder().withUid(1).build())
            database.playerDao().insertPlayer(PlayerBuilder().withUid(2).build())
            database.playerDao().insertPlayer(PlayerBuilder().withUid(3).build())

            val singlesId = (repository.insertMatch(
                MatchWithDetailsBuilder()
                    .withMatch(MatchBuilder().withUid(0).withMatchType(MatchType.SINGLES).build())
                    .withParticipants(
                        listOf(
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withSide(TeamSide.TEAM_TWO)
                                .withSlot(1)
                                .withPlayerUid(2)
                                .withDisplayName("Guillermo Mora")
                                .build(),
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withSide(TeamSide.TEAM_ONE)
                                .withSlot(1)
                                .withPlayerUid(1)
                                .withDisplayName("Nina Larsson")
                                .build(),
                        )
                    )
                    .withSets(emptyList())
                    .build()
            ) as OperationResult.Success).value

            val doublesId = (repository.insertMatch(
                MatchWithDetailsBuilder()
                    .withMatch(MatchBuilder().withUid(0).withMatchType(MatchType.DOUBLES).build())
                    .withParticipants(
                        listOf(
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withSide(TeamSide.TEAM_TWO)
                                .withSlot(2)
                                .withPlayerUid(null)
                                .withDisplayName(null)
                                .build(),
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withSide(TeamSide.TEAM_ONE)
                                .withSlot(2)
                                .withPlayerUid(null)
                                .withDisplayName("Guest Player")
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
                                .withSide(TeamSide.TEAM_ONE)
                                .withSlot(1)
                                .withPlayerUid(1)
                                .withDisplayName("Nina Larsson")
                                .build(),
                        )
                    )
                    .withSets(emptyList())
                    .build()
            ) as OperationResult.Success).value

            val singles = repository.getMatch(singlesId)
            assertNull(singles.match.surfaceId)
            assertEquals(
                listOf(TeamSide.TEAM_ONE to 1, TeamSide.TEAM_TWO to 1),
                singles.participants.map { it.side to it.slot }
            )
            assertEquals(listOf(1, 2), singles.participants.map { it.playerUid })
            assertEquals(
                listOf("Nina Larsson", "Guillermo Mora"),
                singles.participants.map { it.displayName }
            )
            assertTrue(singles.participants.all { it.matchUid == singlesId })

            val doubles = repository.getMatch(doublesId)
            assertEquals(
                listOf(
                    TeamSide.TEAM_ONE to 1,
                    TeamSide.TEAM_ONE to 2,
                    TeamSide.TEAM_TWO to 1,
                    TeamSide.TEAM_TWO to 2,
                ),
                doubles.participants.map { it.side to it.slot }
            )
            assertEquals(
                listOf<Int?>(1, null, 3, null),
                doubles.participants.map { it.playerUid }
            )
            assertEquals(
                listOf("Nina Larsson", "Guest Player", "Lucía", null),
                doubles.participants.map { it.displayName }
            )
            assertTrue(doubles.participants.all { it.matchUid == doublesId })
        }

    @Test
    fun `sets preserve normal, tiebreak, and supertiebreak shapes in set-number order`() =
        runTest {
            val matchId = (repository.insertMatch(
                MatchWithDetailsBuilder()
                    .withMatch(MatchBuilder().withUid(0).build())
                    .withParticipants(emptyList())
                    .withSets(
                        listOf(
                            MatchSetBuilder()
                                .withMatchUid(0)
                                .withSetNumber(3)
                                .withTeamOneGames(null)
                                .withTeamTwoGames(null)
                                .withTeamOneTiebreakPoints(10)
                                .withTeamTwoTiebreakPoints(7)
                                .build(),
                            MatchSetBuilder()
                                .withMatchUid(0)
                                .withSetNumber(1)
                                .withTeamOneGames(6)
                                .withTeamTwoGames(4)
                                .withTeamOneTiebreakPoints(null)
                                .withTeamTwoTiebreakPoints(null)
                                .build(),
                            MatchSetBuilder()
                                .withMatchUid(0)
                                .withSetNumber(2)
                                .withTeamOneGames(7)
                                .withTeamTwoGames(6)
                                .withTeamOneTiebreakPoints(7)
                                .withTeamTwoTiebreakPoints(4)
                                .build(),
                        )
                    )
                    .build()
            ) as OperationResult.Success).value

            val sets = repository.getMatch(matchId).sets

            assertEquals(listOf(1, 2, 3), sets.map { it.setNumber })
            assertTrue(sets.all { it.matchUid == matchId })
            assertEquals(6, sets[0].teamOneGames)
            assertEquals(4, sets[0].teamTwoGames)
            assertNull(sets[0].teamOneTiebreakPoints)
            assertNull(sets[0].teamTwoTiebreakPoints)
            assertEquals(7, sets[1].teamOneGames)
            assertEquals(6, sets[1].teamTwoGames)
            assertEquals(7, sets[1].teamOneTiebreakPoints)
            assertEquals(4, sets[1].teamTwoTiebreakPoints)
            assertNull(sets[2].teamOneGames)
            assertNull(sets[2].teamTwoGames)
            assertEquals(10, sets[2].teamOneTiebreakPoints)
            assertEquals(7, sets[2].teamTwoTiebreakPoints)
        }

    @Test
    fun `paged matches order by status, date, and uid and exclude deleted matches`() = runTest {
        insertMatch(uid = 1, status = MatchStatus.COMPLETED, playedOn = LocalDate.of(2026, 1, 1))
        insertMatch(uid = 2, status = MatchStatus.COMPLETED, playedOn = LocalDate.of(2026, 3, 1))
        insertMatch(uid = 3, status = MatchStatus.COMPLETED, playedOn = LocalDate.of(2026, 3, 1))
        insertMatch(uid = 4, status = MatchStatus.IN_PROGRESS, playedOn = LocalDate.of(2025, 12, 1))
        insertMatch(
            uid = 5,
            status = MatchStatus.IN_PROGRESS,
            playedOn = LocalDate.of(2026, 2, 1),
            participants = listOf(
                MatchParticipantBuilder()
                    .withMatchUid(0)
                    .withSide(TeamSide.TEAM_TWO)
                    .withSlot(1)
                    .withPlayerUid(null)
                    .withDisplayName("Guest")
                    .build(),
                MatchParticipantBuilder()
                    .withMatchUid(0)
                    .withSide(TeamSide.TEAM_ONE)
                    .withSlot(1)
                    .withPlayerUid(null)
                    .withDisplayName("Home")
                    .build(),
            ),
            sets = listOf(
                MatchSetBuilder().withMatchUid(0).withSetNumber(2).build(),
                MatchSetBuilder().withMatchUid(0).withSetNumber(1).build(),
            ),
        )
        insertMatch(
            uid = 6,
            status = MatchStatus.COMPLETED,
            playedOn = LocalDate.of(2026, 2, 1),
            isDeleted = true,
        )
        insertMatch(uid = 7, status = MatchStatus.COMPLETED, playedOn = LocalDate.of(2026, 2, 1))

        val loaded = loadAllPages(pageSize = 2)

        assertEquals(listOf(5, 4, 3, 2, 7, 1), loaded.map { it.match.uid })
        val inProgress = loaded.first()
        assertEquals(
            listOf(TeamSide.TEAM_ONE to 1, TeamSide.TEAM_TWO to 1),
            inProgress.participants.map { it.side to it.slot }
        )
        assertEquals(listOf(1, 2), inProgress.sets.map { it.setNumber })
        assertTrue(inProgress.participants.all { it.matchUid == 5 })
        assertTrue(inProgress.sets.all { it.matchUid == 5 })
    }

    @Test
    fun `direct and observed reads return ordered details and track delete and restore`() =
        runTest {
            val matchId = (repository.insertMatch(
                MatchWithDetailsBuilder()
                    .withMatch(MatchBuilder().withUid(0).build())
                    .withParticipants(
                        listOf(
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withSide(TeamSide.TEAM_TWO)
                                .withSlot(1)
                                .withPlayerUid(null)
                                .withDisplayName("Away")
                                .build(),
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withSide(TeamSide.TEAM_ONE)
                                .withSlot(2)
                                .withPlayerUid(null)
                                .withDisplayName("Home 2")
                                .build(),
                            MatchParticipantBuilder()
                                .withMatchUid(0)
                                .withSide(TeamSide.TEAM_ONE)
                                .withSlot(1)
                                .withPlayerUid(null)
                                .withDisplayName("Home 1")
                                .build(),
                        )
                    )
                    .withSets(
                        listOf(
                            MatchSetBuilder().withMatchUid(0).withSetNumber(2).build(),
                            MatchSetBuilder().withMatchUid(0).withSetNumber(1).build(),
                        )
                    )
                    .build()
            ) as OperationResult.Success).value

            val direct = repository.getMatch(matchId)
            assertEquals(matchId, direct.match.uid)
            assertEquals(
                listOf(
                    TeamSide.TEAM_ONE to 1,
                    TeamSide.TEAM_ONE to 2,
                    TeamSide.TEAM_TWO to 1,
                ),
                direct.participants.map { it.side to it.slot }
            )
            assertEquals(listOf(1, 2), direct.sets.map { it.setNumber })
            assertEquals(direct, repository.getMatchFlow(matchId).first())
            assertNull(repository.getMatchFlow(999).first())

            assertEquals(OperationResult.Success(Unit), repository.deleteMatch(matchId))

            assertNull(repository.getMatchFlow(matchId).first())
            val deleted = repository.getMatch(matchId)
            assertTrue(deleted.match.isDeleted)
            assertEquals(direct.participants, deleted.participants)
            assertEquals(direct.sets, deleted.sets)

            assertEquals(OperationResult.Success(Unit), repository.restoreMatch(matchId))

            val restored = repository.getMatchFlow(matchId).first()
            assertNotNull(restored)
            assertEquals(direct, restored)
            assertFalse(restored!!.match.isDeleted)
        }

    private suspend fun insertMatch(
        uid: Int,
        status: MatchStatus,
        playedOn: LocalDate,
        isDeleted: Boolean = false,
        participants: List<MatchParticipant> = emptyList(),
        sets: List<MatchSet> = emptyList(),
    ): Int = (repository.insertMatch(
        MatchWithDetailsBuilder()
            .withMatch(
                MatchBuilder()
                    .withUid(uid)
                    .withStatus(status)
                    .withPlayedOn(playedOn)
                    .withIsDeleted(isDeleted)
                    .build()
            )
            .withParticipants(participants)
            .withSets(sets)
            .build()
    ) as OperationResult.Success).value

    private suspend fun loadAllPages(pageSize: Int): List<MatchWithDetails> {
        val source = repository.getAllMatches()
        val loaded = mutableListOf<MatchWithDetails>()
        var params: PagingSource.LoadParams<Int> = PagingSource.LoadParams.Refresh(
            key = null,
            loadSize = pageSize,
            placeholdersEnabled = false,
        )
        while (true) {
            val page = source.load(params) as PagingSource.LoadResult.Page
            loaded += page.data
            val nextKey = page.nextKey ?: break
            params = PagingSource.LoadParams.Append(
                key = nextKey,
                loadSize = pageSize,
                placeholdersEnabled = false,
            )
        }
        return loaded
    }
}

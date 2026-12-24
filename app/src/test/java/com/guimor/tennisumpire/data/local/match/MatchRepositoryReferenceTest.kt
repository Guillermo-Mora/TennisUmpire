package com.guimor.tennisumpire.data.local.match

import androidx.room.Room
import androidx.room.execSQL
import androidx.room.useWriterConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.data.local.player.PlayerRepositoryImpl
import com.guimor.tennisumpire.data.local.rule.RuleRepositoryImpl
import com.guimor.tennisumpire.data.local.surface.SurfaceRepositoryImpl
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchSetBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import com.guimor.tennisumpire.testing.builders.SurfaceBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MatchRepositoryReferenceTest {
    private lateinit var database: AppDatabase
    private lateinit var matchRepository: MatchRepositoryImpl
    private lateinit var ruleRepository: RuleRepositoryImpl
    private lateinit var playerRepository: PlayerRepositoryImpl
    private lateinit var surfaceRepository: SurfaceRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        )
            .setDriver(AndroidSQLiteDriver())
            .allowMainThreadQueries()
            .build()
        matchRepository = MatchRepositoryImpl(database.matchDao())
        ruleRepository = RuleRepositoryImpl(database.ruleDao())
        playerRepository = PlayerRepositoryImpl(database.playerDao())
        surfaceRepository = SurfaceRepositoryImpl(database.surfaceDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `editing a referenced rule leaves the match winner, sets, and reference unchanged`() =
        runTest {
            val rule = RuleBuilder().withUid(1).withName("Original rule").build()
            ruleRepository.insertRule(rule)
            val matchId = insertMatch(ruleId = 1)
            val before = matchRepository.getMatch(matchId)

            assertEquals(
                OperationResult.Success(Unit),
                ruleRepository.editRule(rule.copy(name = "Edited rule", setsQuantity = 5))
            )

            assertEquals(before, matchRepository.getMatch(matchId))
            assertEquals(1, matchRepository.getMatch(matchId).match.ruleId)
            assertEquals(TeamSide.TEAM_ONE, matchRepository.getMatch(matchId).match.winnerSide)
            assertEquals(6, matchRepository.getMatch(matchId).sets.first().teamOneGames)
            assertEquals("Edited rule", ruleRepository.getAllRules().first().single().name)
        }

    @Test
    fun `soft deleting and restoring a rule keeps the reference while active resolution changes`() =
        runTest {
            ruleRepository.insertRule(RuleBuilder().withUid(1).withName("R1").build())
            val matchId = insertMatch(ruleId = 1)
            val before = matchRepository.getMatch(matchId)

            assertEquals(OperationResult.Success(Unit), ruleRepository.deleteRule(1))

            assertTrue(ruleRepository.getAllRules().first().isEmpty())
            assertNull(ruleRepository.getRuleFlow(1).first())
            assertEquals(before, matchRepository.getMatch(matchId))
            assertEquals(1, matchRepository.getMatch(matchId).match.ruleId)

            assertEquals(OperationResult.Success(Unit), ruleRepository.restoreRule(1))

            assertEquals(listOf(1), ruleRepository.getAllRules().first().map { it.uid })
            assertEquals(1, ruleRepository.getRuleFlow(1).first()?.uid)
            assertEquals(before, matchRepository.getMatch(matchId))
        }

    @Test
    fun `purging a soft-deleted rule clears the match reference and keeps the match and children`() =
        runTest {
            ruleRepository.insertRule(RuleBuilder().withUid(1).withName("R1").build())
            val matchId = insertMatch(ruleId = 1)
            val before = matchRepository.getMatch(matchId)
            ruleRepository.deleteRule(1)

            val purged = ruleRepository.purgeDeletedRules()

            assertEquals(1, purged)
            val after = matchRepository.getMatch(matchId)
            assertNull(after.match.ruleId)
            assertEquals(before.match.copy(ruleId = null), after.match)
            assertEquals(before.participants, after.participants)
            assertEquals(before.sets, after.sets)
            assertEquals(matchId, matchRepository.getMatchFlow(matchId).first()?.match?.uid)
        }

    @Test
    fun `soft deleting a player leaves match participants unchanged`() = runTest {
        playerRepository.insertPlayer(
            PlayerBuilder().withUid(1).withFirstName("Nina").build()
        )
        val matchId = insertMatch(withPlayer = true)
        val before = matchRepository.getMatch(matchId)

        assertEquals(OperationResult.Success(Unit), playerRepository.deletePlayer(1))

        assertEquals(before, matchRepository.getMatch(matchId))
        assertEquals(1, matchRepository.getMatch(matchId).participants.first().playerUid)
        assertEquals(
            "Nina Larsson",
            matchRepository.getMatch(matchId).participants.first().displayName
        )
        assertNull(playerRepository.getPlayerFlow(1).first())
    }

    @Test
    fun `purging a soft-deleted player clears the reference and preserves the display name`() =
        runTest {
            playerRepository.insertPlayer(
                PlayerBuilder().withUid(1).withFirstName("Nina").build()
            )
            val matchId = insertMatch(withPlayer = true)
            val before = matchRepository.getMatch(matchId)
            playerRepository.deletePlayer(1)

            val purged = playerRepository.purgeDeletedPlayers()

            assertEquals(1, purged)
            val after = matchRepository.getMatch(matchId)
            val participant = after.participants.first { it.side == TeamSide.TEAM_ONE }
            assertNull(participant.playerUid)
            assertEquals("Nina Larsson", participant.displayName)
            assertEquals(before.participants.size, after.participants.size)
            assertEquals(before.match, after.match)
            assertEquals(before.sets, after.sets)
        }

    @Test
    fun `removing a referenced surface clears the match surface reference and keeps results`() =
        runTest {
            val surfaceId = (surfaceRepository.insertSurface(
                SurfaceBuilder().withUid(0).withName("Cemento").build()
            ) as OperationResult.Success).value
            val matchId = insertMatch(surfaceId = surfaceId)
            val before = matchRepository.getMatch(matchId)
            assertEquals(surfaceId, before.match.surfaceId)

            database.useWriterConnection { connection ->
                connection.execSQL("DELETE FROM Surface WHERE uid = $surfaceId")
            }

            val after = matchRepository.getMatch(matchId)
            assertNull(after.match.surfaceId)
            assertEquals(before.match.copy(surfaceId = null), after.match)
            assertEquals(before.participants, after.participants)
            assertEquals(before.sets, after.sets)
            assertEquals(matchId, matchRepository.getMatchFlow(matchId).first()?.match?.uid)
        }

    private suspend fun insertMatch(
        ruleId: Int? = null,
        surfaceId: Int? = null,
        withPlayer: Boolean = false,
    ): Int {
        val participants = listOf(
            MatchParticipantBuilder()
                .withMatchUid(0)
                .withSide(TeamSide.TEAM_ONE)
                .withSlot(1)
                .withPlayerUid(if (withPlayer) 1 else null)
                .withDisplayName(if (withPlayer) "Nina Larsson" else "Guest")
                .build(),
            MatchParticipantBuilder()
                .withMatchUid(0)
                .withSide(TeamSide.TEAM_TWO)
                .withSlot(1)
                .withPlayerUid(null)
                .withDisplayName("Away")
                .build(),
        )
        val sets = listOf(
            MatchSetBuilder()
                .withMatchUid(0)
                .withSetNumber(1)
                .withTeamOneGames(6)
                .withTeamTwoGames(4)
                .build(),
            MatchSetBuilder()
                .withMatchUid(0)
                .withSetNumber(2)
                .withTeamOneGames(6)
                .withTeamTwoGames(3)
                .build(),
        )
        return (matchRepository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(
                    MatchBuilder()
                        .withUid(0)
                        .withRuleId(ruleId)
                        .withSurfaceId(surfaceId)
                        .withWinnerSide(TeamSide.TEAM_ONE)
                        .build()
                )
                .withParticipants(participants)
                .withSets(sets)
                .build()
        ) as OperationResult.Success).value
    }
}

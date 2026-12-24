package com.guimor.tennisumpire.testing.fakes

import com.guimor.tennisumpire.data.file.FakePhotoStore
import com.guimor.tennisumpire.data.local.match.FakeMatchRepository
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchSetBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import androidx.paging.PagingSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FakeRepositoriesTest {
    @Test
    fun `player repository can simulate a persistence failure`() = runTest {
        val repository = FakePlayerRepository()

        repository.failNextInsert(OperationError.Unexpected())

        val result = repository.insertPlayer(PlayerBuilder().build())

        assertTrue(result is OperationResult.Failure)
        assertEquals(OperationError.Unexpected(), (result as OperationResult.Failure).error)
        assertEquals(2, repository.players.size)
    }

    @Test
    fun `rule repository stores successful mutations in memory`() = runTest {
        val repository = FakeRuleRepository()

        repository.insertRule(RuleBuilder().withName("New rule").build())

        assertEquals(1, repository.rules.size)
        assertEquals("New rule", repository.rules.single().name)
    }

    @Test
    fun `fake photo store can fail persistence`() {
        val photoStore = FakePhotoStore()
        val uri = android.net.Uri.parse("content://photos/1")

        photoStore.failNextPersist()

        val result = photoStore.persistPhoto(uri)

        assertTrue(result is OperationResult.Failure)
        assertTrue(photoStore.persistedPhotos.isEmpty())
    }

    @Test
    fun `match repository keeps preview data and can simulate a persistence failure`() = runTest {
        val repository = FakeMatchRepository()
        assertTrue(repository.matches.isNotEmpty())
        val before = repository.matches.size

        repository.failNextInsert(OperationError.Unexpected())

        val result = repository.insertMatch(
            MatchWithDetailsBuilder()
                .withMatch(MatchBuilder().withUid(0).build())
                .build()
        )

        assertTrue(result is OperationResult.Failure)
        assertEquals(before, repository.matches.size)
    }

    @Test
    fun `match repository assigns generated ids and replaces children on edit`() = runTest {
        val repository = FakeMatchRepository(matches = emptyList())
        val initial = MatchWithDetailsBuilder()
            .withMatch(MatchBuilder().withUid(0).build())
            .withParticipants(
                listOf(
                    MatchParticipantBuilder()
                        .withMatchUid(0)
                        .withSide(TeamSide.TEAM_ONE)
                        .build()
                )
            )
            .withSets(listOf(MatchSetBuilder().withMatchUid(0).withSetNumber(1).build()))
            .build()

        val insertResult = repository.insertMatch(initial)

        assertTrue(insertResult is OperationResult.Success)
        val uid = (insertResult as OperationResult.Success).value
        assertEquals(uid, repository.matches.single().participants.single().matchUid)
        assertEquals(uid, repository.matches.single().sets.single().matchUid)

        val edited = initial.copy(
            match = initial.match.copy(uid = uid, matchType = MatchType.DOUBLES),
            participants = listOf(
                MatchParticipantBuilder()
                    .withMatchUid(0)
                    .withSide(TeamSide.TEAM_TWO)
                    .withSlot(2)
                    .withPlayerUid(null)
                    .withDisplayName("Guest")
                    .build()
            ),
            sets = listOf(
                MatchSetBuilder()
                    .withMatchUid(0)
                    .withSetNumber(1)
                    .withTeamOneGames(null)
                    .withTeamTwoGames(null)
                    .withTeamOneTiebreakPoints(10)
                    .withTeamTwoTiebreakPoints(7)
                    .build()
            ),
        )

        val editResult = repository.editMatch(edited)

        assertTrue(editResult is OperationResult.Success)
        val stored = repository.matches.single()
        assertEquals(uid, stored.match.uid)
        assertEquals("Guest", stored.participants.single().displayName)
        assertEquals(uid, stored.participants.single().matchUid)
        assertEquals(10, stored.sets.single().teamOneTiebreakPoints)
        assertEquals(uid, stored.sets.single().matchUid)
    }

    @Test
    fun `match repository soft deletes, restores, pages, and purges`() = runTest {
        val active = MatchWithDetailsBuilder()
            .withMatch(MatchBuilder().withUid(1).build())
            .build()
        val deleted = MatchWithDetailsBuilder()
            .withMatch(MatchBuilder().withUid(2).withIsDeleted(true).build())
            .build()
        val repository = FakeMatchRepository(matches = listOf(deleted, active))

        val page = repository.getAllMatches().load(
            PagingSource.LoadParams.Refresh<Int>(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false,
            )
        ) as PagingSource.LoadResult.Page
        assertEquals(listOf(1), page.data.map { it.match.uid })
        assertNull(repository.getMatchFlow(2).first())
        assertEquals(1, repository.getMatchFlow(1).first()?.match?.uid)

        assertEquals(OperationResult.Success(Unit), repository.deleteMatch(1))
        assertTrue(repository.matches.isEmpty())
        assertNull(repository.getMatchFlow(1).first())
        assertEquals(2, repository.allMatches.count { it.match.isDeleted })
        assertEquals(OperationResult.Failure(OperationError.NotFound), repository.deleteMatch(1))

        assertEquals(OperationResult.Success(Unit), repository.restoreMatch(1))
        assertFalse(repository.allMatches.first { it.match.uid == 1 }.match.isDeleted)
        assertEquals(1, repository.getMatchFlow(1).first()?.match?.uid)
        assertEquals(
            OperationResult.Failure(OperationError.NotFound),
            repository.restoreMatch(1)
        )

        assertEquals(OperationResult.Success(Unit), repository.deleteMatch(1))
        assertEquals(2, repository.purgeDeletedMatches())
        assertTrue(repository.allMatches.isEmpty())
    }
}

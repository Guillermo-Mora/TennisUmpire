package com.guimor.tennisumpire.data.local.match

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * In-memory match repository for previews and tests.
 *
 * The no-argument constructor keeps preview data. Tests can inject their own [matches], enqueue
 * results and inject failures without touching production code. All rows, including
 * soft-deleted ones, are stored with their children; [matches] exposes active rows and
 * [allMatches] exposes everything.
 */
class FakeMatchRepository(
    matches: List<MatchWithDetails> = defaultMatches(),
) : MatchRepository {
    private val storedMatches = MutableStateFlow(matches)
    private val insertResults = ArrayDeque<OperationResult<Int>>()
    private val editResults = ArrayDeque<MutationResult>()
    private val deleteResults = ArrayDeque<MutationResult>()
    private val restoreResults = ArrayDeque<MutationResult>()

    val matches: List<MatchWithDetails>
        get() = storedMatches.value.filterNot { it.match.isDeleted }

    val allMatches: List<MatchWithDetails> get() = storedMatches.value

    fun enqueueInsertResult(result: OperationResult<Int>) {
        insertResults.addLast(result)
    }

    fun enqueueEditResult(result: MutationResult) {
        editResults.addLast(result)
    }

    fun enqueueDeleteResult(result: MutationResult) {
        deleteResults.addLast(result)
    }

    fun enqueueRestoreResult(result: MutationResult) {
        restoreResults.addLast(result)
    }

    fun failNextInsert(error: OperationError = OperationError.Unexpected()) {
        enqueueInsertResult(OperationResult.Failure(error))
    }

    fun failNextEdit(error: OperationError = OperationError.Unexpected()) {
        enqueueEditResult(OperationResult.Failure(error))
    }

    fun failNextDelete(error: OperationError = OperationError.Unexpected()) {
        enqueueDeleteResult(OperationResult.Failure(error))
    }

    fun failNextRestore(error: OperationError = OperationError.Unexpected()) {
        enqueueRestoreResult(OperationResult.Failure(error))
    }

    override fun getAllMatches(): PagingSource<Int, MatchWithDetails> {
        val snapshot = storedMatches.value
            .filterNot { it.match.isDeleted }
            .sortedWith(matchOrder)
            .map { it.withOrderedDetails() }
        return object : PagingSource<Int, MatchWithDetails>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MatchWithDetails> =
                LoadResult.Page(
                    data = snapshot,
                    prevKey = null,
                    nextKey = null,
                )

            override fun getRefreshKey(state: PagingState<Int, MatchWithDetails>): Int = 1
        }
    }

    override suspend fun insertMatch(match: MatchWithDetails): OperationResult<Int> {
        val queued = insertResults.removeFirstOrNull()
        if (queued is OperationResult.Failure) return queued

        val current = storedMatches.value
        val generatedUid = (current.maxOfOrNull { it.match.uid } ?: 0) + 1
        val uid = if (match.match.uid == 0) generatedUid else match.match.uid
        storedMatches.value = current + match.withMatchUid(uid)
        return OperationResult.Success(uid)
    }

    override suspend fun getMatch(uid: Int): MatchWithDetails =
        storedMatches.value.firstOrNull { it.match.uid == uid }?.withOrderedDetails()
            ?: storedMatches.value.firstOrNull()?.withOrderedDetails()
            ?: defaultMatches().first()

    override fun getMatchFlow(uid: Int): Flow<MatchWithDetails?> =
        storedMatches.map { matches ->
            matches.firstOrNull { it.match.uid == uid && !it.match.isDeleted }
                ?.withOrderedDetails()
        }

    override suspend fun editMatch(match: MatchWithDetails): MutationResult {
        val queued = editResults.removeFirstOrNull()
        if (queued is OperationResult.Failure) return queued

        val uid = match.match.uid
        val current = storedMatches.value
        val index = current.indexOfFirst { it.match.uid == uid && !it.match.isDeleted }
        if (index < 0) return OperationResult.Failure(OperationError.NotFound)

        val updated = current.toMutableList()
        updated[index] = match.copy(match = match.match.copy(isDeleted = false))
            .withMatchUid(uid)
        storedMatches.value = updated
        return OperationResult.Success(Unit)
    }

    override suspend fun deleteMatch(uid: Int): MutationResult {
        val queued = deleteResults.removeFirstOrNull()
        if (queued is OperationResult.Failure) return queued

        val current = storedMatches.value
        val index = current.indexOfFirst { it.match.uid == uid && !it.match.isDeleted }
        if (index < 0) return OperationResult.Failure(OperationError.NotFound)

        storedMatches.value = current.toMutableList().also { matches ->
            matches[index] = matches[index].copy(
                match = matches[index].match.copy(isDeleted = true)
            )
        }
        return OperationResult.Success(Unit)
    }

    override suspend fun restoreMatch(uid: Int): MutationResult {
        val queued = restoreResults.removeFirstOrNull()
        if (queued is OperationResult.Failure) return queued

        val current = storedMatches.value
        val index = current.indexOfFirst { it.match.uid == uid && it.match.isDeleted }
        if (index < 0) return OperationResult.Failure(OperationError.NotFound)

        storedMatches.value = current.toMutableList().also { matches ->
            matches[index] = matches[index].copy(
                match = matches[index].match.copy(isDeleted = false)
            )
        }
        return OperationResult.Success(Unit)
    }

    override suspend fun purgeDeletedMatches(): Int {
        val before = storedMatches.value
        val remaining = before.filterNot { it.match.isDeleted }
        storedMatches.value = remaining
        return before.size - remaining.size
    }

    private fun MatchWithDetails.withMatchUid(uid: Int): MatchWithDetails = withOrderedDetails().copy(
        match = match.copy(uid = uid),
        participants = participants.map { participant ->
            participant.copy(matchUid = uid)
        }.sortedWith(participantOrder),
        sets = sets.map { set -> set.copy(matchUid = uid) }.sortedBy { it.setNumber },
    )

    private fun MatchWithDetails.withOrderedDetails(): MatchWithDetails = copy(
        participants = participants.sortedWith(participantOrder),
        sets = sets.sortedBy { it.setNumber },
    )

    companion object {
        private val matchOrder = compareBy<MatchWithDetails> {
            if (it.match.status == MatchStatus.IN_PROGRESS) 0 else 1
        }
            .thenByDescending { it.match.playedOn }
            .thenByDescending { it.match.uid }

        private val participantOrder = compareBy<MatchParticipant> { it.side }
            .thenBy { it.slot }

        fun defaultMatches(): List<MatchWithDetails> = listOf(
            MatchWithDetails(
                match = Match(
                    uid = 1,
                    status = MatchStatus.COMPLETED,
                    matchType = MatchType.SINGLES,
                    playedOn = LocalDate.of(2026, 6, 14),
                    winnerSide = TeamSide.TEAM_ONE,
                    surface = Surface.HARD_COURT,
                    durationMinutes = 105,
                    ruleId = 1,
                ),
                participants = listOf(
                    MatchParticipant(
                        matchUid = 1,
                        side = TeamSide.TEAM_ONE,
                        slot = 1,
                        playerUid = 1,
                        displayName = "Nina Larsson",
                    ),
                    MatchParticipant(
                        matchUid = 1,
                        side = TeamSide.TEAM_TWO,
                        slot = 1,
                        playerUid = 2,
                        displayName = "Guillermo Mora",
                    ),
                ),
                sets = listOf(
                    MatchSet(
                        matchUid = 1,
                        setNumber = 1,
                        teamOneGames = 6,
                        teamTwoGames = 4,
                    ),
                    MatchSet(
                        matchUid = 1,
                        setNumber = 2,
                        teamOneGames = 6,
                        teamTwoGames = 3,
                    ),
                ),
            )
        )
    }
}

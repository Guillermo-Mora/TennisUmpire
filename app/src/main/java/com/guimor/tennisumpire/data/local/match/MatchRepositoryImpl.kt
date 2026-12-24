package com.guimor.tennisumpire.data.local.match

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MatchRepositoryImpl(
    val matchDao: MatchDao,
) : MatchRepository {
    override fun getAllMatches(): PagingSource<Int, MatchWithDetails> {
        val delegate = matchDao.getAllMatches()
        return object : PagingSource<Int, MatchWithDetails>() {
            override suspend fun load(
                params: LoadParams<Int>,
            ): LoadResult<Int, MatchWithDetails> = when (val result = delegate.load(params)) {
                is LoadResult.Page -> LoadResult.Page(
                    data = result.data.map { it.withOrderedDetails() },
                    prevKey = result.prevKey,
                    nextKey = result.nextKey,
                    itemsBefore = result.itemsBefore,
                    itemsAfter = result.itemsAfter,
                )

                is LoadResult.Error -> result
                is LoadResult.Invalid -> result
            }

            override fun getRefreshKey(state: PagingState<Int, MatchWithDetails>): Int? =
                delegate.getRefreshKey(state)
        }
    }

    override suspend fun insertMatch(match: MatchWithDetails): OperationResult<Int> =
        OperationResult.Success(matchDao.insertMatchWithDetails(match))

    override suspend fun getMatch(uid: Int): MatchWithDetails =
        matchDao.getMatch(uid).withOrderedDetails()

    override fun getMatchFlow(uid: Int): Flow<MatchWithDetails?> =
        matchDao.getMatchFlow(uid).map { details -> details?.withOrderedDetails() }

    override suspend fun editMatch(match: MatchWithDetails): MutationResult =
        if (matchDao.editMatchWithDetails(match)) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }

    override suspend fun deleteMatch(uid: Int): MutationResult =
        if (matchDao.softDeleteMatch(uid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }

    override suspend fun restoreMatch(uid: Int): MutationResult =
        if (matchDao.restoreMatch(uid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }

    override suspend fun purgeDeletedMatches(): Int = matchDao.purgeDeletedMatches()

    private fun MatchWithDetails.withOrderedDetails(): MatchWithDetails = copy(
        participants = participants.sortedWith(
            compareBy<MatchParticipant> { it.side }.thenBy { it.slot }
        ),
        sets = sets.sortedBy { it.setNumber },
    )
}

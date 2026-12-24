package com.guimor.tennisumpire.data.local.match

import androidx.paging.PagingSource
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow

/**
 * Matches are an unbounded collection, so the active list is exposed as a paging source.
 */
interface MatchRepository {
    fun getAllMatches(): PagingSource<Int, MatchWithDetails>
    suspend fun insertMatch(match: MatchWithDetails): OperationResult<Int>
    suspend fun getMatch(uid: Int): MatchWithDetails
    fun getMatchFlow(uid: Int): Flow<MatchWithDetails?>
    suspend fun editMatch(match: MatchWithDetails): MutationResult
    suspend fun deleteMatch(uid: Int): MutationResult
    suspend fun restoreMatch(uid: Int): MutationResult
    suspend fun purgeDeletedMatches(): Int
}

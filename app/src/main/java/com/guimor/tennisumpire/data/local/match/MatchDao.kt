package com.guimor.tennisumpire.data.local.match

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Transaction
    @Query(
        """
        SELECT * FROM Match
        WHERE is_deleted = 0
        ORDER BY CASE status WHEN 'IN_PROGRESS' THEN 0 ELSE 1 END ASC,
                 played_on DESC,
                 uid DESC
        """
    )
    fun getAllMatches(): PagingSource<Int, MatchWithDetails>

    /**
     * Unfiltered by design: internal reads still need soft-deleted rows. A missing identifier
     * fails the same way as [com.guimor.tennisumpire.data.local.player.PlayerDao.getPlayer].
     */
    @Transaction
    @Query("SELECT * FROM Match WHERE uid = :matchUid")
    suspend fun getMatch(matchUid: Int): MatchWithDetails

    @Transaction
    @Query("SELECT * FROM Match WHERE uid = :matchUid AND is_deleted = 0")
    fun getMatchFlow(matchUid: Int): Flow<MatchWithDetails?>

    @Insert
    suspend fun insertMatch(match: Match): Long

    @Insert
    suspend fun insertMatchParticipants(participants: List<MatchParticipant>)

    @Insert
    suspend fun insertMatchSets(sets: List<MatchSet>)

    @Transaction
    suspend fun insertMatchWithDetails(details: MatchWithDetails): Int {
        val matchUid = insertMatch(details.match).toInt()
        if (details.participants.isNotEmpty()) {
            insertMatchParticipants(
                details.participants.map { participant ->
                    participant.copy(matchUid = matchUid)
                }
            )
        }
        if (details.sets.isNotEmpty()) {
            insertMatchSets(
                details.sets.map { set -> set.copy(matchUid = matchUid) }
            )
        }
        return matchUid
    }

    @Query("SELECT * FROM Match WHERE uid = :matchUid AND is_deleted = 0")
    suspend fun getActiveMatch(matchUid: Int): Match?

    @Update
    suspend fun updateMatch(match: Match): Int

    @Query("DELETE FROM MatchParticipant WHERE match_uid = :matchUid")
    suspend fun deleteMatchParticipants(matchUid: Int)

    @Query("DELETE FROM MatchSet WHERE match_uid = :matchUid")
    suspend fun deleteMatchSets(matchUid: Int)

    @Transaction
    suspend fun editMatchWithDetails(details: MatchWithDetails): Boolean {
        val matchUid = details.match.uid
        val activeMatch = getActiveMatch(matchUid) ?: return false
        val updated = updateMatch(
            details.match.copy(
                uid = activeMatch.uid,
                isDeleted = activeMatch.isDeleted,
            )
        )
        if (updated == 0) return false

        deleteMatchParticipants(matchUid)
        deleteMatchSets(matchUid)
        if (details.participants.isNotEmpty()) {
            insertMatchParticipants(
                details.participants.map { participant ->
                    participant.copy(matchUid = matchUid)
                }
            )
        }
        if (details.sets.isNotEmpty()) {
            insertMatchSets(
                details.sets.map { set -> set.copy(matchUid = matchUid) }
            )
        }
        return true
    }

    @Query("UPDATE Match SET is_deleted = 1 WHERE uid = :matchUid AND is_deleted = 0")
    suspend fun softDeleteMatch(matchUid: Int): Int

    @Query("UPDATE Match SET is_deleted = 0 WHERE uid = :matchUid AND is_deleted = 1")
    suspend fun restoreMatch(matchUid: Int): Int

    @Query("DELETE FROM Match WHERE is_deleted = 1")
    suspend fun purgeDeletedMatches(): Int
}

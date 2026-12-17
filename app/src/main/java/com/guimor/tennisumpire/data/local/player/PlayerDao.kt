package com.guimor.tennisumpire.data.local.player

import androidx.paging.PagingSource
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class PlayerName(
    @ColumnInfo(name = "first_name") val firstName: String,
    @ColumnInfo(name = "last_name") val lastName: String,
)

@Dao
interface PlayerDao {
    @Query("SELECT * FROM player WHERE is_deleted = 0 ORDER BY last_name ASC")
    fun getAllPlayers(): PagingSource<Int, Player>

    /**
     * Returns the name of every active player except [excludeUid]. The duplicate-name check
     * passes the edited player's uid, or `0` when creating (auto-generated uids start at 1).
     * Soft-deleted rows are ignored so their names can be reused.
     */
    @Query("SELECT first_name, last_name FROM player WHERE uid != :excludeUid AND is_deleted = 0")
    suspend fun getPlayerNames(excludeUid: Int): List<PlayerName>

    @Insert
    suspend fun insertPlayer(player: Player)

    /**
     * Unfiltered by design: internal reads (message names, form loading) still need deleted
     * rows. A second delete must reach the conditional update and report not found instead of
     * throwing Room's empty-result exception.
     */
    @Query("SELECT * FROM player WHERE uid = :playerUid")
    suspend fun getPlayer(playerUid: Int): Player

    @Query("SELECT * FROM player WHERE uid = :playerUid AND is_deleted = 0")
    fun getPlayerFlow(playerUid: Int): Flow<Player?>

    @Query("UPDATE player SET is_deleted = 1 WHERE uid = :playerUid AND is_deleted = 0")
    suspend fun softDeletePlayer(playerUid: Int): Int

    @Query("UPDATE player SET is_deleted = 0 WHERE uid = :playerUid AND is_deleted = 1")
    suspend fun restorePlayer(playerUid: Int): Int

    @Query("DELETE FROM player WHERE is_deleted = 1")
    suspend fun purgeDeletedPlayers(): Int

    @Update
    suspend fun editPlayer(player: Player)

    @Query("UPDATE player SET favourite = NOT favourite WHERE uid = :playerUid")
    suspend fun toggleAddPlayerToFavourites(playerUid: Int)
}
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
    @Query("SELECT * FROM player ORDER BY last_name ASC")
    fun getAllPlayers(): PagingSource<Int, Player>

    /**
     * Returns the name of every stored player except [excludeUid]. The duplicate-name check
     * passes the edited player's uid, or `0` when creating (auto-generated uids start at 1).
     */
    @Query("SELECT first_name, last_name FROM player WHERE uid != :excludeUid")
    suspend fun getPlayerNames(excludeUid: Int): List<PlayerName>

    @Insert
    suspend fun insertPlayer(player: Player)

    @Query("SELECT * FROM player WHERE uid = :playerUid")
    suspend fun getPlayer(playerUid: Int): Player

    @Query("SELECT * FROM player WHERE uid = :playerUid")
    fun getPlayerFlow(playerUid: Int): Flow<Player?>

    @Query("DELETE FROM player WHERE uid = :playerUid")
    suspend fun deletePlayer(playerUid: Int): Int

    @Update
    suspend fun editPlayer(player: Player)

    @Query("UPDATE player SET favourite = NOT favourite WHERE uid = :playerUid")
    suspend fun toggleAddPlayerToFavourites(playerUid: Int)
}
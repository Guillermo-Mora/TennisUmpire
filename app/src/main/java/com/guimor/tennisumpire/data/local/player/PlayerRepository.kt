package com.guimor.tennisumpire.data.local.player

import androidx.paging.PagingSource
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import kotlinx.coroutines.flow.Flow

/**
 * Players are an unbounded collection, so the list is exposed as a paging source. Bounded
 * catalogs such as rules expose a complete `Flow<List<T>>` instead.
 */
interface PlayerRepository {
    fun getAllPlayers(): PagingSource<Int, Player>
    suspend fun insertPlayer(player: Player): MutationResult
    suspend fun getPlayer(playerUid: Int): Player
    fun getPlayerFlow(playerUid: Int): Flow<Player?>
    suspend fun deletePlayer(playerUid: Int): MutationResult
    suspend fun restorePlayer(playerUid: Int): MutationResult
    suspend fun purgeDeletedPlayers(): Int
    suspend fun editPlayer(player: Player): MutationResult
    suspend fun toggleAddPlayerToFavourites(playerUid: Int)

    /**
     * Whether another player already has [firstName] and [lastName]. Each field is compared
     * case-insensitively after trimming, and [excludeUid] is left out (the edited player's uid,
     * or `0` when creating).
     */
    suspend fun existsPlayerWithName(
        firstName: String,
        lastName: String,
        excludeUid: Int,
    ): Boolean
}

package com.guimor.tennisumpire.data.local.player

import androidx.paging.PagingSource
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {
    fun getAllPlayers(): PagingSource<Int, Player>
    suspend fun insertPlayer(player: Player): MutationResult
    suspend fun getPlayer(playerUid: Int): Player
    fun getPlayerFlow(playerUid: Int): Flow<Player?>
    suspend fun deletePlayer(playerUid: Int): MutationResult
    suspend fun editPlayer(player: Player): MutationResult
    suspend fun toggleAddPlayerToFavourites(playerUid: Int)
}

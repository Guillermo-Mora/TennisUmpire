package com.guimor.tennisumpire.data.local.player

import androidx.paging.PagingSource
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow

class PlayerRepositoryImpl(
    val playerDao: PlayerDao
) : PlayerRepository {
    override fun getAllPlayers(): PagingSource<Int, Player> {
        return playerDao.getAllPlayers()
    }

    override suspend fun insertPlayer(
        player: Player
    ): MutationResult {
        playerDao.insertPlayer(player)
        return OperationResult.Success(Unit)
    }

    override suspend fun getPlayer(
        playerUid: Int
    ): Player {
        return playerDao.getPlayer(playerUid)
    }

    override fun getPlayerFlow(playerUid: Int): Flow<Player?> {
        return playerDao.getPlayerFlow(playerUid)
    }

    override suspend fun deletePlayer(
        playerUid: Int
    ): MutationResult {
        return if (playerDao.softDeletePlayer(playerUid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }
    }

    override suspend fun restorePlayer(
        playerUid: Int
    ): MutationResult {
        return if (playerDao.restorePlayer(playerUid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }
    }

    override suspend fun purgeDeletedPlayers(): Int {
        return playerDao.purgeDeletedPlayers()
    }

    override suspend fun editPlayer(
        player: Player
    ): MutationResult {
        playerDao.editPlayer(player)
        return OperationResult.Success(Unit)
    }

    override suspend fun toggleAddPlayerToFavourites(playerUid: Int) {
        playerDao.toggleAddPlayerToFavourites(playerUid)
    }

    override suspend fun existsPlayerWithName(
        firstName: String,
        lastName: String,
        excludeUid: Int,
    ): Boolean {
        val trimmedFirstName = firstName.trim()
        val trimmedLastName = lastName.trim()
        return playerDao.getPlayerNames(excludeUid).any { name ->
            name.firstName.trim().equals(trimmedFirstName, ignoreCase = true) &&
                name.lastName.trim().equals(trimmedLastName, ignoreCase = true)
        }
    }
}

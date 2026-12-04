package com.guimor.tennisumpire.data.local.player

import android.database.sqlite.SQLiteConstraintException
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
        return try {
            playerDao.insertPlayer(player)
            OperationResult.Success(Unit)
        } catch (_: SQLiteConstraintException) {
            OperationResult.Failure(OperationError.AlreadyExists)
        }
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
        return if (playerDao.deletePlayer(playerUid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }
    }

    override suspend fun editPlayer(
        player: Player
    ): MutationResult {
        return try {
            playerDao.editPlayer(player)
            OperationResult.Success(Unit)
        } catch (_: SQLiteConstraintException) {
            OperationResult.Failure(OperationError.AlreadyExists)
        }
    }

    override suspend fun toggleAddPlayerToFavourites(playerUid: Int) {
        playerDao.toggleAddPlayerToFavourites(playerUid)
    }
}

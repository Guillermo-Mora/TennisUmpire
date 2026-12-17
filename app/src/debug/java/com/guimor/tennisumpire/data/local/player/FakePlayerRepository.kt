package com.guimor.tennisumpire.data.local.player

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * In-memory player repository for previews and tests.
 *
 * The no-argument constructor keeps the original preview data. Tests can pass their own
 * [players], enqueue mutation results and inject failures without touching production code.
 * All rows, including soft-deleted ones, are stored; [players] exposes only active rows and
 * [allPlayers] exposes everything.
 */
class FakePlayerRepository(
    players: List<Player> = defaultPlayers(),
) : PlayerRepository {
    private val storedPlayers = MutableStateFlow(players)
    private val insertResults = ArrayDeque<MutationResult>()
    private val editResults = ArrayDeque<MutationResult>()
    private val deleteResults = ArrayDeque<MutationResult>()
    private val restoreResults = ArrayDeque<MutationResult>()

    val players: List<Player> get() = storedPlayers.value.filterNot { it.isDeleted }
    val allPlayers: List<Player> get() = storedPlayers.value

    fun enqueueInsertResult(result: MutationResult) {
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

    override fun getAllPlayers(): PagingSource<Int, Player> {
        val snapshot = players
        return object : PagingSource<Int, Player>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Player> =
                LoadResult.Page(
                    data = snapshot,
                    prevKey = null,
                    nextKey = null
                )

            override fun getRefreshKey(state: PagingState<Int, Player>): Int = 1
        }
    }

    override suspend fun insertPlayer(player: Player): MutationResult {
        val result = insertResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            val current = storedPlayers.value
            storedPlayers.value = current + if (player.uid == 0) {
                player.copy(uid = (current.maxOfOrNull { it.uid } ?: 0) + 1)
            } else {
                player
            }
        }
        return result
    }

    override suspend fun getPlayer(playerUid: Int): Player =
        storedPlayers.value.firstOrNull { it.uid == playerUid }
            ?: storedPlayers.value.firstOrNull()
            ?: defaultPlayers().first()

    override fun getPlayerFlow(playerUid: Int): Flow<Player?> = storedPlayers.map { players ->
        players.firstOrNull { it.uid == playerUid && !it.isDeleted }
    }

    override suspend fun deletePlayer(playerUid: Int): MutationResult {
        val result = deleteResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            storedPlayers.value = storedPlayers.value.map { player ->
                if (player.uid == playerUid && !player.isDeleted) {
                    player.copy(isDeleted = true)
                } else {
                    player
                }
            }
        }
        return result
    }

    override suspend fun restorePlayer(playerUid: Int): MutationResult {
        val result = restoreResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            storedPlayers.value = storedPlayers.value.map { player ->
                if (player.uid == playerUid && player.isDeleted) {
                    player.copy(isDeleted = false)
                } else {
                    player
                }
            }
        }
        return result
    }

    override suspend fun purgeDeletedPlayers(): Int {
        val before = storedPlayers.value
        val remaining = before.filterNot { it.isDeleted }
        storedPlayers.value = remaining
        return before.size - remaining.size
    }

    override suspend fun editPlayer(player: Player): MutationResult {
        val result = editResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            val current = storedPlayers.value
            val index = current.indexOfFirst { it.uid == player.uid }
            storedPlayers.value = if (index >= 0) {
                current.toMutableList().also { it[index] = player }
            } else {
                current + player
            }
        }
        return result
    }

    override suspend fun existsPlayerWithName(
        firstName: String,
        lastName: String,
        excludeUid: Int,
    ): Boolean {
        val trimmedFirstName = firstName.trim()
        val trimmedLastName = lastName.trim()
        return storedPlayers.value.any { player ->
            !player.isDeleted &&
                player.uid != excludeUid &&
                player.firstName.trim().equals(trimmedFirstName, ignoreCase = true) &&
                player.lastName.trim().equals(trimmedLastName, ignoreCase = true)
        }
    }

    override suspend fun toggleAddPlayerToFavourites(playerUid: Int) {
        storedPlayers.update { players ->
            players.map { player ->
                if (player.uid == playerUid) {
                    player.copy(favourite = !player.favourite)
                } else {
                    player
                }
            }
        }
    }

    companion object {
        fun defaultPlayers(): List<Player> = listOf(
            Player(
                uid = 1,
                firstName = "Nina",
                lastName = "Larsson",
                birthdate = LocalDate.of(2005, 9, 7),
                height = 1.79f,
                weight = 67f,
                country = Country.COLOMBIA,
                gender = PlayerGender.FEMALE,
                dominantHand = PlayerDominantHand.RIGHT,
                backhand = PlayerBackhand.TWO_HANDED,
                photo = null
            ),
            Player(
                uid = 2,
                firstName = "Guillermo",
                lastName = "Mora",
                birthdate = LocalDate.of(2005, 9, 7),
                height = 1.79f,
                weight = 67f,
                country = Country.COOK_ISLANDS,
                gender = PlayerGender.MALE,
                dominantHand = PlayerDominantHand.LEFT,
                backhand = PlayerBackhand.ONE_HANDED,
                photo = null
            ),
        )
    }
}

package com.guimor.tennisumpire.feature.players.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.guimor.tennisumpire.di.MyApplication
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PlayersViewModel(
    private val playerRepository: PlayerRepository,
    private val uiMessageManager: UiMessageManager,
) : ViewModel() {
    val players: Flow<PagingData<Player>> = Pager(
        config = PagingConfig(pageSize = 50) )
    { playerRepository.getAllPlayers() }
        .flow
        .cachedIn(viewModelScope)

    fun toggleAddPlayerToFavourites(playerUid: Int) {
        viewModelScope.launch {
            playerRepository.toggleAddPlayerToFavourites(playerUid)
        }
    }

    fun deletePlayer(playerUid: Int) {
        viewModelScope.launch {
            val playerAbbreviatedName = playerRepository.getPlayer(playerUid).let {
                "${it.firstName.first().uppercase()}. ${it.lastName}"
            }
            when (val result = playerRepository.deletePlayer(playerUid)) {
                is OperationResult.Success -> uiMessageManager.show(
                    OperationMessages.success(
                        entityType = EntityType.PLAYER,
                        action = OperationAction.DELETED,
                        name = playerAbbreviatedName
                    )
                )

                is OperationResult.Failure -> uiMessageManager.show(
                    OperationMessages.error(
                        entityType = EntityType.PLAYER,
                        error = result.error,
                        name = playerAbbreviatedName
                    )
                )
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val playerRepository = MyApplication.appModule.playerRepository
                val uiMessageManager = MyApplication.appModule.uiMessageManager
                PlayersViewModel(
                    playerRepository = playerRepository,
                    uiMessageManager = uiMessageManager,
                )
            }
        }
    }
}

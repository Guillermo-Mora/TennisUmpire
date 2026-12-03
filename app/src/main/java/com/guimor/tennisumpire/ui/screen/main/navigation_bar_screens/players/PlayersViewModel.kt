package com.guimor.tennisumpire.ui.screen.main.navigation_bar_screens.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.guimor.tennisumpire.dependency_injection.MyApplication
import com.guimor.tennisumpire.domain.operation_result.OperationResult
import com.guimor.tennisumpire.room_database.player.Player
import com.guimor.tennisumpire.room_database.player.PlayerRepository
import com.guimor.tennisumpire.ui.messages.EntityType
import com.guimor.tennisumpire.ui.messages.OperationAction
import com.guimor.tennisumpire.ui.messages.OperationMessages
import com.guimor.tennisumpire.ui.messages.UiMessageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayersViewModel(
    private val playerRepository: PlayerRepository,
    private val uiMessageManager: UiMessageManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlayersUiState())
    val uiState = _uiState.asStateFlow()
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

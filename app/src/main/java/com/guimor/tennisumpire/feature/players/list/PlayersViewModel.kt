package com.guimor.tennisumpire.feature.players.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayersViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val uiMessageManager: UiMessageManager,
) : ViewModel() {
    /**
     * Players are an unbounded collection, so they keep the paging stream. The screen receives
     * the resulting `LazyPagingItems` as a declared UI exception.
     */
    val players: Flow<PagingData<Player>> = Pager(
        config = PagingConfig(pageSize = 50)
    ) { playerRepository.getAllPlayers() }
        .flow
        .cachedIn(viewModelScope)

    private val uiEffects = UiEffectChannel<PlayersEffect>()
    val effects = uiEffects.effects

    fun onEvent(event: PlayersEvent) {
        when (event) {
            is PlayersEvent.OnDeletePlayer -> deletePlayer(playerUid = event.playerUid)
            is PlayersEvent.OnToggleFavourite -> toggleAddPlayerToFavourites(
                playerUid = event.playerUid
            )

            PlayersEvent.OnBackPressed -> uiEffects.send(PlayersEffect.NavigateBack)
        }
    }

    private fun toggleAddPlayerToFavourites(playerUid: Int) {
        viewModelScope.launch {
            playerRepository.toggleAddPlayerToFavourites(playerUid)
        }
    }

    private fun deletePlayer(playerUid: Int) {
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
}

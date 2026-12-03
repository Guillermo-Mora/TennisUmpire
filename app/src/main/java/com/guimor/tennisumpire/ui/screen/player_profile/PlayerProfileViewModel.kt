package com.guimor.tennisumpire.ui.screen.player_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guimor.tennisumpire.dependency_injection.MyApplication
import com.guimor.tennisumpire.domain.operation_result.OperationResult
import com.guimor.tennisumpire.room_database.player.PlayerRepository
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.messages.EntityType
import com.guimor.tennisumpire.ui.messages.OperationAction
import com.guimor.tennisumpire.ui.messages.OperationMessages
import com.guimor.tennisumpire.ui.messages.UiMessageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlayerProfileViewModel(
    private val playerRepository: PlayerRepository,
    private val uiMessageManager: UiMessageManager,
    val playerUid: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlayerProfileUiState())
    private val uiEffects = UiEffectChannel()
    val effects = uiEffects.effects
    private val _player = playerRepository.getPlayerFlow(playerUid)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = null
        )
    val uiState = combine(_uiState, _player) { uiState, player ->
        uiState.copy(
            player = player
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerProfileUiState()
    )

    fun toggleAddPlayerToFavourites() {
        viewModelScope.launch {
            playerRepository.toggleAddPlayerToFavourites(playerUid)
        }
    }

    fun deletePlayer() {
        viewModelScope.launch {
            val playerAbbreviatedName = playerRepository.getPlayer(playerUid).let {
                "${it.firstName.first().uppercase()}. ${it.lastName}"
            }
            when (val result = playerRepository.deletePlayer(playerUid)) {
                is OperationResult.Success -> {
                    uiMessageManager.show(
                        OperationMessages.success(
                            entityType = EntityType.PLAYER,
                            action = OperationAction.DELETED,
                            name = playerAbbreviatedName
                        )
                    )
                    uiEffects.send(UiEffect.NavigateBack)
                }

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
        fun Factory(
            playerUid: Int,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val playerRepository = MyApplication.appModule.playerRepository
                val uiMessageManager = MyApplication.appModule.uiMessageManager
                PlayerProfileViewModel(
                    playerRepository = playerRepository,
                    uiMessageManager = uiMessageManager,
                    playerUid = playerUid,
                )
            }
        }
    }
}

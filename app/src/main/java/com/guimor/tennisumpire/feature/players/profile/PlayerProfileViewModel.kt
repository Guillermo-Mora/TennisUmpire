package com.guimor.tennisumpire.feature.players.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.data.preferences.value
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = PlayerProfileViewModel.Factory::class)
class PlayerProfileViewModel @AssistedInject constructor(
    private val playerRepository: PlayerRepository,
    private val uiMessageManager: UiMessageManager,
    userPreferencesRepository: UserPreferencesRepository,
    @Assisted private val playerUid: Int
) : ViewModel() {
    private val uiEffects = UiEffectChannel<PlayerProfileEffect>()
    val effects = uiEffects.effects

    val uiState = combine(
        playerRepository.getPlayerFlow(playerUid),
        userPreferencesRepository.preferences
    ) { player, preferences ->
        PlayerProfileUiState(
            playerUid = playerUid,
            player = player,
            heightFormat = preferences.value { it.heightFormat } ?: Height.METERS,
            weightFormat = preferences.value { it.weightFormat } ?: Weight.KILOGRAMS,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerProfileUiState(playerUid = playerUid)
    )

    fun onEvent(event: PlayerProfileEvent) {
        when (event) {
            PlayerProfileEvent.OnToggleFavourite -> toggleAddPlayerToFavourites()
            PlayerProfileEvent.OnDeletePlayer -> deletePlayer()
            PlayerProfileEvent.OnEditPlayer -> uiEffects.send(
                PlayerProfileEffect.NavigateToEditPlayer(playerUid = playerUid)
            )

            PlayerProfileEvent.OnDuplicatePlayer -> uiEffects.send(
                PlayerProfileEffect.NavigateToDuplicatePlayer(playerUid = playerUid)
            )

            PlayerProfileEvent.OnBackPressed -> uiEffects.send(PlayerProfileEffect.NavigateBack)
        }
    }

    private fun toggleAddPlayerToFavourites() {
        viewModelScope.launch {
            playerRepository.toggleAddPlayerToFavourites(playerUid)
        }
    }

    private fun deletePlayer() {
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
                    uiEffects.send(PlayerProfileEffect.NavigateBack)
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

    @AssistedFactory
    interface Factory {
        fun create(playerUid: Int): PlayerProfileViewModel
    }
}

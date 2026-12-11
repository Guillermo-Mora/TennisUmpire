package com.guimor.tennisumpire.feature.players.profile

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun PlayerProfileRoot(
    playerUid: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEditPlayer: (playerUid: Int) -> Unit,
    onNavigateToDuplicatePlayer: (playerUid: Int) -> Unit,
    viewModel: PlayerProfileViewModel = hiltViewModel<
        PlayerProfileViewModel,
        PlayerProfileViewModel.Factory
    > { it.create(playerUid) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { viewModel.onEvent(PlayerProfileEvent.OnBackPressed) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PlayerProfileEffect.NavigateBack -> onNavigateBack()
                is PlayerProfileEffect.NavigateToEditPlayer ->
                    onNavigateToEditPlayer(effect.playerUid)
                is PlayerProfileEffect.NavigateToDuplicatePlayer ->
                    onNavigateToDuplicatePlayer(effect.playerUid)
            }
        }
    }
    PlayerProfileScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
    )
}

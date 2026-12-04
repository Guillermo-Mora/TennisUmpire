package com.guimor.tennisumpire.feature.players.profile

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.effects.UiEffect

@Composable
fun PlayerProfileRoot(
    playerUid: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEditPlayer: (playerUid: Int) -> Unit,
    viewModel: PlayerProfileViewModel = viewModel(
        factory = PlayerProfileViewModel.Factory(playerUid = playerUid)
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = LocalSnackbarHostState.current
    BackHandler { onNavigateBack() }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                UiEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    PlayerProfileScreen(
        uiState = uiState,
        viewModel = viewModel,
        snackBarHostState = snackBarHostState,
        onNavigateBack = onNavigateBack,
        onNavigateToEditPlayer = onNavigateToEditPlayer,
    )
}

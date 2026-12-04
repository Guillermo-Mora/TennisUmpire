package com.guimor.tennisumpire.ui.screen.edit_player

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.components.snackbar_host.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_player.EditOrNewPlayerScreen
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_player.EditOrNewPlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPlayerRoot(
    playerUid: Int,
    onNavigateBack: () -> Unit,
    viewModel: EditOrNewPlayerViewModel = viewModel(
        factory = EditOrNewPlayerViewModel.Factory(playerUid = playerUid)
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val snackBarHostState = LocalSnackbarHostState.current
    BackHandler { onNavigateBack() }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                UiEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    EditOrNewPlayerScreen(
        uiState = uiState,
        viewModel = viewModel,
        title = stringResource(R.string.edit_player),
        buttonText = stringResource(R.string.save_changes),
        scrollBehavior = scrollBehavior,
        snackBarHostState = snackBarHostState,
        onNavigateBack = onNavigateBack,
    )
}

package com.guimor.tennisumpire.feature.players.form

import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.effects.UiEffect
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerFormRoot(
    playerUid: Int?,
    onNavigateBack: () -> Unit,
    viewModel: EditOrNewPlayerViewModel = hiltViewModel<
        EditOrNewPlayerViewModel,
        EditOrNewPlayerViewModel.Factory
    > { factory ->
        factory.create(
            locale = AppCompatDelegate.getApplicationLocales().get(0) ?: Locale.getDefault(),
            playerUid = playerUid,
        )
    },
) {
    val isEditing = playerUid != null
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
        title = stringResource(if (isEditing) R.string.edit_player else R.string.new_player),
        buttonText = stringResource(
            if (isEditing) R.string.save_changes else R.string.create_player
        ),
        scrollBehavior = scrollBehavior,
        snackBarHostState = snackBarHostState,
        onEvent = viewModel::onEvent,
        onSave = viewModel::onSave,
        onNavigateBack = onNavigateBack,
    )
}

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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerFormRoot(
    playerUid: Int?,
    onNavigateBack: () -> Unit,
    duplicateFromUid: Int? = null,
    duplicateNameFormat: String = stringResource(R.string.duplicate_name_format),
    viewModel: EditOrNewPlayerViewModel = hiltViewModel<
        EditOrNewPlayerViewModel,
        EditOrNewPlayerViewModel.Factory
    > { factory ->
        factory.create(
            locale = AppCompatDelegate.getApplicationLocales().get(0) ?: Locale.getDefault(),
            playerUid = playerUid,
            duplicateFromUid = duplicateFromUid,
            duplicateNameFormat = duplicateNameFormat,
        )
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    BackHandler { viewModel.onEvent(PlayerFormEvent.OnBackPressed) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PlayerFormEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    EditOrNewPlayerScreen(
        uiState = uiState,
        scrollBehavior = scrollBehavior,
        onEvent = viewModel::onEvent,
        onNavigateBack = { viewModel.onEvent(PlayerFormEvent.OnBackPressed) },
    )
}

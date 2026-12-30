package com.guimor.tennisumpire.feature.results.form

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOrNewResultRoot(
    matchUid: Int?,
    onNavigateBack: () -> Unit,
    viewModel: EditOrNewResultViewModel = hiltViewModel<
        EditOrNewResultViewModel,
        EditOrNewResultViewModel.Factory
    > { factory ->
        factory.create(matchUid = matchUid)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val players = viewModel.players.collectAsLazyPagingItems()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    BackHandler { viewModel.onEvent(ResultFormEvent.OnBackPressed) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ResultFormEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    EditOrNewResultScreen(
        uiState = uiState,
        players = players,
        scrollBehavior = scrollBehavior,
        onEvent = viewModel::onEvent,
        onNavigateBack = { viewModel.onEvent(ResultFormEvent.OnBackPressed) },
    )
}

package com.guimor.tennisumpire.feature.players.list

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.guimor.tennisumpire.domain.model.player.PlayerFilters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersRoot(
    searchQuery: String,
    filters: PlayerFilters,
    onNavigateBack: () -> Unit,
    onNavigateToEditPlayer: (Int) -> Unit,
    onNavigateToDuplicatePlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: PlayersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { viewModel.onEvent(PlayersEvent.OnBackPressed) }
    LaunchedEffect(searchQuery) {
        viewModel.onEvent(PlayersEvent.OnSearchQueryChange(searchQuery))
    }
    LaunchedEffect(filters) {
        viewModel.onEvent(PlayersEvent.OnFiltersChange(filters))
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PlayersEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    val players = viewModel.players.collectAsLazyPagingItems()
    PlayersScreen(
        players = players,
        uiState = uiState,
        onEvent = viewModel::onEvent,
        scrollBehavior = scrollBehavior,
        onNavigateToEditPlayer = onNavigateToEditPlayer,
        onNavigateToDuplicatePlayer = onNavigateToDuplicatePlayer,
        onNavigateToPlayerProfile = onNavigateToPlayerProfile,
    )
}

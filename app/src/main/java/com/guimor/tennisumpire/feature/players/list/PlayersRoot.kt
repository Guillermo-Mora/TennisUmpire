package com.guimor.tennisumpire.feature.players.list

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersRoot(
    onNavigateBack: () -> Unit,
    onNavigateToEditPlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: PlayersViewModel = hiltViewModel(),
) {
    //Importante saber esto para más adelante
    //Si añades búsqueda o filtros: deberás recrear el Pager con flatMapLatest
    // sobre el texto de búsqueda, y pasar el parámetro al DAO.
    BackHandler { viewModel.onEvent(PlayersEvent.OnBackPressed) }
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
        onEvent = viewModel::onEvent,
        scrollBehavior = scrollBehavior,
        onNavigateToEditPlayer = onNavigateToEditPlayer,
        onNavigateToPlayerProfile = onNavigateToPlayerProfile,
    )
}

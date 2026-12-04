package com.guimor.tennisumpire.feature.players.list

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import com.guimor.tennisumpire.ui.message.UiMessageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersRoot(
    onNavigateBack: () -> Unit,
    onNavigateToEditPlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: PlayersViewModel = viewModel(factory = PlayersViewModel.Factory),
) {
    //Importante saber esto para más adelante
    //Si añades búsqueda o filtros: deberás recrear el Pager con flatMapLatest
    // sobre el texto de búsqueda, y pasar el parámetro al DAO.
    BackHandler { onNavigateBack() }
    val players = viewModel.players.collectAsLazyPagingItems()
    PlayersScreen(
        players = players,
        viewModel = viewModel,
        onNavigateToEditPlayer = onNavigateToEditPlayer,
        onNavigateToPlayerProfile = onNavigateToPlayerProfile,
        scrollBehavior = scrollBehavior,
    )
}

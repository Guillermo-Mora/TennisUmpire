package com.guimor.tennisumpire.ui.screen.main.navigation_bar_screens.players

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.room_database.player.FakePlayerRepository
import com.guimor.tennisumpire.ui.components.player.PlayerListCard
import com.guimor.tennisumpire.ui.components.text.textEmptyListAction
import com.guimor.tennisumpire.ui.icons.person_addIcon
import com.guimor.tennisumpire.ui.messages.UiMessageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersScreen(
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
    val noPlayersTitle = stringResource(R.string.no_players_yet)
    val tapToAddPlayerText = stringResource(R.string.tap_to_add_player)
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            textEmptyListAction(
                itemCount = players.itemCount,
                title = noPlayersTitle,
                actionText = tapToAddPlayerText,
                icon = person_addIcon
            )
            items(
                count = players.itemCount,
                key = players.itemKey { it.uid }
            ) { index ->
                val player = players[index]
                player?.let { player ->
                    PlayerListCard(
                        player = player,
                        onClickToggleAddPlayerToFavourites = {
                            viewModel.toggleAddPlayerToFavourites(
                                playerUid = player.uid
                            )
                        },
                        onClickPlayerProfile = { onNavigateToPlayerProfile(player.uid) },
                        onClickDeletePlayer = { viewModel.deletePlayer(playerUid = player.uid) },
                        onClickEditPlayer = { onNavigateToEditPlayer(player.uid) }
                    )
                    //Spacer so on the last registry you can access the actions button. Because
                    // the floating action button can cover it otherwise.
                    if (index == players.itemCount - 1) {
                        Spacer(Modifier.height(84.dp))
                    }
                }
            }
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    widthDp = 300
)
@Composable
fun PlayersScreenPreview() {
    MaterialTheme {
        Scaffold {
            PlayersScreen(
                onNavigateBack = { },
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
                viewModel = viewModel {
                    PlayersViewModel(
                        playerRepository = FakePlayerRepository(),
                        uiMessageManager = UiMessageManager()
                    )
                },
                onNavigateToEditPlayer = { _ -> },
                onNavigateToPlayerProfile = {},
            )
        }
    }
}
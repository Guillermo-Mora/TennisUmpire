package com.guimor.tennisumpire.feature.players.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.feature.players.components.PlayerListCard
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.textEmptyListAction
import com.guimor.tennisumpire.ui.designsystem.textNoResultsMessage
import com.guimor.tennisumpire.ui.icons.person_addIcon
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersScreen(
    players: LazyPagingItems<Player>,
    uiState: PlayersUiState,
    onEvent: (PlayersEvent) -> Unit,
    onNavigateToEditPlayer: (Int) -> Unit,
    onNavigateToDuplicatePlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val noPlayersTitle = stringResource(R.string.no_players_yet)
    val tapToAddPlayerText = stringResource(R.string.tap_to_add_player)
    val noPlayersFoundText = stringResource(R.string.no_players_found)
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
            item { DefaultSpacer() }
            when (
                playersEmptyState(
                    itemCount = players.itemCount,
                    query = uiState.query,
                    filters = uiState.filters,
                )
            ) {
                PlayersEmptyState.EmptyStore -> textEmptyListAction(
                    itemCount = players.itemCount,
                    title = noPlayersTitle,
                    actionText = tapToAddPlayerText,
                    icon = person_addIcon
                )

                PlayersEmptyState.NoResults -> textNoResultsMessage(
                    show = true,
                    message = noPlayersFoundText
                )

                PlayersEmptyState.None -> Unit
            }
            items(
                count = players.itemCount,
                key = players.itemKey { it.uid }
            ) { index ->
                val player = players[index]
                player?.let { player ->
                    PlayerListCard(
                        player = player,
                        onClickToggleAddPlayerToFavourites = {
                            onEvent(PlayersEvent.OnToggleFavourite(playerUid = player.uid))
                        },
                        onClickPlayerProfile = { onNavigateToPlayerProfile(player.uid) },
                        onClickDeletePlayer = {
                            onEvent(PlayersEvent.OnDeletePlayer(playerUid = player.uid))
                        },
                        onClickEditPlayer = { onNavigateToEditPlayer(player.uid) },
                        onClickDuplicatePlayer = { onNavigateToDuplicatePlayer(player.uid) }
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

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun PlayersScreenPreview() {
    val players = flowOf(
        PagingData.from(
            listOf(
                Player(
                    uid = 1,
                    firstName = "Nina",
                    lastName = "Larsson",
                    birthdate = LocalDate.of(2005, 9, 7),
                    height = 1.79f,
                    weight = 67f,
                    country = Country.COLOMBIA,
                    gender = null,
                    dominantHand = null,
                    backhand = null,
                    photo = null,
                )
            )
        )
    ).collectAsLazyPagingItems()
    PlayersScreen(
        players = players,
        uiState = PlayersUiState(),
        onEvent = {},
        onNavigateToEditPlayer = {},
        onNavigateToDuplicatePlayer = {},
        onNavigateToPlayerProfile = {},
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
    )
}

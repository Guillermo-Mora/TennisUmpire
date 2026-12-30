package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.feature.players.components.PlayerAvatar
import com.guimor.tennisumpire.feature.players.components.PlayerName

/**
 * A player slot can never select a player that is already used in another slot.
 */
fun isPlayerSelectable(playerUid: Int, excludedPlayerIds: Set<Int>): Boolean =
    playerUid !in excludedPlayerIds

fun isPlayerRowSelected(playerUid: Int, selectedPlayerUid: Int?): Boolean =
    selectedPlayerUid != null && playerUid == selectedPlayerUid

/**
 * Searchable, paged single-select player sheet. The slot label stays in the read-only field and is
 * not repeated as a sheet title; there is no `None` row.
 */
@Composable
fun FormPagedPlayerSheet(
    label: String,
    value: String,
    selectedPlayerUid: Int?,
    excludedPlayerIds: Set<Int>,
    players: LazyPagingItems<Player>,
    isOpen: Boolean,
    searchQuery: String,
    onOpen: () -> Unit,
    onDismissRequest: () -> Unit,
    onPlayerSelected: (Player) -> Unit,
    onClear: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    searchPlaceholder: String = stringResource(R.string.result_player_search_placeholder),
) {
    FormSingleSelectSheetField(
        label = label,
        value = value,
        onOpen = onOpen,
        modifier = modifier,
        canClear = selectedPlayerUid != null,
        onClear = onClear,
    )
    if (isOpen) {
        FormSingleSelectSheet(
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            searchPlaceholder = searchPlaceholder,
            onDismissRequest = onDismissRequest,
            canClear = selectedPlayerUid != null,
            onClear = onClear,
        ) {
            val refreshError = players.loadState.refresh is LoadState.Error
            val appendError = players.loadState.append is LoadState.Error
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            ) {
                if (refreshError) {
                    item {
                        PagingRetryItem(onRetry = { players.retry() })
                    }
                }
                items(count = players.itemCount) { index ->
                    val player = players[index]
                    if (player != null && isPlayerSelectable(player.uid, excludedPlayerIds)) {
                        PlayerPickerRow(
                            player = player,
                            selected = isPlayerRowSelected(player.uid, selectedPlayerUid),
                            onClick = { onPlayerSelected(player) },
                        )
                    }
                }
                if (appendError) {
                    item {
                        PagingRetryItem(onRetry = { players.retry() })
                    }
                }
            }
        }
    }
}

@Composable
private fun PagingRetryItem(onRetry: () -> Unit) {
    TextButton(
        onClick = onRetry,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = stringResource(R.string.retry))
    }
}

@Composable
private fun PlayerPickerRow(
    player: Player,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val modifier = if (selected) {
        Modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .semantics { this.selected = true }
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlayerAvatar(photo = player.photo)
        Spacer(modifier = Modifier.width(4.dp))
        PlayerName(
            firstName = player.firstName,
            lastName = player.lastName,
            short = false,
        )
    }
}

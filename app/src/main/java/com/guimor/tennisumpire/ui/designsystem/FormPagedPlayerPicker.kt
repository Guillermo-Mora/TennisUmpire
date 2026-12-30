package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.feature.players.components.PlayerAvatar
import com.guimor.tennisumpire.feature.players.components.PlayerName
import com.guimor.tennisumpire.ui.icons.cancelIcon

/**
 * A player slot can never select a player that is already used in another slot.
 */
fun isPlayerSelectable(playerUid: Int, excludedPlayerIds: Set<Int>): Boolean =
    playerUid !in excludedPlayerIds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPagedPlayerPicker(
    slotLabel: String,
    selectedPlayerUid: Int?,
    excludedPlayerIds: Set<Int>,
    players: LazyPagingItems<Player>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onPlayerSelected: (Player?) -> Unit,
    onDismiss: () -> Unit,
    searchPlaceholder: String? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val placeholder = searchPlaceholder ?: stringResource(R.string.search_placeholder)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
        ) {
            Text(
                text = slotLabel,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            MainSearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = placeholder,
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayerSelected(null) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = cancelIcon,
                            contentDescription = stringResource(
                                R.string.content_description_select_none
                            ),
                        )
                        Text(text = stringResource(R.string.none))
                    }
                }
                items(count = players.itemCount) { index ->
                    val player = players[index]
                    if (player != null && isPlayerSelectable(player.uid, excludedPlayerIds)) {
                        PlayerPickerRow(
                            player = player,
                            selected = player.uid == selectedPlayerUid,
                            onClick = { onPlayerSelected(player) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerPickerRow(
    player: Player,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val modifier = if (selected) {
        Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerAvatar(photo = player.photo)
        Spacer(modifier = Modifier.width(12.dp))
        PlayerName(
            firstName = player.firstName,
            lastName = player.lastName,
            short = false,
        )
    }
}

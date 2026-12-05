package com.guimor.tennisumpire.feature.players.profile.tabs.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.feature.players.components.PlayerFullProfileCard

@Composable
fun DetailsTab(
    player: Player?,
    heightFormat: Height,
    weightFormat: Weight,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .widthIn(max = 560.dp)
            .fillMaxWidth()
    ) {
        PlayerFullProfileCard(
            player = player,
            heightFormat = heightFormat,
            weightFormat = weightFormat,
        )
    }
}

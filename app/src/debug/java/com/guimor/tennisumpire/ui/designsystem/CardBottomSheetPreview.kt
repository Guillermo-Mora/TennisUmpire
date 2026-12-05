package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.feature.players.components.PlayerListCard
import java.time.LocalDate

@Composable
@Preview(name = "CardBottomSheet with content")
fun CardBottomSheetWithContentPreview() {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            CardBottomSheet(
                registryName = "Guillermo Mora",
                onClickDelete = {},
                onClickEdit = {},
                content = {
                    PlayerListCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        player = Player(
                            uid = 0,
                            firstName = "Guillermo",
                            lastName = "Mora",
                            birthdate = LocalDate.of(2025, 10, 27),
                            height = 1.83f,
                            weight = 68f,
                            country = null,
                            gender = PlayerGender.MALE,
                            dominantHand = PlayerDominantHand.LEFT,
                            backhand = PlayerBackhand.ONE_HANDED,
                            photo = null
                        ),
                        interactiveMode = false,
                        onClickToggleAddPlayerToFavourites = { }
                    )
                },
            ) {

            }
        }
    }
}

@Composable
@Preview(name = "CardBottomSheet without content")
fun CardBottomSheetWithoutContentPreview() {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            CardBottomSheet(
                registryName = "Guillermo Mora",
                onClickDelete = {},
                onClickEdit = {},
            ) {

            }
        }
    }
}

package com.guimor.tennisumpire.ui.components.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.room_database.player.Player
import com.guimor.tennisumpire.ui.icons.personFilledIcon
import com.guimor.tennisumpire.ui.icons.starFilledIcon
import com.guimor.tennisumpire.ui.icons.starIcon
import com.guimor.tennisumpire.ui.icons.more_vertIcon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.ui.tooling.preview.Preview
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerTitleCard(
    player: Player?,
    onClickToggleAddPlayerToFavourites: () -> Unit,
    onClickEditPlayer: (() -> Unit)? = null,
    onClickDeletePlayer: (() -> Unit)? = null,
) {
    val hasEditOrDelete = onClickEditPlayer != null || onClickDeletePlayer != null
    val registryName = player?.let {
        stringResource(R.string.player_short_name, it.firstName.first().toString(), it.lastName)
    } ?: ""

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                space = 8.dp,
                alignment = Alignment.Start
            ),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(
                    horizontal = 10.dp,
                    vertical = 10.dp
                )
                .weight(6f)
        ) {
            Box(
                modifier = Modifier
                    .size(35.dp)
            ) {
                player?.photo?.let {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    ) {
                        AsyncImage(
                            model = it,
                            contentDescription = stringResource(R.string.content_description_player_image),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(color = MaterialTheme.colorScheme.onBackground)
                        )
                    }
                } ?: Icon(
                    imageVector = personFilledIcon,
                    contentDescription = stringResource(R.string.content_description_player_image),
                    tint = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(color = MaterialTheme.colorScheme.onBackground)
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    space = 0.dp,
                    alignment = Alignment.CenterVertically
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        space = 4.dp,
                        alignment = Alignment.Start,
                    ),
                    modifier = Modifier
                        .heightIn(min = 23.dp)
                ) {
                    Text(
                        text = player?.let { player ->
                            stringResource(
                                R.string.player_short_name,
                                player.firstName.first().toString(),
                                player.lastName
                            )
                        } ?: "",
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .weight(
                                weight = 10f,
                                fill = false
                            )
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        space = 4.dp,
                        alignment = Alignment.CenterHorizontally
                    ),
                    modifier = Modifier
                        .heightIn(min = 23.dp)
                ) {
                    player?.country?.let { country ->
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                        ) {
                            Image(
                                painter = painterResource(country.flag),
                                contentDescription = stringResource(R.string.content_description_country),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                        Text(
                            text = stringResource(country.displayName),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .weight(
                                    weight = 10f,
                                    fill = false
                                )
                        )
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .weight(if (hasEditOrDelete) 2f else 1f)
        ) {
            IconButton(
                onClick = { onClickToggleAddPlayerToFavourites() },
                modifier = Modifier
                    .weight(1f)
            ) {
                Icon(
                    imageVector =
                        if (player?.favourite == true) starFilledIcon
                        else starIcon,
                    contentDescription = stringResource(R.string.content_description_toggle_favourite),
                    tint =
                        if (player?.favourite == true) MaterialTheme.colorScheme.tertiary
                        else LocalContentColor.current,
                )
            }
            if (hasEditOrDelete) {
                CardBottomSheet(
                    registryName = registryName,
                    onClickDelete = onClickDeletePlayer!!,
                    onClickEdit = onClickEditPlayer!!,
                    detailsSection = null,
                    button = { onOpenBottomSheet ->
                        IconButton(
                            onClick = onOpenBottomSheet,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = more_vertIcon,
                                contentDescription = stringResource(R.string.content_description_more_options),
                                tint = LocalContentColor.current
                            )
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(name = "PlayerTitleCard without edit/delete")
fun PlayerTitleCardWithoutCallbacksPreview() {
    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    PlayerTitleCard(
                        player = Player(
                            uid = 1,
                            firstName = "Guillermo",
                            lastName = "Mora",
                            birthdate = LocalDate.of(1990, 1, 1),
                            height = 180f,
                            weight = 75f,
                            country = null,
                            gender = com.guimor.tennisumpire.domain.model.player.PlayerGender.MALE,
                            dominantHand = com.guimor.tennisumpire.domain.model.player.PlayerDominantHand.RIGHT,
                            backhand = com.guimor.tennisumpire.domain.model.player.PlayerBackhand.TWO_HANDED,
                            photo = null
                        ),
                        onClickToggleAddPlayerToFavourites = {}
                    )
                }
            )
        }
    ) { paddingValues ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(paddingValues).fillMaxSize())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(name = "PlayerTitleCard with descenders and long name")
fun PlayerTitleCardWithDescendersPreview() {
    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    PlayerTitleCard(
                        player = Player(
                            uid = 2,
                            firstName = "Joaquín",
                            lastName = "Gutiérrez Delgado de la Fuente",
                            birthdate = LocalDate.of(1990, 1, 1),
                            height = 180f,
                            weight = 75f,
                            country = null,
                            gender = com.guimor.tennisumpire.domain.model.player.PlayerGender.MALE,
                            dominantHand = com.guimor.tennisumpire.domain.model.player.PlayerDominantHand.RIGHT,
                            backhand = com.guimor.tennisumpire.domain.model.player.PlayerBackhand.TWO_HANDED,
                            photo = null
                        ),
                        onClickToggleAddPlayerToFavourites = {}
                    )
                }
            )
        }
    ) { paddingValues ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(paddingValues).fillMaxSize())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(name = "PlayerTitleCard with edit/delete")
fun PlayerTitleCardWithCallbacksPreview() {
    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    PlayerTitleCard(
                        player = Player(
                            uid = 1,
                            firstName = "Guillermo",
                            lastName = "Mora",
                            birthdate = LocalDate.of(1990, 1, 1),
                            height = 180f,
                            weight = 75f,
                            country = null,
                            gender = com.guimor.tennisumpire.domain.model.player.PlayerGender.MALE,
                            dominantHand = com.guimor.tennisumpire.domain.model.player.PlayerDominantHand.RIGHT,
                            backhand = com.guimor.tennisumpire.domain.model.player.PlayerBackhand.TWO_HANDED,
                            photo = null
                        ),
                        onClickToggleAddPlayerToFavourites = {},
                        onClickEditPlayer = {},
                        onClickDeletePlayer = {}
                    )
                }
            )
        }
    ) { paddingValues ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(paddingValues).fillMaxSize())
    }
}
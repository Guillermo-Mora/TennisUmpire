package com.guimor.tennisumpire.ui.components.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.room_database.player.Player
import com.guimor.tennisumpire.ui.icons.article_personIcon
import com.guimor.tennisumpire.ui.icons.cakeFilledIcon
import com.guimor.tennisumpire.ui.icons.femaleIcon
import com.guimor.tennisumpire.ui.icons.fiber_manual_recordFilledIcon
import com.guimor.tennisumpire.ui.icons.maleIcon
import com.guimor.tennisumpire.ui.icons.more_vertIcon
import com.guimor.tennisumpire.ui.icons.personFilledIcon
import com.guimor.tennisumpire.ui.icons.starFilledIcon
import com.guimor.tennisumpire.ui.icons.starIcon
import java.time.LocalDate
import java.time.Period

@Composable
fun PlayerListCard(
    modifier: Modifier = Modifier,
    player: Player,
    interactiveMode: Boolean = true,
    onClickToggleAddPlayerToFavourites: () -> Unit,
    onClickDeletePlayer: (() -> Unit)? = null,
    onClickEditPlayer: (() -> Unit)? = null,
    onClickPlayerProfile: (() -> Unit)? = null
) {
    val playerAge =
        player.birthdate?.let { playerBirthdate ->
            Period.between(playerBirthdate, LocalDate.now()).years.toString()
        }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = if (interactiveMode) Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(
                onClick = { onClickPlayerProfile?.invoke() }
            )
        else modifier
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
                player.photo?.let {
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
                                .background(color = MaterialTheme.colorScheme.background)
                        )
                    }
                } ?: Icon(
                    imageVector = personFilledIcon,
                    contentDescription = stringResource(R.string.content_description_player_image),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(color = MaterialTheme.colorScheme.background)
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
                        .height(23.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.player_short_name,
                            player.firstName.first().toString(),
                            player.lastName
                        ),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .weight(
                                weight = 10f,
                                fill = false
                            )
                    )
                    player.gender?.let { gender ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                space = 4.dp,
                                alignment = Alignment.Start,
                            )
                        ) {
                            Icon(
                                imageVector = fiber_manual_recordFilledIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.background,
                                modifier = Modifier
                                    .size(10.dp)
                            )
                            Icon(
                                imageVector = when (gender) {
                                    PlayerGender.MALE -> maleIcon
                                    PlayerGender.FEMALE -> femaleIcon
                                },
                                contentDescription = stringResource(R.string.content_description_player_gender),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(15.dp)
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        space = 4.dp,
                        alignment = Alignment.CenterHorizontally
                    ),
                    modifier = Modifier
                        .height(23.dp)
                ) {
                    player.country?.let { country ->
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
                        playerAge?.let {
                            Icon(
                                imageVector = fiber_manual_recordFilledIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.background,
                                modifier = Modifier
                                    .size(10.dp)
                            )
                        }
                    }
                    playerAge?.let {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                space = 2.dp,
                                alignment = Alignment.Start
                            )
                        ) {
                            Icon(
                                imageVector = cakeFilledIcon,
                                contentDescription = stringResource(R.string.content_description_player_age),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(15.dp)
                                    .offset(y = (-1).dp),
                            )
                            Text(
                                text = playerAge,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .weight(if (interactiveMode) 2f else 1f)
        ) {
            IconButton(
                onClick = { onClickToggleAddPlayerToFavourites() },
                modifier = Modifier
                    .weight(1f)
            ) {
                Icon(
                    imageVector =
                        if (player.favourite) starFilledIcon
                        else starIcon,
                    contentDescription = stringResource(R.string.content_description_toggle_favourite),
                    tint =
                        if (player.favourite) MaterialTheme.colorScheme.tertiary
                        else LocalContentColor.current,
                )
            }
            if (interactiveMode) {
                CardBottomSheet(
                    registryName = "${player.firstName} ${player.lastName}",
                    onClickDelete = { onClickDeletePlayer?.invoke() },
                    onClickEdit = { onClickEditPlayer?.invoke() },
                    detailsSection = DetailsSection(
                        text = R.string.player_profile,
                        icon = article_personIcon,
                        onClickDetails = {onClickPlayerProfile?.invoke()}
                    ),
                    content = {
                        PlayerListCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            player = player,
                            interactiveMode = false,
                            onClickToggleAddPlayerToFavourites = { onClickToggleAddPlayerToFavourites() }
                        )
                    },
                ) { onOpenBottomSheet ->
                    IconButton(
                        onClick = { onOpenBottomSheet() },
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        Icon(
                            imageVector = more_vertIcon,
                            contentDescription = stringResource(R.string.content_description_player_options)
                        )
                    }
                }
            }
        }
    }
}
package com.guimor.tennisumpire.feature.players.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.personFilledIcon

@Composable
fun PlayerAvatar(
    photo: Any?,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.secondary,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
) {
    Box(modifier = modifier.size(35.dp)) {
        photo?.let {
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
                        .background(color = backgroundColor)
                )
            }
        } ?: Icon(
            imageVector = personFilledIcon,
            contentDescription = stringResource(R.string.content_description_player_image),
            tint = iconTint,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(color = backgroundColor)
        )
    }
}

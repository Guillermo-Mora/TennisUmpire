package com.guimor.tennisumpire.feature.players.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.starFilledIcon
import com.guimor.tennisumpire.ui.icons.starIcon

@Composable
fun FavouriteButton(
    favourite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (favourite) starFilledIcon else starIcon,
            contentDescription = stringResource(R.string.content_description_toggle_favourite),
            tint = if (favourite) MaterialTheme.colorScheme.tertiary else LocalContentColor.current,
        )
    }
}

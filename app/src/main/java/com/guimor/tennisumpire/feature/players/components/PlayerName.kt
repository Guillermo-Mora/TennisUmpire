package com.guimor.tennisumpire.feature.players.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.guimor.tennisumpire.R

@Composable
fun PlayerName(
    firstName: String?,
    lastName: String?,
    short: Boolean = true,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
) {
    val text = if (short) {
        stringResource(
            R.string.player_short_name,
            firstName?.firstOrNull()?.toString() ?: "",
            lastName.orEmpty()
        )
    } else {
        "$firstName $lastName"
    }
    Text(
        text = text,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
        fontWeight = fontWeight,
        color = color,
        modifier = modifier
    )
}

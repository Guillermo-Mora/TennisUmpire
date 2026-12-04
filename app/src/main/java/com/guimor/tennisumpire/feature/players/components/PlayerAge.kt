package com.guimor.tennisumpire.feature.players.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.cakeFilledIcon
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

@Composable
fun PlayerAge(
    birthdate: LocalDate?,
    modifier: Modifier = Modifier,
    showBirthdate: Boolean = false,
    showIcon: Boolean = true,
) {
    if (birthdate == null) return
    val age = Period.between(birthdate, LocalDate.now()).years
    val text = if (showBirthdate) {
        stringResource(
            R.string.player_age_with_birthdate,
            age,
            birthdate.format(
                DateTimeFormatter.ofPattern(
                    stringResource(R.string.date_display_pattern)
                )
            )
        )
    } else {
        age.toString()
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            space = 2.dp,
            alignment = Alignment.Start
        ),
        modifier = modifier
    ) {
        if (showIcon) {
            Icon(
                imageVector = cakeFilledIcon,
                contentDescription = stringResource(R.string.content_description_player_age),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(15.dp)
                    .offset(y = (-1).dp),
            )
        }
        Text(
            text = text,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

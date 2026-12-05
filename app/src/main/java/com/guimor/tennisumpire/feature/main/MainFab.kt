package com.guimor.tennisumpire.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun MainFab(
    icon: ImageVector,
    description: Int? = null,
    iconText: Int? = null,
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                space = 8.dp,
                alignment = Alignment.CenterHorizontally
            ),
            modifier = Modifier
                .padding(horizontal = iconText?.let { 10.dp } ?: 0.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description?.let { stringResource(description) },
            )
            iconText?.let { iconText ->
                Text(stringResource(iconText))
            }
        }
    }
}
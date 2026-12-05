package com.guimor.tennisumpire.feature.main.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.feature.main.FabData

@Composable
fun SingleFab(
    fab: FabData
) {
    FloatingActionButton(
        onClick = { fab.action?.invoke() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                space = 8.dp,
                alignment = Alignment.CenterHorizontally
            ),
            modifier = Modifier
                .padding(horizontal = fab.text?.let { 10.dp } ?: 0.dp)
        ) {
            Icon(
                imageVector = fab.icon,
                contentDescription = fab.description?.let { stringResource(it) },
            )
            fab.text?.let { Text(stringResource(it)) }
        }
    }
}
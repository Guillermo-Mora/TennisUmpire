package com.guimor.tennisumpire.feature.main.components

import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.feature.main.FabData
import com.guimor.tennisumpire.ui.icons.closeIcon

@Composable
fun MenuFab(
    fab: FabData,
    fabOptions: List<FabData>
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    FloatingActionButtonMenu(
        expanded = expanded,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = { expanded = it }
            ) {
                Icon(
                    imageVector = if (expanded) closeIcon else fab.icon,
                    contentDescription = fab.description?.let { stringResource(it) },
                    tint = if (expanded) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        },
    ) {
        fabOptions.forEach { fabOption ->
            FloatingActionButtonMenuItem(
                onClick = {
                    expanded = false
                    fabOption.action?.invoke()
                },
                text = { Text(fabOption.text?.let { stringResource(it) } ?: "") },
                icon = {
                    Icon(
                        imageVector = fabOption.icon,
                        contentDescription = fabOption.description?.let { stringResource(it) }
                    )
                }
            )
        }
    }
}
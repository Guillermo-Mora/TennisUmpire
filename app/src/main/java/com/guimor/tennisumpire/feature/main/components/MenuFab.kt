package com.guimor.tennisumpire.feature.main.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.feature.main.FabData
import com.guimor.tennisumpire.ui.icons.addIcon
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.scoreboardFilledIcon
import com.guimor.tennisumpire.ui.icons.sports_tennisFilledIcon

@Composable
fun MenuFab(
    fab: FabData,
    fabOptions: List<FabData>
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    FloatingActionButtonMenu(
        modifier = Modifier.offset(x = 16.dp, y = 16.dp),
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

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
@Preview
fun MenuFabPreview() {
    Scaffold(
        floatingActionButton = {
            MenuFab(
                fab = FabData(
                    description = null,
                    icon = addIcon,
                    action = null
                ),
                fabOptions = listOf(
                    FabData(
                        text = R.string.new_match,
                        description = null,
                        icon = sports_tennisFilledIcon,
                        action = null
                    ),
                    FabData(
                        text = R.string.add_result,
                        description = null,
                        icon = scoreboardFilledIcon,
                        action = null
                    ),
                )
            )
        }
    ) {
    }
}
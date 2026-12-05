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
fun MainFab(
    fab: FabData,
    fabOptions: List<FabData>?
) {
    if (fabOptions == null)
        SingleFab(fab = fab)
    else
        MenuFab(
            fab = fab,
            fabOptions = fabOptions
        )
}
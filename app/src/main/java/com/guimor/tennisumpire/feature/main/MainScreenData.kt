package com.guimor.tennisumpire.feature.main

import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.ui.graphics.vector.ImageVector
data class MainScreenData(
    val title: Int,
    val fab: FabData? = null,
    val fabOptions: List<FabData>? = null,
    val scrollBehavior: () -> TopAppBarScrollBehavior,
)

data class FabData(
    val text: Int? = null,
    val description: Int?,
    val icon: ImageVector,
    val action: (() -> Unit)?,
)
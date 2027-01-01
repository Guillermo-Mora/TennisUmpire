package com.guimor.tennisumpire.feature.settings

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsRoot(
    onNavigateBack: () -> Unit,
    onNavigateToUserInterface: () -> Unit,
    onNavigateToUnits: () -> Unit,
    onNavigateToAbout: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    SettingsScreen(
        onNavigateBack = onNavigateBack,
        onNavigateToUserInterface = onNavigateToUserInterface,
        onNavigateToUnits = onNavigateToUnits,
        onNavigateToAbout = onNavigateToAbout,
        scrollBehavior = scrollBehavior,
    )
}

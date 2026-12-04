package com.guimor.tennisumpire.ui.screen.main.navigation_bar_screens.results

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsRoot(
    onNavigateBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    BackHandler { onNavigateBack() }
    ResultsScreen(
        scrollBehavior = scrollBehavior
    )
}

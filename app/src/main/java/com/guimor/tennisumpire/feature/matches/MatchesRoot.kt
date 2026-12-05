package com.guimor.tennisumpire.feature.matches

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesRoot(
    scrollBehavior: TopAppBarScrollBehavior,
) {
    MatchesScreen(
        scrollBehavior = scrollBehavior
    )
}
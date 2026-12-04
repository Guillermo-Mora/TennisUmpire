package com.guimor.tennisumpire.feature.main

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import com.guimor.tennisumpire.ui.designsystem.MainTopAppBar
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarHost

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    title: String,
    onNavigateToSettings: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    snackBarHostState: androidx.compose.material3.SnackbarHostState,
    floatingActionButton: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        snackbarHost = {
            OperationSnackBarHost(snackBarHostState = snackBarHostState)
        },
        topBar = {
            MainTopAppBar(
                title = title,
                onNavigateToSettings = onNavigateToSettings,
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = floatingActionButton,
        bottomBar = bottomBar,
        content = content,
    )
}

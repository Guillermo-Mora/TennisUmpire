package com.guimor.tennisumpire.feature.main

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarHost

@Composable
fun MainScaffold(
    topBar: @Composable () -> Unit,
    snackBarHostState: androidx.compose.material3.SnackbarHostState,
    floatingActionButton: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        snackbarHost = {
            OperationSnackBarHost(snackBarHostState = snackBarHostState)
        },
        topBar = topBar,
        floatingActionButton = floatingActionButton,
        bottomBar = bottomBar,
        content = content,
    )
}

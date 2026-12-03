package com.guimor.tennisumpire.ui.components.snackbar_host

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.result.ResultEffect
import com.guimor.tennisumpire.domain.ui_messages.ResultWithUiText

@Composable
fun ResultEffectShow(
    snackBarHostState: SnackbarHostState,
    resultKey: String
) {
    ResultEffect<ResultWithUiText>(resultKey = resultKey) { result ->
        snackBarHostState.showSnackbar(
            visuals = OperationSnackBarVisuals(
                resultWithUiText = result,
                duration = SnackbarDuration.Short
            ),
        )
    }
}
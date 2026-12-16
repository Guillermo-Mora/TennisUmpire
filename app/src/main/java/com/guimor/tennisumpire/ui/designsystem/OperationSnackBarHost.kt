package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.guimor.tennisumpire.ui.message.UiMessage

/**
 * Shared snackbar state provided once at the navigation root, so a message survives navigation.
 * The default value keeps previews working without a provider.
 */
val LocalSnackbarHostState = staticCompositionLocalOf { SnackbarHostState() }

@Composable
fun OperationSnackBarHost(
    snackBarHostState: SnackbarHostState = LocalSnackbarHostState.current
) {
    SnackbarHost(hostState = snackBarHostState)
}

data class OperationSnackBarVisuals (
    val uiMessage: UiMessage,
    override val duration: SnackbarDuration,
    override val actionLabel: String? = null,
    override val message: String = "",
    override val withDismissAction: Boolean = false
) : SnackbarVisuals

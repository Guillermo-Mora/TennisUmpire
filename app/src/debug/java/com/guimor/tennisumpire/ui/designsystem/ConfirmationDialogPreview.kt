package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview(name = "Unsaved changes dialog")
private fun UnsavedChangesDialogPreview() {
    MaterialTheme {
        UnsavedChangesDialog(
            onDismissRequest = {},
            onDiscard = {},
        )
    }
}

@Composable
@Preview(
    name = "Unsaved changes dialog - long Spanish labels",
    locale = "es",
    widthDp = 320,
)
private fun UnsavedChangesDialogSpanishPreview() {
    MaterialTheme {
        UnsavedChangesDialog(
            onDismissRequest = {},
            onDiscard = {},
        )
    }
}

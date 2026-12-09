package com.guimor.tennisumpire.feature.players.form

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
@OptIn(ExperimentalMaterial3Api::class)
@Preview(heightDp = 2000)
private fun EditOrNewPlayerScreenPreview() {
    MaterialTheme {
        EditOrNewPlayerScreen(
            uiState = EditOrNewPlayerUiState(showUnsavedChangesDialog = true),
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}

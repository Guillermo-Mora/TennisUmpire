package com.guimor.tennisumpire.ui.screen.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MainRoot(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNewMatch: () -> Unit,
    onNavigateToNewResult: () -> Unit,
    onNavigateToNewPlayer: () -> Unit,
    onNavigateToEditPlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    onNavigateToNewRule: () -> Unit,
    onNavigateToEditRule: (Int) -> Unit,
    onNavigateToRuleDetails: (Int) -> Unit,
    viewModel: MainViewModel = viewModel { MainViewModel() },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MainScreen(
        uiState = uiState,
        viewModel = viewModel,
        onNavigateBack = onNavigateBack,
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToNewMatch = onNavigateToNewMatch,
        onNavigateToNewResult = onNavigateToNewResult,
        onNavigateToNewPlayer = onNavigateToNewPlayer,
        onNavigateToEditPlayer = onNavigateToEditPlayer,
        onNavigateToPlayerProfile = onNavigateToPlayerProfile,
        onNavigateToNewRule = onNavigateToNewRule,
        onNavigateToEditRule = onNavigateToEditRule,
        onNavigateToRuleDetails = onNavigateToRuleDetails,
    )
}

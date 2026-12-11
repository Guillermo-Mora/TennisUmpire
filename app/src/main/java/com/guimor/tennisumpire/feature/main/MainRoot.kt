package com.guimor.tennisumpire.feature.main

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
    onNavigateToDuplicatePlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    onNavigateToNewRule: () -> Unit,
    onNavigateToEditRule: (Int) -> Unit,
    onNavigateToDuplicateRule: (Int) -> Unit,
    onNavigateToRuleDetails: (Int) -> Unit,
) {
    MainScreen(
        onNavigateBack = onNavigateBack,
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToNewMatch = onNavigateToNewMatch,
        onNavigateToNewResult = onNavigateToNewResult,
        onNavigateToNewPlayer = onNavigateToNewPlayer,
        onNavigateToEditPlayer = onNavigateToEditPlayer,
        onNavigateToDuplicatePlayer = onNavigateToDuplicatePlayer,
        onNavigateToPlayerProfile = onNavigateToPlayerProfile,
        onNavigateToNewRule = onNavigateToNewRule,
        onNavigateToEditRule = onNavigateToEditRule,
        onNavigateToDuplicateRule = onNavigateToDuplicateRule,
        onNavigateToRuleDetails = onNavigateToRuleDetails,
    )
}

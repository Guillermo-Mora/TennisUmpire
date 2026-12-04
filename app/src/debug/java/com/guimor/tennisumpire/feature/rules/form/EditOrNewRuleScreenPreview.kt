package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.ui.message.UiMessageManager

@Composable
@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    heightDp = 3000
)
private fun EditOrNewRuleScreenPreview() {
    MaterialTheme {
        val previewViewModel = viewModel {
            EditOrNewRuleViewModel(
                ruleRepository = FakeRuleRepository(),
                uiMessageManager = UiMessageManager()
            )
        }
        val uiState by previewViewModel.uiState.collectAsStateWithLifecycle()
        EditOrNewRuleScreen(
            uiState = uiState,
            title = "New Rule",
            buttonText = "Create rule",
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
            snackBarHostState = SnackbarHostState(),
            globalSetRulesCallbacks = previewViewModel.globalSetRulesCallbacks,
            decidingSetRulesCallbacks = previewViewModel.decidingSetRulesCallbacks,
            onEvent = previewViewModel::onEvent,
            onSave = previewViewModel::onSave,
            onNavigateBack = {},
        )
    }
}

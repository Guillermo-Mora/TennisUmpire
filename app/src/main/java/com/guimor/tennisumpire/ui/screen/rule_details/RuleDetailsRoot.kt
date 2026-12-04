package com.guimor.tennisumpire.ui.screen.rule_details

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.ui.components.snackbar_host.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.effects.UiEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleDetailsRoot(
    ruleUid: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEditRule: (ruleUid: Int) -> Unit,
    viewModel: RuleDetailsViewModel = viewModel(
        factory = RuleDetailsViewModel.Factory(ruleUid = ruleUid)
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val snackBarHostState = LocalSnackbarHostState.current
    BackHandler { onNavigateBack() }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                UiEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    RuleDetailsScreen(
        uiState = uiState,
        viewModel = viewModel,
        scrollBehavior = scrollBehavior,
        snackBarHostState = snackBarHostState,
        onNavigateBack = onNavigateBack,
        onNavigateToEditRule = onNavigateToEditRule,
    )
}

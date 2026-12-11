package com.guimor.tennisumpire.feature.rules.details

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleDetailsRoot(
    ruleUid: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEditRule: (ruleUid: Int) -> Unit,
    onNavigateToDuplicateRule: (ruleUid: Int) -> Unit,
    viewModel: RuleDetailsViewModel = hiltViewModel<
        RuleDetailsViewModel,
        RuleDetailsViewModel.Factory
    > { it.create(ruleUid) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    BackHandler { viewModel.onEvent(RuleDetailsEvent.OnBackPressed) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RuleDetailsEffect.NavigateBack -> onNavigateBack()
                is RuleDetailsEffect.NavigateToEditRule ->
                    onNavigateToEditRule(effect.ruleUid)
                is RuleDetailsEffect.NavigateToDuplicateRule ->
                    onNavigateToDuplicateRule(effect.ruleUid)
            }
        }
    }
    RuleDetailsScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        scrollBehavior = scrollBehavior,
        onNavigateBack = onNavigateBack,
    )
}

package com.guimor.tennisumpire.feature.rules.list

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guimor.tennisumpire.domain.model.rule.RuleFilters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesRoot(
    searchQuery: String,
    filters: RuleFilters,
    onNavigateBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onNavigateToEditRule: (Int) -> Unit,
    onNavigateToDuplicateRule: (Int) -> Unit,
    onNavigateToRuleDetails: (Int) -> Unit,
    viewModel: RulesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { viewModel.onEvent(RulesEvent.OnBackPressed) }
    LaunchedEffect(searchQuery) {
        viewModel.onEvent(RulesEvent.OnSearchQueryChange(searchQuery))
    }
    LaunchedEffect(filters) {
        viewModel.onEvent(RulesEvent.OnFiltersChange(filters))
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RulesEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    RulesScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        scrollBehavior = scrollBehavior,
        onNavigateToEditRule = onNavigateToEditRule,
        onNavigateToDuplicateRule = onNavigateToDuplicateRule,
        onNavigateToRuleDetails = onNavigateToRuleDetails,
    )
}

package com.guimor.tennisumpire.feature.rules.form

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.effects.UiEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleFormRoot(
    ruleUid: Int?,
    onNavigateBack: () -> Unit,
    viewModel: EditOrNewRuleViewModel = hiltViewModel<
        EditOrNewRuleViewModel,
        EditOrNewRuleViewModel.Factory
    > { it.create(ruleUid) },
) {
    val isEditing = ruleUid != null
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
    EditOrNewRuleScreen(
        uiState = uiState,
        title = stringResource(if (isEditing) R.string.rule_edit else R.string.new_rule),
        buttonText = stringResource(
            if (isEditing) R.string.save_changes else R.string.rule_create
        ),
        scrollBehavior = scrollBehavior,
        snackBarHostState = snackBarHostState,
        globalSetRulesCallbacks = viewModel.globalSetRulesCallbacks,
        decidingSetRulesCallbacks = viewModel.decidingSetRulesCallbacks,
        onEvent = viewModel::onEvent,
        onSave = viewModel::onSave,
        onNavigateBack = onNavigateBack,
    )
}

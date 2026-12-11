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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleFormRoot(
    ruleUid: Int?,
    onNavigateBack: () -> Unit,
    duplicateFromUid: Int? = null,
    duplicateNameFormat: String = stringResource(R.string.duplicate_name_format),
    viewModel: EditOrNewRuleViewModel = hiltViewModel<
        EditOrNewRuleViewModel,
        EditOrNewRuleViewModel.Factory
    > { factory ->
        factory.create(
            ruleUid = ruleUid,
            duplicateFromUid = duplicateFromUid,
            duplicateNameFormat = duplicateNameFormat,
        )
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    BackHandler { viewModel.onEvent(RuleFormEvent.OnBackPressed) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RuleFormEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    EditOrNewRuleScreen(
        uiState = uiState,
        scrollBehavior = scrollBehavior,
        onEvent = viewModel::onEvent,
        onNavigateBack = { viewModel.onEvent(RuleFormEvent.OnBackPressed) },
    )
}

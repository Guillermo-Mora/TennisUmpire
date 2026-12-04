package com.guimor.tennisumpire.ui.screen.new_rule

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.room_database.rule.FakeRuleRepository
import com.guimor.tennisumpire.ui.components.snackbar_host.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.messages.UiMessageManager
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule.EditOrNewRuleScreen
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule.EditOrNewRuleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewRuleRoot(
    onNavigateBack: () -> Unit,
    viewModel: EditOrNewRuleViewModel = viewModel(
        factory = EditOrNewRuleViewModel.Factory()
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
    EditOrNewRuleScreen(
        uiState = uiState,
        viewModel = viewModel,
        title = stringResource(R.string.new_rule),
        buttonText = stringResource(R.string.rule_create),
        scrollBehavior = scrollBehavior,
        snackBarHostState = snackBarHostState,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    heightDp = 3000
)
@Composable
fun NewRuleRootPreview() {
    MaterialTheme {
        NewRuleRoot(
            onNavigateBack = {},
            viewModel = viewModel {
                EditOrNewRuleViewModel(
                    ruleRepository = FakeRuleRepository(),
                    uiMessageManager = UiMessageManager()
                )
            },
        )
    }
}

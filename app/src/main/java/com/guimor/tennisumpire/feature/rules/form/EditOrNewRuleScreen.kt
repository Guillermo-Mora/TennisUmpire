package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.designsystem.BigSpacer
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.DuplicateNameDialog
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.designsystem.MainTopAppBar
import com.guimor.tennisumpire.ui.designsystem.NavigateBackIconButton
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarHost
import com.guimor.tennisumpire.ui.designsystem.UnsavedChangesDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOrNewRuleScreen(
    uiState: EditOrNewRuleUiState,
    scrollBehavior: TopAppBarScrollBehavior,
    onEvent: (RuleFormEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val snackBarHostState = LocalSnackbarHostState.current
    val ruleNameRequester = remember { BringIntoViewRequester() }
    val ruleNameFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val saveButtonLabel = stringResource(
        if (uiState.isEditing) R.string.save_changes else R.string.rule_create
    )
    var duplicateNameFocused by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState.isDuplicate, uiState.ruleName.value) {
        if (uiState.isDuplicate && !duplicateNameFocused && uiState.ruleName.value.isNotEmpty()) {
            ruleNameRequester.bringIntoView()
            ruleNameFocusRequester.requestFocus()
            keyboardController?.show()
            duplicateNameFocused = true
        }
    }
    LaunchedEffect(uiState.saveAttempt) {
        when (uiState.firstInvalidField) {
            EditOrNewRuleRequestableFieldIDs.RULE_NAME -> ruleNameRequester.bringIntoView()
            null -> Unit
        }
    }
    Scaffold(
        snackbarHost = {
            OperationSnackBarHost(snackBarHostState = snackBarHostState)
        },
        topBar = {
            MainTopAppBar(
                title = stringResource(
                    if (uiState.isEditing) R.string.rule_edit else R.string.new_rule
                ),
                navigationIcon = {
                    NavigateBackIconButton(onNavigateBack = {
                        onNavigateBack()
                    })
                },
                scrollBehavior = scrollBehavior
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .verticalScroll(
                    state = rememberScrollState(),
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DefaultSpacer()
                RuleBasicsSection(
                    uiState = uiState,
                    onEvent = onEvent,
                    ruleNameRequester = ruleNameRequester,
                    ruleNameFocusRequester = ruleNameFocusRequester,
                )
                //Normal set rules
                HorizontalDivider()
                SetsSection(
                    isDecidingSet = false,
                    setRules = uiState.globalSetRules,
                    onEvent = { onEvent(RuleFormEvent.OnSetRulesChange(SetRulesSection.GLOBAL, it)) },
                )
                HorizontalDivider()
                DecidingSetSection(
                    uiState = uiState,
                    onEvent = onEvent,
                    onSetRulesChange = {
                        onEvent(RuleFormEvent.OnSetRulesChange(SetRulesSection.DECIDING, it))
                    },
                )
                HorizontalDivider()
                TimingSection(
                    uiState = uiState,
                    onEvent = onEvent,
                )
                BigSpacer()
                Button(
                    onClick = { onEvent(RuleFormEvent.OnSave) },
                    enabled = !uiState.isSaving
                ) {
                    Text(saveButtonLabel)
                }
                DefaultSpacer()
            }
        }
    }
    if (uiState.showUnsavedChangesDialog) {
        UnsavedChangesDialog(
            onDismissRequest = { onEvent(RuleFormEvent.OnUnsavedChangesDialogDismissed) },
            onDiscard = { onEvent(RuleFormEvent.OnDiscardChanges) },
        )
    }
    if (uiState.showDuplicateNameDialog) {
        DuplicateNameDialog(
            title = stringResource(R.string.duplicate_name_title),
            body = stringResource(
                R.string.duplicate_rule_name_body,
                uiState.ruleName.value
            ),
            confirmLabel = saveButtonLabel,
            onDismiss = { onEvent(RuleFormEvent.OnDuplicateNameDialogDismissed) },
            onConfirm = { onEvent(RuleFormEvent.OnDuplicateNameDialogConfirmed) },
        )
    }
}

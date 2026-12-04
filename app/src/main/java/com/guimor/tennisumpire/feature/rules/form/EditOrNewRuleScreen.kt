package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType.BEST_OF
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType.FIXED_QUANTITY
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.ui.designsystem.FormInformativeText
import com.guimor.tennisumpire.ui.designsystem.FormNumberPicker
import com.guimor.tennisumpire.ui.designsystem.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.designsystem.FormSwitch
import com.guimor.tennisumpire.ui.designsystem.FormTextField
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarHost
import com.guimor.tennisumpire.ui.designsystem.BigSpacer
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.MainTopAppBar
import com.guimor.tennisumpire.ui.designsystem.NavigateBackIconButton
import com.guimor.tennisumpire.ui.icons.assignmentIcon
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.form.SegmentedButtonOption
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOrNewRuleScreen(
    uiState: EditOrNewRuleUiState,
    viewModel: EditOrNewRuleViewModel,
    title: String,
    buttonText: String,
    scrollBehavior: TopAppBarScrollBehavior,
    snackBarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val ruleNameRequester = remember { BringIntoViewRequester() }
    Scaffold(
        snackbarHost = {
            OperationSnackBarHost(snackBarHostState = snackBarHostState)
        },
        topBar = {
            MainTopAppBar(
                title = title,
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
                    viewModel = viewModel,
                    ruleNameRequester = ruleNameRequester,
                )
                //Normal set rules
                HorizontalDivider()
                SetsSection(
                    isDecidingSet = false,
                    setRules = uiState.globalSetRules,
                    callbacks = viewModel.globalSetRulesCallbacks,
                )
                HorizontalDivider()
                DecidingSetSection(
                    uiState = uiState,
                    viewModel = viewModel,
                )
                BigSpacer()
                Button(
                    onClick = {
                        val firstError = viewModel.validateForm()
                        when (firstError) {
                            EditOrNewRuleRequestableFieldIDs.RULE_NAME -> {
                                scope.launch { ruleNameRequester.bringIntoView() }
                            }

                            else -> {}
                        }
                    }
                ) {
                    Text(buttonText)
                }
                DefaultSpacer()
            }
        }
    }
}


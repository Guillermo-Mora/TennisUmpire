package com.guimor.tennisumpire.feature.rules.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.feature.rules.components.RuleDetailsCard
import com.guimor.tennisumpire.feature.rules.components.RuleTitleCard
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarHost
import com.guimor.tennisumpire.ui.designsystem.NavigateBackIconButton
import com.guimor.tennisumpire.ui.designsystem.TitleCustomTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleDetailsScreen(
    uiState: RuleDetailsUiState,
    onEvent: (RuleDetailsEvent) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onNavigateBack: () -> Unit,
) {
    val snackBarHostState = LocalSnackbarHostState.current
    Scaffold(
        topBar = {
            TitleCustomTopAppBar(
                titleContent = {
                    RuleTitleCard(
                        ruleName = uiState.rule?.name,
                        onClickToggleAddRuleToFavourites = {
                            onEvent(RuleDetailsEvent.OnToggleFavourite)
                        },
                        isFavourite = uiState.rule?.favourite,
                        onClickEditRule = { onEvent(RuleDetailsEvent.OnEditRule) },
                        onClickDuplicateRule = { onEvent(RuleDetailsEvent.OnDuplicateRule) },
                        onClickDeleteRule = { onEvent(RuleDetailsEvent.OnDeleteRule) },
                        isSystem = uiState.rule?.isSystem == true,
                    )
                },
                navigationIcon = { NavigateBackIconButton { onNavigateBack() } },
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = {
            OperationSnackBarHost(snackBarHostState = snackBarHostState)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
            ) {
                RuleDetailsCard(
                    rule = uiState.rule
                )
            }
        }
    }
}

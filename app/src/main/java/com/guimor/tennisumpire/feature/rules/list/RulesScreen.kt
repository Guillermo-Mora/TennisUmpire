package com.guimor.tennisumpire.feature.rules.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.feature.rules.components.RuleListCard
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.LastRegistrySpacer
import com.guimor.tennisumpire.ui.designsystem.textEmptyListAction
import com.guimor.tennisumpire.ui.designsystem.textNoResultsMessage
import com.guimor.tennisumpire.ui.icons.add_notesIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
    uiState: RulesUiState,
    onEvent: (RulesEvent) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onNavigateToEditRule: (ruleUid: Int) -> Unit,
    onNavigateToDuplicateRule: (ruleUid: Int) -> Unit,
    onNavigateToRuleDetails: (ruleUid: Int) -> Unit,
) {
    val noRulesTitle = stringResource(R.string.no_rules_yet)
    val tapToAddRuleText = stringResource(R.string.tap_to_add_rule)
    val noRulesFoundText = stringResource(R.string.no_rules_found)
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { DefaultSpacer() }
            when (
                rulesEmptyState(
                    itemCount = uiState.rules.size,
                    query = uiState.query,
                    filters = uiState.filters,
                )
            ) {
                RulesEmptyState.EmptyStore -> textEmptyListAction(
                    itemCount = uiState.rules.size,
                    title = noRulesTitle,
                    actionText = tapToAddRuleText,
                    icon = add_notesIcon
                )

                RulesEmptyState.NoResults -> textNoResultsMessage(
                    show = true,
                    message = noRulesFoundText
                )

                RulesEmptyState.None -> Unit
            }
            itemsIndexed(
                items = uiState.rules,
                key = { _, rule -> rule.uid }
            ) { index, rule ->
                RuleListCard(
                    rule = rule,
                    onClickToggleAddRuleToFavourites = {
                        onEvent(RulesEvent.OnToggleFavourite(rule.uid))
                    },
                    onClickRuleDetails = { onNavigateToRuleDetails(rule.uid) },
                    onClickDeleteRule = { onEvent(RulesEvent.OnDeleteRule(rule.uid)) },
                    onClickEditRule = { onNavigateToEditRule(rule.uid) },
                    onClickDuplicateRule = { onNavigateToDuplicateRule(rule.uid) }
                )
                //Spacer so on the last registry you can access the actions button. Because
                // the floating action button can cover it otherwise.
                if (index == uiState.rules.size - 1) {
                    LastRegistrySpacer()
                }
            }
        }
    }
}

@Preview
@Composable
private fun RulesScreenPreview() {
    RulesScreen(
        uiState = RulesUiState(),
        onEvent = {},
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
        onNavigateToEditRule = {},
        onNavigateToDuplicateRule = {},
        onNavigateToRuleDetails = {},
    )
}

@Preview
@Composable
private fun RulesScreenFilteredNoResultsPreview() {
    RulesScreen(
        uiState = RulesUiState(
            filters = RuleFilters(onlyFavourites = true),
        ),
        onEvent = {},
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
        onNavigateToEditRule = {},
        onNavigateToDuplicateRule = {},
        onNavigateToRuleDetails = {},
    )
}

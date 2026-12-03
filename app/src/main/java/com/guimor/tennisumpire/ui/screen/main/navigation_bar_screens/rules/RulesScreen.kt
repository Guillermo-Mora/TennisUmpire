package com.guimor.tennisumpire.ui.screen.main.navigation_bar_screens.rules

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.components.rule.RuleListCard
import com.guimor.tennisumpire.ui.components.spacer.LastRegistrySpacer
import com.guimor.tennisumpire.ui.components.text.textEmptyListAction
import com.guimor.tennisumpire.ui.icons.add_notesIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
    onNavigateBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onNavigateToEditRule: (playerUid: Int) -> Unit,
    onNavigateToRuleDetails: (playerUid: Int) -> Unit,
    viewModel: RulesViewModel,
) {
    BackHandler { onNavigateBack() }
    val rules = viewModel.rules.collectAsLazyPagingItems()
    val noRulesTitle = stringResource(R.string.no_rules_yet)
    val tapToAddRuleText = stringResource(R.string.tap_to_add_rule)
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
        ) {
            textEmptyListAction(
                itemCount = rules.itemCount,
                title = noRulesTitle,
                actionText = tapToAddRuleText,
                icon = add_notesIcon
            )
            items(
                count = rules.itemCount,
                key = rules.itemKey { it.uid }
            ) { index ->
                val rule = rules[index]
                rule?.let { rule ->
                    RuleListCard(
                        rule = rule,
                        onClickToggleAddRuleToFavourites = {
                            viewModel.toggleAddRuleToFavourites(rule.uid)
                        },
                        onClickRuleDetails = { onNavigateToRuleDetails(rule.uid) },
                        onClickDeleteRule = { viewModel.deleteRule(rule.uid) },
                        onClickEditRule = { onNavigateToEditRule(rule.uid) }
                    )
                    //Spacer so on the last registry you can access the actions button. Because
                    // the floating action button can cover it otherwise.
                    if (index == rules.itemCount - 1) {
                        LastRegistrySpacer()
                    }
                }
            }
        }
    }
}
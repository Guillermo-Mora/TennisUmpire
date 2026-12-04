package com.guimor.tennisumpire.feature.rules.list

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import com.guimor.tennisumpire.ui.message.UiMessageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesRoot(
    onNavigateBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onNavigateToEditRule: (Int) -> Unit,
    onNavigateToRuleDetails: (Int) -> Unit,
    viewModel: RulesViewModel = viewModel(factory = RulesViewModel.Factory),
) {
    BackHandler { onNavigateBack() }
    val rules = viewModel.rules.collectAsLazyPagingItems()
    RulesScreen(
        rules = rules,
        viewModel = viewModel,
        scrollBehavior = scrollBehavior,
        onNavigateToEditRule = onNavigateToEditRule,
        onNavigateToRuleDetails = onNavigateToRuleDetails,
    )
}

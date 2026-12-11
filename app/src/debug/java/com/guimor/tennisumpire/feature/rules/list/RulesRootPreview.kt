package com.guimor.tennisumpire.feature.rules.list

import android.annotation.SuppressLint
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.ui.message.UiMessageManager

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    widthDp = 300
)
@Composable
fun RulesRootPreview() {
    MaterialTheme {
        Scaffold {
            RulesRoot(
                searchQuery = "",
                filters = RuleFilters(),
                onNavigateBack = { },
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
                viewModel = viewModel {
                    RulesViewModel(
                        ruleRepository = FakeRuleRepository(),
                        uiMessageManager = UiMessageManager()
                    )
                },
                onNavigateToEditRule = { _ -> },
                onNavigateToDuplicateRule = { _ -> },
                onNavigateToRuleDetails = { _ -> },
            )
        }
    }
}

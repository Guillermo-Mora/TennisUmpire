package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.ui.message.UiMessageManager

@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    heightDp = 3000
)
@Composable
fun RuleFormRootEditPreview() {
    MaterialTheme {
        RuleFormRoot(
            ruleUid = 0,
            onNavigateBack = {},
            viewModel = viewModel {
                EditOrNewRuleViewModel(
                    ruleRepository = FakeRuleRepository(),
                    uiMessageManager = UiMessageManager(),
                    ruleUid = 0,
                    duplicateNameFormat = "%1\$s (copy)",
                )
            },
        )
    }
}

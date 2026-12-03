package com.guimor.tennisumpire.ui.screen.new_rule

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.room_database.rule.FakeRuleRepository
import com.guimor.tennisumpire.ui.messages.UiMessageManager
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule.EditOrNewRuleScreen
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule.EditOrNewRuleViewModel

@Composable
fun NewRuleScreen(
    onNavigateBack: () -> Unit,
    newRuleViewModel: EditOrNewRuleViewModel,
) {
    EditOrNewRuleScreen(
        onNavigateBack = { onNavigateBack() },
        editOrNewRuleViewModel = newRuleViewModel,
        title = stringResource(R.string.new_rule),
        buttonText = stringResource(R.string.rule_create)
    )
}

@Composable
@Preview
fun NewRuleScreenPreview() {
    MaterialTheme {
        EditOrNewRuleScreen(
            onNavigateBack = {},
            editOrNewRuleViewModel = viewModel {
                EditOrNewRuleViewModel(
                    ruleRepository = FakeRuleRepository(),
                    uiMessageManager = UiMessageManager()
                )
            },
            title = "New Rule",
            buttonText = "Create rule"
        )
    }
}

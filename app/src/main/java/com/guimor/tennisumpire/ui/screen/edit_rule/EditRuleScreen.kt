package com.guimor.tennisumpire.ui.screen.edit_rule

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
fun EditRuleScreen(
    onNavigateBack: () -> Unit,
    editRuleViewModel: EditOrNewRuleViewModel,
) {
    EditOrNewRuleScreen(
        onNavigateBack = { onNavigateBack() },
        editOrNewRuleViewModel = editRuleViewModel,
        title = stringResource(R.string.rule_edit),
        buttonText = stringResource(R.string.save_changes)
    )
}

@Composable
@Preview
fun EditRuleScreenPreview() {
    MaterialTheme {
        EditOrNewRuleScreen(
            onNavigateBack = {},
            editOrNewRuleViewModel = viewModel {
                EditOrNewRuleViewModel(
                    ruleRepository = FakeRuleRepository(),
                    uiMessageManager = UiMessageManager()
                )
            },
            title = "Edit Rule",
            buttonText = stringResource(R.string.save_changes)
        )
    }
}

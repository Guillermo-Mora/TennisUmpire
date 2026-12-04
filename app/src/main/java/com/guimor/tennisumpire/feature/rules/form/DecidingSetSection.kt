package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType.BEST_OF
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.FormSwitch

@Composable
fun DecidingSetSection(
    uiState: EditOrNewRuleUiState,
    viewModel: EditOrNewRuleViewModel,
) {
    RuleSection {
        DefaultSpacer()
        SectionHeaderText(stringResource(R.string.rule_deciding_set_rules))
        DefaultSpacer()
        FormSwitch(
            label = stringResource(R.string.rule_deciding_set_rules_are_different),
            checked = uiState.areDecidingSetRulesDifferent,
            enabled = uiState.ruleSetsQuantityType == BEST_OF &&
                    uiState.ruleSetsQuantity > 1,
            onCheckedChange = viewModel::setDecidingSet
        )
        DefaultSpacer()
    }
    HorizontalDivider()
    if (uiState.areDecidingSetRulesDifferent) {
        SetsSection(
            isDecidingSet = true,
            setRules = uiState.decidingSetRules,
            callbacks = viewModel.decidingSetRulesCallbacks,
        )
        HorizontalDivider()
    }
}

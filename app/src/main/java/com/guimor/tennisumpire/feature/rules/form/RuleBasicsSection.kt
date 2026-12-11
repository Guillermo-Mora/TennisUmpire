package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType.BEST_OF
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType.FIXED_QUANTITY
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.FormNumberPicker
import com.guimor.tennisumpire.ui.designsystem.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.designsystem.FormTextField
import com.guimor.tennisumpire.ui.form.SegmentedButtonOption
import com.guimor.tennisumpire.ui.icons.assignmentIcon

@Composable
fun RuleBasicsSection(
    uiState: EditOrNewRuleUiState,
    onEvent: (RuleFormEvent) -> Unit,
    ruleNameRequester: BringIntoViewRequester,
    ruleNameFocusRequester: FocusRequester,
) {
    val ruleSetsQuantityTypeOptions = listOf(
        SegmentedButtonOption(
            label = stringResource(R.string.best_of),
            value = BEST_OF
        ),
        SegmentedButtonOption(
            label = stringResource(R.string.fixed_quantity),
            value = FIXED_QUANTITY
        ),
    )
    RuleSection {
        FormTextField(
            formFieldData = uiState.ruleName,
            icon = assignmentIcon,
            onValueChange = { onEvent(RuleFormEvent.RuleNameChanged(it)) },
            label = stringResource(R.string.rule_name),
            placeholder = stringResource(R.string.rule_name_placeholder),
            required = true,
            selectAllOnLoad = uiState.isDuplicate,
            modifier = Modifier
                .focusRequester(ruleNameFocusRequester)
                .bringIntoViewRequester(ruleNameRequester)
        )
        DefaultSpacer()
        FormSingleChoiceSegmentedButtonRow(
            label = stringResource(R.string.rule_sets_quantity),
            selectedOption = uiState.ruleSetsQuantityType,
            options = ruleSetsQuantityTypeOptions,
            onClick = { onEvent(RuleFormEvent.SetsQuantityTypeChanged(it)) },
        )
        DefaultSpacer()
        FormNumberPicker(
            value = uiState.ruleSetsQuantity,
            onValueChange = { onEvent(RuleFormEvent.SetsQuantityChanged(it)) },
            enabledRemove = RuleFormLimits.canDecrementSets(
                value = uiState.ruleSetsQuantity,
                type = uiState.ruleSetsQuantityType
            ),
            enabledAdd = RuleFormLimits.canIncrementSets(
                value = uiState.ruleSetsQuantity,
                type = uiState.ruleSetsQuantityType
            ),
            incrementQuantity = RuleFormLimits.setsStep(uiState.ruleSetsQuantityType),
            decrementQuantity = RuleFormLimits.setsStep(uiState.ruleSetsQuantityType)
        )
        DefaultSpacer()
    }
}

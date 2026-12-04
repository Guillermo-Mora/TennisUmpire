package com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.ui.model.FormFieldData
import com.guimor.tennisumpire.ui_state.BaseUiState

data class EditOrNewRuleUiState(
    //Rules
    val ruleName: FormFieldData = FormFieldData(),
    val ruleSetsQuantityType: RuleSetsQuantityType = RuleSetsQuantityType.BEST_OF,
    val ruleSetsQuantity: Int = 3,
    //Sets rules
    val globalSetRules: SetRulesFormState = SetRulesFormState.globalDefaults(),
    //Check for enabling deciding set rules
    val areDecidingSetRulesDifferent: Boolean = false,
    //Deciding set rules
    val decidingSetRules: SetRulesFormState = SetRulesFormState.decidingDefaults(),
    //favourite
    val favourite: Boolean = false
): BaseUiState()

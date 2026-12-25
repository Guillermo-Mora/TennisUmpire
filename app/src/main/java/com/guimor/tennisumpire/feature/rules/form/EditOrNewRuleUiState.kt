package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.ui.form.FormFieldData

data class EditOrNewRuleUiState(
    val isEditing: Boolean = false,
    val isDuplicate: Boolean = false,
    val saveAttempt: Int = 0,
    val firstInvalidField: EditOrNewRuleRequestableFieldIDs? = null,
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
    //Whole-match timing
    val sideChangesEnabled: Boolean = true,
    val timingRules: TimingRulesFormState = TimingRulesFormState(),
    //favourite
    val favourite: Boolean = false,
    val showUnsavedChangesDialog: Boolean = false,
    val isSaving: Boolean = false,
    val showDuplicateNameDialog: Boolean = false
)

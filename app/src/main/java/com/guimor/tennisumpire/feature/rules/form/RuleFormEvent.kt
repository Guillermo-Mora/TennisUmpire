package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType

/**
 * Everything the rule form can ask the ViewModel to do while the user edits the rule.
 * Set-rule edits are nested events carrying their section; saving is an event too.
 */
sealed interface RuleFormEvent {
    data class RuleNameChanged(val value: String) : RuleFormEvent
    data class SetsQuantityTypeChanged(val value: RuleSetsQuantityType) : RuleFormEvent
    data class SetsQuantityChanged(val value: Int) : RuleFormEvent
    data class DecidingSetChanged(val value: Boolean) : RuleFormEvent
    data class OnSetRulesChange(
        val section: SetRulesSection,
        val event: SetRulesEvent
    ) : RuleFormEvent
    data class OnTimingChange(val event: TimingEvent) : RuleFormEvent

    data object OnSave : RuleFormEvent
    data object OnBackPressed : RuleFormEvent
    data object OnUnsavedChangesDialogDismissed : RuleFormEvent
    data object OnDiscardChanges : RuleFormEvent
    data object OnDuplicateNameDialogDismissed : RuleFormEvent
    data object OnDuplicateNameDialogConfirmed : RuleFormEvent
}

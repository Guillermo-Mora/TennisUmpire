package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType

/**
 * Everything the rule form can ask the ViewModel to do while the user edits the rule.
 * Saving is a command that returns a result, so it is exposed as `onSave` instead of an event.
 * The set-rule sections keep using [SetRulesFormCallbacks].
 */
sealed interface RuleFormEvent {
    data class RuleNameChanged(val value: String) : RuleFormEvent
    data class SetsQuantityTypeChanged(val value: RuleSetsQuantityType) : RuleFormEvent
    data class SetsQuantityChanged(val value: Int) : RuleFormEvent
    data class DecidingSetChanged(val value: Boolean) : RuleFormEvent
}

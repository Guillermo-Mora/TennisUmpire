package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider

/**
 * Identifies which set-rules section an edit belongs to, so one event type can serve both.
 */
enum class SetRulesSection {
    GLOBAL,
    DECIDING
}

/**
 * The changes a set-rules section asks for. The section wrapper
 * [RuleFormEvent.OnSetRulesChange] carries the section together with the change.
 */
sealed interface SetRulesEvent {
    data class OnSetTypeChange(val value: RuleSetType) : SetRulesEvent
    data class OnGamesPerSetChange(val value: Int) : SetRulesEvent
    data class OnGameDeuceChange(val value: RuleOnGameDeuce) : SetRulesEvent
    data class OnSetDeciderChange(val value: RuleSetDecider) : SetRulesEvent
    data class OnTiebreakStartsOnOptionChange(val value: TiebreakStartsOnOption) : SetRulesEvent
    data class OnTiebreakStartsOnGamesChange(val value: Int) : SetRulesEvent
    data class OnPointsPerTiebreakChange(val value: Int) : SetRulesEvent
    data class OnTiebreakDeciderChange(val value: RuleTiebreakDecider) : SetRulesEvent
    data class OnSetsServerChangesOrderChange(val value: ServerChangesOrder) : SetRulesEvent
    data class OnSetsServerChangesQuantityChange(val value: Int) : SetRulesEvent
    data class OnTiebreaksServerChangesOrderChange(val value: ServerChangesOrder) : SetRulesEvent
    data class OnTiebreaksServerChangesQuantityChange(val value: Int) : SetRulesEvent
}

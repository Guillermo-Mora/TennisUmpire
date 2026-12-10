package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider

data class SetRulesFormState(
    val setType: RuleSetType = RuleSetType.GAMES,
    val gamesPerSet: Int = 6,
    val onGameDeuce: RuleOnGameDeuce = RuleOnGameDeuce.ADVANTAGE,
    val setDecider: RuleSetDecider = RuleSetDecider.TIEBREAK,
    val tiebreakStartsOnOption: TiebreakStartsOnOption = TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW,
    val tiebreakStartsOnGames: Int = 6,
    val pointsPerTiebreak: Int = 7,
    val tiebreakDecider: RuleTiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
    val setsServerChangesOrder: ServerChangesOrder = ServerChangesOrder.EVERY_QUANTITY,
    val setsServerChangesQuantity: Int = 1,
    val tiebreaksServerChangesOrder: ServerChangesOrder = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
    val tiebreaksServerChangesQuantity: Int = 2,
) {
    /**
     * True when the tiebreak start setting applies to this set block: a game set decided by a
     * tiebreak. Shared by the mapper and the editor so both sides agree on where it applies.
     */
    val showsTiebreakStart: Boolean
        get() = setType == RuleSetType.GAMES && setDecider == RuleSetDecider.TIEBREAK

    companion object {
        fun globalDefaults(): SetRulesFormState = SetRulesFormState()
        fun decidingDefaults(): SetRulesFormState = SetRulesFormState(pointsPerTiebreak = 10)
    }
}

enum class TiebreakStartsOnOption {
    MAXIMUM_GAMES_DRAW,
    CUSTOM,
}

enum class ServerChangesOrder {
    EVERY_QUANTITY,
    ONE_THEN_EVERY_QUANTITY;

    fun toRuleServerChangesOn(quantity: Int): RuleServerChangesOn = when (this) {
        EVERY_QUANTITY -> RuleServerChangesOn.EveryQuantity(quantity)
        ONE_THEN_EVERY_QUANTITY -> RuleServerChangesOn.OneThenEveryQuantity(quantity)
    }

    companion object {
        fun from(ruleServerChangesOn: RuleServerChangesOn): ServerChangesOrder =
            when (ruleServerChangesOn) {
                is RuleServerChangesOn.EveryQuantity -> EVERY_QUANTITY
                is RuleServerChangesOn.OneThenEveryQuantity -> ONE_THEN_EVERY_QUANTITY
            }
    }
}

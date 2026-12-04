package com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule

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
    val pointsPerTiebreak: Int = 7,
    val tiebreakDecider: RuleTiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
    val setsServerChangesOrder: ServerChangesOrder = ServerChangesOrder.EVERY_QUANTITY,
    val setsServerChangesQuantity: Int = 1,
    val tiebreaksServerChangesOrder: ServerChangesOrder = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
    val tiebreaksServerChangesQuantity: Int = 2,
) {
    companion object {
        fun globalDefaults(): SetRulesFormState = SetRulesFormState()
        fun decidingDefaults(): SetRulesFormState = SetRulesFormState(pointsPerTiebreak = 10)
    }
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

data class SetRulesFormCallbacks(
    val onSetTypeChange: (RuleSetType) -> Unit,
    val onGamesPerSetChange: (Int) -> Unit,
    val onGameDeuceChange: (RuleOnGameDeuce) -> Unit,
    val onSetDeciderChange: (RuleSetDecider) -> Unit,
    val onPointsPerTiebreakChange: (Int) -> Unit,
    val onTiebreakDeciderChange: (RuleTiebreakDecider) -> Unit,
    val onSetsServerChangesOrderChange: (ServerChangesOrder) -> Unit,
    val onSetsServerChangesQuantityChange: (Int) -> Unit,
    val onTiebreaksServerChangesOrderChange: (ServerChangesOrder) -> Unit,
    val onTiebreaksServerChangesQuantityChange: (Int) -> Unit,
)

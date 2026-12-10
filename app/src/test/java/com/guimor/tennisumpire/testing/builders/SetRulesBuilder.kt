package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.rule.SetRules
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider

/**
 * Configurable test set-rules block with the same defaults the production form uses.
 */
class SetRulesBuilder {
    private var setType: RuleSetType = RuleSetType.GAMES
    private var setsServerChangesOn: RuleServerChangesOn? =
        RuleServerChangesOn.EveryQuantity(1)
    private var gamesPerSet: Int? = 6
    private var onGameDeuce: RuleOnGameDeuce? = RuleOnGameDeuce.ADVANTAGE
    private var setDecider: RuleSetDecider? = RuleSetDecider.TIEBREAK
    private var tiebreakStartsOn: Int? = null
    private var pointsPerTiebreak: Int? = 7
    private var tiebreakDecider: RuleTiebreakDecider? = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE
    private var tiebreaksServerChangesOn: RuleServerChangesOn? =
        RuleServerChangesOn.OneThenEveryQuantity(2)

    fun withSetType(value: RuleSetType) = apply { setType = value }
    fun withSetsServerChangesOn(value: RuleServerChangesOn?) = apply {
        setsServerChangesOn = value
    }

    fun withGamesPerSet(value: Int?) = apply { gamesPerSet = value }
    fun withOnGameDeuce(value: RuleOnGameDeuce?) = apply { onGameDeuce = value }
    fun withSetDecider(value: RuleSetDecider?) = apply { setDecider = value }
    fun withTiebreakStartsOn(value: Int?) = apply { tiebreakStartsOn = value }
    fun withPointsPerTiebreak(value: Int?) = apply { pointsPerTiebreak = value }
    fun withTiebreakDecider(value: RuleTiebreakDecider?) = apply { tiebreakDecider = value }
    fun withTiebreaksServerChangesOn(value: RuleServerChangesOn?) = apply {
        tiebreaksServerChangesOn = value
    }

    fun build(): SetRules = SetRules(
        setType = setType,
        setsServerChangesOn = setsServerChangesOn,
        gamesPerSet = gamesPerSet,
        onGameDeuce = onGameDeuce,
        setDecider = setDecider,
        tiebreakStartsOn = tiebreakStartsOn,
        pointsPerTiebreak = pointsPerTiebreak,
        tiebreakDecider = tiebreakDecider,
        tiebreaksServerChangesOn = tiebreaksServerChangesOn,
    )
}

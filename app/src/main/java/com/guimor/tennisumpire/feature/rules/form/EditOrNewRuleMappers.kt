package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.data.local.rule.RuleTimingRules
import com.guimor.tennisumpire.data.local.rule.SetRules

/**
 * Converts the form state of a set block into the persisted [SetRules] entity.
 *
 * The nulling rules mirror the previous ViewModel implementation exactly:
 * - games related fields are only kept when the set type is [RuleSetType.GAMES];
 * - tiebreak points and decider are only kept when the set decider is
 *   [RuleSetDecider.TIEBREAK], even when the set type is [RuleSetType.TIEBREAK];
 * - the tiebreak start is only kept when [SetRulesFormState.showsTiebreakStart] is true;
 * - the tiebreaks serving order is kept when either the set type or the set decider
 *   is a tiebreak.
 *
 * The asymmetry between the last two conditions is intentional and preserved to keep
 * the persisted result unchanged. It is covered by tests.
 */
fun SetRulesFormState.toSetRules(): SetRules = SetRules(
    setType = setType,
    gamesPerSet = if (setType == RuleSetType.GAMES) gamesPerSet else null,
    onGameDeuce = if (setType == RuleSetType.GAMES) onGameDeuce else null,
    setDecider = if (setType == RuleSetType.GAMES) setDecider else null,
    tiebreakStartsOn =
        when {
            !showsTiebreakStart -> null
            tiebreakStartsOnOption == TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW -> gamesPerSet
            else -> tiebreakStartsOnGames
        },
    pointsPerTiebreak = if (setDecider == RuleSetDecider.TIEBREAK) pointsPerTiebreak else null,
    tiebreakDecider = if (setDecider == RuleSetDecider.TIEBREAK) tiebreakDecider else null,
    setsServerChangesOn =
        if (setType == RuleSetType.GAMES)
            setsServerChangesOrder.toRuleServerChangesOn(setsServerChangesQuantity)
        else null,
    tiebreaksServerChangesOn =
        if (setType == RuleSetType.TIEBREAK || setDecider == RuleSetDecider.TIEBREAK)
            tiebreaksServerChangesOrder.toRuleServerChangesOn(tiebreaksServerChangesQuantity)
        else null,
)

/**
 * Builds the form state from a persisted [SetRules], filling the same defaults the
 * previous ViewModel used when a field was absent.
 */
fun SetRules.toFormState(defaultPointsPerTiebreak: Int = 7): SetRulesFormState =
    SetRulesFormState(
        setType = setType,
        gamesPerSet = gamesPerSet ?: 6,
        onGameDeuce = onGameDeuce ?: RuleOnGameDeuce.ADVANTAGE,
        setDecider = setDecider ?: RuleSetDecider.TIEBREAK,
        tiebreakStartsOnOption =
            if (tiebreakStartsOn == null || tiebreakStartsOn == gamesPerSet)
                TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW
            else TiebreakStartsOnOption.CUSTOM,
        tiebreakStartsOnGames = tiebreakStartsOn ?: gamesPerSet ?: 6,
        pointsPerTiebreak = pointsPerTiebreak ?: defaultPointsPerTiebreak,
        tiebreakDecider = tiebreakDecider ?: RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
        setsServerChangesOrder = setsServerChangesOn?.let(ServerChangesOrder::from)
            ?: ServerChangesOrder.EVERY_QUANTITY,
        setsServerChangesQuantity = setsServerChangesOn?.quantity ?: 1,
        tiebreaksServerChangesOrder = tiebreaksServerChangesOn?.let(ServerChangesOrder::from)
            ?: ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
        tiebreaksServerChangesQuantity = tiebreaksServerChangesOn?.quantity ?: 2,
    )

fun TimingRulesFormState.toRuleTimingRules(): RuleTimingRules = RuleTimingRules(
    pointIntervalEnabled = pointInterval.enabled,
    pointIntervalSeconds = pointInterval.seconds,
    changeoverEnabled = changeover.enabled,
    changeoverSeconds = changeover.seconds,
    setBreakEnabled = setBreak.enabled,
    setBreakSeconds = setBreak.seconds,
)

fun RuleTimingRules.toFormState(): TimingRulesFormState = TimingRulesFormState(
    pointInterval = RuleTimerFormState(
        enabled = pointIntervalEnabled,
        seconds = pointIntervalSeconds,
    ),
    changeover = RuleTimerFormState(
        enabled = changeoverEnabled,
        seconds = changeoverSeconds,
    ),
    setBreak = RuleTimerFormState(
        enabled = setBreakEnabled,
        seconds = setBreakSeconds,
    ),
)

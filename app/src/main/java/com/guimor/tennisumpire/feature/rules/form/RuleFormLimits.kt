package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType

object RuleFormLimits {
    const val MIN_NUMBER = 1
    const val MAX_SETS = 9
    const val MAX_GAMES_PER_SET = 50
    const val MAX_TIEBREAK_POINTS = 50
    const val MAX_TIEBREAK_STARTS_ON = 50
    const val MAX_SERVER_CHANGES_QUANTITY = 50
    const val MIN_TIMER_SECONDS = 1
    const val MAX_TIMER_SECONDS = 3599

    fun canDecrementNumber(value: Int): Boolean = value > MIN_NUMBER

    fun canIncrementGamesPerSet(value: Int): Boolean = value < MAX_GAMES_PER_SET

    fun canIncrementPointsPerTiebreak(value: Int): Boolean = value < MAX_TIEBREAK_POINTS

    fun canIncrementTiebreakStartsOn(value: Int): Boolean = value < MAX_TIEBREAK_STARTS_ON

    fun canIncrementServerChangesQuantity(value: Int): Boolean =
        value < MAX_SERVER_CHANGES_QUANTITY

    fun canDecrementTimerSeconds(value: Int): Boolean = value > MIN_TIMER_SECONDS

    fun canIncrementTimerSeconds(value: Int): Boolean = value < MAX_TIMER_SECONDS

    fun clampTimerSeconds(value: Int): Int =
        value.coerceIn(MIN_TIMER_SECONDS, MAX_TIMER_SECONDS)

    fun canDecrementSets(value: Int, type: RuleSetsQuantityType): Boolean =
        if (type == RuleSetsQuantityType.BEST_OF) value - 1 > MIN_NUMBER
        else value > MIN_NUMBER

    fun canIncrementSets(value: Int, type: RuleSetsQuantityType): Boolean =
        if (type == RuleSetsQuantityType.BEST_OF) value + 1 < MAX_SETS
        else value < MAX_SETS

    fun setsStep(type: RuleSetsQuantityType): Int =
        if (type == RuleSetsQuantityType.BEST_OF) 2 else 1
}

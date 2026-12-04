package com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType

object RuleFormLimits {
    const val MIN_NUMBER = 1
    const val MAX_NUMBER = 21

    fun canDecrementNumber(value: Int): Boolean = value > MIN_NUMBER
    fun canIncrementNumber(value: Int): Boolean = value < MAX_NUMBER

    fun canDecrementSets(value: Int, type: RuleSetsQuantityType): Boolean =
        if (type == RuleSetsQuantityType.BEST_OF) value - 1 > MIN_NUMBER
        else value > MIN_NUMBER

    fun canIncrementSets(value: Int, type: RuleSetsQuantityType): Boolean =
        if (type == RuleSetsQuantityType.BEST_OF) value + 1 < MAX_NUMBER
        else value < MAX_NUMBER

    fun setsStep(type: RuleSetsQuantityType): Int =
        if (type == RuleSetsQuantityType.BEST_OF) 2 else 1
}

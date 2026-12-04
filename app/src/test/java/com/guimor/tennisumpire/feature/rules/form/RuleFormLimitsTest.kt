package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleFormLimitsTest {
    @Test
    fun `number limits cover the whole 1 to 21 range`() {
        for (value in 1..21) {
            assertEquals(value > 1, RuleFormLimits.canDecrementNumber(value))
            assertEquals(value < 21, RuleFormLimits.canIncrementNumber(value))
        }
        assertFalse(RuleFormLimits.canDecrementNumber(1))
        assertTrue(RuleFormLimits.canIncrementNumber(1))
        assertTrue(RuleFormLimits.canDecrementNumber(21))
        assertFalse(RuleFormLimits.canIncrementNumber(21))
    }

    @Test
    fun `best of sets move in steps of two and allow reaching 21 from 19`() {
        assertEquals(2, RuleFormLimits.setsStep(RuleSetsQuantityType.BEST_OF))
        assertTrue(RuleFormLimits.canIncrementSets(19, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canIncrementSets(20, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canIncrementSets(21, RuleSetsQuantityType.BEST_OF))

        assertTrue(RuleFormLimits.canDecrementSets(3, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canDecrementSets(2, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canDecrementSets(1, RuleSetsQuantityType.BEST_OF))
    }

    @Test
    fun `number bounds include the whole range and reject values outside it`() {
        assertFalse(RuleFormLimits.canDecrementNumber(0))
        assertTrue(RuleFormLimits.canDecrementNumber(2))
        assertTrue(RuleFormLimits.canIncrementNumber(20))
        assertFalse(RuleFormLimits.canIncrementNumber(22))
    }

    @Test
    fun `best of sets stay odd and within the bounds`() {
        assertTrue(RuleFormLimits.canIncrementSets(1, RuleSetsQuantityType.BEST_OF))
        assertTrue(RuleFormLimits.canIncrementSets(3, RuleSetsQuantityType.BEST_OF))
        assertTrue(RuleFormLimits.canIncrementSets(19, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canIncrementSets(21, RuleSetsQuantityType.BEST_OF))

        assertFalse(RuleFormLimits.canDecrementSets(1, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canDecrementSets(2, RuleSetsQuantityType.BEST_OF))
        assertTrue(RuleFormLimits.canDecrementSets(5, RuleSetsQuantityType.BEST_OF))
    }

    @Test
    fun `fixed quantity sets move in steps of one`() {
        assertEquals(1, RuleFormLimits.setsStep(RuleSetsQuantityType.FIXED_QUANTITY))
        assertTrue(RuleFormLimits.canIncrementSets(20, RuleSetsQuantityType.FIXED_QUANTITY))
        assertFalse(RuleFormLimits.canIncrementSets(21, RuleSetsQuantityType.FIXED_QUANTITY))

        assertTrue(RuleFormLimits.canDecrementSets(2, RuleSetsQuantityType.FIXED_QUANTITY))
        assertFalse(RuleFormLimits.canDecrementSets(1, RuleSetsQuantityType.FIXED_QUANTITY))
    }
}

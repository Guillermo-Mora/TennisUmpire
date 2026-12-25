package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleFormLimitsTest {
    @Test
    fun `games per set cover the whole 1 to 50 range`() {
        for (value in 1..50) {
            assertEquals(value > 1, RuleFormLimits.canDecrementNumber(value))
            assertEquals(value < 50, RuleFormLimits.canIncrementGamesPerSet(value))
        }
        assertFalse(RuleFormLimits.canDecrementNumber(0))
        assertTrue(RuleFormLimits.canDecrementNumber(50))
        assertTrue(RuleFormLimits.canIncrementGamesPerSet(49))
        assertFalse(RuleFormLimits.canIncrementGamesPerSet(50))
        assertFalse(RuleFormLimits.canIncrementGamesPerSet(51))
    }

    @Test
    fun `points per tiebreak cover the whole 1 to 50 range`() {
        for (value in 1..50) {
            assertEquals(value > 1, RuleFormLimits.canDecrementNumber(value))
            assertEquals(value < 50, RuleFormLimits.canIncrementPointsPerTiebreak(value))
        }
        assertFalse(RuleFormLimits.canDecrementNumber(0))
        assertTrue(RuleFormLimits.canDecrementNumber(50))
        assertTrue(RuleFormLimits.canIncrementPointsPerTiebreak(49))
        assertFalse(RuleFormLimits.canIncrementPointsPerTiebreak(50))
        assertFalse(RuleFormLimits.canIncrementPointsPerTiebreak(51))
    }

    @Test
    fun `tiebreak starts on cover the whole 1 to 50 range`() {
        for (value in 1..50) {
            assertEquals(value > 1, RuleFormLimits.canDecrementNumber(value))
            assertEquals(value < 50, RuleFormLimits.canIncrementTiebreakStartsOn(value))
        }
        assertFalse(RuleFormLimits.canDecrementNumber(1))
        assertTrue(RuleFormLimits.canDecrementNumber(50))
        assertTrue(RuleFormLimits.canIncrementTiebreakStartsOn(49))
        assertFalse(RuleFormLimits.canIncrementTiebreakStartsOn(50))
        assertFalse(RuleFormLimits.canIncrementTiebreakStartsOn(51))
    }

    @Test
    fun `serve rotation quantities cover the whole 1 to 50 range`() {
        for (value in 1..50) {
            assertEquals(value > 1, RuleFormLimits.canDecrementNumber(value))
            assertEquals(value < 50, RuleFormLimits.canIncrementServerChangesQuantity(value))
        }
        assertFalse(RuleFormLimits.canDecrementNumber(1))
        assertTrue(RuleFormLimits.canDecrementNumber(50))
        assertTrue(RuleFormLimits.canIncrementServerChangesQuantity(49))
        assertFalse(RuleFormLimits.canIncrementServerChangesQuantity(50))
    }

    @Test
    fun `timer seconds stay within one second and 59 minutes 59 seconds`() {
        assertFalse(RuleFormLimits.canDecrementTimerSeconds(1))
        assertTrue(RuleFormLimits.canDecrementTimerSeconds(2))
        assertTrue(RuleFormLimits.canIncrementTimerSeconds(3598))
        assertFalse(RuleFormLimits.canIncrementTimerSeconds(3599))
        assertEquals(1, RuleFormLimits.clampTimerSeconds(0))
        assertEquals(3599, RuleFormLimits.clampTimerSeconds(3600))
        assertEquals(25, RuleFormLimits.clampTimerSeconds(25))
    }

    @Test
    fun `best of sets move in steps of two and allow reaching 9 from 7`() {
        assertEquals(2, RuleFormLimits.setsStep(RuleSetsQuantityType.BEST_OF))
        assertTrue(RuleFormLimits.canIncrementSets(7, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canIncrementSets(8, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canIncrementSets(9, RuleSetsQuantityType.BEST_OF))

        assertTrue(RuleFormLimits.canDecrementSets(3, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canDecrementSets(2, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canDecrementSets(1, RuleSetsQuantityType.BEST_OF))
    }

    @Test
    fun `fixed quantity sets move in steps of one and stop at 9`() {
        assertEquals(1, RuleFormLimits.setsStep(RuleSetsQuantityType.FIXED_QUANTITY))
        assertTrue(RuleFormLimits.canIncrementSets(8, RuleSetsQuantityType.FIXED_QUANTITY))
        assertFalse(RuleFormLimits.canIncrementSets(9, RuleSetsQuantityType.FIXED_QUANTITY))

        assertTrue(RuleFormLimits.canDecrementSets(2, RuleSetsQuantityType.FIXED_QUANTITY))
        assertFalse(RuleFormLimits.canDecrementSets(1, RuleSetsQuantityType.FIXED_QUANTITY))
    }

    @Test
    fun `stored sets value of 21 can be decreased but not increased`() {
        assertTrue(RuleFormLimits.canDecrementSets(21, RuleSetsQuantityType.BEST_OF))
        assertFalse(RuleFormLimits.canIncrementSets(21, RuleSetsQuantityType.BEST_OF))
        assertTrue(RuleFormLimits.canDecrementSets(21, RuleSetsQuantityType.FIXED_QUANTITY))
        assertFalse(RuleFormLimits.canIncrementSets(21, RuleSetsQuantityType.FIXED_QUANTITY))
    }

    @Test
    fun `stored games and tiebreak values of 21 can be increased up to 50`() {
        assertTrue(RuleFormLimits.canIncrementGamesPerSet(21))
        assertTrue(RuleFormLimits.canIncrementPointsPerTiebreak(21))
        assertFalse(RuleFormLimits.canIncrementGamesPerSet(50))
        assertFalse(RuleFormLimits.canIncrementPointsPerTiebreak(50))
    }
}

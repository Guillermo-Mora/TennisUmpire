package com.guimor.tennisumpire.domain.model.rule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleFiltersTest {
    @Test
    fun `empty filters are inactive with no active count`() {
        val filters = RuleFilters()

        assertFalse(filters.isActive)
        assertEquals(0, filters.activeCount)
    }

    @Test
    fun `a single filter is active and counted`() {
        val filters = RuleFilters(setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF))

        assertTrue(filters.isActive)
        assertEquals(1, filters.activeCount)
    }

    @Test
    fun `multiple filters are all counted`() {
        val filters = RuleFilters(
            setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF),
            setTypes = setOf(RuleSetType.GAMES),
            setDeciders = setOf(RuleSetDecider.TIEBREAK),
            onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE),
            tiebreakDeciders = setOf(RuleTiebreakDecider.GOLDEN_POINT),
            decidingSetMode = setOf(DecidingSetMode.DIFFERENT),
            onlyFavourites = true,
        )

        assertTrue(filters.isActive)
        assertEquals(7, filters.activeCount)
    }

    @Test
    fun `several values of one attribute are counted individually`() {
        val filters = RuleFilters(
            setsQuantityTypes = setOf(
                RuleSetsQuantityType.BEST_OF,
                RuleSetsQuantityType.FIXED_QUANTITY,
            ),
            setTypes = setOf(RuleSetType.GAMES, RuleSetType.TIEBREAK),
            onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE, RuleOnGameDeuce.STAR_POINT),
        )

        assertTrue(filters.isActive)
        assertEquals(6, filters.activeCount)
    }

    @Test
    fun `the deciding mode is counted as one filter`() {
        val filters = RuleFilters(decidingSetMode = setOf(DecidingSetMode.SAME))

        assertTrue(filters.isActive)
        assertEquals(1, filters.activeCount)
    }

    @Test
    fun `favourites only is an active filter`() {
        val filters = RuleFilters(onlyFavourites = true)

        assertTrue(filters.isActive)
        assertEquals(1, filters.activeCount)
    }
}

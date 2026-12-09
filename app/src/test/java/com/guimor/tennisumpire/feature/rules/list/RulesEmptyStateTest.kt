package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.domain.model.rule.DecidingSetMode
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import org.junit.Assert.assertEquals
import org.junit.Test

class RulesEmptyStateTest {
    @Test
    fun `a non empty list has no empty state`() {
        assertEquals(
            RulesEmptyState.None,
            rulesEmptyState(itemCount = 1, query = "", filters = RuleFilters())
        )
    }

    @Test
    fun `an empty store with no query and no filters offers the call to action`() {
        assertEquals(
            RulesEmptyState.EmptyStore,
            rulesEmptyState(itemCount = 0, query = "", filters = RuleFilters())
        )
    }

    @Test
    fun `an empty query result shows the no results message`() {
        assertEquals(
            RulesEmptyState.NoResults,
            rulesEmptyState(itemCount = 0, query = "advantage", filters = RuleFilters())
        )
    }

    @Test
    fun `active filters with no query show the no results message`() {
        assertEquals(
            RulesEmptyState.NoResults,
            rulesEmptyState(
                itemCount = 0,
                query = "",
                filters = RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE)),
            )
        )
    }

    @Test
    fun `the deciding mode alone shows the no results message`() {
        assertEquals(
            RulesEmptyState.NoResults,
            rulesEmptyState(
                itemCount = 0,
                query = "",
                filters = RuleFilters(decidingSetMode = setOf(DecidingSetMode.DIFFERENT)),
            )
        )
    }

    @Test
    fun `favourites only with no query shows the no results message`() {
        assertEquals(
            RulesEmptyState.NoResults,
            rulesEmptyState(
                itemCount = 0,
                query = "",
                filters = RuleFilters(onlyFavourites = true),
            )
        )
    }

    @Test
    fun `active filters with a query show the no results message`() {
        assertEquals(
            RulesEmptyState.NoResults,
            rulesEmptyState(
                itemCount = 0,
                query = "advantage",
                filters = RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE)),
            )
        )
    }
}

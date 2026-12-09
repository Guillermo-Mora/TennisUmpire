package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.domain.model.rule.DecidingSetMode
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import org.junit.Assert.assertEquals
import org.junit.Test

class RuleFiltersSaverTest {
    @Test
    fun `round trips empty filters`() {
        assertEquals(RuleFilters(), decodeRuleFilters(encodeRuleFilters(RuleFilters())))
    }

    @Test
    fun `round trips a single value for every attribute`() {
        val filters = RuleFilters(
            setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF),
            setTypes = setOf(RuleSetType.GAMES),
            setDeciders = setOf(RuleSetDecider.TIEBREAK),
            onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE),
            tiebreakDeciders = setOf(RuleTiebreakDecider.GOLDEN_POINT),
            decidingSetMode = setOf(DecidingSetMode.SAME),
            onlyFavourites = true,
        )

        assertEquals(filters, decodeRuleFilters(encodeRuleFilters(filters)))
    }

    @Test
    fun `round trips several values for every attribute`() {
        val filters = RuleFilters(
            setsQuantityTypes = setOf(
                RuleSetsQuantityType.BEST_OF,
                RuleSetsQuantityType.FIXED_QUANTITY,
            ),
            setTypes = setOf(RuleSetType.GAMES, RuleSetType.TIEBREAK),
            setDeciders = setOf(RuleSetDecider.TIEBREAK, RuleSetDecider.TWO_GAMES_DIFFERENCE),
            onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE, RuleOnGameDeuce.STAR_POINT),
            tiebreakDeciders = setOf(
                RuleTiebreakDecider.GOLDEN_POINT,
                RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
            ),
            decidingSetMode = setOf(DecidingSetMode.DIFFERENT),
        )

        assertEquals(filters, decodeRuleFilters(encodeRuleFilters(filters)))
    }

    @Test
    fun `short payload restores the missing slots as no restriction`() {
        val shortPayload = listOf("BEST_OF", "GAMES")

        assertEquals(
            RuleFilters(
                setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF),
                setTypes = setOf(RuleSetType.GAMES),
            ),
            decodeRuleFilters(shortPayload),
        )
    }

    @Test
    fun `empty payload restores empty filters`() {
        assertEquals(RuleFilters(), decodeRuleFilters(emptyList()))
    }

    @Test
    fun `unknown enum names fall back to no restriction`() {
        val unknownValues = listOf(
            "NOT_A_QUANTITY",
            "NOT_A_SET_TYPE",
            "NOT_A_DECIDER",
            "NOT_A_DEUCE",
            "NOT_A_TIEBREAK_DECIDER",
            "NOT_A_MODE",
        )

        assertEquals(RuleFilters(), decodeRuleFilters(unknownValues))
    }

    @Test
    fun `unknown names are dropped while known names are kept`() {
        val mixedValues = listOf(
            "NOT_A_QUANTITY|BEST_OF|",
            "GAMES|NOT_A_SET_TYPE",
            "TIEBREAK",
            "",
            "GOLDEN_POINT",
            "DIFFERENT",
            "true",
        )

        assertEquals(
            RuleFilters(
                setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF),
                setTypes = setOf(RuleSetType.GAMES),
                setDeciders = setOf(RuleSetDecider.TIEBREAK),
                tiebreakDeciders = setOf(RuleTiebreakDecider.GOLDEN_POINT),
                decidingSetMode = setOf(DecidingSetMode.DIFFERENT),
                onlyFavourites = true,
            ),
            decodeRuleFilters(mixedValues),
        )
    }
}

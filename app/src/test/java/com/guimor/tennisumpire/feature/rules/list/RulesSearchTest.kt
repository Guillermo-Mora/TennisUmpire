package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.domain.model.rule.DecidingSetMode
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import com.guimor.tennisumpire.testing.builders.SetRulesBuilder
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesSearchTest {
    private fun rule(name: String) = RuleBuilder().withName(name).build()

    @Test
    fun `query matches the rule name by token`() {
        assertTrue(rule("Tiebreak rule").matchesSearch("tie break"))
    }

    @Test
    fun `rule name matching ignores case and accents`() {
        assertTrue(rule("José rule").matchesSearch("JOSE"))
    }

    @Test
    fun `non matching query is excluded`() {
        assertFalse(rule("Tiebreak rule").matchesSearch("advantage"))
    }

    @Test
    fun `empty filters match every rule`() {
        assertTrue(rule("Tiebreak rule").matchesFilters(RuleFilters()))
    }

    @Test
    fun `values within one attribute combine with OR`() {
        val advantage = RuleBuilder()
            .withSetRules(SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build())
            .build()
        val goldenPoint = RuleBuilder()
            .withSetRules(SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build())
            .build()
        val starPoint = RuleBuilder()
            .withSetRules(SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.STAR_POINT).build())
            .build()
        val filters = RuleFilters(
            onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE, RuleOnGameDeuce.GOLDEN_POINT),
        )

        assertTrue(advantage.matchesFilters(filters))
        assertTrue(goldenPoint.matchesFilters(filters))
        assertFalse(starPoint.matchesFilters(filters))
    }

    @Test
    fun `different attributes combine with AND`() {
        val gamesWithAdvantage = RuleBuilder()
            .withSetRules(
                SetRulesBuilder()
                    .withSetType(RuleSetType.GAMES)
                    .withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE)
                    .build()
            )
            .build()
        val gamesWithGoldenPoint = RuleBuilder()
            .withSetRules(
                SetRulesBuilder()
                    .withSetType(RuleSetType.GAMES)
                    .withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT)
                    .build()
            )
            .build()
        val filters = RuleFilters(
            setTypes = setOf(RuleSetType.GAMES),
            onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE),
        )

        assertTrue(gamesWithAdvantage.matchesFilters(filters))
        assertFalse(gamesWithGoldenPoint.matchesFilters(filters))
    }

    @Test
    fun `a null value never matches a selected value`() {
        val missingDeuce = RuleBuilder()
            .withSetRules(SetRulesBuilder().withOnGameDeuce(null).build())
            .build()

        assertFalse(
            missingDeuce.matchesFilters(
                RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE))
            )
        )
        assertTrue(missingDeuce.matchesFilters(RuleFilters()))
    }

    @Test
    fun `attributes are not mixed across blocks`() {
        val rule = RuleBuilder()
            .withSetRules(
                SetRulesBuilder()
                    .withSetType(RuleSetType.GAMES)
                    .withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE)
                    .build()
            )
            .withDecidingSetRules(
                SetRulesBuilder()
                    .withSetType(RuleSetType.TIEBREAK)
                    .withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT)
                    .build()
            )
            .build()
        val filters = RuleFilters(
            setTypes = setOf(RuleSetType.TIEBREAK),
            onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE),
            decidingSetMode = setOf(DecidingSetMode.DIFFERENT),
        )

        assertFalse(rule.matchesFilters(filters))
    }

    @Test
    fun `sets quantity type filters at rule level`() {
        val bestOf = RuleBuilder()
            .withSetsQuantityType(RuleSetsQuantityType.BEST_OF)
            .build()
        val fixed = RuleBuilder()
            .withSetsQuantityType(RuleSetsQuantityType.FIXED_QUANTITY)
            .build()

        assertTrue(
            bestOf.matchesFilters(
                RuleFilters(setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF))
            )
        )
        assertFalse(
            fixed.matchesFilters(
                RuleFilters(setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF))
            )
        )
    }

    @Test
    fun `set decider and tiebreak decider filter the block`() {
        val rule = RuleBuilder()
            .withSetRules(
                SetRulesBuilder()
                    .withSetDecider(RuleSetDecider.TIEBREAK)
                    .withTiebreakDecider(RuleTiebreakDecider.GOLDEN_POINT)
                    .build()
            )
            .build()

        assertTrue(
            rule.matchesFilters(RuleFilters(setDeciders = setOf(RuleSetDecider.TIEBREAK)))
        )
        assertFalse(
            rule.matchesFilters(
                RuleFilters(setDeciders = setOf(RuleSetDecider.TWO_GAMES_DIFFERENCE))
            )
        )
        assertTrue(
            rule.matchesFilters(
                RuleFilters(tiebreakDeciders = setOf(RuleTiebreakDecider.GOLDEN_POINT))
            )
        )
        assertFalse(
            rule.matchesFilters(
                RuleFilters(
                    tiebreakDeciders = setOf(RuleTiebreakDecider.TWO_POINTS_DIFFERENCE)
                )
            )
        )
    }

    @Test
    fun `no deciding selection evaluates both blocks`() {
        val rule = RuleBuilder()
            .withSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
            )
            .withDecidingSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
            )
            .build()

        assertTrue(
            rule.matchesFilters(RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE)))
        )
    }

    @Test
    fun `same excludes rules with separate deciding rules`() {
        val sameRules = RuleBuilder().withDecidingSetRules(null).build()
        val differentRules = RuleBuilder()
            .withDecidingSetRules(SetRulesBuilder().build())
            .build()
        val filters = RuleFilters(decidingSetMode = setOf(DecidingSetMode.SAME))

        assertTrue(sameRules.matchesFilters(filters))
        assertFalse(differentRules.matchesFilters(filters))
    }

    @Test
    fun `same evaluates only the normal block`() {
        val rule = RuleBuilder()
            .withSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
            )
            .build()

        assertFalse(
            rule.matchesFilters(
                RuleFilters(
                    onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE),
                    decidingSetMode = setOf(DecidingSetMode.SAME),
                )
            )
        )
    }

    @Test
    fun `different includes both blocks`() {
        val rule = RuleBuilder()
            .withSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
            )
            .withDecidingSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
            )
            .build()
        val filters = RuleFilters(
            onGameDeuces = setOf(RuleOnGameDeuce.GOLDEN_POINT),
            decidingSetMode = setOf(DecidingSetMode.DIFFERENT),
        )

        assertTrue(rule.matchesFilters(filters))
    }

    @Test
    fun `different requires separate deciding rules`() {
        val rule = RuleBuilder().withDecidingSetRules(null).build()

        assertFalse(rule.matchesFilters(RuleFilters(decidingSetMode = setOf(DecidingSetMode.DIFFERENT))))
    }

    @Test
    fun `favourites only restricts to favourite rules`() {
        val favourite = RuleBuilder().withFavourite(true).build()
        val notFavourite = RuleBuilder().withFavourite(false).build()
        val filters = RuleFilters(onlyFavourites = true)

        assertTrue(favourite.matchesFilters(filters))
        assertFalse(notFavourite.matchesFilters(filters))
    }

    @Test
    fun `query and filters combine with AND`() {
        val matching = RuleBuilder()
            .withName("Advantage rule")
            .withSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
            )
            .build()
        val wrongName = RuleBuilder()
            .withName("Golden rule")
            .withSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.ADVANTAGE).build()
            )
            .build()
        val wrongFilter = RuleBuilder()
            .withName("Advantage rule")
            .withSetRules(
                SetRulesBuilder().withOnGameDeuce(RuleOnGameDeuce.GOLDEN_POINT).build()
            )
            .build()
        val filters = RuleFilters(onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE))

        assertTrue(matching.matchesQueryAndFilters("advantage", filters))
        assertFalse(wrongName.matchesQueryAndFilters("advantage", filters))
        assertFalse(wrongFilter.matchesQueryAndFilters("advantage", filters))
    }
}

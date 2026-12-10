package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BuildersTest {
    @Test
    fun `player builder keeps realistic defaults and applies overrides`() {
        val defaultPlayer = PlayerBuilder().build()
        assertEquals("Nina", defaultPlayer.firstName)
        assertEquals(PlayerGender.FEMALE, defaultPlayer.gender)
        assertNull(defaultPlayer.photo)

        val customPlayer = PlayerBuilder()
            .withFirstName("Ana")
            .withLastName("García")
            .withFavourite(true)
            .build()

        assertEquals("Ana", customPlayer.firstName)
        assertEquals("García", customPlayer.lastName)
        assertEquals(true, customPlayer.favourite)
    }

    @Test
    fun `rule builder composes a set rules block`() {
        val rule = RuleBuilder()
            .withName("Fast four")
            .withSetsQuantityType(RuleSetsQuantityType.FIXED_QUANTITY)
            .withSetsQuantity(4)
            .build()

        assertEquals("Fast four", rule.name)
        assertEquals(RuleSetsQuantityType.FIXED_QUANTITY, rule.setsQuantityType)
        assertEquals(4, rule.setsQuantity)
        assertEquals(6, rule.setRules.gamesPerSet)
        assertNull(rule.setRules.tiebreakStartsOn)
        assertNull(rule.decidingSetRules)
    }

    @Test
    fun `set rules builder applies the tiebreak start`() {
        val setRules = SetRulesBuilder()
            .withGamesPerSet(6)
            .withTiebreakStartsOn(8)
            .build()

        assertEquals(8, setRules.tiebreakStartsOn)
        assertNull(SetRulesBuilder().withTiebreakStartsOn(null).build().tiebreakStartsOn)
    }
}

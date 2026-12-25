package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.rule.RuleTimingRules
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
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
        assertEquals(true, rule.sideChangesEnabled)
        assertEquals(true, rule.timingRules.pointIntervalEnabled)
        assertEquals(25, rule.timingRules.pointIntervalSeconds)
        assertEquals(true, rule.timingRules.changeoverEnabled)
        assertEquals(90, rule.timingRules.changeoverSeconds)
        assertEquals(true, rule.timingRules.setBreakEnabled)
        assertEquals(120, rule.timingRules.setBreakSeconds)
    }

    @Test
    fun `rule builder applies side changes and timing rules`() {
        val timing = RuleTimingRules(
            pointIntervalEnabled = false,
            pointIntervalSeconds = 30,
            changeoverEnabled = false,
            changeoverSeconds = 60,
            setBreakEnabled = true,
            setBreakSeconds = 180,
        )
        val rule = RuleBuilder()
            .withSideChangesEnabled(false)
            .withTimingRules(timing)
            .build()

        assertEquals(false, rule.sideChangesEnabled)
        assertEquals(timing, rule.timingRules)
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

    @Test
    fun `match builder keeps realistic defaults and applies overrides`() {
        val defaultMatch = MatchBuilder().build()
        assertEquals(1, defaultMatch.uid)
        assertEquals(MatchStatus.COMPLETED, defaultMatch.status)
        assertEquals(MatchType.SINGLES, defaultMatch.matchType)
        assertEquals(TeamSide.TEAM_ONE, defaultMatch.winnerSide)
        assertNull(defaultMatch.surfaceId)
        assertNull(defaultMatch.ruleId)

        val customMatch = MatchBuilder()
            .withStatus(MatchStatus.IN_PROGRESS)
            .withMatchType(MatchType.DOUBLES)
            .withWinnerSide(null)
            .withSurfaceId(3)
            .withRuleId(4)
            .build()

        assertEquals(MatchStatus.IN_PROGRESS, customMatch.status)
        assertEquals(MatchType.DOUBLES, customMatch.matchType)
        assertNull(customMatch.winnerSide)
        assertEquals(3, customMatch.surfaceId)
        assertEquals(4, customMatch.ruleId)
    }

    @Test
    fun `match participant builder applies side, slot, and optional values`() {
        val defaultParticipant = MatchParticipantBuilder().build()
        assertEquals(TeamSide.TEAM_ONE, defaultParticipant.side)
        assertEquals(1, defaultParticipant.slot)
        assertEquals(1, defaultParticipant.playerUid)
        assertEquals("Nina Larsson", defaultParticipant.displayName)

        val guestParticipant = MatchParticipantBuilder()
            .withMatchUid(5)
            .withSide(TeamSide.TEAM_TWO)
            .withSlot(2)
            .withPlayerUid(null)
            .withDisplayName("Guest")
            .build()

        assertEquals(5, guestParticipant.matchUid)
        assertEquals(TeamSide.TEAM_TWO, guestParticipant.side)
        assertEquals(2, guestParticipant.slot)
        assertNull(guestParticipant.playerUid)
        assertEquals("Guest", guestParticipant.displayName)
    }

    @Test
    fun `match set builder applies scores and optional tiebreak points`() {
        val defaultSet = MatchSetBuilder().build()
        assertEquals(1, defaultSet.setNumber)
        assertEquals(6, defaultSet.teamOneGames)
        assertEquals(4, defaultSet.teamTwoGames)
        assertNull(defaultSet.teamOneTiebreakPoints)
        assertNull(defaultSet.teamTwoTiebreakPoints)

        val supertiebreak = MatchSetBuilder()
            .withMatchUid(2)
            .withSetNumber(3)
            .withTeamOneGames(null)
            .withTeamTwoGames(null)
            .withTeamOneTiebreakPoints(10)
            .withTeamTwoTiebreakPoints(7)
            .build()

        assertEquals(2, supertiebreak.matchUid)
        assertEquals(3, supertiebreak.setNumber)
        assertNull(supertiebreak.teamOneGames)
        assertNull(supertiebreak.teamTwoGames)
        assertEquals(10, supertiebreak.teamOneTiebreakPoints)
        assertEquals(7, supertiebreak.teamTwoTiebreakPoints)
    }

    @Test
    fun `match with details builder composes header, participants, and sets`() {
        val defaultDetails = MatchWithDetailsBuilder().build()
        assertEquals(1, defaultDetails.match.uid)
        assertEquals(2, defaultDetails.participants.size)
        assertEquals(1, defaultDetails.sets.size)

        val participants = listOf(
            MatchParticipantBuilder().withSide(TeamSide.TEAM_ONE).build()
        )
        val sets = listOf(
            MatchSetBuilder().withSetNumber(1).build(),
            MatchSetBuilder().withSetNumber(2).build(),
        )
        val customDetails = MatchWithDetailsBuilder()
            .withMatch(MatchBuilder().withUid(7).build())
            .withParticipants(participants)
            .withSets(sets)
            .build()

        assertEquals(7, customDetails.match.uid)
        assertEquals(participants, customDetails.participants)
        assertEquals(sets, customDetails.sets)
    }

    @Test
    fun `surface builder keeps realistic defaults and applies overrides`() {
        val defaultSurface = SurfaceBuilder().build()
        assertEquals(1, defaultSurface.uid)
        assertEquals("Cemento", defaultSurface.name)

        val customSurface = SurfaceBuilder()
            .withUid(4)
            .withName("Synthetic")
            .build()

        assertEquals(4, customSurface.uid)
        assertEquals("Synthetic", customSurface.name)
    }
}

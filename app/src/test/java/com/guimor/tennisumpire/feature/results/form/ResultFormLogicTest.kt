package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultFormLogicTest {
    private val nina = PlayerBuilder().withUid(1).withFirstName("Nina").withLastName("Larsson").build()
    private val ana = PlayerBuilder().withUid(2).withFirstName("Ana").withLastName("Ruiz").build()
    private val ned = PlayerBuilder().withUid(3).withFirstName("Ned").withLastName("Kelly").build()
    private val guillermo = PlayerBuilder().withUid(4).withFirstName("Guillermo").withLastName("Mora").build()

    @Test
    fun `singles maps two slots to one player per team`() {
        val state = EditOrNewResultUiState(matchType = MatchType.SINGLES)

        assertEquals(
            listOf(ResultPlayerSlot.PLAYER_1, ResultPlayerSlot.PLAYER_2),
            activeResultSlots(state.matchType),
        )
        assertEquals(
            ResultSlotPlacement(TeamSide.TEAM_ONE, 1),
            resultSlotPlacement(ResultPlayerSlot.PLAYER_1, MatchType.SINGLES),
        )
        assertEquals(
            ResultSlotPlacement(TeamSide.TEAM_TWO, 1),
            resultSlotPlacement(ResultPlayerSlot.PLAYER_2, MatchType.SINGLES),
        )
        assertNull(resultSlotPlacement(ResultPlayerSlot.PLAYER_3, MatchType.SINGLES))
        assertNull(resultSlotPlacement(ResultPlayerSlot.PLAYER_4, MatchType.SINGLES))
    }

    @Test
    fun `doubles splits four slots into two teams of two`() {
        assertEquals(
            ResultSlotPlacement(TeamSide.TEAM_ONE, 1),
            resultSlotPlacement(ResultPlayerSlot.PLAYER_1, MatchType.DOUBLES),
        )
        assertEquals(
            ResultSlotPlacement(TeamSide.TEAM_ONE, 2),
            resultSlotPlacement(ResultPlayerSlot.PLAYER_2, MatchType.DOUBLES),
        )
        assertEquals(
            ResultSlotPlacement(TeamSide.TEAM_TWO, 1),
            resultSlotPlacement(ResultPlayerSlot.PLAYER_3, MatchType.DOUBLES),
        )
        assertEquals(
            ResultSlotPlacement(TeamSide.TEAM_TWO, 2),
            resultSlotPlacement(ResultPlayerSlot.PLAYER_4, MatchType.DOUBLES),
        )
    }

    @Test
    fun `singles groups the two player fields without team headings`() {
        val groups = resultPlayerGroups(MatchType.SINGLES)

        assertEquals(1, groups.size)
        assertTrue(groups.all { group -> group.teamSide == null })
        assertEquals(
            listOf(ResultPlayerSlot.PLAYER_1, ResultPlayerSlot.PLAYER_2),
            groups.single().slots,
        )
    }

    @Test
    fun `doubles groups the player fields under team one and team two`() {
        val groups = resultPlayerGroups(MatchType.DOUBLES)

        assertEquals(
            listOf(TeamSide.TEAM_ONE, TeamSide.TEAM_TWO),
            groups.map { group -> group.teamSide },
        )
        assertEquals(
            listOf(ResultPlayerSlot.PLAYER_1, ResultPlayerSlot.PLAYER_2),
            groups[0].slots,
        )
        assertEquals(
            listOf(ResultPlayerSlot.PLAYER_3, ResultPlayerSlot.PLAYER_4),
            groups[1].slots,
        )
    }

    @Test
    fun `manual winner is required only when no rule is selected`() {
        assertTrue(EditOrNewResultUiState(ruleId = null).isManualWinnerRequired())
        assertFalse(EditOrNewResultUiState(ruleId = 1).isManualWinnerRequired())
    }

    @Test
    fun `participant slots map back to form slots`() {
        assertEquals(
            ResultPlayerSlot.PLAYER_2,
            resultSlotFor(TeamSide.TEAM_TWO, 1, MatchType.SINGLES),
        )
        assertEquals(
            ResultPlayerSlot.PLAYER_3,
            resultSlotFor(TeamSide.TEAM_TWO, 1, MatchType.DOUBLES),
        )
        assertNull(resultSlotFor(TeamSide.TEAM_ONE, 2, MatchType.SINGLES))
    }

    @Test
    fun `switching from doubles to singles clears slots three and four`() {
        val state = EditOrNewResultUiState(matchType = MatchType.DOUBLES)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_2, ana)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_3, ned)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_4, guillermo)
            .withMatchType(MatchType.SINGLES)

        assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
        assertEquals(2, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_2))
        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_3).isSelected)
        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_4).isSelected)
        assertNull(state.selectedPlayerUid(ResultPlayerSlot.PLAYER_3))
        assertNull(state.selectedPlayerUid(ResultPlayerSlot.PLAYER_4))
    }

    @Test
    fun `selecting a player stores uid and full name`() {
        val state = EditOrNewResultUiState()
            .withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)

        val selection = state.playerSlots.getValue(ResultPlayerSlot.PLAYER_1)
        assertTrue(selection.isSelected)
        assertEquals(1, selection.playerUid)
        assertEquals("Nina Larsson", selection.displayName)
    }

    @Test
    fun `the same player cannot be selected in two slots`() {
        val state = EditOrNewResultUiState()
            .withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_2, nina)

        assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
        assertNull(state.selectedPlayerUid(ResultPlayerSlot.PLAYER_2))
        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_2).isSelected)
    }

    @Test
    fun `clearing a slot resets the player search`() {
        val state = EditOrNewResultUiState()
            .withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)
            .copy(playerSearchQuery = "nina")
            .withPlayerSelected(ResultPlayerSlot.PLAYER_1, null)

        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_1).isSelected)
        assertNull(state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
        assertEquals("", state.playerSearchQuery)
    }

    @Test
    fun `selected player name is only exposed for a selected slot`() {
        val state = EditOrNewResultUiState()
            .withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)

        assertEquals("Nina Larsson", state.selectedPlayerName(ResultPlayerSlot.PLAYER_1))
        assertNull(state.selectedPlayerName(ResultPlayerSlot.PLAYER_2))
    }

    @Test
    fun `inactive singles slots cannot be selected`() {
        val state = EditOrNewResultUiState(matchType = MatchType.SINGLES)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_3, ned)

        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_3).isSelected)
    }

    @Test
    fun `excluded ids contain the players selected in other slots`() {
        val state = EditOrNewResultUiState(matchType = MatchType.DOUBLES)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_2, ana)

        assertEquals(
            setOf(2),
            state.excludedPlayerIds(forSlot = ResultPlayerSlot.PLAYER_1),
        )
        assertEquals(
            setOf(1, 2),
            state.excludedPlayerIds(forSlot = ResultPlayerSlot.PLAYER_3),
        )
    }

    @Test
    fun `rule search filters active rules locally and ignores case and accents`() {
        val first = RuleBuilder().withUid(1).withName("First to three").build()
        val second = RuleBuilder().withUid(2).withName("Regla rápida").build()
        val rules = listOf(first, second)

        assertEquals(rules, filterRulesByQuery(rules, ""))
        assertEquals(listOf(first), filterRulesByQuery(rules, "THREE"))
        assertEquals(listOf(second), filterRulesByQuery(rules, "rapida"))
    }
}

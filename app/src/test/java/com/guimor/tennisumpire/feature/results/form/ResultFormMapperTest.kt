package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.data.local.match.MatchParticipant
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ResultFormMapperTest {
    private val nina = PlayerBuilder().withUid(1).withFirstName("Nina").withLastName("Larsson").build()
    private val ana = PlayerBuilder().withUid(2).withFirstName("Ana").withLastName("Ruiz").build()
    private val playedOn = LocalDate.of(2026, 6, 14)

    @Test
    fun `creation defaults to singles today and no optional selections`() {
        val state = EditOrNewResultUiState()

        assertEquals(MatchType.SINGLES, state.matchType)
        assertEquals(LocalDate.now(), state.playedOn.value)
        assertNull(state.surface)
        assertNull(state.durationMinutes)
        assertNull(state.ruleId)
        assertNull(state.winnerSide.value)
        assertTrue(state.playerSlots.values.none { it.isSelected })
    }

    @Test
    fun `singles participants include unselected slots with null values`() {
        val state = EditOrNewResultUiState(
            matchType = MatchType.SINGLES,
            playedOn = FormFieldDataType(value = playedOn),
            winnerSide = FormFieldDataType(value = TeamSide.TEAM_ONE),
        ).withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)

        val participants = ResultFormMapper.toParticipants(matchUid = 4, uiState = state)

        assertEquals(
            listOf(
                MatchParticipant(
                    matchUid = 4,
                    side = TeamSide.TEAM_ONE,
                    slot = 1,
                    playerUid = 1,
                    displayName = "Nina Larsson",
                ),
                MatchParticipant(
                    matchUid = 4,
                    side = TeamSide.TEAM_TWO,
                    slot = 1,
                    playerUid = null,
                    displayName = null,
                ),
            ),
            participants,
        )
    }

    @Test
    fun `doubles participants map both players of each team`() {
        val state = EditOrNewResultUiState(
            matchType = MatchType.DOUBLES,
            playedOn = FormFieldDataType(value = playedOn),
            winnerSide = FormFieldDataType(value = TeamSide.TEAM_TWO),
        ).withPlayerSelected(ResultPlayerSlot.PLAYER_1, nina)
            .withPlayerSelected(ResultPlayerSlot.PLAYER_2, ana)

        val participants = ResultFormMapper.toParticipants(matchUid = 7, uiState = state)

        assertEquals(
            listOf(
                Triple(TeamSide.TEAM_ONE, 1, 1),
                Triple(TeamSide.TEAM_ONE, 2, 2),
                Triple(TeamSide.TEAM_TWO, 1, null),
                Triple(TeamSide.TEAM_TWO, 2, null),
            ),
            participants.map { Triple(it.side, it.slot, it.playerUid) },
        )
    }

    @Test
    fun `mapper creates a completed no-rule match with optional fields and no sets`() {
        val state = EditOrNewResultUiState(
            matchType = MatchType.SINGLES,
            playedOn = FormFieldDataType(value = playedOn),
            winnerSide = FormFieldDataType(value = TeamSide.TEAM_TWO),
            surface = Surface.CLAY,
            durationMinutes = 135,
        ).withPlayerSelected(ResultPlayerSlot.PLAYER_2, ana)

        val matchWithDetails = ResultFormMapper.toMatchWithDetails(
            matchUid = 0,
            uiState = state,
        )

        assertEquals(0, matchWithDetails.match.uid)
        assertEquals(MatchStatus.COMPLETED, matchWithDetails.match.status)
        assertEquals(MatchType.SINGLES, matchWithDetails.match.matchType)
        assertEquals(playedOn, matchWithDetails.match.playedOn)
        assertEquals(TeamSide.TEAM_TWO, matchWithDetails.match.winnerSide)
        assertEquals(Surface.CLAY, matchWithDetails.match.surface)
        assertEquals(135, matchWithDetails.match.durationMinutes)
        assertNull(matchWithDetails.match.ruleId)
        assertTrue(matchWithDetails.sets.isEmpty())
        assertEquals(2, matchWithDetails.participants.size)
        assertEquals(2, matchWithDetails.participants.last().playerUid)
        assertEquals("Ana Ruiz", matchWithDetails.participants.last().displayName)
    }

    @Test
    fun `state from match loads editable fields and participants`() {
        val match = MatchBuilder()
            .withUid(9)
            .withStatus(MatchStatus.COMPLETED)
            .withMatchType(MatchType.DOUBLES)
            .withPlayedOn(playedOn)
            .withWinnerSide(TeamSide.TEAM_ONE)
            .withSurface(Surface.GRASS)
            .withDurationMinutes(90)
            .withRuleId(null)
            .build()
        val matchWithDetails = MatchWithDetailsBuilder()
            .withMatch(match)
            .withParticipants(
                listOf(
                    MatchParticipantBuilder()
                        .withMatchUid(9)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(1)
                        .withPlayerUid(1)
                        .withDisplayName("Nina Larsson")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(9)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(2)
                        .withPlayerUid(2)
                        .withDisplayName("Ana Ruiz")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(9)
                        .withSide(TeamSide.TEAM_TWO)
                        .withSlot(1)
                        .withPlayerUid(null)
                        .withDisplayName(null)
                        .build(),
                )
            )
            .build()

        val state = ResultFormMapper.stateFromMatch(matchWithDetails)

        assertTrue(state.isEditing)
        assertEquals(MatchType.DOUBLES, state.matchType)
        assertEquals(playedOn, state.playedOn.value)
        assertEquals(TeamSide.TEAM_ONE, state.winnerSide.value)
        assertEquals(Surface.GRASS, state.surface)
        assertEquals(90, state.durationMinutes)
        assertNull(state.ruleId)
        assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
        assertEquals("Nina Larsson", state.playerSlots.getValue(ResultPlayerSlot.PLAYER_1).displayName)
        assertEquals(2, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_2))
        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_3).isSelected)
        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_4).isSelected)
    }
}

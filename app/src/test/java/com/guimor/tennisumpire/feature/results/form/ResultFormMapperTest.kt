package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.data.local.match.MatchParticipant
import com.guimor.tennisumpire.data.local.match.MatchSet
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchParticipantBuilder
import com.guimor.tennisumpire.testing.builders.MatchSetBuilder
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
    fun `creation defaults to singles today and no optional selections or sets`() {
        val state = EditOrNewResultUiState()

        assertEquals(MatchType.SINGLES, state.matchType)
        assertEquals(LocalDate.now(), state.playedOn.value)
        assertNull(state.surface)
        assertNull(state.durationMinutes)
        assertNull(state.ruleId)
        assertTrue(state.sets.isEmpty())
        assertNull(state.scoreError)
        assertTrue(state.playerSlots.values.none { it.isSelected })
    }

    @Test
    fun `singles participants include unselected slots with null values`() {
        val state = EditOrNewResultUiState(
            matchType = MatchType.SINGLES,
            playedOn = FormFieldDataType(value = playedOn),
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
    fun `mapper stores games and tiebreak sets with derived winner and no rule`() {
        val state = EditOrNewResultUiState(
            matchType = MatchType.SINGLES,
            playedOn = FormFieldDataType(value = playedOn),
            surface = Surface.CLAY,
            durationMinutes = 135,
            sets = listOf(
                ResultSetEntry(type = ResultSetType.GAMES, teamOne = "6", teamTwo = "4"),
                ResultSetEntry(type = ResultSetType.TIEBREAK, teamOne = "10", teamTwo = "8"),
            ),
        ).withPlayerSelected(ResultPlayerSlot.PLAYER_2, ana)

        val matchWithDetails = ResultFormMapper.toMatchWithDetails(
            matchUid = 0,
            uiState = state,
        )

        assertEquals(0, matchWithDetails.match.uid)
        assertEquals(MatchStatus.COMPLETED, matchWithDetails.match.status)
        assertEquals(MatchType.SINGLES, matchWithDetails.match.matchType)
        assertEquals(playedOn, matchWithDetails.match.playedOn)
        assertEquals(TeamSide.TEAM_ONE, matchWithDetails.match.winnerSide)
        assertEquals(Surface.CLAY, matchWithDetails.match.surface)
        assertEquals(135, matchWithDetails.match.durationMinutes)
        assertNull(matchWithDetails.match.ruleId)
        assertEquals(
            listOf(
                MatchSet(
                    matchUid = 0,
                    setNumber = 1,
                    teamOneGames = 6,
                    teamTwoGames = 4,
                    teamOneTiebreakPoints = null,
                    teamTwoTiebreakPoints = null,
                ),
                MatchSet(
                    matchUid = 0,
                    setNumber = 2,
                    teamOneGames = null,
                    teamTwoGames = null,
                    teamOneTiebreakPoints = 10,
                    teamTwoTiebreakPoints = 8,
                ),
            ),
            matchWithDetails.sets,
        )
        assertEquals(2, matchWithDetails.participants.size)
        assertEquals(2, matchWithDetails.participants.last().playerUid)
        assertEquals("Ana Ruiz", matchWithDetails.participants.last().displayName)
    }

    @Test
    fun `mapper stores a draw with no winner and a normal set keeps no tiebreak points`() {
        val state = EditOrNewResultUiState(
            playedOn = FormFieldDataType(value = playedOn),
            sets = listOf(
                ResultSetEntry(type = ResultSetType.GAMES, teamOne = "7", teamTwo = "6"),
                ResultSetEntry(type = ResultSetType.GAMES, teamOne = "4", teamTwo = "6"),
            ),
        )

        val matchWithDetails = ResultFormMapper.toMatchWithDetails(
            matchUid = 0,
            uiState = state,
        )

        assertEquals(MatchStatus.COMPLETED, matchWithDetails.match.status)
        assertNull(matchWithDetails.match.winnerSide)
        val firstSet = matchWithDetails.sets.first()
        assertEquals(7, firstSet.teamOneGames)
        assertEquals(6, firstSet.teamTwoGames)
        assertNull(firstSet.teamOneTiebreakPoints)
        assertNull(firstSet.teamTwoTiebreakPoints)
    }

    @Test
    fun `mapper preserves hidden tiebreak points only when game scores are unchanged`() {
        val preserved = PreservedTiebreakPoints(
            teamOneGames = 7,
            teamTwoGames = 6,
            teamOneTiebreakPoints = 7,
            teamTwoTiebreakPoints = 5,
        )
        val unchanged = ResultFormMapper.toMatchWithDetails(
            matchUid = 3,
            uiState = EditOrNewResultUiState(
                playedOn = FormFieldDataType(value = playedOn),
                sets = listOf(
                    ResultSetEntry(
                        type = ResultSetType.GAMES,
                        teamOne = "7",
                        teamTwo = "6",
                        preservedTiebreakPoints = preserved,
                    )
                ),
            ),
        ).sets.single()
        assertEquals(7, unchanged.teamOneGames)
        assertEquals(6, unchanged.teamTwoGames)
        assertEquals(7, unchanged.teamOneTiebreakPoints)
        assertEquals(5, unchanged.teamTwoTiebreakPoints)

        val edited = ResultFormMapper.toMatchWithDetails(
            matchUid = 3,
            uiState = EditOrNewResultUiState(
                playedOn = FormFieldDataType(value = playedOn),
                sets = listOf(
                    ResultSetEntry(
                        type = ResultSetType.GAMES,
                        teamOne = "7",
                        teamTwo = "5",
                        preservedTiebreakPoints = preserved,
                    )
                ),
            ),
        ).sets.single()
        assertEquals(7, edited.teamOneGames)
        assertEquals(5, edited.teamTwoGames)
        assertNull(edited.teamOneTiebreakPoints)
        assertNull(edited.teamTwoTiebreakPoints)
    }

    @Test
    fun `state from match loads fields participants sets and stored rule`() {
        val match = MatchBuilder()
            .withUid(9)
            .withStatus(MatchStatus.COMPLETED)
            .withMatchType(MatchType.DOUBLES)
            .withPlayedOn(playedOn)
            .withWinnerSide(TeamSide.TEAM_ONE)
            .withSurface(Surface.GRASS)
            .withDurationMinutes(90)
            .withRuleId(4)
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
                        .withDisplayName("Guillermo Mora")
                        .build(),
                    MatchParticipantBuilder()
                        .withMatchUid(9)
                        .withSide(TeamSide.TEAM_ONE)
                        .withSlot(2)
                        .withPlayerUid(2)
                        .withDisplayName("Marcos Hernández")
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
            .withSets(
                listOf(
                    MatchSetBuilder()
                        .withMatchUid(9)
                        .withSetNumber(2)
                        .withTeamOneGames(null)
                        .withTeamTwoGames(null)
                        .withTeamOneTiebreakPoints(10)
                        .withTeamTwoTiebreakPoints(8)
                        .build(),
                    MatchSetBuilder()
                        .withMatchUid(9)
                        .withSetNumber(1)
                        .withTeamOneGames(7)
                        .withTeamTwoGames(6)
                        .withTeamOneTiebreakPoints(7)
                        .withTeamTwoTiebreakPoints(5)
                        .build(),
                )
            )
            .build()

        val state = ResultFormMapper.stateFromMatch(matchWithDetails)

        assertTrue(state.isEditing)
        assertEquals(MatchType.DOUBLES, state.matchType)
        assertEquals(playedOn, state.playedOn.value)
        assertEquals(Surface.GRASS, state.surface)
        assertEquals(90, state.durationMinutes)
        assertEquals(4, state.ruleId)
        assertEquals(
            listOf(
                ResultSetEntry(
                    type = ResultSetType.GAMES,
                    teamOne = "7",
                    teamTwo = "6",
                    preservedTiebreakPoints = PreservedTiebreakPoints(
                        teamOneGames = 7,
                        teamTwoGames = 6,
                        teamOneTiebreakPoints = 7,
                        teamTwoTiebreakPoints = 5,
                    ),
                ),
                ResultSetEntry(
                    type = ResultSetType.TIEBREAK,
                    teamOne = "10",
                    teamTwo = "8",
                ),
            ),
            state.sets,
        )
        assertEquals(1, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_1))
        assertEquals("Guillermo Mora", state.playerSlots.getValue(ResultPlayerSlot.PLAYER_1).displayName)
        assertEquals(2, state.selectedPlayerUid(ResultPlayerSlot.PLAYER_2))
        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_3).isSelected)
        assertFalse(state.playerSlots.getValue(ResultPlayerSlot.PLAYER_4).isSelected)
        val slotLabels = ResultPlayerSlot.entries.associateWith { slot -> "Player ${slot.labelNumber}" }
        assertEquals(
            "G. Mora / M. Hernández",
            state.scoreTeamLabel(TeamSide.TEAM_ONE, slotLabels),
        )
        assertEquals(
            "Player 3 / Player 4",
            state.scoreTeamLabel(TeamSide.TEAM_TWO, slotLabels),
        )
    }

    @Test
    fun `edit round trip preserves sets rule reference and derived winner`() {
        val match = MatchBuilder()
            .withUid(5)
            .withWinnerSide(TeamSide.TEAM_TWO)
            .withRuleId(2)
            .build()
        val matchWithDetails = MatchWithDetailsBuilder()
            .withMatch(match)
            .withSets(
                listOf(
                    MatchSetBuilder()
                        .withMatchUid(5)
                        .withSetNumber(1)
                        .withTeamOneGames(4)
                        .withTeamTwoGames(6)
                        .build(),
                    MatchSetBuilder()
                        .withMatchUid(5)
                        .withSetNumber(2)
                        .withTeamOneGames(3)
                        .withTeamTwoGames(6)
                        .build(),
                )
            )
            .build()

        val state = ResultFormMapper.stateFromMatch(matchWithDetails)
        val mapped = ResultFormMapper.toMatchWithDetails(
            matchUid = match.uid,
            uiState = state,
        )

        assertEquals(2, mapped.match.ruleId)
        assertEquals(TeamSide.TEAM_TWO, mapped.match.winnerSide)
        assertEquals(MatchStatus.COMPLETED, mapped.match.status)
        assertEquals(matchWithDetails.sets, mapped.sets)
    }
}

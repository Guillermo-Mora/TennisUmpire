package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultScoreLogicTest {
    private val slotLabels = mapOf(
        ResultPlayerSlot.PLAYER_1 to "Player 1",
        ResultPlayerSlot.PLAYER_2 to "Player 2",
        ResultPlayerSlot.PLAYER_3 to "Player 3",
        ResultPlayerSlot.PLAYER_4 to "Player 4",
    )

    @Test
    fun `sanitizing keeps only digits and caps at two characters`() {
        assertEquals("64", sanitizeScoreInput("6a4"))
        assertEquals("12", sanitizeScoreInput("123"))
        assertEquals("0", sanitizeScoreInput(" 0 "))
        assertEquals("", sanitizeScoreInput("abc"))
    }

    @Test
    fun `empty input is not a parsed score`() {
        assertNull(parseScore(""))
        assertNull(parseScore("a"))
        assertEquals(0, parseScore("0"))
        assertEquals(10, parseScore("10"))
    }

    @Test
    fun `adding sets appends the chosen type and stops at nine`() {
        val games = addResultSet(emptyList(), ResultSetType.GAMES)
        assertEquals(listOf(ResultSetEntry(type = ResultSetType.GAMES)), games)

        val tiebreak = addResultSet(games, ResultSetType.TIEBREAK)
        assertEquals(
            listOf(ResultSetType.GAMES, ResultSetType.TIEBREAK),
            tiebreak.map { entry -> entry.type },
        )

        val nineSets = List(MAX_RESULT_SETS) { index ->
            ResultSetEntry(
                type = if (index % 2 == 0) ResultSetType.GAMES else ResultSetType.TIEBREAK,
            )
        }
        val capped = addResultSet(nineSets, ResultSetType.GAMES)
        assertEquals(MAX_RESULT_SETS, capped.size)
        assertEquals(nineSets, capped)
    }

    @Test
    fun `removing only the last set can restore the empty state`() {
        val sets = listOf(
            ResultSetEntry(type = ResultSetType.GAMES, teamOne = "6", teamTwo = "4"),
            ResultSetEntry(type = ResultSetType.TIEBREAK, teamOne = "10", teamTwo = "8"),
        )

        assertEquals(listOf(sets.first()), removeLastResultSet(sets))
        assertEquals(emptyList<ResultSetEntry>(), removeLastResultSet(listOf(sets.first())))
        assertEquals(emptyList<ResultSetEntry>(), removeLastResultSet(emptyList()))
    }

    @Test
    fun `set winner is the higher score and equal scores have no winner`() {
        assertEquals(
            TeamSide.TEAM_ONE,
            ResultSetEntry(teamOne = "6", teamTwo = "4").setWinner(),
        )
        assertEquals(
            TeamSide.TEAM_TWO,
            ResultSetEntry(type = ResultSetType.TIEBREAK, teamOne = "8", teamTwo = "10").setWinner(),
        )
        assertNull(ResultSetEntry(teamOne = "6", teamTwo = "6").setWinner())
        assertNull(ResultSetEntry(teamOne = "6", teamTwo = "").setWinner())
        assertNull(ResultSetEntry(teamOne = "", teamTwo = "4").setWinner())
    }

    @Test
    fun `equal set wins draw the match and a drawn set awards no win`() {
        val draw = resultMatchOutcome(
            listOf(
                ResultSetEntry(teamOne = "6", teamTwo = "4"),
                ResultSetEntry(teamOne = "3", teamTwo = "6"),
            )
        )
        assertEquals(MatchOutcome.Draw, draw)

        val teamOneWins = resultMatchOutcome(
            listOf(
                ResultSetEntry(teamOne = "6", teamTwo = "4"),
                ResultSetEntry(teamOne = "6", teamTwo = "6"),
            )
        )
        assertEquals(MatchOutcome.Winner(TeamSide.TEAM_ONE), teamOneWins)
    }

    @Test
    fun `tiebreak set counts as one set win`() {
        val outcome = resultMatchOutcome(
            listOf(
                ResultSetEntry(type = ResultSetType.GAMES, teamOne = "4", teamTwo = "6"),
                ResultSetEntry(type = ResultSetType.TIEBREAK, teamOne = "10", teamTwo = "8"),
            )
        )

        assertEquals(MatchOutcome.Draw, outcome)

        val tiebreakWinner = resultMatchOutcome(
            listOf(
                ResultSetEntry(type = ResultSetType.TIEBREAK, teamOne = "8", teamTwo = "10"),
            )
        )
        assertEquals(MatchOutcome.Winner(TeamSide.TEAM_TWO), tiebreakWinner)
    }

    @Test
    fun `incomplete sets hide the match winner and empty sets are pending`() {
        assertEquals(MatchOutcome.Pending, resultMatchOutcome(emptyList()))
        assertEquals(
            MatchOutcome.Pending,
            resultMatchOutcome(
                listOf(
                    ResultSetEntry(teamOne = "6", teamTwo = "4"),
                    ResultSetEntry(teamOne = "6", teamTwo = ""),
                )
            ),
        )
    }

    @Test
    fun `changing a score clears hidden tiebreak points and the score error`() {
        val preserved = PreservedTiebreakPoints(
            teamOneGames = 7,
            teamTwoGames = 6,
            teamOneTiebreakPoints = 7,
            teamTwoTiebreakPoints = 5,
        )
        val state = EditOrNewResultUiState(
            sets = listOf(
                ResultSetEntry(
                    type = ResultSetType.GAMES,
                    teamOne = "7",
                    teamTwo = "6",
                    preservedTiebreakPoints = preserved,
                )
            ),
            scoreError = com.guimor.tennisumpire.domain.uimessage.UiText(1),
        )

        val sanitized = state.withScoreChanged(0, TeamSide.TEAM_ONE, "7a")
        assertEquals("7", sanitized.sets.single().teamOne)
        assertEquals(preserved, sanitized.sets.single().preservedTiebreakPoints)
        assertNull(sanitized.scoreError)

        val edited = state.withScoreChanged(0, TeamSide.TEAM_TWO, "5")
        assertEquals("5", edited.sets.single().teamTwo)
        assertNull(edited.sets.single().preservedTiebreakPoints)
    }

    @Test
    fun `short player label keeps initial and remaining tokens`() {
        assertEquals("G. Mora", shortPlayerName("Guillermo Mora"))
        assertEquals("M. Hernández", shortPlayerName("Marcos Hernández"))
        assertEquals("G. de la Mora", shortPlayerName("Guillermo de la Mora"))
        assertEquals("Mora", shortPlayerName("Mora"))
    }

    @Test
    fun `team labels shorten singles and doubles and keep slot fallbacks`() {
        val singles = EditOrNewResultUiState(matchType = MatchType.SINGLES)
            .withPlayerSelected(
                ResultPlayerSlot.PLAYER_1,
                com.guimor.tennisumpire.testing.builders.PlayerBuilder()
                    .withUid(1)
                    .withFirstName("Guillermo")
                    .withLastName("Mora")
                    .build(),
            )

        assertEquals(
            "G. Mora",
            singles.scoreTeamLabel(TeamSide.TEAM_ONE, slotLabels),
        )
        assertEquals(
            "Player 2",
            singles.scoreTeamLabel(TeamSide.TEAM_TWO, slotLabels),
        )

        val doubles = EditOrNewResultUiState(matchType = MatchType.DOUBLES)
            .withPlayerSelected(
                ResultPlayerSlot.PLAYER_1,
                com.guimor.tennisumpire.testing.builders.PlayerBuilder()
                    .withUid(1)
                    .withFirstName("Guillermo")
                    .withLastName("Mora")
                    .build(),
            )
            .withPlayerSelected(
                ResultPlayerSlot.PLAYER_2,
                com.guimor.tennisumpire.testing.builders.PlayerBuilder()
                    .withUid(2)
                    .withFirstName("Marcos")
                    .withLastName("Hernández")
                    .build(),
            )

        assertEquals(
            "G. Mora / M. Hernández",
            doubles.scoreTeamLabel(TeamSide.TEAM_ONE, slotLabels),
        )
        assertEquals(
            "Player 3 / Player 4",
            doubles.scoreTeamLabel(TeamSide.TEAM_TWO, slotLabels),
        )
    }

    @Test
    fun `state helpers add remove and reject adding past nine sets`() {
        val state = EditOrNewResultUiState()
        val withGames = state.withSetAdded(ResultSetType.GAMES)
        val withTiebreak = withGames.withSetAdded(ResultSetType.TIEBREAK)

        assertEquals(
            listOf(ResultSetType.GAMES, ResultSetType.TIEBREAK),
            withTiebreak.sets.map { entry -> entry.type },
        )
        assertTrue(withTiebreak.withLastSetRemoved().sets.size == 1)
        assertEquals(emptyList<ResultSetEntry>(), withGames.withLastSetRemoved().sets)

        val full = state.copy(
            sets = List(MAX_RESULT_SETS) { ResultSetEntry(type = ResultSetType.GAMES) }
        )
        assertFalse(canAddResultSet(full.sets))
        assertEquals(MAX_RESULT_SETS, full.withSetAdded(ResultSetType.GAMES).sets.size)
    }
}

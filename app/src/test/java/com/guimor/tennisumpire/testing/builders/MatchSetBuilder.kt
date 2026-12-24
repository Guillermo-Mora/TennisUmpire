package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.match.MatchSet

/**
 * Configurable test match set with realistic defaults.
 */
class MatchSetBuilder {
    private var matchUid: Int = 1
    private var setNumber: Int = 1
    private var teamOneGames: Int? = 6
    private var teamTwoGames: Int? = 4
    private var teamOneTiebreakPoints: Int? = null
    private var teamTwoTiebreakPoints: Int? = null

    fun withMatchUid(value: Int) = apply { matchUid = value }
    fun withSetNumber(value: Int) = apply { setNumber = value }
    fun withTeamOneGames(value: Int?) = apply { teamOneGames = value }
    fun withTeamTwoGames(value: Int?) = apply { teamTwoGames = value }
    fun withTeamOneTiebreakPoints(value: Int?) = apply { teamOneTiebreakPoints = value }
    fun withTeamTwoTiebreakPoints(value: Int?) = apply { teamTwoTiebreakPoints = value }

    fun build(): MatchSet = MatchSet(
        matchUid = matchUid,
        setNumber = setNumber,
        teamOneGames = teamOneGames,
        teamTwoGames = teamTwoGames,
        teamOneTiebreakPoints = teamOneTiebreakPoints,
        teamTwoTiebreakPoints = teamTwoTiebreakPoints,
    )
}

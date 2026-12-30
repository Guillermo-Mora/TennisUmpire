package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.match.Match
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import java.time.LocalDate

/**
 * Configurable test match with realistic defaults.
 */
class MatchBuilder {
    private var uid: Int = 1
    private var status: MatchStatus = MatchStatus.COMPLETED
    private var matchType: MatchType = MatchType.SINGLES
    private var playedOn: LocalDate = LocalDate.of(2026, 6, 14)
    private var winnerSide: TeamSide? = TeamSide.TEAM_ONE
    private var surface: Surface? = null
    private var durationMinutes: Int? = null
    private var ruleId: Int? = null
    private var isDeleted: Boolean = false

    fun withUid(value: Int) = apply { uid = value }
    fun withStatus(value: MatchStatus) = apply { status = value }
    fun withMatchType(value: MatchType) = apply { matchType = value }
    fun withPlayedOn(value: LocalDate) = apply { playedOn = value }
    fun withWinnerSide(value: TeamSide?) = apply { winnerSide = value }
    fun withSurface(value: Surface?) = apply { surface = value }
    fun withDurationMinutes(value: Int?) = apply { durationMinutes = value }
    fun withRuleId(value: Int?) = apply { ruleId = value }
    fun withIsDeleted(value: Boolean) = apply { isDeleted = value }

    fun build(): Match = Match(
        uid = uid,
        status = status,
        matchType = matchType,
        playedOn = playedOn,
        winnerSide = winnerSide,
        surface = surface,
        durationMinutes = durationMinutes,
        ruleId = ruleId,
        isDeleted = isDeleted,
    )
}

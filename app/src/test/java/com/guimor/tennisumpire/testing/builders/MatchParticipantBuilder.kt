package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.match.MatchParticipant
import com.guimor.tennisumpire.domain.model.match.TeamSide

/**
 * Configurable test match participant with realistic defaults.
 */
class MatchParticipantBuilder {
    private var matchUid: Int = 1
    private var side: TeamSide = TeamSide.TEAM_ONE
    private var slot: Int = 1
    private var playerUid: Int? = 1
    private var displayName: String? = "Nina Larsson"

    fun withMatchUid(value: Int) = apply { matchUid = value }
    fun withSide(value: TeamSide) = apply { side = value }
    fun withSlot(value: Int) = apply { slot = value }
    fun withPlayerUid(value: Int?) = apply { playerUid = value }
    fun withDisplayName(value: String?) = apply { displayName = value }

    fun build(): MatchParticipant = MatchParticipant(
        matchUid = matchUid,
        side = side,
        slot = slot,
        playerUid = playerUid,
        displayName = displayName,
    )
}

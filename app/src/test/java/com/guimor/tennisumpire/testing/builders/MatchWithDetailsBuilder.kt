package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.match.MatchParticipant
import com.guimor.tennisumpire.data.local.match.MatchSet
import com.guimor.tennisumpire.data.local.match.MatchWithDetails
import com.guimor.tennisumpire.data.local.match.Match
import com.guimor.tennisumpire.domain.model.match.TeamSide

/**
 * Configurable test match with its participants and sets.
 */
class MatchWithDetailsBuilder {
    private var match: Match = MatchBuilder().build()
    private var participants: List<MatchParticipant> = listOf(
        MatchParticipantBuilder()
            .withSide(TeamSide.TEAM_ONE)
            .withSlot(1)
            .withPlayerUid(1)
            .withDisplayName("Nina Larsson")
            .build(),
        MatchParticipantBuilder()
            .withSide(TeamSide.TEAM_TWO)
            .withSlot(1)
            .withPlayerUid(2)
            .withDisplayName("Guillermo Mora")
            .build(),
    )
    private var sets: List<MatchSet> = listOf(MatchSetBuilder().build())

    fun withMatch(value: Match) = apply { match = value }
    fun withParticipants(value: List<MatchParticipant>) = apply { participants = value }
    fun withSets(value: List<MatchSet>) = apply { sets = value }

    fun build(): MatchWithDetails = MatchWithDetails(
        match = match,
        participants = participants,
        sets = sets,
    )
}

package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.data.local.match.Match
import com.guimor.tennisumpire.data.local.match.MatchParticipant
import com.guimor.tennisumpire.data.local.match.MatchSet
import com.guimor.tennisumpire.data.local.match.MatchWithDetails
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.ui.form.FormFieldDataType

object ResultFormMapper {
    fun toParticipants(
        matchUid: Int,
        uiState: EditOrNewResultUiState,
    ): List<MatchParticipant> = activeResultSlots(uiState.matchType).mapNotNull { slot ->
        val placement = resultSlotPlacement(slot, uiState.matchType) ?: return@mapNotNull null
        val selection = uiState.playerSlots[slot] ?: PlayerSlotSelection()
        MatchParticipant(
            matchUid = matchUid,
            side = placement.side,
            slot = placement.teamSlot,
            playerUid = selection.playerUid,
            displayName = selection.displayName,
        )
    }

    fun toMatchWithDetails(
        matchUid: Int,
        uiState: EditOrNewResultUiState,
    ): MatchWithDetails {
        val playedOn = requireNotNull(uiState.playedOn.value) {
            "A result cannot be mapped without a played date"
        }
        val winnerSide = when (val outcome = resultMatchOutcome(uiState.sets)) {
            is MatchOutcome.Winner -> outcome.side
            MatchOutcome.Draw, MatchOutcome.Pending -> null
        }
        val match = Match(
            uid = matchUid,
            status = MatchStatus.COMPLETED,
            matchType = uiState.matchType,
            playedOn = playedOn,
            winnerSide = winnerSide,
            surface = uiState.surface,
            durationMinutes = uiState.durationMinutes,
            ruleId = uiState.ruleId,
        )
        return MatchWithDetails(
            match = match,
            participants = toParticipants(matchUid, uiState),
            sets = uiState.sets.mapIndexed { index, entry ->
                entry.toMatchSet(
                    matchUid = matchUid,
                    setNumber = index + 1,
                )
            },
        )
    }

    fun stateFromMatch(matchWithDetails: MatchWithDetails): EditOrNewResultUiState {
        val match = matchWithDetails.match
        val slots = defaultPlayerSlots().toMutableMap()
        matchWithDetails.participants.forEach { participant ->
            val slot = resultSlotFor(
                side = participant.side,
                teamSlot = participant.slot,
                matchType = match.matchType,
            ) ?: return@forEach
            slots[slot] = PlayerSlotSelection(
                playerUid = participant.playerUid,
                displayName = participant.displayName,
            )
        }
        return EditOrNewResultUiState(
            isEditing = true,
            matchType = match.matchType,
            playedOn = FormFieldDataType(value = match.playedOn),
            surface = match.surface,
            durationMinutes = match.durationMinutes,
            playerSlots = slots,
            sets = matchWithDetails.sets
                .sortedBy { set -> set.setNumber }
                .mapNotNull { set -> set.toResultSetEntry() },
            ruleId = match.ruleId,
        )
    }

    private fun ResultSetEntry.toMatchSet(
        matchUid: Int,
        setNumber: Int,
    ): MatchSet = when (type) {
        ResultSetType.GAMES -> {
            val teamOneGames = parseScore(teamOne)
            val teamTwoGames = parseScore(teamTwo)
            val preserved = preservedTiebreakPoints?.takeIf { points ->
                points.teamOneGames == teamOneGames && points.teamTwoGames == teamTwoGames
            }
            MatchSet(
                matchUid = matchUid,
                setNumber = setNumber,
                teamOneGames = teamOneGames,
                teamTwoGames = teamTwoGames,
                teamOneTiebreakPoints = preserved?.teamOneTiebreakPoints,
                teamTwoTiebreakPoints = preserved?.teamTwoTiebreakPoints,
            )
        }

        ResultSetType.TIEBREAK -> MatchSet(
            matchUid = matchUid,
            setNumber = setNumber,
            teamOneGames = null,
            teamTwoGames = null,
            teamOneTiebreakPoints = parseScore(teamOne),
            teamTwoTiebreakPoints = parseScore(teamTwo),
        )
    }

    private fun MatchSet.toResultSetEntry(): ResultSetEntry? {
        val teamOneGames = teamOneGames
        val teamTwoGames = teamTwoGames
        if (teamOneGames != null || teamTwoGames != null) {
            val preserved = if (
                teamOneGames != null &&
                teamTwoGames != null &&
                teamOneTiebreakPoints != null &&
                teamTwoTiebreakPoints != null
            ) {
                PreservedTiebreakPoints(
                    teamOneGames = teamOneGames,
                    teamTwoGames = teamTwoGames,
                    teamOneTiebreakPoints = teamOneTiebreakPoints,
                    teamTwoTiebreakPoints = teamTwoTiebreakPoints,
                )
            } else {
                null
            }
            return ResultSetEntry(
                type = ResultSetType.GAMES,
                teamOne = teamOneGames?.toString().orEmpty(),
                teamTwo = teamTwoGames?.toString().orEmpty(),
                preservedTiebreakPoints = preserved,
            )
        }
        if (teamOneTiebreakPoints != null || teamTwoTiebreakPoints != null) {
            return ResultSetEntry(
                type = ResultSetType.TIEBREAK,
                teamOne = teamOneTiebreakPoints?.toString().orEmpty(),
                teamTwo = teamTwoTiebreakPoints?.toString().orEmpty(),
            )
        }
        return null
    }
}

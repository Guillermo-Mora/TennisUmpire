package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.data.local.match.Match
import com.guimor.tennisumpire.data.local.match.MatchParticipant
import com.guimor.tennisumpire.data.local.match.MatchWithDetails
import com.guimor.tennisumpire.domain.model.match.MatchStatus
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
        val match = Match(
            uid = matchUid,
            status = MatchStatus.COMPLETED,
            matchType = uiState.matchType,
            playedOn = playedOn,
            winnerSide = uiState.winnerSide.value,
            surface = uiState.surface,
            durationMinutes = uiState.durationMinutes,
            ruleId = null,
        )
        return MatchWithDetails(
            match = match,
            participants = toParticipants(matchUid, uiState),
            sets = emptyList(),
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
            winnerSide = FormFieldDataType(value = match.winnerSide),
            surface = match.surface,
            durationMinutes = match.durationMinutes,
            playerSlots = slots,
            ruleId = match.ruleId,
        )
    }
}

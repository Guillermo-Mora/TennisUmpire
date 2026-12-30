package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.search.SearchText

/**
 * Placement of a form player slot in the persisted match participants.
 */
data class ResultSlotPlacement(
    val side: TeamSide,
    val teamSlot: Int,
)

fun activeResultSlots(matchType: MatchType): List<ResultPlayerSlot> =
    when (matchType) {
        MatchType.SINGLES -> listOf(ResultPlayerSlot.PLAYER_1, ResultPlayerSlot.PLAYER_2)
        MatchType.DOUBLES -> ResultPlayerSlot.entries.toList()
    }

data class ResultPlayerGroup(
    val teamSide: TeamSide?,
    val slots: List<ResultPlayerSlot>,
)

/**
 * Singles shows two fields without team headings. Doubles groups the slots under team one and
 * team two.
 */
fun resultPlayerGroups(matchType: MatchType): List<ResultPlayerGroup> = when (matchType) {
    MatchType.SINGLES -> listOf(
        ResultPlayerGroup(
            teamSide = null,
            slots = activeResultSlots(MatchType.SINGLES),
        )
    )

    MatchType.DOUBLES -> listOf(TeamSide.TEAM_ONE, TeamSide.TEAM_TWO).map { side ->
        ResultPlayerGroup(
            teamSide = side,
            slots = activeResultSlots(MatchType.DOUBLES).filter { slot ->
                resultSlotPlacement(slot, MatchType.DOUBLES)?.side == side
            },
        )
    }
}

/**
 * Singles slot 1 is team one slot 1 and slot 2 is team two slot 1. Doubles slots 1-2 form team
 * one while slots 3-4 form team two.
 */
fun resultSlotPlacement(
    slot: ResultPlayerSlot,
    matchType: MatchType,
): ResultSlotPlacement? = when (matchType) {
    MatchType.SINGLES -> when (slot) {
        ResultPlayerSlot.PLAYER_1 -> ResultSlotPlacement(TeamSide.TEAM_ONE, 1)
        ResultPlayerSlot.PLAYER_2 -> ResultSlotPlacement(TeamSide.TEAM_TWO, 1)
        ResultPlayerSlot.PLAYER_3, ResultPlayerSlot.PLAYER_4 -> null
    }

    MatchType.DOUBLES -> when (slot) {
        ResultPlayerSlot.PLAYER_1 -> ResultSlotPlacement(TeamSide.TEAM_ONE, 1)
        ResultPlayerSlot.PLAYER_2 -> ResultSlotPlacement(TeamSide.TEAM_ONE, 2)
        ResultPlayerSlot.PLAYER_3 -> ResultSlotPlacement(TeamSide.TEAM_TWO, 1)
        ResultPlayerSlot.PLAYER_4 -> ResultSlotPlacement(TeamSide.TEAM_TWO, 2)
    }
}

fun resultSlotFor(
    side: TeamSide,
    teamSlot: Int,
    matchType: MatchType,
): ResultPlayerSlot? =
    ResultPlayerSlot.entries.firstOrNull { slot ->
        resultSlotPlacement(slot, matchType) == ResultSlotPlacement(side, teamSlot)
    }

fun EditOrNewResultUiState.selectedPlayerUid(slot: ResultPlayerSlot): Int? =
    playerSlots[slot]?.playerUid

fun EditOrNewResultUiState.selectedPlayerName(slot: ResultPlayerSlot): String? =
    playerSlots[slot]
        ?.takeIf { selection -> selection.isSelected }
        ?.displayName
        ?.takeIf { name -> name.isNotBlank() }

fun EditOrNewResultUiState.isManualWinnerRequired(): Boolean = ruleId == null

fun EditOrNewResultUiState.playerSlotDisplayName(
    slot: ResultPlayerSlot,
    fallbackLabel: String,
): String {
    val selection = playerSlots[slot]
    return selection?.displayName?.takeIf { selection.isSelected && it.isNotBlank() }
        ?: fallbackLabel
}

fun EditOrNewResultUiState.excludedPlayerIds(
    forSlot: ResultPlayerSlot,
): Set<Int> = playerSlots.entries
    .filter { (slot, _) -> slot != forSlot }
    .mapNotNull { (_, selection) -> selection.playerUid }
    .toSet()

fun filterRulesByQuery(rules: List<Rule>, query: String): List<Rule> =
    rules.filter { rule -> SearchText.matches(query = query, target = rule.name) }

fun EditOrNewResultUiState.withMatchType(
    value: MatchType,
): EditOrNewResultUiState {
    if (value != MatchType.SINGLES) return copy(matchType = value)
    val clearedSlots = playerSlots.toMutableMap()
    clearedSlots[ResultPlayerSlot.PLAYER_3] = PlayerSlotSelection()
    clearedSlots[ResultPlayerSlot.PLAYER_4] = PlayerSlotSelection()
    return copy(
        matchType = value,
        playerSlots = clearedSlots,
    )
}

fun EditOrNewResultUiState.withPlayerSelected(
    slot: ResultPlayerSlot,
    player: Player?,
): EditOrNewResultUiState {
    if (slot !in activeResultSlots(matchType)) return this
    if (player == null) {
        return copy(
            playerSlots = playerSlots + (slot to PlayerSlotSelection()),
            playerSearchQuery = "",
        )
    }
    if (player.uid in excludedPlayerIds(forSlot = slot)) return this
    val selection = PlayerSlotSelection(
        playerUid = player.uid,
        displayName = "${player.firstName} ${player.lastName}",
    )
    return copy(
        playerSlots = playerSlots + (slot to selection),
        playerSearchQuery = "",
    )
}

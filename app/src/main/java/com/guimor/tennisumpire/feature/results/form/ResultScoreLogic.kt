package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide

enum class ResultSetType {
    GAMES,
    TIEBREAK,
}

/**
 * Tiebreak points stored alongside a loaded games set. They stay hidden in the form and are
 * written back only while the stored game scores remain unchanged.
 */
data class PreservedTiebreakPoints(
    val teamOneGames: Int,
    val teamTwoGames: Int,
    val teamOneTiebreakPoints: Int,
    val teamTwoTiebreakPoints: Int,
)

data class ResultSetEntry(
    val type: ResultSetType = ResultSetType.GAMES,
    val teamOne: String = "",
    val teamTwo: String = "",
    val preservedTiebreakPoints: PreservedTiebreakPoints? = null,
)

sealed interface MatchOutcome {
    data object Pending : MatchOutcome
    data object Draw : MatchOutcome
    data class Winner(val side: TeamSide) : MatchOutcome
}

const val MAX_RESULT_SETS = 9

/**
 * Keeps only ASCII digits and at most two of them.
 */
fun sanitizeScoreInput(value: String): String =
    value.filter { character -> character in '0'..'9' }.take(2)

fun parseScore(value: String): Int? {
    if (value.isEmpty() || value.any { character -> character !in '0'..'9' }) return null
    return value.toIntOrNull()
}

fun canAddResultSet(sets: List<ResultSetEntry>): Boolean = sets.size < MAX_RESULT_SETS

fun addResultSet(
    sets: List<ResultSetEntry>,
    type: ResultSetType,
): List<ResultSetEntry> = if (canAddResultSet(sets)) {
    sets + ResultSetEntry(type = type)
} else {
    sets
}

fun removeLastResultSet(sets: List<ResultSetEntry>): List<ResultSetEntry> =
    sets.dropLast(1)

fun ResultSetEntry.isComplete(): Boolean =
    parseScore(teamOne) != null && parseScore(teamTwo) != null

fun ResultSetEntry.setWinner(): TeamSide? {
    val teamOneScore = parseScore(teamOne) ?: return null
    val teamTwoScore = parseScore(teamTwo) ?: return null
    return when {
        teamOneScore > teamTwoScore -> TeamSide.TEAM_ONE
        teamTwoScore > teamOneScore -> TeamSide.TEAM_TWO
        else -> null
    }
}

fun resultMatchOutcome(sets: List<ResultSetEntry>): MatchOutcome {
    if (sets.isEmpty() || sets.any { set -> !set.isComplete() }) {
        return MatchOutcome.Pending
    }
    var teamOneWins = 0
    var teamTwoWins = 0
    sets.forEach { set ->
        when (set.setWinner()) {
            TeamSide.TEAM_ONE -> teamOneWins++
            TeamSide.TEAM_TWO -> teamTwoWins++
            null -> Unit
        }
    }
    return when {
        teamOneWins > teamTwoWins -> MatchOutcome.Winner(TeamSide.TEAM_ONE)
        teamTwoWins > teamOneWins -> MatchOutcome.Winner(TeamSide.TEAM_TWO)
        else -> MatchOutcome.Draw
    }
}

fun EditOrNewResultUiState.withSetAdded(type: ResultSetType): EditOrNewResultUiState =
    if (!canAddResultSet(sets)) {
        this
    } else {
        copy(sets = addResultSet(sets, type), scoreError = null)
    }

fun EditOrNewResultUiState.withLastSetRemoved(): EditOrNewResultUiState =
    if (sets.isEmpty()) {
        this
    } else {
        copy(sets = removeLastResultSet(sets), scoreError = null)
    }

fun EditOrNewResultUiState.withScoreChanged(
    setIndex: Int,
    side: TeamSide,
    value: String,
): EditOrNewResultUiState {
    if (setIndex !in sets.indices) return this
    val sanitized = sanitizeScoreInput(value)
    val entry = sets[setIndex]
    val updated = when (side) {
        TeamSide.TEAM_ONE -> entry.copy(
            teamOne = sanitized,
            preservedTiebreakPoints = if (entry.teamOne == sanitized) {
                entry.preservedTiebreakPoints
            } else {
                null
            },
        )

        TeamSide.TEAM_TWO -> entry.copy(
            teamTwo = sanitized,
            preservedTiebreakPoints = if (entry.teamTwo == sanitized) {
                entry.preservedTiebreakPoints
            } else {
                null
            },
        )
    }
    return copy(
        sets = sets.toMutableList().also { mutableSets ->
            mutableSets[setIndex] = updated
        },
        scoreError = null,
    )
}

fun resultTeamSlots(
    matchType: MatchType,
    side: TeamSide,
): List<ResultPlayerSlot> = ResultPlayerSlot.entries
    .sortedBy { slot -> resultSlotPlacement(slot, matchType)?.teamSlot ?: Int.MAX_VALUE }
    .filter { slot -> resultSlotPlacement(slot, matchType)?.side == side }

/**
 * Shortens a stored display name to the first-name initial plus the remaining tokens:
 * `"Guillermo Mora"` becomes `"G. Mora"`.
 */
fun shortPlayerName(displayName: String): String {
    val tokens = displayName.trim().split(Regex("\\s+")).filter { token -> token.isNotBlank() }
    if (tokens.isEmpty()) return ""
    if (tokens.size == 1) return tokens.first()
    val initial = tokens.first().first().uppercaseChar()
    return "$initial. ${tokens.drop(1).joinToString(" ")}"
}

fun EditOrNewResultUiState.scoreTeamLabelParts(
    side: TeamSide,
    slotLabels: Map<ResultPlayerSlot, String>,
): List<String> = resultTeamSlots(matchType, side).map { slot ->
    val displayName = playerSlots[slot]?.displayName?.takeIf { name -> name.isNotBlank() }
    displayName?.let(::shortPlayerName) ?: slotLabels.getValue(slot)
}

fun EditOrNewResultUiState.scoreTeamLabel(
    side: TeamSide,
    slotLabels: Map<ResultPlayerSlot, String>,
    pairJoiner: (String, String) -> String = { first, second -> "$first / $second" },
): String {
    val parts = scoreTeamLabelParts(side, slotLabels)
    return when (parts.size) {
        0 -> ""
        1 -> parts.single()
        else -> pairJoiner(parts[0], parts[1])
    }
}

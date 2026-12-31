package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import java.time.LocalDate

/**
 * Everything the result form can ask the ViewModel to do while the user edits the form.
 * Saving is an event too: the outcome lives in the state.
 */
sealed interface ResultFormEvent {
    data class MatchTypeChanged(val value: MatchType) : ResultFormEvent
    data class PlayedOnChanged(val value: LocalDate?) : ResultFormEvent
    data class SurfaceSelected(val value: Surface?) : ResultFormEvent
    data class DurationChanged(val value: Int?) : ResultFormEvent
    data class PlayerSelected(
        val slot: ResultPlayerSlot,
        val player: Player?,
    ) : ResultFormEvent

    data class AddSet(val type: ResultSetType) : ResultFormEvent
    data object RemoveLastSet : ResultFormEvent
    data class SetScoreChanged(
        val setIndex: Int,
        val teamSide: TeamSide,
        val value: String,
    ) : ResultFormEvent

    data class PlayerSearchQueryChanged(val value: String) : ResultFormEvent
    data object OnSave : ResultFormEvent
    data object OnBackPressed : ResultFormEvent
    data object OnUnsavedChangesDialogDismissed : ResultFormEvent
    data object OnDiscardChanges : ResultFormEvent
}

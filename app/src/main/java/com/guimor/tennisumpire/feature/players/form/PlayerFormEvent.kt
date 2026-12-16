package com.guimor.tennisumpire.feature.players.form

import android.net.Uri
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import java.time.LocalDate

/**
 * Everything the player form can ask the ViewModel to do while the user edits the form.
 * Saving is an event too: the outcome lives in the state.
 */
sealed interface PlayerFormEvent {
    data class FirstNameChanged(val value: String) : PlayerFormEvent
    data class LastNameChanged(val value: String) : PlayerFormEvent
    data class BirthdateChanged(val value: LocalDate?) : PlayerFormEvent
    data class HeightChanged(val value: String) : PlayerFormEvent
    data class WeightChanged(val value: String) : PlayerFormEvent
    data class CountryChanged(val value: Country?) : PlayerFormEvent
    data class GenderChanged(val value: PlayerGender) : PlayerFormEvent
    data class DominantHandChanged(val value: PlayerDominantHand) : PlayerFormEvent
    data class BackhandChanged(val value: PlayerBackhand) : PlayerFormEvent
    data class PhotoChanged(val value: Uri?) : PlayerFormEvent
    data object OnSave : PlayerFormEvent
    data object OnBackPressed : PlayerFormEvent
    data object OnUnsavedChangesDialogDismissed : PlayerFormEvent
    data object OnDiscardChanges : PlayerFormEvent
    data object OnDuplicateNameDialogDismissed : PlayerFormEvent
    data object OnDuplicateNameDialogConfirmed : PlayerFormEvent
}

package com.guimor.tennisumpire.feature.players.form

import android.net.Uri
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.ui.form.FormFieldData
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import java.time.LocalDate

data class EditOrNewPlayerUiState(
    val isEditing: Boolean = false,
    val isDuplicate: Boolean = false,
    val saveAttempt: Int = 0,
    val firstInvalidField: EditOrNewPlayerRequestableFieldIDs? = null,
    val oldPlayerEditPhotoUri: Uri? = null,
    val playerFirstName: FormFieldData = FormFieldData(),
    val playerLastName: FormFieldData = FormFieldData(),
    val playerBirthdate: FormFieldDataType<LocalDate> = FormFieldDataType(),
    val playerHeight: FormFieldData = FormFieldData(),
    val playerWeight: FormFieldData = FormFieldData(),
    val heightFormat: Height = Height.METERS,
    val weightFormat: Weight = Weight.KILOGRAMS,
    val playerCountry: Country? = null,
    val playerGender: PlayerGender? = null,
    val playerDominantHand: PlayerDominantHand? = null,
    val playerBackhand: PlayerBackhand? = null,
    val playerPhotoUri: Uri? = null,
    val favourite: Boolean = false,
    val showUnsavedChangesDialog: Boolean = false,
    val isSaving: Boolean = false,
    val showDuplicateNameDialog: Boolean = false
)
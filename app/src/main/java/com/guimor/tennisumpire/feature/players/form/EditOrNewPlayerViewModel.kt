package com.guimor.tennisumpire.feature.players.form

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guimor.tennisumpire.data.file.PhotoStore
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.measurement.MeasurementFormatter
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.form.FormFieldData
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import com.guimor.tennisumpire.ui.form.validationDebounce
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

@HiltViewModel(assistedFactory = EditOrNewPlayerViewModel.Factory::class)
class EditOrNewPlayerViewModel @AssistedInject constructor(
    private val playerRepository: PlayerRepository,
    private val photoStore: PhotoStore,
    private val uiMessageManager: UiMessageManager,
    private val userPreferencesRepository: UserPreferencesRepository,
    @Assisted private val locale: Locale = Locale.getDefault(),
    @Assisted("playerUid") private val playerUid: Int? = null,
    @Assisted("duplicateFromUid") private val duplicateFromUid: Int? = null,
    @Assisted private val duplicateNameFormat: String,
) : ViewModel() {
    private val _uiState: MutableStateFlow<EditOrNewPlayerUiState> =
        MutableStateFlow(EditOrNewPlayerUiState(isEditing = playerUid != null))
    val uiState: StateFlow<EditOrNewPlayerUiState> = _uiState.asStateFlow()
    private val uiEffects = UiEffectChannel<PlayerFormEffect>()
    val effects = uiEffects.effects
    private val debounceValidatePlayerFirstName = validationDebounce { validatePlayerFirstName() }
    private val debounceValidatePlayerLastName = validationDebounce { validatePlayerLastName() }
    private val debounceValidatePlayerHeight = validationDebounce { validatePlayerHeight() }
    private val debounceValidatePlayerWeight = validationDebounce { validatePlayerWeight() }
    private var savedSnapshot: PlayerFormSnapshot? = null

    fun onEvent(event: PlayerFormEvent) {
        when (event) {
            is PlayerFormEvent.FirstNameChanged -> setPlayerFirstName(event.value)
            is PlayerFormEvent.LastNameChanged -> setPlayerLastName(event.value)
            is PlayerFormEvent.BirthdateChanged -> setPlayerBirthdate(event.value)
            is PlayerFormEvent.HeightChanged -> setPlayerHeight(event.value)
            is PlayerFormEvent.WeightChanged -> setPlayerWeight(event.value)
            is PlayerFormEvent.CountryChanged -> setPlayerCountry(event.value)
            is PlayerFormEvent.GenderChanged -> setPlayerGender(event.value)
            is PlayerFormEvent.DominantHandChanged -> setPlayerDominantHand(event.value)
            is PlayerFormEvent.BackhandChanged -> setPlayerBackhand(event.value)
            is PlayerFormEvent.PhotoChanged -> setPlayerPhoto(event.value)
            PlayerFormEvent.OnSave -> save()
            PlayerFormEvent.OnBackPressed -> requestBack()
            PlayerFormEvent.OnUnsavedChangesDialogDismissed -> dismissUnsavedChangesDialog()
            PlayerFormEvent.OnDiscardChanges -> discardChanges()
            PlayerFormEvent.OnDuplicateNameDialogDismissed -> dismissDuplicateNameDialog()
            PlayerFormEvent.OnDuplicateNameDialogConfirmed -> confirmDuplicateName()
        }
    }

    private fun requestBack() {
        if (hasUnsavedChanges()) {
            _uiState.update { state -> state.copy(showUnsavedChangesDialog = true) }
        } else {
            navigateBack()
        }
    }

    private fun dismissUnsavedChangesDialog() {
        _uiState.update { state -> state.copy(showUnsavedChangesDialog = false) }
    }

    private fun discardChanges() {
        _uiState.update { state -> state.copy(showUnsavedChangesDialog = false) }
        navigateBack()
    }

    private fun navigateBack() {
        uiEffects.send(PlayerFormEffect.NavigateBack)
    }

    private fun hasUnsavedChanges(): Boolean =
        savedSnapshot?.let { it != PlayerFormSnapshot.from(uiState.value) } ?: false

    private fun save() {
        if (uiState.value.isSaving) return
        var firstErrorFieldID: EditOrNewPlayerRequestableFieldIDs? = null
        if (validatePlayerFirstName() && firstErrorFieldID == null)
            firstErrorFieldID = EditOrNewPlayerRequestableFieldIDs.FIRST_NAME
        if (validatePlayerLastName() && firstErrorFieldID == null)
            firstErrorFieldID = EditOrNewPlayerRequestableFieldIDs.LAST_NAME
        if (validatePlayerHeight() && firstErrorFieldID == null)
            firstErrorFieldID = EditOrNewPlayerRequestableFieldIDs.HEIGHT
        if (validatePlayerWeight() && firstErrorFieldID == null)
            firstErrorFieldID = EditOrNewPlayerRequestableFieldIDs.WEIGHT

        _uiState.update { state ->
            state.copy(
                saveAttempt = state.saveAttempt + 1,
                firstInvalidField = firstErrorFieldID
            )
        }
        if (firstErrorFieldID != null) return
        _uiState.update { state -> state.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val hasDuplicateName = playerRepository.existsPlayerWithName(
                    firstName = uiState.value.playerFirstName.value,
                    lastName = uiState.value.playerLastName.value,
                    excludeUid = playerUid ?: 0,
                )
                if (hasDuplicateName) {
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            showDuplicateNameDialog = true
                        )
                    }
                } else {
                    persistPlayer()
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                reportUnexpectedError(error)
            }
        }
    }

    private fun dismissDuplicateNameDialog() {
        _uiState.update { state -> state.copy(showDuplicateNameDialog = false) }
    }

    private fun confirmDuplicateName() {
        if (uiState.value.isSaving) return
        _uiState.update { state ->
            state.copy(
                showDuplicateNameDialog = false,
                isSaving = true
            )
        }
        viewModelScope.launch {
            try {
                persistPlayer()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                reportUnexpectedError(error)
            }
        }
    }

    private suspend fun persistPlayer() {
        val playerAbbreviatedName = playerAbbreviatedName()
        val playerPhotoPersistedUri = uiState.value.playerPhotoUri
            ?.let { playerPhotoUri ->
                when (val result = photoStore.persistPhoto(playerPhotoUri)) {
                    is OperationResult.Failure -> {
                        _uiState.update { state -> state.copy(isSaving = false) }
                        uiMessageManager.show(
                            OperationMessages.error(
                                entityType = EntityType.PLAYER,
                                error = result.error,
                                name = playerAbbreviatedName
                            )
                        )
                        return
                    }

                    is OperationResult.Success -> result.value
                }
            }
        val isEditing = playerUid != null
        val player = createPlayer(playerPhotoPersistedUri = playerPhotoPersistedUri)
        val result = if (isEditing) {
            playerRepository.editPlayer(player = player)
        } else {
            playerRepository.insertPlayer(player = player)
        }
        when (result) {
            is OperationResult.Success -> {
                uiState.value.oldPlayerEditPhotoUri?.let { oldPlayerEditPhotoUri ->
                    photoStore.deletePhoto(oldPlayerEditPhotoUri)
                }
                uiMessageManager.show(
                    OperationMessages.success(
                        entityType = EntityType.PLAYER,
                        action = if (isEditing) OperationAction.UPDATED
                        else OperationAction.CREATED,
                        name = playerAbbreviatedName
                    )
                )
                uiEffects.send(PlayerFormEffect.NavigateBack)
            }

            is OperationResult.Failure -> {
                _uiState.update { state -> state.copy(isSaving = false) }
                playerPhotoPersistedUri?.let {
                    photoStore.deletePhoto(it)
                }
                uiMessageManager.show(
                    OperationMessages.error(
                        entityType = EntityType.PLAYER,
                        error = result.error,
                        name = playerAbbreviatedName
                    )
                )
            }
        }
    }

    private fun reportUnexpectedError(error: Exception) {
        _uiState.update { state -> state.copy(isSaving = false) }
        uiMessageManager.show(
            OperationMessages.error(
                entityType = EntityType.PLAYER,
                error = OperationError.Unexpected(error),
                name = playerAbbreviatedName()
            )
        )
    }

    private fun playerAbbreviatedName(): String =
        "${
            uiState.value.playerFirstName.value.first().uppercase()
        }. ${uiState.value.playerLastName.value}"

    private fun setPlayerFirstName(newValue: String) {
        _uiState.update { state ->
            state.copy(
                playerFirstName = FormFieldData(
                    value = newValue,
                    error = null
                )
            )
        }
        debounceValidatePlayerFirstName()
    }

    private fun setPlayerLastName(newValue: String) {
        _uiState.update { state ->
            state.copy(
                playerLastName = FormFieldData(
                    value = newValue,
                    error = null
                )
            )
        }
        debounceValidatePlayerLastName()
    }

    private fun setPlayerBirthdate(newValue: LocalDate?) {
        _uiState.update { state ->
            state.copy(
                playerBirthdate = FormFieldDataType(
                    value = newValue,
                    error = null
                )
            )
        }
    }

    private fun setPlayerHeight(newValue: String) {
        _uiState.update { state ->
            state.copy(
                playerHeight = FormFieldData(
                    value = newValue,
                    error = null
                )
            )
        }
        debounceValidatePlayerHeight()
    }

    private fun setPlayerWeight(newValue: String) {
        _uiState.update { state ->
            state.copy(
                playerWeight = FormFieldData(
                    value = newValue,
                    error = null
                )
            )
        }
        debounceValidatePlayerWeight()
    }

    private fun setPlayerCountry(newValue: Country?) {
        _uiState.update { state ->
            state.copy(
                playerCountry = newValue
            )
        }
    }

    private fun setPlayerGender(newValue: PlayerGender) {
        _uiState.update { state ->
            state.copy(
                playerGender =
                    if (newValue == uiState.value.playerGender) null else newValue
            )
        }
    }

    private fun setPlayerDominantHand(newValue: PlayerDominantHand) {
        _uiState.update { state ->
            state.copy(
                playerDominantHand =
                    if (newValue == uiState.value.playerDominantHand) null else newValue
            )
        }
    }

    private fun setPlayerBackhand(newValue: PlayerBackhand) {
        _uiState.update { state ->
            state.copy(
                playerBackhand = if (newValue == uiState.value.playerBackhand) null else newValue
            )
        }
    }

    private fun setPlayerPhoto(newValue: Uri?) {
        _uiState.update { state ->
            state.copy(
                playerPhotoUri = newValue
            )
        }
    }

    private fun validatePlayerFirstName(): Boolean =
        PlayerFormValidator.validateFirstName(uiState.value.playerFirstName)?.let { updatedField ->
            _uiState.update { state -> state.copy(playerFirstName = updatedField) }
            true
        } ?: false

    private fun validatePlayerLastName(): Boolean =
        PlayerFormValidator.validateLastName(uiState.value.playerLastName)?.let { updatedField ->
            _uiState.update { state -> state.copy(playerLastName = updatedField) }
            true
        } ?: false

    private fun validatePlayerHeight(): Boolean =
        PlayerFormValidator.validateHeight(uiState.value.playerHeight)?.let { updatedField ->
            _uiState.update { state -> state.copy(playerHeight = updatedField) }
            true
        } ?: false

    private fun validatePlayerWeight(): Boolean =
        PlayerFormValidator.validateWeight(uiState.value.playerWeight)?.let { updatedField ->
            _uiState.update { state -> state.copy(playerWeight = updatedField) }
            true
        } ?: false

    private fun createPlayer(
        playerPhotoPersistedUri: Uri?
    ): Player = PlayerFormMapper.toPlayer(
        uiState = uiState.value,
        playerUid = playerUid,
        playerPhotoPersistedUri = playerPhotoPersistedUri
    )

    // In case we are editing or duplicating, I access the player values and set them in the ui
    // state. Preferences are read first so the stored canonical values can be shown in the
    // configured unit.
    init {
        if (playerUid == null && duplicateFromUid == null) {
            savedSnapshot = PlayerFormSnapshot.from(_uiState.value)
        }
        viewModelScope.launch {
            val preferences = userPreferencesRepository.getUserSettingsValue()
            _uiState.update { state ->
                state.copy(
                    heightFormat = preferences.heightFormat,
                    weightFormat = preferences.weightFormat
                )
            }
            val sourceUid = playerUid ?: duplicateFromUid
            if (sourceUid != null) {
                loadPlayer(
                    playerUid = sourceUid,
                    isDuplicate = duplicateFromUid != null,
                    preferences = preferences
                )
            }
        }
    }

    private suspend fun loadPlayer(
        playerUid: Int,
        isDuplicate: Boolean,
        preferences: UserPreferences.LoadedUserPreferences,
    ) {
        val player = playerRepository.getPlayer(playerUid)
        _uiState.update { state ->
            state.copy(
                isDuplicate = isDuplicate,
                playerFirstName = FormFieldData(
                    value = if (isDuplicate) {
                        String.format(duplicateNameFormat, player.firstName)
                    } else {
                        player.firstName
                    }
                ),
                playerLastName = FormFieldData(value = player.lastName),
                playerBirthdate = FormFieldDataType(value = player.birthdate),
                playerHeight = FormFieldData(
                    value = player.height?.let { height ->
                        MeasurementFormatter.format(
                            preferences.heightFormat.fromCanonical(height.toDouble()),
                            locale
                        )
                    } ?: ""
                ),
                playerWeight = FormFieldData(
                    value = player.weight?.let { weight ->
                        MeasurementFormatter.format(
                            preferences.weightFormat.fromCanonical(weight.toDouble()),
                            locale
                        )
                    } ?: ""
                ),
                playerCountry = player.country,
                playerGender = player.gender,
                playerDominantHand = player.dominantHand,
                playerBackhand = player.backhand,
                playerPhotoUri = player.photo,
                oldPlayerEditPhotoUri = if (isDuplicate) null else player.photo,
                favourite = if (isDuplicate) false else player.favourite
            )
        }
        savedSnapshot = PlayerFormSnapshot.from(_uiState.value)
    }

    private data class PlayerFormSnapshot(
        val firstName: String,
        val lastName: String,
        val birthdate: LocalDate?,
        val height: String,
        val weight: String,
        val country: Country?,
        val gender: PlayerGender?,
        val dominantHand: PlayerDominantHand?,
        val backhand: PlayerBackhand?,
        val photo: Uri?,
    ) {
        companion object {
            fun from(state: EditOrNewPlayerUiState) = PlayerFormSnapshot(
                firstName = state.playerFirstName.value,
                lastName = state.playerLastName.value,
                birthdate = state.playerBirthdate.value,
                height = state.playerHeight.value,
                weight = state.playerWeight.value,
                country = state.playerCountry,
                gender = state.playerGender,
                dominantHand = state.playerDominantHand,
                backhand = state.playerBackhand,
                photo = state.playerPhotoUri,
            )
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            locale: Locale,
            @Assisted("playerUid") playerUid: Int?,
            @Assisted("duplicateFromUid") duplicateFromUid: Int?,
            duplicateNameFormat: String,
        ): EditOrNewPlayerViewModel
    }
}

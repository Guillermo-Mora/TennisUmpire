package com.guimor.tennisumpire.feature.results.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import com.guimor.tennisumpire.data.local.match.MatchRepository
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.feature.players.list.matchesSearch
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

@HiltViewModel(assistedFactory = EditOrNewResultViewModel.Factory::class)
class EditOrNewResultViewModel @AssistedInject constructor(
    private val matchRepository: MatchRepository,
    private val playerRepository: PlayerRepository,
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
    @Assisted("matchUid") private val matchUid: Int? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditOrNewResultUiState(isEditing = matchUid != null))
    val uiState: StateFlow<EditOrNewResultUiState> = _uiState.asStateFlow()
    private val uiEffects = UiEffectChannel<ResultFormEffect>()
    val effects = uiEffects.effects
    private var savedSnapshot: ResultFormSnapshot? = null

    /**
     * Players are unbounded, so the picker receives a paged stream. Only the search query is
     * debounced; each loaded page is filtered in memory with the existing player name query.
     */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val players: Flow<PagingData<Player>> = _uiState
        .map { state -> state.playerSearchQuery }
        .distinctUntilChanged()
        .debounce { query -> if (query.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        .flatMapLatest { query ->
            Pager(
                config = PagingConfig(pageSize = PAGE_SIZE)
            ) { playerRepository.getAllPlayers() }
                .flow
                .map { pagingData ->
                    pagingData.filter { player -> player.matchesSearch(query) }
                }
        }
        .cachedIn(viewModelScope)

    fun onEvent(event: ResultFormEvent) {
        when (event) {
            is ResultFormEvent.MatchTypeChanged -> setMatchType(event.value)
            is ResultFormEvent.PlayedOnChanged -> setPlayedOn(event.value)
            is ResultFormEvent.SurfaceToggled -> toggleSurface(event.value)
            is ResultFormEvent.DurationChanged -> setDuration(event.value)
            is ResultFormEvent.PlayerSelected -> _uiState.update { state ->
                state.withPlayerSelected(event.slot, event.player)
            }

            is ResultFormEvent.RuleSelected -> setRuleId(event.value)
            is ResultFormEvent.WinnerSideChanged -> setWinnerSide(event.value)
            is ResultFormEvent.PlayerSearchQueryChanged -> _uiState.update { state ->
                state.copy(playerSearchQuery = event.value)
            }

            ResultFormEvent.OnSave -> save()
            ResultFormEvent.OnBackPressed -> requestBack()
            ResultFormEvent.OnUnsavedChangesDialogDismissed -> dismissUnsavedChangesDialog()
            ResultFormEvent.OnDiscardChanges -> discardChanges()
        }
    }

    private fun setMatchType(value: MatchType) {
        _uiState.update { state -> state.withMatchType(value) }
    }

    private fun setPlayedOn(value: LocalDate?) {
        _uiState.update { state ->
            state.copy(
                playedOn = FormFieldDataType(
                    value = value,
                    error = null,
                )
            )
        }
    }

    private fun toggleSurface(value: Surface) {
        _uiState.update { state ->
            state.copy(surface = if (state.surface == value) null else value)
        }
    }

    private fun setDuration(value: Int?) {
        _uiState.update { state -> state.copy(durationMinutes = value) }
    }

    private fun setRuleId(value: Int?) {
        _uiState.update { state ->
            state.copy(
                ruleId = value,
                winnerSide = if (value != null) {
                    state.winnerSide.copy(error = null)
                } else {
                    state.winnerSide
                },
            )
        }
    }

    private fun setWinnerSide(value: TeamSide) {
        _uiState.update { state ->
            state.copy(
                winnerSide = FormFieldDataType(
                    value = value,
                    error = null,
                )
            )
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
        uiEffects.send(ResultFormEffect.NavigateBack)
    }

    private fun hasUnsavedChanges(): Boolean =
        savedSnapshot?.let { it != ResultFormSnapshot.from(uiState.value) } ?: false

    private fun save() {
        if (uiState.value.isSaving) return
        if (uiState.value.ruleId != null) return
        var firstErrorFieldID: EditOrNewResultRequestableFieldIDs? = null
        if (validatePlayedOn() && firstErrorFieldID == null) {
            firstErrorFieldID = EditOrNewResultRequestableFieldIDs.PLAYED_ON
        }
        if (validateWinnerSide() && firstErrorFieldID == null) {
            firstErrorFieldID = EditOrNewResultRequestableFieldIDs.WINNER_SIDE
        }
        _uiState.update { state ->
            state.copy(
                saveAttempt = state.saveAttempt + 1,
                firstInvalidField = firstErrorFieldID,
            )
        }
        if (firstErrorFieldID != null) return
        _uiState.update { state -> state.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                persistResult()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                reportUnexpectedError(error)
            }
        }
    }

    private suspend fun persistResult() {
        val isEditing = matchUid != null
        val matchWithDetails = ResultFormMapper.toMatchWithDetails(
            matchUid = matchUid ?: 0,
            uiState = uiState.value,
        )
        val result: OperationResult<*> = if (isEditing) {
            matchRepository.editMatch(matchWithDetails)
        } else {
            matchRepository.insertMatch(matchWithDetails)
        }
        when (result) {
            is OperationResult.Success -> {
                uiMessageManager.show(
                    OperationMessages.success(
                        entityType = EntityType.MATCH,
                        action = if (isEditing) {
                            OperationAction.UPDATED
                        } else {
                            OperationAction.CREATED
                        },
                        name = "",
                    )
                )
                uiEffects.send(ResultFormEffect.NavigateBack)
            }

            is OperationResult.Failure -> {
                _uiState.update { state -> state.copy(isSaving = false) }
                uiMessageManager.show(
                    OperationMessages.error(
                        entityType = EntityType.MATCH,
                        error = result.error,
                        name = "",
                    )
                )
            }
        }
    }

    private fun reportUnexpectedError(error: Exception) {
        _uiState.update { state -> state.copy(isSaving = false) }
        uiMessageManager.show(
            OperationMessages.error(
                entityType = EntityType.MATCH,
                error = OperationError.Unexpected(error),
                name = "",
            )
        )
    }

    private fun validatePlayedOn(): Boolean =
        ResultFormValidator.validatePlayedOn(uiState.value.playedOn)?.let { updatedField ->
            _uiState.update { state -> state.copy(playedOn = updatedField) }
            true
        } ?: false

    private fun validateWinnerSide(): Boolean =
        ResultFormValidator.validateWinnerSide(
            formFieldData = uiState.value.winnerSide,
            ruleId = uiState.value.ruleId,
        )?.let { updatedField ->
            _uiState.update { state -> state.copy(winnerSide = updatedField) }
            true
        } ?: false

    init {
        if (matchUid == null) {
            savedSnapshot = ResultFormSnapshot.from(_uiState.value)
        } else {
            viewModelScope.launch {
                val loadedState = ResultFormMapper.stateFromMatch(
                    matchWithDetails = matchRepository.getMatch(matchUid)
                )
                _uiState.update { current ->
                    loadedState.copy(rules = current.rules)
                }
                savedSnapshot = ResultFormSnapshot.from(_uiState.value)
            }
        }
        viewModelScope.launch {
            ruleRepository.getAllRules().collect { rules ->
                _uiState.update { state -> state.copy(rules = rules) }
            }
        }
    }

    private data class ResultFormSnapshot(
        val matchType: MatchType,
        val playedOn: LocalDate?,
        val winnerSide: TeamSide?,
        val surface: Surface?,
        val durationMinutes: Int?,
        val playerSlots: Map<ResultPlayerSlot, PlayerSlotSelection>,
        val ruleId: Int?,
    ) {
        companion object {
            fun from(state: EditOrNewResultUiState) = ResultFormSnapshot(
                matchType = state.matchType,
                playedOn = state.playedOn.value,
                winnerSide = state.winnerSide.value,
                surface = state.surface,
                durationMinutes = state.durationMinutes,
                playerSlots = state.playerSlots,
                ruleId = state.ruleId,
            )
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(@Assisted("matchUid") matchUid: Int?): EditOrNewResultViewModel
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
        const val PAGE_SIZE = 50
    }
}

package com.guimor.tennisumpire.feature.rules.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.form.FormFieldData
import com.guimor.tennisumpire.ui.form.ViewModelHelper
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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = EditOrNewRuleViewModel.Factory::class)
class EditOrNewRuleViewModel @AssistedInject constructor(
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
    @Assisted("ruleUid") private val ruleUid: Int? = null,
    @Assisted("duplicateFromUid") private val duplicateFromUid: Int? = null,
    @Assisted private val duplicateNameFormat: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditOrNewRuleUiState(isEditing = ruleUid != null))
    val uiState = _uiState.asStateFlow()
    private val uiEffects = UiEffectChannel<RuleFormEffect>()
    val effects = uiEffects.effects
    private var savedSnapshot: RuleFormSnapshot? = null

    fun onEvent(event: RuleFormEvent) {
        when (event) {
            is RuleFormEvent.RuleNameChanged -> setRuleName(event.value)
            is RuleFormEvent.SetsQuantityTypeChanged -> setSetsQuantityType(event.value)
            is RuleFormEvent.SetsQuantityChanged -> setSetsQuantity(event.value)
            is RuleFormEvent.DecidingSetChanged -> setDecidingSet(event.value)
            is RuleFormEvent.OnSetRulesChange -> onSetRulesChange(event)
            is RuleFormEvent.OnTimingChange -> onTimingChange(event.event)
            RuleFormEvent.OnSave -> save()
            RuleFormEvent.OnBackPressed -> requestBack()
            RuleFormEvent.OnUnsavedChangesDialogDismissed -> dismissUnsavedChangesDialog()
            RuleFormEvent.OnDiscardChanges -> discardChanges()
            RuleFormEvent.OnDuplicateNameDialogDismissed -> dismissDuplicateNameDialog()
            RuleFormEvent.OnDuplicateNameDialogConfirmed -> confirmDuplicateName()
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
        uiEffects.send(RuleFormEffect.NavigateBack)
    }

    private fun hasUnsavedChanges(): Boolean =
        savedSnapshot?.let { it != RuleFormSnapshot.from(uiState.value) } ?: false

    private fun save() {
        if (uiState.value.isSaving) return
        val firstErrorFieldID =
            if (validateRuleName()) EditOrNewRuleRequestableFieldIDs.RULE_NAME else null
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
                val hasDuplicateName = ruleRepository.existsRuleWithName(
                    name = uiState.value.ruleName.value,
                    excludeUid = ruleUid ?: 0,
                )
                if (hasDuplicateName) {
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            showDuplicateNameDialog = true
                        )
                    }
                } else {
                    persistRule()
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
                persistRule()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                reportUnexpectedError(error)
            }
        }
    }

    private suspend fun persistRule() {
        val rule = buildRule()
        val isEditing = ruleUid != null
        val result =
            if (isEditing)
                ruleRepository.editRule(rule)
            else
                ruleRepository.insertRule(rule)
        when (result) {
            is OperationResult.Success -> {
                uiMessageManager.show(
                    OperationMessages.success(
                        entityType = EntityType.RULE,
                        action = if (isEditing) OperationAction.UPDATED
                        else OperationAction.CREATED,
                        name = rule.name
                    )
                )
                uiEffects.send(RuleFormEffect.NavigateBack)
            }

            is OperationResult.Failure -> {
                _uiState.update { state -> state.copy(isSaving = false) }
                uiMessageManager.show(
                    OperationMessages.error(
                        entityType = EntityType.RULE,
                        error = result.error,
                        name = rule.name
                    )
                )
            }
        }
    }

    private fun reportUnexpectedError(error: Exception) {
        _uiState.update { state -> state.copy(isSaving = false) }
        uiMessageManager.show(
            OperationMessages.error(
                entityType = EntityType.RULE,
                error = OperationError.Unexpected(error),
                name = uiState.value.ruleName.value
            )
        )
    }

    private fun onSetRulesChange(event: RuleFormEvent.OnSetRulesChange) {
        val update =
            if (event.section == SetRulesSection.GLOBAL) ::updateGlobalSetRules
            else ::updateDecidingSetRules
        when (val change = event.event) {
            is SetRulesEvent.OnSetTypeChange -> update { it.copy(setType = change.value) }
            is SetRulesEvent.OnGamesPerSetChange -> update { it.copy(gamesPerSet = change.value) }
            is SetRulesEvent.OnGameDeuceChange -> update { it.copy(onGameDeuce = change.value) }
            is SetRulesEvent.OnSetDeciderChange -> update { it.copy(setDecider = change.value) }
            is SetRulesEvent.OnTiebreakStartsOnOptionChange -> update {
                it.copy(
                    tiebreakStartsOnOption = change.value,
                    tiebreakStartsOnGames =
                        if (change.value == TiebreakStartsOnOption.CUSTOM) it.gamesPerSet
                        else it.tiebreakStartsOnGames,
                )
            }

            is SetRulesEvent.OnTiebreakStartsOnGamesChange -> update {
                it.copy(tiebreakStartsOnGames = change.value)
            }

            is SetRulesEvent.OnPointsPerTiebreakChange -> update {
                it.copy(pointsPerTiebreak = change.value)
            }

            is SetRulesEvent.OnTiebreakDeciderChange -> update {
                it.copy(tiebreakDecider = change.value)
            }

            is SetRulesEvent.OnSetsServerChangesOrderChange -> update {
                it.copy(setsServerChangesOrder = change.value)
            }

            is SetRulesEvent.OnSetsServerChangesQuantityChange -> update {
                it.copy(setsServerChangesQuantity = change.value)
            }

            is SetRulesEvent.OnTiebreaksServerChangesOrderChange -> update {
                it.copy(tiebreaksServerChangesOrder = change.value)
            }

            is SetRulesEvent.OnTiebreaksServerChangesQuantityChange -> update {
                it.copy(tiebreaksServerChangesQuantity = change.value)
            }
        }
    }

    private fun updateGlobalSetRules(transform: (SetRulesFormState) -> SetRulesFormState) {
        _uiState.update { state -> state.copy(globalSetRules = transform(state.globalSetRules)) }
    }

    private fun updateDecidingSetRules(transform: (SetRulesFormState) -> SetRulesFormState) {
        _uiState.update { state -> state.copy(decidingSetRules = transform(state.decidingSetRules)) }
    }

    private fun onTimingChange(event: TimingEvent) {
        when (event) {
            is TimingEvent.OnSideChangesEnabledChange -> _uiState.update { state ->
                state.copy(sideChangesEnabled = event.value)
            }

            is TimingEvent.OnTimerEnabledChange -> updateTimer(event.timer) {
                it.copy(enabled = event.value)
            }

            is TimingEvent.OnTimerSecondsChange -> updateTimer(event.timer) {
                it.copy(seconds = RuleFormLimits.clampTimerSeconds(event.seconds))
            }
        }
    }

    private fun updateTimer(
        timer: RuleTimerKind,
        transform: (RuleTimerFormState) -> RuleTimerFormState,
    ) {
        _uiState.update { state ->
            val timing = state.timingRules
            state.copy(
                timingRules = when (timer) {
                    RuleTimerKind.POINT_INTERVAL -> timing.copy(
                        pointInterval = transform(timing.pointInterval)
                    )

                    RuleTimerKind.CHANGEOVER -> timing.copy(
                        changeover = transform(timing.changeover)
                    )

                    RuleTimerKind.SET_BREAK -> timing.copy(
                        setBreak = transform(timing.setBreak)
                    )
                }
            )
        }
    }

    //Normal rules

    private val debounceValidateRuleName = validationDebounce { validateRuleName() }

    private fun setRuleName(newName: String) {
        _uiState.update { state ->
            state.copy(
                ruleName = FormFieldData(
                    value = newName,
                    error = null
                )
            )
        }
        debounceValidateRuleName()
    }

    private fun validateRuleName(): Boolean {
        return ViewModelHelper.isFieldError(
            formFieldData = uiState.value.ruleName,
            required = true,
            ViewModelHelper.ValidationRule(
                condition = String::isBlank,
                error = ValidationError.IS_BLANK
            )
        ) { _uiState.update { state -> state.copy(ruleName = it) } }
    }

    private fun setSetsQuantityType(setsQuantityType: RuleSetsQuantityType) {
        _uiState.update { state ->
            state.copy(
                ruleSetsQuantityType = setsQuantityType,
                ruleSetsQuantity =
                    if (
                        setsQuantityType == RuleSetsQuantityType.BEST_OF &&
                        state.ruleSetsQuantity % 2 == 0
                    ) {
                        state.ruleSetsQuantity + 1
                    } else state.ruleSetsQuantity,
                areDecidingSetRulesDifferent =
                    if (setsQuantityType == RuleSetsQuantityType.FIXED_QUANTITY) false
                    else state.areDecidingSetRulesDifferent
            )
        }
    }

    private fun setSetsQuantity(newValue: Int) {
        _uiState.update { state ->
            state.copy(
                ruleSetsQuantity = newValue,
                areDecidingSetRulesDifferent =
                    if (newValue == 1) false
                    else state.areDecidingSetRulesDifferent
            )
        }
    }

    private fun setDecidingSet(boolean: Boolean) {
        _uiState.update { state ->
            state.copy(
                areDecidingSetRulesDifferent = boolean
            )
        }
    }

    private fun buildRule(): Rule {
        val state = uiState.value
        return Rule(
            uid = ruleUid ?: 0,
            name = state.ruleName.value,
            setsQuantityType = state.ruleSetsQuantityType,
            setsQuantity = state.ruleSetsQuantity,
            setRules = state.globalSetRules.toSetRules(),
            decidingSetRules = if (state.areDecidingSetRulesDifferent)
                state.decidingSetRules.toSetRules()
            else null,
            sideChangesEnabled = state.sideChangesEnabled,
            timingRules = state.timingRules.toRuleTimingRules(),
            favourite = state.favourite,
            // The form never produces system rules, so editing or duplicating a seeded rule
            // always stores a regular rule.
            isSystem = false
        )
    }

    init {
        when {
            ruleUid != null -> loadRule(ruleUid, isDuplicate = false)
            duplicateFromUid != null -> loadRule(duplicateFromUid, isDuplicate = true)
            else -> savedSnapshot = RuleFormSnapshot.from(_uiState.value)
        }
    }

    private fun loadRule(ruleUid: Int, isDuplicate: Boolean) {
        viewModelScope.launch {
            val rule = ruleRepository.getRule(ruleUid)
            _uiState.update { state ->
                state.copy(
                    isDuplicate = isDuplicate,
                    ruleName = FormFieldData(
                        value = if (isDuplicate) {
                            String.format(duplicateNameFormat, rule.name)
                        } else {
                            rule.name
                        }
                    ),
                    ruleSetsQuantityType = rule.setsQuantityType,
                    ruleSetsQuantity = rule.setsQuantity,
                    globalSetRules = rule.setRules.toFormState(defaultPointsPerTiebreak = 7),
                    areDecidingSetRulesDifferent = rule.decidingSetRules != null,
                    decidingSetRules = rule.decidingSetRules
                        ?.toFormState(defaultPointsPerTiebreak = 10)
                        ?: SetRulesFormState.decidingDefaults(),
                    sideChangesEnabled = rule.sideChangesEnabled,
                    timingRules = rule.timingRules.toFormState(),
                    favourite = if (isDuplicate) false else rule.favourite
                )
            }
            savedSnapshot = RuleFormSnapshot.from(_uiState.value)
        }
    }

    private data class RuleFormSnapshot(
        val name: String,
        val setsQuantityType: RuleSetsQuantityType,
        val setsQuantity: Int,
        val globalSetRules: SetRulesFormState,
        val areDecidingSetRulesDifferent: Boolean,
        val decidingSetRules: SetRulesFormState,
        val sideChangesEnabled: Boolean,
        val timingRules: TimingRulesFormState,
        val favourite: Boolean,
    ) {
        companion object {
            fun from(state: EditOrNewRuleUiState) = RuleFormSnapshot(
                name = state.ruleName.value,
                setsQuantityType = state.ruleSetsQuantityType,
                setsQuantity = state.ruleSetsQuantity,
                globalSetRules = state.globalSetRules,
                areDecidingSetRulesDifferent = state.areDecidingSetRulesDifferent,
                decidingSetRules = state.decidingSetRules,
                sideChangesEnabled = state.sideChangesEnabled,
                timingRules = state.timingRules,
                favourite = state.favourite,
            )
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("ruleUid") ruleUid: Int?,
            @Assisted("duplicateFromUid") duplicateFromUid: Int?,
            duplicateNameFormat: String,
        ): EditOrNewRuleViewModel
    }
}

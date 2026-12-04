package com.guimor.tennisumpire.feature.rules.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.di.MyApplication
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.form.FormFieldData
import com.guimor.tennisumpire.ui.form.ViewModelHelper
import com.guimor.tennisumpire.ui.form.validationDebounce
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditOrNewRuleViewModel(
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
    private val ruleUid: Int? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditOrNewRuleUiState())
    val uiState = _uiState.asStateFlow()
    private val uiEffects = UiEffectChannel()
    val effects = uiEffects.effects

    val globalSetRulesCallbacks: SetRulesFormCallbacks = setRulesCallbacks(::updateGlobalSetRules)
    val decidingSetRulesCallbacks: SetRulesFormCallbacks = setRulesCallbacks(::updateDecidingSetRules)

    fun onEvent(event: RuleFormEvent) {
        when (event) {
            is RuleFormEvent.RuleNameChanged -> setRuleName(event.value)
            is RuleFormEvent.SetsQuantityTypeChanged -> setSetsQuantityType(event.value)
            is RuleFormEvent.SetsQuantityChanged -> setSetsQuantity(event.value)
            is RuleFormEvent.DecidingSetChanged -> setDecidingSet(event.value)
        }
    }

    fun onSave(): EditOrNewRuleRequestableFieldIDs? =
        if (validateRuleName()) EditOrNewRuleRequestableFieldIDs.RULE_NAME
        else {
            saveRule()
            null
        }

    private fun updateGlobalSetRules(transform: (SetRulesFormState) -> SetRulesFormState) {
        _uiState.update { state -> state.copy(globalSetRules = transform(state.globalSetRules)) }
    }

    private fun updateDecidingSetRules(transform: (SetRulesFormState) -> SetRulesFormState) {
        _uiState.update { state -> state.copy(decidingSetRules = transform(state.decidingSetRules)) }
    }

    private fun setRulesCallbacks(
        update: ((SetRulesFormState) -> SetRulesFormState) -> Unit,
    ): SetRulesFormCallbacks = SetRulesFormCallbacks(
        onSetTypeChange = { value -> update { it.copy(setType = value) } },
        onGamesPerSetChange = { value -> update { it.copy(gamesPerSet = value) } },
        onGameDeuceChange = { value -> update { it.copy(onGameDeuce = value) } },
        onSetDeciderChange = { value -> update { it.copy(setDecider = value) } },
        onPointsPerTiebreakChange = { value -> update { it.copy(pointsPerTiebreak = value) } },
        onTiebreakDeciderChange = { value -> update { it.copy(tiebreakDecider = value) } },
        onSetsServerChangesOrderChange = { value ->
            update { it.copy(setsServerChangesOrder = value) }
        },
        onSetsServerChangesQuantityChange = { value ->
            update { it.copy(setsServerChangesQuantity = value) }
        },
        onTiebreaksServerChangesOrderChange = { value ->
            update { it.copy(tiebreaksServerChangesOrder = value) }
        },
        onTiebreaksServerChangesQuantityChange = { value ->
            update { it.copy(tiebreaksServerChangesQuantity = value) }
        },
    )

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

    private fun saveRule() {
        viewModelScope.launch {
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
                    uiEffects.send(UiEffect.NavigateBack)
                }

                is OperationResult.Failure -> uiMessageManager.show(
                    OperationMessages.error(
                        entityType = EntityType.RULE,
                        error = result.error,
                        name = rule.name
                    )
                )
            }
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
            favourite = state.favourite
        )
    }

    init {
        ruleUid?.let { loadRule(it) }
    }

    private fun loadRule(ruleUid: Int) {
        viewModelScope.launch {
            val rule = ruleRepository.getRule(ruleUid)
            _uiState.update { state ->
                state.copy(
                    ruleName = FormFieldData(value = rule.name),
                    ruleSetsQuantityType = rule.setsQuantityType,
                    ruleSetsQuantity = rule.setsQuantity,
                    globalSetRules = rule.setRules.toFormState(defaultPointsPerTiebreak = 7),
                    areDecidingSetRulesDifferent = rule.decidingSetRules != null,
                    decidingSetRules = rule.decidingSetRules
                        ?.toFormState(defaultPointsPerTiebreak = 10)
                        ?: SetRulesFormState.decidingDefaults(),
                    favourite = rule.favourite
                )
            }
        }
    }

    companion object {
        fun Factory(
            ruleUid: Int? = null,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val ruleRepository = MyApplication.appModule.ruleRepository
                val uiMessageManager = MyApplication.appModule.uiMessageManager
                EditOrNewRuleViewModel(
                    ruleRepository = ruleRepository,
                    uiMessageManager = uiMessageManager,
                    ruleUid = ruleUid
                )
            }
        }
    }
}

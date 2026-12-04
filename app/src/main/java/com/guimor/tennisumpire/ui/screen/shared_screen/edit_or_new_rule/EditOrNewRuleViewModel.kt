package com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guimor.tennisumpire.dependency_injection.MyApplication
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.domain.operation_result.OperationResult
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.room_database.rule.Rule
import com.guimor.tennisumpire.room_database.rule.RuleRepository
import com.guimor.tennisumpire.room_database.rule.SetRules
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.messages.EntityType
import com.guimor.tennisumpire.ui.messages.OperationAction
import com.guimor.tennisumpire.ui.messages.OperationMessages
import com.guimor.tennisumpire.ui.messages.UiMessageManager
import com.guimor.tennisumpire.ui.model.FormFieldData
import com.guimor.tennisumpire.view_model.ViewModelHelper
import com.guimor.tennisumpire.view_model.validationDebounce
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

    fun canIncrementNumber(currentValue: Int): Boolean {
        return currentValue < MAX_NUMBER
    }

    fun canDecrementNumber(currentValue: Int): Boolean {
        return currentValue > MIN_NUMBER
    }

    fun canIncrementSets(currentValue: Int): Boolean {
        return if (uiState.value.ruleSetsQuantityType == RuleSetsQuantityType.BEST_OF) {
            currentValue + 1 < MAX_NUMBER
        } else currentValue < MAX_NUMBER
    }

    fun canDecrementSets(currentValue: Int): Boolean {
        return if (uiState.value.ruleSetsQuantityType == RuleSetsQuantityType.BEST_OF) {
            currentValue - 1 > MIN_NUMBER
        } else currentValue > MIN_NUMBER
    }

    //Normal rules

    private val debounceValidateRuleName = validationDebounce { validateRuleName() }
    fun setRuleName(newName: String) {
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

    fun setSetsQuantityType(setsQuantityType: RuleSetsQuantityType) {
        _uiState.update { state ->
            state.copy(
                ruleSetsQuantityType = setsQuantityType,
                ruleSetsQuantity =
                    if (
                        setsQuantityType == RuleSetsQuantityType.BEST_OF &&
                        uiState.value.ruleSetsQuantity % 2 == 0
                    ) {
                        uiState.value.ruleSetsQuantity + 1
                    } else uiState.value.ruleSetsQuantity,
                areDecidingSetRulesDifferent =
                    if (setsQuantityType == RuleSetsQuantityType.FIXED_QUANTITY) false
                    else uiState.value.areDecidingSetRulesDifferent
            )
        }
    }

    fun setSetsQuantity(newValue: Int) {
        _uiState.update { state ->
            state.copy(
                ruleSetsQuantity = newValue,
                areDecidingSetRulesDifferent =
                    if (newValue == 1) false
                    else uiState.value.areDecidingSetRulesDifferent
            )
        }
    }

    fun setSetsType(setType: RuleSetType) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalSetType = setType
            )
        }
    }

    fun setGamesPerSet(newValue: Int) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalGamesPerSet = newValue
            )
        }
    }

    fun setSetDecider(setDecider: RuleSetDecider) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalSetDecider = setDecider
            )
        }
    }

    fun setOnGameDeuce(onGameDeuce: RuleOnGameDeuce) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalOnGameDeuce = onGameDeuce
            )
        }
    }

    fun setPointsPerTiebreak(newValue: Int) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalPointsPerTiebreak = newValue
            )
        }
    }

    fun setTiebreakDecider(tiebreakDecider: RuleTiebreakDecider) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalTiebreakDecider = tiebreakDecider
            )
        }
    }

    fun setSetsServerChangesOnQuantity(quantity: Int) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalSetsServerChangesOnQuantity = quantity
            )
        }
    }

    fun setSetsServerChangesOn(serverChangesOn: RuleServerChangesOn) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalSetsServerChangesOn = serverChangesOn
            )
        }
    }

    fun setTiebreaksServerChangesOnQuantity(quantity: Int) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalTiebreaksServerChangesOnQuantity = quantity
            )
        }
    }

    fun setTiebreaksServerChangesOn(serverChangesOn: RuleServerChangesOn) {
        _uiState.update { state ->
            state.copy(
                ruleGlobalTiebreaksServerChangesOn = serverChangesOn
            )
        }
    }

    fun setDecidingSet(boolean: Boolean) {
        _uiState.update { state ->
            state.copy(
                areDecidingSetRulesDifferent = boolean
            )
        }
    }

    //Deciding set rules
    fun setDecidingSetType(setType: RuleSetType) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingSetType = setType
            )
        }
    }

    fun setDecidingGamesPerSet(newValue: Int) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingGamesPerSet = newValue
            )
        }
    }

    fun setDecidingSetDecider(setDecider: RuleSetDecider) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingSetDecider = setDecider
            )
        }
    }

    fun setDecidingOnGameDeuce(onGameDeuce: RuleOnGameDeuce) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingOnGameDeuce = onGameDeuce
            )
        }
    }

    fun setDecidingPointsPerTiebreak(newValue: Int) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingPointsPerTiebreak = newValue
            )
        }
    }

    fun setDecidingTiebreakDecider(tiebreakDecider: RuleTiebreakDecider) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingTiebreakDecider = tiebreakDecider
            )
        }
    }

    fun setDecidingSetsServerChangesOnQuantity(quantity: Int) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingSetsServerChangesOnQuantity = quantity
            )
        }
    }

    fun setDecidingSetsServerChangesOn(serverChangesOn: RuleServerChangesOn) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingSetsServerChangesOn = serverChangesOn
            )
        }
    }

    fun setDecidingTiebreaksServerChangesOnQuantity(quantity: Int) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingTiebreaksServerChangesOnQuantity = quantity
            )
        }
    }

    fun setDecidingTiebreaksServerChangesOn(serverChangesOn: RuleServerChangesOn) {
        _uiState.update { state ->
            state.copy(
                ruleDecidingTiebreaksServerChangesOn = serverChangesOn
            )
        }
    }

    fun validateForm(): EditOrNewRuleRequestableFieldIDs? {
        var firstErrorFieldID: EditOrNewRuleRequestableFieldIDs? = null
        if (validateRuleName()) firstErrorFieldID = EditOrNewRuleRequestableFieldIDs.RULE_NAME
        if (firstErrorFieldID != null) return firstErrorFieldID
        viewModelScope.launch {
            val rule = getCleanedRule(uiState.value)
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
        return null
    }

    private fun getCleanedRule(
        ruleData: EditOrNewRuleUiState
    ): Rule {
        return Rule(
            uid = ruleUid ?: 0,
            name = ruleData.ruleName.value,
            setsQuantityType = ruleData.ruleSetsQuantityType,
            setsQuantity = ruleData.ruleSetsQuantity,
            setRules = getCleanedSetRules(
                setType = ruleData.ruleGlobalSetType,
                gamesPerSet = ruleData.ruleGlobalGamesPerSet,
                onGameDeuce = ruleData.ruleGlobalOnGameDeuce,
                setDecider = ruleData.ruleGlobalSetDecider,
                pointsPerTiebreak = ruleData.ruleGlobalPointsPerTiebreak,
                tiebreakDecider = ruleData.ruleGlobalTiebreakDecider,
                setsServerChangesOnQuantity = ruleData.ruleGlobalSetsServerChangesOnQuantity,
                setsServerChangesOn = ruleData.ruleGlobalSetsServerChangesOn,
                tiebreaksServerChangesOnQuantity = ruleData.ruleGlobalTiebreaksServerChangesOnQuantity,
                tiebreaksServerChangesOn = ruleData.ruleGlobalTiebreaksServerChangesOn
            ),
            decidingSetRules = if (ruleData.areDecidingSetRulesDifferent) getCleanedSetRules(
                setType = ruleData.ruleDecidingSetType,
                gamesPerSet = ruleData.ruleDecidingGamesPerSet,
                onGameDeuce = ruleData.ruleDecidingOnGameDeuce,
                setDecider = ruleData.ruleDecidingSetDecider,
                pointsPerTiebreak = ruleData.ruleDecidingPointsPerTiebreak,
                tiebreakDecider = ruleData.ruleDecidingTiebreakDecider,
                setsServerChangesOnQuantity = ruleData.ruleDecidingSetsServerChangesOnQuantity,
                setsServerChangesOn = ruleData.ruleDecidingSetsServerChangesOn,
                tiebreaksServerChangesOnQuantity = ruleData.ruleDecidingTiebreaksServerChangesOnQuantity,
                tiebreaksServerChangesOn = ruleData.ruleDecidingTiebreaksServerChangesOn
            ) else null,
            favourite = ruleData.favourite
        )
    }

    private fun getCleanedSetRules(
        setType: RuleSetType,
        gamesPerSet: Int,
        onGameDeuce: RuleOnGameDeuce,
        setDecider: RuleSetDecider,
        pointsPerTiebreak: Int,
        tiebreakDecider: RuleTiebreakDecider,
        setsServerChangesOnQuantity: Int,
        setsServerChangesOn: RuleServerChangesOn,
        tiebreaksServerChangesOnQuantity: Int,
        tiebreaksServerChangesOn: RuleServerChangesOn
    ): SetRules {
        return SetRules(
            setType = setType,
            gamesPerSet =
                if (setType == RuleSetType.GAMES)
                    gamesPerSet
                else null,
            onGameDeuce =
                if (setType == RuleSetType.GAMES)
                    onGameDeuce
                else null,
            setDecider = if (setType == RuleSetType.GAMES)
                setDecider
            else null,
            pointsPerTiebreak =
                if (setDecider == RuleSetDecider.TIEBREAK)
                    pointsPerTiebreak
                else null,
            tiebreakDecider =
                if (setDecider == RuleSetDecider.TIEBREAK)
                    tiebreakDecider
                else null,
            setsServerChangesOn = if (setType == RuleSetType.GAMES) {
                when (setsServerChangesOn) {
                    is RuleServerChangesOn.EveryQuantity -> RuleServerChangesOn.EveryQuantity(
                        setsServerChangesOnQuantity
                    )

                    is RuleServerChangesOn.OneThenEveryQuantity -> RuleServerChangesOn.OneThenEveryQuantity(
                        setsServerChangesOnQuantity
                    )
                }
            } else null,
            tiebreaksServerChangesOn = if (setType == RuleSetType.TIEBREAK || setDecider == RuleSetDecider.TIEBREAK) {
                when (tiebreaksServerChangesOn) {
                    is RuleServerChangesOn.EveryQuantity -> RuleServerChangesOn.EveryQuantity(
                        tiebreaksServerChangesOnQuantity
                    )

                    is RuleServerChangesOn.OneThenEveryQuantity -> RuleServerChangesOn.OneThenEveryQuantity(
                        tiebreaksServerChangesOnQuantity
                    )
                }
            } else null
        )
    }

    init {
        ruleUid?.let { ruleUid ->
            viewModelScope.launch {
                val rule = ruleRepository.getRule(ruleUid)
                _uiState.update { state ->
                    state.copy(
                        ruleName = FormFieldData(value = rule.name),
                        ruleSetsQuantityType = rule.setsQuantityType,
                        ruleSetsQuantity = rule.setsQuantity,
                        ruleGlobalSetType = rule.setRules.setType,
                        ruleGlobalGamesPerSet = rule.setRules.gamesPerSet ?: 6,
                        ruleGlobalOnGameDeuce = rule.setRules.onGameDeuce
                            ?: RuleOnGameDeuce.ADVANTAGE,
                        ruleGlobalSetDecider = rule.setRules.setDecider ?: RuleSetDecider.TIEBREAK,
                        ruleGlobalPointsPerTiebreak = rule.setRules.pointsPerTiebreak ?: 7,
                        ruleGlobalTiebreakDecider = rule.setRules.tiebreakDecider
                            ?: RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                        areDecidingSetRulesDifferent = rule.decidingSetRules != null,
                        ruleDecidingSetType = rule.decidingSetRules?.setType ?: RuleSetType.GAMES,
                        ruleDecidingGamesPerSet = rule.decidingSetRules?.gamesPerSet ?: 6,
                        ruleDecidingOnGameDeuce = rule.decidingSetRules?.onGameDeuce
                            ?: RuleOnGameDeuce.ADVANTAGE,
                        ruleDecidingSetDecider = rule.decidingSetRules?.setDecider
                            ?: RuleSetDecider.TIEBREAK,
                        ruleDecidingPointsPerTiebreak = rule.decidingSetRules?.pointsPerTiebreak
                            ?: 10,
                        ruleDecidingTiebreakDecider = rule.decidingSetRules?.tiebreakDecider
                            ?: RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                        ruleGlobalSetsServerChangesOn = rule.setRules.setsServerChangesOn?.getDefaultServerChangesOn()
                            ?: RuleServerChangesOn.EveryQuantity(1),
                        ruleGlobalSetsServerChangesOnQuantity = rule.setRules.setsServerChangesOn?.quantity
                            ?: 1,
                        ruleDecidingSetsServerChangesOn = rule.decidingSetRules?.setsServerChangesOn?.getDefaultServerChangesOn()
                            ?: RuleServerChangesOn.EveryQuantity(1),
                        ruleDecidingSetsServerChangesOnQuantity = rule.decidingSetRules?.setsServerChangesOn?.quantity
                            ?: 1,
                        ruleGlobalTiebreaksServerChangesOn = rule.setRules.tiebreaksServerChangesOn?.getDefaultServerChangesOn()
                            ?: RuleServerChangesOn.OneThenEveryQuantity(2),
                        ruleGlobalTiebreaksServerChangesOnQuantity = rule.setRules.tiebreaksServerChangesOn?.quantity
                            ?: 2,
                        ruleDecidingTiebreaksServerChangesOn = rule.decidingSetRules?.tiebreaksServerChangesOn?.getDefaultServerChangesOn()
                            ?: RuleServerChangesOn.OneThenEveryQuantity(2),
                        ruleDecidingTiebreaksServerChangesOnQuantity = rule.decidingSetRules?.tiebreaksServerChangesOn?.quantity
                            ?: 2,
                        favourite = rule.favourite
                    )
                }
            }
        }
    }

    private fun RuleServerChangesOn.getDefaultServerChangesOn() = when (this) {
        is RuleServerChangesOn.EveryQuantity -> RuleServerChangesOn.EveryQuantity(1)
        is RuleServerChangesOn.OneThenEveryQuantity -> RuleServerChangesOn.OneThenEveryQuantity(2)
    }

    companion object {
        private const val MAX_NUMBER: Int = 21
        private const val MIN_NUMBER: Int = 1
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
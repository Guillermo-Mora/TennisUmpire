package com.guimor.tennisumpire.ui.screen.rule_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guimor.tennisumpire.dependency_injection.MyApplication
import com.guimor.tennisumpire.domain.operation_result.OperationResult
import com.guimor.tennisumpire.room_database.rule.RuleRepository
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.messages.EntityType
import com.guimor.tennisumpire.ui.messages.OperationAction
import com.guimor.tennisumpire.ui.messages.OperationMessages
import com.guimor.tennisumpire.ui.messages.UiMessageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RuleDetailsViewModel(
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
    val ruleUid: Int
): ViewModel() {
    private val _uiState = MutableStateFlow(RuleDetailsUiState())
    private val uiEffects = UiEffectChannel()
    val effects = uiEffects.effects
    private val _rule = ruleRepository.getRuleFlow(ruleUid)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = null
        )
    val uiState = combine(_uiState, _rule) { uiState, rule ->
        uiState.copy(
            rule = rule
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RuleDetailsUiState()
    )

    fun toggleAddRuleToFavourites() {
        viewModelScope.launch { ruleRepository.toggleAddRulesToFavourites(ruleUid) }
    }

    fun deleteRule(ruleUid: Int) {
        viewModelScope.launch {
            val ruleName = ruleRepository.getRule(ruleUid).name
            when (val result = ruleRepository.deleteRule(ruleUid)) {
                is OperationResult.Success -> {
                    uiMessageManager.show(
                        OperationMessages.success(
                            entityType = EntityType.RULE,
                            action = OperationAction.DELETED,
                            name = ruleName
                        )
                    )
                    uiEffects.send(UiEffect.NavigateBack)
                }

                is OperationResult.Failure -> uiMessageManager.show(
                    OperationMessages.error(
                        entityType = EntityType.RULE,
                        error = result.error,
                        name = ruleName
                    )
                )
            }
        }
    }

    companion object {
        fun Factory(
            ruleUid: Int,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val ruleRepository = MyApplication.appModule.ruleRepository
                val uiMessageManager = MyApplication.appModule.uiMessageManager
                RuleDetailsViewModel(
                    ruleRepository = ruleRepository,
                    uiMessageManager = uiMessageManager,
                    ruleUid = ruleUid,
                )
            }
        }
    }
}

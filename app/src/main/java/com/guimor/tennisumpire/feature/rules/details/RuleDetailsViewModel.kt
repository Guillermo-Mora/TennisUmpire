package com.guimor.tennisumpire.feature.rules.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = RuleDetailsViewModel.Factory::class)
class RuleDetailsViewModel @AssistedInject constructor(
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
    @Assisted val ruleUid: Int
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

    @AssistedFactory
    interface Factory {
        fun create(ruleUid: Int): RuleDetailsViewModel
    }
}

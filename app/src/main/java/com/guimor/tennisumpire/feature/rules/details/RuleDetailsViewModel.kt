package com.guimor.tennisumpire.feature.rules.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = RuleDetailsViewModel.Factory::class)
class RuleDetailsViewModel @AssistedInject constructor(
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
    @Assisted private val ruleUid: Int
) : ViewModel() {
    val uiState = ruleRepository.getRuleFlow(ruleUid)
        .map { rule -> RuleDetailsUiState(ruleUid = ruleUid, rule = rule) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RuleDetailsUiState(ruleUid = ruleUid)
        )

    private val uiEffects = UiEffectChannel<RuleDetailsEffect>()
    val effects = uiEffects.effects

    fun onEvent(event: RuleDetailsEvent) {
        when (event) {
            RuleDetailsEvent.OnToggleFavourite -> toggleAddRuleToFavourites()
            RuleDetailsEvent.OnDeleteRule -> deleteRule()
            RuleDetailsEvent.OnEditRule -> uiEffects.send(
                RuleDetailsEffect.NavigateToEditRule(ruleUid = ruleUid)
            )

            RuleDetailsEvent.OnDuplicateRule -> uiEffects.send(
                RuleDetailsEffect.NavigateToDuplicateRule(ruleUid = ruleUid)
            )

            RuleDetailsEvent.OnBackPressed -> uiEffects.send(RuleDetailsEffect.NavigateBack)
        }
    }

    private fun toggleAddRuleToFavourites() {
        viewModelScope.launch { ruleRepository.toggleAddRulesToFavourites(ruleUid) }
    }

    private fun deleteRule() {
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
                    uiEffects.send(RuleDetailsEffect.NavigateBack)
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

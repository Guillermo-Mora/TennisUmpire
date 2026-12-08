package com.guimor.tennisumpire.feature.rules.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RulesViewModel @Inject constructor(
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val filters = MutableStateFlow(RuleFilters())

    val uiState: StateFlow<RulesUiState> = combine(
        ruleRepository.getAllRules(),
        searchQuery,
        filters,
    ) { rules, query, filters ->
        RulesUiState(
            query = query,
            filters = filters,
            rules = rules.filter { rule -> rule.matchesQueryAndFilters(query, filters) }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RulesUiState()
    )

    private val uiEffects = UiEffectChannel<RulesEffect>()
    val effects = uiEffects.effects

    fun onEvent(event: RulesEvent) {
        when (event) {
            is RulesEvent.OnDeleteRule -> deleteRule(ruleUid = event.ruleUid)
            is RulesEvent.OnToggleFavourite -> toggleAddRuleToFavourites(ruleUid = event.ruleUid)
            is RulesEvent.OnSearchQueryChange -> searchQuery.value = event.query
            is RulesEvent.OnFiltersChange -> filters.value = event.filters
            RulesEvent.OnBackPressed -> uiEffects.send(RulesEffect.NavigateBack)
        }
    }

    private fun toggleAddRuleToFavourites(ruleUid: Int) {
        viewModelScope.launch { ruleRepository.toggleAddRulesToFavourites(ruleUid) }
    }

    private fun deleteRule(ruleUid: Int) {
        viewModelScope.launch {
            val ruleName = ruleRepository.getRule(ruleUid).name
            when (val result = ruleRepository.deleteRule(ruleUid)) {
                is OperationResult.Success -> uiMessageManager.show(
                    OperationMessages.success(
                        entityType = EntityType.RULE,
                        action = OperationAction.DELETED,
                        name = ruleName
                    )
                )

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
}

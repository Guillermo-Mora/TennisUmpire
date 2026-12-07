package com.guimor.tennisumpire.feature.rules.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RulesViewModel @Inject constructor(
    private val ruleRepository: RuleRepository,
    private val uiMessageManager: UiMessageManager,
) : ViewModel() {
    val rules: Flow<PagingData<Rule>> = Pager(
        config = PagingConfig(pageSize = 50)
    )
    { ruleRepository.getAllRules() }
        .flow
        .cachedIn(viewModelScope)

    fun toggleAddRuleToFavourites(ruleUid: Int) {
        viewModelScope.launch { ruleRepository.toggleAddRulesToFavourites(ruleUid) }
    }

    fun deleteRule(ruleUid: Int) {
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


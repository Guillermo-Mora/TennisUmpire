package com.guimor.tennisumpire.room_database.rule

import androidx.paging.PagingSource
import com.guimor.tennisumpire.domain.operation_result.MutationResult
import kotlinx.coroutines.flow.Flow

interface RuleRepository {
    fun getAllRules(): PagingSource<Int, Rule>
    suspend fun insertRule(rule: Rule): MutationResult
    suspend fun getRule(ruleUid: Int): Rule
    suspend fun deleteRule(ruleUid: Int): MutationResult
    suspend fun editRule(rule: Rule): MutationResult
    fun getRuleFlow(ruleUid: Int): Flow<Rule?>
    suspend fun toggleAddRulesToFavourites(ruleUid: Int)
}

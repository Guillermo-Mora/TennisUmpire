package com.guimor.tennisumpire.data.local.rule

import com.guimor.tennisumpire.domain.operationresult.MutationResult
import kotlinx.coroutines.flow.Flow

/**
 * Rules are a bounded catalog, so the whole list is exposed as a flow. Unbounded collections
 * such as players keep a paging source.
 */
interface RuleRepository {
    fun getAllRules(): Flow<List<Rule>>
    suspend fun insertRule(rule: Rule): MutationResult

    /**
     * Inserts a batch atomically, skipping rows whose name already exists.
     */
    suspend fun insertRules(rules: List<Rule>): MutationResult

    suspend fun getRule(ruleUid: Int): Rule
    suspend fun deleteRule(ruleUid: Int): MutationResult
    suspend fun restoreRule(ruleUid: Int): MutationResult
    suspend fun purgeDeletedRules(): Int
    suspend fun editRule(rule: Rule): MutationResult
    fun getRuleFlow(ruleUid: Int): Flow<Rule?>
    suspend fun toggleAddRulesToFavourites(ruleUid: Int)

    /**
     * Whether another rule already has [name], compared case-insensitively after trimming.
     * [excludeUid] is left out (the edited rule's uid, or `0` when creating).
     */
    suspend fun existsRuleWithName(name: String, excludeUid: Int): Boolean
}

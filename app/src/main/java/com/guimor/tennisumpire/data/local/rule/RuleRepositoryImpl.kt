package com.guimor.tennisumpire.data.local.rule

import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow

class RuleRepositoryImpl(
    val ruleDao: RuleDao
): RuleRepository {
    override fun getAllRules(): Flow<List<Rule>> {
        return ruleDao.getAllRules()
    }

    override suspend fun insertRule(
        rule: Rule
    ): MutationResult {
        ruleDao.insertRule(rule)
        return OperationResult.Success(Unit)
    }

    override suspend fun insertRules(
        rules: List<Rule>
    ): MutationResult {
        val existingNames = ruleDao.getRuleNames(excludeUid = 0).toSet()
        val newRules = rules.filterNot { rule -> rule.name in existingNames }
        if (newRules.isNotEmpty()) ruleDao.insertRules(newRules)
        return OperationResult.Success(Unit)
    }

    override suspend fun getRule(
        ruleUid: Int
    ): Rule {
        return ruleDao.getRule(ruleUid)
    }

    override suspend fun deleteRule(
        ruleUid: Int
    ): MutationResult {
        return if (ruleDao.softDeleteRule(ruleUid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }
    }

    override suspend fun restoreRule(
        ruleUid: Int
    ): MutationResult {
        return if (ruleDao.restoreRule(ruleUid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }
    }

    override suspend fun purgeDeletedRules(): Int {
        return ruleDao.purgeDeletedRules()
    }

    override suspend fun editRule(
        rule: Rule
    ): MutationResult {
        ruleDao.editRule(rule)
        return OperationResult.Success(Unit)
    }

    override fun getRuleFlow(ruleUid: Int): Flow<Rule?> {
        return ruleDao.getRuleFlow(ruleUid)
    }

    override suspend fun toggleAddRulesToFavourites(ruleUid: Int) {
        ruleDao.toggleAddRuleToFavourites(ruleUid)
    }

    override suspend fun existsRuleWithName(name: String, excludeUid: Int): Boolean {
        val trimmedName = name.trim()
        return ruleDao.getRuleNames(excludeUid)
            .any { other -> other.trim().equals(trimmedName, ignoreCase = true) }
    }
}

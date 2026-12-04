package com.guimor.tennisumpire.room_database.rule

import android.database.sqlite.SQLiteConstraintException
import androidx.paging.PagingSource
import com.guimor.tennisumpire.domain.operation_result.MutationResult
import com.guimor.tennisumpire.domain.operation_result.OperationError
import com.guimor.tennisumpire.domain.operation_result.OperationResult
import kotlinx.coroutines.flow.Flow

class RuleRepositoryImpl(
    val ruleDao: RuleDao
): RuleRepository {
    override fun getAllRules(): PagingSource<Int, Rule> {
        return ruleDao.getAllRules()
    }

    override suspend fun insertRule(
        rule: Rule
    ): MutationResult {
        return try {
            ruleDao.insertRule(rule)
            OperationResult.Success(Unit)
        } catch (_: SQLiteConstraintException) {
            OperationResult.Failure(OperationError.AlreadyExists)
        }
    }

    override suspend fun getRule(
        ruleUid: Int
    ): Rule {
        return ruleDao.getRule(ruleUid)
    }

    override suspend fun deleteRule(
        ruleUid: Int
    ): MutationResult {
        return if (ruleDao.deleteRule(ruleUid) >= 1) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure(OperationError.NotFound)
        }
    }

    override suspend fun editRule(
        rule: Rule
    ): MutationResult {
        return try {
            ruleDao.editRule(rule)
            OperationResult.Success(Unit)
        } catch (_: SQLiteConstraintException) {
            OperationResult.Failure(OperationError.AlreadyExists)
        }
    }

    override fun getRuleFlow(ruleUid: Int): Flow<Rule?> {
        return ruleDao.getRuleFlow(ruleUid)
    }

    override suspend fun toggleAddRulesToFavourites(ruleUid: Int) {
        ruleDao.toggleAddRuleToFavourites(ruleUid)
    }
}

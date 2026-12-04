package com.guimor.tennisumpire.data.local.rule

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * In-memory rule repository for previews and tests.
 *
 * The no-argument constructor keeps the original preview behaviour: an empty rules list and a
 * demo rule for edit screens. Tests can inject rules, enqueue results and inject failures.
 */
class FakeRuleRepository(
    rules: List<Rule> = emptyList(),
) : RuleRepository {
    private val storedRules = rules.toMutableList()
    private val insertResults = ArrayDeque<MutationResult>()
    private val editResults = ArrayDeque<MutationResult>()
    private val deleteResults = ArrayDeque<MutationResult>()

    val rules: List<Rule> get() = storedRules.toList()

    fun enqueueInsertResult(result: MutationResult) {
        insertResults.addLast(result)
    }

    fun enqueueEditResult(result: MutationResult) {
        editResults.addLast(result)
    }

    fun enqueueDeleteResult(result: MutationResult) {
        deleteResults.addLast(result)
    }

    fun failNextInsert(error: OperationError = OperationError.Unexpected()) {
        enqueueInsertResult(OperationResult.Failure(error))
    }

    fun failNextEdit(error: OperationError = OperationError.Unexpected()) {
        enqueueEditResult(OperationResult.Failure(error))
    }

    fun failNextDelete(error: OperationError = OperationError.Unexpected()) {
        enqueueDeleteResult(OperationResult.Failure(error))
    }

    override fun getAllRules(): PagingSource<Int, Rule> {
        val snapshot = storedRules.toList()
        return object : PagingSource<Int, Rule>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Rule> =
                LoadResult.Page(
                    data = snapshot,
                    prevKey = null,
                    nextKey = null
                )

            override fun getRefreshKey(state: PagingState<Int, Rule>): Int = 1
        }
    }

    override suspend fun insertRule(rule: Rule): MutationResult {
        val result = insertResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            storedRules += if (rule.uid == 0) {
                rule.copy(uid = (storedRules.maxOfOrNull { it.uid } ?: 0) + 1)
            } else {
                rule
            }
        }
        return result
    }

    override suspend fun getRule(ruleUid: Int): Rule =
        storedRules.firstOrNull { it.uid == ruleUid }
            ?: storedRules.firstOrNull()
            ?: demoRule()

    override suspend fun deleteRule(ruleUid: Int): MutationResult {
        val result = deleteResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            storedRules.removeAll { it.uid == ruleUid }
        }
        return result
    }

    override suspend fun editRule(rule: Rule): MutationResult {
        val result = editResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            val index = storedRules.indexOfFirst { it.uid == rule.uid }
            if (index >= 0) {
                storedRules[index] = rule
            } else {
                storedRules += rule
            }
        }
        return result
    }

    override fun getRuleFlow(ruleUid: Int): Flow<Rule?> {
        val rule = storedRules.firstOrNull { it.uid == ruleUid }
            ?: storedRules.firstOrNull()
            ?: demoRule()
        return flowOf(rule)
    }

    override suspend fun toggleAddRulesToFavourites(ruleUid: Int) {}

    companion object {
        fun demoRule(): Rule = Rule(
            uid = 1,
            name = "Demo rule",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 3,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE
            ),
            decidingSetRules = null
        )
    }
}

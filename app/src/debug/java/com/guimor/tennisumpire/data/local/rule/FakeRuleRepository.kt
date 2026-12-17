package com.guimor.tennisumpire.data.local.rule

import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory rule repository for previews and tests.
 *
 * The no-argument constructor keeps the original preview behaviour: an empty rules list and a
 * demo rule for edit screens. Tests can inject rules, enqueue results and inject failures.
 * All rows, including soft-deleted ones, are stored; [rules] exposes only active rows and
 * [allRules] exposes everything.
 */
class FakeRuleRepository(
    rules: List<Rule> = emptyList(),
) : RuleRepository {
    private val storedRules = MutableStateFlow(rules)
    private val insertResults = ArrayDeque<MutationResult>()
    private val editResults = ArrayDeque<MutationResult>()
    private val deleteResults = ArrayDeque<MutationResult>()
    private val restoreResults = ArrayDeque<MutationResult>()

    val rules: List<Rule> get() = storedRules.value.filterNot { it.isDeleted }
    val allRules: List<Rule> get() = storedRules.value

    fun enqueueInsertResult(result: MutationResult) {
        insertResults.addLast(result)
    }

    fun enqueueEditResult(result: MutationResult) {
        editResults.addLast(result)
    }

    fun enqueueDeleteResult(result: MutationResult) {
        deleteResults.addLast(result)
    }

    fun enqueueRestoreResult(result: MutationResult) {
        restoreResults.addLast(result)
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

    fun failNextRestore(error: OperationError = OperationError.Unexpected()) {
        enqueueRestoreResult(OperationResult.Failure(error))
    }

    override fun getAllRules(): Flow<List<Rule>> =
        storedRules.map { rules -> rules.filterNot { it.isDeleted } }

    override suspend fun insertRule(rule: Rule): MutationResult {
        val result = insertResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            val current = storedRules.value
            storedRules.value = current + if (rule.uid == 0) {
                rule.copy(uid = (current.maxOfOrNull { it.uid } ?: 0) + 1)
            } else {
                rule
            }
        }
        return result
    }

    /**
     * Mirrors `RuleRepositoryImpl.insertRules`: one queued result for the whole batch (so
     * `failNextInsert` fails the batch), auto-generated uids for `uid == 0`, active rows whose
     * name already exists are skipped instead of overwriting, and soft-deleted names can be
     * reused.
     */
    override suspend fun insertRules(rules: List<Rule>): MutationResult {
        val result = insertResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            val stored = storedRules.value.toMutableList()
            var nextUid = (stored.maxOfOrNull { it.uid } ?: 0) + 1
            rules.forEach { rule ->
                if (stored.none { !it.isDeleted && it.name == rule.name }) {
                    stored += if (rule.uid == 0) {
                        rule.copy(uid = nextUid++)
                    } else {
                        rule
                    }
                }
            }
            storedRules.value = stored
        }
        return result
    }

    override suspend fun getRule(ruleUid: Int): Rule =
        storedRules.value.firstOrNull { it.uid == ruleUid }
            ?: storedRules.value.firstOrNull()
            ?: demoRule()

    override suspend fun deleteRule(ruleUid: Int): MutationResult {
        val result = deleteResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            storedRules.value = storedRules.value.map { rule ->
                if (rule.uid == ruleUid && !rule.isDeleted) {
                    rule.copy(isDeleted = true)
                } else {
                    rule
                }
            }
        }
        return result
    }

    override suspend fun restoreRule(ruleUid: Int): MutationResult {
        val result = restoreResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            storedRules.value = storedRules.value.map { rule ->
                if (rule.uid == ruleUid && rule.isDeleted) {
                    rule.copy(isDeleted = false)
                } else {
                    rule
                }
            }
        }
        return result
    }

    override suspend fun purgeDeletedRules(): Int {
        val before = storedRules.value
        val remaining = before.filterNot { it.isDeleted }
        storedRules.value = remaining
        return before.size - remaining.size
    }

    override suspend fun editRule(rule: Rule): MutationResult {
        val result = editResults.removeFirstOrNull() ?: OperationResult.Success(Unit)
        if (result is OperationResult.Success) {
            val current = storedRules.value
            val index = current.indexOfFirst { it.uid == rule.uid }
            storedRules.value = if (index >= 0) {
                current.toMutableList().also { it[index] = rule }
            } else {
                current + rule
            }
        }
        return result
    }

    override fun getRuleFlow(ruleUid: Int): Flow<Rule?> =
        storedRules.map { rules ->
            rules.firstOrNull { it.uid == ruleUid && !it.isDeleted }
        }

    override suspend fun existsRuleWithName(name: String, excludeUid: Int): Boolean {
        val trimmedName = name.trim()
        return storedRules.value.any { rule ->
            !rule.isDeleted &&
                rule.uid != excludeUid &&
                rule.name.trim().equals(trimmedName, ignoreCase = true)
        }
    }

    override suspend fun toggleAddRulesToFavourites(ruleUid: Int) {
        storedRules.update { rules ->
            rules.map { rule ->
                if (rule.uid == ruleUid) rule.copy(favourite = !rule.favourite) else rule
            }
        }
    }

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

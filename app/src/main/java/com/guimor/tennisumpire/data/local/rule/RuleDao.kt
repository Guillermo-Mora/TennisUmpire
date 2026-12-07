package com.guimor.tennisumpire.data.local.rule

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleDao {
    @Query("SELECT * FROM rule ORDER BY name ASC")
    fun getAllRules(): Flow<List<Rule>>

    @Insert
    suspend fun insertRule(rule: Rule)

    /**
     * Inserts a batch atomically. Rows whose `name` already exists are skipped, so a repeated or
     * partial seeding run never aborts the whole batch.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    @Transaction
    suspend fun insertRules(rules: List<Rule>)

    @Query("SELECT * FROM rule WHERE uid = :ruleUid")
    suspend fun getRule(ruleUid: Int): Rule

    @Query("DELETE FROM rule WHERE uid = :ruleUid")
    suspend fun deleteRule(ruleUid: Int): Int

    @Update
    suspend fun editRule(rule: Rule)

    @Query("SELECT * FROM rule WHERE uid = :ruleUid")
    fun getRuleFlow(ruleUid: Int): Flow<Rule?>

    @Query("UPDATE rule SET favourite = NOT favourite WHERE uid = :ruleUid")

    suspend fun toggleAddRuleToFavourites(ruleUid: Int)
}
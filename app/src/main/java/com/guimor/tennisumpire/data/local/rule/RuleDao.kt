package com.guimor.tennisumpire.data.local.rule

import androidx.room.Dao
import androidx.room.Insert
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
     * Inserts a batch atomically. The caller decides which rows are new: seeding filters the
     * batch against [getRuleNames] first, so a repeated or partial seeding run inserts nothing.
     */
    @Insert
    @Transaction
    suspend fun insertRules(rules: List<Rule>)

    /**
     * Returns the names of every stored rule except [excludeUid]. Seeding passes `0` because
     * auto-generated uids start at 1; the duplicate-name check passes the edited rule's uid.
     */
    @Query("SELECT name FROM rule WHERE uid != :excludeUid")
    suspend fun getRuleNames(excludeUid: Int): List<String>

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
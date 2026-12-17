package com.guimor.tennisumpire.data.local.rule

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleDao {
    @Query("SELECT * FROM rule WHERE is_deleted = 0 ORDER BY name ASC")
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
     * Returns the names of every active rule except [excludeUid]. Seeding passes `0` because
     * auto-generated uids start at 1; the duplicate-name check passes the edited rule's uid.
     * Soft-deleted rows are ignored so their names can be reused.
     */
    @Query("SELECT name FROM rule WHERE uid != :excludeUid AND is_deleted = 0")
    suspend fun getRuleNames(excludeUid: Int): List<String>

    /**
     * Unfiltered by design: internal reads (message names, form loading) still need deleted
     * rows. A second delete must reach the conditional update and report not found instead of
     * throwing Room's empty-result exception.
     */
    @Query("SELECT * FROM rule WHERE uid = :ruleUid")
    suspend fun getRule(ruleUid: Int): Rule

    @Query("UPDATE rule SET is_deleted = 1 WHERE uid = :ruleUid AND is_deleted = 0")
    suspend fun softDeleteRule(ruleUid: Int): Int

    @Query("UPDATE rule SET is_deleted = 0 WHERE uid = :ruleUid AND is_deleted = 1")
    suspend fun restoreRule(ruleUid: Int): Int

    @Query("DELETE FROM rule WHERE is_deleted = 1")
    suspend fun purgeDeletedRules(): Int

    @Update
    suspend fun editRule(rule: Rule)

    @Query("SELECT * FROM rule WHERE uid = :ruleUid AND is_deleted = 0")
    fun getRuleFlow(ruleUid: Int): Flow<Rule?>

    @Query("UPDATE rule SET favourite = NOT favourite WHERE uid = :ruleUid")

    suspend fun toggleAddRuleToFavourites(ruleUid: Int)
}
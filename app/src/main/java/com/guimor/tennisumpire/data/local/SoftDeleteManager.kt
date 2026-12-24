package com.guimor.tennisumpire.data.local

import android.util.Log
import com.guimor.tennisumpire.data.local.match.MatchRepository
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import kotlinx.coroutines.CancellationException

/**
 * Data-only coordinator for soft-deleted records. Restores delegate to the repositories so the
 * messaging and undo policy stay in the UI layer; [purgeAll] permanently removes soft-deleted
 * rows from the player, rule, and match tables at startup, isolating failures per table.
 */
class SoftDeleteManager(
    private val playerRepository: PlayerRepository,
    private val ruleRepository: RuleRepository,
    private val matchRepository: MatchRepository,
) {
    suspend fun restorePlayer(uid: Int): MutationResult =
        playerRepository.restorePlayer(uid)

    suspend fun restoreRule(uid: Int): MutationResult =
        ruleRepository.restoreRule(uid)

    suspend fun restoreMatch(uid: Int): MutationResult =
        matchRepository.restoreMatch(uid)

    suspend fun purgeAll() {
        purgeTable(table = "player") { playerRepository.purgeDeletedPlayers() }
        purgeTable(table = "rule") { ruleRepository.purgeDeletedRules() }
        purgeTable(table = "match") { matchRepository.purgeDeletedMatches() }
    }

    private suspend fun purgeTable(table: String, purge: suspend () -> Int) {
        try {
            val purged = purge()
            Log.d(TAG, "Purged $purged soft-deleted $table row(s)")
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Log.e(TAG, "Purging soft-deleted $table rows failed", error)
        }
    }

    private companion object {
        const val TAG = "SoftDeleteManager"
    }
}

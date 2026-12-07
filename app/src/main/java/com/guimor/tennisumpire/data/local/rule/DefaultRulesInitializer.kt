package com.guimor.tennisumpire.data.local.rule

import android.util.Log
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.CancellationException

/**
 * Seeds [DefaultRules] exactly once per install.
 *
 * The persisted flag records a **successful** insert, so a failed or interrupted attempt is
 * retried on the next launch and a rule the user deletes is never recreated. Failures are
 * logged and swallowed: seeding is background data maintenance and must not reach the user.
 */
class DefaultRulesInitializer(
    private val ruleRepository: RuleRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend fun ensureDefaults() {
        try {
            if (userPreferencesRepository.areDefaultRulesSeeded()) return

            when (val result = ruleRepository.insertRules(DefaultRules.all)) {
                is OperationResult.Success ->
                    userPreferencesRepository.markDefaultRulesSeeded()

                is OperationResult.Failure ->
                    Log.e(TAG, "Inserting the default rules failed: ${result.error}")
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Log.e(TAG, "Inserting the default rules failed", error)
        }
    }

    private companion object {
        const val TAG = "DefaultRulesInitializer"
    }
}

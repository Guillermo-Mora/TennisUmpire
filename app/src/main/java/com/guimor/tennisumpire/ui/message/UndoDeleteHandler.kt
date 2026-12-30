package com.guimor.tennisumpire.ui.message

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.SoftDeleteManager
import com.guimor.tennisumpire.di.ApplicationScope
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.domain.uimessage.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Application-scoped handler for snackbar undo actions. It outlives the screen that published
 * the message, so an undo still runs after the profile or details screen has popped and its
 * ViewModel has been cleared. Restore failures are reported with a generic message.
 */
class UndoDeleteHandler @Inject constructor(
    private val softDeleteManager: SoftDeleteManager,
    private val uiMessageManager: UiMessageManager,
    @ApplicationScope private val applicationScope: CoroutineScope,
) {
    fun undo(action: UiMessageAction.UndoDelete) {
        applicationScope.launch {
            val result = try {
                when (action.entityType) {
                    EntityType.PLAYER -> softDeleteManager.restorePlayer(action.uid)
                    EntityType.RULE -> softDeleteManager.restoreRule(action.uid)
                    EntityType.MATCH -> softDeleteManager.restoreMatch(action.uid)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                OperationResult.Failure(OperationError.Unexpected(error))
            }
            if (result is OperationResult.Failure) {
                uiMessageManager.error(UiText(R.string.restore_failed))
            }
        }
    }
}

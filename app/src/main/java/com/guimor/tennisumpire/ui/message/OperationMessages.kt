package com.guimor.tennisumpire.ui.message

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.uimessage.UiText

enum class EntityType {
    PLAYER,
    RULE,
    MATCH
}

enum class OperationAction {
    CREATED,
    UPDATED
}

/**
 * Builds the complete user facing message for an operation. The ViewModel knows the entity,
 * the action and the operation result, so this mapper centralises the resource selection.
 */
object OperationMessages {
    fun success(
        entityType: EntityType,
        action: OperationAction,
        name: String
    ): UiMessage {
        val resourceId = when (entityType) {
            EntityType.PLAYER -> when (action) {
                OperationAction.CREATED -> R.string.player_created
                OperationAction.UPDATED -> R.string.player_updated
            }

            EntityType.RULE -> when (action) {
                OperationAction.CREATED -> R.string.rule_created
                OperationAction.UPDATED -> R.string.rule_updated
            }

            EntityType.MATCH -> when (action) {
                OperationAction.CREATED -> R.string.match_created
                OperationAction.UPDATED -> R.string.match_updated
            }
        }
        val args = if (entityType == EntityType.MATCH) emptyList() else listOf(name)
        return UiMessage(
            text = UiText(resourceId = resourceId, args = args),
            type = UiMessageType.SUCCESS
        )
    }

    /**
     * Builds the success message shown after a soft delete along with the [UiMessageAction.UndoDelete]
     * action that restores the record identified by [uid].
     */
    fun deleted(
        entityType: EntityType,
        name: String,
        uid: Int
    ): UiMessage {
        val resourceId = when (entityType) {
            EntityType.PLAYER -> R.string.player_deleted
            EntityType.RULE -> R.string.rule_deleted
            EntityType.MATCH -> R.string.match_deleted
        }
        val args = if (entityType == EntityType.MATCH) emptyList() else listOf(name)
        return UiMessage(
            text = UiText(resourceId = resourceId, args = args),
            type = UiMessageType.SUCCESS,
            action = UiMessageAction.UndoDelete(entityType = entityType, uid = uid)
        )
    }

    fun error(
        entityType: EntityType,
        error: OperationError,
        name: String
    ): UiMessage {
        val resourceId = when (error) {
            OperationError.NotFound -> when (entityType) {
                EntityType.PLAYER -> R.string.player_not_found
                EntityType.RULE -> R.string.rule_not_found
                EntityType.MATCH -> R.string.match_not_found
            }

            OperationError.FileNotFound -> R.string.file_doesn_t_exists
            OperationError.CannotCreateDirectory -> R.string.can_t_create_directory
            is OperationError.Unexpected -> R.string.unexpected_error
        }
        val args = when {
            error != OperationError.NotFound -> emptyList()
            entityType == EntityType.MATCH -> emptyList()
            else -> listOf(name)
        }
        return UiMessage(
            text = UiText(resourceId = resourceId, args = args),
            type = UiMessageType.ERROR
        )
    }

    fun fileError(error: OperationError): UiMessage = UiMessage(
        text = UiText(
            resourceId = when (error) {
                OperationError.FileNotFound -> R.string.file_doesn_t_exists
                OperationError.CannotCreateDirectory -> R.string.can_t_create_directory
                else -> R.string.unexpected_error
            }
        ),
        type = UiMessageType.ERROR
    )
}

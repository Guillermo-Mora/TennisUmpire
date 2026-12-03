package com.guimor.tennisumpire.ui.messages

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.operation_result.OperationError
import com.guimor.tennisumpire.domain.ui_messages.UiText

enum class EntityType {
    PLAYER,
    RULE
}

enum class OperationAction {
    CREATED,
    UPDATED,
    DELETED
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
                OperationAction.DELETED -> R.string.player_deleted
            }

            EntityType.RULE -> when (action) {
                OperationAction.CREATED -> R.string.rule_created
                OperationAction.UPDATED -> R.string.rule_updated
                OperationAction.DELETED -> R.string.rule_deleted
            }
        }
        return UiMessage(
            text = UiText(resourceId = resourceId, args = listOf(name)),
            type = UiMessageType.SUCCESS
        )
    }

    fun error(
        entityType: EntityType,
        error: OperationError,
        name: String
    ): UiMessage {
        val resourceId = when (error) {
            OperationError.AlreadyExists -> when (entityType) {
                EntityType.PLAYER -> R.string.player_already_exists
                EntityType.RULE -> R.string.rule_already_exists
            }

            OperationError.NotFound -> when (entityType) {
                EntityType.PLAYER -> R.string.player_not_found
                EntityType.RULE -> R.string.rule_not_found
            }

            OperationError.FileNotFound -> R.string.file_doesn_t_exists
            OperationError.CannotCreateDirectory -> R.string.can_t_create_directory
            is OperationError.Unexpected -> R.string.unexpected_error
        }
        val args = when (error) {
            OperationError.AlreadyExists,
            OperationError.NotFound -> listOf(name)

            else -> emptyList()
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

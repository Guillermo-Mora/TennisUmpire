package com.guimor.tennisumpire.ui.messages

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.operation_result.OperationError
import org.junit.Assert.assertEquals
import org.junit.Test

class OperationMessagesTest {
    @Test
    fun `player success messages use the entity specific resource`() {
        val name = "N. Larsson"

        assertEquals(
            R.string.player_created,
            OperationMessages.success(EntityType.PLAYER, OperationAction.CREATED, name).text.resourceId
        )
        assertEquals(
            R.string.player_updated,
            OperationMessages.success(EntityType.PLAYER, OperationAction.UPDATED, name).text.resourceId
        )
        assertEquals(
            R.string.player_deleted,
            OperationMessages.success(EntityType.PLAYER, OperationAction.DELETED, name).text.resourceId
        )
        assertEquals(
            listOf(name),
            OperationMessages.success(EntityType.PLAYER, OperationAction.CREATED, name).text.args
        )
    }

    @Test
    fun `rule success messages use the entity specific resource`() {
        val name = "Best of three"

        assertEquals(
            R.string.rule_created,
            OperationMessages.success(EntityType.RULE, OperationAction.CREATED, name).text.resourceId
        )
        assertEquals(
            R.string.rule_updated,
            OperationMessages.success(EntityType.RULE, OperationAction.UPDATED, name).text.resourceId
        )
        assertEquals(
            R.string.rule_deleted,
            OperationMessages.success(EntityType.RULE, OperationAction.DELETED, name).text.resourceId
        )
    }

    @Test
    fun `entity errors use the entity specific resource and the name argument`() {
        val name = "N. Larsson"

        assertEquals(
            R.string.player_already_exists,
            OperationMessages.error(EntityType.PLAYER, OperationError.AlreadyExists, name).text.resourceId
        )
        assertEquals(
            R.string.player_not_found,
            OperationMessages.error(EntityType.PLAYER, OperationError.NotFound, name).text.resourceId
        )
        assertEquals(
            R.string.rule_already_exists,
            OperationMessages.error(EntityType.RULE, OperationError.AlreadyExists, name).text.resourceId
        )
        assertEquals(
            R.string.rule_not_found,
            OperationMessages.error(EntityType.RULE, OperationError.NotFound, name).text.resourceId
        )
        assertEquals(
            listOf(name),
            OperationMessages.error(EntityType.RULE, OperationError.AlreadyExists, name).text.args
        )
    }

    @Test
    fun `file and unexpected errors use generic resources without arguments`() {
        val fileNotFound = OperationMessages.error(
            EntityType.PLAYER,
            OperationError.FileNotFound,
            "N. Larsson"
        )
        val cannotCreateDirectory = OperationMessages.error(
            EntityType.PLAYER,
            OperationError.CannotCreateDirectory,
            "N. Larsson"
        )
        val unexpected = OperationMessages.error(
            EntityType.PLAYER,
            OperationError.Unexpected(),
            "N. Larsson"
        )

        assertEquals(R.string.file_doesn_t_exists, fileNotFound.text.resourceId)
        assertEquals(R.string.can_t_create_directory, cannotCreateDirectory.text.resourceId)
        assertEquals(R.string.unexpected_error, unexpected.text.resourceId)
        assertEquals(emptyList<String>(), fileNotFound.text.args)
        assertEquals(UiMessageType.ERROR, unexpected.type)
    }
}

package com.guimor.tennisumpire.ui.message

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.uimessage.UiText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OperationMessagesTest {
    @Test
    fun `player success messages use the entity specific resource`() {
        val name = "N. Larsson"
        val created = OperationMessages.success(EntityType.PLAYER, OperationAction.CREATED, name)
        val updated = OperationMessages.success(EntityType.PLAYER, OperationAction.UPDATED, name)

        assertEquals(R.string.player_created, created.text.resourceId)
        assertEquals(R.string.player_updated, updated.text.resourceId)
        assertEquals(listOf(name), created.text.args)
        assertNull(created.action)
        assertNull(updated.action)
    }

    @Test
    fun `rule success messages use the entity specific resource`() {
        val name = "Best of three"
        val created = OperationMessages.success(EntityType.RULE, OperationAction.CREATED, name)
        val updated = OperationMessages.success(EntityType.RULE, OperationAction.UPDATED, name)

        assertEquals(R.string.rule_created, created.text.resourceId)
        assertEquals(R.string.rule_updated, updated.text.resourceId)
        assertNull(created.action)
        assertNull(updated.action)
    }

    @Test
    fun `match success messages use the result resource without name arguments`() {
        val created = OperationMessages.success(EntityType.MATCH, OperationAction.CREATED, "")
        val updated = OperationMessages.success(EntityType.MATCH, OperationAction.UPDATED, "")

        assertEquals(R.string.match_created, created.text.resourceId)
        assertEquals(R.string.match_updated, updated.text.resourceId)
        assertEquals(emptyList<String>(), created.text.args)
        assertEquals(emptyList<String>(), updated.text.args)
    }

    @Test
    fun `match deleted message carries the undo delete action without name arguments`() {
        val message = OperationMessages.deleted(
            entityType = EntityType.MATCH,
            name = "",
            uid = 9
        )

        assertEquals(R.string.match_deleted, message.text.resourceId)
        assertEquals(emptyList<String>(), message.text.args)
        assertEquals(
            UiMessageAction.UndoDelete(entityType = EntityType.MATCH, uid = 9),
            message.action
        )
    }

    @Test
    fun `match not found error uses the match resource without name arguments`() {
        val message = OperationMessages.error(EntityType.MATCH, OperationError.NotFound, "")

        assertEquals(R.string.match_not_found, message.text.resourceId)
        assertEquals(emptyList<String>(), message.text.args)
        assertEquals(UiMessageType.ERROR, message.type)
    }

    @Test
    fun `player deleted message carries the undo delete action with the uid`() {
        val name = "N. Larsson"

        val message = OperationMessages.deleted(
            entityType = EntityType.PLAYER,
            name = name,
            uid = 42
        )

        assertEquals(UiMessageType.SUCCESS, message.type)
        assertEquals(R.string.player_deleted, message.text.resourceId)
        assertEquals(listOf(name), message.text.args)
        assertEquals(
            UiMessageAction.UndoDelete(entityType = EntityType.PLAYER, uid = 42),
            message.action
        )
        assertEquals(UiText(R.string.undo), message.action?.label)
    }

    @Test
    fun `rule deleted message carries the undo delete action with the uid`() {
        val name = "Best of three"

        val message = OperationMessages.deleted(
            entityType = EntityType.RULE,
            name = name,
            uid = 7
        )

        assertEquals(UiMessageType.SUCCESS, message.type)
        assertEquals(R.string.rule_deleted, message.text.resourceId)
        assertEquals(listOf(name), message.text.args)
        assertEquals(
            UiMessageAction.UndoDelete(entityType = EntityType.RULE, uid = 7),
            message.action
        )
        assertTrue(message.action is UiMessageAction.UndoDelete)
    }

    @Test
    fun `entity errors use the entity specific resource and the name argument`() {
        val name = "N. Larsson"

        assertEquals(
            R.string.player_not_found,
            OperationMessages.error(EntityType.PLAYER, OperationError.NotFound, name).text.resourceId
        )
        assertEquals(
            R.string.rule_not_found,
            OperationMessages.error(EntityType.RULE, OperationError.NotFound, name).text.resourceId
        )
        assertEquals(
            listOf(name),
            OperationMessages.error(EntityType.RULE, OperationError.NotFound, name).text.args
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

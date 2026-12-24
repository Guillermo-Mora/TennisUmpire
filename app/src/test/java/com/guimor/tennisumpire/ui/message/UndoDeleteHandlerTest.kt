package com.guimor.tennisumpire.ui.message

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.SoftDeleteManager
import com.guimor.tennisumpire.data.local.match.FakeMatchRepository
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.domain.uimessage.UiText
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UndoDeleteHandlerTest {
    @Test
    fun `undo player restores the soft-deleted player`() = runTest {
        val playerRepository = FakePlayerRepository(
            players = listOf(PlayerBuilder().withUid(4).withIsDeleted(true).build())
        )
        val messageManager = UiMessageManager()
        val handler = UndoDeleteHandler(
            softDeleteManager = SoftDeleteManager(playerRepository, FakeRuleRepository(), FakeMatchRepository()),
            uiMessageManager = messageManager,
            applicationScope = backgroundScope,
        )
        val messages = UiMessageRecorder(messageManager, backgroundScope)

        handler.undo(UiMessageAction.UndoDelete(EntityType.PLAYER, uid = 4))
        advanceUntilIdle()
        runCurrent()

        assertEquals(listOf(4), playerRepository.players.map { it.uid })
        assertFalse(playerRepository.allPlayers.single().isDeleted)
        assertTrue(messages.messages.isEmpty())
    }

    @Test
    fun `undo rule restores the soft-deleted rule`() = runTest {
        val ruleRepository = FakeRuleRepository(
            rules = listOf(RuleBuilder().withUid(7).withIsDeleted(true).build())
        )
        val messageManager = UiMessageManager()
        val handler = UndoDeleteHandler(
            softDeleteManager = SoftDeleteManager(FakePlayerRepository(), ruleRepository, FakeMatchRepository()),
            uiMessageManager = messageManager,
            applicationScope = backgroundScope,
        )
        val messages = UiMessageRecorder(messageManager, backgroundScope)

        handler.undo(UiMessageAction.UndoDelete(EntityType.RULE, uid = 7))
        advanceUntilIdle()
        runCurrent()

        assertEquals(listOf(7), ruleRepository.rules.map { it.uid })
        assertFalse(ruleRepository.allRules.single().isDeleted)
        assertTrue(messages.messages.isEmpty())
    }

    @Test
    fun `restore failure publishes a generic restore failed error message`() = runTest {
        val playerRepository = FakePlayerRepository(
            players = listOf(PlayerBuilder().withUid(4).withIsDeleted(true).build())
        )
        playerRepository.failNextRestore(OperationError.NotFound)
        val messageManager = UiMessageManager()
        val handler = UndoDeleteHandler(
            softDeleteManager = SoftDeleteManager(playerRepository, FakeRuleRepository(), FakeMatchRepository()),
            uiMessageManager = messageManager,
            applicationScope = backgroundScope,
        )
        val messages = UiMessageRecorder(messageManager, backgroundScope)

        handler.undo(UiMessageAction.UndoDelete(EntityType.PLAYER, uid = 4))
        advanceUntilIdle()
        runCurrent()

        val message = messages.messages.single()
        assertEquals(UiMessageType.ERROR, message.type)
        assertEquals(UiText(R.string.restore_failed), message.text)
        assertNull(message.action)
        assertTrue(playerRepository.allPlayers.single().isDeleted)
    }

    @Test
    fun `throwing restore publishes a generic restore failed error message`() = runTest {
        val playerRepository = ThrowingRestorePlayerRepository(
            delegate = FakePlayerRepository(
                players = listOf(PlayerBuilder().withUid(4).withIsDeleted(true).build())
            )
        )
        val messageManager = UiMessageManager()
        val handler = UndoDeleteHandler(
            softDeleteManager = SoftDeleteManager(playerRepository, FakeRuleRepository(), FakeMatchRepository()),
            uiMessageManager = messageManager,
            applicationScope = backgroundScope,
        )
        val messages = UiMessageRecorder(messageManager, backgroundScope)

        handler.undo(UiMessageAction.UndoDelete(EntityType.PLAYER, uid = 4))
        advanceUntilIdle()
        runCurrent()

        val message = messages.messages.single()
        assertEquals(UiMessageType.ERROR, message.type)
        assertEquals(UiText(R.string.restore_failed), message.text)
        assertNull(message.action)
    }

    @Test
    fun `undo work is launched in the injected application scope`() = runTest {
        val playerRepository = FakePlayerRepository(
            players = listOf(PlayerBuilder().withUid(4).withIsDeleted(true).build())
        )
        val injectedScope = CoroutineScope(StandardTestDispatcher(testScheduler) + SupervisorJob())
        val handler = UndoDeleteHandler(
            softDeleteManager = SoftDeleteManager(playerRepository, FakeRuleRepository(), FakeMatchRepository()),
            uiMessageManager = UiMessageManager(),
            applicationScope = injectedScope,
        )

        handler.undo(UiMessageAction.UndoDelete(EntityType.PLAYER, uid = 4))

        assertTrue(playerRepository.allPlayers.single().isDeleted)
        advanceUntilIdle()
        assertFalse(playerRepository.allPlayers.single().isDeleted)
    }

    private class ThrowingRestorePlayerRepository(
        private val delegate: FakePlayerRepository,
    ) : PlayerRepository by delegate {
        override suspend fun restorePlayer(playerUid: Int): MutationResult =
            throw IllegalStateException("restore failed")
    }
}

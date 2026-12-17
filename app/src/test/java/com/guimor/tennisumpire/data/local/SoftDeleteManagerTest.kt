package com.guimor.tennisumpire.data.local

import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SoftDeleteManagerTest {
    @Test
    fun `restorePlayer delegates to the player repository and returns success`() = runTest {
        val player = PlayerBuilder().withUid(1).withIsDeleted(true).build()
        val playerRepository = FakePlayerRepository(players = listOf(player))
        val manager = SoftDeleteManager(playerRepository, FakeRuleRepository())

        val result = manager.restorePlayer(1)

        assertTrue(result is OperationResult.Success)
        assertFalse(playerRepository.allPlayers.single().isDeleted)
        assertEquals(listOf(player.uid), playerRepository.players.map { it.uid })
    }

    @Test
    fun `restorePlayer returns the repository failure without changing the row`() = runTest {
        val player = PlayerBuilder().withUid(1).withIsDeleted(true).build()
        val playerRepository = FakePlayerRepository(players = listOf(player))
        playerRepository.failNextRestore(OperationError.NotFound)
        val manager = SoftDeleteManager(playerRepository, FakeRuleRepository())

        val result = manager.restorePlayer(1)

        assertEquals(OperationResult.Failure(OperationError.NotFound), result)
        assertTrue(playerRepository.allPlayers.single().isDeleted)
        assertTrue(playerRepository.players.isEmpty())
    }

    @Test
    fun `restoreRule delegates to the rule repository and returns success`() = runTest {
        val rule = RuleBuilder().withUid(2).withIsDeleted(true).build()
        val ruleRepository = FakeRuleRepository(rules = listOf(rule))
        val manager = SoftDeleteManager(FakePlayerRepository(), ruleRepository)

        val result = manager.restoreRule(2)

        assertTrue(result is OperationResult.Success)
        assertFalse(ruleRepository.allRules.single().isDeleted)
        assertEquals(listOf(rule.uid), ruleRepository.rules.map { it.uid })
    }

    @Test
    fun `restoreRule returns the repository failure without changing the row`() = runTest {
        val rule = RuleBuilder().withUid(2).withIsDeleted(true).build()
        val ruleRepository = FakeRuleRepository(rules = listOf(rule))
        ruleRepository.failNextRestore(OperationError.NotFound)
        val manager = SoftDeleteManager(FakePlayerRepository(), ruleRepository)

        val result = manager.restoreRule(2)

        assertEquals(OperationResult.Failure(OperationError.NotFound), result)
        assertTrue(ruleRepository.allRules.single().isDeleted)
        assertTrue(ruleRepository.rules.isEmpty())
    }

    @Test
    fun `purgeAll purges soft-deleted players and rules while keeping active rows`() = runTest {
        val activePlayer = PlayerBuilder().withUid(1).withIsDeleted(false).build()
        val deletedPlayer = PlayerBuilder().withUid(2).withIsDeleted(true).build()
        val activeRule = RuleBuilder().withUid(1).withIsDeleted(false).build()
        val deletedRule = RuleBuilder().withUid(2).withIsDeleted(true).build()
        val playerRepository = FakePlayerRepository(
            players = listOf(activePlayer, deletedPlayer)
        )
        val ruleRepository = FakeRuleRepository(
            rules = listOf(activeRule, deletedRule)
        )
        val manager = SoftDeleteManager(playerRepository, ruleRepository)

        manager.purgeAll()

        assertEquals(listOf(activePlayer), playerRepository.allPlayers)
        assertEquals(listOf(activeRule), ruleRepository.allRules)
    }

    @Test
    fun `purgeAll still purges rules when purging players fails`() = runTest {
        val activeRule = RuleBuilder().withUid(1).withIsDeleted(false).build()
        val deletedRule = RuleBuilder().withUid(2).withIsDeleted(true).build()
        val playerRepository = ThrowingPurgePlayerRepository(
            delegate = FakePlayerRepository(
                players = listOf(PlayerBuilder().withUid(1).withIsDeleted(true).build())
            )
        )
        val ruleRepository = FakeRuleRepository(
            rules = listOf(activeRule, deletedRule)
        )
        val manager = SoftDeleteManager(playerRepository, ruleRepository)

        manager.purgeAll()

        assertEquals(listOf(activeRule), ruleRepository.allRules)
    }

    @Test
    fun `purgeAll rethrows cancellation instead of swallowing it`() = runTest {
        val playerRepository = CancellingPurgePlayerRepository(
            delegate = FakePlayerRepository()
        )
        val manager = SoftDeleteManager(playerRepository, FakeRuleRepository())
        var thrown: CancellationException? = null

        try {
            manager.purgeAll()
        } catch (cancellation: CancellationException) {
            thrown = cancellation
        }

        assertTrue(thrown != null)
    }

    private class ThrowingPurgePlayerRepository(
        private val delegate: FakePlayerRepository,
    ) : PlayerRepository by delegate {
        override suspend fun purgeDeletedPlayers(): Int =
            throw IllegalStateException("player purge failed")
    }

    private class CancellingPurgePlayerRepository(
        private val delegate: FakePlayerRepository,
    ) : PlayerRepository by delegate {
        override suspend fun purgeDeletedPlayers(): Int =
            throw CancellationException("cancelled")
    }
}

package com.guimor.tennisumpire.testing.fakes

import com.guimor.tennisumpire.data.file.FakePhotoStore
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FakeRepositoriesTest {
    @Test
    fun `player repository can simulate a persistence failure`() = runTest {
        val repository = FakePlayerRepository()

        repository.failNextInsert(OperationError.AlreadyExists)

        val result = repository.insertPlayer(PlayerBuilder().build())

        assertTrue(result is OperationResult.Failure)
        assertEquals(OperationError.AlreadyExists, (result as OperationResult.Failure).error)
        assertEquals(2, repository.players.size)
    }

    @Test
    fun `rule repository stores successful mutations in memory`() = runTest {
        val repository = FakeRuleRepository()

        repository.insertRule(RuleBuilder().withName("New rule").build())

        assertEquals(1, repository.rules.size)
        assertEquals("New rule", repository.rules.single().name)
    }

    @Test
    fun `fake photo store can fail persistence`() {
        val photoStore = FakePhotoStore()
        val uri = android.net.Uri.parse("content://photos/1")

        photoStore.failNextPersist()

        val result = photoStore.persistPhoto(uri)

        assertTrue(result is OperationResult.Failure)
        assertTrue(photoStore.persistedPhotos.isEmpty())
    }
}

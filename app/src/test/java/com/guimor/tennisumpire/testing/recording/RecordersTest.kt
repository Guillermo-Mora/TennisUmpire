package com.guimor.tennisumpire.testing.recording

import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecordersTest {
    @Test
    fun `recorders capture an event a success message and a NavigateBack effect`() = runTest {
        val eventRecorder = EventRecorder<String>()
        val messageManager = UiMessageManager()
        val messageRecorder = UiMessageRecorder(messageManager, backgroundScope)
        val effectChannel = UiEffectChannel<UiEffect>()
        val effectRecorder = EffectRecorder(effectChannel.effects, backgroundScope)
        runCurrent()

        eventRecorder.onEvent("first name changed")
        messageManager.show(
            OperationMessages.success(
                entityType = EntityType.PLAYER,
                action = OperationAction.CREATED,
                name = "Nina L."
            )
        )
        effectChannel.send(UiEffect.NavigateBack)
        runCurrent()

        assertEquals(listOf("first name changed"), eventRecorder.events)
        assertEquals(1, messageRecorder.messages.size)
        assertEquals(UiMessageType.SUCCESS, messageRecorder.messages.single().type)
        assertEquals(listOf(UiEffect.NavigateBack), effectRecorder.effects)
    }
}

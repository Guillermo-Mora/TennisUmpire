package com.guimor.tennisumpire.testing.recording

import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.message.UiMessage
import com.guimor.tennisumpire.ui.message.UiMessageManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Records the events a screen emits through its `onEvent` callback.
 */
class EventRecorder<T> {
    private val recorded = mutableListOf<T>()

    val events: List<T> get() = recorded.toList()
    val onEvent: (T) -> Unit = { recorded += it }

    fun record(event: T) {
        recorded += event
    }
}

/**
 * Records the one-shot effects a ViewModel sends through its effects flow.
 */
class EffectRecorder(
    effects: Flow<UiEffect>,
    scope: CoroutineScope,
) {
    private val recorded = mutableListOf<UiEffect>()

    val effects: List<UiEffect> get() = recorded.toList()

    init {
        // Undispatched so the subscription is active before the test emits anything.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            effects.collect { recorded += it }
        }
    }
}

/**
 * Records the app-wide messages a ViewModel publishes through [UiMessageManager].
 */
class UiMessageRecorder(
    messageManager: UiMessageManager,
    scope: CoroutineScope,
) {
    private val recorded = mutableListOf<UiMessage>()

    val messages: List<UiMessage> get() = recorded.toList()

    init {
        // Undispatched so the subscription is active before the test emits anything.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            messageManager.messages.collect { recorded += it }
        }
    }
}

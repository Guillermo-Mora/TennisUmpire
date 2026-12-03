package com.guimor.tennisumpire.ui.messages

import com.guimor.tennisumpire.domain.ui_messages.UiText
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * App-wide channel used to notify the user about the outcome of an operation.
 *
 * It has no Android dependency, so it can be injected in ViewModels without a Context.
 */
class UiMessageManager {
    private val _messages = MutableSharedFlow<UiMessage>(
        replay = 0,
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

    fun show(message: UiMessage) {
        _messages.tryEmit(message)
    }

    fun success(text: UiText) {
        show(UiMessage(text = text, type = UiMessageType.SUCCESS))
    }

    fun error(text: UiText) {
        show(UiMessage(text = text, type = UiMessageType.ERROR))
    }

    fun info(text: UiText) {
        show(UiMessage(text = text, type = UiMessageType.INFO))
    }
}

package com.guimor.tennisumpire.ui.effects

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

sealed interface UiEffect {
    data object NavigateBack : UiEffect
}

/**
 * Single-consumer event channel for screen-local effects such as navigating back.
 */
class UiEffectChannel {
    private val channel = Channel<UiEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<UiEffect> = channel.receiveAsFlow()

    fun send(effect: UiEffect) {
        channel.trySend(effect)
    }
}

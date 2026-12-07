package com.guimor.tennisumpire.ui.effects

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Marker for one-shot presentation effects. Each feature declares its own sealed effect type
 * extending this interface, so an effect type never becomes a registry of every route.
 */
interface UiEffect {
    data object NavigateBack : UiEffect
}

/**
 * Single-consumer event channel for screen-local effects such as navigating back.
 */
class UiEffectChannel<T : UiEffect> {
    private val channel = Channel<T>(capacity = Channel.BUFFERED)
    val effects: Flow<T> = channel.receiveAsFlow()

    fun send(effect: T) {
        channel.trySend(effect)
    }
}

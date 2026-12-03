package com.guimor.tennisumpire.ui.messages

import com.guimor.tennisumpire.domain.ui_messages.UiText

enum class UiMessageType {
    SUCCESS,
    ERROR,
    INFO
}

data class UiMessage(
    val text: UiText,
    val type: UiMessageType
)

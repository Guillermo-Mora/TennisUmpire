package com.guimor.tennisumpire.ui.message

import com.guimor.tennisumpire.domain.uimessage.UiText

enum class UiMessageType {
    SUCCESS,
    ERROR,
    INFO
}

data class UiMessage(
    val text: UiText,
    val type: UiMessageType,
    val action: UiMessageAction? = null,
)

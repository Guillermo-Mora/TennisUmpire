package com.guimor.tennisumpire.ui.message

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.uimessage.UiText

/**
 * Optional action attached to a [UiMessage]. The label is localized data so the snackbar can
 * render the action without knowing what it does; the application-scoped handler dispatches
 * the behaviour based on the concrete action type.
 */
sealed interface UiMessageAction {
    val label: UiText

    data class UndoDelete(
        val entityType: EntityType,
        val uid: Int,
    ) : UiMessageAction {
        override val label: UiText = UiText(R.string.undo)
    }
}

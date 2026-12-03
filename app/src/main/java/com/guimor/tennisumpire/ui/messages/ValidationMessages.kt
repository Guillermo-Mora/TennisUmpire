package com.guimor.tennisumpire.ui.messages

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.ui_messages.UiText
import com.guimor.tennisumpire.domain.validation.ValidationError

/**
 * Maps form validation errors to the text shown next to the affected field. These errors are
 * never sent through [UiMessageManager].
 */
object ValidationMessages {
    fun validationError(error: ValidationError): UiText = when (error) {
        ValidationError.IS_REQUIRED -> UiText(R.string.this_field_is_required)
        ValidationError.IS_BLANK -> UiText(R.string.this_field_can_t_be_blank)
        ValidationError.INVALID_NUMBER -> UiText(R.string.invalid_number)
        ValidationError.INVALID_DATE_FORMAT -> UiText(R.string.invalid_date_format)
    }
}

fun ValidationError.toUiText(): UiText = ValidationMessages.validationError(this)

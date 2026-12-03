package com.guimor.tennisumpire.ui.model

import com.guimor.tennisumpire.domain.validation.ValidationError

data class FormFieldData(
    val value: String = "",
    val error: ValidationError? = null
)

data class FormFieldDataType<T>(
    val value: T? = null,
    val error: ValidationError? = null
)

fun String.getValueOrNull(): String? {
    return this.ifEmpty { null }
}

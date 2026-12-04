package com.guimor.tennisumpire.feature.players.form

import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.domain.validation.ValidationRules.isNotNumberGreaterThanZero
import com.guimor.tennisumpire.ui.form.FormFieldData
import com.guimor.tennisumpire.ui.form.ViewModelHelper

object PlayerFormValidator {
    fun validateFirstName(formFieldData: FormFieldData): FormFieldData? =
        ViewModelHelper.validateField(
            formFieldData = formFieldData,
            required = true,
            ViewModelHelper.ValidationRule(
                condition = String::isBlank,
                error = ValidationError.IS_BLANK
            )
        )

    fun validateLastName(formFieldData: FormFieldData): FormFieldData? =
        ViewModelHelper.validateField(
            formFieldData = formFieldData,
            required = true,
            ViewModelHelper.ValidationRule(
                condition = String::isBlank,
                error = ValidationError.IS_BLANK
            )
        )

    fun validateHeight(formFieldData: FormFieldData): FormFieldData? =
        ViewModelHelper.validateField(
            formFieldData = formFieldData,
            required = false,
            ViewModelHelper.ValidationRule(
                condition = { it.isNotNumberGreaterThanZero() },
                error = ValidationError.INVALID_NUMBER
            )
        )

    fun validateWeight(formFieldData: FormFieldData): FormFieldData? =
        ViewModelHelper.validateField(
            formFieldData = formFieldData,
            required = false,
            ViewModelHelper.ValidationRule(
                condition = { it.isNotNumberGreaterThanZero() },
                error = ValidationError.INVALID_NUMBER
            )
        )
}

package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import com.guimor.tennisumpire.ui.form.ViewModelHelper
import java.time.LocalDate

object ResultFormValidator {
    fun validatePlayedOn(
        formFieldData: FormFieldDataType<LocalDate>,
    ): FormFieldDataType<LocalDate>? = ViewModelHelper.validateField(
        formFieldData = formFieldData,
        required = true,
    )

    /**
     * The manual winner is only required when no rule is selected. With a rule the winner will
     * come from the result score in a future change.
     */
    fun validateWinnerSide(
        formFieldData: FormFieldDataType<TeamSide>,
        ruleId: Int?,
    ): FormFieldDataType<TeamSide>? {
        if (ruleId != null) return null
        return ViewModelHelper.validateField(
            formFieldData = formFieldData,
            required = true,
        )
    }
}
